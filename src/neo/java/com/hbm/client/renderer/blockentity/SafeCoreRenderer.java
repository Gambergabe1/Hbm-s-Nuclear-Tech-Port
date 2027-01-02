package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.safe.SafeCoreBlockEntity;
import com.hbm.client.renderer.effect.BlackHoleRenderer;
import com.hbm.safe.SafeCore;
import com.hbm.safe.SafeReactor;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** The black hole in the S.A.F.E. reactor, or what its hull still lacks. */
public final class SafeCoreRenderer implements BlockEntityRenderer<SafeCoreBlockEntity> {
    private static final int TILT = 45;
    private static final double HULL_RADIUS = 10.0D;

    private final BlockRenderDispatcher blocks;

    public SafeCoreRenderer(BlockEntityRendererProvider.Context context) {
        blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(SafeCoreBlockEntity reactor, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Level level = reactor.getLevel();
        SafeCore core = reactor.getShownCore();
        if (core != null) {
            int speed = reactor.isActive() ? 2 : 1;
            float age = (level.getGameTime() % 72_000L + partialTick) * speed;
            poseStack.pushPose();
            poseStack.translate(0.5D, SafeCoreBlockEntity.CENTER_HEIGHT, 0.5D);
            BlackHoleRenderer.render(poseStack, buffers, core.kind(), core.size(), age, TILT);
            poseStack.popPose();
        }
        if (!reactor.isComplete()) {
            renderLowestGap(level, reactor.getBlockPos(), poseStack, buffers);
        }
    }

    /** All the missing blocks at once would hide each other, so it starts at the bottom. */
    private void renderLowestGap(Level level, BlockPos origin, PoseStack poseStack, MultiBufferSource buffers) {
        int[] lowest = {Integer.MAX_VALUE};
        SafeReactor.HULL.forEachMissing(level, origin, Direction.NORTH, (pos, state) -> lowest[0] = Math.min(lowest[0], pos.getY()));
        StructureCoreRenderer.render(blocks, poseStack, buffers, origin, ghosts -> SafeReactor.HULL.forEachMissing(level, origin, Direction.NORTH, (pos, state) -> {
            if (pos.getY() == lowest[0]) {
                ghosts.accept(pos, state);
            }
        }));
    }

    @Override
    public boolean shouldRenderOffScreen(SafeCoreBlockEntity reactor) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(SafeCoreBlockEntity reactor) {
        return new AABB(reactor.getBlockPos()).inflate(HULL_RADIUS);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
