package com.hbm.client.renderer.projectile;

import com.hbm.entity.projectile.MeteorEntity;
import com.hbm.registry.HbmBlocks;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

public final class MeteorRenderer extends EntityRenderer<MeteorEntity> {
    private static final float SIZE = 5.0F;
    private static final float TURN_SPEED = (float) Math.toRadians(10.0D);
    private static final float AXIS = (float) Math.sqrt(1.0D / 3.0D);

    private final BlockRenderDispatcher blocks;

    public MeteorRenderer(EntityRendererProvider.Context context) {
        super(context);
        blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(MeteorEntity meteor, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.mulPose(new Quaternionf().rotationAxis((meteor.tickCount + partialTick) * TURN_SPEED, AXIS, AXIS, AXIS));
        poseStack.scale(SIZE, SIZE, SIZE);
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        blocks.renderSingleBlock(HbmBlocks.BLOCK_METEOR_MOLTEN.get().defaultBlockState(), poseStack, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(MeteorEntity meteor) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
