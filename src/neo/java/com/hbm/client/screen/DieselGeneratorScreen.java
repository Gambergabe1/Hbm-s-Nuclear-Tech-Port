package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.AbstractEngineBlockEntity;
import com.hbm.menu.DieselGeneratorMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class DieselGeneratorScreen extends AbstractMachineScreen<DieselGeneratorMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/guidiesel.png");

    public DieselGeneratorScreen(DieselGeneratorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitVerticalBar(guiGraphics, 152, 17, 176, 0, 16, 52, (int) ((long) menu.getPower() * 52 / menu.getMaxPower()));
        if (menu.isRunning()) {
            blitTexture(guiGraphics, 115, 34, 208, 0, 18, 18);
        }
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 80, topPos + 17, 16, 52, AbstractEngineBlockEntity.TANK_CAPACITY);
        drawInfoTab(guiGraphics, -16, 52, 16, 0xFF3366CC, "i");
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(80, 17, 16, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), AbstractEngineBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(152, 17, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format("%,d / %,d HE", menu.getPower(), menu.getMaxPower())), mouseX, mouseY);
        } else if (isHoveringArea(-16, 52, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guimachinediesel1"), mouseX, mouseY);
        }
    }
}
