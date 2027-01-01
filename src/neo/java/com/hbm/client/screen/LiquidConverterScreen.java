package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.AbstractLiquidConverterBlockEntity;
import com.hbm.menu.LiquidConverterMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class LiquidConverterScreen extends AbstractPoweredMachineScreen<LiquidConverterMenu> {
    private static final int TANK_Y = 36;
    private static final int TANK_HEIGHT = 52;

    private final int tankX;

    public LiquidConverterScreen(LiquidConverterMenu menu, Inventory playerInventory, Component title) {
        super(
            menu, playerInventory, title,
            ResourceLocation.fromNamespaceAndPath(
                HbmNuclearTech.MODID,
                "textures/gui/processing/gui_" + (menu.getKind() == LiquidConverterMenu.Kind.LIQUEFACTOR ? "liquefactor" : "solidifier") + ".png"
            ),
            204, 134, 18, 52
        );
        tankX = menu.getKind() == LiquidConverterMenu.Kind.LIQUEFACTOR ? 71 : 35;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        blitHorizontalBar(guiGraphics, 42, 17, 192, 0, 42, 35, menu.getProgressScaled(42));
        if (menu.getPower() > 0) {
            blitTexture(guiGraphics, 138, 4, 176, 52, 9, 12);
        }
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + tankX, topPos + TANK_Y, 16, TANK_HEIGHT, AbstractLiquidConverterBlockEntity.TANK_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHoveringArea(tankX, TANK_Y, 16, TANK_HEIGHT, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), AbstractLiquidConverterBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        }
    }

    /** The name has to leave room for the light above the power bar. */
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, 70 - font.width(title) / 2, 6, 0xC7C1A3, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }
}
