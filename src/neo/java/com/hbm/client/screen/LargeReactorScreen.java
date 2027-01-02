package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.reactor.AbstractReactorBlockEntity;
import com.hbm.menu.AbstractReactorMenu;
import com.hbm.menu.LargeReactorMenu;
import com.hbm.reactor.ReactorFuelType;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Locale;

public final class LargeReactorScreen extends AbstractReactorScreen<LargeReactorMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_reactor_large_experimental.png");
    private static final List<String> INFO = List.of(KEY + "info.large");
    private static final int RODS_X = 115;
    private static final int RODS_Y = 16;
    private static final int RODS_HEIGHT = 88;
    private static final int RODS_WIDTH = 8;
    private static final int HANDLE_HEIGHT = 14;
    private static final int HANDLE_WIDTH = 18;
    private static final int HANDLE_WAY = 76;
    private static final int HANDLE_BOTTOM = 93;
    private static final int FUEL_X = 101;
    private static final int WASTE_X = 129;
    private static final int LAYERS_PER_COLUMN = 8;

    private boolean draggingRods;

    public LargeReactorScreen(LargeReactorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE);
    }

    @Override
    protected List<String> infoTabs() {
        return INFO;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        int covered = RODS_HEIGHT - RODS_HEIGHT * menu.getRods() / AbstractReactorBlockEntity.MAX_RODS;
        int open = RODS_HEIGHT - covered;
        blitTexture(guiGraphics, RODS_X, RODS_Y, 200, 36 + open, RODS_WIDTH, covered);
        blitTexture(guiGraphics, RODS_X - (HANDLE_WIDTH - RODS_WIDTH) / 2, HANDLE_BOTTOM - menu.getRods() * HANDLE_WAY / AbstractReactorBlockEntity.MAX_RODS, 208, 36, HANDLE_WIDTH, HANDLE_HEIGHT);
        blitVerticalBar(guiGraphics, FUEL_X, RODS_Y, 184, 36, RODS_WIDTH, RODS_HEIGHT, scale(menu.getFuel(), menu.getFuelCapacity()));
        blitVerticalBar(guiGraphics, WASTE_X, RODS_Y, 192, 36, RODS_WIDTH, RODS_HEIGHT, scale(menu.getWaste(), menu.getFuelCapacity()));
        int layers = menu.getLayers();
        blitTexture(guiGraphics, 67, 18, 208 + layers / LAYERS_PER_COLUMN * 22, 50 + layers % LAYERS_PER_COLUMN * 18, 22, 18);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        guiGraphics.drawString(font, Component.translatable(KEY + "size"), 68, 10, 0x7F7F7F, false);
    }

    private String percent(int units) {
        return String.format(Locale.ROOT, "%.1f", 100.0D * units / menu.getFuelCapacity());
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        ReactorFuelType type = menu.getFuelType();
        Component name = type == null ? Component.translatable("hbm.fluid.empty") : type.name();
        if (isHoveringArea(SWITCH_X, SWITCH_Y, SWITCH_SIZE, SWITCH_SIZE, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(KEY + (menu.isOn() ? "on" : "off")), mouseX, mouseY);
        } else if (isHoveringArea(RODS_X, RODS_Y, RODS_WIDTH, RODS_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(KEY + "rods", menu.getRods()), mouseX, mouseY);
        } else if (isHoveringArea(FUEL_X, RODS_Y, RODS_WIDTH, RODS_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, List.of(name, Component.translatable(KEY + "fuel", percent(menu.getFuel()))), mouseX, mouseY);
        } else if (isHoveringArea(WASTE_X, RODS_Y, RODS_WIDTH, RODS_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, List.of(name, Component.translatable(KEY + "waste", percent(menu.getWaste()))), mouseX, mouseY);
        }
    }

    private void moveRods(double mouseY) {
        int rods = Mth.clamp(AbstractReactorBlockEntity.MAX_RODS - (int) ((mouseY - topPos - RODS_Y - HANDLE_HEIGHT / 2.0D) * AbstractReactorBlockEntity.MAX_RODS / HANDLE_WAY), 0, AbstractReactorBlockEntity.MAX_RODS);
        if (rods != menu.getRods()) {
            press(AbstractReactorMenu.BUTTON_RODS + rods);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(RODS_X - 1, RODS_Y, RODS_WIDTH + 2, RODS_HEIGHT, mouseX, mouseY)) {
            draggingRods = true;
            moveRods(mouseY);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingRods) {
            moveRods(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingRods = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }
}
