package com.hbm.client.renderer;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.hbm.client.renderer.effect.EnergyBeams;
import com.hbm.entity.mob.MartianShipEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;

public final class MartianShipRenderer extends EntityRenderer<MartianShipEntity> {
    private static final ResourceLocation MODEL = ObjModel.location("mobs/ufo");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/entity/ufo.png");
    private static final float SCALE = 2.0F;
    private static final int BEAM_COLOR = 0xFF101020;
    private static final int LIGHTNING_COLOR = 0xFF202060;
    private static final float BEAM_RADIUS = 1.5F;
    private static final float LIGHTNING_RADIUS = 0.0625F;

    public MartianShipRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(MartianShipEntity ship, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.0F, 0.0F);
        int fall = ship.fallTime();
        if (fall > 0) {
            poseStack.mulPose(Axis.of(new Vector3f(1.0F, 0.0F, 1.0F).normalize()).rotationDegrees(fall + partialTick));
        }
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees((ship.tickCount + partialTick) * 5.0F % 360.0F));
        poseStack.scale(SCALE, SCALE, SCALE);
        ObjModel.get(MODEL).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light);
        poseStack.popPose();
        float length = ship.hasBeam() ? (float) ship.beamLength(ship.getPosition(partialTick)) + 1.0F : 0.0F;
        if (length > 1.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            Matrix4f pose = poseStack.last().pose();
            VertexConsumer buffer = buffers.getBuffer(EffectRenderTypes.GLOW);
            for (int layer = 1; layer <= 3; layer++) {
                EnergyBeams.render(buffer, pose, length, 1, BEAM_RADIUS * layer / 3.0F, BEAM_COLOR, segment -> new Vector2f());
            }
            int segments = (int) (length * 0.5F) + 1;
            EnergyBeams.render(buffer, pose, length, segments, LIGHTNING_RADIUS, LIGHTNING_COLOR, EnergyBeams.jitter(ship.tickCount / 2, BEAM_RADIUS));
            EnergyBeams.render(buffer, pose, length, segments, LIGHTNING_RADIUS, LIGHTNING_COLOR, EnergyBeams.jitter(ship.tickCount / 4 + 1L, BEAM_RADIUS));
        }
        poseStack.popPose();
        super.render(ship, yaw, partialTick, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(MartianShipEntity ship) {
        return TEXTURE;
    }
}
