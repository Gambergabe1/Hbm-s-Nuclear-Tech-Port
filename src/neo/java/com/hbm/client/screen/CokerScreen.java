package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.CokerBlockEntity;
import com.hbm.menu.CokerMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CokerScreen extends AbstractMachineScreen<CokerMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_coker.png");

    public CokerScreen(CokerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 204);
    }

    private static int capacity(int tank) {
        return tank == 0 ? CokerBlockEntity.INPUT_CAPACITY : CokerBlockEntity.OUTPUT_CAPACITY;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitHorizontalBar(guiGraphics, 61, 46, 176, 0, 52, 5, menu.getProgress() * 53 / CokerBlockEntity.HEAT_PER_RUN);
        blitHorizontalBar(guiGraphics, 61, 55, 176, 5, 52, 5, menu.getHeat() * 52 / CokerBlockEntity.MAX_HEAT);
        for (int tank = 0; tank < 2; tank++) {
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + 35 + 90 * tank, topPos + 18, 16, 52, capacity(tank));
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (int tank = 0; tank < 2; tank++) {
            if (isHoveringArea(35 + 90 * tank, 18, 16, 52, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), capacity(tank), mouseX, mouseY);
            }
        }
        if (isHoveringArea(60, 45, 54, 7, mouseX, mouseY)) {
            renderHeatTooltip(guiGraphics, menu.getProgress(), CokerBlockEntity.HEAT_PER_RUN, mouseX, mouseY);
        } else if (isHoveringArea(60, 54, 54, 7, mouseX, mouseY)) {
            renderHeatTooltip(guiGraphics, menu.getHeat(), CokerBlockEntity.MAX_HEAT, mouseX, mouseY);
        }
    }

    private void renderHeatTooltip(GuiGraphics guiGraphics, int heat, int max, int mouseX, int mouseY) {
        guiGraphics.renderTooltip(font, Component.literal(String.format("%,d / %,d TU", heat, max)), mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 6, 0xC7C1A3, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }
}
