package com.hbm.client.renderer.effect;

import com.hbm.entity.effect.OrbitalStrikeEntity;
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

/** A beam from the sky and a sphere that closes in on the target. */
public final class OrbitalStrikeRenderer extends EntityRenderer<OrbitalStrikeEntity> {
    private static final int SIDES = 8;
    private static final float HEIGHT = 250.0F;
    private static final int OUTER_COLOR = 0x66FF0000;
    private static final int INNER_COLOR = 0xCCFF00FF;
    private static final int SPHERE_COLOR = 0x80FF00FF;
    private static final float SPHERE_SIZE = 10.0F;
    private static final int RINGS = 16;
    private static final int SEGMENTS = 32;

    public OrbitalStrikeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(OrbitalStrikeEntity strike, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(OrbitalStrikeEntity strike, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        VertexConsumer buffer = buffers.getBuffer(EffectRenderTypes.GLOW);
        Matrix4f pose = poseStack.last().pose();
        beam(buffer, pose, 0.5F, OUTER_COLOR);
        beam(buffer, pose, 0.25F, INNER_COLOR);
        sphere(buffer, pose, SPHERE_SIZE * Math.max(0.0F, 1.0F - (strike.tickCount + partialTick) / OrbitalStrikeEntity.DURATION));
    }

    private static void beam(VertexConsumer buffer, Matrix4f pose, float radius, int color) {
        for (int i = 0; i < SIDES; i++) {
            float x0 = Mth.cos(Mth.TWO_PI * i / SIDES) * radius;
            float z0 = Mth.sin(Mth.TWO_PI * i / SIDES) * radius;
            float x1 = Mth.cos(Mth.TWO_PI * (i + 1) / SIDES) * radius;
            float z1 = Mth.sin(Mth.TWO_PI * (i + 1) / SIDES) * radius;
            buffer.addVertex(pose, x0, 0.0F, z0).setColor(color);
            buffer.addVertex(pose, x0, HEIGHT, z0).setColor(color);
            buffer.addVertex(pose, x1, HEIGHT, z1).setColor(color);
            buffer.addVertex(pose, x1, 0.0F, z1).setColor(color);
        }
    }

    private static void sphere(VertexConsumer buffer, Matrix4f pose, float radius) {
        for (int ring = 0; ring < RINGS; ring++) {
            for (int segment = 0; segment < SEGMENTS; segment++) {
                point(buffer, pose, radius, segment, ring);
                point(buffer, pose, radius, segment, ring + 1);
                point(buffer, pose, radius, segment + 1, ring + 1);
                point(buffer, pose, radius, segment + 1, ring);
            }
        }
    }

    private static void point(VertexConsumer buffer, Matrix4f pose, float radius, int segment, int ring) {
        float longitude = Mth.TWO_PI * segment / SEGMENTS;
        float latitude = Mth.PI * ring / RINGS;
        float around = Mth.sin(latitude) * radius;
        buffer.addVertex(pose, Mth.cos(longitude) * around, Mth.cos(latitude) * radius, Mth.sin(longitude) * around).setColor(SPHERE_COLOR);
    }

    @Override
    public ResourceLocation getTextureLocation(OrbitalStrikeEntity strike) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
