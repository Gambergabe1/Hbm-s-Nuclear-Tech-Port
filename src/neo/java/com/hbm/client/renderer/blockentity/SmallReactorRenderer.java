package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.reactor.AbstractReactorBlockEntity;
import com.hbm.blockentity.reactor.SmallReactorBlockEntity;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** The rods move up when they are pulled out. In water the core glows blue. */
public final class SmallReactorRenderer implements BlockEntityRenderer<SmallReactorBlockEntity> {
    private static final MachinePart BASE = new MachinePart("reactors/reactor_small_base", "reactor_small_base");
    private static final MachinePart RODS = new MachinePart("reactors/reactor_small_rods", "reactor_small_rods");
    private static final float GLOW_START = 0.285F;
    private static final float GLOW_END = 0.7F;
    private static final float GLOW_STEP = 0.025F;
    private static final float GLOW_CENTER = 1.375F;
    private static final float FULL_GLOW = 0.15F;

    @Override
    public void render(SmallReactorBlockEntity reactor, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (reactor.getLevel() == null) {
            return;
        }
        int light = light(reactor.getLevel(), reactor.getBlockPos());
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - reactor.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING).toYRot()));
        BASE.render(poseStack, buffers, light);
        poseStack.pushPose();
        poseStack.translate(0.0F, Mth.clamp(reactor.getRods() / (float) AbstractReactorBlockEntity.MAX_RODS, 0.0F, 1.0F), 0.0F);
        RODS.render(poseStack, buffers, light);
        poseStack.popPose();
        if (reactor.getCoreHeat() > 0 && reactor.isSubmerged()) {
            renderGlow(poseStack, buffers.getBuffer(EffectRenderTypes.GLOW), (float) reactor.getCoreHeat() / AbstractReactorBlockEntity.MAX_CORE_HEAT);
        }
        poseStack.popPose();
    }

    /** It is as bright as the brightest place around it. */
    private static int light(Level level, BlockPos pos) {
        int block = 0;
        int sky = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            int light = LevelRenderer.getLightColor(level, pos.above().relative(side));
            block = Math.max(block, LightTexture.block(light));
            sky = Math.max(sky, LightTexture.sky(light));
        }
        int top = LevelRenderer.getLightColor(level, pos.above(3));
        return LightTexture.pack(Math.max(block, LightTexture.block(top)), Math.max(sky, LightTexture.sky(top)));
    }

    private static void renderGlow(PoseStack poseStack, VertexConsumer buffer, float heat) {
        PoseStack.Pose pose = poseStack.last();
        float alpha = Math.min(1.0F, 0.002F + FULL_GLOW * heat);
        for (float size = GLOW_START; size < GLOW_END; size += GLOW_STEP) {
            float low = GLOW_CENTER - size;
            float high = GLOW_CENTER + size;
            float[][] corners = {{-size, -size}, {size, -size}, {size, size}, {-size, size}};
            for (int i = 0; i < corners.length; i++) {
                float[] from = corners[i];
                float[] to = corners[(i + 1) % corners.length];
                vertex(buffer, pose, from[0], low, from[1], alpha);
                vertex(buffer, pose, from[0], high, from[1], alpha);
                vertex(buffer, pose, to[0], high, to[1], alpha);
                vertex(buffer, pose, to[0], low, to[1], alpha);
            }
            for (float y : new float[] {low, high}) {
                for (float[] corner : corners) {
                    vertex(buffer, pose, corner[0], y, corner[1], alpha);
                }
            }
        }
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float z, float alpha) {
        buffer.addVertex(pose, x, y, z).setColor(0.4F, 0.9F, 1.0F, alpha);
    }

    @Override
    public AABB getRenderBoundingBox(SmallReactorBlockEntity reactor) {
        return new AABB(reactor.getBlockPos()).expandTowards(0.0D, 3.5D, 0.0D).inflate(0.5D);
    }
}
