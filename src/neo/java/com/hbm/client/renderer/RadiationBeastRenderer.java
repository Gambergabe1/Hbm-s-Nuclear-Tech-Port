package com.hbm.client.renderer;

import com.hbm.HbmNuclearTech;
import com.hbm.client.renderer.effect.EnergyBeams;
import com.hbm.entity.mob.RadiationBeastEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.BlazeModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** A blaze with a gas mask. */
public final class RadiationBeastRenderer extends MobRenderer<RadiationBeastEntity, BlazeModel<RadiationBeastEntity>> {
    public static final ModelLayerLocation MASK = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "radiation_beast"), "mask");
    private static final ResourceLocation TEXTURE = texture("entity/radbeast");
    private static final ResourceLocation GLOW = texture("entity/radbeast_e");
    private static final ResourceLocation MASK_TEXTURE = texture("armor/modelm65blaze");
    private static final double BEAM_HEIGHT = 1.25D;
    private static final int BEAM_COLOR = 0xFF004000;

    public RadiationBeastRenderer(EntityRendererProvider.Context context) {
        super(context, new BlazeModel<>(context.bakeLayer(ModelLayers.BLAZE)), 0.5F);
        addLayer(new GlowLayer<>(this, GLOW));
        addLayer(new MaskLayer(this, context.bakeLayer(MASK)));
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/" + name + ".png");
    }

    public static LayerDefinition createMask() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        float tilt = 0.6108652F;
        root.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(-4.0F, -4.0F, -4.0F));
        root.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(0.0F, 0.0F, 0.0F, 3.0F, 3.0F, 1.0F), PartPose.offset(-1.5F, 0.5F, -5.0F));
        root.addOrReplaceChild("bridge", CubeListBuilder.create().texOffs(0, 20).mirror().addBox(0.0F, -2.0F, 0.0F, 2.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, 0.5F, -5.0F, -0.4799655F, 0.0F, 0.0F));
        root.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(8, 16).mirror().addBox(0.0F, 0.0F, -2.0F, 3.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-1.5F, 2.0F, -4.0F, tilt, 0.0F, 0.0F));
        root.addOrReplaceChild("right_eye", CubeListBuilder.create().texOffs(0, 23).mirror().addBox(0.0F, 0.0F, 0.0F, 3.0F, 3.0F, 0.0F), PartPose.offset(-3.5F, -2.0F, -4.2F));
        root.addOrReplaceChild("left_eye", CubeListBuilder.create().texOffs(0, 26).mirror().addBox(0.0F, 0.0F, 0.0F, 3.0F, 3.0F, 0.0F), PartPose.offset(0.5F, -2.0F, -4.2F));
        root.addOrReplaceChild("valve", CubeListBuilder.create().texOffs(6, 20).mirror().addBox(0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 1.0F), PartPose.offset(-1.0F, 0.8F, -6.0F));
        root.addOrReplaceChild("thread", CubeListBuilder.create().texOffs(6, 23).mirror().addBox(0.0F, 0.0F, -3.0F, 2.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, 2.0F, -4.0F, tilt, 0.0F, 0.0F));
        root.addOrReplaceChild("filter", CubeListBuilder.create().texOffs(18, 21).mirror().addBox(0.0F, -1.0F, -5.0F, 3.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(-1.5F, 2.0F, -4.0F, tilt, 0.0F, 0.0F));
        root.addOrReplaceChild("filter_rim", CubeListBuilder.create().texOffs(18, 16).mirror().addBox(0.0F, -0.5F, -5.0F, 4.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(-2.0F, 2.0F, -4.0F, tilt, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    protected int getBlockLightLevel(RadiationBeastEntity beast, BlockPos pos) {
        return LightTexture.block(LightTexture.FULL_BRIGHT);
    }

    @Override
    public void render(RadiationBeastEntity beast, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        super.render(beast, yaw, partialTick, poseStack, buffers, light);
        Entity victim = beast.victim();
        if (victim != null) {
            Vec3 path = victim.getPosition(partialTick).add(0.0D, victim.getBbHeight() * 0.5D, 0.0D).subtract(beast.getPosition(partialTick).add(0.0D, BEAM_HEIGHT, 0.0D));
            poseStack.pushPose();
            poseStack.translate(0.0D, BEAM_HEIGHT, 0.0D);
            EnergyBeams.renderArc(poseStack, buffers, path, beast.level().getGameTime(), BEAM_COLOR);
            poseStack.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(RadiationBeastEntity beast) {
        return TEXTURE;
    }

    private static final class MaskLayer extends RenderLayer<RadiationBeastEntity, BlazeModel<RadiationBeastEntity>> {
        /** Just large enough for the head of a blaze. */
        private static final float SCALE = 18.0F / 16.0F * 1.01F;

        private final ModelPart mask;

        private MaskLayer(RadiationBeastRenderer renderer, ModelPart mask) {
            super(renderer);
            this.mask = mask;
        }

        @Override
        public void render(
            PoseStack poseStack, MultiBufferSource buffers, int light, RadiationBeastEntity beast, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
            float netHeadYaw, float headPitch
        ) {
            if (beast.isInvisible()) {
                return;
            }
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(netHeadYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(headPitch));
            poseStack.scale(SCALE, SCALE, SCALE);
            mask.render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(MASK_TEXTURE)), light, LivingEntityRenderer.getOverlayCoords(beast, 0.0F));
            poseStack.popPose();
        }
    }
}
