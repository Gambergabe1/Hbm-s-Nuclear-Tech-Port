package com.hbm.util;

import com.hbm.HbmNuclearTech;
import com.hbm.api.entity.IRadiationImmune;
import com.hbm.armor.HbmArmorUtil;
import com.hbm.armor.HbmHazardClass;
import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.attachment.HbmLivingData;
import com.hbm.entity.effect.AbstractExplosionEntity;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class HbmEffectUtil {
    public static final TagKey<EntityType<?>> RADIATION_IMMUNE =
        TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "radiation_immune"));
    /** How fast a shock wave travels, in blocks per tick. */
    public static final double SHOCK_SPEED = 2.0D;
    private static final float MAX_BLAST_RESISTANCE = 10000.0F;
    private static final double MAX_BLAST_PUSH = 4.0D;
    private static final int MAX_LUNG_DAMAGE = 60 * 60 * 20;

    private HbmEffectUtil() {
    }

    public static void applyPotionSickness(LivingEntity livingEntity, int durationSeconds) {
        if (durationSeconds <= 0) {
            return;
        }

        livingEntity.addEffect(new MobEffectInstance(HbmMobEffects.POTION_SICKNESS, durationSeconds * 20), livingEntity);
    }

    public static boolean hasPotionSickness(LivingEntity livingEntity) {
        return livingEntity.hasEffect(HbmMobEffects.POTION_SICKNESS);
    }

    /** Zombies, golems and the like. */
    public static boolean isRadiationImmune(LivingEntity livingEntity) {
        return livingEntity instanceof IRadiationImmune || livingEntity.getType().is(RADIATION_IMMUNE);
    }

    /** Players in creative or spectator mode notice the radiation, but it does not harm them. */
    public static void applyRadiation(LivingEntity livingEntity, float baseRads) {
        if (baseRads <= 0.0F || isRadiationImmune(livingEntity)) {
            return;
        }
        HbmLivingData data = HbmAttachmentAccess.living(livingEntity);
        data.recordExposure(baseRads);
        if (!isInvulnerable(livingEntity)) {
            data.increaseRads(baseRads * getRadiationMultiplier(livingEntity));
        }
    }

    private static boolean isInvulnerable(Entity entity) {
        return entity instanceof Player player && (player.isCreative() || player.isSpectator());
    }

    /**
     * Irradiates and burns everything in range, weakened by distance and by the blast resistance of blocks in between.
     *
     * @param rads radiation at a distance of one block; creative and spectator players are exempt
     * @param fire fire damage at a distance of one block; any solid cover stops it
     */
    public static void radiate(ServerLevel level, Vec3 center, double range, float rads, float fire) {
        radiate(level, center, range, rads, fire, 0.0F, 0.0D);
    }

    /**
     * Like {@link #radiate(ServerLevel, Vec3, double, float, float)}, with a shock wave on top.
     *
     * @param blast blast damage at a distance of one block
     * @param front how far the shock wave has come; it hurts what it has just reached and pushes everything behind
     */
    public static void radiate(ServerLevel level, Vec3 center, double range, float rads, float fire, float blast, double front) {
        for (Entity target : level.getEntities((Entity) null, new AABB(center, center).inflate(range), HbmEffectUtil::isExposed)) {
            Vec3 path = target.getEyePosition().subtract(center);
            double distance = path.length();
            if (distance > range) {
                continue;
            }
            Vec3 direction = path.normalize();
            float resistance = resistanceBetween(level, center, direction, distance);
            double effective = Math.max(distance, range * 0.05D);
            if (rads > 0.0F && target instanceof LivingEntity living) {
                applyRadiation(living, (float) (rads / (effective * effective * Math.sqrt(resistance))));
            }
            float burn = (float) (fire / (effective * effective * effective));
            if (burn > 0.025F && resistance < 2.0F) {
                target.hurt(level.damageSources().inFire(), burn);
                target.igniteForSeconds(5.0F);
            }
            if (blast > 0.0F && distance < front && resistance < MAX_BLAST_RESISTANCE) {
                float damage = (float) (blast / (effective * effective * resistance));
                if (damage > 0.025F && distance > front - 2.0D * SHOCK_SPEED) {
                    target.hurt(level.damageSources().source(rads > 0.0F ? HbmDamageTypes.NUCLEAR_BLAST : HbmDamageTypes.BLAST), damage);
                }
                target.setDeltaMovement(target.getDeltaMovement().add(direction.scale(Math.min(MAX_BLAST_PUSH, 0.0075D * damage))));
                target.hurtMarked = true;
            }
        }
    }

    private static boolean isExposed(Entity entity) {
        return !(entity instanceof AbstractExplosionEntity) && entity.isAlive() && !isInvulnerable(entity);
    }

    private static float resistanceBetween(ServerLevel level, Vec3 start, Vec3 direction, double distance) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        float resistance = 0.0F;
        for (int i = 1; i < distance && resistance < MAX_BLAST_RESISTANCE; i++) {
            pos.set(start.x + direction.x * i, start.y + direction.y * i, start.z + direction.z * i);
            if (level.isLoaded(pos)) {
                resistance += level.getBlockState(pos).getBlock().getExplosionResistance();
            }
        }
        return Math.max(resistance, 1.0F);
    }

    /** Whether a filter keeps it out, which wears the filter down. */
    /** Protection that does not wear out. */
    private static boolean shields(ItemStack item, HbmHazardClass hazard) {
        List<HbmHazardClass> hazards = item.getItemHolder().getData(com.hbm.registry.HbmDataMaps.HAZARD_PROTECTION);
        return hazards != null && hazards.contains(hazard);
    }

    public static boolean isProtectedFrom(LivingEntity livingEntity, HbmHazardClass hazard) {
        ItemStack helmet = livingEntity.getItemBySlot(EquipmentSlot.HEAD);
        if (!helmet.isEmpty()) {
            if (shields(helmet, hazard) || shields(HbmArmorUtil.getInstalledArmorMod(helmet, com.hbm.armor.ArmorModSlot.HELMET_ONLY), hazard)
                || shields(HbmArmorUtil.getInstalledArmorMod(helmet, com.hbm.armor.ArmorModSlot.EXTRA), hazard)) {
                return true;
            }
            ItemStack filter = HbmArmorUtil.getGasMaskFilterRecursively(helmet);
            if (!filter.isEmpty() && filter.getItem() instanceof com.hbm.item.GasMaskFilterItem filterItem) {
                List<HbmHazardClass> blacklist = java.util.Collections.emptyList();
                if (helmet.getItem() instanceof com.hbm.armor.FilteredMaskItem mask) {
                    blacklist = mask.getHazardBlacklist(helmet);
                } else {
                    ItemStack mod = HbmArmorUtil.getInstalledArmorMod(helmet, com.hbm.armor.ArmorModSlot.HELMET_ONLY);
                    if (mod.getItem() instanceof com.hbm.armor.FilteredMaskItem mask) {
                        blacklist = mask.getHazardBlacklist(mod);
                    }
                }

                if (filterItem.protectsFrom(hazard) && !blacklist.contains(hazard)) {
                    if (livingEntity.getRandom().nextInt(20) == 0) {
                        HbmArmorUtil.damageGasMaskFilter(livingEntity, 1);
                    }
                    return true;
                }
            }
        }
        return false;
    }

    public static void applyGasExposure(LivingEntity livingEntity, HbmHazardClass hazard) {
        if (livingEntity.level().isClientSide()) {
            return;
        }

        if (!isProtectedFrom(livingEntity, hazard)) {
            applyHazardEffects(livingEntity, hazard);
        }
    }

    private static void applyHazardEffects(LivingEntity livingEntity, HbmHazardClass hazard) {
        switch (hazard) {
            case GAS_CHLORINE -> {
                livingEntity.hurt(livingEntity.damageSources().generic(), 2.0F);
                livingEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
            }
            case RAD_GAS -> applyRadiation(livingEntity, 0.5F);
            case NERVE_AGENT -> {
                livingEntity.hurt(livingEntity.damageSources().generic(), 4.0F);
                livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
            }
            // Add more as needed
        }
    }

    public static float getRadiationResistance(LivingEntity livingEntity) {
        float resistance = HbmArmorUtil.getRadiationResistance(livingEntity);
        MobEffectInstance radx = livingEntity.getEffect(HbmMobEffects.RADX);
        if (radx != null) {
            resistance += 0.1F * (radx.getAmplifier() + 1);
        }

        return resistance;
    }

    public static float getRadiationMultiplier(LivingEntity livingEntity) {
        return (float) Math.pow(10.0D, -getRadiationResistance(livingEntity));
    }

    public static void clearLegacyNegativeEffects(LivingEntity livingEntity) {
        livingEntity.removeEffect(MobEffects.BLINDNESS);
        livingEntity.removeEffect(MobEffects.CONFUSION);
        livingEntity.removeEffect(MobEffects.DIG_SLOWDOWN);
        livingEntity.removeEffect(MobEffects.HUNGER);
        livingEntity.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        livingEntity.removeEffect(MobEffects.POISON);
        livingEntity.removeEffect(MobEffects.WEAKNESS);
        livingEntity.removeEffect(MobEffects.WITHER);
    }

    public static void reduceLungDamage(LivingEntity livingEntity) {
        var livingData = HbmAttachmentAccess.living(livingEntity);
        livingData.setAsbestos(0);
        livingData.setBlacklung(Math.min(livingData.getBlacklung(), MAX_LUNG_DAMAGE / 5));
    }
}
