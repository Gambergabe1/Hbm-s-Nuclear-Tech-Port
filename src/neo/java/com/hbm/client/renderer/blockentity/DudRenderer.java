package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.DudBlock;
import com.hbm.blockentity.DudBlockEntity;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;

/** Every dud lies a little differently, depending on where it is. */
public final class DudRenderer implements BlockEntityRenderer<DudBlockEntity> {
    private final RandomSource random = RandomSource.create();

    public DudRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(DudBlockEntity dud, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (dud.getLevel() == null || !(dud.getBlockState().getBlock() instanceof DudBlock block)) {
            return;
        }
        DudBlock.Type type = block.type();
        random.setSeed(dud.getBlockPos().asLong() * 31L + type.ordinal());
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 85.0F + 5.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F));
        boolean small = type == DudBlock.Type.NUKE || type == DudBlock.Type.SALTED;
        poseStack.translate(0.0D, 0.0D, 2.0D - random.nextDouble() * (small ? 3.0D : 4.0D));
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/bombs/dud_" + type.getSerializedName() + ".png");
        int light = LevelRenderer.getLightColor(dud.getLevel(), dud.getBlockPos().above());
        ObjModel.get(ObjModel.location("bombs/dud_" + type.getSerializedName())).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(DudBlockEntity dud) {
        return new AABB(dud.getBlockPos()).inflate(6.0D);
    }

    @Override
    public int getViewDistance() {
        return 192;
    }
}
