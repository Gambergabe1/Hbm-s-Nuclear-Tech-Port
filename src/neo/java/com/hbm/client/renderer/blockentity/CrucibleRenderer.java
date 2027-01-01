package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.foundry.CrucibleBlockEntity;
import com.hbm.foundry.MetalStream;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** Draws the tub, the metal inside and what pours out of the two spouts. */
public final class CrucibleRenderer implements BlockEntityRenderer<CrucibleBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/crucible", "Main", "crucible_heat");
    private static final float SPOUT_DISTANCE = 1.875F;
    private static final float SPOUT_LENGTH = 0.625F;

    @Override
    public void render(CrucibleBlockEntity crucible, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (crucible.getLevel() == null) {
            return;
        }
        Direction facing = crucible.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
        int light = LevelRenderer.getLightColor(crucible.getLevel(), crucible.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (facing) {
            case WEST -> 180.0F;
            case SOUTH -> 270.0F;
            case EAST -> 0.0F;
            default -> 90.0F;
        }));
        BODY.render(poseStack, buffers, light);
        poseStack.popPose();
        float level = crucible.fillLevel();
        if (level > 0.0F) {
            MoltenMetalRenderer.lavaSurface(poseStack, buffers, -1.0F, 1.0F, 0.5F + level);
        }
        renderStream(poseStack, buffers, crucible.frontStream(), facing);
        renderStream(poseStack, buffers, crucible.backStream(), facing.getOpposite());
        poseStack.popPose();
    }

    private static void renderStream(PoseStack poseStack, MultiBufferSource buffers, MetalStream stream, Direction side) {
        if (stream.isPouring()) {
            poseStack.pushPose();
            poseStack.translate(side.getStepX() * SPOUT_DISTANCE, 0.0F, side.getStepZ() * SPOUT_DISTANCE);
            MoltenMetalRenderer.stream(poseStack, buffers, stream, side, SPOUT_LENGTH, SPOUT_LENGTH);
            poseStack.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(CrucibleBlockEntity crucible) {
        // With the streams
        return new AABB(crucible.getBlockPos()).inflate(2.0D, 1.0D, 2.0D).expandTowards(0.0D, -7.0D, 0.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
