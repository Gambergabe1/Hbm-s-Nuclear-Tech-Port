package com.hbm.client.renderer.blockentity;

import com.hbm.api.fluid.FluidDanger;
import com.hbm.blockentity.FluidTankBlockEntity;
import com.hbm.machine.ShownFluid;
import com.hbm.registry.HbmDataMaps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.AABB;

/** A window on every side shows how full the tank is, and signs between them how dangerous. */
public final class BigTankRenderer implements BlockEntityRenderer<FluidTankBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/bat9000", "bat9000");
    private static final float WINDOW_DISTANCE = 2.2F;
    private static final float WINDOW_BOTTOM = 1.5F;
    private static final float WINDOW_HEIGHT = 1.5F;
    private static final float SIGN_DISTANCE = 2.5F;
    private static final float SIGN_HEIGHT = 2.25F;
    private static final float SIGN_SCALE = 0.75F;

    @Override
    public void render(FluidTankBlockEntity machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        int light = MachinePose.light(machine, 5);
        poseStack.pushPose();
        MachinePose.turn(poseStack, machine.getBlockState());
        BODY.render(poseStack, buffers, light);
        ShownFluid shown = machine.getShownFluid();
        if (!shown.fluid().isEmpty()) {
            FluidDanger danger = HbmDataMaps.fluidDanger(shown.fluid());
            for (int side = 0; side < 4; side++) {
                FluidShapes.window(poseStack, buffers, shown.fluid(), WINDOW_DISTANCE, WINDOW_BOTTOM, WINDOW_HEIGHT * shown.level(), light);
                poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
                poseStack.pushPose();
                poseStack.translate(0.0F, SIGN_HEIGHT, SIGN_DISTANCE);
                poseStack.scale(SIGN_SCALE, SIGN_SCALE, 1.0F);
                DangerSign.render(poseStack, buffers, danger, light);
                poseStack.popPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(45.0F));
            }
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(FluidTankBlockEntity machine) {
        return MachinePose.bounds(machine);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
