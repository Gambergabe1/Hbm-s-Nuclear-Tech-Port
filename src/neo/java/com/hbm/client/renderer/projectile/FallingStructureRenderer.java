package com.hbm.client.renderer.projectile;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.entity.projectile.FallingStructureEntity;
import com.hbm.gun.FallingStructure;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public final class FallingStructureRenderer extends EntityRenderer<FallingStructureEntity> {
    private static final ResourceLocation BOXCAR = texture("misc/boxcar");
    private static final ResourceLocation BOAT = texture("misc/duchessgambit");
    private static final ResourceLocation BUILDING = texture("weapons/building");

    public FallingStructureRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/" + name + ".png");
    }

    /** They are much bigger than the entity. */
    @Override
    public boolean shouldRender(FallingStructureEntity structure, Frustum frustum, double x, double y, double z) {
        return structure.shouldRender(x, y, z);
    }

    @Override
    public void render(FallingStructureEntity structure, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        FallingStructure kind = structure.kind();
        if (kind != FallingStructure.BUILDING) {
            poseStack.translate(0.0F, 0.0F, kind == FallingStructure.BOXCAR ? -1.5F : 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        }
        ResourceLocation model = ObjModel.location(switch (kind) {
            case BOXCAR -> "boxcar";
            case BOAT -> "duchessgambit";
            case BUILDING -> "weapons/building";
        });
        ObjModel.get(model).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(structure))), light);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(FallingStructureEntity structure) {
        return switch (structure.kind()) {
            case BOXCAR -> BOXCAR;
            case BOAT -> BOAT;
            case BUILDING -> BUILDING;
        };
    }
}
