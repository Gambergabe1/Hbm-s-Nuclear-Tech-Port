package com.hbm.block;

import com.hbm.blockentity.SolarMirrorBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Reflects sunlight to a {@link SolarBoilerBlock}. */
public final class SolarMirrorBlock extends BaseEntityBlock {
    public static final MapCodec<SolarMirrorBlock> CODEC = simpleCodec(SolarMirrorBlock::new);

    public SolarMirrorBlock(Properties properties) {
        super(properties.noOcclusion());
    }

    @Override
    protected MapCodec<SolarMirrorBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SolarMirrorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (serverLevel, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof SolarMirrorBlockEntity mirror) {
                mirror.serverTick();
            }
        };
    }
}
