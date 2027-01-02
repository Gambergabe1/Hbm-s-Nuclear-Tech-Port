package com.hbm.client.renderer.projectile;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.entity.projectile.CarrierRocketEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class CarrierRocketRenderer extends EntityRenderer<CarrierRocketEntity> {
    private static final ResourceLocation MODEL = ObjModel.location("missilecarrier");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/missiles/missilecarrier.png");
    private static final float SCALE = 2.0F;
    private static final float BOOSTER_DISTANCE = 1.25F;
    private static final float BOOSTER_HEIGHT = 0.5F;

    public CarrierRocketRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static void renderRocket(boolean boosters, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.scale(SCALE, SCALE, SCALE);
        ObjModel.get(MODEL).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light);
        if (boosters) {
            renderBooster(BOOSTER_DISTANCE, 0.0F, poseStack, buffers, light);
            renderBooster(-BOOSTER_DISTANCE, 0.0F, poseStack, buffers, light);
            renderBooster(0.0F, BOOSTER_DISTANCE, poseStack, buffers, light);
            renderBooster(0.0F, -BOOSTER_DISTANCE, poseStack, buffers, light);
        }
        poseStack.popPose();
    }

    private static void renderBooster(float x, float z, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(x, BOOSTER_HEIGHT, z);
        RocketBoosterRenderer.renderBooster(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public void render(CarrierRocketEntity rocket, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        renderRocket(rocket.hasBoosters(), poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(CarrierRocketEntity rocket) {
        return TEXTURE;
    }
}
