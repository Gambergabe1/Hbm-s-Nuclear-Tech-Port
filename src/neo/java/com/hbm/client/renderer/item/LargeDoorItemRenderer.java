package com.hbm.client.renderer.item;

import com.hbm.block.door.LargeDoorBlock;
import com.hbm.client.renderer.blockentity.LargeDoorRenderer;
import com.hbm.door.LargeDoor;
import com.hbm.registry.HbmBlockEntityTypes;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Draws doors in inventories and hands as they look when they are placed, shrunk to the size of a block. */
public final class LargeDoorItemRenderer extends BlockEntityWithoutLevelRenderer {
    private LargeDoorItemRenderer(Minecraft minecraft) {
        super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
    }

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private LargeDoorItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new LargeDoorItemRenderer(Minecraft.getInstance());
                }
                return renderer;
            }
        }, HbmBlockEntityTypes.LARGE_DOOR.get().getValidBlocks().stream().map(Block::asItem).toArray(Item[]::new));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        if (!(stack.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof LargeDoorBlock block)) {
            return;
        }
        LargeDoor door = block.door();
        BoundingBox box = door.bounds();
        float scale = 1.0F / Math.max(Math.max(box.getXSpan(), box.getYSpan()), box.getZSpan());
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-(box.minX() + box.maxX()) / 2.0F, -box.getYSpan() / 2.0F, -(box.minZ() + box.maxZ()) / 2.0F);
        LargeDoorRenderer.renderItem(door, poseStack, buffers, light);
        poseStack.popPose();
    }
}
