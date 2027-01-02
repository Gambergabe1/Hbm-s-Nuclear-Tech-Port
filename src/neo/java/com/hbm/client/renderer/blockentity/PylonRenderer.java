package com.hbm.client.renderer.blockentity;

import java.util.List;

import com.hbm.HbmNuclearTech;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.block.LargePylonBlock;
import com.hbm.block.SubstationBlock;
import com.hbm.blockentity.PylonBlockEntity;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Each pylon draws its own half of every wire. */
public final class PylonRenderer implements BlockEntityRenderer<PylonBlockEntity> {
    private static final Part POLE = Part.of("pylon", "modelpylon");
    private static final Part MAST = Part.of("pylon_large", "pylon_large");
    private static final Part SUBSTATION = Part.of("substation", "substation");
    private static final RenderType WIRE = RenderType.entityCutoutNoCull(ResourceLocation.withDefaultNamespace("textures/misc/white.png"));
    private static final int WIRE_COLOR = 0xFF292929;
    private static final int SEGMENTS = 10;
    /** How far a wire hangs down in the middle, in relation to half its length. */
    private static final double SAG = 0.045D;

    private record Part(ResourceLocation model, RenderType renderType) {
        private static Part of(String model, String texture) {
            return new Part(ObjModel.location("network/" + model), RenderType.entityCutoutNoCull(
                ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/network/" + texture + ".png")));
        }

        private void render(PoseStack poseStack, MultiBufferSource buffers, int light) {
            ObjModel.get(model).render(poseStack.last(), buffers.getBuffer(renderType), light);
        }
    }

    @Override
    public void render(PylonBlockEntity pylon, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (pylon.getLevel() == null) {
            return;
        }
        BlockState state = pylon.getBlockState();
        List<Vec3> mounts = pylon.mounts();
        int light = LevelRenderer.getLightColor(pylon.getLevel(), pylon.getBlockPos().above(Mth.ceil(mounts.getFirst().y)));
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        switch (state.getBlock()) {
            case LargePylonBlock mast -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(LargePylonBlock.rotation(state.getValue(AbstractMultiblockMachineBlock.FACING))));
                MAST.render(poseStack, buffers, light);
            }
            case SubstationBlock substation -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(state.getValue(AbstractMultiblockMachineBlock.FACING).getAxis() == Direction.Axis.Z ? 90.0F : 0.0F));
                SUBSTATION.render(poseStack, buffers, light);
            }
            default -> POLE.render(poseStack, buffers, light);
        }
        poseStack.popPose();

        for (PylonBlockEntity other : pylon.remoteMembers()) {
            renderWires(poseStack.last(), buffers.getBuffer(WIRE), pylon, mounts, other, light);
        }
    }

    private static void renderWires(PoseStack.Pose pose, VertexConsumer buffer, PylonBlockEntity pylon, List<Vec3> mounts, PylonBlockEntity other, int light) {
        BlockPos offset = other.getBlockPos().subtract(pylon.getBlockPos());
        List<Vec3> ends = other.mounts().stream().map(Vec3.atLowerCornerOf(offset)::add).toList();
        int shift = length(mounts, ends, 0) <= length(mounts, ends, mounts.size() / 2) + 1.0E-4D ? 0 : mounts.size() / 2;
        float girth = mounts.size() == 1 ? 0.03125F : 0.055F;
        for (int i = 0; i < mounts.size(); i++) {
            Vec3 start = mounts.get(i);
            Vec3 half = ends.get((i + shift) % ends.size()).subtract(start).scale(0.5D);
            double sag = half.length() * 2.0D * SAG;
            Vec3 from = start;
            for (int segment = 1; segment <= SEGMENTS; segment++) {
                double progress = (double) segment / SEGMENTS;
                Vec3 to = start.add(half.scale(progress)).add(0.0D, -sag * Math.sin(progress * Mth.HALF_PI), 0.0D);
                renderSegment(pose, buffer, from, to, girth, light);
                from = to;
            }
        }
    }

    /** The sides of two pylons are connected so that the wires do not cross. */
    private static double length(List<Vec3> starts, List<Vec3> ends, int shift) {
        double length = 0.0D;
        for (int i = 0; i < starts.size(); i++) {
            length += starts.get(i).distanceTo(ends.get((i + shift) % ends.size()));
        }
        return length;
    }

    /** Three flat strips through each other, which look like a wire from every side. */
    private static void renderSegment(PoseStack.Pose pose, VertexConsumer buffer, Vec3 from, Vec3 to, float girth, int light) {
        for (int axis = 0; axis < 3; axis++) {
            float x = axis == 0 ? girth : 0.0F;
            float y = axis == 1 ? girth : 0.0F;
            float z = axis == 2 ? girth : 0.0F;
            vertex(pose, buffer, from, x, y, z, light);
            vertex(pose, buffer, from, -x, -y, -z, light);
            vertex(pose, buffer, to, -x, -y, -z, light);
            vertex(pose, buffer, to, x, y, z, light);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, Vec3 position, float x, float y, float z, int light) {
        buffer.addVertex(pose, (float) position.x + x, (float) position.y + y, (float) position.z + z)
            .setColor(WIRE_COLOR)
            .setUv(0.5F, 0.5F)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light)
            .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    /** Wires are often in view while the pylon itself is not. */
    @Override
    public boolean shouldRenderOffScreen(PylonBlockEntity pylon) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(PylonBlockEntity pylon) {
        return AABB.INFINITE;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
