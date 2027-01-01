package com.hbm.foundry;

import com.hbm.block.AbstractMultiblockMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

/** A block entity that takes molten metal. */
public interface MetalAcceptor {
    /**
     * @param side where the metal comes from: up if it is poured, a horizontal one if it flows in from a channel
     * @return how much of it was taken
     */
    int accept(Metal metal, Direction side);

    @Nullable
    static MetalAcceptor at(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        BlockEntity blockEntity = state.getBlock() instanceof AbstractMultiblockMachineBlock machine ? machine.machineAt(level, state, pos) : level.getBlockEntity(pos);
        return blockEntity instanceof MetalAcceptor acceptor ? acceptor : null;
    }

    /**
     * Where metal lands that falls from a point.
     *
     * @param pos the block it lands in
     */
    record Target(MetalAcceptor acceptor, BlockPos pos) {
        /** How far the metal falls from a height until it is inside the block. */
        public float streamLength(double fromY) {
            return (float) Math.max(1.0D, fromY - pos.getY() - 0.125D);
        }
    }

    @Nullable
    static Target below(Level level, Vec3 from, double range) {
        BlockHitResult hit = level.clip(new ClipContext(from, from.subtract(0.0D, range, 0.0D), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, CollisionContext.empty()));
        if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection() != Direction.UP) {
            return null;
        }
        MetalAcceptor acceptor = at(level, hit.getBlockPos());
        return acceptor == null ? null : new Target(acceptor, hit.getBlockPos());
    }
}
