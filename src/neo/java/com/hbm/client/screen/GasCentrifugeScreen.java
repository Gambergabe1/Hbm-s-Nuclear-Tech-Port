package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.GasCentrifugeBlockEntity;
import com.hbm.menu.GasCentrifugeMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class GasCentrifugeScreen extends AbstractPoweredMachineScreen<GasCentrifugeMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/centrifuge_gas.png");

    public GasCentrifugeScreen(GasCentrifugeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 204, 152, 17, 52);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        blitHorizontalBar(guiGraphics, 88, 36, 192, 0, 37, 13, menu.getProgressScaled(37));
        for (int x : new int[] {34, 50}) {
            renderFluid(guiGraphics, menu.getFluid(0), leftPos + x, topPos + 16, 6, 52, GasCentrifugeBlockEntity.TANK_CAPACITY);
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHoveringArea(34, 15, 22, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), GasCentrifugeBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        }
    }

    /** The texture leaves no room for the machine's name. */
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }
}
