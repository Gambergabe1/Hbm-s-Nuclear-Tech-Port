package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.SoyuzLauncherBlockEntity;
import com.hbm.menu.SoyuzLauncherMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Locale;

public final class SoyuzLauncherScreen extends AbstractMachineScreen<SoyuzLauncherMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_soyuz.png");
    private static final int[] TANK_X = {8, 26};
    private static final int TANK_Y = 36;
    private static final int TANK_HEIGHT = 52;
    private static final int POWER_X = 49;
    private static final int POWER_Y = 72;
    private static final int POWER_HEIGHT = 34;
    private static final int SIZE = 18;
    private static final int COUNTDOWN_COLOR = 0xFF0000;

    private record Area(int x, int y, String text) {
    }

    /** In the order of the menu's buttons. */
    private static final List<Area> BUTTONS = List.of(new Area(88, 17, "satellite_mode"), new Area(88, 35, "cargo_mode"), new Area(151, 17, "launch"));
    private static final List<Area> HINTS = List.of(new Area(43, 17, "rocket"), new Area(43, 35, "designator"), new Area(133, 17, "satellite"), new Area(133, 35, "module"));

    public SoyuzLauncherScreen(SoyuzLauncherMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 222);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        int countdown = menu.getCountdown();
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(153.5F, 37.5F, 0.0F);
        guiGraphics.pose().scale(0.5F, 0.5F, 1.0F);
        guiGraphics.drawString(font, String.format(Locale.ROOT, "%02d:%02d", countdown / 20, countdown % 20 * 5), 0, 0, COUNTDOWN_COLOR, false);
        guiGraphics.pose().popPose();
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int power = (int) ((long) menu.getPower() * POWER_HEIGHT / menu.getMaxPower());
        blitTexture(guiGraphics, POWER_X, POWER_Y + POWER_HEIGHT - power, 194, 52 - power, 6, power);
        blitTexture(guiGraphics, 61, 17, 176 + (menu.hasRocket() ? SIZE : 0), 0, SIZE, SIZE);
        drawRequirement(guiGraphics, 61, 35, menu.getTarget());
        drawRequirement(guiGraphics, 115, 17, menu.getSatellite());
        drawRequirement(guiGraphics, 115, 35, menu.getModule());
        int mode = menu.isCargoMode() ? SIZE : 0;
        blitTexture(guiGraphics, 88, 17 + mode, 176, 18 + mode, SIZE, SIZE);
        if (menu.isActive()) {
            blitTexture(guiGraphics, 151, 17, 176, 54, SIZE, SIZE);
        }
        drawLamp(guiGraphics, 13, 23, menu.hasFuel());
        drawLamp(guiGraphics, 31, 23, menu.hasOxidizer());
        drawLamp(guiGraphics, 49, 59, menu.getPower() >= SoyuzLauncherBlockEntity.LAUNCH_POWER);
        for (int tank = 0; tank < TANK_X.length; tank++) {
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + TANK_X[tank], topPos + TANK_Y, 16, TANK_HEIGHT, SoyuzLauncherBlockEntity.CAPACITY);
        }
    }

    private void drawRequirement(GuiGraphics guiGraphics, int x, int y, SoyuzLauncherBlockEntity.Requirement requirement) {
        if (requirement != SoyuzLauncherBlockEntity.Requirement.NOT_NEEDED) {
            blitTexture(guiGraphics, x, y, requirement == SoyuzLauncherBlockEntity.Requirement.PRESENT ? 176 + SIZE : 176, 0, SIZE, SIZE);
        }
    }

    private void drawLamp(GuiGraphics guiGraphics, int x, int y, boolean ready) {
        blitTexture(guiGraphics, x, y, ready ? 212 : 218, 0, 6, 8);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (int tank = 0; tank < TANK_X.length; tank++) {
            if (isHoveringArea(TANK_X[tank], TANK_Y, 16, TANK_HEIGHT, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), SoyuzLauncherBlockEntity.CAPACITY, mouseX, mouseY);
            }
        }
        if (isHoveringArea(POWER_X, POWER_Y, 6, POWER_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        }
        for (List<Area> areas : List.of(HINTS, BUTTONS)) {
            for (Area area : areas) {
                if (isHoveringArea(area.x, area.y, SIZE, SIZE, mouseX, mouseY)) {
                    guiGraphics.renderTooltip(font, Component.translatable("desc.soyuz." + area.text), mouseX, mouseY);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = 0; i < BUTTONS.size(); i++) {
            if (isClickWithinArea(BUTTONS.get(i).x, BUTTONS.get(i).y, SIZE, SIZE, mouseX, mouseY)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i);
                playButtonClick();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
