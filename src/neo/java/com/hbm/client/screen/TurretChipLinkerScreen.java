package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.TurretChipLinkerMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class TurretChipLinkerScreen extends AbstractMachineScreen<TurretChipLinkerMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_telelinker.png");

    public TurretChipLinkerScreen(TurretChipLinkerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        drawInfoTab(guiGraphics, -16, 36, 16, 0xFF3366CC, "i");
        drawInfoTab(guiGraphics, -16, 52, 16, 0xFF3366CC, "?");
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(-16, 36, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.telelinker.copy"), mouseX, mouseY);
        } else if (isHoveringArea(-16, 52, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines("desc.telelinker.wipe"), mouseX, mouseY);
        }
    }
}
