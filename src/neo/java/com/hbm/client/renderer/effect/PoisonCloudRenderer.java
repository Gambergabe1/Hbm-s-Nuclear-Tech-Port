package com.hbm.client.renderer.effect;

import com.hbm.HbmNuclearTech;
import com.hbm.entity.effect.PoisonCloudEntity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/** A few puffs around the same point, which get thinner with age. */
public final class PoisonCloudRenderer extends EntityRenderer<PoisonCloudEntity> {
    private static final int PUFFS = 5;
    private static final float SIZE = 3.75F;
    private static final ResourceLocation[][] TEXTURES = new ResourceLocation[PoisonCloudEntity.Kind.values().length][PoisonCloudEntity.FRAMES];

    static {
        for (PoisonCloudEntity.Kind kind : PoisonCloudEntity.Kind.values()) {
            for (int i = 0; i < PoisonCloudEntity.FRAMES; i++) {
                TEXTURES[kind.ordinal()][i] = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/items/" + kind.texture() + (i + 1) + ".png");
            }
        }
    }

    public PoisonCloudRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(PoisonCloudEntity cloud, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucent(getTextureLocation(cloud)));
        RandomSource shades = RandomSource.create(cloud.getId() * 7919L);
        RandomSource shape = RandomSource.create(100L);
        for (int i = 0; i < PUFFS; i++) {
            float shade = 1.0F - shades.nextInt(10) * 0.05F;
            poseStack.pushPose();
            poseStack.translate((shape.nextGaussian() - 1.0D) * 0.15D * SIZE, (shape.nextGaussian() - 1.0D) * 0.15D * SIZE, (shape.nextGaussian() - 1.0D) * 0.15D * SIZE);
            poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
            float size = (shape.nextFloat() * 0.5F + 0.25F) * SIZE / 2.0F;
            PoseStack.Pose pose = poseStack.last();
            vertex(buffer, pose, -size, -size, 0.0F, 1.0F, shade, light);
            vertex(buffer, pose, size, -size, 1.0F, 1.0F, shade, light);
            vertex(buffer, pose, size, size, 1.0F, 0.0F, shade, light);
            vertex(buffer, pose, -size, size, 0.0F, 0.0F, shade, light);
            poseStack.popPose();
        }
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v, float shade, int light) {
        buffer.addVertex(pose, x, y, 0.0F).setColor(shade, shade, shade, 1.0F).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(PoisonCloudEntity cloud) {
        return TEXTURES[cloud.kind().ordinal()][cloud.frame()];
    }
}
