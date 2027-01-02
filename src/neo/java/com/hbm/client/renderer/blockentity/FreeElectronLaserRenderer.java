package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.FreeElectronLaserBlockEntity;
import com.hbm.machine.Wavelength;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.util.FastColor;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class FreeElectronLaserRenderer implements BlockEntityRenderer<FreeElectronLaserBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/fel", "fel");
    private static final int BEAM_LAYERS = 3;
    private static final float BEAM_RADIUS = 0.0625F;
    /** Where the beam leaves the machine. */
    private static final float FRONT = -1.5F;

    @Override
    public void render(FreeElectronLaserBlockEntity laser, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (laser.getLevel() == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (laser.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case WEST -> 90.0F;
            case SOUTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        }));
        BODY.render(poseStack, buffers, LevelRenderer.getLightColor(laser.getLevel(), laser.getBlockPos().above(3)));
        Wavelength beam = laser.getBeam();
        if (beam != Wavelength.NONE) {
            poseStack.translate(0.0F, 1.5F, 0.0F);
            VertexConsumer buffer = buffers.getBuffer(RenderType.lightning());
            for (int layer = 1; layer <= BEAM_LAYERS; layer++) {
                // White inside, coloured outside.
                int color = FastColor.ARGB32.lerp((layer - 1) / (BEAM_LAYERS - 1.0F), 0xFFFFFFFF, 0xFF000000 | beam.beamColor(laser.getLevel().getGameTime()));
                renderBeam(poseStack.last().pose(), buffer, BEAM_RADIUS * layer / BEAM_LAYERS, 0.5F - laser.getDistance(), color);
            }
        }
        poseStack.popPose();
    }

    private static void renderBeam(Matrix4f pose, VertexConsumer buffer, float radius, float end, int color) {
        float[][] corners = {{-radius, -radius}, {radius, -radius}, {radius, radius}, {-radius, radius}};
        for (int i = 0; i < corners.length; i++) {
            float[] from = corners[i];
            float[] to = corners[(i + 1) % corners.length];
            buffer.addVertex(pose, from[0], from[1], end).setColor(color);
            buffer.addVertex(pose, to[0], to[1], end).setColor(color);
            buffer.addVertex(pose, to[0], to[1], FRONT).setColor(color);
            buffer.addVertex(pose, from[0], from[1], FRONT).setColor(color);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(FreeElectronLaserBlockEntity laser) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(FreeElectronLaserBlockEntity laser) {
        return new AABB(laser.getBlockPos()).inflate(FreeElectronLaserBlockEntity.RANGE, 3.0D, FreeElectronLaserBlockEntity.RANGE);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
