package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractFacingMachineBlock;
import com.hbm.blockentity.RadialEngineBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** Draws the engine with one cylinder for each piston in it. */
public final class RadialEngineRenderer implements BlockEntityRenderer<RadialEngineBlockEntity> {
    private static final MachinePart BODY = new MachinePart("selenium_engine_body", "selenium_engine_body");
    private static final MachinePart PISTON = new MachinePart("selenium_engine_piston", "selenium_engine_piston");
    private static final MachinePart ROTOR = new MachinePart("selenium_engine_rotor", "selenium_engine_rotor");
    private static final float DEGREES_PER_TICK = 25.0F;

    public RadialEngineRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(RadialEngineBlockEntity engine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (engine.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(engine.getLevel(), engine.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (engine.getBlockState().getValue(AbstractFacingMachineBlock.FACING)) {
            case NORTH -> 180.0F;
            case WEST -> 270.0F;
            case SOUTH -> 0.0F;
            default -> 90.0F;
        }));
        BODY.render(poseStack, buffers, light);
        poseStack.translate(0.0D, 1.0D, 0.0D);
        for (int piston = 0; piston < engine.getPistons(); piston++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.ZP.rotationDegrees(piston * 360.0F / engine.getPistons()));
            PISTON.render(poseStack, buffers, light);
            poseStack.popPose();
        }
        if (engine.isActive()) {
            // One game day is a whole number of turns, so nothing jumps when the time wraps.
            poseStack.mulPose(Axis.ZN.rotationDegrees((engine.getLevel().getGameTime() % 24_000L + partialTick) * DEGREES_PER_TICK % 360.0F));
        }
        ROTOR.render(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(RadialEngineBlockEntity engine) {
        return new AABB(engine.getBlockPos()).inflate(0.5D, 1.0D, 0.5D);
    }
}
