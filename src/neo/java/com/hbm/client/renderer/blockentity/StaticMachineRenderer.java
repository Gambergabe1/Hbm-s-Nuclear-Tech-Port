package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/** Draws a machine without moving parts. */
public final class StaticMachineRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    private final MachinePart body;
    private final float northRotation;

    /** @param northRotation how far the model is turned when the machine faces north */
    public StaticMachineRenderer(String model, String texture, float northRotation) {
        this(model, null, texture, northRotation);
    }

    /** Draws only one object of the model. */
    public StaticMachineRenderer(String model, @Nullable String object, String texture, float northRotation) {
        body = new MachinePart(model, object, texture);
        this.northRotation = northRotation;
    }

    @Override
    public void render(T machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(machine.getLevel(), machine.getBlockPos().above(2));
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(northRotation + switch (machine.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case WEST -> 90.0F;
            case SOUTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        }));
        body.render(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(T machine) {
        BlockState state = machine.getBlockState();
        return state.getBlock() instanceof AbstractMultiblockMachineBlock block ? block.boundsInWorld(state, machine.getBlockPos()).inflate(1.0D) : new AABB(machine.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
