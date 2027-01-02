package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.ArcFurnaceMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class ArcFurnaceScreen extends AbstractPoweredMachineScreen<ArcFurnaceMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_arc.png");

    public ArcFurnaceScreen(ArcFurnaceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 166, 8, 17, 34);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        if (menu.isActive()) {
            blitTexture(guiGraphics, 55, 35, 176, 0, 15, 16);
        }
        blitTexture(guiGraphics, 79, 34, 176, 16, menu.getProgressScaled(24), 17);
    }

    @Override
    protected int powerBarV() {
        return 33;
    }
}
