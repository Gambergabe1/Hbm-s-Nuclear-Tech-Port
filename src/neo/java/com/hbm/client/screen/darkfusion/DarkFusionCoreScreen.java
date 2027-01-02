package com.hbm.client.screen.darkfusion;

import com.hbm.blockentity.darkfusion.DarkFusionCoreBlockEntity;
import com.hbm.darkfusion.DarkFusionCore;
import com.hbm.menu.darkfusion.DarkFusionCoreMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DarkFusionCoreScreen extends AbstractDarkFusionScreen<DarkFusionCoreMenu> {
    private static final int[] TANKS_X = {8, 152};
    private static final int TANK_Y = 7;
    private static final int TANK_HEIGHT = 78;
    private static final int BAR_WIDTH = 70;
    /** Both bars share a scale, so that they can be compared. */
    private static final int MIN_SCALE = 100;

    public DarkFusionCoreScreen(DarkFusionCoreMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, "core", 204);
    }

    /** The machine fills the upper part, so its name does not fit. */
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        for (int tank = 0; tank < TANKS_X.length; tank++) {
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + TANKS_X[tank], topPos + TANK_Y, 16, TANK_HEIGHT, DarkFusionCoreBlockEntity.TANK_CAPACITY);
        }
        long full = Math.max(MIN_SCALE, Math.max(menu.getHeat(), menu.getField()));
        blitHorizontalBar(guiGraphics, 53, 98, 0, 204, BAR_WIDTH, 4, (int) (menu.getHeat() * (long) BAR_WIDTH / full));
        blitHorizontalBar(guiGraphics, 53, 102, 0, 208, BAR_WIDTH, 4, (int) (menu.getField() * (long) BAR_WIDTH / full));
        if (menu.getColor() != 0 && DarkFusionCore.of(menu.getSlot(DarkFusionCoreBlockEntity.SLOT_CORE).getItem()) != null) {
            blitTexture(guiGraphics, 70, 29, 220, 0, 36, 36);
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (int tank = 0; tank < TANKS_X.length; tank++) {
            if (isHoveringArea(TANKS_X[tank], TANK_Y, 16, TANK_HEIGHT, mouseX, mouseY)) {
                renderFuelTooltip(guiGraphics, tank, DarkFusionCoreBlockEntity.TANK_CAPACITY, mouseX, mouseY);
            }
        }
        if (isHoveringArea(53, 98, BAR_WIDTH, 4, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.hbm.dfc.heat", menu.getHeat()), mouseX, mouseY);
        } else if (isHoveringArea(53, 102, BAR_WIDTH, 4, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.hbm.dfc.field", menu.getField()), mouseX, mouseY);
        }
    }
}
