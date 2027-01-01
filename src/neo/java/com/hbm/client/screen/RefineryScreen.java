package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.AbstractRefineryBlockEntity;
import com.hbm.menu.RefineryMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** For the refinery and the machines that are built like it. */
public final class RefineryScreen extends AbstractPoweredMachineScreen<RefineryMenu> {
    private static final int TANK_Y = 18;
    private static final int TANK_HEIGHT = 52;

    private final RefineryMenu.Kind kind;
    private final int inputX;
    private final int inputWidth;

    public RefineryScreen(RefineryMenu menu, Inventory playerInventory, Component title) {
        super(
            menu, playerInventory, title,
            ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, switch (menu.getKind()) {
                case REFINERY -> "textures/gui/gui_refinery.png";
                case VACUUM_DISTILLERY -> "textures/gui/processing/gui_vacuum_distill.png";
                case CATALYTIC_REFORMER -> "textures/gui/processing/gui_catalytic_reformer.png";
                case HYDROTREATER -> "textures/gui/processing/gui_hydrotreater.png";
            }),
            menu.getKind() == RefineryMenu.Kind.REFINERY ? 222 : 238, menu.getKind().batteryX, TANK_Y, TANK_HEIGHT
        );
        kind = menu.getKind();
        // The refinery's own tank is twice as wide as its column of slots.
        inputX = kind == RefineryMenu.Kind.REFINERY ? 26 : kind.inputX;
        inputWidth = kind == RefineryMenu.Kind.REFINERY ? 34 : 16;
    }

    private int tankX(int tank) {
        return tank < kind.inputs ? inputX + 18 * tank : kind.outputX + 18 * (tank - kind.inputs);
    }

    private int tankWidth(int tank) {
        return tank < kind.inputs ? inputWidth : 16;
    }

    private int capacity(int tank) {
        return tank < kind.inputs ? AbstractRefineryBlockEntity.INPUT_CAPACITY : AbstractRefineryBlockEntity.OUTPUT_CAPACITY;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        for (int tank = 0; tank < kind.inputs + kind.outputs; tank++) {
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + tankX(tank), topPos + TANK_Y, tankWidth(tank), TANK_HEIGHT, capacity(tank));
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        for (int tank = 0; tank < kind.inputs + kind.outputs; tank++) {
            if (isHoveringArea(tankX(tank), TANK_Y, tankWidth(tank), TANK_HEIGHT, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), capacity(tank), mouseX, mouseY);
            }
        }
    }

    /** All but the refinery have their name on a dark frame. */
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (kind == RefineryMenu.Kind.REFINERY) {
            super.renderLabels(guiGraphics, mouseX, mouseY);
            return;
        }
        guiGraphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 5, 0xFFFFFF, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }
}
