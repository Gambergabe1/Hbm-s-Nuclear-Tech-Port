package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.RTGBlockEntity;
import com.hbm.menu.RTGMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public final class RTGScreen extends AbstractMachineScreen<RTGMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_rtg.png");

    public RTGScreen(RTGMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 176);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitVerticalBar(guiGraphics, 134, 22, 176, 0, 16, 52, menu.getHeat() * 52 / RTGBlockEntity.MAX_HEAT);
        blitVerticalBar(guiGraphics, 152, 22, 192, 0, 16, 52, (int) ((long) menu.getPower() * 52 / menu.getMaxPower()));
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(152, 22, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format("%,d / %,d HE", menu.getPower(), menu.getMaxPower())), mouseX, mouseY);
        } else if (isHoveringArea(134, 22, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, List.of(
                Component.literal(String.format("%,d / %,d TU/t", menu.getHeat(), RTGBlockEntity.MAX_HEAT)),
                Component.literal(String.format("%,d HE/t", menu.getHeat() * RTGBlockEntity.POWER_PER_HEAT))
            ), mouseX, mouseY);
        }
    }
}
