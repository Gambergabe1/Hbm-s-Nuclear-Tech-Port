package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.BreederBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.AABB;

/** The model is twice as large as the machine. */
public final class BreederRenderer implements BlockEntityRenderer<BreederBlockEntity> {
    private static final MachinePart BODY = new MachinePart("reactors/breeder", "breeder");

    @Override
    public void render(BreederBlockEntity breeder, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (breeder.getLevel() == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (breeder.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 90.0F;
            case WEST -> 180.0F;
            case SOUTH -> 270.0F;
            default -> 0.0F;
        }));
        poseStack.scale(0.5F, 0.5F, 0.5F);
        BODY.render(poseStack, buffers, LevelRenderer.getLightColor(breeder.getLevel(), breeder.getBlockPos().above(3)));
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(BreederBlockEntity breeder) {
        return new AABB(breeder.getBlockPos()).expandTowards(0.0D, 2.0D, 0.0D).inflate(0.5D);
    }
}
