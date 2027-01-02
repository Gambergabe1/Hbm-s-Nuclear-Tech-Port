package com.hbm.client.screen.darkfusion;

import com.hbm.blockentity.darkfusion.DarkFusionInjectorBlockEntity;
import com.hbm.menu.darkfusion.DarkFusionInjectorMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DarkFusionInjectorScreen extends AbstractDarkFusionScreen<DarkFusionInjectorMenu> {
    private static final int[] TANKS_X = {35, 125};
    private static final int TANK_Y = 16;

    public DarkFusionInjectorScreen(DarkFusionInjectorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, "injector", 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        for (int tank = 0; tank < TANKS_X.length; tank++) {
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + TANKS_X[tank], topPos + TANK_Y, 16, 52, DarkFusionInjectorBlockEntity.TANK_CAPACITY);
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (int tank = 0; tank < TANKS_X.length; tank++) {
            if (isHoveringArea(TANKS_X[tank], TANK_Y, 16, 52, mouseX, mouseY)) {
                renderFuelTooltip(guiGraphics, tank, DarkFusionInjectorBlockEntity.TANK_CAPACITY, mouseX, mouseY);
            }
        }
    }
}
