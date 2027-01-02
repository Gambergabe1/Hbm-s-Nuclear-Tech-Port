package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.MultiPurposeBombBlock;
import com.hbm.blockentity.MultiPurposeBombBlockEntity;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;

public final class MultiPurposeBombRenderer implements BlockEntityRenderer<MultiPurposeBombBlockEntity> {
    private static final MachinePart BOMB = new MachinePart(ObjModel.location("bombs/bombgeneric"), null, RenderType.entityCutoutNoCull(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/bombs/bombgeneric.png")));

    @Override
    public void render(MultiPurposeBombBlockEntity bomb, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        // The model is upside down.
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (bomb.getBlockState().getValue(MultiPurposeBombBlock.FACING)) {
            case EAST -> 180.0F;
            case NORTH -> 90.0F;
            case SOUTH -> 270.0F;
            default -> 0.0F;
        }));
        BOMB.render(poseStack, buffers, packedLight);
        poseStack.popPose();
    }
}
