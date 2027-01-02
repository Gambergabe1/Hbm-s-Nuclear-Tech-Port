package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.WasteDrumMenu;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class WasteDrumScreen extends AbstractMachineScreen<WasteDrumMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_waste_drum.png");

    public WasteDrumScreen(WasteDrumMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 194);
    }
}
