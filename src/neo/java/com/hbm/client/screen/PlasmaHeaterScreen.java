package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.PlasmaHeaterBlockEntity;
import com.hbm.menu.PlasmaHeaterMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class PlasmaHeaterScreen extends AbstractPoweredMachineScreen<PlasmaHeaterMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/reactors/gui_fusion_heater.png");
    /** The two fuels and the plasma between them. */
    private static final int[] TANK_X = {62, 134, 98};
    private static final int TANK_Y = 17;
    private static final int TANK_HEIGHT = 52;

    public PlasmaHeaterScreen(PlasmaHeaterMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 168, 8, 17, 34);
    }

    private static int capacity(int tank) {
        return tank == 2 ? PlasmaHeaterBlockEntity.PLASMA_CAPACITY : PlasmaHeaterBlockEntity.FUEL_CAPACITY;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        for (int tank = 0; tank < TANK_X.length; tank++) {
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + TANK_X[tank], topPos + TANK_Y, 16, TANK_HEIGHT, capacity(tank));
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        for (int tank = 0; tank < TANK_X.length; tank++) {
            if (isHoveringArea(TANK_X[tank], TANK_Y, 16, TANK_HEIGHT, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), capacity(tank), mouseX, mouseY);
            }
        }
    }
}
