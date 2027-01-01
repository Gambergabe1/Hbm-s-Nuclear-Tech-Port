package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.foundry.MetalStream;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.Util;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/** Draws glowing surfaces and streams of metal. */
final class MoltenMetalRenderer {
    private static final RenderType COLORED = lava("lava_gray");
    private static final RenderType LAVA = lava("lava");
    private static final float WIDTH = 0.09F;
    private static final float DEPTH = 0.0625F;

    private MoltenMetalRenderer() {
    }

    private static RenderType lava(String texture) {
        return RenderType.entityCutoutNoCull(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/machines/" + texture + ".png"));
    }

    static int brighter(int color) {
        return Math.min(255, (color >> 16 & 0xFF) * 10 / 7) << 16 | Math.min(255, (color >> 8 & 0xFF) * 10 / 7) << 8 | Math.min(255, (color & 0xFF) * 10 / 7);
    }

    /** A flat surface whose texture is aligned to the block. */
    static void surface(PoseStack poseStack, MultiBufferSource buffers, float minX, float minZ, float maxX, float maxZ, float y, int color) {
        quad(new Brush(poseStack.last(), buffers.getBuffer(COLORED), color), minX, minZ, maxX, maxZ, y, minX, minZ, maxX, maxZ);
    }

    /** A flat surface of ordinary lava that shows the whole texture. */
    static void lavaSurface(PoseStack poseStack, MultiBufferSource buffers, float min, float max, float y) {
        quad(new Brush(poseStack.last(), buffers.getBuffer(LAVA), 0xFFFFFF), min, min, max, max, y, 0.0F, 0.0F, 1.0F, 1.0F);
    }

    private static void quad(Brush brush, float minX, float minZ, float maxX, float maxZ, float y, float minU, float minV, float maxU, float maxV) {
        brush.vertex(minX, y, minZ, minU, minV);
        brush.vertex(minX, y, maxZ, minU, maxV);
        brush.vertex(maxX, y, maxZ, maxU, maxV);
        brush.vertex(maxX, y, minZ, maxU, minV);
    }

    /**
     * Metal that runs out of a spout and falls down. The pose has its origin where it starts to fall.
     *
     * @param side   where the spout points
     * @param offset how far the metal runs before it falls
     * @param drop   how far it comes down on the way
     */
    static void stream(PoseStack poseStack, MultiBufferSource buffers, MetalStream stream, Direction side, float offset, float drop) {
        Brush brush = new Brush(poseStack.last(), buffers.getBuffer(COLORED), brighter(stream.color()));
        float flow = Util.getMillis() / 100L % 16L / 16.0F;
        float length = stream.length();
        // Forward and sideways
        float fx = side.getStepX();
        float fz = side.getStepZ();
        float sx = -fz * WIDTH;
        float sz = fx * WIDTH;
        float dx = fx * DEPTH;
        float dz = fz * DEPTH;
        float ox = -fx * offset;
        float oz = -fz * offset;
        float minU = 0.5F - WIDTH;
        float maxU = 0.5F + WIDTH;

        // The falling part: front, back and sides
        strip(brush, dx + sx, 0.0F, dz + sz, dx - sx, 0.0F, dz - sz, dx, -length, dz, sx, sz, minU, maxU, flow, flow + length);
        strip(brush, sx, DEPTH, sz, -sx, DEPTH, -sz, 0.0F, -length, 0.0F, sx, sz, minU, maxU, flow, flow + length);
        for (int sign = -1; sign <= 1; sign += 2) {
            brush.vertex(sign * sx, DEPTH, sign * sz, 0.0F, flow);
            brush.vertex(dx + sign * sx, 0.0F, dz + sign * sz, DEPTH, flow);
            brush.vertex(dx + sign * sx, -length, dz + sign * sz, DEPTH, flow + length);
            brush.vertex(sign * sx, -length, sign * sz, 0.0F, flow + length);
        }
        // Over the edge
        brush.vertex(sx, DEPTH, sz, maxU, flow);
        brush.vertex(-sx, DEPTH, -sz, minU, flow);
        brush.vertex(dx - sx, 0.0F, dz - sz, minU, flow + DEPTH);
        brush.vertex(dx + sx, 0.0F, dz + sz, maxU, flow + DEPTH);
        // The part inside the spout: top, bottom and sides
        for (float y = 0.0F; y <= DEPTH; y += DEPTH) {
            brush.vertex(ox + sx, drop + y, oz + sz, maxU, flow - offset);
            brush.vertex(ox - sx, drop + y, oz - sz, minU, flow - offset);
            brush.vertex(-sx, y, -sz, minU, flow);
            brush.vertex(sx, y, sz, maxU, flow);
        }
        for (int sign = -1; sign <= 1; sign += 2) {
            brush.vertex(ox + sign * sx, drop + DEPTH, oz + sign * sz, 0.0F, flow - offset);
            brush.vertex(ox + sign * sx, drop, oz + sign * sz, DEPTH, flow - offset);
            brush.vertex(sign * sx, 0.0F, sign * sz, DEPTH, flow);
            brush.vertex(sign * sx, DEPTH, sign * sz, 0.0F, flow);
        }
    }

    /** From an edge straight down to another one around the given point. */
    private static void strip(
        Brush brush, float x1, float y1, float z1, float x2, float y2, float z2, float bottomX, float bottomY, float bottomZ, float sx, float sz,
        float minU, float maxU, float minV, float maxV
    ) {
        brush.vertex(x1, y1, z1, maxU, minV);
        brush.vertex(x2, y2, z2, minU, minV);
        brush.vertex(bottomX - sx, bottomY, bottomZ - sz, minU, maxV);
        brush.vertex(bottomX + sx, bottomY, bottomZ + sz, maxU, maxV);
    }

    /** Everything glows, so all sides are lit as if they faced up. */
    private record Brush(PoseStack.Pose pose, VertexConsumer buffer, int color) {
        void vertex(float x, float y, float z, float u, float v) {
            buffer.addVertex(pose, x, y, z)
                .setColor(0xFF000000 | color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
        }
    }
}
