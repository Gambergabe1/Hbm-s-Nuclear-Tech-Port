package com.hbm.block;

import com.hbm.blockentity.DecontaminatorBlockEntity;
import com.hbm.registry.HbmBlockEntityTypes;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/** Cleans whoever stands on it or next to it. */
public final class DecontaminatorBlock extends BaseEntityBlock {
    private final float radiation;
    private final float digamma;

    /**
     * @param radiation how many RAD it removes per tick
     * @param digamma   how many DRX it removes per tick
     */
    public DecontaminatorBlock(float radiation, float digamma, Properties properties) {
        super(properties);
        this.radiation = radiation;
        this.digamma = digamma;
    }

    public float radiation() {
        return radiation;
    }

    public float digamma() {
        return digamma;
    }

    @Override
    protected MapCodec<DecontaminatorBlock> codec() {
        return simpleCodec(properties -> new DecontaminatorBlock(radiation, digamma, properties));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DecontaminatorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide ? null : createTickerHelper(blockEntityType, HbmBlockEntityTypes.DECONTAMINATOR.get(), DecontaminatorBlockEntity::tick);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 0.0D, 0.1D, 0.0D);
    }
}
