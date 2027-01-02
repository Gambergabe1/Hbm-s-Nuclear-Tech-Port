package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.SolarMirrorBlockEntity;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/** The mirror turns towards the boiler. Only many beams together are easy to see. */
public final class SolarMirrorRenderer implements BlockEntityRenderer<SolarMirrorBlockEntity> {
    private static final MachinePart BASE = new MachinePart("machines/solar_mirror", "Base", "solar_mirror");
    private static final MachinePart MIRROR = new MachinePart("machines/solar_mirror", "Mirror", "solar_mirror");
    private static final int BEAM_COLOR = 0x03FFFFFF;
    private static final float BEAM_RADIUS = 0.5F;
    private static final float SURFACE = 0.0625F;

    @Override
    public void render(SolarMirrorBlockEntity mirror, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (mirror.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(mirror.getLevel(), mirror.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        BASE.render(poseStack, buffers, light);
        poseStack.translate(0.0D, 1.0D, 0.0D);
        BlockPos target = mirror.getTarget();
        float distance = 0.0F;
        if (target != null) {
            BlockPos way = target.subtract(mirror.getBlockPos());
            distance = Mth.sqrt((float) way.distSqr(BlockPos.ZERO));
            poseStack.mulPose(Axis.YP.rotation(Mth.PI - (float) Mth.atan2(way.getZ(), way.getX())));
            poseStack.mulPose(Axis.ZP.rotation(Mth.HALF_PI - (float) Math.asin(Math.min(1.0F, (way.getY() + 0.5F) / distance))));
        }
        poseStack.pushPose();
        poseStack.translate(0.0D, -1.0D, 0.0D);
        MIRROR.render(poseStack, buffers, light);
        poseStack.popPose();
        if (mirror.isShining() && target != null) {
            renderBeam(poseStack.last().pose(), buffers.getBuffer(EffectRenderTypes.GLOW), distance - 1.0F);
        }
        poseStack.popPose();
    }

    private static void renderBeam(Matrix4f pose, VertexConsumer buffer, float end) {
        float[][] corners = {{-BEAM_RADIUS, -BEAM_RADIUS}, {BEAM_RADIUS, -BEAM_RADIUS}, {BEAM_RADIUS, BEAM_RADIUS}, {-BEAM_RADIUS, BEAM_RADIUS}};
        for (int i = 0; i < corners.length; i++) {
            float[] from = corners[i];
            float[] to = corners[(i + 1) % corners.length];
            buffer.addVertex(pose, from[0], SURFACE, from[1]).setColor(BEAM_COLOR);
            buffer.addVertex(pose, to[0], SURFACE, to[1]).setColor(BEAM_COLOR);
            buffer.addVertex(pose, to[0], end, to[1]).setColor(BEAM_COLOR);
            buffer.addVertex(pose, from[0], end, from[1]).setColor(BEAM_COLOR);
        }
    }

    @Override
    public AABB getRenderBoundingBox(SolarMirrorBlockEntity mirror) {
        AABB box = new AABB(mirror.getBlockPos()).inflate(0.5D);
        return mirror.isShining() && mirror.getTarget() != null ? box.minmax(new AABB(mirror.getTarget())) : box;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
