package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.RTGFurnaceMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class RTGFurnaceScreen extends AbstractMachineScreen<RTGFurnaceMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/rtgfurnace.png");

    public RTGFurnaceScreen(RTGFurnaceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (menu.getHeat() > 0) {
            blitTexture(guiGraphics, 55, 35, 176, 0, 18, 16);
        }
        blitTexture(guiGraphics, 79, 34, 176, 16, menu.getProgressScaled(24), 17);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(55, 35, 18, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format("%,d TU/t", menu.getHeat())), mouseX, mouseY);
        }
    }
}
