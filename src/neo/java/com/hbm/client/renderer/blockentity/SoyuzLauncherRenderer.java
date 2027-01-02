package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.SoyuzLauncherBlockEntity;
import com.hbm.client.renderer.SoyuzModel;
import com.hbm.satellite.SoyuzSkin;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** The tower and the arm open when the rocket leaves, and stay open until there is another one. */
public final class SoyuzLauncherRenderer implements BlockEntityRenderer<SoyuzLauncherBlockEntity> {
    private static final float OPEN = 45.0F;
    /** Before the launch, in ticks. */
    private static final float OPENING_TIME = 20.0F;

    public SoyuzLauncherRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SoyuzLauncherBlockEntity launcher, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (launcher.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(launcher.getLevel(), launcher.getBlockPos().above());
        SoyuzSkin skin = SoyuzSkin.of(launcher.shownRocket());
        float remaining = launcher.countdown(partialTick) * SoyuzLauncherBlockEntity.COUNTDOWN;
        float opened = skin == null ? OPEN : OPEN * Math.max(0.0F, 1.0F - remaining / OPENING_TIME);
        poseStack.pushPose();
        poseStack.translate(0.5F, -4.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (launcher.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case WEST -> 90.0F;
            case SOUTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        }));
        SoyuzModel.renderLauncher(opened, poseStack, buffers, light);
        if (skin != null) {
            poseStack.translate(0.0F, 5.0F, 0.0F);
            SoyuzModel.renderRocket(skin, poseStack, buffers, light);
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(SoyuzLauncherBlockEntity launcher) {
        return new AABB(launcher.getBlockPos()).inflate(50.0D, 5.0D, 50.0D).expandTowards(0.0D, 60.0D, 0.0D);
    }

    @Override
    public boolean shouldRenderOffScreen(SoyuzLauncherBlockEntity launcher) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 512;
    }
}
