package com.hbm.tool;

import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmMobEffects;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.Blocks;

import java.util.Locale;

/**
 * Something that a weapon does to whomever it hits, in addition to the damage.
 *
 * @param level how strong it is or how long it lasts
 */
public record HitAbility(Type type, float level) {
    /** Keeps creatures with absurd amounts of health from dropping absurd amounts of items. */
    private static final int MAX_CHAINSAW_DROPS = 250;

    public static final Codec<HitAbility> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Type.CODEC.fieldOf("type").forGetter(HitAbility::type),
        Codec.floatRange(0.0F, 1_000_000.0F).optionalFieldOf("level", 1.0F).forGetter(HitAbility::level)
    ).apply(instance, HitAbility::new));

    public enum Type implements StringRepresentable {
        /** The level is the dose in RAD. */
        RADIATION(" (%s)"),
        /** Takes health past all armor and gives it to the attacker. */
        VAMPIRE(" (%s)"),
        /** Slows and weakens for as many seconds as the level. */
        STUN(" (%s)"),
        PHOSPHORUS(" (%s)"),
        FIRE(" (%s)"),
        /** Whoever gets killed drops ammunition, one piece for as much health as the level. */
        CHAINSAW(" (1:%s)"),
        /** Whoever gets killed loses their head. */
        BEHEADER("");

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        private final String suffix;

        Type(String suffix) {
            this.suffix = suffix;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public Component displayName() {
        return Component.translatable("weapon.ability." + type.getSerializedName()).append(type.suffix.replace("%s", BreakAbility.formatLevel(level)));
    }

    void onHit(ServerLevel world, Player attacker, LivingEntity victim) {
        int ticks = (int) (level * 20.0F);
        switch (type) {
            case RADIATION -> HbmAttachmentAccess.living(victim).increaseRads(level);
            case VAMPIRE -> {
                victim.setHealth(victim.getHealth() - level);
                attacker.heal(level);
            }
            case STUN -> {
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 4));
                victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 4));
            }
            case PHOSPHORUS -> victim.addEffect(new MobEffectInstance(HbmMobEffects.PHOSPHORUS, ticks, 4));
            case FIRE -> victim.igniteForSeconds(level);
            case CHAINSAW -> {
                if (victim.getHealth() <= 0.0F) {
                    shred(world, victim);
                }
            }
            case BEHEADER -> {
                if (victim.getHealth() <= 0.0F) {
                    behead(victim);
                }
            }
        }
    }

    private void shred(ServerLevel world, LivingEntity victim) {
        int count = Math.min(Mth.ceil(victim.getMaxHealth() / Math.max(level, 0.01F)), MAX_CHAINSAW_DROPS);
        for (int i = 0; i < count; i++) {
            BuiltInRegistries.ITEM.getRandomElementOf(HbmTags.CHAINSAW_DROPS, world.random).ifPresent(item -> victim.spawnAtLocation(new ItemStack(item)));
        }
        ExperienceOrb.award(world, victim.position(), count);
        double y = victim.getY(0.5D);
        world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState()),
            victim.getX(), y, victim.getZ(), count * 4, 0.2D, 0.2D, 0.2D, 0.1D);
        world.playSound(null, victim.getX(), y, victim.getZ(), HbmSoundEvents.WEAPON_CHAINSAW, SoundSource.PLAYERS, 0.5F, 1.0F);
    }

    private static void behead(LivingEntity victim) {
        EntityType<?> type = victim.getType();
        if (victim instanceof Player player) {
            ItemStack head = new ItemStack(Items.PLAYER_HEAD);
            head.set(DataComponents.PROFILE, new ResolvableProfile(player.getGameProfile()));
            victim.spawnAtLocation(head);
        } else if (type == EntityType.SKELETON) {
            victim.spawnAtLocation(Items.SKELETON_SKULL);
        } else if (type == EntityType.WITHER_SKELETON) {
            victim.spawnAtLocation(HbmItems.CELL.get().filledWith(com.hbm.registry.HbmFluids.AMAT.source().get()));
        } else if (type == EntityType.ZOMBIE || type == EntityType.HUSK || type == EntityType.DROWNED) {
            victim.spawnAtLocation(Items.ZOMBIE_HEAD);
        } else if (type == EntityType.CREEPER) {
            victim.spawnAtLocation(Items.CREEPER_HEAD);
        } else if (type == EntityType.PIGLIN || type == EntityType.PIGLIN_BRUTE) {
            victim.spawnAtLocation(Items.PIGLIN_HEAD);
        } else {
            victim.spawnAtLocation(new ItemStack(Items.ROTTEN_FLESH, 3));
            victim.spawnAtLocation(new ItemStack(Items.BONE, 2));
        }
    }
}
