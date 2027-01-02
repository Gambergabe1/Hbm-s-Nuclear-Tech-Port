package com.hbm.client.renderer.projectile;

import com.hbm.client.model.ObjModel;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.hbm.entity.projectile.GrenadeEntity;
import com.hbm.gun.Grenade;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class GrenadeRenderer extends ThrownItemRenderer<GrenadeEntity> {
    private static final int MAX_RAYS = 250;
    private static final int RAYS_PER_TICK = 3;
    private static final long SEED = 432L;

    public GrenadeRenderer(EntityRendererProvider.Context context) {
        super(context, 1.0F, false);
    }

    @Override
    public void render(GrenadeEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        Grenade grenade = entity.grenade();
        if (grenade == null) {
            return;
        }
        if (grenade.flare().isPresent()) {
            drawFlare(grenade.flare().get(), entity.age() + partialTick, poseStack.last().pose(), buffers.getBuffer(EffectRenderTypes.GLOW));
        } else if (grenade.model().isPresent()) {
            Grenade.Model model = grenade.model().get();
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.125F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot()) - 90.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.scale(model.scale(), model.scale(), model.scale());
            ObjModel.get(model.model()).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(model.texture())), light);
            poseStack.popPose();
        } else {
            super.render(entity, yaw, partialTick, poseStack, buffers, light);
        }
    }

    /** Rays in all directions, more of them by the tick, that turn slowly and fade in the end. */
    private static void drawFlare(Grenade.Flare flare, float age, Matrix4f pose, VertexConsumer buffer) {
        float progress = Math.min((age + 2.0F) / flare.duration(), 1.0F);
        float fading = Math.max(0.0F, (progress - 0.8F) / 0.2F);
        int clear = flare.color().getValue();
        int bright = Mth.floor(255.0F * (1.0F - fading)) << 24 | clear;
        RandomSource random = RandomSource.create(SEED);
        Matrix4f ray = new Matrix4f(pose);
        int count = Math.min(MAX_RAYS, (int) age * RAYS_PER_TICK);
        for (int i = 0; i < count; i++) {
            ray.rotate(new Quaternionf().rotationXYZ(random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI));
            ray.rotateZ(progress * Mth.HALF_PI);
            float length = (random.nextFloat() * 20.0F + 5.0F + fading * 10.0F) * shrink(i);
            float width = (random.nextFloat() * 2.0F + 1.0F + fading * 2.0F) * shrink(i);
            side(ray, buffer, bright, clear, length, -0.866F * width, -0.5F * width, 0.866F * width, -0.5F * width);
            side(ray, buffer, bright, clear, length, 0.866F * width, -0.5F * width, 0.0F, width);
            side(ray, buffer, bright, clear, length, 0.0F, width, -0.866F * width, -0.5F * width);
        }
    }

    private static float shrink(int ray) {
        return (float) Math.pow(0.99D, ray);
    }

    private static void side(Matrix4f pose, VertexConsumer buffer, int bright, int clear, float length, float x1, float z1, float x2, float z2) {
        buffer.addVertex(pose, 0.0F, 0.0F, 0.0F).setColor(bright);
        buffer.addVertex(pose, 0.0F, 0.0F, 0.0F).setColor(bright);
        buffer.addVertex(pose, x1, length, z1).setColor(clear);
        buffer.addVertex(pose, x2, length, z2).setColor(clear);
    }
}
