package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.IsotopeCellBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;

/** Draws the plugs towards the cables and machines around a cell. */
public final class IsotopeCellRenderer implements BlockEntityRenderer<IsotopeCellBlockEntity> {
    private static final MachinePart CONNECTOR = new MachinePart("machines/rtg_connector", "rtg_connector");

    public IsotopeCellRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(IsotopeCellBlockEntity cell, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Level level = cell.getLevel();
        if (level == null) {
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (level.getCapability(Capabilities.EnergyStorage.BLOCK, cell.getBlockPos().relative(side), side.getOpposite()) == null) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(0.5D, 0.0D, 0.5D);
            poseStack.mulPose(Axis.YP.rotationDegrees(switch (side) {
                case NORTH -> 270.0F;
                case EAST -> 180.0F;
                case SOUTH -> 90.0F;
                default -> 0.0F;
            }));
            CONNECTOR.render(poseStack, buffers, packedLight);
            poseStack.popPose();
        }
    }
}
