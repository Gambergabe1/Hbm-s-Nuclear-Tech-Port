package com.hbm.client.screen;

import com.hbm.blockentity.reactor.AbstractReactorBlockEntity;
import com.hbm.menu.AbstractReactorMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/** The left half of the windows of both nuclear reactors: tanks, heat and steam. */
public abstract class AbstractReactorScreen<T extends AbstractReactorMenu> extends AbstractMachineScreen<T> {
    protected static final String KEY = "gui.hbm.reactor.";

    private static final int ROOM_TEMPERATURE = 20;
    private static final int TEMPERATURE_RANGE = 980;
    private static final int BAR_Y = 6;
    private static final int BAR_HEIGHT = 88;
    private static final int CORE_X = 42;
    private static final int HULL_X = 48;
    private static final int TANK_Y = 5;
    private static final int TANK_HEIGHT = 52;
    private static final int[] TANK_X = {6, 24};
    private static final int STEAM_X = 22;
    private static final int STEAM_Y = 107;
    private static final int STEAM_WIDTH = 10;
    private static final int STEAM_HEIGHT = 16;
    private static final int COMPRESS_X = 5;
    private static final int COMPRESS_WIDTH = 14;
    protected static final int SWITCH_X = 35;
    protected static final int SWITCH_Y = 107;
    protected static final int SWITCH_SIZE = 18;
    private static final int TAB_X = -16;
    private static final int TAB_Y = 36;
    private static final int TAB_SIZE = 16;
    private static final int LOW_FLUID = 100;
    private static final int LABEL_COLOR = 0x404040;

    protected AbstractReactorScreen(T menu, Inventory playerInventory, Component title, ResourceLocation texture) {
        super(menu, playerInventory, title, texture, 176, 222);
    }

    static int coreTemperature(int heat) {
        return Math.round((float) heat / AbstractReactorBlockEntity.MAX_CORE_HEAT * TEMPERATURE_RANGE) + ROOM_TEMPERATURE;
    }

    static int hullTemperature(int heat) {
        return Math.round((float) heat / AbstractReactorBlockEntity.MAX_HULL_HEAT * TEMPERATURE_RANGE) + ROOM_TEMPERATURE;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitVerticalBar(guiGraphics, CORE_X, BAR_Y, 176, 36, 4, BAR_HEIGHT, scale(menu.getCoreHeat(), AbstractReactorBlockEntity.MAX_CORE_HEAT));
        blitVerticalBar(guiGraphics, HULL_X, BAR_Y, 180, 36, 4, BAR_HEIGHT, scale(menu.getHullHeat(), AbstractReactorBlockEntity.MAX_HULL_HEAT));
        if (menu.isOn()) {
            blitTexture(guiGraphics, SWITCH_X, SWITCH_Y, 176, 0, SWITCH_SIZE, SWITCH_SIZE);
        }
        blitTexture(guiGraphics, COMPRESS_X, SWITCH_Y, 176 + COMPRESS_WIDTH * menu.getGrade().ordinal(), 18, COMPRESS_WIDTH, SWITCH_SIZE);
        for (int tank = 0; tank < TANK_X.length; tank++) {
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + TANK_X[tank], topPos + TANK_Y, 16, TANK_HEIGHT, menu.getCapacity(tank));
        }
        renderFluid(guiGraphics, menu.getFluid(AbstractReactorBlockEntity.TANK_STEAM), leftPos + STEAM_X, topPos + STEAM_Y, STEAM_WIDTH, STEAM_HEIGHT, menu.getCapacity(AbstractReactorBlockEntity.TANK_STEAM));
        for (int tab = 0; tab < infoTabs().size(); tab++) {
            drawInfoTab(guiGraphics, TAB_X, TAB_Y + tab * TAB_SIZE, TAB_SIZE, 0xFF3366CC, "i");
        }
        for (int tank = 0; tank < TANK_X.length; tank++) {
            if (isLow(tank)) {
                drawInfoTab(guiGraphics, TAB_X, warningY(tank), TAB_SIZE, 0xFFCC2222, "!");
            }
        }
    }

    protected static int scale(int value, int max) {
        return (int) Math.min(BAR_HEIGHT, (long) value * BAR_HEIGHT / max);
    }

    /** Translation keys of the explanations at the side. */
    protected abstract List<String> infoTabs();

    private int warningY(int tank) {
        return TAB_Y + (infoTabs().size() + tank) * TAB_SIZE;
    }

    private boolean isLow(int tank) {
        return menu.getFluid(tank).getAmount() <= LOW_FLUID;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, playerInventoryTitle, imageWidth - 6 - font.width(playerInventoryTitle), imageHeight - 94, LABEL_COLOR, false);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(CORE_X, BAR_Y, 4, BAR_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(KEY + "core_temperature", coreTemperature(menu.getCoreHeat())), mouseX, mouseY);
        } else if (isHoveringArea(HULL_X, BAR_Y, 4, BAR_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(KEY + "hull_temperature", hullTemperature(menu.getHullHeat())), mouseX, mouseY);
        } else if (isHoveringArea(COMPRESS_X, SWITCH_Y, COMPRESS_WIDTH, SWITCH_SIZE, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, List.of(
                Component.translatable(KEY + "compress"), Component.translatable(KEY + "compression", menu.getGrade().compression())
            ), mouseX, mouseY);
        } else if (isHoveringArea(STEAM_X, STEAM_Y, STEAM_WIDTH, STEAM_HEIGHT, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(AbstractReactorBlockEntity.TANK_STEAM), menu.getCapacity(AbstractReactorBlockEntity.TANK_STEAM), mouseX, mouseY);
        }
        for (int tank = 0; tank < TANK_X.length; tank++) {
            if (isHoveringArea(TANK_X[tank], TANK_Y, 16, TANK_HEIGHT, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), menu.getCapacity(tank), mouseX, mouseY);
            }
            if (isLow(tank) && isHoveringArea(TAB_X, warningY(tank), TAB_SIZE, TAB_SIZE, mouseX, mouseY)) {
                guiGraphics.renderComponentTooltip(font, lines(KEY + (tank == 0 ? "no_water" : "no_coolant")), mouseX, mouseY);
            }
        }
        for (int tab = 0; tab < infoTabs().size(); tab++) {
            if (isHoveringArea(TAB_X, TAB_Y + tab * TAB_SIZE, TAB_SIZE, TAB_SIZE, mouseX, mouseY)) {
                guiGraphics.renderComponentTooltip(font, lines(infoTabs().get(tab)), mouseX, mouseY);
            }
        }
    }

    protected final void press(int button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(COMPRESS_X, SWITCH_Y, COMPRESS_WIDTH, SWITCH_SIZE, mouseX, mouseY)) {
            press(AbstractReactorMenu.BUTTON_COMPRESS);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
