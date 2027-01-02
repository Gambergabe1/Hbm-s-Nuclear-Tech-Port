package com.hbm.client.renderer.item;

import com.hbm.client.renderer.SoyuzModel;
import com.hbm.client.renderer.blockentity.RadarRenderer;
import com.hbm.client.renderer.blockentity.SatelliteDockRenderer;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmItems;
import com.hbm.satellite.SoyuzSkin;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Draws the Soyuz and everything around it in inventories and hands. */
public final class SpaceflightItemRenderer extends BlockEntityWithoutLevelRenderer {
    private SpaceflightItemRenderer(Minecraft minecraft) {
        super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
    }

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private SpaceflightItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new SpaceflightItemRenderer(Minecraft.getInstance());
                }
                return renderer;
            }
        }, HbmItems.MISSILE_SOYUZ0.get(), HbmItems.MISSILE_SOYUZ1.get(), HbmItems.MISSILE_SOYUZ2.get(),
            HbmBlocks.MACHINE_RADAR.get().asItem(), HbmBlocks.SAT_DOCK.get().asItem(), HbmBlocks.SOYUZ_LAUNCHER.get().asItem(), HbmBlocks.SOYUZ_CAPSULE.get().asItem());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        if (stack.is(HbmBlocks.MACHINE_RADAR.get().asItem())) {
            resize(poseStack, 0.4F, 2.25F);
            RadarRenderer.renderRadar(poseStack, buffers, light, 0.0F);
        } else if (stack.is(HbmBlocks.SAT_DOCK.get().asItem())) {
            resize(poseStack, 0.33F, 0.75F);
            SatelliteDockRenderer.renderPad(poseStack, buffers, light);
        } else if (stack.is(HbmBlocks.SOYUZ_CAPSULE.get().asItem())) {
            resize(poseStack, 0.42F, 2.24F);
            SoyuzModel.renderCapsule(false, poseStack, buffers, light);
        } else if (stack.is(HbmBlocks.SOYUZ_LAUNCHER.get().asItem())) {
            resize(poseStack, 1.0F / 61.5F, 61.5F);
            SoyuzModel.renderLauncher(0.0F, poseStack, buffers, light);
        } else {
            SoyuzSkin skin = SoyuzSkin.of(stack);
            if (skin != null) {
                resize(poseStack, 1.0F / SoyuzModel.HEIGHT, SoyuzModel.HEIGHT);
                SoyuzModel.renderRocket(skin, poseStack, buffers, light);
            }
        }
        poseStack.popPose();
    }

    /** Models stand on their origin; this puts their middle there. */
    private static void resize(PoseStack poseStack, float scale, float height) {
        poseStack.scale(scale, scale, scale);
        poseStack.translate(0.0F, -height / 2.0F, 0.0F);
    }
}
