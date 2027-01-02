package com.hbm.block.furnace;

import com.hbm.block.AbstractLitFacingMachineBlock;
import com.hbm.blockentity.furnace.NuclearFurnaceBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/** Burns nuclear fuel. */
public final class NuclearFurnaceBlock extends AbstractLitFacingMachineBlock {
    public static final MapCodec<NuclearFurnaceBlock> CODEC = simpleCodec(NuclearFurnaceBlock::new);

    public NuclearFurnaceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<NuclearFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            addFrontParticles(state, level, pos, random, 0.0D, ParticleTypes.SMOKE, ParticleTypes.FLAME);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NuclearFurnaceBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return machineTicker(level);
    }
}
