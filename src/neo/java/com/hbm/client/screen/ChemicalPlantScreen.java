package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.ChemicalPlantBlockEntity;
import com.hbm.menu.ChemicalPlantMenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class ChemicalPlantScreen extends AbstractPoweredMachineScreen<ChemicalPlantMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_chemplant.png");
    private static final int[] TANK_X = {8, 26, 134, 152};
    private static final int TANK_Y = 18;
    private static final int TANK_HEIGHT = 34;

    public ChemicalPlantScreen(ChemicalPlantMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 222, 44, 18, 52);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        blitHorizontalBar(guiGraphics, 43, 89, 0, 222, 90, 18, menu.getProgressScaled(90));
        for (int i = 0; i < TANK_X.length; i++) {
            renderFluid(guiGraphics, menu.getFluid(i), leftPos + TANK_X[i], topPos + TANK_Y, 16, TANK_HEIGHT, ChemicalPlantBlockEntity.TANK_CAPACITY);
        }
        drawInfoTab(guiGraphics, 105, 40, 8, 0xFF3366CC, "i");
        if (!menu.hasTemplate()) {
            drawInfoTab(guiGraphics, -16, 36, 16, 0xFFCC2222, "!");
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        for (int i = 0; i < TANK_X.length; i++) {
            if (isHoveringArea(TANK_X[i], TANK_Y, 16, TANK_HEIGHT, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(i), ChemicalPlantBlockEntity.TANK_CAPACITY, mouseX, mouseY);
            }
        }
        if (isHoveringArea(105, 40, 8, 8, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guiacceptupgrades1"), mouseX, mouseY);
        } else if (!menu.hasTemplate() && isHoveringArea(-16, 36, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("desc.hbm.chemplant_no_template").withStyle(ChatFormatting.RED), mouseX, mouseY);
        }
    }
}
