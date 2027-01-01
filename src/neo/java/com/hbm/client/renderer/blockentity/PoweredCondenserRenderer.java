package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.PoweredCondenserBlockEntity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class PoweredCondenserRenderer implements BlockEntityRenderer<PoweredCondenserBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/condenser", "Condenser", "condenser");
    private static final MachinePart FAN_1 = new MachinePart("machines/condenser", "Fan1", "condenser");
    private static final MachinePart FAN_2 = new MachinePart("machines/condenser", "Fan2", "condenser");

    public PoweredCondenserRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PoweredCondenserBlockEntity machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(machine.getLevel(), machine.getBlockPos().above(3));
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (machine.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 90.0F;
            case WEST -> 180.0F;
            case SOUTH -> 270.0F;
            default -> 0.0F;
        }));
        BODY.render(poseStack, buffers, light);
        // One game day is a whole number of turns, so nothing jumps when the time wraps.
        float turn = machine.isActive() ? (machine.getLevel().getGameTime() % 24_000L + partialTick) * 30.0F % 360.0F : 0.0F;
        renderFan(FAN_1, turn, poseStack, buffers, light);
        renderFan(FAN_2, -turn, poseStack, buffers, light);
        poseStack.popPose();
    }

    private static void renderFan(MachinePart fan, float turn, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.rotateAround(Axis.XP.rotationDegrees(turn), 0.0F, 1.5F, 0.0F);
        fan.render(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(PoweredCondenserBlockEntity machine) {
        BlockState state = machine.getBlockState();
        return state.getBlock() instanceof AbstractMultiblockMachineBlock block ? block.boundsInWorld(state, machine.getBlockPos()).inflate(1.0D) : new AABB(machine.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
