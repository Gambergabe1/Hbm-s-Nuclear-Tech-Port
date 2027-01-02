package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.darkfusion.DarkFusionCoreBlockEntity;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

import org.joml.Matrix4f;

/** A dark ball that waits, or one that glows in the color of its catalysts. */
public final class DarkFusionCoreRenderer implements BlockEntityRenderer<DarkFusionCoreBlockEntity> {
    private static final int SEGMENTS = 24;
    private static final int RINGS = 12;
    private static final float IDLE_RADIUS = 0.25F;
    private static final float IDLE_GLOW_RADIUS = 0.3125F;
    private static final int IDLE_COLOR = 0xFF1A1A1A;
    private static final int IDLE_GLOW = 0xFF0D1A33;
    /** Radius of the solid middle and of the innermost shell, for a glow of size one. */
    private static final float MIDDLE = 0.25F;
    private static final float FIRST_SHELL = 0.3F;
    private static final float SHELL_DISTANCE = 0.05F;
    private static final int SHELLS = 5;
    private static final float SHELL_BRIGHTNESS = 0.3F;

    public DarkFusionCoreRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(DarkFusionCoreBlockEntity core, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        Matrix4f pose = poseStack.last().pose();
        float size = core.getGlowSize();
        if (size <= 0.0F) {
            renderBall(buffers.getBuffer(EffectRenderTypes.DARKNESS), pose, IDLE_RADIUS, IDLE_COLOR);
            renderBall(buffers.getBuffer(EffectRenderTypes.GLOW), pose, IDLE_GLOW_RADIUS, IDLE_GLOW);
        } else {
            int color = 0xFF000000 | core.getGlowColor();
            renderBall(buffers.getBuffer(EffectRenderTypes.DARKNESS), pose, size * MIDDLE, color);
            VertexConsumer glow = buffers.getBuffer(EffectRenderTypes.GLOW);
            int shellColor = FastColor.ARGB32.lerp(SHELL_BRIGHTNESS, 0xFF000000, color);
            for (int shell = 0; shell < SHELLS; shell++) {
                renderBall(glow, pose, size * (FIRST_SHELL + SHELL_DISTANCE * shell), shellColor);
            }
        }
        poseStack.popPose();
    }

    private static void renderBall(VertexConsumer buffer, Matrix4f pose, float radius, int color) {
        for (int ring = 0; ring < RINGS; ring++) {
            for (int segment = 0; segment < SEGMENTS; segment++) {
                addVertex(buffer, pose, radius, segment, ring, color);
                addVertex(buffer, pose, radius, segment, ring + 1, color);
                addVertex(buffer, pose, radius, segment + 1, ring + 1, color);
                addVertex(buffer, pose, radius, segment + 1, ring, color);
            }
        }
    }

    private static void addVertex(VertexConsumer buffer, Matrix4f pose, float radius, int segment, int ring, int color) {
        float longitude = Mth.TWO_PI * segment / SEGMENTS;
        float latitude = Mth.PI * ring / RINGS;
        float around = Mth.sin(latitude) * radius;
        buffer.addVertex(pose, Mth.cos(longitude) * around, Mth.cos(latitude) * radius, Mth.sin(longitude) * around).setColor(color);
    }

    @Override
    public boolean shouldRenderOffScreen(DarkFusionCoreBlockEntity core) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(DarkFusionCoreBlockEntity core) {
        return new AABB(core.getBlockPos()).inflate(core.getGlowSize());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
