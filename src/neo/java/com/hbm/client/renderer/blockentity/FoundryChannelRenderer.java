package com.hbm.client.renderer.blockentity;

import com.hbm.block.foundry.FoundryChannelBlock;
import com.hbm.blockentity.foundry.FoundryChannelBlockEntity;
import com.hbm.foundry.FoundryMaterial;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockState;

/** Draws the metal in a channel. */
public final class FoundryChannelRenderer implements BlockEntityRenderer<FoundryChannelBlockEntity> {
    private static final float MIN = 0.375F;
    private static final float MAX = 0.625F;

    @Override
    public void render(FoundryChannelBlockEntity channel, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Holder<FoundryMaterial> material = channel.material();
        BlockState state = channel.getBlockState();
        if (material == null || !(state.getBlock() instanceof FoundryChannelBlock)) {
            return;
        }
        float y = 0.13F + 0.25F * channel.amount() / channel.capacity();
        int color = MoltenMetalRenderer.brighter(material.value().moltenColor());
        float west = FoundryChannelBlock.isConnected(state, Direction.WEST) ? 0.0F : MIN;
        float east = FoundryChannelBlock.isConnected(state, Direction.EAST) ? 1.0F : MAX;
        MoltenMetalRenderer.surface(poseStack, buffers, west, MIN, east, MAX, y, color);
        if (FoundryChannelBlock.isConnected(state, Direction.NORTH)) {
            MoltenMetalRenderer.surface(poseStack, buffers, MIN, 0.0F, MAX, MIN, y, color);
        }
        if (FoundryChannelBlock.isConnected(state, Direction.SOUTH)) {
            MoltenMetalRenderer.surface(poseStack, buffers, MIN, MAX, MAX, 1.0F, y, color);
        }
    }
}
