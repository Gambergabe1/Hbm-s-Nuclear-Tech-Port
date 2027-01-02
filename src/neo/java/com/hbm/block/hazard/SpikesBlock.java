package com.hbm.block.hazard;

import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Harmless to walk through, but deadly to fall into. */
public final class SpikesBlock extends Block {
    private static final double FALLING = -0.1D;
    private static final float DAMAGE = 100.0F;

    public SpikesBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity && entity.getKnownMovement().y < FALLING
            && entity.hurt(level.damageSources().source(HbmDamageTypes.SPIKES), DAMAGE)) {
            level.playSound(null, pos, HbmSoundEvents.ENTITY_SLICER, SoundSource.HOSTILE, 1.0F, 1.0F);
        }
    }
}
