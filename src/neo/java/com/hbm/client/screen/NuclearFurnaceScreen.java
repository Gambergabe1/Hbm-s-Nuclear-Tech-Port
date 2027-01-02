package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.NuclearFurnaceMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class NuclearFurnaceScreen extends AbstractMachineScreen<NuclearFurnaceMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_nuke_furnace.png");

    public NuclearFurnaceScreen(NuclearFurnaceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (menu.getOperations() > 0) {
            blitTexture(guiGraphics, 55, 35, 176, 0, 18, 16);
        }
        blitTexture(guiGraphics, 80, 34, 176, 16, menu.getProgressScaled(24), 17);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(55, 34, 18, 18, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.hbm.nuke_furnace.operations", menu.getOperations()), mouseX, mouseY);
        }
    }
}
