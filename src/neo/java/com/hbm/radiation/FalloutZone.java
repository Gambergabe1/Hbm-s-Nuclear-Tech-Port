package com.hbm.radiation;

import com.hbm.block.waste.WasteBlock;
import com.hbm.registry.HbmBlocks;

import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/** What the fallout of one explosion does to blocks, depending on how far away they are. */
public final class FalloutZone {
    /** Shares of the range, from the faint rim to the spot right below the bomb. */
    private static final double[] BURIED = {0.84D, 0.74D, 0.64D, 0.54D, 0.44D, 0.34D, 0.24D, 0.05D};
    private static final double[] SURFACE = {0.8D, 0.65D, 0.5D, 0.4D, 0.3D, 0.2D, 0.1D, 0.05D};
    private static final int SCHRABIDIUM_CHANCE = 100;
    private static final int BROKEN_BRICK_CHANCE = 80;
    private static final double ASH_DENSITY = 0.05D;

    private final double range;
    private final double[] shares;
    private final RandomSource random;

    private FalloutZone(double range, double[] shares, RandomSource random) {
        this.range = range;
        this.shares = shares;
        this.random = random;
    }

    public static FalloutZone buried(double range, RandomSource random) {
        return new FalloutZone(range, BURIED, random);
    }

    public static FalloutZone surface(double range, RandomSource random) {
        return new FalloutZone(range, SURFACE, random);
    }

    private double edge(int index) {
        return shares[index] * range;
    }

    /** Beyond the rim, only ever fewer columns are hit. */
    public boolean hits(double distance) {
        return distance <= edge(0) || random.nextDouble() <= 0.05D + 5.0D * edge(0) / distance - 4.0D;
    }

    /** From 0 near the rim to {@link WasteBlock#MAX_SEVERITY} in the middle. */
    public int severity(double distance) {
        for (int i = 1; i <= WasteBlock.MAX_SEVERITY; i++) {
            if (distance > edge(i)) {
                return i - 1;
            }
        }
        return WasteBlock.MAX_SEVERITY;
    }

    private int blurredSeverity(double distance, double blur) {
        return severity(distance * (1.0D + random.nextDouble() * blur));
    }

    public boolean dropsAsh(double distance) {
        double share = distance / edge(0);
        return Math.abs(random.nextGaussian() * share * share) < ASH_DENSITY && random.nextDouble() < ASH_DENSITY;
    }

    public BlockState ash(double distance) {
        return Contamination.withSeverity(HbmBlocks.FALLOUT.get(), blurredSeverity(distance, 0.2D));
    }

    /**
     * What becomes of a block.
     *
     * @param maxSeverity how hot stone may get at most
     * @return null if it stays as it is
     */
    @Nullable
    public BlockState convert(BlockState state, double distance, int maxSeverity) {
        if (Contamination.isStone(state)) {
            return Contamination.sellafite(Math.min(maxSeverity, blurredSeverity(distance, 0.1D)), random);
        }
        BlockState ground = Contamination.ground(state, blurredSeverity(distance, 0.2D), random);
        if (ground != null) {
            return ground;
        }
        if (state.is(HbmBlocks.WASTE_LEAVES.get())) {
            return distance > edge(1) ? null : Blocks.AIR.defaultBlockState();
        }
        if (state.is(BlockTags.LEAVES)) {
            return distance > edge(1) ? Contamination.leaves(state) : Blocks.AIR.defaultBlockState();
        }
        if (Contamination.isPlant(state)) {
            return Contamination.plant(state, blurredSeverity(distance, 0.2D));
        }
        if (state.is(Blocks.VINE)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (state.is(Blocks.CLAY)) {
            return Blocks.TERRACOTTA.defaultBlockState();
        }
        if (state.is(Blocks.MOSSY_COBBLESTONE)) {
            return Blocks.COAL_ORE.defaultBlockState();
        }
        if (state.is(Blocks.BROWN_MUSHROOM) || state.is(Blocks.RED_MUSHROOM)) {
            return distance < edge(0) ? HbmBlocks.MUSH.get().defaultBlockState() : null;
        }
        if (state.getBlock() instanceof HugeMushroomBlock) {
            Block mushroom = (state.is(Blocks.MUSHROOM_STEM) ? HbmBlocks.MUSH_BLOCK_STEM : HbmBlocks.MUSH_BLOCK).get();
            return distance < edge(0) ? mushroom.defaultBlockState() : null;
        }
        if (distance < edge(1)) {
            if (state.is(HbmBlocks.WASTE_LOG.get()) || state.is(HbmBlocks.WASTE_PLANKS.get())) {
                return null;
            }
            if (state.is(BlockTags.LOGS)) {
                return Contamination.log(state);
            }
            if (state.is(BlockTags.PLANKS)) {
                return HbmBlocks.WASTE_PLANKS.get().defaultBlockState();
            }
        }
        if (state.is(HbmBlocks.BRICK_CONCRETE.get())) {
            return random.nextInt(BROKEN_BRICK_CHANCE) == 0 ? HbmBlocks.BRICK_CONCRETE_BROKEN.get().defaultBlockState() : null;
        }
        BlockState ore = ore(state, distance);
        return ore != null ? ore : Contamination.heatSellafite(state, random);
    }

    @Nullable
    private BlockState ore(BlockState state, double distance) {
        if (state.is(Blocks.COAL_ORE) && distance < edge(5)) {
            int luck = random.nextInt(150);
            return luck < 7 ? Blocks.DIAMOND_ORE.defaultBlockState() : luck < 10 ? Blocks.EMERALD_ORE.defaultBlockState() : null;
        }
        if (state.is(HbmBlocks.ORE_URANIUM.get()) && distance <= edge(5)) {
            return uranium(HbmBlocks.ORE_SCHRABIDIUM.get(), HbmBlocks.ORE_URANIUM_SCORCHED.get(), distance < edge(7));
        }
        if (state.is(HbmBlocks.ORE_NETHER_URANIUM.get()) && distance <= edge(5)) {
            return uranium(HbmBlocks.ORE_NETHER_SCHRABIDIUM.get(), HbmBlocks.ORE_NETHER_URANIUM_SCORCHED.get(), false);
        }
        if (state.is(HbmBlocks.ORE_GNEISS_URANIUM.get()) && distance <= edge(4)) {
            return uranium(HbmBlocks.ORE_GNEISS_SCHRABIDIUM.get(), HbmBlocks.ORE_GNEISS_URANIUM_SCORCHED.get(), false);
        }
        return null;
    }

    private BlockState uranium(Block schrabidium, Block scorched, boolean groundZero) {
        return (groundZero || random.nextInt(SCHRABIDIUM_CHANCE) == 0 ? schrabidium : scorched).defaultBlockState();
    }
}
