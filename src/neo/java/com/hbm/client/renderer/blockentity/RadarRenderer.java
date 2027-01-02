package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.RadarBlockEntity;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.Util;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/** The dish turns as long as the radar has power. */
public final class RadarRenderer implements BlockEntityRenderer<RadarBlockEntity> {
    private static final ResourceLocation MODEL = ObjModel.location("radar");
    private static final RenderType BASE = texture("radar_base");
    private static final RenderType DISH = texture("radar_dish");

    public RadarRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static RenderType texture(String name) {
        return RenderType.entityCutoutNoCull(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/missile_parts/" + name + ".png"));
    }

    public static void renderRadar(PoseStack poseStack, MultiBufferSource buffers, int light, float dishAngle) {
        poseStack.pushPose();
        ObjModel.get(MODEL, "Base").render(poseStack.last(), buffers.getBuffer(BASE), light);
        poseStack.mulPose(Axis.YP.rotationDegrees(dishAngle));
        poseStack.translate(-0.125F, 0.0F, 0.0F);
        ObjModel.get(MODEL, "Dish").render(poseStack.last(), buffers.getBuffer(DISH), light);
        poseStack.popPose();
    }

    @Override
    public void render(RadarBlockEntity radar, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        int light = radar.getLevel() == null ? packedLight : LevelRenderer.getLightColor(radar.getLevel(), radar.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        renderRadar(poseStack, buffers, light, radar.isActive() ? -(Util.getMillis() / 10L % 360L) : 0.0F);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(RadarBlockEntity radar) {
        return new AABB(radar.getBlockPos()).inflate(3.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
