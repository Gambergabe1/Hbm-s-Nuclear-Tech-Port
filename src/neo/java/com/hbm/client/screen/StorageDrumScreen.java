package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.StorageDrumBlockEntity;
import com.hbm.menu.StorageDrumMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class StorageDrumScreen extends AbstractMachineScreen<StorageDrumMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_drum.png");

    public StorageDrumScreen(StorageDrumMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 237);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitVerticalBar(guiGraphics, 17, 24, 176, 0, 7, 106, menu.getFluid(0).getAmount() * 106 / StorageDrumBlockEntity.TANK_CAPACITY);
        blitVerticalBar(guiGraphics, 152, 24, 183, 0, 7, 106, menu.getFluid(1).getAmount() * 106 / StorageDrumBlockEntity.TANK_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(16, 23, 9, 108, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), StorageDrumBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(151, 23, 9, 108, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(1), StorageDrumBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        }
    }
}
