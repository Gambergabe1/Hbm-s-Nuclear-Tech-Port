package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.item.SirenTrackItem;
import com.hbm.menu.SirenMenu;
import com.hbm.siren.SirenTrack;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class SirenScreen extends AbstractMachineScreen<SirenMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_siren.png");

    public SirenScreen(SirenMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        SirenTrack track = SirenTrackItem.getTrack(menu.cassette());
        if (track != null) {
            int color = track.color().getValue();
            guiGraphics.drawString(font, track.name(), 46, 28, color, false);
            guiGraphics.drawString(font, track.typeText(), 46, 40, color, false);
            guiGraphics.drawString(font, track.rangeText(), 46, 52, color, false);
        }
    }
}
