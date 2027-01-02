package com.hbm.client.renderer;

import com.hbm.HbmNuclearTech;
import com.hbm.entity.mob.HunterChopperEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class HunterChopperRenderer extends EntityRenderer<HunterChopperEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "hunter_chopper"), "main");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/entity/chopper.png");
    private static final float SCALE = 4.0F;
    private static final float HEIGHT = 2.75F;
    /** In radians per tick. */
    private static final float ROTOR_SPEED = 1.7F;

    private final ModelPart model;
    private final ModelPart rotor;
    private final ModelPart tailRotor;
    private final ModelPart torsoRotor;

    public HunterChopperRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = context.bakeLayer(LAYER);
        rotor = model.getChild("rotor_blades");
        tailRotor = model.getChild("tail_rotor_blades");
        torsoRotor = model.getChild("torso_rotor_blades");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("rotor_pivot_stem", CubeListBuilder.create().texOffs(40, 22).addBox(0.0F, 0.0F, 0.0F, 1.0F, 4.0F, 1.0F), PartPose.offset(-0.5F, 0.0F, -0.5F));
        root.addOrReplaceChild("rotor_pivot_top", CubeListBuilder.create().texOffs(40, 27).addBox(0.0F, 0.0F, 0.0F, 3.0F, 1.0F, 3.0F), PartPose.offset(-1.5F, -1.0F, -1.5F));
        root.addOrReplaceChild("rotor_pivot_plate", CubeListBuilder.create().texOffs(40, 31).addBox(0.0F, 0.0F, 0.0F, 6.0F, 1.0F, 6.0F), PartPose.offset(-3.0F, 1.5F, -3.0F));
        root.addOrReplaceChild("torso_base_center", CubeListBuilder.create().texOffs(70, 0).addBox(0.0F, 0.0F, 0.0F, 14.0F, 4.0F, 2.0F), PartPose.offset(-8.0F, 4.0F, -1.0F));
        root.addOrReplaceChild("torso_plate_left", CubeListBuilder.create().texOffs(70, 6).addBox(0.0F, -4.0F, 0.0F, 14.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-8.0F, 8.0F, -2.0F, -0.2268928F, 0F, 0F));
        root.addOrReplaceChild("torso_base_bottom", CubeListBuilder.create().texOffs(70, 11).addBox(0.0F, 0.0F, 0.0F, 7.0F, 2.0F, 4.0F), PartPose.offset(-4.0F, 8.0F, -2.0F));
        root.addOrReplaceChild("torso_plate_right", CubeListBuilder.create().texOffs(70, 17).addBox(0.0F, -4.0F, -1.0F, 14.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-8.0F, 8.0F, 2.0F, 0.2268928F, 0F, 0F));
        root.addOrReplaceChild("torso_plate_bottom", CubeListBuilder.create().texOffs(70, 22).addBox(-5.0F, -2.0F, 0.0F, 5.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(-4.0F, 10.0F, -2.0F, 0F, 0F, 0.2094395F));
        root.addOrReplaceChild("wing_left_plate", CubeListBuilder.create().texOffs(110, 0).addBox(0.0F, -3.0F, 0.0F, 9.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-8.0F, 9.0F, -3.0F, -0.2268928F, 0F, 0F));
        root.addOrReplaceChild("wing_right_plate", CubeListBuilder.create().texOffs(130, 0).addBox(0.0F, -3.0F, 0.0F, 9.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-8.0F, 9.0F, 2.0F, 0.2268928F, 0F, 0F));
        root.addOrReplaceChild("wing_left", CubeListBuilder.create().texOffs(110, 4).addBox(0.0F, 0.0F, 0.0F, 3.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(-3.0F, 10.0F, -8.0F, 0.3490659F, 0F, 0F));
        root.addOrReplaceChild("wing_left_front", CubeListBuilder.create().texOffs(110, 11).addBox(0.0F, 0.0F, 0.0F, 2.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(-3.0F, 10.0F, -8.0F, 0.3490659F, -0.3490659F, -0.1745329F));
        root.addOrReplaceChild("wing_left_tip", CubeListBuilder.create().texOffs(110, 19).addBox(0.0F, 0.0F, 0.0F, 5.0F, 2.0F, 1.0F), PartPose.offset(-4.0F, 9.0F, -8.0F));
        root.addOrReplaceChild("wing_right", CubeListBuilder.create().texOffs(130, 4).addBox(0.0F, 0.0F, -6.0F, 3.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(-3.0F, 10.0F, 8.0F, -0.3490659F, 0F, 0F));
        root.addOrReplaceChild("wing_right_front", CubeListBuilder.create().texOffs(130, 11).addBox(0.0F, 0.0F, -7.0F, 2.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(-3.0F, 10.0F, 8.0F, -0.3490659F, 0.3490659F, -0.1745329F));
        root.addOrReplaceChild("wing_right_tip", CubeListBuilder.create().texOffs(130, 19).addBox(0.0F, 0.0F, 0.0F, 5.0F, 2.0F, 1.0F), PartPose.offset(-4.0F, 9.0F, 7.0F));
        root.addOrReplaceChild("torso_base_back", CubeListBuilder.create().texOffs(70, 28).addBox(0.0F, 0.0F, 0.0F, 3.0F, 2.0F, 3.0F), PartPose.offset(3.0F, 7.5F, -1.5F));
        root.addOrReplaceChild("torso_box_bottom", CubeListBuilder.create().texOffs(70, 33).addBox(0.0F, -2.0F, 0.0F, 7.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-3.0F, 10.0F, -1.0F, 0F, 0F, 0.1570796F));
        root.addOrReplaceChild("torso_plate_back", CubeListBuilder.create().texOffs(70, 37).addBox(0.0F, 0.0F, 0.0F, 3.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(6.0F, 4.0F, -1.0F, 0F, 0F, 0.2268928F));
        root.addOrReplaceChild("torso_box_back", CubeListBuilder.create().texOffs(70, 40).addBox(0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(6.0F, 5.0F, -1.0F));
        root.addOrReplaceChild("torso_plate_left_back", CubeListBuilder.create().texOffs(70, 46).addBox(0.0F, -4.0F, -1.0F, 3.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(6.0F, 8.5F, -1.0F, -0.2268928F, 0F, 0F));
        root.addOrReplaceChild("torso_plate_right_back", CubeListBuilder.create().texOffs(70, 51).addBox(0.0F, -4.0F, 0.0F, 3.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(6.0F, 8.5F, 1.0F, 0.2268928F, 0F, 0F));
        root.addOrReplaceChild("tail_front_base", CubeListBuilder.create().texOffs(24, 54).addBox(0.0F, 0.0F, 0.0F, 5.0F, 2.0F, 2.0F), PartPose.offset(8.0F, 6.0F, -1.0F));
        root.addOrReplaceChild("tail_front_plate", CubeListBuilder.create().texOffs(24, 58).addBox(-5.0F, 0.0F, 0.0F, 5.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(13.0F, 6.0F, -1.0F, 0F, 0F, 0.2268928F));
        root.addOrReplaceChild("tail_back_base", CubeListBuilder.create().texOffs(24, 61).addBox(0.0F, 0.0F, 0.0F, 4.0F, 2.0F, 1.0F), PartPose.offset(13.0F, 6.0F, -0.5F));
        root.addOrReplaceChild("tail_rotor_front", CubeListBuilder.create().texOffs(24, 64).addBox(0.0F, 0.0F, 0.0F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(15.5F, 8.0F, -0.5F, 0F, 0F, -0.2268928F));
        root.addOrReplaceChild("tail_rotor_top", CubeListBuilder.create().texOffs(24, 68).addBox(0.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F), PartPose.offset(17.0F, 6.0F, -0.5F));
        root.addOrReplaceChild("tail_rotor_back", CubeListBuilder.create().texOffs(24, 70).addBox(0.0F, 0.0F, 0.0F, 1.0F, 4.0F, 1.0F), PartPose.offset(20.0F, 6.0F, -0.5F));
        root.addOrReplaceChild("tail_rotor_bottom", CubeListBuilder.create().texOffs(24, 75).addBox(0.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F), PartPose.offset(18.0F, 10.0F, -0.5F));
        root.addOrReplaceChild("tail_rotor_blades", CubeListBuilder.create().texOffs(120, 120).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F), PartPose.offset(18.5F, 8.5F, 0.0F));
        root.addOrReplaceChild("tail_rotor_pivot", CubeListBuilder.create().texOffs(24, 77).addBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F), PartPose.offset(18.0F, 8.0F, -0.5F));
        root.addOrReplaceChild("head_neck", CubeListBuilder.create().texOffs(0, 40).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(-7.0F, 4.0F, -1.5F, 0F, 0F, 0.2268928F));
        root.addOrReplaceChild("head_back", CubeListBuilder.create().texOffs(0, 49).addBox(0.0F, 0.0F, 0.0F, 1.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(-8.5F, 3.5F, -2.0F, 0F, 0F, 0.2268928F));
        root.addOrReplaceChild("head_base", CubeListBuilder.create().texOffs(0, 60).addBox(-2.0F, 1.0F, 0.0F, 2.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(-8.5F, 3.5F, -2.0F, 0F, 0F, 0.2268928F));
        root.addOrReplaceChild("head_top", CubeListBuilder.create().texOffs(0, 70).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(-8.5F, 3.5F, -2.0F, 0F, 0F, -0.2268928F));
        root.addOrReplaceChild("head_front", CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(-13.0F, 5.0F, -1.0F));
        root.addOrReplaceChild("head_left", CubeListBuilder.create().texOffs(0, 82).addBox(-3.0F, 0.0F, 0.0F, 3.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-10.0F, 5.0F, -2.0F, 0F, 0.3490659F, 0F));
        root.addOrReplaceChild("head_right", CubeListBuilder.create().texOffs(0, 87).addBox(-3.0F, 0.0F, -1.0F, 3.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-10.0F, 5.0F, 2.0F, 0F, -0.3490659F, 0F));
        root.addOrReplaceChild("head_front_top", CubeListBuilder.create().texOffs(0, 92).addBox(-3.0F, 0.0F, 0.0F, 3.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(-10.5F, 4.0F, -1.0F, 0F, 0F, -0.3490659F));
        root.addOrReplaceChild("torso_rotor_bottom", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 3.0F, 1.0F, 1.0F), PartPose.offset(-7.0F, 11.5F, -0.5F));
        root.addOrReplaceChild("torso_rotor_front", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, 0.0F, 0.0F, 1.0F, 3.0F, 1.0F), PartPose.offset(-8.0F, 9.0F, -0.5F));
        root.addOrReplaceChild("torso_rotor_back", CubeListBuilder.create().texOffs(0, 6).addBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F), PartPose.offset(-4.0F, 10.0F, -0.5F));
        root.addOrReplaceChild("torso_rotor_blades", CubeListBuilder.create().texOffs(112, 120).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 0.0F), PartPose.offset(-5.5F, 10.0F, 0.0F));
        root.addOrReplaceChild("torso_rotor_pivot", CubeListBuilder.create().texOffs(0, 9).addBox(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F), PartPose.offset(-6.0F, 8.5F, -0.5F));
        root.addOrReplaceChild("rotor_blades", CubeListBuilder.create().texOffs(76, 68).addBox(-30.0F, 0.0F, -30.0F, 60.0F, 0.0F, 60.0F), PartPose.offset(0.0F, 1.5F, 0.0F));
        root.addOrReplaceChild("antenna1", CubeListBuilder.create().texOffs(0, 95).addBox(0.0F, 0.0F, 0.0F, 4.0F, 1.0F, 1.0F), PartPose.offset(-14.0F, 4.0F, 0.5F));
        root.addOrReplaceChild("antenna2", CubeListBuilder.create().texOffs(0, 97).addBox(0.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F), PartPose.offset(-15.0F, 7.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 128);
    }

    @Override
    public void render(HunterChopperEntity chopper, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        float turn = (chopper.tickCount + partialTick) * ROTOR_SPEED;
        rotor.yRot = turn;
        tailRotor.zRot = turn;
        torsoRotor.zRot = turn;
        poseStack.pushPose();
        poseStack.translate(0.0F, HEIGHT, 0.0F);
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, chopper.yRotO, chopper.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-Mth.lerp(partialTick, chopper.xRotO, chopper.getXRot())));
        model.render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.pack(0.0F, chopper.hurtTime > 0));
        poseStack.popPose();
        super.render(chopper, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(HunterChopperEntity chopper) {
        return TEXTURE;
    }
}
