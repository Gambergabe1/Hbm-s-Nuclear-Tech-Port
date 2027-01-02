package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.ModularBombBlockEntity;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/** Its shell is the one of Little Boy. */
public final class ModularBombRenderer implements BlockEntityRenderer<ModularBombBlockEntity> {
    private static final double REACH = 4.0D;
    private static final MachinePart SHELL = new MachinePart(ObjModel.location("bombs/lilboy"), null, RenderType.entityCutoutNoCull(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/bombs/customnuke.png")));

    @Override
    public void render(ModularBombBlockEntity bomb, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (bomb.getLevel() == null) {
            return;
        }
        poseStack.pushPose();
        MachinePose.turn(poseStack, bomb.getBlockState());
        poseStack.translate(-2.0D, 0.0D, 0.0D);
        SHELL.render(poseStack, buffers, MachinePose.light(bomb, 1));
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(ModularBombBlockEntity bomb) {
        return new AABB(bomb.getBlockPos()).inflate(REACH);
    }
}
