package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.furnace.SteelFurnaceBlockEntity;
import com.hbm.menu.SteelFurnaceMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class SteelFurnaceScreen extends AbstractMachineScreen<SteelFurnaceMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_furnace_steel.png");

    public SteelFurnaceScreen(SteelFurnaceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int heat = menu.getHeat() * 48 / SteelFurnaceBlockEntity.MAX_HEAT;
        blitVerticalBar(guiGraphics, 152, 19, 176, 28, 7, 48, heat);
        for (int lane = 0; lane < SteelFurnaceBlockEntity.LANES; lane++) {
            int y = 18 * lane;
            blitHorizontalBar(guiGraphics, 54, 18 + y, 176, 18, 69, 5, menu.getLaneProgress(lane) * 69 / 100);
            blitHorizontalBar(guiGraphics, 54, 27 + y, 176, 23, 69, 5, menu.getLaneBonus(lane) * 69 / 100);
            if (menu.getLaneProgress(lane) > 0) {
                blitTexture(guiGraphics, 16, 16 + y, 176, 0, 18, 18);
            }
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(151, 18, 9, 50, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format("%,d / %,d TU", menu.getHeat(), SteelFurnaceBlockEntity.MAX_HEAT)), mouseX, mouseY);
        }
        for (int lane = 0; lane < SteelFurnaceBlockEntity.LANES; lane++) {
            if (isHoveringArea(53, 17 + 18 * lane, 70, 7, mouseX, mouseY)) {
                guiGraphics.renderTooltip(font, Component.literal(menu.getLaneProgress(lane) + "%"), mouseX, mouseY);
            } else if (isHoveringArea(53, 26 + 18 * lane, 70, 7, mouseX, mouseY)) {
                guiGraphics.renderTooltip(font, Component.translatable("gui.hbm.furnace_steel.bonus", menu.getLaneBonus(lane)), mouseX, mouseY);
            }
        }
    }
}
