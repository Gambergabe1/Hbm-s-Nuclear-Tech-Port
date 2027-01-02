package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.TurbofanBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.AABB;

/** The blades speed up and slow down with the engine. */
public final class TurbofanRenderer implements BlockEntityRenderer<TurbofanBlockEntity> {
    private static final String MODEL = "machines/turbofan";
    private static final MachinePart BODY = new MachinePart(MODEL, "Body", "turbofan");
    private static final MachinePart BLADES = new MachinePart(MODEL, "Blades", "turbofan");
    private static final MachinePart NOZZLE = new MachinePart(MODEL, "Afterburner", "turbofan_back");
    private static final MachinePart AFTERBURNER = new MachinePart(MODEL, "Afterburner", "turbofan_afterburner");
    private static final float AXIS_HEIGHT = 1.5F;

    @Override
    public void render(TurbofanBlockEntity machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        int light = MachinePose.light(machine, 3);
        poseStack.pushPose();
        MachinePose.turn(poseStack, machine.getBlockState());
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        BODY.render(poseStack, buffers, light);
        if (machine.getAfterburner() > 0) {
            AFTERBURNER.render(poseStack, buffers, machine.isActive() ? LightTexture.FULL_BRIGHT : light);
        } else {
            NOZZLE.render(poseStack, buffers, light);
        }
        poseStack.rotateAround(Axis.ZN.rotationDegrees(machine.getSpin(partialTick)), 0.0F, AXIS_HEIGHT, 0.0F);
        BLADES.render(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(TurbofanBlockEntity machine) {
        return MachinePose.bounds(machine);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
