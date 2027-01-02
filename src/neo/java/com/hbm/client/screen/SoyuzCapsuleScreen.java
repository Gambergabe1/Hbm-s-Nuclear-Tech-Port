package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.SoyuzCapsuleMenu;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class SoyuzCapsuleScreen extends AbstractMachineScreen<SoyuzCapsuleMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_soyuz_capsule.png");

    public SoyuzCapsuleScreen(SoyuzCapsuleMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 168);
    }
}
