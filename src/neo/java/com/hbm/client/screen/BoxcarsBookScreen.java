package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.BoxcarsBookMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Nobody can read what it says. */
public final class BoxcarsBookScreen extends AbstractContainerScreen<BoxcarsBookMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_book.png");
    private static final Style GALACTIC = Style.EMPTY.withFont(ResourceLocation.withDefaultNamespace("alt"));
    private static final Component TITLE = Component.literal("Extended 4-Slot Crafting").withStyle(GALACTIC);
    private static final Component INVENTORY = Component.literal("Standard Inventory").withStyle(GALACTIC);
    private static final int TEXT_COLOR = 0x404040;
    private static final int GLOW_SIZE = 54;

    public BoxcarsBookScreen(BoxcarsBookMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, TITLE, 28, 6, TEXT_COLOR, false);
        guiGraphics.drawString(font, INVENTORY, 8, imageHeight - 94, TEXT_COLOR, false);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (menu.hasResult()) {
            guiGraphics.blit(TEXTURE, leftPos + 29, topPos + 16, 176, 0, GLOW_SIZE, GLOW_SIZE);
        }
    }
}
