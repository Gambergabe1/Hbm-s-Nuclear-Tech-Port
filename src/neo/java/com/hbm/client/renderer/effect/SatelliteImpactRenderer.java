package com.hbm.client.renderer.effect;

import com.hbm.entity.effect.SatelliteImpactEntity;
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

/** A wall of dust that runs away from the place of the impact. */
public final class SatelliteImpactRenderer extends EntityRenderer<SatelliteImpactEntity> {
    private static final int SEGMENTS = 32;
    private static final int LAYERS = 5;
    private static final float HEIGHT = 20.0F;
    private static final float DEPTH = 20.0F;
    private static final float SCROLL_SPEED = 0.05F;

    public SatelliteImpactRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(SatelliteImpactEntity impact, Frustum frustum, double x, double y, double z) {
        return impact.tickCount < SatelliteImpactEntity.WAVE_DURATION;
    }

    @Override
    public void render(SatelliteImpactEntity impact, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        float radius = impact.tickCount + partialTick;
        VertexConsumer buffer = buffers.getBuffer(EffectRenderTypes.IMPACT_WAVE);
        Matrix4f pose = poseStack.last().pose();
        for (int layer = LAYERS - 1; layer >= 0; layer--) {
            float around = radius * (1.0F - layer * 0.025F);
            float top = HEIGHT + layer * 10.0F;
            float shift = layer * 0.37F - radius * SCROLL_SPEED;
            for (int segment = 0; segment < SEGMENTS; segment++) {
                float u = segment % 2;
                vertex(buffer, pose, around, segment, top, u, 1.0F + shift, 0.0F);
                vertex(buffer, pose, around, segment, -DEPTH, u, shift, 1.0F);
                vertex(buffer, pose, around, segment + 1, -DEPTH, 1.0F - u, shift, 1.0F);
                vertex(buffer, pose, around, segment + 1, top, 1.0F - u, 1.0F + shift, 0.0F);
            }
        }
    }

    private static void vertex(VertexConsumer buffer, Matrix4f pose, float radius, int segment, float y, float u, float v, float alpha) {
        float angle = Mth.TWO_PI * segment / SEGMENTS;
        buffer.addVertex(pose, Mth.cos(angle) * radius, y, Mth.sin(angle) * radius).setUv(u, v).setColor(1.0F, 1.0F, 1.0F, alpha);
    }

    @Override
    public ResourceLocation getTextureLocation(SatelliteImpactEntity impact) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
