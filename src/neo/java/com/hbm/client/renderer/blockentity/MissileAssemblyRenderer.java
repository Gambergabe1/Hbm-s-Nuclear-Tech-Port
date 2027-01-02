package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractFacingMachineBlock;
import com.hbm.blockentity.MissileAssemblyBlockEntity;
import com.hbm.client.renderer.projectile.MissileRenderer;
import com.hbm.missile.MissileAssembly;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;

/** The missile lies across the station, on as many struts as it takes. */
public final class MissileAssemblyRenderer implements BlockEntityRenderer<MissileAssemblyBlockEntity> {
    private static final MachinePart STATION = CustomLauncherRenderer.part("missile_assembly", "missile_assembly");
    private static final MachinePart STRUT = CustomLauncherRenderer.part("strut", "strut");
    private static final float MISSILE_Y = 1.5F;
    private static final double RANGE = 12.0D;

    public MissileAssemblyRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(MissileAssemblyBlockEntity station, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (station.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(station.getLevel(), station.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (station.getBlockState().getValue(AbstractFacingMachineBlock.FACING)) {
            case NORTH -> 180.0F;
            case WEST -> 270.0F;
            case EAST -> 90.0F;
            default -> 0.0F;
        }));
        STATION.render(poseStack, buffers, light);
        Holder<Item> warhead = station.getItem(MissileAssemblyBlockEntity.SLOT_WARHEAD).getItemHolder();
        Holder<Item> fuselage = station.getItem(MissileAssemblyBlockEntity.SLOT_FUSELAGE).getItemHolder();
        Holder<Item> fins = station.getItem(MissileAssemblyBlockEntity.SLOT_FINS).getItemHolder();
        Holder<Item> thruster = station.getItem(MissileAssemblyBlockEntity.SLOT_THRUSTER).getItemHolder();
        float height = MissileAssembly.height(warhead, fuselage, thruster);
        int range = (int) (height / 2.0F - 1.0F);
        for (int x = -range; x <= range; x += range >= 2 ? 2 : 1) {
            if (x != 0) {
                poseStack.pushPose();
                poseStack.translate(x, 0.0F, 0.0F);
                STRUT.render(poseStack, buffers, light);
                poseStack.popPose();
            }
        }
        poseStack.translate(height / 2.0F, MISSILE_Y, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        MissileRenderer.renderModels(MissileAssembly.models(warhead, fuselage, fins, thruster), poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(MissileAssemblyBlockEntity station) {
        return new AABB(station.getBlockPos()).inflate(RANGE, 2.0D, RANGE);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
