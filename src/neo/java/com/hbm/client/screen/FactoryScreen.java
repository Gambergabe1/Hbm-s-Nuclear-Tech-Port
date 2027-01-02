package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.factory.FactoryTier;
import com.hbm.menu.FactoryMenu;
import com.hbm.util.ShortNumber;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class FactoryScreen extends AbstractMachineScreen<FactoryMenu> {
    private static final String KEY = "gui.hbm.factory.";
    private static final int TICKS_PER_SECOND = 20;
    private static final int POWER_X = 62;
    private static final int POWER_Y = 72;
    private static final int POWER_WIDTH = 52;
    private static final int TAB_X = -16;
    private static final int TAB_Y = 36;
    private static final int TAB_SIZE = 16;
    private static final int TEXT_COLOR = 0x404040;
    private static final int LIGHT_TEXT_COLOR = 0xC0C0C0;

    private final int textColor;

    public FactoryScreen(FactoryMenu menu, Inventory playerInventory, Component title) {
        super(
            menu, playerInventory, title,
            ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/factory_" + menu.getTier().getSerializedName() + ".png"),
            176, 222, 8, 128, color(menu.getTier()), 256, 256
        );
        textColor = color(menu.getTier());
    }

    /** The window of the advanced factory is dark. */
    private static int color(FactoryTier tier) {
        return tier == FactoryTier.TITANIUM ? TEXT_COLOR : LIGHT_TEXT_COLOR;
    }

    private long usage() {
        return (long) menu.getSpeed() * menu.getTier().powerPerStep() * TICKS_PER_SECOND;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitHorizontalBar(guiGraphics, POWER_X, POWER_Y, 0, 240, POWER_WIDTH, 16, (int) ((long) menu.getPower() * POWER_WIDTH / menu.getMaxPower()));
        blitHorizontalBar(guiGraphics, 43, 53, 0, 222, 90, 18, menu.getProgressScaled(90));
        drawInfoTab(guiGraphics, TAB_X, TAB_Y, TAB_SIZE, 0xFF3366CC, "i");
        drawInfoTab(guiGraphics, TAB_X, TAB_Y + TAB_SIZE, TAB_SIZE, 0xFF3366CC, "i");
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        String usage = ShortNumber.format(usage()) + "HE/s";
        guiGraphics.drawString(font, usage, 116 - font.width(usage), 41, textColor, false);
        guiGraphics.drawString(font, Component.translatable(KEY + "speed", menu.getSpeed()), 60, 95, textColor, false);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        String tier = menu.getTier().getSerializedName();
        if (isHoveringArea(POWER_X, POWER_Y, POWER_WIDTH, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(ShortNumber.format(menu.getPower()) + "HE / " + ShortNumber.format(menu.getMaxPower()) + "HE"), mouseX, mouseY);
        } else if (isHoveringArea(TAB_X, TAB_Y, TAB_SIZE, TAB_SIZE, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines(KEY + "info." + tier), mouseX, mouseY);
        } else if (isHoveringArea(TAB_X, TAB_Y + TAB_SIZE, TAB_SIZE, TAB_SIZE, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines(KEY + "max." + tier), mouseX, mouseY);
        }
    }
}
