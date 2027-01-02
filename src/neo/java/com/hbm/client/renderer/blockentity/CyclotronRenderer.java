package com.hbm.client.renderer.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.CyclotronBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

import java.util.stream.Stream;

/** Four odd things go into the holes around the machine. Once they are all there, words circle above it. */
public final class CyclotronRenderer implements BlockEntityRenderer<CyclotronBlockEntity> {
    private static final MachinePart BODY = new MachinePart("machines/cyclotron", "Body", "cyclotron");
    private static final String[] PLUGS = {"ashes", "book", "gavel", "coin"};
    private static final MachinePart[] EMPTY = parts("");
    private static final MachinePart[] FILLED = parts("_filled");

    private static final String INSCRIPTION = "plures necat crapula quam gladius";
    private static final Style GALACTIC = Style.EMPTY.withFont(ResourceLocation.withDefaultNamespace("alt"));
    private static final int INSCRIPTION_COLOR = 0xFF600060;
    private static final float RING_RADIUS = 2.75F;

    private final Font font;

    public CyclotronRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    private static MachinePart[] parts(String suffix) {
        return Stream.of(0, 1, 2, 3)
            .map(i -> new MachinePart("machines/cyclotron", "B" + (i + 1), "cyclotron_" + PLUGS[i] + suffix))
            .toArray(MachinePart[]::new);
    }

    @Override
    public void render(CyclotronBlockEntity cyclotron, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (cyclotron.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(cyclotron.getLevel(), cyclotron.getBlockPos().above(3));
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(switch (cyclotron.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING)) {
            case NORTH -> 90.0F;
            case WEST -> 180.0F;
            case SOUTH -> 270.0F;
            default -> 0.0F;
        }));
        BODY.render(poseStack, buffers, light);
        for (int i = 0; i < PLUGS.length; i++) {
            (cyclotron.hasPlug(i) ? FILLED : EMPTY)[i].render(poseStack, buffers, light);
        }
        if (cyclotron.isPlugged()) {
            renderInscription(cyclotron, poseStack, buffers);
        }
        poseStack.popPose();
    }

    private void renderInscription(CyclotronBlockEntity cyclotron, PoseStack poseStack, MultiBufferSource buffers) {
        double degreesPerMilli = !cyclotron.isOn() ? 0.0125D : cyclotron.isActive() ? 0.5D : 0.05D;
        poseStack.mulPose(Axis.YP.rotationDegrees((float) (Util.getMillis() * degreesPerMilli % 360.0D)));
        poseStack.translate(0.0D, 2.0D, 0.0D);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        float angle = 0.0F;
        for (int i = 0; i < INSCRIPTION.length(); i++) {
            Component letter = Component.literal(INSCRIPTION.substring(i, i + 1)).withStyle(GALACTIC);
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(angle));
            poseStack.translate(RING_RADIUS, 0.0F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
            poseStack.scale(0.1F, 0.1F, 0.1F);
            font.drawInBatch(letter, 0.0F, 0.0F, INSCRIPTION_COLOR, false, poseStack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
            angle -= font.width(letter) * 2.0F;
        }
    }

    @Override
    public AABB getRenderBoundingBox(CyclotronBlockEntity cyclotron) {
        return new AABB(cyclotron.getBlockPos()).inflate(3.0D, 0.0D, 3.0D).expandTowards(0.0D, 2.0D, 0.0D);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
