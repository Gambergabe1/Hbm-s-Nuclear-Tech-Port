package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.BalefireBombBlockEntity;
import com.hbm.client.model.ObjModel;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/** The egg in the bomb shimmers and its clock lights up once everything is in place. */
public final class BalefireBombRenderer implements BlockEntityRenderer<BalefireBombBlockEntity> {
    static final ResourceLocation MODEL = ObjModel.location("bombs/fstbmb");
    static final RenderType TEXTURE = RenderType.entityCutoutNoCull(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/bombs/fstbmb.png"));
    private static final int SHIMMER = 0xFF00CC26;
    private static final int CLOCK_COLOR = 0xFFFF0000;
    private static final float CLOCK_SCALE = 0.04F;
    private static final double REACH = 4.0D;

    private final Font font;

    public BalefireBombRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    /** Minutes and seconds. */
    public static String clock(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    @Override
    public void render(BalefireBombBlockEntity bomb, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (bomb.getLevel() == null) {
            return;
        }
        int light = MachinePose.light(bomb, 1);
        poseStack.pushPose();
        MachinePose.turn(poseStack, bomb.getBlockState());
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        ObjModel.get(MODEL, "Body").render(poseStack.last(), buffers.getBuffer(TEXTURE), light);
        ObjModel egg = ObjModel.get(MODEL, "Balefire");
        egg.render(poseStack.last(), buffers.getBuffer(TEXTURE), light);
        if (bomb.isLoaded()) {
            for (int layer = 0; layer < 2; layer++) {
                float shift = Util.getMillis() % (3000L + layer * 1873L) / (3000.0F + layer * 1873.0F);
                egg.renderShifted(poseStack.last(), buffers.getBuffer(EffectRenderTypes.BALEFIRE_GLINT), layer == 0 ? shift : -shift, shift, SHIMMER);
            }
            poseStack.translate(0.815F, 0.9275F, 0.5F);
            poseStack.scale(CLOCK_SCALE, -CLOCK_SCALE, CLOCK_SCALE);
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
            poseStack.translate(0.0F, 1.0F, 0.0F);
            font.drawInBatch(clock(bomb.getTimer() / 20), 0.0F, 0.0F, CLOCK_COLOR, false, poseStack.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        }
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(BalefireBombBlockEntity bomb) {
        return new AABB(bomb.getBlockPos()).inflate(REACH);
    }
}
