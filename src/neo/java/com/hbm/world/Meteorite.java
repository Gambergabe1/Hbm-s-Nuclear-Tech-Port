package com.hbm.world;

import java.util.List;
import java.util.Map;

import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/** What is left of a meteor: layers of meteorite around a core. Which ores there are is up to a data map. */
public final class Meteorite {
    private static final float UNBREAKABLE = 1_000_000.0F;
    private static final float DAMAGE = 1000.0F;
    private static final double DAMAGE_RANGE = 7.5D;

    /** Each of these is made of boxes, given by how far they reach along the axes, in any order. */
    private enum Shape {
        CORE(new int[][] {{0, 0, 0}}),
        SMALL_STAR(new int[][] {{1, 0, 0}}),
        CUBE(new int[][] {{1, 1, 1}}),
        STAR(new int[][] {{1, 1, 1}, {2, 0, 0}}),
        SPHERE(new int[][] {{2, 1, 1}}),
        LARGE_SPHERE(new int[][] {{3, 1, 1}, {2, 2, 1}});

        private final int[][] boxes;

        Shape(int[][] boxes) {
            this.boxes = boxes;
        }

        private boolean contains(int x, int y, int z) {
            int longest = Math.max(x, Math.max(y, z));
            int shortest = Math.min(x, Math.min(y, z));
            int middle = x + y + z - longest - shortest;
            for (int[] box : boxes) {
                if (longest <= box[0] && middle <= box[1] && shortest <= box[2]) {
                    return true;
                }
            }
            return false;
        }

        private int reach() {
            return boxes[boxes.length - 1][0] > boxes[0][0] ? boxes[boxes.length - 1][0] : boxes[0][0];
        }
    }

    private Meteorite() {
    }

    public static void land(ServerLevel level, BlockPos pos) {
        for (Entity entity : level.getEntities((Entity) null, new AABB(pos).inflate(DAMAGE_RANGE), Entity::isAlive)) {
            entity.hurt(level.damageSources().source(HbmDamageTypes.METEORITE), DAMAGE);
        }
        BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
        generate(level, ground, level.random);
    }

