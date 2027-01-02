package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.BreederMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class BreederScreen extends AbstractMachineScreen<BreederMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_breeder.png");

    public BreederScreen(BreederMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (menu.getOperations() > 0) {
            blitTexture(guiGraphics, 55, 35, 176, 0, 18, 16);
        }
        blitHorizontalBar(guiGraphics, 80, 34, 176, 16, 23, 16, menu.getProgressScaled(23));
        blitVerticalBar(guiGraphics, 48, 35, 194, 0, 4, 16, Math.min(16, (menu.getHeat() + 3) / 4));
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(47, 34, 6, 18, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("info.hbm.breeder.heat", menu.getHeat()), mouseX, mouseY);
        } else if (isHoveringArea(55, 34, 18, 18, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("info.hbm.breeder.operations", menu.getOperations()), mouseX, mouseY);
        }
    }
}
