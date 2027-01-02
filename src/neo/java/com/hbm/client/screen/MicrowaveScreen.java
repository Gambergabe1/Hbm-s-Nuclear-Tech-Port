package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.furnace.MicrowaveBlockEntity;
import com.hbm.menu.MicrowaveMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class MicrowaveScreen extends AbstractPoweredMachineScreen<MicrowaveMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_microwave.png");

    public MicrowaveScreen(MicrowaveMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 168, 8, 17, 34);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        blitHorizontalBar(guiGraphics, 104, 34, 192, 0, 22, 16, menu.getProgressScaled(22));
        blitVerticalBar(guiGraphics, 62, 26, 214, 0, 4, 34, menu.getSpeed() * 34 / MicrowaveBlockEntity.MAX_SPEED);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean faster = isClickWithinArea(43, 25, 18, 18, mouseX, mouseY);
        if (!faster && !isClickWithinArea(43, 43, 18, 18, mouseX, mouseY)) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        playButtonClick();
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, faster ? MicrowaveMenu.BUTTON_FASTER : MicrowaveMenu.BUTTON_SLOWER);
        return true;
    }
}
