package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.TeslaCoilBlockEntity;
import com.hbm.client.renderer.effect.EnergyBeams;
import com.hbm.util.ElectricArcs;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** With lightning to everything it strikes. */
public final class TeslaCoilRenderer implements BlockEntityRenderer<TeslaCoilBlockEntity> {
    private static final MachinePart BODY = new MachinePart("tesla", "tesla");
    private static final int ARC_COLOR = 0xFF0051C4;

    @Override
    public void render(TeslaCoilBlockEntity machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        BODY.render(poseStack, buffers, MachinePose.light(machine, 1));
        if (machine.isStriking()) {
            Vec3 coil = machine.coil();
            poseStack.translate(0.0D, coil.y - machine.getBlockPos().getY(), 0.0D);
            long time = machine.getLevel().getGameTime();
            for (LivingEntity target : ElectricArcs.targets(machine.getLevel(), coil, TeslaCoilBlockEntity.RANGE, null)) {
                Vec3 path = target.getPosition(partialTick).add(0.0D, target.getBbHeight() * 0.5D, 0.0D).subtract(coil);
                EnergyBeams.renderArc(poseStack, buffers, path, time * 31L + target.getId(), ARC_COLOR);
            }
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(TeslaCoilBlockEntity machine) {
        return new AABB(machine.getBlockPos()).inflate(TeslaCoilBlockEntity.RANGE + 1.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
