package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.AssemblerBlockEntity;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public final class AssemblerRenderer implements BlockEntityRenderer<AssemblerBlockEntity> {
    private static final Part BODY = new Part("assembler_new_body", "assembler_base_new");
    private static final Part SLIDER = new Part("assembler_new_slider", "assembler_slider_new");
    private static final Part ARM = new Part("assembler_new_arm", "assembler_arm_new");
    private static final Part COG = new Part("assembler_new_cog", "assembler_cog_new");

    private final ItemRenderer itemRenderer;

    public AssemblerRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    private record Part(ResourceLocation model, RenderType renderType) {
        Part(String model, String texture) {
            this(ObjModel.location(model), RenderType.entityCutoutNoCull(
                ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/machines/" + texture + ".png")));
        }

        void render(PoseStack poseStack, MultiBufferSource buffers, int light) {
            ObjModel.get(model).render(poseStack.last(), buffers.getBuffer(renderType), light);
        }
    }

    @Override
    public void render(AssemblerBlockEntity assembler, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (assembler.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(assembler.getLevel(), assembler.getBlockPos().above());
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (assembler.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 180.0F;
            case WEST -> 270.0F;
            case EAST -> 90.0F;
            default -> 0.0F;
        }));
        poseStack.translate(-0.5D, 0.0D, 0.5D);
        BODY.render(poseStack, buffers, light);
        renderProduct(assembler, poseStack, buffers, light);

        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        // Everything stands still at zero, so the time only runs while the machine does.
        float time = assembler.isActive() ? assembler.getLevel().getGameTime() % 72000L + partialTick : 0.0F;
        renderArm(assembler.isActive(), time, poseStack, buffers, light);
        float angle = time * 10.0F % 360.0F;
        renderCog(-0.6D, 1.0625D, -angle, poseStack, buffers, light);
        renderCog(0.6D, 1.0625D, angle, poseStack, buffers, light);
        renderCog(-0.6D, -1.0625D, -angle, poseStack, buffers, light);
        renderCog(0.6D, -1.0625D, angle, poseStack, buffers, light);
        poseStack.popPose();
    }

    private void renderProduct(AssemblerBlockEntity assembler, PoseStack poseStack, MultiBufferSource buffers, int light) {
        ItemStack product = assembler.getProduct();
        if (product.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        if (product.getItem() instanceof BlockItem) {
            poseStack.translate(0.0D, 1.125D, 0.0D);
        } else {
            poseStack.translate(0.0D, 0.9D, 0.0D);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.75F, 0.75F, 0.75F);
        }
        itemRenderer.renderStatic(product, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, poseStack, buffers, assembler.getLevel(), 0);
        poseStack.popPose();
    }

    private static void renderArm(boolean active, float time, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        if (active) {
            float cycle = time % 100.0F / 100.0F;
            poseStack.translate((cycle < 0.5F ? cycle : 1.0F - cycle) * 3.0D - 0.75D, 0.0D, 0.0D);
        }
        SLIDER.render(poseStack, buffers, light);
        if (active) {
            poseStack.translate(0.0D, 0.0D, Mth.sin(time * Mth.TWO_PI / 40.0F) * 0.3D);
        }
        ARM.render(poseStack, buffers, light);
        poseStack.popPose();
    }

    private static void renderCog(double x, double z, float angle, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(x, 0.75D, z);
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        COG.render(poseStack, buffers, light);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(AssemblerBlockEntity assembler) {
        return new AABB(assembler.getBlockPos()).inflate(2.0D, 1.0D, 2.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
