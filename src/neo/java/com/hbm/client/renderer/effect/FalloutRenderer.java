package com.hbm.client.renderer.effect;

import com.hbm.entity.effect.FalloutEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;

/** Lets ash fall around the camera for as long as it is within reach of the fallout. */
public final class FalloutRenderer extends EntityRenderer<FalloutEntity> {
    private static final int RANGE = 10;
    private static final float FALL_TICKS = 512.0F;

    public FalloutRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(FalloutEntity fallout, Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(FalloutEntity fallout, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        Vec3 camera = entityRenderDispatcher.camera.getPosition();
        if (camera.distanceTo(fallout.position()) > fallout.ashRange()) {
            return;
        }
        VertexConsumer buffer = buffers.getBuffer(EffectRenderTypes.ASH);
        Matrix4f pose = poseStack.last().pose();
        int centerX = Mth.floor(camera.x);
        int centerY = Mth.floor(camera.y);
        int centerZ = Mth.floor(camera.z);
        float time = fallout.tickCount + partialTick;
        RandomSource random = RandomSource.create();
        for (int x = centerX - RANGE; x <= centerX + RANGE; x++) {
            for (int z = centerZ - RANGE; z <= centerZ + RANGE; z++) {
                int ground = fallout.level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                int bottom = Math.max(ground, centerY - RANGE);
                int top = Math.max(ground, centerY + RANGE);
                double dx = x + 0.5D - camera.x;
                double dz = z + 0.5D - camera.z;
                double distance = Math.sqrt(dx * dx + dz * dz);
                if (bottom == top || distance < 1.0E-3D) {
                    continue;
                }
                random.setSeed((long) x * x * 3121 + x * 45238971L ^ (long) z * z * 418711 + z * 13761L);
                float u = random.nextFloat() + time * 0.01F * (float) random.nextGaussian();
                float v = random.nextFloat() + time * 0.001F * (float) random.nextGaussian() + time % FALL_TICKS / FALL_TICKS;
                float faintness = (float) (distance / RANGE);
                float alpha = Mth.clamp((1.0F - faintness * faintness) * 0.3F + 0.5F, 0.0F, 1.0F);
                // Across the line of sight
                float sideX = (float) (-dz / distance * 0.5D);
                float sideZ = (float) (dx / distance * 0.5D);
                float centerOffsetX = (float) (x + 0.5D - fallout.getX());
                float centerOffsetZ = (float) (z + 0.5D - fallout.getZ());
                float low = (float) (bottom - fallout.getY());
                float high = (float) (top - fallout.getY());
                buffer.addVertex(pose, centerOffsetX - sideX, low, centerOffsetZ - sideZ).setUv(u, bottom * 0.25F + v).setColor(1.0F, 1.0F, 1.0F, alpha);
                buffer.addVertex(pose, centerOffsetX + sideX, low, centerOffsetZ + sideZ).setUv(u + 1.0F, bottom * 0.25F + v).setColor(1.0F, 1.0F, 1.0F, alpha);
                buffer.addVertex(pose, centerOffsetX + sideX, high, centerOffsetZ + sideZ).setUv(u + 1.0F, top * 0.25F + v).setColor(1.0F, 1.0F, 1.0F, alpha);
                buffer.addVertex(pose, centerOffsetX - sideX, high, centerOffsetZ - sideZ).setUv(u, top * 0.25F + v).setColor(1.0F, 1.0F, 1.0F, alpha);
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(FalloutEntity fallout) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
