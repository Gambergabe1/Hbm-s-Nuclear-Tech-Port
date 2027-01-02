package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.AbstractReactorMenu;
import com.hbm.menu.SmallReactorMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/** Holding Alt shows which rods stand next to each other. */
public final class SmallReactorScreen extends AbstractReactorScreen<SmallReactorMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_reactor_experimental.png");
    private static final ResourceLocation OVERLAY = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_reactor_overlay_experimental.png");
    private static final List<String> INFO = List.of(KEY + "info.small", KEY + "info.rods");
    private static final int TITLE_X = 121;
    private static final int TITLE_COLOR = 0xE5E5E5;

    public SmallReactorScreen(SmallReactorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE);
    }

    @Override
    protected ResourceLocation texture() {
        return hasAltDown() ? OVERLAY : TEXTURE;
    }

    @Override
    protected List<String> infoTabs() {
        return INFO;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        guiGraphics.drawString(font, title, TITLE_X - font.width(title) / 2, 6, TITLE_COLOR, false);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHoveringArea(SWITCH_X, SWITCH_Y, SWITCH_SIZE, SWITCH_SIZE, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(KEY + (menu.isOn() ? "lower_rods" : "raise_rods")), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(SWITCH_X, SWITCH_Y, SWITCH_SIZE, SWITCH_SIZE, mouseX, mouseY)) {
            press(AbstractReactorMenu.BUTTON_TOGGLE);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
