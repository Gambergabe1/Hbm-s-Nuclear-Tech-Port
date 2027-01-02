package com.hbm.client.screen.darkfusion;

import com.hbm.blockentity.darkfusion.DarkFusionReceiverBlockEntity;
import com.hbm.menu.darkfusion.DarkFusionReceiverMenu;
import com.hbm.util.ShortNumber;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DarkFusionReceiverScreen extends AbstractDarkFusionScreen<DarkFusionReceiverMenu> {
    private static final int NUMBER_COLOR = 0x4EB3DB;
    private static final int TICKS_PER_SECOND = 20;

    public DarkFusionReceiverScreen(DarkFusionReceiverMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, "receiver", 166);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        double energy = (double) menu.getSparks() * DarkFusionReceiverBlockEntity.ENERGY_PER_SPARK * TICKS_PER_SECOND;
        drawLine(guiGraphics, "gui.hbm.dfc.input", ShortNumber.format(menu.getSparks()) + "SPK", 22);
        drawLine(guiGraphics, "gui.hbm.dfc.output", ShortNumber.format(energy) + "HE/s", 58);
    }

    private void drawLine(GuiGraphics guiGraphics, String label, String number, int y) {
        guiGraphics.drawString(font, Component.translatable(label), 51, y, LABEL_COLOR, false);
        guiGraphics.drawString(font, number, 161 - font.width(number), y, NUMBER_COLOR, false);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 17, topPos + 16, 16, 52, DarkFusionReceiverBlockEntity.TANK_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(17, 16, 16, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), DarkFusionReceiverBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        }
    }
}
