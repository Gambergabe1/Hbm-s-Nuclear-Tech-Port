package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractStructureCoreBlock;
import com.hbm.blockentity.StructureCoreBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Shows the blocks that are still missing around the core of a large machine. */
public final class StructureCoreRenderer implements BlockEntityRenderer<StructureCoreBlockEntity> {
    private static final int ALPHA = 0x80;
    /** A little smaller than a block, so that it does not flicker in front of its neighbours. */
    private static final float SCALE = 0.98F;
    private static final double RANGE = 20.0D;
    private static final int VIEW_DISTANCE = 128;
    private static final double TOWER_HEIGHT = 40.0D;

    private final BlockRenderDispatcher blocks;

    public StructureCoreRenderer(BlockEntityRendererProvider.Context context) {
        blocks = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(StructureCoreBlockEntity core, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (core.getLevel() == null || !(core.getBlockState().getBlock() instanceof AbstractStructureCoreBlock block)) {
            return;
        }
        BlockPos origin = core.getBlockPos();
        Direction facing = core.getBlockState().getValue(AbstractStructureCoreBlock.FACING);
        render(blocks, poseStack, buffers, origin, ghosts -> block.blueprint().pattern().forEachMissing(core.getLevel(), origin, facing, ghosts));
    }

    /**
     * Shows blocks as ghosts.
     *
     * @param origin where the pose is
     * @param source gives all the blocks to the consumer that it gets
     */
    static void render(BlockRenderDispatcher blocks, PoseStack poseStack, MultiBufferSource buffers, BlockPos origin, Consumer<BiConsumer<BlockPos, BlockState>> source) {
        VertexConsumer buffer = new Ghost(buffers.getBuffer(Sheets.translucentCullBlockSheet()));
        source.accept((pos, state) -> {
            poseStack.pushPose();
            poseStack.translate(pos.getX() - origin.getX() + 0.5F, pos.getY() - origin.getY() + 0.5F, pos.getZ() - origin.getZ() + 0.5F);
            poseStack.scale(SCALE, SCALE, SCALE);
            poseStack.translate(-0.5F, -0.5F, -0.5F);
            blocks.getModelRenderer().renderModel(
                poseStack.last(), buffer, state, blocks.getBlockModel(state), 1.0F, 1.0F, 1.0F,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, (RenderType) null
            );
            poseStack.popPose();
        });
    }

    /** One has to step back to see all of a tall structure. */
    @Override
    public int getViewDistance() {
        return VIEW_DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(StructureCoreBlockEntity core) {
        return new AABB(core.getBlockPos()).inflate(RANGE).expandTowards(0.0D, TOWER_HEIGHT, 0.0D);
    }

    @Override
    public boolean shouldRenderOffScreen(StructureCoreBlockEntity core) {
        return true;
    }

    /** Makes everything that goes into a buffer half transparent. */
    private record Ghost(VertexConsumer buffer) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            buffer.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            buffer.setColor(red, green, blue, ALPHA);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            buffer.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            buffer.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            buffer.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            buffer.setNormal(x, y, z);
            return this;
        }
    }
}
