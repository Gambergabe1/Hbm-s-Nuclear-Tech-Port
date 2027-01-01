package com.hbm.block.waste;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Locale;

/** Dead leaves that still hang on a tree. */
public class WasteLeavesBlock extends Block {
    public enum Wood implements StringRepresentable {
        OAK, SPRUCE, BIRCH, JUNGLE, ACACIA, DARK_OAK;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final MapCodec<WasteLeavesBlock> CODEC = simpleCodec(WasteLeavesBlock::new);
    private static final EnumProperty<Wood> WOOD = EnumProperty.create("variant", Wood.class);

    public WasteLeavesBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WOOD, Wood.OAK));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WOOD);
    }

    /** What is left of living leaves. */
    public BlockState stateFor(BlockState leaves) {
        Wood wood = leaves.is(Blocks.SPRUCE_LEAVES) ? Wood.SPRUCE
            : leaves.is(Blocks.BIRCH_LEAVES) || leaves.is(Blocks.CHERRY_LEAVES) ? Wood.BIRCH
            : leaves.is(Blocks.JUNGLE_LEAVES) || leaves.is(Blocks.MANGROVE_LEAVES) ? Wood.JUNGLE
            : leaves.is(Blocks.ACACIA_LEAVES) ? Wood.ACACIA
            : leaves.is(Blocks.DARK_OAK_LEAVES) ? Wood.DARK_OAK
            : Wood.OAK;
        return defaultBlockState().setValue(WOOD, wood);
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }
}
