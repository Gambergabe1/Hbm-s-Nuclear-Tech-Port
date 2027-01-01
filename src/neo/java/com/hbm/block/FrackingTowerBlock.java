package com.hbm.block;

import com.hbm.blockentity.FrackingTowerBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** A drilling rig on four legs. Cables and pipes connect to the drill in the middle. */
public final class FrackingTowerBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<FrackingTowerBlock> CODEC = simpleCodec(FrackingTowerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-3, 0, -3, 3, 24, 3);
    private static final PartCoordinates COORDINATES = PartCoordinates.of(BOUNDS);

    public FrackingTowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<FrackingTowerBlock> codec() {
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
    protected boolean fills(Vec3i offset) {
        int x = Math.abs(offset.getX());
        int y = offset.getY();
        int z = Math.abs(offset.getZ());
        if (x == 0 && z == 0) {
            return true;
        }
        if (y <= 1) {
            return x >= 2 && z >= 2;
        }
        if (y <= 3) {
            return true;
        }
        if (y <= 10) {
            return x <= 2 && z <= 2;
        }
        boolean cabin = (y == 15 || y == 16) && offset.getZ() >= 2;
        return x <= 1 && (z <= 1 || cabin);
    }

    @Override
    public boolean isPort(BlockState state) {
        return isOrigin(state);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new FrackingTowerBlockEntity(pos, state);
    }
}
