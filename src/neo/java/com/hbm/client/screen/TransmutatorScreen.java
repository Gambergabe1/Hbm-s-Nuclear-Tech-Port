package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.TransmutatorMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class TransmutatorScreen extends AbstractPoweredMachineScreen<TransmutatorMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_transmutator.png");

    public TransmutatorScreen(TransmutatorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 222, 8, 18, 88);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        blitHorizontalBar(guiGraphics, 64, 55, 176, 88, 66, 66, menu.getProgressScaled(66));
    }
}
