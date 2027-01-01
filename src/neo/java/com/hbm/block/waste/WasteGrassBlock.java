package com.hbm.block.waste;

import com.hbm.HbmNuclearTech;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Grass that died of radiation. */
public class WasteGrassBlock extends BushBlock {
    public static final MapCodec<WasteGrassBlock> CODEC = simpleCodec(WasteGrassBlock::new);
    /** Soil that contaminated plants stand on. */
    static final TagKey<Block> GROUND = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "supports_waste_plants"));
    private static final VoxelShape SHAPE = box(1.6D, 0.0D, 1.6D, 14.4D, 12.8D, 14.4D);

    public WasteGrassBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(WasteBlock.SEVERITY, 0));
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WasteBlock.SEVERITY);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(GROUND) || super.mayPlaceOn(state, level, pos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
