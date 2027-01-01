package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.AssemblerMenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class AssemblerScreen extends AbstractPoweredMachineScreen<AssemblerMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_assembler.png");

    public AssemblerScreen(AssemblerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 222, 116, 18, 52);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        blitHorizontalBar(guiGraphics, 45, 82, 2, 222, 83, 32, menu.getProgressScaled(83));
        drawInfoTab(guiGraphics, 141, 40, 8, 0xFF3366CC, "i");
        if (!menu.hasTemplate()) {
            drawInfoTab(guiGraphics, -16, 36, 16, 0xFFCC2222, "!");
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHoveringArea(141, 40, 8, 8, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guiacceptupgrades1"), mouseX, mouseY);
        } else if (!menu.hasTemplate() && isHoveringArea(-16, 36, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("desc.guimachassembler").withStyle(ChatFormatting.RED), mouseX, mouseY);
        }
    }
}
