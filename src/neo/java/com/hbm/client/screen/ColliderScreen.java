package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.collider.ColliderCoreBlockEntity;
import com.hbm.collider.ColliderState;
import com.hbm.menu.ColliderMenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ColliderScreen extends AbstractMachineScreen<ColliderMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/machine/gui_hadron.png");
    private static final int BUTTON_SIZE = 18;
    private static final int BUTTON_Y = 89;
    private static final int LINEAR_Y = 107;
    private static final int ON_X = 16;
    private static final int MODE_X = 142;
    private static final int RESULT_SIZE = 30;
    private static final int POWER_X = 62;
    private static final int POWER_Y = 108;
    private static final int POWER_WIDTH = 70;

    public ColliderScreen(ColliderMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 222);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        ColliderState state = menu.getState();
        Component message = state.message();
        guiGraphics.drawString(font, message, (imageWidth - font.width(message)) / 2, 76, state.color(), false);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (menu.is(ColliderCoreBlockEntity.FLAG_ON)) {
            blitTexture(guiGraphics, ON_X, BUTTON_Y, 206, 0, BUTTON_SIZE, BUTTON_SIZE);
        }
        if (menu.is(ColliderCoreBlockEntity.FLAG_LINEAR)) {
            blitTexture(guiGraphics, MODE_X, LINEAR_Y, 206, 18, BUTTON_SIZE, BUTTON_SIZE);
        }
        if (menu.is(ColliderCoreBlockEntity.FLAG_HOPPER)) {
            blitTexture(guiGraphics, MODE_X, BUTTON_Y, 206, 36, BUTTON_SIZE, BUTTON_SIZE);
        }
        ColliderState state = menu.getState();
        if (state == ColliderState.SUCCESS) {
            blitTexture(guiGraphics, 73, 29, 176, 0, RESULT_SIZE, RESULT_SIZE);
        } else if (state.isWithoutResult()) {
            blitTexture(guiGraphics, 73, 29, 176, 30, RESULT_SIZE, RESULT_SIZE);
        } else if (state.isError()) {
            blitTexture(guiGraphics, 73, 29, 176, 106, RESULT_SIZE, RESULT_SIZE);
        }
        blitHorizontalBar(guiGraphics, POWER_X, POWER_Y, 176, 60, POWER_WIDTH, 16, (int) ((long) menu.getPower() * POWER_WIDTH / menu.getMaxPower()));
        int color = state.color();
        guiGraphics.setColor((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, 1.0F);
        blitTexture(guiGraphics, 45, 73, 0, 222, 86, 14);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(POWER_X, POWER_Y, POWER_WIDTH, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format(Locale.US, "%,d / %,d HE", menu.getPower(), menu.getMaxPower())), mouseX, mouseY);
        } else if (isHoveringArea(MODE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines(menu.is(ColliderCoreBlockEntity.FLAG_HOPPER) ? "hadron.hopper1" : "hadron.hopper0"), mouseX, mouseY);
        } else if (isHoveringArea(MODE_X, LINEAR_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines(menu.is(ColliderCoreBlockEntity.FLAG_LINEAR) ? "hadron.modeLine" : "hadron.modeCircular"), mouseX, mouseY);
        } else if (isHoveringArea(41, 92, 25, 11, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lastRun(), mouseX, mouseY);
        }
    }

    private List<Component> lastRun() {
        ColliderState state = menu.getLastState();
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("hadron.stats").withStyle(ChatFormatting.YELLOW));
        lines.add(state.message().copy().withStyle(state == ColliderState.SUCCESS ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (state.isError()) {
            BlockPos pos = menu.getLastPos();
            lines.add(Component.translatable("hadron.stats_coord", pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.RED));
        }
        lines.add(Component.translatable("hadron.stats_momentum", String.format(Locale.US, "%,d", menu.getLastMomentum())).withStyle(ChatFormatting.GRAY));
        return lines;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int flag = 0;
        if (isClickWithinArea(ON_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            flag = ColliderCoreBlockEntity.FLAG_ON;
        } else if (isClickWithinArea(MODE_X, LINEAR_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            flag = ColliderCoreBlockEntity.FLAG_LINEAR;
        } else if (isClickWithinArea(MODE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            flag = ColliderCoreBlockEntity.FLAG_HOPPER;
        }
        if (flag == 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        playButtonClick();
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, flag);
        return true;
    }
}
