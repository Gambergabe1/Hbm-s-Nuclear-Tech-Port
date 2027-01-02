package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.WatzMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import java.util.Locale;

public final class WatzScreen extends AbstractMachineScreen<WatzMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/reactors/gui_watz.png");
    private static final int TANK_X = 143;
    private static final int TANK_Y = 26;
    private static final int TANK_WIDTH = 4;
    private static final int TANK_HEIGHT = 43;
    private static final int TANK_DISTANCE = 6;
    private static final int TANKS = 3;
    private static final int LOCK_X = 142;
    private static final int LOCK_Y = 70;
    private static final int LOCK_SIZE = 18;
    private static final int GAUGE_X = 13;
    private static final int GAUGE_Y = 100;
    private static final int GAUGE_SIZE = 18;

    public WatzScreen(WatzMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 229);
    }

    /** From 0 for a cold reactor to 1. */
    private float heatLevel() {
        return Mth.clamp((float) Math.log(menu.getHeat() / 100_000.0D + 1.0D) * 0.3F, 0.0F, 1.0F);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        float cold = 1.0F - heatLevel();
        // Everything that was drawn so far glows as the reactor gets hotter, apart from what covers it.
        guiGraphics.setColor(1.0F, cold, cold, 1.0F);
        blitTexture(guiGraphics, 0, 0, 0, 0, 131, 122);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        blitTexture(guiGraphics, 126, 31, 176, 31, 9, 60);
        blitTexture(guiGraphics, 105, 96, 185, 26, 30, 26);
        blitTexture(guiGraphics, 9, 96, 184, 0, 26, 26);
        if (menu.isOn()) {
            blitTexture(guiGraphics, 147, 8, 176, 0, 8, 8);
        }
        if (menu.isLocked()) {
            blitTexture(guiGraphics, LOCK_X, LOCK_Y, 210, 0, LOCK_SIZE, LOCK_SIZE);
        }
        drawNeedle(guiGraphics, leftPos + GAUGE_X + GAUGE_SIZE / 2, topPos + GAUGE_Y + GAUGE_SIZE / 2, heatLevel());
        for (int tank = 0; tank < TANKS; tank++) {
            renderFluid(
                guiGraphics, menu.getFluid(tank), leftPos + TANK_X + tank * TANK_DISTANCE, topPos + TANK_Y, TANK_WIDTH, TANK_HEIGHT, menu.getCapacity()
            );
        }
    }

    private static void drawNeedle(GuiGraphics guiGraphics, int x, int y, float level) {
        double angle = Math.toRadians(-135.0D + 270.0D * level);
        for (int distance = 0; distance <= 6; distance++) {
            int pointX = x + (int) Math.round(Math.sin(angle) * distance);
            int pointY = y - (int) Math.round(Math.cos(angle) * distance);
            guiGraphics.fill(pointX, pointY, pointX + 1, pointY + 1, 0xFF7F0000);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, playerInventoryTitle, 8, imageHeight - 93, 0x404040, false);
        String flux = String.format(Locale.ROOT, "%,.1f", menu.getFlux());
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(161.0F, 107.0F, 0.0F);
        guiGraphics.pose().scale(0.8F, 0.8F, 1.0F);
        guiGraphics.drawString(font, flux, -font.width(flux), 0, 0x00FF00, false);
        guiGraphics.pose().popPose();
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(GAUGE_X, GAUGE_Y, GAUGE_SIZE, GAUGE_SIZE, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format(Locale.ROOT, "%,d TU", menu.getHeat())), mouseX, mouseY);
        } else if (isHoveringArea(LOCK_X, LOCK_Y, LOCK_SIZE, LOCK_SIZE, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(menu.isLocked() ? "gui.hbm.watz.unlock" : "gui.hbm.watz.lock"), mouseX, mouseY);
        }
        for (int tank = 0; tank < TANKS; tank++) {
            if (isHoveringArea(TANK_X - 1 + tank * TANK_DISTANCE, TANK_Y - 2, TANK_DISTANCE, TANK_HEIGHT + 2, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), menu.getCapacity(), mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(LOCK_X, LOCK_Y, LOCK_SIZE, LOCK_SIZE, mouseX, mouseY)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, WatzMenu.BUTTON_LOCK);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
