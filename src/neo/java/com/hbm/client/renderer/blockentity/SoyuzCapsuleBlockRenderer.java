package com.hbm.client.renderer.blockentity;

import com.hbm.block.SoyuzCapsuleBlock;
import com.hbm.blockentity.SoyuzCapsuleBlockEntity;
import com.hbm.client.renderer.SoyuzModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** It did not land all that softly. */
public final class SoyuzCapsuleBlockRenderer implements BlockEntityRenderer<SoyuzCapsuleBlockEntity> {
    public SoyuzCapsuleBlockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SoyuzCapsuleBlockEntity capsule, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        int light = capsule.getLevel() == null ? packedLight : LevelRenderer.getLightColor(capsule.getLevel(), capsule.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5F, -0.25F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-25.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(15.0F));
        SoyuzModel.renderCapsule(capsule.getBlockState().getValue(SoyuzCapsuleBlock.RUSTY), poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(SoyuzCapsuleBlockEntity capsule) {
        return new AABB(capsule.getBlockPos()).inflate(3.0D);
    }
}
