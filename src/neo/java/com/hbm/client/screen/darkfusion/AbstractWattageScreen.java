package com.hbm.client.screen.darkfusion;

import com.hbm.blockentity.darkfusion.AbstractCoreComponentBlockEntity;
import com.hbm.menu.AbstractPoweredMachineMenu;
import com.hbm.menu.darkfusion.WattageSetting;
import com.hbm.util.ShortNumber;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import org.lwjgl.glfw.GLFW;

/** A window with a field for the power level. */
abstract class AbstractWattageScreen<T extends AbstractPoweredMachineMenu & WattageSetting> extends AbstractDarkFusionScreen<T> {
    private static final int HEIGHT = 170;
    private static final int FIELD_Y = 62;
    private static final int SAVE_Y = 56;
    protected static final int BUTTON_SIZE = 18;
    private static final int POWER_Y = 21;
    private static final int POWER_HEIGHT = 52;
    private static final int LEVEL_HEIGHT = 35;
    private static final int TICKS_PRESSED = 20;

    private final int fieldX;
    private final int fieldColor;
    private final int saveX;
    private final int powerX;
    private EditBox field;
    private int pressed;
    private boolean edited;

    protected AbstractWattageScreen(
        T menu, Inventory playerInventory, Component title, String texture, int fieldX, int fieldColor, int saveX, int powerX
    ) {
        super(menu, playerInventory, title, texture, HEIGHT);
        this.fieldX = fieldX;
        this.fieldColor = fieldColor;
        this.saveX = saveX;
        this.powerX = powerX;
    }

    protected abstract long power();

    protected abstract long maxPower();

    protected final boolean isFieldFocused() {
        return field.isFocused();
    }

    protected final boolean isSavePressed() {
        return pressed > 0;
    }

    @Override
    protected void init() {
        super.init();
        String typed = edited ? field.getValue() : "";
        field = new EditBox(font, leftPos + fieldX, topPos + FIELD_Y, 24, 10, title);
        field.setBordered(false);
        field.setMaxLength(3);
        field.setTextColor(fieldColor);
        field.setTextColorUneditable(fieldColor);
        field.setFilter(text -> text.chars().allMatch(character -> character >= '0' && character <= '9'));
        field.setValue(typed);
        addRenderableWidget(field);
    }

    /** Shows the level of the machine until somebody types another one. */
    @Override
    protected void containerTick() {
        super.containerTick();
        if (pressed > 0) {
            pressed--;
        }
        edited |= field.isFocused();
        if (!edited && menu.getWatts() > 0) {
            field.setValue(Integer.toString(menu.getWatts()));
        }
    }

    private void save() {
        int watts = field.getValue().isEmpty() ? 0 : Integer.parseInt(field.getValue());
        watts = Math.clamp(watts, 1, AbstractCoreComponentBlockEntity.MAX_WATTS);
        field.setValue(Integer.toString(watts));
        field.setFocused(false);
        setFocused(null);
        edited = false;
        pressed = TICKS_PRESSED;
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, watts);
        playButtonClick();
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int level = menu.getWatts() * LEVEL_HEIGHT / AbstractCoreComponentBlockEntity.MAX_WATTS;
        blitVerticalBar(guiGraphics, 81, 17, 176, 52, 4, LEVEL_HEIGHT, level);
        blitVerticalBar(guiGraphics, powerX, POWER_Y, 176, 0, 16, POWER_HEIGHT, (int) ((double) power() / maxPower() * POWER_HEIGHT));
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(powerX, POWER_Y, 16, POWER_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(ShortNumber.format(power()) + " / " + ShortNumber.format(maxPower()) + " HE"), mouseX, mouseY);
        } else if (isHoveringArea(saveX, SAVE_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.hbm.dfc.save"), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(saveX, SAVE_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            save();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (field.canConsumeInput() && keyCode != GLFW.GLFW_KEY_ESCAPE) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                save();
            } else {
                field.keyPressed(keyCode, scanCode, modifiers);
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
