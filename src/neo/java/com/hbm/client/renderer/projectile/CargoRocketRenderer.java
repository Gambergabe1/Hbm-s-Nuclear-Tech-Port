package com.hbm.client.renderer.projectile;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.entity.projectile.CargoRocketEntity;
import com.hbm.satellite.Satellite;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class CargoRocketRenderer extends EntityRenderer<CargoRocketEntity> {
    private static final ResourceLocation MODEL = ObjModel.location("minerrocket");
    private static final ResourceLocation DEFAULT_TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/missiles/minerrocket.png");

    public CargoRocketRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(CargoRocketEntity rocket, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        ObjModel.get(MODEL).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(rocket))), light);
    }

    @Override
    public ResourceLocation getTextureLocation(CargoRocketEntity rocket) {
        Satellite satellite = Satellite.of(rocket.getSatellite());
        return satellite == null ? DEFAULT_TEXTURE : satellite.cargo().map(Satellite.Cargo::texture).orElse(DEFAULT_TEXTURE);
    }
}
