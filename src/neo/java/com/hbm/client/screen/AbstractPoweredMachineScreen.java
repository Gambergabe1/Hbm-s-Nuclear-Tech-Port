package com.hbm.client.screen;

import com.hbm.menu.AbstractPoweredMachineMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Shows the charge of a machine as a bar that rises on the texture. */
public abstract class AbstractPoweredMachineScreen<T extends AbstractPoweredMachineMenu> extends AbstractMachineScreen<T> {
    private final int powerX;
    private final int powerY;
    private final int powerHeight;

    protected AbstractPoweredMachineScreen(
        T menu, Inventory playerInventory, Component title, ResourceLocation texture, int height,
        int powerX, int powerY, int powerHeight
    ) {
        super(menu, playerInventory, title, texture, 176, height);
        this.powerX = powerX;
        this.powerY = powerY;
        this.powerHeight = powerHeight;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int filled = (int) Math.min(powerHeight, (long) menu.getPower() * powerHeight / menu.getMaxPower());
        blitVerticalBar(guiGraphics, powerX, powerY, 176, powerBarV(), 16, powerHeight, filled);
    }

    /** Where the full bar is in the texture. */
    protected int powerBarV() {
        return 0;
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(powerX, powerY, 16, powerHeight, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        }
    }
}
