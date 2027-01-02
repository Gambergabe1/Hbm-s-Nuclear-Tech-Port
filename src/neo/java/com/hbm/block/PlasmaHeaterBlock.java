package com.hbm.block;

import com.hbm.blockentity.PlasmaHeaterBlockEntity;
import com.hbm.machine.StructureBlueprint;
import com.hbm.registry.HbmBlocks;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.Map;
import java.util.stream.Collectors;

/** Faces away from the fusion reactor that it fires plasma into, as all connections are on its back. */
public final class PlasmaHeaterBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<PlasmaHeaterBlock> CODEC = simpleCodec(PlasmaHeaterBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 4, 10);
    private static final PartCoordinates COORDINATES = PartCoordinates.of(BOUNDS);

    public static final StructureBlueprint BLUEPRINT = new StructureBlueprint(
        BlockPos.betweenClosedStream(BOUNDS)
            .map(BlockPos::immutable)
            .filter(offset -> isPart(offset) && !offset.equals(BlockPos.ZERO))
            .collect(Collectors.toUnmodifiableMap(offset -> new Vec3i(offset.getX(), offset.getY(), offset.getZ()), offset -> HbmBlocks.FUSION_HEATER)),
        HbmBlocks.PLASMA_HEATER, Vec3i.ZERO
    );

    public PlasmaHeaterBlock(Properties properties) {
        super(properties);
    }

    /** A long box with a hump at the back and a narrow nozzle at the front. */
    private static boolean isPart(Vec3i offset) {
        int y = offset.getY();
        if (offset.getZ() > 8) {
            return offset.getX() == 0 && (y == 1 || y == 2);
        }
        return y < 4 || offset.getZ() <= 2;
    }

    @Override
    protected MapCodec<PlasmaHeaterBlock> codec() {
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
        return new Vec3i(0, 0, -1);
    }

    @Override
    protected boolean fills(Vec3i offset) {
        return isPart(offset);
    }

    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getZ() == -1 && offset.getY() >= 1 && offset.getY() <= 3;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new PlasmaHeaterBlockEntity(pos, state);
    }
}
