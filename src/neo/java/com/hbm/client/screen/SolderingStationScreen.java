package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.SolderingStationBlockEntity;
import com.hbm.menu.SolderingStationMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public final class SolderingStationScreen extends AbstractPoweredMachineScreen<SolderingStationMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_soldering_station.png");

    public SolderingStationScreen(SolderingStationMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 204, 152, 18, 52);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        blitHorizontalBar(guiGraphics, 72, 28, 192, 0, 33, 14, menu.getProgressScaled(33));
        if (menu.getPower() > 0) {
            blitTexture(guiGraphics, 156, 4, 176, 52, 9, 12);
        }
        if (menu.getOption() != 0) {
            blitTexture(guiGraphics, 74, 66, 192, 14, 10, 10);
        }
        renderHorizontalFluid(guiGraphics, menu.getFluid(0), 17, 63, 52, 16, SolderingStationBlockEntity.TANK_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHoveringArea(17, 63, 52, 16, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), SolderingStationBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(74, 66, 10, 10, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, List.of(
                CommonComponents.optionStatus(Component.translatable("info.hbm.soldering.fluid_only"), menu.getOption() != 0),
                Component.translatable("info.hbm.soldering.fluid_only.desc")
            ), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(74, 66, 10, 10, mouseX, mouseY)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, SolderingStationMenu.BUTTON_FLUID_RECIPES_ONLY);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** The name makes room for the power symbol. */
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, (imageWidth - font.width(title)) / 2 - 18, 6, 4210752, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }
}
