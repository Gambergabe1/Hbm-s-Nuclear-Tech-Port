package com.hbm.client.renderer.projectile;

import com.hbm.entity.projectile.FireworkLetterEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

/** The letter grows and fades. */
public final class FireworkLetterRenderer extends EntityRenderer<FireworkLetterEntity> {
    private static final double GROWTH = 4.0D;
    private static final int MIN_ALPHA = 10;

    public FireworkLetterRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FireworkLetterEntity firework, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        float progress = firework.progress(partialTick);
        if (progress < 0.0F) {
            return;
        }
        float scale = (float) (1.0D - Math.exp(-progress * GROWTH));
        int alpha = Math.max(MIN_ALPHA, (int) ((1.0F - progress) * 255.0F));
        Font font = getFont();
        String letter = firework.letter();
        poseStack.pushPose();
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
        poseStack.scale(scale, -scale, scale);
        font.drawInBatch(letter, -font.width(letter) * 0.5F, -font.lineHeight * 0.5F, FastColor.ARGB32.color(alpha, firework.color()), false,
            poseStack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    @SuppressWarnings("deprecation")
    @Override
    public ResourceLocation getTextureLocation(FireworkLetterEntity firework) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
