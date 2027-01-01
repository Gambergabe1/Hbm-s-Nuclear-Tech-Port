package com.hbm.client.screen.heater;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.heater.RadioThermalHeaterBlockEntity;
import com.hbm.client.screen.AbstractMachineScreen;
import com.hbm.menu.heater.RadioThermalHeaterMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class RadioThermalHeaterScreen extends AbstractMachineScreen<RadioThermalHeaterMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/machine/gui_heater_rtg.png");
    /** What fills the left bar, which has a logarithmic scale: the heat of fifteen of the second best pellets. */
    private static final double FULL_OUTPUT = 90_000.0D;

    public RadioThermalHeaterScreen(RadioThermalHeaterMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 176);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int output = menu.getOutput() <= 1 ? 0 : (int) Math.min(52, Math.log(menu.getOutput()) * 52 / Math.log(FULL_OUTPUT));
        blitVerticalBar(guiGraphics, 134, 22, 176, 0, 16, 52, output);
        blitVerticalBar(guiGraphics, 152, 22, 192, 0, 16, 52, (int) ((long) menu.getHeat() * 52 / RadioThermalHeaterBlockEntity.MAX_HEAT));
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(152, 21, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format("%,d / %,d TU", menu.getHeat(), RadioThermalHeaterBlockEntity.MAX_HEAT)), mouseX, mouseY);
        } else if (isHoveringArea(134, 21, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format("%,d TU/t", menu.getOutput())), mouseX, mouseY);
        }
    }
}
