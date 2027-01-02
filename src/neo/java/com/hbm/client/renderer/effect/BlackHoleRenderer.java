package com.hbm.client.renderer.effect;

import com.hbm.entity.effect.BlackHoleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import org.joml.Matrix4f;

/** A black ball with whatever it has torn up turning around it. */
public final class BlackHoleRenderer extends EntityRenderer<BlackHoleEntity> {
    private static final int SEGMENTS = 16;
    private static final int RINGS = 12;
    private static final int BALL_SEGMENTS = 24;
    private static final int DISC_LAYERS = 15;
    private static final int WHITE = 0xFFFFFF;
    private static final int GLOW = 0xBF000000;
    private static final float SWIRL_RADIUS = 3.0F;
    private static final float JET_LENGTH = 10.0F;

    public BlackHoleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(BlackHoleEntity hole, Frustum frustum, double x, double y, double z) {
        return hole.shouldRender(x, y, z);
    }

    @Override
    public void render(BlackHoleEntity hole, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        render(poseStack, buffers, hole.kind(), hole.size(), hole.tickCount + partialTick, Math.floorMod(hole.getId() * 97, 360));
    }

    /**
     * Draws a black hole that is not an entity.
     *
     * @param age  in ticks, which makes it turn
     * @param tilt in degrees
     */
    public static void render(PoseStack poseStack, MultiBufferSource buffers, BlackHoleEntity.Kind kind, float size, float age, int tilt) {
        poseStack.pushPose();
        poseStack.scale(size, size, size);
        drawBall(poseStack.last().pose(), buffers.getBuffer(EffectRenderTypes.DARKNESS));
        poseStack.mulPose(Axis.XP.rotationDegrees(tilt % 90 - 45));
        poseStack.mulPose(Axis.YP.rotationDegrees(tilt));
        boolean disc = kind == BlackHoleEntity.Kind.BLACK_HOLE;
        if (disc) {
            for (int layer = 0; layer < DISC_LAYERS; layer++) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.YN.rotationDegrees(age * (float) Math.pow(layer + 1, 1.25D) % 360.0F));
                // Each layer lies a little above the last one, so that they do not fight over the same place.
                poseStack.translate(0.0F, layer * 0.002F, 0.0F);
                float radius = SWIRL_RADIUS - layer * 0.175F;
                drawDisc(poseStack.last().pose(), buffers, EffectRenderTypes.ACCRETION_DISC, EffectRenderTypes.ACCRETION_DISC_GLOW, radius, discColor(layer), 1.0F);
                poseStack.popPose();
            }
        } else {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YN.rotationDegrees(age * 5.0F % 360.0F));
            drawDisc(poseStack.last().pose(), buffers, EffectRenderTypes.SWIRL, EffectRenderTypes.SWIRL_GLOW, SWIRL_RADIUS, kind.color(), 0.0F);
            poseStack.popPose();
        }
        if (disc || kind == BlackHoleEntity.Kind.RAGING) {
            drawJets(poseStack.last().pose(), buffers.getBuffer(EffectRenderTypes.GLOW));
        }
        poseStack.popPose();
    }

    private static int discColor(int layer) {
        if (layer < 5) {
            return rgb(1.0F, 0.125F + layer * 0.1F, 0.0F);
        }
        if (layer == 5) {
            return WHITE;
        }
        int i = layer - 6;
        return rgb(1.0F - i / 9.0F, 1.0F - i / 9.0F, i / 5.0F);
    }

    private static int rgb(float red, float green, float blue) {
        return Mth.color(Mth.clamp(red, 0.0F, 1.0F), Mth.clamp(green, 0.0F, 1.0F), Mth.clamp(blue, 0.0F, 1.0F)) & WHITE;
    }

    /**
     * Fades out from the radius to twice as far, once in color and once as light on top of it.
     *
     * @param hollow 1 if there is nothing within the radius; otherwise it turns black towards the ball
     */
    private static void drawDisc(Matrix4f pose, MultiBufferSource buffers, RenderType solid, RenderType glow, float radius, int color, float hollow) {
        for (int pass = 0; pass < 2; pass++) {
            VertexConsumer buffer = buffers.getBuffer(pass == 0 ? solid : glow);
            int inner = pass == 0 ? 0xFF000000 | color : GLOW | WHITE;
            for (int segment = 0; segment < SEGMENTS; segment++) {
                if (hollow == 0.0F) {
                    ring(buffer, pose, segment, 0.9F, 0xFF000000, radius, inner, radius);
                }
                ring(buffer, pose, segment, radius, inner, radius * 2.0F, color, radius);
            }
        }
    }

    private static void ring(VertexConsumer buffer, Matrix4f pose, int segment, float from, int fromColor, float to, int toColor, float radius) {
        discVertex(buffer, pose, segment, from, fromColor, radius);
        discVertex(buffer, pose, segment, to, toColor, radius);
        discVertex(buffer, pose, segment + 1, to, toColor, radius);
        discVertex(buffer, pose, segment + 1, from, fromColor, radius);
    }

    private static void discVertex(VertexConsumer buffer, Matrix4f pose, int segment, float distance, int color, float radius) {
        float angle = Mth.TWO_PI * segment / SEGMENTS;
        float x = Mth.cos(angle);
        float z = Mth.sin(angle);
        float reach = distance / radius * 0.25F;
        buffer.addVertex(pose, x * distance, 0.0F, z * distance).setUv(0.5F + x * reach, 0.5F + z * reach).setColor(color);
    }

    private static void drawJets(Matrix4f pose, VertexConsumer buffer) {
        int bright = 0x59FFFFFF;
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 12; i++) {
                float from = Mth.TWO_PI * i / 12.0F;
                float to = Mth.TWO_PI * (i + 1) / 12.0F;
                buffer.addVertex(pose, 0.0F, 0.0F, 0.0F).setColor(bright);
                buffer.addVertex(pose, 0.0F, 0.0F, 0.0F).setColor(bright);
                buffer.addVertex(pose, Mth.cos(from) * 0.5F, JET_LENGTH * side, Mth.sin(from) * 0.5F).setColor(WHITE);
                buffer.addVertex(pose, Mth.cos(to) * 0.5F, JET_LENGTH * side, Mth.sin(to) * 0.5F).setColor(WHITE);
            }
        }
    }

    private static void drawBall(Matrix4f pose, VertexConsumer buffer) {
        for (int ring = 0; ring < RINGS; ring++) {
            for (int segment = 0; segment < BALL_SEGMENTS; segment++) {
                ballVertex(buffer, pose, segment, ring);
                ballVertex(buffer, pose, segment, ring + 1);
                ballVertex(buffer, pose, segment + 1, ring + 1);
                ballVertex(buffer, pose, segment + 1, ring);
            }
        }
    }

    private static void ballVertex(VertexConsumer buffer, Matrix4f pose, int segment, int ring) {
        float longitude = Mth.TWO_PI * segment / BALL_SEGMENTS;
        float latitude = Mth.PI * ring / RINGS;
        float around = Mth.sin(latitude);
        buffer.addVertex(pose, Mth.cos(longitude) * around, Mth.cos(latitude), Mth.sin(longitude) * around).setColor(0xFF000000);
    }

    @Override
    public ResourceLocation getTextureLocation(BlackHoleEntity hole) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
