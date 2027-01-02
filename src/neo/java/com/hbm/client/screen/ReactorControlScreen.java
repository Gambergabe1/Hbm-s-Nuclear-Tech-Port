package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.reactor.AbstractReactorBlockEntity;
import com.hbm.menu.ReactorControlMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/** The number keys and the mouse wheel move the control rods of a big reactor. */
public final class ReactorControlScreen extends AbstractMachineScreen<ReactorControlMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_reactor_control.png");
    private static final String KEY = AbstractReactorScreen.KEY;
    private static final int BAR_X = 80;
    private static final int BAR_Y = 35;
    private static final int BAR_WIDTH = 88;
    private static final int BAR_DISTANCE = 6;
    private static final int BAR_HEIGHT = 4;
    private static final int STEAM_BAR = 3;
    private static final int[] BAR_V = {186, 190, 194, 174, 166, 170};
    private static final int BUTTON_Y = 16;
    private static final int BUTTON_SIZE = 18;
    private static final int TOGGLE_X = 7;
    private static final int RODS_X = 25;
    private static final int AUTO_X = 43;
    private static final int COMPRESS_X = 63;
    private static final int COMPRESS_Y = 52;
    private static final int COMPRESS_WIDTH = 14;
    private static final int WARNING_X = 79;
    private static final String[] WARNINGS = {"no_link", "low_water", "low_coolant", "steam_full", "core_critical"};
    private static final String[] GRADES = {"steam", "dense_steam", "super_dense_steam"};

    public ReactorControlScreen(ReactorControlMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    private double tankLevel(int tank) {
        return (double) menu.getAmount(tank) / menu.getCapacity(tank);
    }

    private double barLevel(int bar) {
        return switch (bar) {
            case 0 -> menu.getFuelPercent() / 100.0D;
            case 4 -> (double) menu.getHullHeat() / AbstractReactorBlockEntity.MAX_HULL_HEAT;
            case 5 -> (double) menu.getCoreHeat() / AbstractReactorBlockEntity.MAX_CORE_HEAT;
            default -> tankLevel(bar - 1);
        };
    }

    private boolean isWarning(int warning) {
        if (warning == 0 || !menu.isLinked()) {
            return warning == 0 && !menu.isLinked();
        }
        return switch (warning) {
            case 1 -> tankLevel(AbstractReactorBlockEntity.TANK_WATER) < 0.1D;
            case 2 -> tankLevel(AbstractReactorBlockEntity.TANK_COOLANT) < 0.1D;
            case 3 -> tankLevel(AbstractReactorBlockEntity.TANK_STEAM) > 0.95D;
            default -> menu.getCoreHeat() > 0.85D * AbstractReactorBlockEntity.MAX_CORE_HEAT;
        };
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        for (int bar = 0; bar < BAR_V.length; bar++) {
            int v = BAR_V[bar] + (bar == STEAM_BAR ? BAR_HEIGHT * menu.getGrade().ordinal() : 0);
            blitHorizontalBar(guiGraphics, BAR_X, BAR_Y + bar * BAR_DISTANCE, 0, v, BAR_WIDTH, BAR_HEIGHT, (int) (barLevel(bar) * BAR_WIDTH));
        }
        if (menu.isOn()) {
            blitTexture(guiGraphics, TOGGLE_X, BUTTON_Y, 218, 0, BUTTON_SIZE, BUTTON_SIZE);
        }
        if (menu.isAuto()) {
            blitTexture(guiGraphics, AUTO_X, BUTTON_Y, 236, 0, BUTTON_SIZE, BUTTON_SIZE);
        }
        if (menu.getRods() > 0) {
            blitTexture(guiGraphics, RODS_X, BUTTON_Y, menu.getRods() == AbstractReactorBlockEntity.MAX_RODS ? 176 : 194, 18, BUTTON_SIZE, BUTTON_SIZE);
        }
        blitTexture(guiGraphics, COMPRESS_X, COMPRESS_Y, 176 + COMPRESS_WIDTH * menu.getGrade().ordinal(), 0, COMPRESS_WIDTH, BUTTON_SIZE);
        for (int warning = 0; warning < WARNINGS.length; warning++) {
            if (isWarning(warning)) {
                blitTexture(guiGraphics, WARNING_X + warning * BUTTON_SIZE, BUTTON_Y, 88 + warning * BUTTON_SIZE, 166, BUTTON_SIZE, BUTTON_SIZE);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        guiGraphics.drawString(font, Component.translatable(KEY + "rods_short", menu.getRods()), 8, 40, 0x404040, false);
    }

    private Component barText(int bar) {
        return switch (bar) {
            case 0 -> Component.translatable(KEY + "fuel", menu.getFuelPercent());
            case 4 -> Component.translatable(KEY + "hull_temperature", AbstractReactorScreen.hullTemperature(menu.getHullHeat()));
            case 5 -> Component.translatable(KEY + "core_temperature", AbstractReactorScreen.coreTemperature(menu.getCoreHeat()));
            default -> {
                String name = bar == STEAM_BAR ? GRADES[menu.getGrade().ordinal()] : bar == 1 ? "water" : "coolant";
                yield Component.translatable(KEY + "tank." + name, menu.getAmount(bar - 1), menu.isLinked() ? menu.getCapacity(bar - 1) : 0);
            }
        };
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (int bar = 0; bar < BAR_V.length; bar++) {
            if (isHoveringArea(BAR_X, BAR_Y - 1 + bar * BAR_DISTANCE, BAR_WIDTH, BAR_DISTANCE, mouseX, mouseY)) {
                guiGraphics.renderTooltip(font, barText(bar), mouseX, mouseY);
            }
        }
        if (isHoveringArea(TOGGLE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(KEY + (menu.isOn() ? "on" : "off")), mouseX, mouseY);
        } else if (isHoveringArea(AUTO_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(KEY + (menu.isAuto() ? "auto_on" : "auto_off")), mouseX, mouseY);
        } else if (isHoveringArea(COMPRESS_X, COMPRESS_Y, COMPRESS_WIDTH, BUTTON_SIZE, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(KEY + "compression", menu.getGrade().compression()), mouseX, mouseY);
        }
        for (int warning = 0; warning < WARNINGS.length; warning++) {
            if (isWarning(warning) && isHoveringArea(WARNING_X + warning * BUTTON_SIZE, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
                guiGraphics.renderTooltip(font, Component.translatable(KEY + "warning." + WARNINGS[warning]), mouseX, mouseY);
            }
        }
    }

    private boolean press(int button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int pressed = isClickWithinArea(TOGGLE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY) ? ReactorControlMenu.BUTTON_TOGGLE
            : isClickWithinArea(AUTO_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY) ? ReactorControlMenu.BUTTON_AUTO
            : isClickWithinArea(COMPRESS_X, COMPRESS_Y, COMPRESS_WIDTH, BUTTON_SIZE, mouseX, mouseY) ? ReactorControlMenu.BUTTON_COMPRESS : -1;
        if (pressed < 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        playButtonClick();
        return press(pressed);
    }

    /** From 10 percent for 1 to 90 percent for 9, and 0 for none. */
    @Override
    public boolean charTyped(char character, int modifiers) {
        return character >= '0' && character <= '9' ? press(ReactorControlMenu.BUTTON_RODS + 10 * (character - '0')) : super.charTyped(character, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int rods = Mth.clamp(menu.getRods() + (int) Math.signum(scrollY), 0, AbstractReactorBlockEntity.MAX_RODS);
        return rods == menu.getRods() ? super.mouseScrolled(mouseX, mouseY, scrollX, scrollY) : press(ReactorControlMenu.BUTTON_RODS + rods);
    }
}
