package com.hbm.client.renderer.effect;

import com.hbm.entity.effect.EnergySphereEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import org.joml.Matrix4f;

public final class EnergySphereRenderer extends EntityRenderer<EnergySphereEntity> {
    private static final int SEGMENTS = 48;
    private static final int RINGS = 24;

    public EnergySphereRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(EnergySphereEntity sphere, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(EnergySphereEntity sphere, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        float radius = sphere.visibleRadius(partialTick);
        if (radius <= 0.0F) {
            return;
        }
        VertexConsumer buffer = buffers.getBuffer(sphere.isCleansing() ? EffectRenderTypes.SOLINIUM_SPHERE : EffectRenderTypes.SCHRABIDIUM_SPHERE);
        Matrix4f pose = poseStack.last().pose();
        for (int ring = 0; ring < RINGS; ring++) {
            for (int segment = 0; segment < SEGMENTS; segment++) {
                vertex(buffer, pose, radius, segment, ring);
                vertex(buffer, pose, radius, segment, ring + 1);
                vertex(buffer, pose, radius, segment + 1, ring + 1);
                vertex(buffer, pose, radius, segment + 1, ring);
            }
        }
    }

    private static void vertex(VertexConsumer buffer, Matrix4f pose, float radius, int segment, int ring) {
        float longitude = Mth.TWO_PI * segment / SEGMENTS;
        float latitude = Mth.PI * ring / RINGS;
        float around = Mth.sin(latitude) * radius;
        buffer.addVertex(pose, Mth.cos(longitude) * around, Mth.cos(latitude) * radius, Mth.sin(longitude) * around)
            .setUv((float) segment / SEGMENTS, (float) ring / RINGS)
            .setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(EnergySphereEntity sphere) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
