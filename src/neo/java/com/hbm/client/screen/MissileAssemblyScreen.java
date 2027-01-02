package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.MissileAssemblyBlockEntity;
import com.hbm.client.renderer.item.MissileItemRenderer;
import com.hbm.menu.MissileAssemblyMenu;
import com.hbm.missile.MissileAssembly;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;

public final class MissileAssemblyScreen extends AbstractMachineScreen<MissileAssemblyMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_missile_assembly.png");
    private static final int BUTTON_X = 115;
    private static final int BUTTON_Y = 35;
    private static final int BUTTON_SIZE = 18;
    private static final float MISSILE_SIZE = 144.0F;

    public MissileAssemblyScreen(MissileAssemblyMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 222);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Container parts = menu.getParts();
        for (int slot = 0; slot < MissileAssemblyBlockEntity.SLOT_OUTPUT; slot++) {
            if (MissileAssemblyBlockEntity.matches(parts, slot)) {
                drawLamp(guiGraphics, slot, 194);
            } else if (slot == MissileAssemblyBlockEntity.SLOT_FINS && !parts.getItem(slot).isEmpty()) {
                // A missile does without fins, but not with the wrong ones.
                drawLamp(guiGraphics, slot, 200);
            }
        }
        if (menu.isReady()) {
            blitTexture(guiGraphics, BUTTON_X, BUTTON_Y, 176, 0, BUTTON_SIZE, BUTTON_SIZE);
        }
        MissileItemRenderer.renderInGui(guiGraphics, MissileAssembly.models(
            parts.getItem(MissileAssemblyBlockEntity.SLOT_WARHEAD).getItemHolder(),
            parts.getItem(MissileAssemblyBlockEntity.SLOT_FUSELAGE).getItemHolder(),
            parts.getItem(MissileAssemblyBlockEntity.SLOT_FINS).getItemHolder(),
            parts.getItem(MissileAssemblyBlockEntity.SLOT_THRUSTER).getItemHolder()
        ), leftPos + 88, topPos + 98, 90.0F, MISSILE_SIZE);
    }

    private void drawLamp(GuiGraphics guiGraphics, int slot, int u) {
        blitTexture(guiGraphics, 13 + slot * 18, 23, u, 0, 6, 8);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(BUTTON_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY) && menu.isReady()) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MissileAssemblyMenu.BUTTON_ASSEMBLE);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
