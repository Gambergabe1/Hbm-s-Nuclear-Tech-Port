package com.hbm.armor;

import com.hbm.armor.ArmorSet.Feature;
import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.attachment.HbmPlayerData;
import com.hbm.item.JetpackItem;
import com.hbm.item.WingsItem;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.lang.reflect.Field;

/** Jetpacks and wings. Players move themselves; the server keeps them from falling and uses up the fuel. */
public final class Flight {
    private static final Field TICKS_IN_THE_AIR = ObfuscationReflectionHelper.findField(ServerGamePacketListenerImpl.class, "aboveGroundTickCount");

    private Flight() {
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.isSpectator() || player.getAbilities().flying || player.isPassenger()) {
            return;
        }
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        HbmPlayerData data = HbmAttachmentAccess.player(player);
        if (chest.getItem() instanceof JetpackItem jetpack) {
            jetpack.fly(player, chest, data);
        } else if (chest.getItem() instanceof WingsItem wings) {
            wings.fly(player, data);
        } else if (HbmArmorUtil.getInstalledArmorMod(chest, ArmorModSlot.CHEST_ONLY) instanceof ItemStack installed && installed.getItem() instanceof JetpackItem jetpack) {
            if (jetpack.fly(player, installed, data)) {
                HbmArmorUtil.setInstalledArmorMod(chest, ArmorModSlot.CHEST_ONLY, installed);
            }
        } else if (ArmorSet.worn(player) instanceof ArmorSet set) {
            fly(player, set, data);
        }
    }

    private static void fly(Player player, ArmorSet set, HbmPlayerData data) {
        boolean airborne = !player.onGround() && !player.isInWater();
        if (set.has(Feature.ROCKET_BOOTS)) {
            if (data.isJetpackActive()) {
                rise(player, 0.2, 0.6);
                exhaust(player, HbmSoundEvents.WEAPON_IMMOLATOR_SHOOT, ParticleTypes.SOUL_FIRE_FLAME);
            } else if (airborne && !player.isShiftKeyDown() && data.isBackpackEnabled()) {
                hover(player);
                if (player.isLocalPlayer()) {
                    Vec3 ahead = player.getLookAngle().multiply(1.0, 0.0, 1.0).scale(0.25 * Math.signum(player.zza));
                    player.setDeltaMovement(player.getDeltaMovement().multiply(1.05, 1.0, 1.05).add(ahead));
                }
            }
        } else if (set.has(Feature.JETPACK) && data.isJetpackActive()) {
            rise(player, 0.1, 0.4);
            exhaust(player, HbmSoundEvents.WEAPON_IMMOLATOR_SHOOT, ParticleTypes.FLAME);
        } else if (set.has(Feature.GLIDER) && airborne && player.isShiftKeyDown()) {
            glide(player, 0.4);
        }
        if (set.has(Feature.FAST_FALL) && airborne && player.isShiftKeyDown() && player.isLocalPlayer()) {
            player.setDeltaMovement(player.getDeltaMovement().subtract(0.0, 0.1, 0.0));
        }
        if (set.has(Feature.SPRINT_BOOST) && player.isSprinting() && player.isLocalPlayer()) {
            player.moveRelative(0.25F, new Vec3(player.xxa, 0.0, player.zza));
        }
        if (set.has(Feature.SLOW_FALL)) {
            limitFall(player, 0.25);
        }
    }

    /** Goes up by as much every tick until it is fast enough. */
    public static void rise(Player player, double step, double speed) {
        Vec3 motion = player.getDeltaMovement();
        if (player.isLocalPlayer() && motion.y < speed) {
            player.setDeltaMovement(motion.add(0.0, step, 0.0));
        }
        keepAloft(player);
    }

    public static void accelerate(Player player, double step, double speed) {
        Vec3 motion = player.getDeltaMovement();
        if (player.isLocalPlayer() && motion.length() < speed) {
            player.setDeltaMovement(motion.add(player.getLookAngle().scale(step)));
        }
    }

    public static void hover(Player player) {
        Vec3 motion = player.getDeltaMovement();
        if (player.isLocalPlayer() && motion.y < 0.0) {
            player.setDeltaMovement(motion.x, motion.y < -1.0 ? motion.y + 0.2 : motion.y < -0.1 ? motion.y + 0.1 : 0.0, motion.z);
        }
        keepAloft(player);
    }

    /** Turns some of the fall into speed. */
    public static void glide(Player player, double factor) {
        Vec3 motion = player.getDeltaMovement();
        if (motion.y < -0.08 && player.isLocalPlayer()) {
            double lift = motion.y * -factor;
            player.setDeltaMovement(motion.add(0.0, lift, 0.0).add(player.getLookAngle().scale(lift)));
        }
        keepAloft(player);
    }

    public static void limitFall(Player player, double speed) {
        Vec3 motion = player.getDeltaMovement();
        if (player.isLocalPlayer() && motion.y < -speed) {
            player.setDeltaMovement(motion.x, -speed, motion.z);
        }
        keepAloft(player);
    }

    /** Neither hurt by the landing nor thrown out for flying. */
    public static void keepAloft(Player player) {
        player.resetFallDistance();
        if (player instanceof ServerPlayer serverPlayer) {
            try {
                TICKS_IN_THE_AIR.setInt(serverPlayer.connection, 0);
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException(exception);
            }
        }
    }

    public static void exhaust(Player player, SoundEvent sound, ParticleOptions flame) {
        if (!player.level().isClientSide()) {
            if (player.tickCount % 2 == 0) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 0.25F, 1.5F);
            }
            return;
        }
        Vec3 back = Vec3.directionFromRotation(0.0F, player.yBodyRot).scale(-0.3);
        Vec3 side = new Vec3(back.z, 0.0, -back.x).scale(0.45);
        double y = player.getY() + (player.isCrouching() ? 0.5 : 0.75);
        for (int i = -1; i <= 1; i += 2) {
            double x = player.getX() + back.x + side.x * i;
            double z = player.getZ() + back.z + side.z * i;
            player.level().addParticle(flame, x, y, z, 0.0, -0.3, 0.0);
            player.level().addParticle(ParticleTypes.SMOKE, x, y - 0.2, z, 0.0, -0.2, 0.0);
        }
    }
}
