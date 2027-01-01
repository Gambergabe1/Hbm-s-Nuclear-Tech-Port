package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.CrystallizerBlockEntity;
import com.hbm.menu.CrystallizerMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CrystallizerScreen extends AbstractPoweredMachineScreen<CrystallizerMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_crystallizer_alt.png");

    public CrystallizerScreen(CrystallizerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 204, 152, 18, 52);
    }

    @Override
    protected int powerBarV() {
        return 12;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        blitHorizontalBar(guiGraphics, 80, 47, 176, 0, 28, 12, menu.getProgressScaled(28));
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 35, topPos + 18, 16, 70, CrystallizerBlockEntity.TANK_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHoveringArea(35, 18, 16, 70, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), CrystallizerBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        }
    }
}
