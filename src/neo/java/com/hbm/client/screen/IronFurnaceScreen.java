package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.IronFurnaceMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class IronFurnaceScreen extends AbstractMachineScreen<IronFurnaceMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_furnace_iron.png");

    public IronFurnaceScreen(IronFurnaceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitHorizontalBar(guiGraphics, 53, 36, 176, 18, 70, 5, menu.getProgressScaled(70));
        blitHorizontalBar(guiGraphics, 53, 45, 176, 23, 70, 5, menu.getBurnScaled(70));
        if (menu.isActive()) {
            blitTexture(guiGraphics, 70, 16, 176, 0, 18, 18);
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(52, 35, 71, 7, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getProgressScaled(100) + "%"), mouseX, mouseY);
        } else if (isHoveringArea(52, 44, 71, 7, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getBurnSeconds() + "s"), mouseX, mouseY);
        }
    }
}
