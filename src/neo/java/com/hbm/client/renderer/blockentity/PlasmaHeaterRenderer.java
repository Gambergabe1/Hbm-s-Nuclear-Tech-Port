package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.PlasmaHeaterBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The heater is a part of the reactor's model and sits where it stands next to the reactor. */
public final class PlasmaHeaterRenderer implements BlockEntityRenderer<PlasmaHeaterBlockEntity> {
    private static final MachinePart BODY = FusionReactorRenderer.part("Microwave", "microwave");
    private static final float DISTANCE_TO_REACTOR = 18.0F;

    public PlasmaHeaterRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PlasmaHeaterBlockEntity heater, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (heater.getLevel() == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (heater.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case WEST -> 90.0F;
            case SOUTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        }));
        poseStack.translate(0.0F, 0.0F, DISTANCE_TO_REACTOR);
        BODY.render(poseStack, buffers, LevelRenderer.getLightColor(heater.getLevel(), heater.getBlockPos().above(5)));
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(PlasmaHeaterBlockEntity heater) {
        BlockState state = heater.getBlockState();
        return state.getBlock() instanceof AbstractMultiblockMachineBlock block ? block.boundsInWorld(state, heater.getBlockPos()).inflate(1.0D) : new AABB(heater.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
