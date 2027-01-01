package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.FrackingTowerBlockEntity;
import com.hbm.menu.FrackingTowerMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class FrackingTowerScreen extends OilDrillScreen<FrackingTowerMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_fracking_tower.png");

    public FrackingTowerScreen(FrackingTowerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 80);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        renderFluid(guiGraphics, menu.getFluid(2), leftPos + 155, topPos + 72, 16, 52, FrackingTowerBlockEntity.SOLUTION_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHoveringArea(155, 72, 16, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(2), FrackingTowerBlockEntity.SOLUTION_CAPACITY, mouseX, mouseY);
        }
    }
}
