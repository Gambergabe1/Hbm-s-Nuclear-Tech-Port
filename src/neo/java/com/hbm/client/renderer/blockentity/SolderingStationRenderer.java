package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.SolderingStationBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;

public final class SolderingStationRenderer implements BlockEntityRenderer<SolderingStationBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/soldering_station", "soldering_station");

    private final ItemRenderer itemRenderer;

    public SolderingStationRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(SolderingStationBlockEntity station, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (station.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(station.getLevel(), station.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (station.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 90.0F;
            case WEST -> 180.0F;
            case SOUTH -> 270.0F;
            default -> 0.0F;
        }));
        poseStack.translate(-0.5D, 0.0D, 0.5D);
        BODY.render(poseStack, buffers, light);

        if (!station.getProduct().isEmpty()) {
            poseStack.translate(0.0D, 1.125D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            itemRenderer.renderStatic(station.getProduct(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, poseStack, buffers, station.getLevel(), 0);
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(SolderingStationBlockEntity station) {
        return new AABB(station.getBlockPos()).inflate(1.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
