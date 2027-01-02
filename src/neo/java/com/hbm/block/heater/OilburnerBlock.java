package com.hbm.block.heater;

import com.mojang.serialization.MapCodec;

import com.hbm.api.block.Toolable;
import com.hbm.blockentity.heater.OilburnerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

/** Burns fluids. */
public final class OilburnerBlock extends AbstractHeaterBlock implements Toolable {
    public static final MapCodec<OilburnerBlock> CODEC = simpleCodec(OilburnerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 1, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public OilburnerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<OilburnerBlock> codec() {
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

    /** The middle of each side. */
    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getY() == 0 && Math.abs(offset.getX()) + Math.abs(offset.getZ()) == 1;
    }

    /** A screwdriver turns it up, a hand drill turns it down. */
    @Override
    public boolean onTool(Level level, BlockState state, BlockPos pos, Direction side, @Nullable Player player, Tool tool) {
        if (!level.isClientSide && heaterAt(level, state, pos) instanceof OilburnerBlockEntity heater) {
            heater.turn(tool == Tool.SCREWDRIVER ? 1 : -1);
        }
        return true;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new OilburnerBlockEntity(pos, state);
    }
}
