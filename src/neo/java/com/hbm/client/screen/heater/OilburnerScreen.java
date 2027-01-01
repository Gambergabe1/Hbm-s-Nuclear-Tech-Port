package com.hbm.client.screen.heater;

import java.util.List;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.heater.OilburnerBlockEntity;
import com.hbm.client.screen.AbstractMachineScreen;
import com.hbm.menu.heater.OilburnerMenu;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class OilburnerScreen extends AbstractMachineScreen<OilburnerMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/machine/gui_oilburner.png");

    public OilburnerScreen(OilburnerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 203);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // The place of the fluid identifier, which this version has no use for: the tank takes any fuel.
        guiGraphics.fill(leftPos + 43, topPos + 70, leftPos + 61, topPos + 88, 0xFF676767);
        blitVerticalBar(guiGraphics, 116, 17, 194, 0, 16, 52, (int) Math.min(52, (long) menu.getHeat() * 52 / OilburnerBlockEntity.MAX_HEAT));
        if (menu.isOn()) {
            blitTexture(guiGraphics, 70, 54, 210, 0, 35, 14);
            if (menu.isActive()) {
                blitTexture(guiGraphics, 79, 34, 176, 0, 18, 18);
            }
        }
        renderFluid(guiGraphics, menu.getFluid(), leftPos + 44, topPos + 17, 16, 52, OilburnerBlockEntity.TANK_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int energy = HbmDataMaps.flareFuel(menu.getFluid());
        if (isHoveringArea(116, 17, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format("%,d / %,d TU", Math.min(menu.getHeat(), OilburnerBlockEntity.MAX_HEAT), OilburnerBlockEntity.MAX_HEAT)), mouseX, mouseY);
        } else if (energy > 0 && isHoveringArea(79, 34, 18, 18, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, List.of(
                Component.literal(menu.getSetting() + " mB/t"),
                Component.literal(String.format("%,d TU/t", energy * menu.getSetting()))
            ), mouseX, mouseY);
        } else if (isHoveringArea(44, 17, 16, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(), OilburnerBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(70, 54, 35, 14, mouseX, mouseY)) {
            playButtonClick();
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, OilburnerMenu.BUTTON_TOGGLE);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
