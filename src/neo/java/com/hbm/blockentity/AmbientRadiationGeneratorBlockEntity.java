package com.hbm.blockentity;

import com.hbm.radiation.ChunkRadiation;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Turns the contamination of the chunk into power, and uses it up. */
public final class AmbientRadiationGeneratorBlockEntity extends AbstractPassiveGeneratorBlockEntity {
    private static final int MAX_POWER = 500;
    private static final float ABSORBED = 5.0F;

    public AmbientRadiationGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.MACHINE_AMGEN.get(), pos, state, MAX_POWER);
    }

    @Override
    protected int production() {
        int power = (int) Math.min(ChunkRadiation.at(level, worldPosition), MAX_POWER);
        if (power > 0 && level instanceof ServerLevel serverLevel) {
            ChunkRadiation.decrease(serverLevel, worldPosition, ABSORBED);
        }
        return power;
    }
}
