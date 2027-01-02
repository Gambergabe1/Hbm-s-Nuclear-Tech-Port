package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.FluidTankBlockEntity;
import com.hbm.client.model.ObjModel;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.hbm.client.renderer.effect.EnergyBeams;
import com.hbm.machine.ShownFluid;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

import org.joml.Matrix4f;

/** The fluid floats as a ball between the magnets, which grows with the amount. */
public final class MagneticTankRenderer implements BlockEntityRenderer<FluidTankBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/orbus", "orbus");
    private static final ResourceLocation BALL = ObjModel.location("sphere_uv");
    private static final float BEAM_LENGTH = 3.0F;
    private static final int BEAM_SEGMENTS = 6;
    private static final int SPIRAL_COLOR = 0xFF101020;
    private static final int JITTER_COLOR = 0xFF202060;

    @Override
    public void render(FluidTankBlockEntity machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        int light = MachinePose.light(machine, 5);
        poseStack.pushPose();
        MachinePose.turn(poseStack, machine.getBlockState());
        poseStack.translate(0.5D, 0.0D, 0.5D);
        BODY.render(poseStack, buffers, light);
        ShownFluid shown = machine.getShownFluid();
        if (!shown.fluid().isEmpty()) {
            long time = machine.getLevel().getGameTime();
            float level = shown.level();
            poseStack.pushPose();
            poseStack.translate(0.0F, 2.5F + Mth.sin((time % 24_000L + partialTick) * 0.1F) * 0.125F * level, 0.0F);
            poseStack.scale(level, level, level);
            FluidShapes.model(ObjModel.get(BALL), poseStack, buffers, shown.fluid(), light);
            poseStack.popPose();

            poseStack.pushPose();
            poseStack.translate(0.0D, 1.0D, 0.0D);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            VertexConsumer buffer = buffers.getBuffer(EffectRenderTypes.GLOW);
            Matrix4f pose = poseStack.last().pose();
            EnergyBeams.render(buffer, pose, BEAM_LENGTH, 1, level * 0.5F, SPIRAL_COLOR, EnergyBeams.spiral(0.0F, 0.0F));
            EnergyBeams.render(buffer, pose, BEAM_LENGTH, BEAM_SEGMENTS, 0.0625F * level, JITTER_COLOR, EnergyBeams.jitter(time / 2L, level));
            EnergyBeams.render(buffer, pose, BEAM_LENGTH, BEAM_SEGMENTS, 0.0625F * level, JITTER_COLOR, EnergyBeams.jitter(time / 4L, level));
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(FluidTankBlockEntity machine) {
        return MachinePose.bounds(machine);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
