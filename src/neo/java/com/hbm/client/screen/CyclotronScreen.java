package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.CyclotronBlockEntity;
import com.hbm.menu.CyclotronMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CyclotronScreen extends AbstractMachineScreen<CyclotronMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/machine/gui_cyclotron.png");

    public CyclotronScreen(CyclotronMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 222);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int charge = (int) ((long) menu.getPower() * 52 / menu.getMaxPower());
        blitVerticalBar(guiGraphics, 80, 72, 212, 0, 7, 52, charge);
        blitHorizontalBar(guiGraphics, 52, 26, 176, 0, 36, 36, menu.getProgressScaled(36));
        if (menu.isOn()) {
            blitTexture(guiGraphics, 97, 107, 219, 0, 18, 18);
        }
        drawInfoTab(guiGraphics, 21, 75, 8, 0xFF3060C0, "i");
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 53, topPos + 72, 7, 52, CyclotronBlockEntity.COOLANT_CAPACITY);
        renderFluid(guiGraphics, menu.getFluid(1), leftPos + 134, topPos + 90, 7, 34, CyclotronBlockEntity.ANTIMATTER_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(80, 72, 7, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        } else if (isHoveringArea(53, 72, 7, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), CyclotronBlockEntity.COOLANT_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(134, 90, 7, 34, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(1), CyclotronBlockEntity.ANTIMATTER_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(21, 75, 8, 8, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guiacceptupgrades2"), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(97, 107, 18, 18, mouseX, mouseY)) {
            playButtonClick();
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, CyclotronMenu.BUTTON_TOGGLE);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
