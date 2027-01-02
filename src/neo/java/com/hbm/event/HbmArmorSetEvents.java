package com.hbm.event;

import com.hbm.armor.ArmorModSlot;
import com.hbm.armor.ArmorSet;
import com.hbm.armor.ArmorSet.Feature;
import com.hbm.armor.HbmArmorUtil;
import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.item.PoweredArmorItem;
import com.hbm.network.payload.BeamPayload;
import com.hbm.radiation.RadiationReadout;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Full sets of armor. */
public final class HbmArmorSetEvents {
    private static final int INTERVAL = 10;
    private static final double COIL_RANGE = 5.0;
    private static final int EFFECT_DURATION = 30;
    private static final float HARD_LANDING_DISTANCE = 10.0F;
    private static final double HARD_LANDING_RANGE = 3.0;
    /** How far everyone had walked when they last made a sound. */
    private static final Map<Player, Float> WALKED = new WeakHashMap<>();

    private HbmArmorSetEvents() {
    }

    public static void onDamage(LivingIncomingDamageEvent event) {
        LivingEntity wearer = event.getEntity();
        DamageSource source = event.getSource();
        ArmorSet set = ArmorSet.worn(wearer);
        if (set == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        ArmorSet.Protection protection = set.protection();
        boolean explosion = source.is(DamageTypeTags.IS_EXPLOSION);
        boolean blockable = !source.is(DamageTypeTags.BYPASSES_ARMOR);
        float amount = event.getAmount();
        if (set.has(Feature.DEFLECTS) && !explosion) {
            play(wearer, SoundEvents.ANVIL_BREAK, 1.0F + wearer.getRandom().nextFloat() * 0.5F);
            event.setCanceled(true);
            return;
        }
        if (source.is(DamageTypeTags.IS_FIRE) && set.has(Feature.FIREPROOF)) {
            wearer.clearFire();
            event.setCanceled(true);
            return;
        }
        float resistance = set.resistance(source);
        if (resistance <= 0.0F || blockable && amount <= protection.threshold()) {
            event.setCanceled(true);
            return;
        }
        float excess = protection.yield().map(yield -> Math.max(0.0F, event.getAmount() - yield)).orElse(0.0F);
        amount -= excess;
        if (blockable) {
            amount = Math.max(0.0F, amount - protection.threshold());
        }
        amount *= protection.modifier() * resistance;
        if (explosion) {
            amount *= protection.explosions();
        }
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            amount *= protection.projectiles();
        }
        if (protection.cap().isPresent()) {
            amount = Math.min(amount, protection.cap().get());
        }
        amount += excess;
        if (amount <= 0.0F) {
            event.setCanceled(true);
        } else {
            event.setAmount(amount);
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.isSpectator()) {
            return;
        }
        ArmorSet set = ArmorSet.worn(player);
        if (set == null) {
            failLifeSupport(player);
            return;
        }
        if (player.tickCount % INTERVAL == 0) {
            for (ArmorSet.Effect effect : set.effects()) {
                player.addEffect(new MobEffectInstance(effect.effect(), EFFECT_DURATION, effect.amplifier(), true, false, true));
            }
            drain(player);
            zap(player);
        }
        if (set.has(Feature.GEIGER) && player.tickCount % 5 == 0) {
            float rads = HbmAttachmentAccess.living(player).getEnvironmentRads() * HbmEffectUtil.getRadiationMultiplier(player);
            SoundEvent sound = RadiationReadout.geigerSound(rads, player.getRandom());
            if (sound != null) {
                play(player, sound, 1.0F);
            }
        }
        if (set.sounds().step().isPresent()) {
            float walked = player.moveDist;
            Float last = WALKED.put(player, walked);
            if (last != null && (int) walked != last.intValue() && player.onGround() && !player.isShiftKeyDown()) {
                play(player, set.sounds().step());
            }
        }
    }

