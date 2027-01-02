package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.LaunchPadMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class LaunchPadScreen extends AbstractMachineScreen<LaunchPadMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_launch_pad.png");
    private static final int POWER_WIDTH = 160;

    public LaunchPadScreen(LaunchPadMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitHorizontalBar(guiGraphics, 8, 53, 8, 166, POWER_WIDTH, 16, (int) ((long) menu.getPower() * POWER_WIDTH / menu.getMaxPower()));
        drawInfoTab(guiGraphics, -16, 36, 16, 0xFF3366CC, "i");
        drawInfoTab(guiGraphics, -16, 52, 16, 0xFF3366CC, "i");
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(8, 53, POWER_WIDTH, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        } else if (isHoveringArea(-16, 36, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guimachlaunchpadt11"), mouseX, mouseY);
        } else if (isHoveringArea(-16, 52, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guimachlaunchpadt12"), mouseX, mouseY);
        }
    }
}
