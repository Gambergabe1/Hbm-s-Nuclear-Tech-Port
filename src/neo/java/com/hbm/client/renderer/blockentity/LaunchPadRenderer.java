package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.LaunchPadBlockEntity;
import com.hbm.client.model.ObjModel;
import com.hbm.client.renderer.projectile.CarrierRocketRenderer;
import com.hbm.client.renderer.projectile.MissileRenderer;
import com.hbm.missile.Missile;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

public final class LaunchPadRenderer implements BlockEntityRenderer<LaunchPadBlockEntity> {
    private static final ResourceLocation MODEL = ObjModel.location("missilepad");
    private static final RenderType TEXTURE = RenderType.entityCutoutNoCull(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/missile_parts/missilepad.png"));

    public LaunchPadRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static void renderPad(PoseStack poseStack, MultiBufferSource buffers, int light) {
        ObjModel.get(MODEL).render(poseStack.last(), buffers.getBuffer(TEXTURE), light);
    }

    @Override
    public void render(LaunchPadBlockEntity pad, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        int light = pad.getLevel() == null ? packedLight : LevelRenderer.getLightColor(pad.getLevel(), pad.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        renderPad(poseStack, buffers, light);
        Missile missile = Missile.of(pad.shownMissile());
        if (missile != null) {
            poseStack.translate(0.0D, 1.0D, 0.0D);
            MissileRenderer.renderModels(missile.models(), poseStack, buffers, light);
        } else if (LaunchPadBlockEntity.isCarrier(pad.shownMissile())) {
            poseStack.translate(0.0D, 1.0D, 0.0D);
            CarrierRocketRenderer.renderRocket(true, poseStack, buffers, light);
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(LaunchPadBlockEntity pad) {
        return new AABB(pad.getBlockPos()).inflate(4.0D).expandTowards(0.0D, 30.0D, 0.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
