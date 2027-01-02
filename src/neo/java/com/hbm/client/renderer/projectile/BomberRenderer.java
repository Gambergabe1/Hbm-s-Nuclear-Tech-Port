package com.hbm.client.renderer.projectile;

import com.hbm.airstrike.Airstrike;
import com.hbm.client.model.ObjModel;
import com.hbm.entity.projectile.BomberEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class BomberRenderer extends EntityRenderer<BomberEntity> {
    public BomberRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    /** It is much bigger than the entity. */
    @Override
    public boolean shouldRender(BomberEntity bomber, Frustum frustum, double x, double y, double z) {
        return bomber.shouldRender(x, y, z);
    }

    @Override
    public void render(BomberEntity bomber, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        Airstrike.Plane plane = bomber.plane();
        if (plane == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, bomber.yRotO, bomber.getYRot())));
        poseStack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partialTick, bomber.xRotO, bomber.getXRot())));
        poseStack.mulPose(Axis.YP.rotationDegrees(plane.yaw()));
        poseStack.scale(plane.scale(), plane.scale(), plane.scale());
        ObjModel.get(plane.model()).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(plane.texture())), light);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BomberEntity bomber) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
