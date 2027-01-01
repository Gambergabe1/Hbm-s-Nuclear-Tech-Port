package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.blockentity.rbmk.RBMKControlRodBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Draws the drive on top of a control rod column, raised by how far the rod is extracted. */
public final class RBMKControlRodRenderer implements BlockEntityRenderer<RBMKControlRodBlockEntity> {
    public static final ModelResourceLocation DRIVE = drive("rbmk_control_drive");
    public static final ModelResourceLocation DRIVE_MODERATED = drive("rbmk_control_mod_drive");

    public RBMKControlRodRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static ModelResourceLocation drive(String name) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "block/" + name));
    }

    @Override
    public void render(
        RBMKControlRodBlockEntity rod, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay
    ) {
        if (rod.getLevel() == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        int light = LevelRenderer.getLightColor(rod.getLevel(), rod.getBlockPos().above(RBMKColumnBlock.HEIGHT));
        poseStack.pushPose();
        poseStack.translate(0.0D, RBMKColumnBlock.HEIGHT + rod.getExtraction(), 0.0D);
        minecraft.getBlockRenderer().getModelRenderer().renderModel(
            poseStack.last(),
            buffers.getBuffer(RenderType.solid()),
            null,
            minecraft.getModelManager().getModel(rod.isModerated() ? DRIVE_MODERATED : DRIVE),
            1.0F,
            1.0F,
            1.0F,
            light,
            OverlayTexture.NO_OVERLAY,
            ModelData.EMPTY,
            RenderType.solid()
        );
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(RBMKControlRodBlockEntity rod) {
        return new AABB(rod.getBlockPos()).expandTowards(0.0D, RBMKColumnBlock.HEIGHT + 1.0D, 0.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
