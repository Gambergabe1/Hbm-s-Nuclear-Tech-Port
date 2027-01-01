package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.FrackingTowerBlockEntity;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** The tower and the pipes at the drill below it. */
public final class FrackingTowerRenderer implements BlockEntityRenderer<FrackingTowerBlockEntity> {
    private static final MachinePart TOWER = new MachinePart("fracking_tower", "fracking_tower");
    private static final ResourceLocation PIPE = ObjModel.location("blocks/pipe_neo");
    private static final RenderType PIPE_TEXTURE =
        RenderType.entityCutoutNoCull(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/blocks/pipe_neo.png"));
    private static final List<String> PIPE_ENDS = List.of("pX", "nX", "pZ", "nZ");

    public FrackingTowerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FrackingTowerBlockEntity tower, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (tower.getLevel() == null) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (tower.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 180.0F;
            case WEST -> 270.0F;
            case SOUTH -> 0.0F;
            default -> 90.0F;
        }));
        TOWER.render(poseStack, buffers, LevelRenderer.getLightColor(tower.getLevel(), tower.getBlockPos().above(25)));
        poseStack.translate(0.0D, 0.5D, 0.0D);
        int light = LevelRenderer.getLightColor(tower.getLevel(), tower.getBlockPos().north());
        for (String end : PIPE_ENDS) {
            ObjModel.get(PIPE, end).render(poseStack.last(), buffers.getBuffer(PIPE_TEXTURE), light);
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(FrackingTowerBlockEntity tower) {
        return new AABB(tower.getBlockPos()).inflate(3.5D, 0.0D, 3.5D).expandTowards(0.0D, 25.0D, 0.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
