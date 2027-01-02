package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.RadiationEngineBlockEntity;
import com.hbm.menu.RadiationEngineMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class RadiationEngineScreen extends AbstractMachineScreen<RadiationEngineMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_radgen.png");
    private static final int HIGH_STRENGTH = 1_000;

    public RadiationEngineScreen(RadiationEngineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitVerticalBar(guiGraphics, 143, 17, 16, 166, 16, 52, (int) ((long) menu.getPower() * 52 / menu.getMaxPower()));
        blitVerticalBar(guiGraphics, 35, 17, 0, 166, 16, 52, menu.getFuel() * 52 / RadiationEngineBlockEntity.MAX_FUEL);
        if (menu.getStrength() > 0) {
            blitTexture(guiGraphics, 106, 16, 32, menu.getStrength() > HIGH_STRENGTH ? 184 : 166, 18, 18);
        }
        int needle = menu.getStrength() * 12 / RadiationEngineBlockEntity.MAX_STRENGTH;
        if (needle == 0) {
            blitTexture(guiGraphics, 70, 25, 140, 166, 36, 36);
        } else {
            blitTexture(guiGraphics, 70, 25, needle < 7 ? 176 : 212, (needle - 1) % 6 * 36, 36, 36);
        }
        drawInfoTab(guiGraphics, -16, 36, 16, 0xFF3366CC, "i");
        drawInfoTab(guiGraphics, -16, 52, 16, 0xFF3366CC, "i");
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(35, 17, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(
                font, Component.translatable("gui.hbm.radgen.fuel", menu.getFuel() * 100 / RadiationEngineBlockEntity.MAX_FUEL), mouseX, mouseY
            );
        } else if (isHoveringArea(143, 17, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        } else if (isHoveringArea(70, 25, 36, 36, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format("%,d HE/t", menu.getStrength())), mouseX, mouseY);
        } else if (isHoveringArea(-16, 36, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("gui.hbm.radgen.fuels"), mouseX, mouseY);
        } else if (isHoveringArea(-16, 52, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("gui.hbm.radgen.power"), mouseX, mouseY);
        }
    }
}
