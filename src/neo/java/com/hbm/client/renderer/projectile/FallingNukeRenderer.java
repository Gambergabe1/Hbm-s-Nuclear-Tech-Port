package com.hbm.client.renderer.projectile;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.entity.projectile.FallingNukeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class FallingNukeRenderer extends EntityRenderer<FallingNukeEntity> {
    private static final ResourceLocation MODEL = ObjModel.location("bombs/lilboy");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/bombs/customnuke.png");

    public FallingNukeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FallingNukeEntity bomb, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (bomb.facing()) {
            case WEST -> 90.0F;
            case SOUTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        }));
        poseStack.translate(-2.0D, 0.0D, 0.0D);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-bomb.tilt(partialTick)));
        ObjModel.get(MODEL).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light);
        poseStack.popPose();
        super.render(bomb, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(FallingNukeEntity bomb) {
        return TEXTURE;
    }
}
