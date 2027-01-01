package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.CombustionGeneratorBlockEntity;
import com.hbm.menu.CombustionGeneratorMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class CombustionGeneratorScreen extends AbstractMachineScreen<CombustionGeneratorMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/guicoal.png");

    public CombustionGeneratorScreen(CombustionGeneratorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitVerticalBar(guiGraphics, 152, 17, 176, 0, 16, 52, (int) ((long) menu.getPower() * 52 / menu.getMaxPower()));
        if (menu.getBurnTime() > 0) {
            blitTexture(guiGraphics, 79, 34, 208, 0, 18, 18);
        }
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 8, topPos + 17, 16, 52, CombustionGeneratorBlockEntity.TANK_CAPACITY);
        drawInfoTab(guiGraphics, -16, 36, 16, 0xFF3366CC, "i");
        drawInfoTab(guiGraphics, -16, 52, 16, 0xFF3366CC, "i");
        if (menu.getFluid(0).isEmpty()) {
            drawInfoTab(guiGraphics, -16, 68, 16, 0xFFCC3333, "!");
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(8, 17, 16, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), CombustionGeneratorBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(152, 17, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(String.format("%,d / %,d HE", menu.getPower(), menu.getMaxPower())), mouseX, mouseY);
        } else if (isHoveringArea(79, 34, 18, 18, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(Mth.ceil(menu.getBurnTime() / 20.0F) + "s"), mouseX, mouseY);
        } else if (isHoveringArea(-16, 36, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guimachinecoal1"), mouseX, mouseY);
        } else if (isHoveringArea(-16, 52, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guimachinecoal2"), mouseX, mouseY);
        } else if (menu.getFluid(0).isEmpty() && isHoveringArea(-16, 68, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guimachinecoal3"), mouseX, mouseY);
        }
    }
}
