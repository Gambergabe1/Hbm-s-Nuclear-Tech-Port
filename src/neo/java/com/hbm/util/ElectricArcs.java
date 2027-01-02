package com.hbm.util;

import com.hbm.armor.ArmorModSlot;
import com.hbm.armor.HbmArmorUtil;
import com.hbm.entity.mob.CyberCrabEntity;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import javax.annotation.Nullable;

/** Lightning that jumps to everything alive in reach, except for cats. */
public final class ElectricArcs {
    private static final float MIN_DAMAGE = 3.0F;
    private static final float MAX_DAMAGE = 20.0F;

    private ElectricArcs() {
    }

    /** The same on both sides, so that the client can draw the arcs. */
    public static List<LivingEntity> targets(Level level, Vec3 from, double range, @Nullable Entity source) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(from, from).inflate(range), entity -> {
            Vec3 center = entity.getBoundingBox().getCenter();
            return entity != source && entity.isAlive() && !(entity instanceof Cat) && !(entity instanceof Ocelot) && EntitySelector.NO_SPECTATORS.test(entity)
                && center.distanceToSqr(from) <= range * range
                && level.clip(new ClipContext(from, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)).getType() == HitResult.Type.MISS;
        });
    }

    /** Hurts whatever is not made for it, and charges whatever is. */
    public static void strike(ServerLevel level, Vec3 from, double range, @Nullable Entity source) {
        List<LivingEntity> targets = targets(level, from, range, source);
        for (LivingEntity target : targets) {
            if (target instanceof CyberCrabEntity crab) {
                crab.heal(crab.charge());
                continue;
            }
            float damage = Mth.clamp(0.5F * target.getMaxHealth() / targets.size(), MIN_DAMAGE, MAX_DAMAGE);
            if (!isInsulated(target) && target.hurt(level.damageSources().source(HbmDamageTypes.ELECTRICITY, source), damage)) {
                level.playSound(null, target.getX(), target.getY(), target.getZ(), HbmSoundEvents.WEAPON_TESLA, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            if (target instanceof Creeper creeper && creeper.isAlive() && !creeper.isPowered()) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(creeper.position());
                    creeper.thunderHit(level, bolt);
                }
            }
        }
    }

    /** Needs four pieces that conduct, or that do not conduct at all. */
    private static boolean isInsulated(LivingEntity target) {
        if (!(target instanceof Player player)) {
            return false;
        }
        for (ItemStack piece : player.getInventory().armor) {
            if (piece.isEmpty() || !piece.is(HbmTags.FARADAY_ARMOR) && HbmArmorUtil.getInstalledArmorMod(piece, ArmorModSlot.CLADDING).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
