package com.hbm.client.renderer.projectile;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.entity.projectile.RocketBoosterEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class RocketBoosterRenderer extends EntityRenderer<RocketBoosterEntity> {
    private static final ResourceLocation MODEL = ObjModel.location("missilebooster");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/missiles/missilebooster.png");
    private static final float SCALE = 2.0F;

    public RocketBoosterRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    static void renderBooster(PoseStack poseStack, MultiBufferSource buffers, int light) {
        ObjModel.get(MODEL).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light);
    }

    @Override
    public void render(RocketBoosterEntity booster, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        MissileRenderer.turn(poseStack, booster, partialTick);
        poseStack.scale(SCALE, SCALE, SCALE);
        renderBooster(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(RocketBoosterEntity booster) {
        return TEXTURE;
    }
}