    private static void drain(Player player) {
        for (ItemStack armor : player.getArmorSlots()) {
            if (armor.getItem() instanceof PoweredArmorItem item) {
                item.drain(armor, item.getDrain() * INTERVAL);
            }
        }
    }

    /** The coil on the back of an electric suit. */
    private static void zap(Player player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof PoweredArmorItem) || !HbmArmorUtil.getInstalledArmorMod(chest, ArmorModSlot.CHEST_ONLY).is(HbmItems.BACK_TESLA)) {
            return;
        }
        Vec3 coil = player.position().add(0.0, 1.25, 0.0);
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(coil, 2 * COIL_RANGE, 2 * COIL_RANGE, 2 * COIL_RANGE),
            target -> target != player && target.isAlive() && !target.isSpectator() && !(target instanceof Ocelot) && !target.isAlliedTo(player) && player.hasLineOfSight(target));
        if (targets.isEmpty()) {
            return;
        }
        for (LivingEntity target : targets) {
            float damage = Math.clamp(0.5F * target.getMaxHealth() / targets.size(), 3.0F, 20.0F);
            if (target.hurt(player.damageSources().source(HbmDamageTypes.ELECTRICITY, player), damage)) {
                play(target, HbmSoundEvents.WEAPON_TESLA, 1.0F);
            }
        }
        List<List<Vec3>> arcs = targets.stream().map(target -> List.of(coil, target.getBoundingBox().getCenter())).toList();
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new BeamPayload(-1, false, arcs, 0x6080FF, 0.05F, 5));
        chest.hurtAndBreak(1, player, EquipmentSlot.CHEST);
    }

    private static void failLifeSupport(Player player) {
        ArmorSet set = ArmorSet.worn(player, false);
        if (set == null || !set.has(Feature.LIFE_SUPPORT)) {
            return;
        }
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD).copy();
        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        player.getInventory().placeItemBackInInventory(helmet);
        player.hurt(player.damageSources().source(HbmDamageTypes.LUNAR), 1000.0F);
    }

    public static void onJump(LivingEvent.LivingJumpEvent event) {
        ArmorSet set = ArmorSet.worn(event.getEntity());
        if (set != null) {
            play(event.getEntity(), set.sounds().jump());
        }
    }

    public static void onFall(LivingFallEvent event) {
        LivingEntity wearer = event.getEntity();
        ArmorSet set = ArmorSet.worn(wearer);
        if (set == null || wearer.level().isClientSide()) {
            return;
        }
        if (event.getDistance() > HARD_LANDING_DISTANCE && set.has(Feature.HARD_LANDING)) {
            DamageSource source = wearer instanceof Player player ? wearer.damageSources().playerAttack(player) : wearer.damageSources().mobAttack(wearer);
            for (Entity entity : wearer.level().getEntities(wearer, wearer.getBoundingBox().inflate(HARD_LANDING_RANGE, 0.0, HARD_LANDING_RANGE))) {
                Vec3 away = entity.position().subtract(wearer.position()).multiply(1.0, 0.0, 1.0);
                double intensity = HARD_LANDING_RANGE - away.length();
                if (intensity > 0.0) {
                    entity.push(away.x * intensity * 2.0, 0.1 * intensity, away.z * intensity * 2.0);
                    entity.hurt(source, (float) intensity * 10.0F);
                }
            }
        }
        if (event.getDistance() > 0.25F && !wearer.isShiftKeyDown()) {
            play(wearer, set.sounds().land());
        }
    }

    private static void play(LivingEntity entity, java.util.Optional<Holder<SoundEvent>> sound) {
        sound.ifPresent(holder -> play(entity, holder.value(), 1.0F));
    }

    private static void play(LivingEntity entity, SoundEvent sound, float pitch) {
        if (!entity.level().isClientSide()) {
            entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, SoundSource.PLAYERS, 1.0F, pitch);
        }
    }
}
