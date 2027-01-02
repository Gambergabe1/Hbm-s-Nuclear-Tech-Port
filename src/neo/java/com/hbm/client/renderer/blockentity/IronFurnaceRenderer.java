package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.furnace.IronFurnaceBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.AABB;

/** The fire glows while it burns. */
public final class IronFurnaceRenderer implements BlockEntityRenderer<IronFurnaceBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/furnace_iron", "Main", "furnace_iron");
    private static final MachinePart FIRE = new MachinePart("machines/furnace_iron", "On", "furnace_iron");
    private static final MachinePart NO_FIRE = new MachinePart("machines/furnace_iron", "Off", "furnace_iron");

    @Override
    public void render(IronFurnaceBlockEntity machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        int light = MachinePose.light(machine, 2);
        poseStack.pushPose();
        MachinePose.turn(poseStack, machine.getBlockState());
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        BODY.render(poseStack, buffers, light);
        if (machine.isActive()) {
            FIRE.render(poseStack, buffers, LightTexture.FULL_BRIGHT);
        } else {
            NO_FIRE.render(poseStack, buffers, light);
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(IronFurnaceBlockEntity machine) {
        return MachinePose.bounds(machine);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
