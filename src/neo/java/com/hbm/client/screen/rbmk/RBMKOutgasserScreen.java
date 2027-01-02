package com.hbm.client.screen.rbmk;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.rbmk.RBMKOutgasserBlockEntity;
import com.hbm.client.screen.AbstractMachineScreen;
import com.hbm.menu.rbmk.RBMKOutgasserMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.Locale;

public final class RBMKOutgasserScreen extends AbstractMachineScreen<RBMKOutgasserMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/reactors/gui_rbmk_outgasser.png");

    public RBMKOutgasserScreen(RBMKOutgasserMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 186);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        guiGraphics.drawString(font, Component.translatable("info.hbm.outgasser.flux"), 21, 34, 0x404040, false);
        String flux = format(menu.getProgress()) + "/" + format(menu.getRequiredFlux());
        guiGraphics.drawString(font, flux, 123 - font.width(flux), 34, 0x46EA00, false);
    }

    private static String format(int number) {
        if (number < 1_000) {
            return Integer.toString(number);
        }
        return number < 1_000_000 ? String.format(Locale.ROOT, "%.1fk", number / 1_000.0F) : String.format(Locale.ROOT, "%.1fM", number / 1_000_000.0F);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (menu.getRequiredFlux() > 0) {
            blitHorizontalBar(guiGraphics, 66, 58, 190, 0, 45, 6, (int) ((long) menu.getProgress() * 45 / menu.getRequiredFlux()));
        }
        blitVerticalBar(guiGraphics, 143, 24, 176, 0, 14, 58, menu.getGas().getAmount() * 58 / RBMKOutgasserBlockEntity.GAS_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(143, 23, 14, 58, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getGas(), RBMKOutgasserBlockEntity.GAS_CAPACITY, mouseX, mouseY);
        }
    }
}
