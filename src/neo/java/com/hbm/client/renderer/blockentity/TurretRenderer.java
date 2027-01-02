package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.TurretBlockEntity;
import com.hbm.client.renderer.TurretModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TurretRenderer implements BlockEntityRenderer<TurretBlockEntity> {
    /** Counter-clockwise from the west, where the model has its plug. */
    private static final Direction[] SIDES = {Direction.WEST, Direction.SOUTH, Direction.EAST, Direction.NORTH};

    public TurretRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TurretBlockEntity turret, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        Level level = turret.getLevel();
        TurretModel model = TurretModel.of(turret.getBlockState().getBlock());
        if (level == null || model == null) {
            return;
        }
        BlockState state = turret.getBlockState();
        BlockPos pos = turret.getBlockPos();
        int light = LevelRenderer.getLightColor(level, pos.above());
        poseStack.pushPose();
        if (state.getBlock() instanceof AbstractMultiblockMachineBlock block) {
            Vec3 center = block.boundsInWorld(state, pos).getCenter();
            poseStack.translate(center.x - pos.getX(), 0.0D, center.z - pos.getZ());
            renderConnectors(level, BlockPos.containing(center.x, pos.getY(), center.z), poseStack, buffers, light);
        } else {
            poseStack.translate(0.5D, 0.0D, 0.5D);
        }
        model.render(
            new TurretModel.Pose(turret.yaw(partialTick), turret.pitch(partialTick), turret.barrelAngle(partialTick), turret.recoil(partialTick), turret.getLoaded()),
            poseStack, buffers, light
        );
        poseStack.popPose();
    }

    /** A plug for each cable or pipe; the given block is the one to the south-east of the middle. */
    private static void renderConnectors(Level level, BlockPos southEast, PoseStack poseStack, MultiBufferSource buffers, int light) {
        for (int i = 0; i < SIDES.length; i++) {
            Direction side = SIDES[i];
            Direction along = side.getCounterClockWise();
            for (int half = 0; half < 2; half++) {
                // Blocks of this side, seen from the middle: one to either side of it.
                int x = side.getStepX() + along.getStepX() * (half == 0 ? 1 : -1);
                int z = side.getStepZ() + along.getStepZ() * (half == 0 ? 1 : -1);
                BlockPos own = southEast.offset(x > 0 ? 0 : -1, 0, z > 0 ? 0 : -1);
                if (!isConnected(level.getBlockState(own.relative(side)), side.getOpposite())) {
                    continue;
                }
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F * i));
                poseStack.translate(0.0F, 0.0F, half == 0 ? 0.0F : -1.0F);
                TurretModel.renderConnector(poseStack, buffers, light);
                poseStack.popPose();
            }
        }
    }

    private static boolean isConnected(BlockState state, Direction side) {
        var property = PipeBlock.PROPERTY_BY_DIRECTION.get(side);
        return state.hasProperty(property) && state.getValue(property);
    }

    @Override
    public AABB getRenderBoundingBox(TurretBlockEntity turret) {
        return new AABB(turret.getBlockPos()).inflate(6.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
