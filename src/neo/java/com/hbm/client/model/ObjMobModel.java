package com.hbm.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.model.EntityModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** A mob made of Wavefront parts that move as a whole. */
public abstract class ObjMobModel<T extends Entity> extends EntityModel<T> {
    private final ResourceLocation location;
    private final float turn;
    protected float limbSwing;
    protected float limbSwingAmount;
    protected float headYaw;

    /** @param turn in degrees, from where the model looks to where the mob does */
    protected ObjMobModel(String name, float turn) {
        location = ObjModel.location(name);
        this.turn = turn;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.limbSwing = limbSwing;
        this.limbSwingAmount = limbSwingAmount;
        headYaw = netHeadYaw;
    }

    @Override
    public final void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        poseStack.pushPose();
        // Entity models are upside down and hang from a block and a half above the ground.
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.translate(0.0F, -1.5F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(turn));
        renderParts(poseStack, buffer, light, overlay, color);
        poseStack.popPose();
    }

    protected abstract void renderParts(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color);

    protected final void renderPart(String part, PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        ObjModel.get(location, part).render(poseStack.last(), buffer, light, overlay, color);
    }

    /** Around the given point and axis. */
    protected final void renderPart(
        String part, PoseStack poseStack, float x, float y, float z, Axis axis, float degrees, VertexConsumer buffer, int light, int overlay, int color
    ) {
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(axis.rotationDegrees(degrees));
        renderPart(part, poseStack, buffer, light, overlay, color);
        poseStack.popPose();
    }

    /** Two pairs of legs that turn against each other. */
    public static final class Crab<T extends Entity> extends ObjMobModel<T> {
        private final String firstLegs;
        private final String secondLegs;

        public Crab(String name, float turn, String firstLegs, String secondLegs) {
            super(name, turn);
            this.firstLegs = firstLegs;
            this.secondLegs = secondLegs;
        }

        @Override
        protected void renderParts(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
            float degrees = -Mth.cos(limbSwing * 1.3324F) * 0.4F * limbSwingAmount * Mth.RAD_TO_DEG;
            renderPart("Body", poseStack, buffer, light, overlay, color);
            renderPart(firstLegs, poseStack, 0.0F, 0.0F, 0.0F, Axis.YP, degrees, buffer, light, overlay, color);
            renderPart(secondLegs, poseStack, 0.0F, 0.0F, 0.0F, Axis.YN, degrees, buffer, light, overlay, color);
        }
    }
}
