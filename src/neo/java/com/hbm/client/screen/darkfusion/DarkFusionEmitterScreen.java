package com.hbm.client.screen.darkfusion;

import com.hbm.blockentity.darkfusion.DarkFusionEmitterBlockEntity;
import com.hbm.menu.darkfusion.DarkFusionEmitterMenu;
import com.hbm.util.ShortNumber;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DarkFusionEmitterScreen extends AbstractWattageScreen<DarkFusionEmitterMenu> {
    private static final int SWITCH_X = 151;
    private static final int SWITCH_Y = 56;

    public DarkFusionEmitterScreen(DarkFusionEmitterMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, "emitter", 88, 0x5BBC00, 124, 49);
    }

    @Override
    protected long power() {
        return menu.getPower();
    }

    @Override
    protected long maxPower() {
        return DarkFusionEmitterBlockEntity.MAX_POWER;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        if (isFieldFocused()) {
            blitTexture(guiGraphics, 81, 58, 210, 0, 32, 14);
        }
        if (isSavePressed()) {
            blitTexture(guiGraphics, 124, 56, 192, 18, BUTTON_SIZE, BUTTON_SIZE);
        }
        if (menu.isOn()) {
            blitTexture(guiGraphics, SWITCH_X, SWITCH_Y, 192, 0, BUTTON_SIZE, BUTTON_SIZE);
        }
        if (menu.getSparks() > 0L) {
            blitTexture(guiGraphics, 149, 33, 176, 87, 80, 3);
        }
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + 13, topPos + 20, 16, 52, DarkFusionEmitterBlockEntity.TANK_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        if (isHoveringArea(13, 20, 16, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), DarkFusionEmitterBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(94, 17, 60, 35, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(ShortNumber.format(menu.getSparks()) + "SPK"), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(SWITCH_X, SWITCH_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, DarkFusionEmitterMenu.BUTTON_TOGGLE);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
