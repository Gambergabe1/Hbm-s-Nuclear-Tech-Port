package com.hbm.client.screen.heater;

import java.util.List;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.heater.FireboxBlockEntity;
import com.hbm.client.screen.AbstractMachineScreen;
import com.hbm.menu.heater.FireboxMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** For the firebox and the heating oven. */
public final class FireboxScreen extends AbstractMachineScreen<FireboxMenu> {
    private final int titleColor;

    private FireboxScreen(FireboxMenu menu, Inventory playerInventory, Component title, String texture, int titleColor) {
        super(menu, playerInventory, title, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/machine/" + texture + ".png"), 176, 168);
        this.titleColor = titleColor;
    }

    public static FireboxScreen firebox(FireboxMenu menu, Inventory playerInventory, Component title) {
        return new FireboxScreen(menu, playerInventory, title, "gui_firebox", 0x404040);
    }

    public static FireboxScreen oven(FireboxMenu menu, Inventory playerInventory, Component title) {
        return new FireboxScreen(menu, playerInventory, title, "gui_heating_oven", 0xFFFFFF);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 6, titleColor, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int maxHeat = Math.max(1, menu.value(FireboxBlockEntity.VALUE_MAX_HEAT));
        blitHorizontalBar(guiGraphics, 81, 28, 176, 0, 69, 5, (int) ((long) menu.getHeat() * 69 / maxHeat));
        int burnTime = menu.value(FireboxBlockEntity.VALUE_BURN_TIME);
        blitHorizontalBar(guiGraphics, 81, 37, 176, 5, 70, 5, (int) ((long) burnTime * 70 / Math.max(1, menu.value(FireboxBlockEntity.VALUE_MAX_BURN_TIME))));
        if (menu.isActive()) {
            blitTexture(guiGraphics, 25, 26, 176, 10, 18, 18);
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(80, 27, 71, 7, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format("%,d / %,d TU", menu.getHeat(), menu.value(FireboxBlockEntity.VALUE_MAX_HEAT))), mouseX, mouseY);
        } else if (isHoveringArea(80, 36, 71, 7, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, List.of(
                Component.literal(menu.getOutput() + " TU/t"),
                Component.literal(menu.value(FireboxBlockEntity.VALUE_BURN_TIME) / 20 + "s")
            ), mouseX, mouseY);
        }
    }
}
