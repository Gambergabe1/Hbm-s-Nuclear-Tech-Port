package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.AbstractOilDrillBlockEntity;
import com.hbm.menu.OilDrillMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class OilDrillScreen<T extends OilDrillMenu> extends AbstractPoweredMachineScreen<T> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_well_large.png");

    private final int gasLightY;

    public OilDrillScreen(T menu, Inventory playerInventory, Component title) {
        this(menu, playerInventory, title, TEXTURE, 89);
    }

    protected OilDrillScreen(T menu, Inventory playerInventory, Component title, ResourceLocation texture, int gasLightY) {
        super(menu, playerInventory, title, texture, 222, 8, 18, 52);
        this.gasLightY = gasLightY;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        switch (menu.getStatus()) {
            case 1 -> blitTexture(guiGraphics, 43, 17, 194, 52, 18, 18);
            case 2 -> blitTexture(guiGraphics, 43, 17, 176, 52, 18, 18);
            default -> {
            }
        }
        if (menu.getGasStatus() > 0) {
            blitTexture(guiGraphics, 43, gasLightY, 194 + 18 * menu.getGasStatus(), 52, 18, 18);
        }
        for (int tank = 0; tank < 2; tank++) {
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + 80, topPos + 18 + 54 * tank, 34, 52, AbstractOilDrillBlockEntity.TANK_CAPACITY);
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        for (int tank = 0; tank < 2; tank++) {
            if (isHoveringArea(80, 18 + 54 * tank, 34, 52, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), AbstractOilDrillBlockEntity.TANK_CAPACITY, mouseX, mouseY);
            }
        }
        if (isHoveringArea(43, 17, 18, 18, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("info.hbm.oil_drill.status" + menu.getStatus()), mouseX, mouseY);
        }
        if (isHoveringArea(43, gasLightY, 18, 18, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("info.hbm.oil_drill.gas" + menu.getGasStatus()), mouseX, mouseY);
        }
    }
}
