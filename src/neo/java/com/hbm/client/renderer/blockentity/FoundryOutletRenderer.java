package com.hbm.client.renderer.blockentity;

import com.hbm.block.foundry.FoundryOutletBlock;
import com.hbm.blockentity.foundry.FoundryOutletBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** Draws the metal that an outlet lets out. */
public final class FoundryOutletRenderer implements BlockEntityRenderer<FoundryOutletBlockEntity> {
    @Override
    public void render(FoundryOutletBlockEntity outlet, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (outlet.stream().isPouring() && outlet.getBlockState().getBlock() instanceof FoundryOutletBlock) {
            Direction side = outlet.getBlockState().getValue(FoundryOutletBlock.FACING);
            poseStack.pushPose();
            poseStack.translate(0.5F - side.getStepX() * 0.125F, 0.14F, 0.5F - side.getStepZ() * 0.125F);
            MoltenMetalRenderer.stream(poseStack, buffers, outlet.stream(), side, 0.375F, 0.0F);
            poseStack.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(FoundryOutletBlockEntity outlet) {
        return new AABB(outlet.getBlockPos()).expandTowards(0.0D, -4.0D, 0.0D);
    }
}
