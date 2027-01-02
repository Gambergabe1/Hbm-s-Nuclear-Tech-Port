package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.safe.SafeCoreBlockEntity;
import com.hbm.menu.SafeReactorMenu;
import com.hbm.safe.SafeCore;
import com.hbm.safe.SafeReactor;
import com.hbm.util.ShortNumber;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class SafeReactorScreen extends AbstractMachineScreen<SafeReactorMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_fwatz_multiblock.png");
    private static final int POWER_X = 30;
    private static final int POWER_Y = 108;
    private static final int POWER_WIDTH = 116;
    private static final int BUTTON_X = 29;
    private static final int BUTTON_Y = 89;
    private static final int BUTTON_SIZE = 18;
    private static final int FUEL_Y = 18;
    private static final int FUEL_HEIGHT = 70;
    private static final int[] FUEL_X = {8, 152};
    private static final int COOLANT_X = 54;
    private static final int COOLANT_Y = 86;
    private static final int COOLANT_WIDTH = 68;

    public SafeReactorScreen(SafeReactorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 222);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitHorizontalBar(guiGraphics, POWER_X, POWER_Y, 0, 222, POWER_WIDTH, 16, (int) ((double) menu.getStoredPower() / SafeReactor.POWER_CAPACITY * POWER_WIDTH));
        if (menu.isActive()) {
            blitTexture(guiGraphics, 64, 29, 176, 24, 48, 48);
        }
        if (menu.isOn()) {
            blitTexture(guiGraphics, BUTTON_X, BUTTON_Y, 192, 0, BUTTON_SIZE, BUTTON_SIZE);
        }
        blitTexture(guiGraphics, 80, 20, 176, 4 * lamps(), 16, 4);
        renderFluid(guiGraphics, menu.getFluid(0), leftPos + COOLANT_X, topPos + COOLANT_Y, COOLANT_WIDTH, 16, SafeReactor.COOLANT_CAPACITY);
        for (int fuel = 0; fuel < FUEL_X.length; fuel++) {
            renderFluid(guiGraphics, menu.getFluid(fuel + 1), leftPos + FUEL_X[fuel], topPos + FUEL_Y, 16, FUEL_HEIGHT, SafeReactor.FUEL_CAPACITY);
        }
    }

    /** More lamps for stronger cores. */
    private int lamps() {
        SafeCore core = SafeCore.of(menu.getSlot(SafeCoreBlockEntity.SLOT_CORE).getItem());
        if (core == null) {
            return 0;
        }
        return switch (core.kind()) {
            case COUNTER_RESONANT -> 1;
            case SINGULARITY -> 2;
            case SUPER_HEATED -> 3;
            case BLACK_HOLE -> 4;
            case RAGING -> 5;
        };
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(POWER_X, POWER_Y, POWER_WIDTH, 16, mouseX, mouseY)) {
            String text = ShortNumber.format(menu.getStoredPower()) + "HE / " + ShortNumber.format(SafeReactor.POWER_CAPACITY) + "HE";
            guiGraphics.renderTooltip(font, Component.literal(text), mouseX, mouseY);
        } else if (isHoveringArea(COOLANT_X, COOLANT_Y, COOLANT_WIDTH, 16, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), SafeReactor.COOLANT_CAPACITY, mouseX, mouseY);
        }
        for (int fuel = 0; fuel < FUEL_X.length; fuel++) {
            if (isHoveringArea(FUEL_X[fuel], FUEL_Y, 16, FUEL_HEIGHT, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(fuel + 1), SafeReactor.FUEL_CAPACITY, mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isClickWithinArea(BUTTON_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        playButtonClick();
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, SafeReactorMenu.BUTTON_TOGGLE);
        return true;
    }
}
