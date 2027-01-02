package com.hbm.client.renderer;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.entity.mob.BallsOTronEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Of the head as well as of everything behind it. */
public final class BallsOTronRenderer<T extends BallsOTronEntity> extends EntityRenderer<T> {
    private final ResourceLocation model;
    private final ResourceLocation texture;

    public BallsOTronRenderer(EntityRendererProvider.Context context, String part) {
        super(context);
        model = ObjModel.location("mobs/bot_prime_" + part);
        texture = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/entity/mark_zero_" + part + ".png");
    }

    @Override
    public void render(T worm, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        // The model stands upright.
        poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, worm.yRotO, worm.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-Mth.lerp(partialTick, worm.xRotO, worm.getXRot()) - 90.0F));
        ObjModel.get(model).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light);
        poseStack.popPose();
        super.render(worm, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(T worm) {
        return texture;
    }
}
