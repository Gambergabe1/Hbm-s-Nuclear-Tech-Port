package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.FluidTankBlockEntity;
import com.hbm.client.model.ObjModel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class FluidTankRenderer implements BlockEntityRenderer<FluidTankBlockEntity> {
    private static final MachinePart FRAME = new MachinePart("fluidtank", "Frame", "tank");
    private static final ResourceLocation MODEL = ObjModel.location("fluidtank");
    private static final ResourceLocation GENERIC = texture("generic");
    private static final ResourceLocation EMPTY = texture("none");
    /** Which fluids have a texture of their own. */
    private final Map<Fluid, Optional<ResourceLocation>> textures = new HashMap<>();

    public FluidTankRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FluidTankBlockEntity machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(machine.getLevel(), machine.getBlockPos().above(3));
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (machine.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 180.0F;
            case WEST -> 270.0F;
            case SOUTH -> 0.0F;
            default -> 90.0F;
        }));
        FRAME.render(poseStack, buffers, light);
        FluidStack fluid = machine.getShownFluid().fluid();
        Optional<ResourceLocation> ownTexture = fluid.isEmpty() ? Optional.of(EMPTY) : textures.computeIfAbsent(fluid.getFluid(), FluidTankRenderer::findTexture);
        // Without one, the tank takes the colour of the fluid.
        int color = ownTexture.isPresent() ? -1 : 0xFF000000 | IClientFluidTypeExtensions.of(fluid.getFluidType()).getTintColor(fluid);
        ObjModel.get(MODEL, "Tank").render(
            poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(ownTexture.orElse(GENERIC))), light, color
        );
        poseStack.popPose();
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/tank/tank_" + name + ".png");
    }

    private static Optional<ResourceLocation> findTexture(Fluid fluid) {
        return Optional.of(texture(BuiltInRegistries.FLUID.getKey(fluid).getPath()))
            .filter(texture -> Minecraft.getInstance().getResourceManager().getResource(texture).isPresent());
    }

    @Override
    public AABB getRenderBoundingBox(FluidTankBlockEntity machine) {
        BlockState state = machine.getBlockState();
        return state.getBlock() instanceof AbstractMultiblockMachineBlock block ? block.boundsInWorld(state, machine.getBlockPos()).inflate(1.0D) : new AABB(machine.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
