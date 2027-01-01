package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.BoilerMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class BoilerScreen extends AbstractMachineScreen<BoilerMenu> {
    private final boolean electric;

    public BoilerScreen(BoilerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, ResourceLocation.fromNamespaceAndPath(
            HbmNuclearTech.MODID, switch (menu.getKind()) {
                case FUEL -> "textures/gui/gui_boiler.png";
                case ELECTRIC -> "textures/gui/gui_boiler_electric.png";
                case RTG -> "textures/gui/gui_boiler_rtg.png";
            }
        ), 176, 168);
        electric = menu.getKind() == BoilerMenu.Kind.ELECTRIC;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (menu.isHeating()) {
            blitTexture(guiGraphics, 79, menu.getKind() == BoilerMenu.Kind.RTG ? 35 : 34, 176, 0, 18, 18);
        }
        blitVerticalBar(guiGraphics, 85, 17, 194, 0, 6, 16, Math.min(16, menu.getTemperature() * 17 / menu.getKind().maxTemperature));
        if (electric) {
            blitVerticalBar(guiGraphics, 105, 35, 200, 0, 7, 34, (int) ((long) menu.getPower() * 34 / menu.getMaxPower()));
        }
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 44, topPos + 17, 16, 52, menu.getKind().tankCapacity);
        renderFluid(guiGraphics, menu.getFluid(1), leftPos + 116, topPos + 17, 16, 52, menu.getKind().tankCapacity);
        drawInfoTab(guiGraphics, -16, 36, 16, 0xFF3366CC, "i");
        drawInfoTab(guiGraphics, -16, 52, 16, 0xFF3366CC, "i");
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (int tank = 0; tank < 2; tank++) {
            if (isHoveringArea(44 + 72 * tank, 17, 16, 52, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), menu.getKind().tankCapacity, mouseX, mouseY);
            }
        }
        if (isHoveringArea(84, 16, 8, 18, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getTemperature() + "°C"), mouseX, mouseY);
        } else if (!electric && isHoveringArea(79, 34, 18, 18, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(
                menu.getKind() == BoilerMenu.Kind.RTG ? menu.getBurnTime() + " TU/t" : Mth.ceil(menu.getBurnTime() / 20.0F) + "s"
            ), mouseX, mouseY);
        } else if (electric && isHoveringArea(105, 35, 7, 34, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        } else if (isHoveringArea(-16, 36, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines(switch (menu.getKind()) {
                case FUEL -> "desc.guimachboiler";
                case ELECTRIC -> "desc.guimachboilerel";
                case RTG -> "desc.guimachboilerrtg";
            }), mouseX, mouseY);
        } else if (isHoveringArea(-16, 52, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guimachboiler1"), mouseX, mouseY);
        }
    }
}
