package com.hbm.client.renderer.projectile;

import java.util.List;

import com.hbm.client.model.ObjModel;
import com.hbm.entity.projectile.MissileEntity;
import com.hbm.missile.Missile;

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
import net.minecraft.world.entity.Entity;

public final class MissileRenderer extends EntityRenderer<MissileEntity> {
    public MissileRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static void renderModels(List<Missile.Model> models, PoseStack poseStack, MultiBufferSource buffers, int light) {
        for (Missile.Model model : models) {
            poseStack.pushPose();
            poseStack.translate(0.0F, model.y(), 0.0F);
            poseStack.scale(model.scale(), model.scale(), model.scale());
            ObjModel.get(model.model()).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(model.texture())), light);
            poseStack.popPose();
        }
    }

    /** Models stand upright; this makes them point to where the entity goes. */
    static void turn(PoseStack poseStack, Entity entity, float partialTick) {
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot()) - 90.0F));
    }

    @Override
    public boolean shouldRender(MissileEntity missile, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(MissileEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        Missile missile = entity.missile();
        if (missile == null) {
            return;
        }
        poseStack.pushPose();
        turn(poseStack, entity, partialTick);
        renderModels(missile.models(), poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(MissileEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
