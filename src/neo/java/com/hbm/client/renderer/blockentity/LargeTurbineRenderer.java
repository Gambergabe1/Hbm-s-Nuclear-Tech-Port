package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.LargeTurbineBlockEntity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class LargeTurbineRenderer implements BlockEntityRenderer<LargeTurbineBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/turbine", "Body", "turbine");
    private static final MachinePart BLADES = new MachinePart("machines/turbine", "Blades", "turbofan_blades");

    public LargeTurbineRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(LargeTurbineBlockEntity machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(machine.getLevel(), machine.getBlockPos().above(3));
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (machine.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 180.0F;
            case WEST -> 270.0F;
            case SOUTH -> 0.0F;
            default -> 90.0F;
        }));
        poseStack.translate(0.0D, 0.0D, -1.0D);
        BODY.render(poseStack, buffers, light);
        // One game day is a whole number of turns, so nothing jumps when the time wraps.
        float turn = machine.isActive() ? (machine.getLevel().getGameTime() % 24_000L + partialTick) * 15.0F % 360.0F : 0.0F;
        poseStack.rotateAround(Axis.ZP.rotationDegrees(turn), 0.0F, 1.0F, 0.0F);
        BLADES.render(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(LargeTurbineBlockEntity machine) {
        BlockState state = machine.getBlockState();
        return state.getBlock() instanceof AbstractMultiblockMachineBlock block ? block.boundsInWorld(state, machine.getBlockPos()).inflate(1.0D) : new AABB(machine.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
