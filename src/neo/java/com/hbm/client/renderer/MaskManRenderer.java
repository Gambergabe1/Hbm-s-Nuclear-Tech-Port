package com.hbm.client.renderer;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjMobModel;
import com.hbm.entity.mob.MaskManEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class MaskManRenderer extends MobRenderer<MaskManEntity, MaskManRenderer.Model> {
    private static final ResourceLocation TEXTURE = texture("maskman");
    private static final ResourceLocation GLOW = texture("maskman_e");
    private static final ResourceLocation GRIN = texture("iou");

    public MaskManRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(), 0.0F);
        addLayer(new GlowLayer<>(this, GLOW));
        addLayer(new GrinLayer(this));
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/entity/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(MaskManEntity entity) {
        return TEXTURE;
    }

    public static final class Model extends ObjMobModel<MaskManEntity> {
        private static final String NAME = "mobs/maskman";

        private boolean masked;
        /** Only what has a texture of its own. */
        private boolean onlyGrin;

        private Model() {
            super(NAME, 90.0F);
        }

        @Override
        public void setupAnim(MaskManEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            masked = !entity.isHalfDead();
        }

        @Override
        protected void renderParts(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
            float swing = Mth.cos(limbSwing * 0.5F + Mth.PI) * 1.4F * limbSwingAmount * Mth.RAD_TO_DEG;
            poseStack.mulPose(Axis.XP.rotationDegrees(swing * -0.1F));
            if (!onlyGrin) {
                renderPart("Torso", poseStack, buffer, light, overlay, color);
                renderPart("LLeg", poseStack, -0.5F, 1.75F, -0.5F, Axis.ZP, swing, buffer, light, overlay, color);
                renderPart("RLeg", poseStack, -0.5F, 1.75F, 0.5F, Axis.ZP, -swing, buffer, light, overlay, color);
                renderPart("LArm", poseStack, -0.5F, 3.75F, -1.5F, Axis.ZP, swing * 0.25F, buffer, light, overlay, color);
                renderPart("RArm", poseStack, -0.5F, 3.75F, 1.5F, Axis.ZP, swing * -0.25F, buffer, light, overlay, color);
            }
            renderPart(onlyGrin ? "IOU" : masked ? "Head" : "Skull", poseStack, 0.5F, 4.0F, 0.0F, Axis.YP, -headYaw, buffer, light, overlay, color);
        }
    }

    /** What is under the mask. */
    private static final class GrinLayer extends RenderLayer<MaskManEntity, Model> {
        private GrinLayer(MaskManRenderer renderer) {
            super(renderer);
        }

        @Override
        public void render(
            PoseStack poseStack, MultiBufferSource buffers, int light, MaskManEntity entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
            float netHeadYaw, float headPitch
        ) {
            if (!entity.isHalfDead() || entity.isInvisible()) {
                return;
            }
            Model model = getParentModel();
            model.onlyGrin = true;
            model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(GRIN)), light, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), -1);
            model.onlyGrin = false;
        }
    }
}
