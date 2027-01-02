package com.hbm.client.screen.darkfusion;

import com.hbm.blockentity.darkfusion.DarkFusionStabilizerBlockEntity;
import com.hbm.menu.darkfusion.DarkFusionStabilizerMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DarkFusionStabilizerScreen extends AbstractWattageScreen<DarkFusionStabilizerMenu> {
    public DarkFusionStabilizerScreen(DarkFusionStabilizerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, "stabilizer", 60, 0x148EC2, 115, 13);
    }

    @Override
    protected long power() {
        return menu.getCharge();
    }

    @Override
    protected long maxPower() {
        return DarkFusionStabilizerBlockEntity.MAX_POWER;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        if (isFieldFocused()) {
            blitTexture(guiGraphics, 53, 58, 192, 0, 32, 14);
        }
        if (isSavePressed()) {
            blitTexture(guiGraphics, 115, 56, 192, 14, BUTTON_SIZE, BUTTON_SIZE);
        }
        if (menu.isActive()) {
            blitTexture(guiGraphics, 43, 33, 0, 170, 25, 2);
            blitTexture(guiGraphics, 149, 33, 176, 87, 80, 3);
        }
    }
}
