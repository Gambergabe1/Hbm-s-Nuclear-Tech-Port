package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.TurbofanBlockEntity;
import com.hbm.menu.TurbofanMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class TurbofanScreen extends AbstractMachineScreen<TurbofanMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/generators/gui_turbofan.png");
    private static final int LABEL_COLOR = 0x404040;

    public TurbofanScreen(TurbofanMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 203);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitVerticalBar(guiGraphics, 143, 17, 192, 0, 16, 52, (int) ((long) menu.getPower() * 52 / menu.getMaxPower()));
        if (menu.getAfterburner() > 0) {
            blitTexture(guiGraphics, 98, 44, 176, (menu.getAfterburner() - 1) * 16, 16, 16);
        }
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 35, topPos + 17, 34, 52, TurbofanBlockEntity.CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(35, 17, 34, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), TurbofanBlockEntity.CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(143, 17, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        }
    }

    /** The title belongs to the left panel. */
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, 43 - font.width(title) / 2, 6, LABEL_COLOR, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
    }
}
