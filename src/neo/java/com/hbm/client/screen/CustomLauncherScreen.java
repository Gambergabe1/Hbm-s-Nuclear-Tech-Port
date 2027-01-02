package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.client.renderer.item.MissileItemRenderer;
import com.hbm.menu.CustomLauncherMenu;
import com.hbm.missile.Missile;
import com.hbm.missile.MissileAssembly;
import com.hbm.missile.MissilePart;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CustomLauncherScreen extends AbstractMachineScreen<CustomLauncherMenu> {
    private static final ResourceLocation COMPACT = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_launch_table_small.png");
    private static final ResourceLocation TABLE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_launch_table.png");
    private static final int[] TANK_X = {116, 134};
    private static final int TANK_Y = 36;
    private static final int TANK_HEIGHT = 34;
    private static final int SOLID_X = 152;
    private static final int SOLID_HEIGHT = 52;
    private static final int POWER_X = 134;
    private static final int POWER_Y = 113;
    private static final int POWER_WIDTH = 34;
    private static final int BUTTON_X = 7;
    private static final int BUTTON_Y = 98;
    private static final int BUTTON_SIZE = 18;
    private static final int MISSILE_X = 88;
    private static final int MISSILE_Y = 70;
    private static final float MISSILE_SIZE = 90.0F;

    public CustomLauncherScreen(CustomLauncherMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, COMPACT, 176, 222);
    }

    /** What kind of launcher it is comes after the screen has opened. */
    @Override
    protected ResourceLocation texture() {
        return menu.isAdjustable() ? TABLE : COMPACT;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (menu.isAdjustable()) {
            int chosen = menu.getPadSize().ordinal();
            blitTexture(guiGraphics, BUTTON_X + chosen * BUTTON_SIZE, BUTTON_Y, 176 + chosen * BUTTON_SIZE, 8, BUTTON_SIZE, BUTTON_SIZE);
        }
        MissileAssembly.Parts parts = menu.getParts();
        if (parts != null) {
            blitTexture(guiGraphics, 25, 35, 176, 26, 18, 18);
            MissilePart.Fuselage fuselage = parts.fuselage();
            drawLamp(guiGraphics, 121, fuselage.neededFuel(), menu.getFluid(CustomLauncherMenu.TANK_FUEL).getAmount());
            drawLamp(guiGraphics, 139, fuselage.neededOxidizer(), menu.getFluid(CustomLauncherMenu.TANK_OXIDIZER).getAmount());
            drawLamp(guiGraphics, 157, fuselage.neededSolidFuel(), menu.getSolidFuel());
        }
        if (menu.hasTarget()) {
            blitTexture(guiGraphics, 25, 71, 176, 26, 18, 18);
        }
        blitVerticalBar(guiGraphics, SOLID_X, TANK_Y, 176, 44, 16, SOLID_HEIGHT, menu.getSolidFuel() * SOLID_HEIGHT / menu.getCapacity());
        blitHorizontalBar(guiGraphics, POWER_X, POWER_Y, 176, 96, POWER_WIDTH, 6, (int) ((long) menu.getPower() * POWER_WIDTH / menu.getMaxPower()));
        for (int tank = 0; tank < TANK_X.length; tank++) {
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + TANK_X[tank], topPos + TANK_Y, 16, TANK_HEIGHT, menu.getCapacity());
        }
        MissileAssembly missile = MissileAssembly.of(menu.getMissile());
        if (missile != null) {
            drawMissile(guiGraphics, missile.models());
        }
        drawInfoTab(guiGraphics, -16, 36, 16, 0xFF3366CC, "i");
    }

    private void drawLamp(GuiGraphics guiGraphics, int x, int needed, int present) {
        if (needed > 0) {
            blitTexture(guiGraphics, x, 23, present >= needed ? 176 : 182, 0, 6, 8);
        }
    }

    private void drawMissile(GuiGraphics guiGraphics, List<Missile.Model> models) {
        MissileItemRenderer.renderInGui(guiGraphics, models, leftPos + MISSILE_X, topPos + MISSILE_Y, 0.0F, MISSILE_SIZE);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (int tank = 0; tank < TANK_X.length; tank++) {
            if (isHoveringArea(TANK_X[tank], TANK_Y, 16, TANK_HEIGHT, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), menu.getCapacity(), mouseX, mouseY);
            }
        }
        if (isHoveringArea(SOLID_X, TANK_Y, 16, SOLID_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("desc.solidfuellaunch", menu.getSolidFuel()), mouseX, mouseY);
        } else if (isHoveringArea(POWER_X, POWER_Y, POWER_WIDTH, 6, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        } else if (isHoveringArea(-16, 36, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, lines(menu.isAdjustable() ? "desc.guimacheltable4" : "desc.guimachcomplauncher1"), mouseX, mouseY);
        }
        int size = sizeAt(mouseX, mouseY);
        if (size >= 0) {
            guiGraphics.renderTooltip(font, Component.translatable("desc.guimacheltable" + (size + 1)), mouseX, mouseY);
        }
    }

    /** The size that the button under the mouse stands for, or -1. */
    private int sizeAt(double mouseX, double mouseY) {
        if (menu.isAdjustable()) {
            for (int size = 0; size < MissilePart.Size.values().length; size++) {
                if (isClickWithinArea(BUTTON_X + size * BUTTON_SIZE, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
                    return size;
                }
            }
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int size = sizeAt(mouseX, mouseY);
        if (size >= 0) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, size);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