    private static void generate(ServerLevel level, BlockPos center, RandomSource random) {
        SimpleWeightedRandomList<Block> ores = ores();
        int hull = random.nextInt(4);
        SimpleWeightedRandomList<Block> hullBlocks = switch (hull) {
            case 0 -> only(HbmBlocks.BLOCK_METEOR_MOLTEN.get());
            case 1 -> only(HbmBlocks.BLOCK_METEOR_COBBLE.get());
            case 2 -> withTreasure();
            default -> mix(HbmBlocks.BLOCK_METEOR_MOLTEN.get(), HbmBlocks.BLOCK_METEOR_BROKEN.get());
        };
        SimpleWeightedRandomList<Block> smallCore = switch (random.nextInt(3)) {
            case 0 -> only(HbmBlocks.BLOCK_METEOR.get());
            case 1 -> only(HbmBlocks.BLOCK_METEOR_TREASURE.get());
            default -> mix(HbmBlocks.BLOCK_METEOR_TREASURE.get(), HbmBlocks.BLOCK_METEOR.get());
        };
        int size = random.nextInt(3);
        if (size == 0) {
            fill(level, center, Shape.CUBE, hullBlocks, random);
            fill(level, center, Shape.CORE, smallCore, random);
            return;
        }

        int outerKind = hull == 2 ? 1 + random.nextInt(2) : hull == 3 ? 2 : 0;
        int innerKind = random.nextInt(hull == 0 ? 3 : 2);
        SimpleWeightedRandomList<Block> outer = switch (outerKind) {
            case 0 -> only(HbmBlocks.BLOCK_METEOR_COBBLE.get());
            case 1 -> withTreasure();
            default -> mix(HbmBlocks.BLOCK_METEOR_COBBLE.get(), HbmBlocks.BLOCK_METEOR_BROKEN.get());
        };
        SimpleWeightedRandomList<Block> inner = switch (innerKind) {
            case 0 -> withTreasure();
            case 1 -> only(HbmBlocks.BLOCK_METEOR_BROKEN.get());
            default -> only(HbmBlocks.BLOCK_METEOR_COBBLE.get());
        };
        SimpleWeightedRandomList<Block> core = innerKind > 0 ? ores : only((random.nextBoolean() ? HbmBlocks.BLOCK_METEOR : HbmBlocks.BLOCK_METEOR_TREASURE).get());

        List<Map.Entry<Shape, SimpleWeightedRandomList<Block>>> layers = size == 1
            ? switch (random.nextInt(6)) {
                case 0 -> List.of(Map.entry(Shape.SPHERE, hullBlocks), Map.entry(Shape.CORE, smallCore));
                case 1 -> List.of(Map.entry(Shape.SPHERE, hullBlocks), Map.entry(Shape.SMALL_STAR, outer), Map.entry(Shape.CORE, core));
                case 2 -> List.of(Map.entry(Shape.SPHERE, hullBlocks), Map.entry(Shape.CUBE, outer), Map.entry(Shape.CORE, core));
                case 3 -> List.of(Map.entry(Shape.SPHERE, hullBlocks), Map.entry(Shape.CUBE, outer), Map.entry(Shape.SMALL_STAR, inner), Map.entry(Shape.CORE, core));
                case 4 -> List.of(Map.entry(Shape.SPHERE, hullBlocks), Map.entry(Shape.CUBE, inner), Map.entry(Shape.CORE, core));
                default -> List.of(Map.entry(Shape.SPHERE, hullBlocks), Map.entry(Shape.CUBE, inner), Map.entry(Shape.SMALL_STAR, ores), Map.entry(Shape.CORE, core));
            }
            : switch (random.nextInt(5)) {
                case 0 -> List.of(Map.entry(Shape.LARGE_SPHERE, hullBlocks), Map.entry(Shape.STAR, outer), Map.entry(Shape.SMALL_STAR, inner), Map.entry(Shape.CORE, core));
                case 1 -> List.of(Map.entry(Shape.LARGE_SPHERE, hullBlocks), Map.entry(Shape.SPHERE, outer), Map.entry(Shape.SMALL_STAR, inner), Map.entry(Shape.CORE, core));
                case 2 -> List.of(Map.entry(Shape.LARGE_SPHERE, hullBlocks), Map.entry(Shape.SPHERE, outer), Map.entry(Shape.CUBE, inner), Map.entry(Shape.CORE, core));
                case 3 -> List.of(Map.entry(Shape.LARGE_SPHERE, hullBlocks), Map.entry(Shape.SPHERE, outer), Map.entry(Shape.CUBE, inner), Map.entry(Shape.SMALL_STAR, ores), Map.entry(Shape.CORE, core));
                default -> List.of(Map.entry(Shape.LARGE_SPHERE, hullBlocks), Map.entry(Shape.SPHERE, outer), Map.entry(Shape.STAR, inner), Map.entry(Shape.SMALL_STAR, ores), Map.entry(Shape.CORE, core));
            };
        layers.forEach(layer -> fill(level, center, layer.getKey(), layer.getValue(), random));
    }

    private static void fill(ServerLevel level, BlockPos center, Shape shape, SimpleWeightedRandomList<Block> blocks, RandomSource random) {
        int reach = shape.reach();
        for (BlockPos pos : BlockPos.withinManhattan(center, reach, reach, reach)) {
            if (shape.contains(Math.abs(pos.getX() - center.getX()), Math.abs(pos.getY() - center.getY()), Math.abs(pos.getZ() - center.getZ()))
                && level.getBlockState(pos).getBlock().getExplosionResistance() < UNBREAKABLE) {
                BlockState state = blocks.getRandomValue(random).orElse(HbmBlocks.BLOCK_METEOR.get()).defaultBlockState();
                level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            }
        }
    }

    private static SimpleWeightedRandomList<Block> ores() {
        SimpleWeightedRandomList.Builder<Block> ores = SimpleWeightedRandomList.builder();
        for (Map.Entry<ResourceKey<Block>, Integer> ore : BuiltInRegistries.BLOCK.getDataMap(HbmDataMaps.METEORITE_ORES).entrySet()) {
            ores.add(BuiltInRegistries.BLOCK.getOrThrow(ore.getKey()), ore.getValue());
        }
        return ores.build();
    }

    private static SimpleWeightedRandomList<Block> only(Block block) {
        return SimpleWeightedRandomList.single(block);
    }

    private static SimpleWeightedRandomList<Block> mix(Block first, Block second) {
        return SimpleWeightedRandomList.<Block>builder().add(first, 1).add(second, 1).build();
    }

    private static SimpleWeightedRandomList<Block> withTreasure() {
        return SimpleWeightedRandomList.<Block>builder().add(HbmBlocks.BLOCK_METEOR_BROKEN.get(), 99).add(HbmBlocks.BLOCK_METEOR_TREASURE.get(), 1).build();
    }
}
