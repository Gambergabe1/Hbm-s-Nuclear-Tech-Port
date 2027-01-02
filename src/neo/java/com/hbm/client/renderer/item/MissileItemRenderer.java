package com.hbm.client.renderer.item;

import java.util.List;

import com.hbm.client.model.ObjModel;
import com.hbm.client.renderer.projectile.MissileRenderer;
import com.hbm.item.CustomMissileItem;
import com.hbm.item.MissilePartItem;
import com.hbm.missile.Missile;
import com.hbm.missile.MissileAssembly;
import com.hbm.missile.MissilePart;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Draws custom missiles and their parts, as large as fits. */
public final class MissileItemRenderer extends BlockEntityWithoutLevelRenderer {
    /** One turn takes nine seconds. */
    private static final long MILLIS_PER_DEGREE = 25L;
    private static final float TILT = 45.0F;
    /** How long it is in hand, in blocks for each block of the missile. */
    private static final float SCALE_IN_HAND = 0.25F;
    private static final float MAX_SIZE_IN_HAND = 3.0F;
    private static final float SIZE_IN_INVENTORY = 1.35F;

    private static final float DEPTH_IN_GUI = 100.0F;
    private static final float MAX_SCALE_IN_GUI = 16.0F;

    private MissileItemRenderer(Minecraft minecraft) {
        super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
    }

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private MissileItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new MissileItemRenderer(Minecraft.getInstance());
                }
                return renderer;
            }
        }, BuiltInRegistries.ITEM.stream().filter(item -> item instanceof MissilePartItem || item instanceof CustomMissileItem).toArray(Item[]::new));
    }

    private static List<Missile.Model> models(ItemStack stack) {
        MissileAssembly assembly = MissileAssembly.of(stack);
        if (assembly != null) {
            return assembly.models();
        }
        MissilePart part = MissilePart.of(stack.getItemHolder());
        return part == null ? List.of() : part.models();
    }

    /** Draws the models upright and centred. The size is that of their length and width together, so that they also fit when tilted. */
    public static void renderFitted(List<Missile.Model> models, PoseStack poseStack, MultiBufferSource buffers, int light, float size, float maxScale) {
        float bottom = Float.MAX_VALUE;
        float top = -Float.MAX_VALUE;
        float width = 0.0F;
        for (Missile.Model model : models) {
            ObjModel.Bounds bounds = ObjModel.get(model.model()).bounds();
            bottom = Math.min(bottom, model.y() + bounds.minY() * model.scale());
            top = Math.max(top, model.y() + bounds.maxY() * model.scale());
            width = Math.max(width, bounds.width() * model.scale());
        }
        if (top <= bottom) {
            return;
        }
        float scale = Math.min(maxScale, size / (top - bottom + width));
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        poseStack.translate(0.0F, -(bottom + top) / 2.0F, 0.0F);
        MissileRenderer.renderModels(models, poseStack, buffers, light);
        poseStack.popPose();
    }

    /**
     * Draws the models turning around their axis.
     *
     * @param x    where the middle is, in pixels
     * @param tilt how far they lean to the left, in degrees
     * @param size what their length and width together may be, in pixels
     */
    public static void renderInGui(GuiGraphics guiGraphics, List<Missile.Model> models, int x, int y, float tilt, float size) {
        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(x, y, DEPTH_IN_GUI);
        poseStack.scale(1.0F, -1.0F, 1.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(tilt));
        poseStack.mulPose(Axis.YP.rotationDegrees(Util.getMillis() / MILLIS_PER_DEGREE % 360L));
        renderFitted(models, poseStack, guiGraphics.bufferSource(), LightTexture.FULL_BRIGHT, size, MAX_SCALE_IN_GUI);
        guiGraphics.flush();
        poseStack.popPose();
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        if (context == ItemDisplayContext.GUI) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(-TILT));
            poseStack.mulPose(Axis.YP.rotationDegrees(Util.getMillis() / MILLIS_PER_DEGREE % 360L));
            renderFitted(models(stack), poseStack, buffers, light, SIZE_IN_INVENTORY, Float.MAX_VALUE);
        } else {
            renderFitted(models(stack), poseStack, buffers, light, MAX_SIZE_IN_HAND, SCALE_IN_HAND);
        }
        poseStack.popPose();
    }
}
