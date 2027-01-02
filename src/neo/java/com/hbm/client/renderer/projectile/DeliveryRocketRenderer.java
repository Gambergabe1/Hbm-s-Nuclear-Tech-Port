package com.hbm.client.renderer.projectile;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.entity.projectile.DeliveryRocketEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class DeliveryRocketRenderer extends EntityRenderer<DeliveryRocketEntity> {
    private static final ResourceLocation MODEL = ObjModel.location("minerrocket");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/missiles/bobmazon.png");

    public DeliveryRocketRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(DeliveryRocketEntity rocket, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        ObjModel.get(MODEL).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(DeliveryRocketEntity rocket) {
        return TEXTURE;
    }
}
