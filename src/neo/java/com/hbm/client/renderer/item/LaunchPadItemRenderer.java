package com.hbm.client.renderer.item;

import com.hbm.client.renderer.blockentity.LaunchPadRenderer;
import com.hbm.registry.HbmItems;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Draws the launch pad in inventories and hands as it looks when it is placed. */
public final class LaunchPadItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final float SCALE = 0.3F;

    private LaunchPadItemRenderer(Minecraft minecraft) {
        super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
    }

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private LaunchPadItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new LaunchPadItemRenderer(Minecraft.getInstance());
                }
                return renderer;
            }
        }, HbmItems.LAUNCH_PAD.get());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.3F, 0.5F);
        poseStack.scale(SCALE, SCALE, SCALE);
        LaunchPadRenderer.renderPad(poseStack, buffers, light);
        poseStack.popPose();
    }
}
