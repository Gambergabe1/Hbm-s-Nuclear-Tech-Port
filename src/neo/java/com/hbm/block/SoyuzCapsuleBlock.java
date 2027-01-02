package com.hbm.block;

import com.hbm.blockentity.SoyuzCapsuleBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** What a Soyuz brought. */
public final class SoyuzCapsuleBlock extends AbstractMachineBlock {
    public static final MapCodec<SoyuzCapsuleBlock> CODEC = simpleCodec(SoyuzCapsuleBlock::new);
    /** Has been there for a long time. */
    public static final BooleanProperty RUSTY = BooleanProperty.create("rusty");

    public SoyuzCapsuleBlock(Properties properties) {
        super(properties.noOcclusion(), true);
        registerDefaultState(stateDefinition.any().setValue(RUSTY, false));
    }

    @Override
    protected MapCodec<SoyuzCapsuleBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RUSTY);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SoyuzCapsuleBlockEntity(pos, state);
    }
}
