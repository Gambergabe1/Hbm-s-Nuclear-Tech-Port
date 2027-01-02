package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.DemonLampBlockEntity;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Blue light comes out of the gap between the halves of the core. */
public final class DemonLampRenderer implements BlockEntityRenderer<DemonLampBlockEntity> {
    static final MachinePart LAMP = new MachinePart("blocks/demon_lamp", "demon_lamp");
    private static final int SIDES = 16;
    private static final float NEAR = 0.375F;
    private static final float FAR = 15.0F;
    private static final int NEAR_COLOR = 0x4000BFFF;
    private static final int FAR_COLOR = 0x0000BFFF;

    @Override
    public void render(DemonLampBlockEntity lamp, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        LAMP.render(poseStack, buffers, packedLight);
        VertexConsumer buffer = buffers.getBuffer(EffectRenderTypes.GLOW);
        renderRing(poseStack.last(), buffer, 0.5F, 0.0F);
        renderRing(poseStack.last(), buffer, 0.625F, 1.125F);
        poseStack.popPose();
    }

    private static void renderRing(PoseStack.Pose pose, VertexConsumer buffer, float nearY, float farY) {
        for (int side = 0; side < SIDES; side++) {
            float from = Mth.TWO_PI * side / SIDES;
            float to = Mth.TWO_PI * (side + 1) / SIDES;
            buffer.addVertex(pose, Mth.cos(from) * NEAR, nearY, Mth.sin(from) * NEAR).setColor(NEAR_COLOR);
            buffer.addVertex(pose, Mth.cos(from) * FAR, farY, Mth.sin(from) * FAR).setColor(FAR_COLOR);
            buffer.addVertex(pose, Mth.cos(to) * FAR, farY, Mth.sin(to) * FAR).setColor(FAR_COLOR);
            buffer.addVertex(pose, Mth.cos(to) * NEAR, nearY, Mth.sin(to) * NEAR).setColor(NEAR_COLOR);
        }
    }

    @Override
    public AABB getRenderBoundingBox(DemonLampBlockEntity lamp) {
        return new AABB(lamp.getBlockPos()).inflate(FAR);
    }
}
