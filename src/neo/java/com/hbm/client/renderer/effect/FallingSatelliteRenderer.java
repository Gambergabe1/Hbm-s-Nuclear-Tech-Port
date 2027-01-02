package com.hbm.client.renderer.effect;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.entity.effect.FallingSatelliteEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.Util;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/** A mountain in flames. */
public final class FallingSatelliteRenderer extends EntityRenderer<FallingSatelliteEntity> {
    private static final ResourceLocation BODY = ObjModel.location("weapons/tom_main");
    private static final ResourceLocation FLAME = ObjModel.location("weapons/tom_flame");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/explosion/tom_main.png");
    private static final float SCALE = 100.0F;
    private static final int FLAMES = 20;
    private static final long FLICKER_PERIOD = 2_500L;

    public FallingSatelliteRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(FallingSatelliteEntity satellite, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(FallingSatelliteEntity satellite, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(0.0F, -SCALE / 2.0F, 0.0F);
        poseStack.scale(SCALE, SCALE, SCALE);
        ObjModel.get(BODY).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), LightTexture.FULL_BRIGHT);
        poseStack.scale(0.8F, 5.0F, 0.8F);
        VertexConsumer buffer = buffers.getBuffer(EffectRenderTypes.SATELLITE_FLAME);
        float turn = -(Util.getMillis() / 10L % 360L);
        float shift = (float) (Util.getMillis() % FLICKER_PERIOD) / FLICKER_PERIOD;
        RandomSource random = RandomSource.create(0L);
        ObjModel flame = ObjModel.get(FLAME);
        for (int i = 0; i < FLAMES; i++) {
            int offset = random.nextInt(90);
            poseStack.mulPose(Axis.YP.rotationDegrees(turn + offset));
            flame.renderShifted(poseStack.last(), buffer, 0.0F, shift, -1);
            poseStack.mulPose(Axis.YP.rotationDegrees(-turn));
            poseStack.scale(-1.015F, 0.9F, 1.015F);
        }
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(FallingSatelliteEntity satellite) {
        return TEXTURE;
    }
}
