package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.machine.Wavelength;
import com.hbm.menu.FreeElectronLaserMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class FreeElectronLaserScreen extends AbstractMachineScreen<FreeElectronLaserMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/machine/gui_fel.png");
    private static final int TITLE_X = 191;

    public FreeElectronLaserScreen(FreeElectronLaserMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 203, 169, 8, 71, 0x404040, 256, 256);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int titleX = TITLE_X - font.width(title) / 2;
        guiGraphics.drawString(font, title, titleX, 7, 0xFFFFFF, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
        if (menu.isOn()) {
            Component status = Component.translatable(menu.hasTarget() ? "info.hbm.fel.live" : "info.hbm.fel.error");
            guiGraphics.drawString(font, status, titleX - 36, 9, menu.hasTarget() ? 0x00FF00 : 0xFF0000, false);
        }
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (menu.isOn()) {
            blitTexture(guiGraphics, 142, 41, 203, 0, 29, 17);
        }
        blitVerticalBar(guiGraphics, 182, 27, 203, 17, 16, 113, (int) ((long) menu.getPower() * 113 / menu.getMaxPower()));
        if (menu.getBeam() != Wavelength.NONE) {
            // Out of the crystal and off to the left edge of the window.
            int color = 0xFF000000 | menu.getBeam().screenColor(minecraft.level.getGameTime());
            guiGraphics.fill(leftPos + 113, topPos + 30, leftPos + 135, topPos + 33, color);
            guiGraphics.fill(0, topPos + 30, leftPos + 4, topPos + 33, color);
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(182, 27, 16, 113, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(142, 41, 29, 17, mouseX, mouseY)) {
            playButtonClick();
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, FreeElectronLaserMenu.BUTTON_TOGGLE);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
