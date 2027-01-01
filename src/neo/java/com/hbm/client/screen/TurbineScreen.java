package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.TurbineMenu;
import com.hbm.registry.HbmFluids;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public final class TurbineScreen extends AbstractMachineScreen<TurbineMenu> {
    /** The wheel glows in the colour that belongs to the steam. */
    private static final List<HbmFluids.FluidEntry> STEAMS = List.of(HbmFluids.STEAM, HbmFluids.HOTSTEAM, HbmFluids.SUPERHOTSTEAM, HbmFluids.ULTRAHOTSTEAM);

    public TurbineScreen(TurbineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, ResourceLocation.fromNamespaceAndPath(
            HbmNuclearTech.MODID, menu.getKind() == TurbineMenu.Kind.LARGE ? "textures/gui/generators/gui_turbine_large.png" : "textures/gui/gui_turbine.png"
        ), 176, 168);
    }

    private int capacity(int tank) {
        return tank == 0 ? menu.getKind().inputCapacity : menu.getKind().outputCapacity;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        for (int i = 0; i < STEAMS.size(); i++) {
            if (menu.getFluid(0).is(STEAMS.get(i).source().get())) {
                blitTexture(guiGraphics, 99, 18, 183, 14 * i, 14, 14);
            }
        }
        blitVerticalBar(guiGraphics, 123, 35, 176, 0, 7, 34, (int) ((long) menu.getPower() * 34 / menu.getMaxPower()));
        for (int tank = 0; tank < 2; tank++) {
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + 62 + 72 * tank, topPos + 17, 16, 52, capacity(tank));
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (int tank = 0; tank < 2; tank++) {
            if (isHoveringArea(62 + 72 * tank, 17, 16, 52, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), capacity(tank), mouseX, mouseY);
            }
        }
        if (isHoveringArea(123, 35, 7, 34, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        }
    }
}
