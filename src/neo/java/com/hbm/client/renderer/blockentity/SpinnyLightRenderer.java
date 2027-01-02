package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.SpinnyLightBlock;
import com.hbm.blockentity.SpinnyLightBlockEntity;
import com.hbm.client.model.ObjModel;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** A lamp under colored glass, and two cones of light while it is on. */
public final class SpinnyLightRenderer implements BlockEntityRenderer<SpinnyLightBlockEntity> {
    static final ResourceLocation MODEL = ObjModel.location("spinny_light");
    static final RenderType SOLID = RenderType.entityCutoutNoCull(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/blocks/spinnylight.png"));
    static final RenderType GLASS = RenderType.entityTranslucent(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/blocks/spinnylight.png"));
    private static final int GLASS_ALPHA = 156;
    private static final int BEAM_ALPHA = 166;
    private static final float DEGREES_PER_TICK = 7.0F;
    private static final float BEAM_LENGTH = 5.0F;
    private static final float BEAM_RADIUS = 3.0F;
    private static final float BEAM_HEIGHT = 0.1708F;
    private static final int SIDES = 12;

    private static int color(DyeColor color) {
        return color == DyeColor.RED ? 0xFF0000 : color.getTextureDiffuseColor() & 0xFFFFFF;
    }

    @Override
    public void render(SpinnyLightBlockEntity light, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        BlockState state = light.getBlockState();
        boolean powered = state.getValue(SpinnyLightBlock.POWERED);
        int color = color(state.getValue(SpinnyLightBlock.COLOR));
        float turn = powered && light.getLevel() != null ? (light.getLevel().getGameTime() % 360L + partialTick) * DEGREES_PER_TICK : 0.0F;
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(state.getValue(SpinnyLightBlock.FACING).getRotation());
        poseStack.translate(0.0D, -0.5D, 0.0D);
        ObjModel.get(MODEL, "base").render(poseStack.last(), buffers.getBuffer(SOLID), packedLight);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(turn));
        ObjModel.get(MODEL, "light").render(poseStack.last(), buffers.getBuffer(SOLID), powered ? LightTexture.FULL_BRIGHT : packedLight);
        if (powered) {
            renderBeams(poseStack.last(), buffers.getBuffer(EffectRenderTypes.GLOW), color);
        }
        poseStack.popPose();
        int glass = FastColor.ARGB32.color(GLASS_ALPHA, color);
        if (powered) {
            ObjModel.get(MODEL, "dome").renderShifted(poseStack.last(), buffers.getBuffer(EffectRenderTypes.WARNING_LIGHT), 0.0F, 0.0F, glass);
        } else {
            ObjModel.get(MODEL, "dome").render(poseStack.last(), buffers.getBuffer(GLASS), packedLight, glass);
        }
        poseStack.popPose();
    }

    private static void renderBeams(PoseStack.Pose pose, VertexConsumer buffer, int color) {
        int near = FastColor.ARGB32.color(BEAM_ALPHA, color);
        for (int side = 0; side < SIDES; side++) {
            float from = Mth.TWO_PI * side / SIDES;
            float to = Mth.TWO_PI * (side + 1) / SIDES;
            for (float length : new float[] {-BEAM_LENGTH, BEAM_LENGTH}) {
                buffer.addVertex(pose, 0.0F, BEAM_HEIGHT, 0.0F).setColor(near);
                buffer.addVertex(pose, 0.0F, BEAM_HEIGHT, 0.0F).setColor(near);
                buffer.addVertex(pose, length, BEAM_HEIGHT + Mth.cos(from) * BEAM_RADIUS, Mth.sin(from) * BEAM_RADIUS).setColor(color);
                buffer.addVertex(pose, length, BEAM_HEIGHT + Mth.cos(to) * BEAM_RADIUS, Mth.sin(to) * BEAM_RADIUS).setColor(color);
            }
        }
    }

    @Override
    public AABB getRenderBoundingBox(SpinnyLightBlockEntity light) {
        return new AABB(light.getBlockPos()).inflate(BEAM_LENGTH + 1.0D);
    }
}
