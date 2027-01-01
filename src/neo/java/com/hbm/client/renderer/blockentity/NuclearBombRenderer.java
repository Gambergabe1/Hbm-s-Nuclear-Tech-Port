package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.NuclearBombBlock;
import com.hbm.blockentity.NuclearBombBlockEntity;
import com.hbm.bomb.NuclearBomb;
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

import java.util.EnumMap;
import java.util.Map;

public final class NuclearBombRenderer implements BlockEntityRenderer<NuclearBombBlockEntity> {
    /** The longest bomb sticks out this far. */
    private static final double REACH = 8.0D;

    private final Map<NuclearBomb, MachinePart> models = new EnumMap<>(NuclearBomb.class);

    public NuclearBombRenderer(BlockEntityRendererProvider.Context context) {
        for (NuclearBomb bomb : NuclearBomb.values()) {
            String name = switch (bomb) {
                case GADGET -> "gadget";
                case LITTLE_BOY -> "lilboy";
                case FAT_MAN -> "fatman";
                case IVY_MIKE -> "ivymike";
                case TSAR_BOMBA -> "tsar";
                case FLEIJA -> "fleija";
                case PROTOTYPE -> "prototype";
                case BLUE_RINSE -> "ufp";
                case N2_MINE -> "n2";
            };
            models.put(bomb, new MachinePart(ObjModel.location("bombs/" + name), null, RenderType.entityCutoutNoCull(
                ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/bombs/" + name + ".png"))));
        }
    }

    /** How far the model is turned when the bomb faces north. */
    private static float northRotation(NuclearBomb bomb) {
        return switch (bomb) {
            case GADGET, LITTLE_BOY, TSAR_BOMBA -> 0.0F;
            case FAT_MAN -> 270.0F;
            case IVY_MIKE, FLEIJA, N2_MINE -> 180.0F;
            case PROTOTYPE, BLUE_RINSE -> 90.0F;
        };
    }

    @Override
    public void render(NuclearBombBlockEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (entity.getLevel() == null) {
            return;
        }
        NuclearBomb bomb = entity.bomb();
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(northRotation(bomb) + switch (entity.getBlockState().getValue(NuclearBombBlock.FACING)) {
            case WEST -> 90.0F;
            case SOUTH -> 180.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        }));
        if (bomb == NuclearBomb.LITTLE_BOY) {
            poseStack.translate(-2.0D, 0.0D, 0.0D);
        }
        models.get(bomb).render(poseStack, buffers, LevelRenderer.getLightColor(entity.getLevel(), entity.getBlockPos().above()));
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(NuclearBombBlockEntity entity) {
        return new AABB(entity.getBlockPos()).inflate(REACH);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
