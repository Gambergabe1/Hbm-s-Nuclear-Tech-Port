package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.client.model.ObjModel;
import com.hbm.machine.ShownFluid;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

/** Mixer, liquefactor and solidifier: a fluid stands in them as high as the tank is full. */
public final class FluidVesselRenderer<T extends AbstractPoweredMachineBlockEntity & ShownFluid.Holder> implements BlockEntityRenderer<T> {
    private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath("neoforge", "white");
    private static final int GLASS_COLOR = 0x26BFFFFF;
    private static final int MIXER_TURN = 20;

    private final MachinePart body;
    private final MachinePart stirrer;
    private final ResourceLocation model;
    private final boolean mixer;
    private final float fluidBottom;
    private final int fluidAlpha;

    /** @param mixer whether there is a stirrer instead of glass */
    public FluidVesselRenderer(String name, boolean mixer, float fluidBottom) {
        body = new MachinePart("machines/" + name, "Main", name);
        stirrer = new MachinePart("machines/" + name, "Mixer", name);
        model = body.model();
        this.mixer = mixer;
        this.fluidBottom = fluidBottom;
        fluidAlpha = mixer ? 0xC0000000 : 0xFF000000;
    }

    @Override
    public void render(T machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(machine.getLevel(), machine.getBlockPos().above(3));
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (machine.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 90.0F;
            case WEST -> 180.0F;
            case SOUTH -> 270.0F;
            default -> 0.0F;
        }));
        body.render(poseStack, buffers, light);
        if (mixer) {
            poseStack.pushPose();
            if (machine.isActive()) {
                // 18 ticks make a whole turn.
                float time = machine.getLevel().getGameTime() % (360 / MIXER_TURN) + partialTick;
                poseStack.mulPose(Axis.YN.rotationDegrees(time * MIXER_TURN));
            }
            stirrer.render(poseStack, buffers, light);
            poseStack.popPose();
        }
        ShownFluid shown = machine.getShownFluid();
        if (!shown.fluid().isEmpty()) {
            IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(shown.fluid().getFluidType());
            poseStack.pushPose();
            poseStack.translate(0.0F, fluidBottom, 0.0F);
            poseStack.scale(1.0F, shown.level() * 0.99F, 1.0F);
            poseStack.translate(0.0F, -fluidBottom, 0.0F);
            renderTranslucent(
                "Fluid", poseStack, buffers, extensions.getStillTexture(shown.fluid()),
                light, fluidAlpha | extensions.getTintColor(shown.fluid()) & 0xFFFFFF
            );
            poseStack.popPose();
        }
        if (!mixer) {
            // In the same layer as the fluid, which would otherwise disappear behind it.
            renderTranslucent("Glass", poseStack, buffers, WHITE, light, GLASS_COLOR);
        }
        poseStack.popPose();
    }

    private void renderTranslucent(String object, PoseStack poseStack, MultiBufferSource buffers, ResourceLocation sprite, int light, int color) {
        ObjModel.get(model, object).render(
            poseStack.last(), buffers.getBuffer(Sheets.translucentCullBlockSheet()),
            Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(sprite), light, color
        );
    }

    @Override
    public AABB getRenderBoundingBox(T machine) {
        BlockState state = machine.getBlockState();
        return state.getBlock() instanceof AbstractMultiblockMachineBlock block ? block.boundsInWorld(state, machine.getBlockPos()) : new AABB(machine.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
