package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.block.PumpjackBlock;
import com.hbm.blockentity.PumpjackBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The crank rocks the head, which lifts the carriage on two pairs of cables. */
public final class PumpjackRenderer implements BlockEntityRenderer<PumpjackBlockEntity> {
    private static final MachinePart BASE = new MachinePart("pumpjack", "Base", "pumpjack");
    private static final MachinePart ROTOR = new MachinePart("pumpjack", "Rotor", "pumpjack");
    private static final MachinePart HEAD = new MachinePart("pumpjack", "Head", "pumpjack");
    private static final MachinePart CARRIAGE = new MachinePart("pumpjack", "Carriage", "pumpjack");
    private static final RenderType CABLE = RenderType.entityCutoutNoCull(ResourceLocation.withDefaultNamespace("textures/misc/white.png"));
    private static final int CABLE_COLOR = 0xFF999999;
    private static final float CABLE_WIDTH = 0.05F;
    private static final Vec3 CRANK = new Vec3(0.0D, 1.5D, -5.5D);
    private static final Vec3 PIVOT = new Vec3(0.0D, 3.5D, -3.5D);
    /** How far the front of the head is from the pivot; the cables run over it in steps of this angle. */
    private static final double HEAD_RADIUS = 2.53125D;
    private static final float HEAD_STEP = Mth.TWO_PI / 32.0F;

    public PumpjackRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PumpjackBlockEntity pumpjack, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (pumpjack.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(pumpjack.getLevel(), pumpjack.getBlockPos().above());
        float angle = pumpjack.getRotation(partialTick);
        float sine = Mth.sin(angle * Mth.DEG_TO_RAD);
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (pumpjack.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case WEST -> 180.0F;
            case SOUTH -> 270.0F;
            case EAST -> 0.0F;
            default -> 90.0F;
        }));
        BASE.render(poseStack, buffers, light);
        renderTurned(ROTOR, CRANK, angle - 90.0F, poseStack, buffers, light);
        renderTurned(HEAD, PIVOT, sine * 0.25F * Mth.RAD_TO_DEG, poseStack, buffers, light);
        poseStack.pushPose();
        poseStack.translate(0.0D, -sine, 0.0D);
        CARRIAGE.render(poseStack, buffers, light);
        poseStack.popPose();
        renderCables(angle, sine, poseStack.last(), buffers.getBuffer(CABLE), light);
        poseStack.popPose();
    }

    private static void renderTurned(MachinePart part, Vec3 center, float degrees, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(center.x, center.y, center.z);
        poseStack.mulPose(Axis.XP.rotationDegrees(degrees));
        poseStack.translate(-center.x, -center.y, -center.z);
        part.render(poseStack, buffers, light);
        poseStack.popPose();
    }

    private static void renderCables(float angle, float sine, PoseStack.Pose pose, VertexConsumer buffer, int light) {
        float headAngle = -sine * 0.25F;
        Vec3 crank = CRANK.add(new Vec3(0.0D, 0.5D, 0.0D).xRot((90.0F - angle) * Mth.DEG_TO_RAD));
        Vec3 back = PIVOT.add(new Vec3(0.0D, 0.0D, -2.0D).xRot(headAngle));
        Vec3 front = PIVOT.add(new Vec3(0.0D, 0.0D, 1.0D).xRot(headAngle));
        for (int side = -1; side <= 1; side += 2) {
            for (double offset : new double[] {-0.0625D, 0.0625D}) {
                renderCable(crank.add(0.53125D * side, 0.0D, offset), back.add(0.53125D * side, 0.0D, offset), pose, buffer, light);
            }
            for (double x : new double[] {0.21875D * side, 0.28125D * side}) {
                Vec3 previous = null;
                for (int step = -3; step <= 1; step++) {
                    Vec3 radius = new Vec3(0.0D, 0.0D, HEAD_RADIUS).xRot(headAngle - HEAD_STEP * step);
                    // Below the head the cable hangs straight down.
                    Vec3 point = new Vec3(x, front.y + radius.y, radius.y < 0.0D ? 0.015625D : front.z + radius.z);
                    if (previous != null) {
                        renderCable(previous, point, pose, buffer, light);
                    }
                    previous = point;
                }
                renderCable(new Vec3(x, 2.0D - sine, 0.0D), previous, pose, buffer, light);
            }
            for (int z = -1; z <= 1; z += 2) {
                renderCable(new Vec3(0.03125D * side, 0.75D, 0.03125D * z), new Vec3(0.03125D * side, 1.5D - sine, 0.03125D * z), pose, buffer, light);
            }
        }
    }

    /** Two strips that cross each other. */
    private static void renderCable(Vec3 from, Vec3 to, PoseStack.Pose pose, VertexConsumer buffer, int light) {
        for (int strip = 0; strip < 2; strip++) {
            float x = strip == 0 ? CABLE_WIDTH : 0.0F;
            float z = strip == 0 ? 0.0F : CABLE_WIDTH;
            addVertex(from, x, z, pose, buffer, light);
            addVertex(from, -x, -z, pose, buffer, light);
            addVertex(to, -x, -z, pose, buffer, light);
            addVertex(to, x, z, pose, buffer, light);
        }
    }

    private static void addVertex(Vec3 point, float x, float z, PoseStack.Pose pose, VertexConsumer buffer, int light) {
        buffer.addVertex(pose, (float) point.x + x, (float) point.y, (float) point.z + z)
            .setColor(CABLE_COLOR)
            .setUv(0.5F, 0.5F)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light)
            .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public AABB getRenderBoundingBox(PumpjackBlockEntity pumpjack) {
        return pumpjack.getBlockState().getBlock() instanceof PumpjackBlock block
            ? block.boundsInWorld(pumpjack.getBlockState(), pumpjack.getBlockPos()).inflate(1.0D)
            : new AABB(pumpjack.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
