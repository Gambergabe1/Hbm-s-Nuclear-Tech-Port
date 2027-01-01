package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.LeviathanTurbineBlockEntity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class LeviathanTurbineRenderer implements BlockEntityRenderer<LeviathanTurbineBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/chungus", "Body", "chungus");
    private static final MachinePart BLADES = new MachinePart("machines/chungus", "Blades", "chungus");
    private static final MachinePart LEVER = new MachinePart("machines/chungus", "Lever", "chungus");

    public LeviathanTurbineRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(LeviathanTurbineBlockEntity machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(machine.getLevel(), machine.getBlockPos().above(5));
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (machine.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 180.0F;
            case WEST -> 270.0F;
            case SOUTH -> 0.0F;
            default -> 90.0F;
        }));
        poseStack.translate(0.0D, 0.0D, -3.0D);
        BODY.render(poseStack, buffers, light);

        poseStack.pushPose();
        poseStack.rotateAround(Axis.XP.rotationDegrees(15.0F - machine.getSelected() * 10.0F), 0.0F, 0.0F, 4.5F);
        LEVER.render(poseStack, buffers, light);
        poseStack.popPose();

        // One game day is a whole number of turns, so nothing jumps when the time wraps.
        float turn = machine.isActive() ? (machine.getLevel().getGameTime() % 24_000L + partialTick) * 25.0F % 360.0F : 0.0F;
        poseStack.rotateAround(Axis.ZN.rotationDegrees(turn), 0.0F, 2.5F, 0.0F);
        BLADES.render(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(LeviathanTurbineBlockEntity machine) {
        BlockState state = machine.getBlockState();
        return state.getBlock() instanceof AbstractMultiblockMachineBlock block ? block.boundsInWorld(state, machine.getBlockPos()).inflate(1.0D) : new AABB(machine.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
