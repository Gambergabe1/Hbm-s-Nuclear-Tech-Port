package com.hbm.block;

import com.hbm.blockentity.WatzBlockEntity;
import com.hbm.machine.StructureBlueprint;
import com.hbm.registry.HbmBlocks;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** A segment of a Watz reactor, which can be stacked. The origin is in the middle of the lowest layer. */
public final class WatzBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<WatzBlock> CODEC = simpleCodec(WatzBlock::new);
    public static final int HEIGHT = 3;
    private static final int RADIUS = 3;
    private static final int PORT_DISTANCE = 2;
    private static final BoundingBox BOUNDS = new BoundingBox(-RADIUS, 0, -RADIUS, RADIUS, HEIGHT - 1, RADIUS);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);
    /** One layer of it. Casing, reaction chambers and coolers; the core is in the middle of the lowest layer. */
    private static final String[] PIECES = {
        "..WWW..",
        ".WCECW.",
        "WCEEECW",
        "WEECEEW",
        "WCEEECW",
        ".WCECW.",
        "..WWW..",
    };
    public static final StructureBlueprint BLUEPRINT = new StructureBlueprint(pieces(), HbmBlocks.WATZ, Vec3i.ZERO);

    public WatzBlock(Properties properties) {
        super(properties);
    }

    private static char symbolAt(Vec3i offset) {
        return PIECES[offset.getZ() + RADIUS].charAt(offset.getX() + RADIUS);
    }

    private static Map<Vec3i, Supplier<? extends Block>> pieces() {
        Map<Vec3i, Supplier<? extends Block>> pieces = new HashMap<>();
        for (BlockPos pos : BlockPos.betweenClosed(-RADIUS, 0, -RADIUS, RADIUS, HEIGHT - 1, RADIUS)) {
            Supplier<? extends Block> piece = switch (symbolAt(pos)) {
                case 'W' -> HbmBlocks.WATZ_CASING_TOOLED;
                case 'C' -> HbmBlocks.WATZ_COOLER;
                case 'E' -> HbmBlocks.WATZ_ELEMENT;
                default -> null;
            };
            if (piece != null && !pos.equals(BlockPos.ZERO)) {
                pieces.put(pos.immutable(), piece);
            }
        }
        return Map.copyOf(pieces);
    }

    @Override
    protected MapCodec<WatzBlock> codec() {
        return CODEC;
    }

    @Override
    protected BoundingBox bounds() {
        return BOUNDS;
    }

    @Override
    protected IntegerProperty partProperty() {
        return PART;
    }

    @Override
    protected Vec3i anchor() {
        return new Vec3i(0, 0, -RADIUS);
    }

    @Override
    protected boolean fills(Vec3i offset) {
        return symbolAt(offset) != '.';
    }

    /** Five blocks each at the top and at the bottom. */
    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        int distance = Math.abs(offset.getX()) + Math.abs(offset.getZ());
        return offset.getY() != 1 && (distance == 0 || distance == PORT_DISTANCE && (offset.getX() == 0 || offset.getZ() == 0));
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new WatzBlockEntity(pos, state);
    }
}
