package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.SatelliteDockBlockEntity;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

public final class SatelliteDockRenderer implements BlockEntityRenderer<SatelliteDockBlockEntity> {
    private static final ResourceLocation MODEL = ObjModel.location("sat_dock");
    private static final RenderType TEXTURE = RenderType.entityCutoutNoCull(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/missile_parts/sat_dock.png"));

    public SatelliteDockRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static void renderPad(PoseStack poseStack, MultiBufferSource buffers, int light) {
        ObjModel.get(MODEL).render(poseStack.last(), buffers.getBuffer(TEXTURE), light);
    }

    @Override
    public void render(SatelliteDockBlockEntity dock, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        int light = dock.getLevel() == null ? packedLight : LevelRenderer.getLightColor(dock.getLevel(), dock.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        renderPad(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(SatelliteDockBlockEntity dock) {
        return new AABB(dock.getBlockPos()).inflate(1.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
