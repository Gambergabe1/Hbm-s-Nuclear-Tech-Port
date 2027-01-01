package com.hbm.block;

import com.hbm.blockentity.LeviathanTurbineBlockEntity;
import com.hbm.registry.HbmSoundEvents;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;

/** The largest steam turbine. Its lever selects the kind of steam. */
public final class LeviathanTurbineBlock extends AbstractTankMachineBlock {
    public static final MapCodec<LeviathanTurbineBlock> CODEC = simpleCodec(LeviathanTurbineBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-2, 0, -4, 2, 4, 10);
    private static final int LEVER_X = -2;
    private static final PartCoordinates COORDINATES = PartCoordinates.of(BOUNDS);

    public LeviathanTurbineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<LeviathanTurbineBlock> codec() {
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
        return new Vec3i(0, 0, -3);
    }

    /** The machine gets narrower and lower to the back, and has one pipe in front. */
    @Override
    protected boolean fills(Vec3i offset) {
        int x = Math.abs(offset.getX());
        int y = offset.getY();
        int z = offset.getZ();
        if (z == -4) {
            return x == 0 && y == 2;
        }
        if (z <= 0) {
            return x <= (y == 4 ? 1 : 2);
        }
        return x <= 1 && y <= (z <= 6 ? 3 : 2);
    }

    private boolean isLever(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getX() == LEVER_X && offset.getY() < 2 && (offset.getZ() == -1 || offset.getZ() == -2);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player.isSecondaryUseActive() || !isLever(state)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && machineAt(level, state, pos) instanceof LeviathanTurbineBlockEntity turbine) {
            turbine.pullLever();
            level.playSound(null, pos, HbmSoundEvents.BLOCK_CHUNGUS_LEVER, SoundSource.BLOCKS, 1.5F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return switch (offset.getZ()) {
            case -4 -> true;
            case 0 -> offset.getY() == 0 && Math.abs(offset.getX()) == 2;
            case 10 -> offset.getX() == 0 && offset.getY() == 0;
            default -> false;
        };
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new LeviathanTurbineBlockEntity(pos, state);
    }
}
