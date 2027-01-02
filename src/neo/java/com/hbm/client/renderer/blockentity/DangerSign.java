package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.api.fluid.FluidDanger;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** The square that stands on its corner and tells how dangerous the contents of a tank are. */
final class DangerSign {
    private static final RenderType RENDER_TYPE =
        RenderType.entityTranslucent(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/misc/danger_diamond.png"));
    private static final float TEXTURE_SIZE = 256.0F;
    /** Texels from one corner to the opposite one. */
    private static final float SIZE = 139.0F;
    private static final float FIELD_DISTANCE = 33.0F / SIZE;
    private static final float TEXT_DEPTH = 0.01F;

    private DangerSign() {
    }

    /** One block high, around the origin, facing south. */
    static void render(PoseStack poseStack, MultiBufferSource buffers, FluidDanger danger, int light) {
        Brush brush = new Brush(poseStack.last(), buffers.getBuffer(RENDER_TYPE), light);
        brush.texels(0.0F, 0.0F, 0.0F, 5, 45, 139, 139);
        number(brush, -FIELD_DISTANCE, 0.0F, danger.health());
        number(brush, 0.0F, FIELD_DISTANCE, danger.flammability());
        number(brush, FIELD_DISTANCE, 0.0F, danger.reactivity());
        if (danger.symbol() != FluidDanger.Symbol.NONE) {
            brush.texels(0.0F, -FIELD_DISTANCE, TEXT_DEPTH, danger.symbol().u(), danger.symbol().v(), 59, 59);
        }
    }

    /** There is no digit for 6, which is off the scale. */
    private static void number(Brush brush, float x, float y, int value) {
        if (value < FluidDanger.MAX) {
            brush.texels(x, y, TEXT_DEPTH, value == 0 ? 125 : 5 + (value - 1) * 24, 5, 20, 28);
        }
    }

    private record Brush(PoseStack.Pose pose, VertexConsumer buffer, int light) {
        /** A piece of the texture in its size on the sign. */
        void texels(float x, float y, float z, int u, int v, int width, int height) {
            float halfWidth = width / SIZE * 0.5F;
            float halfHeight = height / SIZE * 0.5F;
            vertex(x - halfWidth, y - halfHeight, z, u, v + height);
            vertex(x + halfWidth, y - halfHeight, z, u + width, v + height);
            vertex(x + halfWidth, y + halfHeight, z, u + width, v);
            vertex(x - halfWidth, y + halfHeight, z, u, v);
        }

        private void vertex(float x, float y, float z, int u, int v) {
            buffer.addVertex(pose, x, y, z)
                .setColor(-1)
                .setUv(u / TEXTURE_SIZE, v / TEXTURE_SIZE)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
        }
    }
}
