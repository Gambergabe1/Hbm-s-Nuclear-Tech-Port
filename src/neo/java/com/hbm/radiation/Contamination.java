package com.hbm.radiation;

import com.hbm.block.waste.SellafiteBlock;
import com.hbm.block.waste.WasteBlock;
import com.hbm.block.waste.WasteLeavesBlock;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.common.Tags;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/** What radiation turns the world into, and how the results irradiate it in turn. */
public final class Contamination {
    /** Ruining a landscape block by block must not set off an avalanche of neighbour updates. */
    public static final int UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    private static final float CHUNK_SHARE = 0.1F;
    private static final int TRINITITE_CHANCE = 60;

    /** From slaked to corium. */
    private static final List<Supplier<? extends SellafiteBlock>> SELLAFITE = List.of(
        HbmBlocks.SELLAFIELD_SLAKED,
        HbmBlocks.SELLAFIELD_0,
        HbmBlocks.SELLAFIELD_1,
        HbmBlocks.SELLAFIELD_2,
        HbmBlocks.SELLAFIELD_3,
        HbmBlocks.SELLAFIELD_4,
        HbmBlocks.SELLAFIELD_CORE
    );

    private Contamination() {
    }

    /** Raises the radiation of a chunk until it has as much as the block gives off. */
    public static void irradiateChunk(ServerLevel level, BlockPos pos, BlockState state) {
        float radiation = HbmDataMaps.hazards(state.getBlock().asItem().getDefaultInstance()).radiation();
        if (state.hasProperty(WasteBlock.SEVERITY)) {
            radiation *= state.getValue(WasteBlock.SEVERITY) + 1;
        }
        if (radiation > 0.0F) {
            ChunkRadiation.increase(level, pos, radiation * CHUNK_SHARE, radiation);
        }
    }

    /** Contaminates all soil and plants around a place, with a ragged edge. */
    public static void spoil(ServerLevel level, BlockPos center, int radius) {
        int edge = radius * radius / 5;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            if (pos.distSqr(center) <= radius * radius - level.random.nextInt(edge + 1)) {
                BlockState state = wither(level.getBlockState(pos), level.random);
                if (state != null) {
                    level.setBlock(pos, state, UPDATE_FLAGS);
                }
            }
        }
    }

    /** What stone melts into, from 0 for slaked to 6 for corium. */
    public static BlockState sellafite(int severity, RandomSource random) {
        return SELLAFITE.get(severity).get().randomState(random);
    }

    /** Fallout on sellafite makes it hotter; null for any other block. */
    @Nullable
    public static BlockState heatSellafite(BlockState state, RandomSource random) {
        for (int i = 0; i < SELLAFITE.size() - 1; i++) {
            if (state.is(SELLAFITE.get(i).get())) {
                return sellafite(i + 1, random);
            }
        }
        return null;
    }

    public static BlockState leaves(BlockState leaves) {
        return ((WasteLeavesBlock) HbmBlocks.WASTE_LEAVES.get()).stateFor(leaves);
    }

    public static BlockState log(BlockState log) {
        BlockState waste = HbmBlocks.WASTE_LOG.get().defaultBlockState();
        return log.hasProperty(RotatedPillarBlock.AXIS) ? waste.setValue(RotatedPillarBlock.AXIS, log.getValue(RotatedPillarBlock.AXIS)) : waste;
    }

    public static BlockState withSeverity(Block block, int severity) {
        return block.defaultBlockState().setValue(WasteBlock.SEVERITY, severity);
    }

    /** The contaminated form of soil, sand, sandstone, terracotta, snow and ice; null for anything else. */
    @Nullable
    public static BlockState ground(BlockState state, int severity, RandomSource random) {
        if (state.is(Blocks.ICE)) {
            return HbmBlocks.WASTE_ICE.get().defaultBlockState();
        }
        Block waste;
        if (state.is(Blocks.GRASS_BLOCK)) {
            waste = HbmBlocks.WASTE_EARTH.get();
        } else if (state.is(Blocks.DIRT) || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.FARMLAND) || state.is(Blocks.DIRT_PATH)) {
            waste = HbmBlocks.WASTE_DIRT.get();
        } else if (state.is(Blocks.COARSE_DIRT) || state.is(Blocks.GRAVEL)) {
            waste = HbmBlocks.WASTE_GRAVEL.get();
        } else if (state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM)) {
            waste = HbmBlocks.WASTE_MYCELIUM.get();
        } else if (state.is(Blocks.SAND)) {
            waste = (random.nextInt(TRINITITE_CHANCE) == 0 ? HbmBlocks.WASTE_TRINITITE : HbmBlocks.WASTE_SAND).get();
        } else if (state.is(Blocks.RED_SAND)) {
            waste = (random.nextInt(TRINITITE_CHANCE) == 0 ? HbmBlocks.WASTE_TRINITITE_RED : HbmBlocks.WASTE_SAND_RED).get();
        } else if (state.is(Blocks.SANDSTONE)) {
            waste = HbmBlocks.WASTE_SANDSTONE.get();
        } else if (state.is(Blocks.RED_SANDSTONE)) {
            waste = HbmBlocks.WASTE_SANDSTONE_RED.get();
        } else if (state.is(BlockTags.TERRACOTTA)) {
            waste = HbmBlocks.WASTE_TERRACOTTA.get();
        } else if (state.is(Blocks.SNOW)) {
            waste = HbmBlocks.WASTE_SNOW.get();
        } else if (state.is(Blocks.SNOW_BLOCK)) {
            waste = HbmBlocks.WASTE_SNOW_BLOCK.get();
        } else {
            return null;
        }
        return withSeverity(waste, severity);
    }

    /** What radiation alone does to the surface over time; null if it leaves the block as it is. */
    @Nullable
    static BlockState wither(BlockState state, RandomSource random) {
        if (state.isAir()) {
            return null;
        }
        BlockState ground = ground(state, 0, random);
        if (ground != null) {
            return ground;
        }
        if (isPlant(state)) {
            return plant(state, 0);
        }
        if (state.is(HbmBlocks.WASTE_LEAVES.get())) {
            return random.nextInt(8) == 0 ? Blocks.AIR.defaultBlockState() : null;
        }
        return state.is(BlockTags.LEAVES) ? leaves(state) : null;
    }

    /** A plant with two halves collapses into one. */
    public static BlockState plant(BlockState state, int severity) {
        boolean upperHalf = state.hasProperty(DoublePlantBlock.HALF) && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER;
        return upperHalf ? Blocks.AIR.defaultBlockState() : withSeverity(HbmBlocks.WASTE_GRASS_TALL.get(), severity);
    }

    /** Living plants apart from mushrooms and those that are dead already. */
    public static boolean isPlant(BlockState state) {
        return state.getBlock() instanceof BushBlock && !state.is(HbmBlocks.MUSH.get()) && !state.is(HbmBlocks.WASTE_GRASS_TALL.get())
            && !state.is(Blocks.BROWN_MUSHROOM) && !state.is(Blocks.RED_MUSHROOM) && state.getFluidState().isEmpty();
    }

    public static boolean isStone(BlockState state) {
        return state.is(Tags.Blocks.STONES) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.COBBLED_DEEPSLATE);
    }
}
