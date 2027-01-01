package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.BlastFurnaceMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class BlastFurnaceScreen extends AbstractMachineScreen<BlastFurnaceMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/guidifurnace.png");

    public BlastFurnaceScreen(BlastFurnaceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int fuel = menu.getFuelScaled(52);
        blitTexture(guiGraphics, 44, 70 - fuel, 201, 53 - fuel, 16, fuel);
        if (menu.isActive()) {
            blitTexture(guiGraphics, 101, 35, 176, 14, menu.getProgressScaled(24) + 1, 17);
            blitTexture(guiGraphics, 63, 37, 176, 0, 14, 14);
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(43, 17, 18, 54, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getFuelScaled(100) + "%"), mouseX, mouseY);
        }
    }
}
