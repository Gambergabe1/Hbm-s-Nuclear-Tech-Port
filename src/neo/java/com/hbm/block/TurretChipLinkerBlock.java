package com.hbm.block;

import com.hbm.blockentity.TurretChipLinkerBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class TurretChipLinkerBlock extends AbstractMachineBlock {
    public static final MapCodec<TurretChipLinkerBlock> CODEC = simpleCodec(TurretChipLinkerBlock::new);

    public TurretChipLinkerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<TurretChipLinkerBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TurretChipLinkerBlockEntity(pos, state);
    }
}
