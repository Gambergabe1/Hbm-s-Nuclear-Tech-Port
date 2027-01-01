package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.foundry.FoundryMoldBlockEntity;
import com.hbm.foundry.FoundryMaterial;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Holder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the mold, the metal and the cast item. */
public final class FoundryMoldRenderer implements BlockEntityRenderer<FoundryMoldBlockEntity> {
    private static final float BOTTOM = 0.125F;

    private final ItemRenderer itemRenderer;

    public FoundryMoldRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(FoundryMoldBlockEntity basin, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        renderItem(basin, basin.mold(), 0.13F, poseStack, buffers, packedLight, packedOverlay);
        renderItem(basin, basin.result(), basin.isLarge() ? 0.875F : 0.25F, poseStack, buffers, packedLight, packedOverlay);
        Holder<FoundryMaterial> material = basin.material();
        int capacity = basin.capacity();
        if (material != null && capacity > 0) {
            float height = (basin.isLarge() ? 0.75F : 0.25F) * basin.amount() / capacity;
            MoltenMetalRenderer.surface(poseStack, buffers, BOTTOM, BOTTOM, 1.0F - BOTTOM, 1.0F - BOTTOM, BOTTOM + height, material.value().moltenColor());
        }
    }

    private void renderItem(FoundryMoldBlockEntity basin, ItemStack stack, float height, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        if (stack.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        if (stack.getItem() instanceof BlockItem) {
            poseStack.translate(0.5F, height - 0.352F, 0.5F);
            poseStack.scale(1.5F, 1.5F, 1.5F);
        } else {
            poseStack.translate(0.5F, height, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.scale(0.75F, 0.75F, 0.75F);
        }
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, poseStack, buffers, basin.getLevel(), 0);
        poseStack.popPose();
    }
}
