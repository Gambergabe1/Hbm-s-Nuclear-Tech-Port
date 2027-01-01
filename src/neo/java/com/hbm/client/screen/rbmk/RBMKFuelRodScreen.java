package com.hbm.client.screen.rbmk;

import com.hbm.HbmNuclearTech;
import com.hbm.client.screen.AbstractMachineScreen;
import com.hbm.item.rbmk.RBMKFuelRodItem;
import com.hbm.menu.rbmk.RBMKFuelRodMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class RBMKFuelRodScreen extends AbstractMachineScreen<RBMKFuelRodMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/reactors/gui_rbmk_element.png");

    public RBMKFuelRodScreen(RBMKFuelRodMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 186);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!(menu.getRod().getItem() instanceof RBMKFuelRodItem rod)) {
            return;
        }
        blitTexture(guiGraphics, 34, 21, 176, 0, 18, 67);
        int depletion = (int) ((1.0D - rod.enrichment(menu.getRod())) * 67.0D);
        if (depletion > 0) {
            blitTexture(guiGraphics, 34, 21, 194, 0, 18, depletion);
        }
        blitVerticalBar(guiGraphics, 126, 24, 212, 0, 14, 58, (int) (rod.state(menu.getRod()).xenon() / 100.0D * 58.0D));
    }
}
