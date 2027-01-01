package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.CentrifugeMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CentrifugeScreen extends AbstractPoweredMachineScreen<CentrifugeMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_centrifuge.png");
    private static final int TUBES = 4;
    private static final int TUBE_HEIGHT = 36;

    public CentrifugeScreen(CentrifugeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 186, 9, 13, 35);
    }

    /** The four tubes fill one after the other. */
    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        int progress = menu.getProgressScaled(TUBES * TUBE_HEIGHT);
        for (int i = 0; i < TUBES; i++) {
            blitVerticalBar(guiGraphics, 65 + i * 20, 14, 176, 35, 12, TUBE_HEIGHT, Math.clamp(progress - i * TUBE_HEIGHT, 0, TUBE_HEIGHT));
        }
    }

    /** The texture leaves no room for the machine's name. */
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }
}
