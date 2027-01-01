package com.hbm.client.screen.rbmk;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.rbmk.RBMKControlRodBlockEntity;
import com.hbm.client.screen.AbstractMachineScreen;
import com.hbm.menu.rbmk.RBMKControlMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class RBMKControlScreen extends AbstractMachineScreen<RBMKControlMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/reactors/gui_rbmk_control.png");

    public RBMKControlScreen(RBMKControlMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 186);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int inserted = (int) (56.0D * (1.0D - menu.getExtraction()));
        if (inserted > 0) {
            blitTexture(guiGraphics, 75, 29, 176, 56 - inserted, 8, inserted);
        }
        int color = menu.getColor();
        if (color >= 0) {
            blitTexture(guiGraphics, 28, 26 + color * 11, 184, color * 10, 12, 10);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = 0; i < RBMKControlMenu.LEVELS; i++) {
            if (isClickWithinArea(118, 26 + i * 11, 30, 10, mouseX, mouseY)) {
                return press(i);
            }
        }
        for (int i = 0; i < RBMKControlRodBlockEntity.COLORS; i++) {
            if (isClickWithinArea(28, 26 + i * 11, 12, 10, mouseX, mouseY)) {
                return press(RBMKControlMenu.LEVELS + i);
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean press(int id) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        playButtonClick();
        return true;
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(71, 29, 16, 56, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal((int) (menu.getExtraction() * 100.0D) + "%"), mouseX, mouseY);
        }
    }
}
