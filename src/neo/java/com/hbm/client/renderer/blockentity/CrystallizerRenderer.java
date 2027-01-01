package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.CrystallizerBlockEntity;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** The fluid shows behind the windows, and a stirrer turns in it. */
public final class CrystallizerRenderer implements BlockEntityRenderer<CrystallizerBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/crystallizer", "Body", "crystallizer");
    private static final MachinePart SPINNER = new MachinePart("machines/crystallizer", "Spinner", "crystallizer_spinner");
    private static final MachinePart WINDOWS = new MachinePart("machines/crystallizer", "Windows", "crystallizer_window");

    /** Lets the stirrer show through. */
    private static final int FLUID_ALPHA = 0xA0000000;

    public CrystallizerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CrystallizerBlockEntity crystallizer, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (crystallizer.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(crystallizer.getLevel(), crystallizer.getBlockPos().above(7));
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (crystallizer.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 90.0F;
            case WEST -> 180.0F;
            case SOUTH -> 270.0F;
            default -> 0.0F;
        }));
        BODY.render(poseStack, buffers, light);
        WINDOWS.render(poseStack, buffers, light);

        poseStack.pushPose();
        if (crystallizer.isActive()) {
            // One game day is a whole number of turns, so nothing jumps when the time wraps.
            poseStack.mulPose(Axis.YP.rotationDegrees((crystallizer.getLevel().getGameTime() % 24_000L + partialTick) * 5.0F % 360.0F));
        }
        SPINNER.render(poseStack, buffers, light);
        poseStack.popPose();

        FluidStack fluid = crystallizer.getShownFluid();
        if (!fluid.isEmpty()) {
            IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluidType());
            // Just behind the window frames.
            poseStack.scale(0.995F, 1.0F, 0.995F);
            ObjModel.get(WINDOWS.model(), WINDOWS.object()).render(
                poseStack.last(), buffers.getBuffer(Sheets.translucentCullBlockSheet()),
                Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(extensions.getStillTexture(fluid)),
                light, FLUID_ALPHA | extensions.getTintColor(fluid) & 0xFFFFFF
            );
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(CrystallizerBlockEntity crystallizer) {
        return new AABB(crystallizer.getBlockPos()).inflate(1.0D, 0.0D, 1.0D).expandTowards(0.0D, 6.0D, 0.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
