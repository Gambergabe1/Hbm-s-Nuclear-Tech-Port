package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.GasFlareBlockEntity;
import com.hbm.menu.GasFlareMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class GasFlareScreen extends AbstractPoweredMachineScreen<GasFlareMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/generators/gui_flare_stack.png");

    public GasFlareScreen(GasFlareMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 203, 143, 17, 52);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        if (menu.has(GasFlareBlockEntity.OPTION_OPEN)) {
            blitTexture(guiGraphics, 79, 15, 176, 0, 35, 10);
        }
        if (menu.has(GasFlareBlockEntity.OPTION_IGNITED)) {
            blitTexture(guiGraphics, 79, 49, 176, 10, 35, 14);
        }
        if (menu.has(GasFlareBlockEntity.OPTION_BURNING)) {
            blitTexture(guiGraphics, 88, 29, 176, 24, 18, 18);
        }
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 35, topPos + 17, 16, 52, GasFlareBlockEntity.TANK_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHoveringArea(35, 17, 16, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), GasFlareBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        }
        if (isHoveringArea(79, 15, 35, 10, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("flare.valve"), mouseX, mouseY);
        }
        if (isHoveringArea(79, 49, 35, 14, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("flare.ignition"), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int option = isClickWithinArea(79, 15, 35, 10, mouseX, mouseY) ? GasFlareBlockEntity.OPTION_OPEN
            : isClickWithinArea(79, 49, 35, 14, mouseX, mouseY) ? GasFlareBlockEntity.OPTION_IGNITED
            : 0;
        if (option == 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        playButtonClick();
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, option);
        return true;
    }

    @Override
    protected int powerBarV() {
        return 42;
    }

    /** The texture leaves no room for the machine's name. */
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }
}
