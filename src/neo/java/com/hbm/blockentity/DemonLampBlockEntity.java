package com.hbm.blockentity;

import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.util.HbmEffectUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class DemonLampBlockEntity extends BlockEntity {
    private static final double RANGE = 25.0D;
    private static final float RADS = 100_000.0F;
    private static final double BURN_RANGE = 2.0D;
    private static final float BURN = 100.0F;

    public DemonLampBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.LAMP_DEMON.get(), pos, state);
    }

    public static void shine(ServerLevel level, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(pos);
        HbmEffectUtil.irradiateUnprotected(level, center, RANGE, RADS);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(BURN_RANGE), LivingEntity::isAlive)) {
            if (target.getEyePosition().distanceToSqr(center) < BURN_RANGE * BURN_RANGE) {
                target.hurt(level.damageSources().inFire(), BURN);
            }
        }
    }
}
