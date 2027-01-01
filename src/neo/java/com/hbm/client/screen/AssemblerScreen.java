package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.AssemblerBlockEntity;
import com.hbm.menu.AssemblerMenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.Arrays;

public final class AssemblerScreen extends AbstractMachineScreen<AssemblerMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_assembler.png");

    public AssemblerScreen(AssemblerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 222);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int power = (int) ((long) menu.getPower() * 52 / AssemblerBlockEntity.MAX_POWER);
        blitVerticalBar(guiGraphics, 116, 18, 176, 0, 16, 52, power);
        blitHorizontalBar(guiGraphics, 45, 82, 2, 222, 83, 32, menu.getProgressScaled(83));
        drawInfo(guiGraphics, 141, 40, 8, 0xFF3366CC, "i");
        if (!menu.hasTemplate()) {
            drawInfo(guiGraphics, -16, 36, 16, 0xFFCC2222, "!");
        }
    }

    private void drawInfo(GuiGraphics guiGraphics, int x, int y, int size, int color, String symbol) {
        guiGraphics.fill(leftPos + x, topPos + y, leftPos + x + size, topPos + y + size, color);
        guiGraphics.drawString(font, symbol, leftPos + x + (size - font.width(symbol) + 1) / 2, topPos + y + (size - 7) / 2, 0xFFFFFF, false);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHovering(116, 18, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + AssemblerBlockEntity.MAX_POWER + " HE"), mouseX, mouseY);
        } else if (isHovering(141, 40, 8, 8, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.guiacceptupgrades1"), mouseX, mouseY);
        } else if (!menu.hasTemplate() && isHovering(-16, 36, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("desc.guimachassembler").withStyle(ChatFormatting.RED), mouseX, mouseY);
        }
    }

    /** Legacy texts use a dollar sign as line break. */
    private static java.util.List<Component> lines(String key) {
        return Arrays.stream(Component.translatable(key).getString().split("\\$")).<Component>map(Component::literal).toList();
    }
}
