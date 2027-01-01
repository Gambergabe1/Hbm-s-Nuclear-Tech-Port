package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.ArcWelderBlockEntity;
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

public final class ArcWelderRenderer implements BlockEntityRenderer<ArcWelderBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/arc_welder", "arc_welder");

    private final ItemRenderer itemRenderer;

    public ArcWelderRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ArcWelderBlockEntity welder, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (welder.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(welder.getLevel(), welder.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (welder.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 90.0F;
            case WEST -> 180.0F;
            case SOUTH -> 270.0F;
            default -> 0.0F;
        }));
        poseStack.translate(-0.5D, 0.0D, 0.0D);
        BODY.render(poseStack, buffers, light);

        if (!welder.getProduct().isEmpty()) {
            poseStack.translate(0.0D, 1.125D, 0.0D);
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            itemRenderer.renderStatic(welder.getProduct(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, poseStack, buffers, welder.getLevel(), 0);
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(ArcWelderBlockEntity welder) {
        return new AABB(welder.getBlockPos()).inflate(1.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
