package com.hbm.client.renderer.effect;

import com.hbm.entity.effect.MushroomCloudEntity;
import com.hbm.entity.effect.MushroomCloudEntity.Cloudlet;
import com.hbm.entity.effect.MushroomCloudEntity.Kind;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class MushroomCloudRenderer extends EntityRenderer<MushroomCloudEntity> {
    private static final int FLASH_TICKS = 30;
    private static final int FLARE_TICKS = 100;
    private static final int RAYS = 300;

    private record Billboard(Cloudlet cloudlet, Vec3 pos, double distance) {
    }

    public MushroomCloudRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(MushroomCloudEntity cloud, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(MushroomCloudEntity cloud, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        float age = cloud.tickCount + partialTick;
        // Turned towards the camera
        Vector3f right = new Vector3f(1.0F, 0.0F, 0.0F).rotate(entityRenderDispatcher.cameraOrientation());
        Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F).rotate(entityRenderDispatcher.cameraOrientation());
        renderCloudlets(cloud, partialTick, poseStack, buffers.getBuffer(EffectRenderTypes.CLOUDLET), right, up);
        float flare = age / (FLARE_TICKS * cloud.scale());
        if (flare < 1.0F) {
            renderFlares(cloud, 1.0F - flare, poseStack, buffers.getBuffer(EffectRenderTypes.FLARE), right, up);
        }
        float flash = age / (FLASH_TICKS * cloud.scale());
        if (flash < 1.0F) {
            renderFlash(cloud, flash, poseStack, buffers.getBuffer(RenderType.dragonRays()));
        }
    }

    private void renderCloudlets(MushroomCloudEntity cloud, float partialTick, PoseStack poseStack, VertexConsumer buffer, Vector3f right, Vector3f up) {
        Vec3 camera = entityRenderDispatcher.camera.getPosition();
        List<Billboard> billboards = new ArrayList<>(cloud.cloudlets().size());
        for (Cloudlet cloudlet : cloud.cloudlets()) {
            Vec3 pos = cloudlet.position(partialTick);
            billboards.add(new Billboard(cloudlet, pos, pos.distanceToSqr(camera)));
        }
        billboards.sort(Comparator.comparingDouble(Billboard::distance).reversed());
        Matrix4f pose = poseStack.last().pose();
        for (Billboard billboard : billboards) {
            Cloudlet cloudlet = billboard.cloudlet;
            float red;
            float green;
            float blue;
            if (cloudlet.kind() == Kind.CONDENSATION) {
                red = green = blue = 0.9F;
            } else {
                float glow = cloudlet.glow(partialTick);
                float brightness = 0.75F * cloudlet.shade();
                float grey = cloudlet.kind() == Kind.RING ? 0.05F : 0.0F;
                Vector3f color = cloud.isBalefire() ? new Vector3f(0.1F + 0.9F * glow, 0.1F + 1.9F * glow, 0.1F + 0.4F * glow)
                    : new Vector3f(0.1F + 2.4F * glow, 0.075F + 1.225F * glow, 0.05F + 0.35F * glow);
                red = Mth.clamp((color.x + grey) * brightness, 0.15F, 1.0F);
                green = Mth.clamp((color.y + grey) * brightness, 0.15F, 1.0F);
                blue = Mth.clamp((color.z + grey) * brightness, 0.15F, 1.0F);
            }
            Vec3 offset = billboard.pos.subtract(cloud.position());
            quad(buffer, pose, offset, cloudlet.size(), right, up, red, green, blue, cloudlet.opacity());
        }
    }

    private static void renderFlares(MushroomCloudEntity cloud, float alpha, PoseStack poseStack, VertexConsumer buffer, Vector3f right, Vector3f up) {
        RandomSource random = RandomSource.create(cloud.getId());
        double spread = 0.5D * cloud.rollerSize();
        for (int i = 0; i < 3; i++) {
            Vec3 offset = new Vec3(random.nextGaussian() * spread, random.nextGaussian() * spread + cloud.coreHeight(), random.nextGaussian() * spread);
            quad(buffer, poseStack.last().pose(), offset, (float) (10.0D * cloud.rollerSize()), right, up, 1.0F, 1.0F, 1.0F, alpha);
        }
    }

    private static void quad(
        VertexConsumer buffer, Matrix4f pose, Vec3 center, float size, Vector3f right, Vector3f up, float red, float green, float blue, float alpha
    ) {
        for (int corner = 0; corner < 4; corner++) {
            float horizontal = corner < 2 ? size : -size;
            float vertical = corner == 0 || corner == 3 ? -size : size;
            buffer.addVertex(
                pose,
                (float) center.x + right.x * horizontal + up.x * vertical,
                (float) center.y + right.y * horizontal + up.y * vertical,
                (float) center.z + right.z * horizontal + up.z * vertical
            ).setUv(corner < 2 ? 1.0F : 0.0F, corner == 0 || corner == 3 ? 1.0F : 0.0F).setColor(red, green, blue, alpha);
        }
    }

    /** Rays of light that shoot out quickly and then fade. */
    private static void renderFlash(MushroomCloudEntity cloud, float progress, PoseStack poseStack, VertexConsumer buffer) {
        float intensity = (float) (progress * Math.exp(-progress) * Math.E);
        float size = 10.0F * cloud.scale() * intensity;
        RandomSource random = RandomSource.create(432L);
        poseStack.pushPose();
        poseStack.translate(0.0D, cloud.coreHeight() * 0.8D, 0.0D);
        for (int i = 0; i < RAYS; i++) {
            poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F));
            float length = (random.nextFloat() * 20.0F + 15.0F) * size;
            float width = (random.nextFloat() * 2.0F + 3.0F) * size;
            Matrix4f pose = poseStack.last().pose();
            float[][] rim = {{-0.866F * width, -0.5F * width}, {0.866F * width, -0.5F * width}, {0.0F, width}};
            for (int side = 0; side < 3; side++) {
                float[] from = rim[side];
                float[] to = rim[(side + 1) % 3];
                buffer.addVertex(pose, 0.0F, 0.0F, 0.0F).setColor(1.0F, 1.0F, 1.0F, 1.0F - intensity);
                buffer.addVertex(pose, from[0], length, from[1]).setColor(1.0F, 1.0F, 1.0F, 0.0F);
                buffer.addVertex(pose, to[0], length, to[1]).setColor(1.0F, 1.0F, 1.0F, 0.0F);
            }
        }
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(MushroomCloudEntity cloud) {
        return TextureAtlas.LOCATION_PARTICLES;
    }
}
