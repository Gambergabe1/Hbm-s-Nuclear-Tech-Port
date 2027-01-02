package com.hbm.client.renderer.projectile;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.entity.projectile.BombletEntity;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class BombletRenderer extends EntityRenderer<BombletEntity> {
    private static final ResourceLocation MODEL = ObjModel.location("bomblettheta");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/projectiles/bombletthetatexture.png");

    public BombletRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(BombletEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        MissileRenderer.turn(poseStack, entity, partialTick);
        poseStack.scale(entity.scale(), entity.scale(), entity.scale());
        ObjModel.get(MODEL).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BombletEntity entity) {
        return TEXTURE;
    }
}
