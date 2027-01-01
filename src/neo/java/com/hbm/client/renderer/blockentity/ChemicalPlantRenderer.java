package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.ChemicalPlantBlockEntity;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** The input fluids show in two glass tanks, each with a stirrer; a piston pumps between them. */
public final class ChemicalPlantRenderer implements BlockEntityRenderer<ChemicalPlantBlockEntity> {
    private static final MachinePart BODY = new MachinePart("chemplant_new_body", "chemplant_base_new");
    private static final MachinePart SPINNER = new MachinePart("chemplant_new_spinner", "chemplant_spinner_new");
    private static final MachinePart PISTON = new MachinePart("chemplant_new_piston", "chemplant_piston_new");
    /** A slice of fluid an eighth of a block high, without and with its surface. */
    private static final ResourceLocation FLUID = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "models/chemplant_new_fluid.hmf");
    private static final ResourceLocation FLUID_SURFACE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "models/chemplant_new_fluidcap.hmf");

    public ChemicalPlantRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ChemicalPlantBlockEntity plant, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (plant.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(plant.getLevel(), plant.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (plant.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case SOUTH -> 180.0F;
            case WEST -> 90.0F;
            case EAST -> 270.0F;
            default -> 0.0F;
        }));
        poseStack.translate(0.5D, 0.0D, -0.5D);
        BODY.render(poseStack, buffers, light);

        boolean active = plant.isActive();
        // One game day is a whole number of turns and strokes, so nothing jumps when the time wraps.
        float time = plant.getLevel().getGameTime() % 24_000L + partialTick;
        poseStack.pushPose();
        poseStack.translate(0.0D, active ? Mth.sin(time * Mth.TWO_PI / 40.0F) * 0.25D - 0.25D : -0.25D, 0.0D);
        PISTON.render(poseStack, buffers, light);
        poseStack.popPose();

        for (int tank = 0; tank < 2; tank++) {
            FluidStack fluid = plant.getInputFluid(tank);
            int direction = tank == 0 ? -1 : 1;
            poseStack.pushPose();
            poseStack.translate(direction * 0.625D, 0.0D, 0.625D);
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(direction * (active && !fluid.isEmpty() ? time * 10.0F % 360.0F : 45.0F)));
            SPINNER.render(poseStack, buffers, light);
            poseStack.popPose();
            renderFluid(fluid, poseStack, buffers, light);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static void renderFluid(FluidStack fluid, PoseStack poseStack, MultiBufferSource buffers, int light) {
        int levels = fluid.getAmount() * ChemicalPlantBlockEntity.FLUID_LEVELS / ChemicalPlantBlockEntity.TANK_CAPACITY;
        if (levels == 0) {
            return;
        }
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluidType());
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(extensions.getStillTexture(fluid));
        VertexConsumer buffer = buffers.getBuffer(Sheets.translucentCullBlockSheet());
        int color = extensions.getTintColor(fluid);
        for (int i = 0; i < levels; i++) {
            ObjModel.get(i < levels - 1 ? FLUID : FLUID_SURFACE).render(poseStack.last(), buffer, sprite, light, color);
            poseStack.translate(0.0D, 0.125D, 0.0D);
        }
    }

    @Override
    public AABB getRenderBoundingBox(ChemicalPlantBlockEntity plant) {
        return new AABB(plant.getBlockPos()).inflate(2.0D, 0.0D, 2.0D).expandTowards(0.0D, 2.0D, 0.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
