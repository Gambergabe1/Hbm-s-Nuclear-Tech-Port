package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.AbstractEngineBlockEntity;
import com.hbm.blockentity.RadialEngineBlockEntity;
import com.hbm.menu.RadialEngineMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class RadialEngineScreen extends AbstractMachineScreen<RadialEngineMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_selenium.png");

    public RadialEngineScreen(RadialEngineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 222);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitTexture(guiGraphics, 8, 108, 0, 222, (int) ((long) menu.getPower() * 160 / menu.getMaxPower()), 16);
        if (menu.isRunning()) {
            blitTexture(guiGraphics, 115, 71, 192, 0, 18, 18);
        }
        if (menu.getPistons() > 0) {
            blitTexture(guiGraphics, 26, 81, 176, 36 + 16 * menu.getPistons(), 16, 16);
        }
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 116, topPos + 18, 16, 52, AbstractEngineBlockEntity.TANK_CAPACITY);
        drawInfoTab(guiGraphics, -16, 52, 16, 0xFF3366CC, "i");
        if (menu.getPistons() < RadialEngineBlockEntity.MIN_PISTONS) {
            drawInfoTab(guiGraphics, -16, 68, 16, 0xFFCC3333, "!");
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(116, 18, 16, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), AbstractEngineBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(8, 108, 160, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format("%,d / %,d HE", menu.getPower(), menu.getMaxPower())), mouseX, mouseY);
        } else if (isHoveringArea(-16, 52, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guimachineselenium1"), mouseX, mouseY);
        } else if (menu.getPistons() < RadialEngineBlockEntity.MIN_PISTONS && isHoveringArea(-16, 68, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guimachineselenium2"), mouseX, mouseY);
        }
    }
}
