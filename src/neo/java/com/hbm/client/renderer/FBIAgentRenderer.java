package com.hbm.client.renderer;

import com.hbm.HbmNuclearTech;
import com.hbm.entity.mob.FBIAgentEntity;

import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

public final class FBIAgentRenderer extends HumanoidMobRenderer<FBIAgentEntity, FBIAgentRenderer.Model> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "fbi_agent"), "main");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/entity/fbi.png");

    public FBIAgentRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(LAYER)), 0.5F);
        addLayer(new HumanoidArmorLayer<>(
            this,
            new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
            new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)),
            context.getModelManager()
        ));
    }

    /** As the skins of players used to be. */
    public static LayerDefinition createLayer() {
        return LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 32);
    }

    @Override
    public ResourceLocation getTextureLocation(FBIAgentEntity agent) {
        return TEXTURE;
    }

    /** Always aims. */
    public static final class Model extends HumanoidModel<FBIAgentEntity> {
        private Model(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(FBIAgentEntity agent, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            rightArmPose = ArmPose.BOW_AND_ARROW;
            super.setupAnim(agent, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        }
    }
}
