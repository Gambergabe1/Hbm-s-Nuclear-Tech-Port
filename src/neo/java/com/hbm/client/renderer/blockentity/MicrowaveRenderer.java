package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.furnace.MicrowaveBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.AABB;

/** The plate turns as fast as the microwave is set. */
public final class MicrowaveRenderer implements BlockEntityRenderer<MicrowaveBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/microwave", "mainbody_Cube.001", "microwave");
    private static final MachinePart WINDOW = new MachinePart("machines/microwave", "window_Cube.002", "microwave");
    private static final MachinePart PLATE = new MachinePart("machines/microwave", "plate_Cylinder", "microwave");
    /** In degrees for each step of the speed. */
    private static final float TURN_PER_TICK = 5.0F;

    @Override
    public void render(MicrowaveBlockEntity machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        poseStack.pushPose();
        MachinePose.turn(poseStack, machine.getBlockState());
        poseStack.translate(-0.5D, -0.75D, 0.5D);
        BODY.render(poseStack, buffers, packedLight);
        if (machine.isActive()) {
            // A game day is a whole number of turns.
            float time = machine.getLevel().getGameTime() % 24_000L + partialTick;
            poseStack.rotateAround(Axis.YP.rotationDegrees(time * machine.getSpeed() * TURN_PER_TICK % 360.0F), 0.575F, 0.0F, -0.45F);
        }
        PLATE.render(poseStack, buffers, packedLight);
        poseStack.popPose();
        poseStack.pushPose();
        MachinePose.turn(poseStack, machine.getBlockState());
        poseStack.translate(-0.5D, -0.75D, 0.5D);
        WINDOW.render(poseStack, buffers, packedLight);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(MicrowaveBlockEntity machine) {
        return MachinePose.bounds(machine);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
