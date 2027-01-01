package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.RefineryBlockEntity;
import com.hbm.menu.RefineryMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class RefineryScreen extends AbstractPoweredMachineScreen<RefineryMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_refinery.png");

    public RefineryScreen(RefineryMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 222, 8, 18, 52);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 26, topPos + 18, 34, 52, RefineryBlockEntity.INPUT_CAPACITY);
        for (int i = 0; i < RefineryBlockEntity.PRODUCTS; i++) {
            renderFluid(guiGraphics, menu.getFluid(1 + i), leftPos + 80 + 18 * i, topPos + 18, 16, 52, RefineryBlockEntity.OUTPUT_CAPACITY);
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHoveringArea(26, 18, 34, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), RefineryBlockEntity.INPUT_CAPACITY, mouseX, mouseY);
        }
        for (int i = 0; i < RefineryBlockEntity.PRODUCTS; i++) {
            if (isHoveringArea(80 + 18 * i, 18, 16, 52, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(1 + i), RefineryBlockEntity.OUTPUT_CAPACITY, mouseX, mouseY);
            }
        }
    }
}
