package com.hbm.block;

import com.hbm.blockentity.FusionReactorBlockEntity;
import com.hbm.machine.StructureBlueprint;
import com.hbm.registry.HbmBlocks;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** A torus of magnets, 15 blocks wide, around a solenoid. The origin is right in the middle. */
public final class FusionReactorBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<FusionReactorBlock> CODEC = simpleCodec(FusionReactorBlock::new);
    private static final int RADIUS = 7;
    private static final int HALF_HEIGHT = 2;
    private static final BoundingBox BOUNDS = new BoundingBox(-RADIUS, -HALF_HEIGHT, -RADIUS, RADIUS, HALF_HEIGHT, RADIUS);
    private static final PartCoordinates COORDINATES = PartCoordinates.of(BOUNDS);

    /** The lower three layers of what it is built of; the upper two mirror them. Magnets, solenoid, engines and glass. */
    private static final String[][] PIECES = {
        {
            "...............",
            ".....MMMMM.....",
            "....MMMMMMM....",
            "...MM.....MM...",
            "..MM.......MM..",
            ".MM.........MM.",
            ".MM.........MM.",
            ".MM....E....MM.",
            ".MM.........MM.",
            ".MM.........MM.",
            "..MM.......MM..",
            "...MM.....MM...",
            "....MMMMMMM....",
            ".....MMMMM.....",
            "...............",
        },
        {
            "......MMM......",
            "....MM...MM....",
            "...M.......M...",
            "..M..MMMMM..M..",
            ".M..M.SSS.M..M.",
            ".M.M.S.S.S.M.M.",
            "M..MS..S..SM..M",
            "M..MSSSESSSM..M",
            "M..MS..S..SM..M",
            ".M.M.S.S.S.M.M.",
            ".M..M.SSS.M..M.",
            "..M..MMMMM..M..",
            "...M.......M...",
            "....MM...MM....",
            "......MMM......",
        },
        {
            "......MMM......",
            "....MM...MM....",
            "...G.......G...",
            "..G..MMMMM..G..",
            ".M..M.SSS.M..M.",
            ".M.M.S...S.M.M.",
            "M..MS.....SM..M",
            "M..MS..E..SM..M",
            "M..MS.....SM..M",
            ".M.M.S...S.M.M.",
            ".M..M.SSS.M..M.",
            "..G..MMMMM..G..",
            "...G.......G...",
            "....MM...MM....",
            "......MMM......",
        },
    };
    /** The blocks that the finished reactor fills, in the same order. */
    private static final String[][] FILLED = {
        {
            "...............",
            ".....#####.....",
            "....#######....",
            "...##.....##...",
            "..##.......##..",
            ".##.........##.",
            ".##.........##.",
            ".##....#....##.",
            ".##.........##.",
            ".##.........##.",
            "..##.......##..",
            "...##.....##...",
            "....#######....",
            ".....#####.....",
            "...............",
        },
        {
            "......###......",
            "....#######....",
            "...#########...",
            "..###########..",
            ".####.###.####.",
            ".###.#...#.###.",
            "#####.....#####",
            "#####..#..#####",
            "#####.....#####",
            ".###.#...#.###.",
            ".####.###.####.",
            "..###########..",
            "...#########...",
            "....#######....",
            "......###......",
        },
        {
            "......###......",
            "....#######....",
            "...#########...",
            "..###########..",
            ".#############.",
            ".#############.",
            "###############",
            "###############",
            "###############",
            ".#############.",
            ".#############.",
            "..###########..",
            "...#########...",
            "....#######....",
            "......###......",
        },
    };

    public static final StructureBlueprint BLUEPRINT = new StructureBlueprint(pieces(), HbmBlocks.ITER, new Vec3i(0, HALF_HEIGHT, 0));

    public FusionReactorBlock(Properties properties) {
        super(properties);
    }

    private static char symbolAt(String[][] layers, Vec3i offset) {
        return layers[HALF_HEIGHT - Math.abs(offset.getY())][offset.getZ() + RADIUS].charAt(offset.getX() + RADIUS);
    }

    private static Map<Vec3i, Supplier<? extends Block>> pieces() {
        Map<Vec3i, Supplier<? extends Block>> pieces = new HashMap<>();
        for (BlockPos pos : BlockPos.betweenClosed(-RADIUS, -HALF_HEIGHT, -RADIUS, RADIUS, HALF_HEIGHT, RADIUS)) {
            Supplier<? extends Block> piece = switch (symbolAt(PIECES, pos)) {
                case 'M' -> HbmBlocks.FUSION_CONDUCTOR;
                case 'S' -> HbmBlocks.FUSION_CENTER;
                case 'E' -> HbmBlocks.FUSION_MOTOR;
                case 'G' -> HbmBlocks.REINFORCED_GLASS;
                default -> null;
            };
            Vec3i fromCore = pos.above(HALF_HEIGHT).immutable();
            if (piece != null && !fromCore.equals(Vec3i.ZERO)) {
                pieces.put(fromCore, piece);
            }
        }
        return Map.copyOf(pieces);
    }

    @Override
    protected MapCodec<FusionReactorBlock> codec() {
        return CODEC;
    }

    @Override
    protected BoundingBox bounds() {
        return BOUNDS;
    }

    @Override
    protected PartCoordinates coordinates() {
        return COORDINATES;
    }

    @Override
    protected Vec3i anchor() {
        return new Vec3i(0, -HALF_HEIGHT, 1 - RADIUS);
    }

    @Override
    protected boolean fills(Vec3i offset) {
        return symbolAt(FILLED, offset) != '.';
    }

    /** The ends of the solenoid and a ring of sixteen blocks around them. */
    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        int near = Math.min(Math.abs(offset.getX()), Math.abs(offset.getZ()));
        int far = Math.max(Math.abs(offset.getX()), Math.abs(offset.getZ()));
        return Math.abs(offset.getY()) == HALF_HEIGHT
            && (far == 0 || far == 5 && (near == 0 || near == 2) || far == 4 && near == 4);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new FusionReactorBlockEntity(pos, state);
    }
}
