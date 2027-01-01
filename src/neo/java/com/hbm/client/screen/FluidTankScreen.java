package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.FluidTankBlockEntity;
import com.hbm.menu.FluidTankMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class FluidTankScreen extends AbstractMachineScreen<FluidTankMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/storage/gui_tank.png");

    public FluidTankScreen(FluidTankMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitTexture(guiGraphics, 151, 34, 176, menu.getOption() * 18, 18, 18);
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 71, topPos + 17, 34, 52, FluidTankBlockEntity.TANK_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(71, 17, 34, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), FluidTankBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        }
        if (isHoveringArea(151, 34, 18, 18, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("hbm.tank.mode" + menu.getOption()), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isClickWithinArea(151, 34, 18, 18, mouseX, mouseY)) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        playButtonClick();
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, FluidTankMenu.BUTTON_MODE);
        return true;
    }
}
