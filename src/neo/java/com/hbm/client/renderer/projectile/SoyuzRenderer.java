package com.hbm.client.renderer.projectile;

import com.hbm.client.renderer.SoyuzModel;
import com.hbm.entity.projectile.SoyuzEntity;
import com.hbm.satellite.SoyuzSkin;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

public final class SoyuzRenderer extends EntityRenderer<SoyuzEntity> {
    public SoyuzRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(SoyuzEntity soyuz, Frustum frustum, double x, double y, double z) {
        return soyuz.shouldRender(x, y, z);
    }

    @Override
    public void render(SoyuzEntity soyuz, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        SoyuzSkin skin = SoyuzSkin.of(soyuz.getRocket());
        if (skin != null) {
            SoyuzModel.renderRocket(skin, poseStack, buffers, light);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(SoyuzEntity soyuz) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
