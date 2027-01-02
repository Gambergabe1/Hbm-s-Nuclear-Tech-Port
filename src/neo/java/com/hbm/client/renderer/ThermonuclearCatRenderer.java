package com.hbm.client.renderer;

import com.hbm.HbmNuclearTech;
import com.hbm.entity.mob.ThermonuclearCatEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.CatModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.CatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cat;

import java.util.stream.IntStream;

public final class ThermonuclearCatRenderer extends CatRenderer {
    private static final ResourceLocation[] TEXTURES = textures("");
    private static final ResourceLocation[] GLOWS = textures("_e");

    public ThermonuclearCatRenderer(EntityRendererProvider.Context context) {
        super(context);
        // It has no collar.
        layers.clear();
        addLayer(new Glow(this));
    }

    private static ResourceLocation[] textures(String suffix) {
        return IntStream.range(0, ThermonuclearCatEntity.SKINS)
            .mapToObj(skin -> ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/entity/cat/" + skin + suffix + ".png"))
            .toArray(ResourceLocation[]::new);
    }

    private static int skin(Cat cat) {
        return cat instanceof ThermonuclearCatEntity thermonuclear ? thermonuclear.getSkin() : 0;
    }

    @Override
    public ResourceLocation getTextureLocation(Cat cat) {
        return TEXTURES[skin(cat)];
    }

    private static final class Glow extends RenderLayer<Cat, CatModel<Cat>> {
        private Glow(RenderLayerParent<Cat, CatModel<Cat>> parent) {
            super(parent);
        }

        @Override
        public void render(
            PoseStack poseStack, MultiBufferSource buffers, int light, Cat cat, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw,
            float headPitch
        ) {
            getParentModel().renderToBuffer(poseStack, buffers.getBuffer(RenderType.eyes(GLOWS[skin(cat)])), LightTexture.FULL_BLOCK, OverlayTexture.NO_OVERLAY);
        }
    }
}
