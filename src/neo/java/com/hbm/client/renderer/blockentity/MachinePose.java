package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

/** Where the renderers of machines draw. */
final class MachinePose {
    private MachinePose() {
    }

    /** Moves to the middle of the block's bottom and turns along with the machine; north is the way the world has it. */
    static void turn(PoseStack poseStack, BlockState state) {
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
            case WEST -> 90.0F;
            case SOUTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        }));
    }

    /** The light above the machine, as there is none inside. */
    static int light(BlockEntity machine, int height) {
        return LevelRenderer.getLightColor(machine.getLevel(), machine.getBlockPos().above(height));
    }

    static AABB bounds(BlockEntity machine) {
        BlockState state = machine.getBlockState();
        return state.getBlock() instanceof AbstractMultiblockMachineBlock block
            ? block.boundsInWorld(state, machine.getBlockPos()).inflate(1.0D) : new AABB(machine.getBlockPos()).inflate(1.0D);
    }
}
