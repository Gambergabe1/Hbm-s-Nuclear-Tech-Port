package com.hbm.client.renderer.item;

import com.hbm.client.renderer.TurretModel;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Draws turrets in inventories and hands as they look when they are placed. */
public final class TurretItemRenderer extends BlockEntityWithoutLevelRenderer {
    private TurretItemRenderer(Minecraft minecraft) {
        super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
    }

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        Item[] turrets = BuiltInRegistries.ITEM.stream().filter(item -> TurretModel.of(Block.byItem(item)) != null).toArray(Item[]::new);
        event.registerItem(new IClientItemExtensions() {
            private TurretItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new TurretItemRenderer(Minecraft.getInstance());
                }
                return renderer;
            }
        }, turrets);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        TurretModel model = TurretModel.of(Block.byItem(stack.getItem()));
        if (model == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.scale(model.scale(), model.scale(), model.scale());
        model.render(TurretModel.Pose.RESTING, poseStack, buffers, light);
        poseStack.popPose();
    }
}
