package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** A piece of a machine: a model with its texture from {@code textures/models/machines}. */
record MachinePart(ResourceLocation model, RenderType renderType) {
    MachinePart(String model, String texture) {
        this(ObjModel.location(model), RenderType.entityCutoutNoCull(
            ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/machines/" + texture + ".png")));
    }

    void render(PoseStack poseStack, MultiBufferSource buffers, int light) {
        ObjModel.get(model).render(poseStack.last(), buffers.getBuffer(renderType), light);
    }
}
