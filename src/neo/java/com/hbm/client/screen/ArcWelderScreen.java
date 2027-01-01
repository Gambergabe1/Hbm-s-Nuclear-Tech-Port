package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.ArcWelderBlockEntity;
import com.hbm.menu.ArcWelderMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class ArcWelderScreen extends AbstractPoweredMachineScreen<ArcWelderMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_arc_welder.png");

    public ArcWelderScreen(ArcWelderMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 204, 152, 18, 52);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        blitHorizontalBar(guiGraphics, 72, 37, 192, 0, 33, 14, menu.getProgressScaled(33));
        if (menu.getPower() > 0) {
            blitTexture(guiGraphics, 156, 4, 176, 52, 9, 12);
        }
        renderHorizontalFluid(guiGraphics, menu.getFluid(0), 17, 63, 52, 16, ArcWelderBlockEntity.TANK_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHoveringArea(17, 63, 52, 16, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), ArcWelderBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        }
    }

    /** The name makes room for the power symbol. */
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, (imageWidth - font.width(title)) / 2 - 18, 6, 4210752, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }
}
