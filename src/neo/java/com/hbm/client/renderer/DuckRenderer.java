package com.hbm.client.renderer;

import com.hbm.HbmNuclearTech;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Chicken;

/** Of ducks of any size. */
public final class DuckRenderer extends ChickenRenderer {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/entity/duck.png");

    private final float size;

    public DuckRenderer(EntityRendererProvider.Context context, float size) {
        super(context);
        this.size = size;
        shadowRadius *= size;
    }

    @Override
    protected void scale(Chicken duck, PoseStack poseStack, float partialTick) {
        poseStack.scale(size, size, size);
    }

    @Override
    public ResourceLocation getTextureLocation(Chicken duck) {
        return TEXTURE;
    }
}
