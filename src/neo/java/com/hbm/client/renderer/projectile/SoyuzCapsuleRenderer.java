package com.hbm.client.renderer.projectile;

import com.hbm.client.renderer.SoyuzModel;
import com.hbm.entity.projectile.SoyuzCapsuleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Swings under its parachute. */
public final class SoyuzCapsuleRenderer extends EntityRenderer<SoyuzCapsuleEntity> {
    private static final float PIVOT = 7.0F;
    private static final float SWING = 5.0F;
    private static final float SWING_SPEED = 0.05F;

    public SoyuzCapsuleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(SoyuzCapsuleEntity capsule, Frustum frustum, double x, double y, double z) {
        return capsule.shouldRender(x, y, z);
    }

    @Override
    public void render(SoyuzCapsuleEntity capsule, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        float time = (capsule.tickCount + partialTick) * SWING_SPEED;
        poseStack.pushPose();
        poseStack.translate(0.0F, PIVOT, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(time) * SWING));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.cos(time) * SWING));
        poseStack.translate(0.0F, -PIVOT, 0.0F);
        SoyuzModel.renderCapsule(false, poseStack, buffers, light);
        SoyuzModel.renderChute(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(SoyuzCapsuleEntity capsule) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
