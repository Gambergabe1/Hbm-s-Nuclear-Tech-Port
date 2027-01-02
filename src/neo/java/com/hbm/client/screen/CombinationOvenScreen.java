package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.CombinationOvenBlockEntity;
import com.hbm.menu.CombinationOvenMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CombinationOvenScreen extends AbstractMachineScreen<CombinationOvenMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_furnace_combination.png");

    public CombinationOvenScreen(CombinationOvenMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 186);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitHorizontalBar(guiGraphics, 45, 37, 176, 0, 38, 5, menu.getProgress() * 38 / CombinationOvenBlockEntity.HEAT_PER_ITEM);
        blitHorizontalBar(guiGraphics, 45, 46, 176, 5, 37, 5, menu.getHeat() * 37 / CombinationOvenBlockEntity.MAX_HEAT);
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 118, topPos + 18, 16, 52, CombinationOvenBlockEntity.CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(118, 18, 16, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), CombinationOvenBlockEntity.CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(44, 36, 39, 7, mouseX, mouseY)) {
            renderHeatTooltip(guiGraphics, menu.getProgress(), CombinationOvenBlockEntity.HEAT_PER_ITEM, mouseX, mouseY);
        } else if (isHoveringArea(44, 45, 39, 7, mouseX, mouseY)) {
            renderHeatTooltip(guiGraphics, menu.getHeat(), CombinationOvenBlockEntity.MAX_HEAT, mouseX, mouseY);
        }
    }

    private void renderHeatTooltip(GuiGraphics guiGraphics, int heat, int max, int mouseX, int mouseY) {
        guiGraphics.renderTooltip(font, Component.literal(String.format("%,d / %,d TU", heat, max)), mouseX, mouseY);
    }
}
