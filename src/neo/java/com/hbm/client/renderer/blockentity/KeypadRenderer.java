package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.door.Keypad;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Draws the keypads on both sides of a door. */
final class KeypadRenderer {
    private static final ResourceLocation MODEL = ObjModel.location("keypad");
    private static final RenderType PLAIN = texture("keypad");
    private static final RenderType GREEN = texture("keypad_success");
    private static final RenderType RED = texture("keypad_error");
    private static final String[] KEYS = {"K1", "K2", "K3", "K4", "K5", "K6", "K7", "K8", "K9", "KReset", "K0", "KReturn"};
    private static final String[] LABELS = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "R", "0", "E"};

    private static final int LABEL_COLOR = 0xFFC0C0C0;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int YELLOW = 0xFFFFEE00;
    private static final int GREEN_TEXT = 0xFF15FF00;
    private static final int RED_TEXT = 0xFFFF0800;
    private static final float TEXT_SCALE = 0.01F;
    private static final int LINE_HEIGHT = 8;

    private final Font font;

    KeypadRenderer(Font font) {
        this.font = font;
    }

    private static RenderType texture(String name) {
        return RenderType.entityCutoutNoCull(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/doors/slidingblast/" + name + ".png"));
    }

    /** One hangs on the left of the door, whichever side it is seen from. */
    void renderPair(Keypad keypad, PoseStack poseStack, MultiBufferSource buffers, int light) {
        for (int side = 0; side < 2; side++) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F * side));
            poseStack.translate(-3.0F, 1.0F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.translate(-0.03125F, 0.27812F, -0.46875F);
            poseStack.scale(0.35F, 0.4125F, 0.25F);
            render(keypad, poseStack, buffers, light);
            poseStack.popPose();
        }
    }

    private void render(Keypad keypad, PoseStack poseStack, MultiBufferSource buffers, int light) {
        RenderType state = keypad.isSetting() || !keypad.isAnswering() ? PLAIN : keypad.isGranted() ? GREEN : RED;
        part("Keypad", poseStack, buffers.getBuffer(state), light);
        part("Display", poseStack, buffers.getBuffer(state), light);
        for (int i = 0; i < Keypad.BUTTONS; i++) {
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, keypad.isPressed(i) ? 0.05F : 0.0F);
            part(KEYS[i], poseStack, buffers.getBuffer(keypad.isPressed(i) ? GREEN : PLAIN), light);
            poseStack.translate(0.275F - 0.234375F * (i % Keypad.COLUMNS), 0.67F - 0.175781F * (i / Keypad.COLUMNS), -0.0625F);
            text(Component.literal(LABELS[i]), LABEL_COLOR, 0, 1.0F, poseStack, buffers, light);
            poseStack.popPose();
        }
        poseStack.translate(0.3F, 0.92F, 0.03125F);
        if (!keypad.entry().isEmpty()) {
            text(Component.literal(keypad.entry()), keypad.isSetting() ? YELLOW : WHITE, 0, 1.7F, poseStack, buffers, light);
        } else if (keypad.isSetting()) {
            lines("new_code", YELLOW, poseStack, buffers, light);
        } else if (keypad.isAnswering()) {
            lines(keypad.isGranted() ? "granted" : "denied", keypad.isGranted() ? GREEN_TEXT : RED_TEXT, poseStack, buffers, light);
        } else {
            lines("enter_code", WHITE, poseStack, buffers, light);
        }
    }

    private static void part(String object, PoseStack poseStack, VertexConsumer buffer, int light) {
        ObjModel.get(MODEL, object).render(poseStack.last(), buffer, light);
    }

    private void lines(String message, int color, PoseStack poseStack, MultiBufferSource buffers, int light) {
        String[] lines = Component.translatable("keypad.hbm." + message).getString().split("\n");
        for (int i = 0; i < lines.length; i++) {
            text(Component.literal(lines[i]), color, i * LINE_HEIGHT, 1.0F, poseStack, buffers, light);
        }
    }

    private void text(Component text, int color, int y, float scale, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(TEXT_SCALE * scale, -TEXT_SCALE * scale, TEXT_SCALE);
        font.drawInBatch(text, 0.0F, y, color, false, poseStack.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, light);
        poseStack.popPose();
    }
}
