package com.hbm.client.screen.heater;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.heater.HeatExchangerBlockEntity;
import com.hbm.client.screen.AbstractMachineScreen;
import com.hbm.menu.heater.HeatExchangerMenu;
import com.hbm.network.payload.MachineSettingPayload;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public final class HeatExchangerScreen extends AbstractMachineScreen<HeatExchangerMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/machine/gui_heatex.png");

    private EditBox cycles;
    private EditBox delay;

    public HeatExchangerScreen(HeatExchangerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 204);
    }

    @Override
    protected void init() {
        super.init();
        cycles = addNumber(31, "heatex.cycles");
        delay = addNumber(49, "heatex.delay");
    }

    private EditBox addNumber(int y, String name) {
        EditBox box = new EditBox(font, leftPos + 74, topPos + y, 32, 10, Component.translatable(name));
        box.setBordered(false);
        box.setTextColor(0x00FF00);
        box.setMaxLength(5);
        box.setFilter(text -> text.chars().allMatch(Character::isDigit));
        return addRenderableWidget(box);
    }

    /** The values arrive after the screen opens; a box that is being edited keeps what the player typed. */
    @Override
    protected void containerTick() {
        super.containerTick();
        update(cycles, menu.getCycles());
        update(delay, menu.getDelay());
    }

    private static void update(EditBox box, int value) {
        if (!box.isFocused() && !box.getValue().equals(Integer.toString(value))) {
            box.setValue(Integer.toString(value));
        }
    }

    private void send(EditBox box, int setting) {
        if (box.isFocused()) {
            int value = box.getValue().isEmpty() ? 1 : Math.max(1, Integer.parseInt(box.getValue()));
            PacketDistributor.sendToServer(new MachineSettingPayload(setting, value));
        }
    }

    private void sendFocused() {
        send(cycles, HeatExchangerMenu.SETTING_CYCLES);
        send(delay, HeatExchangerMenu.SETTING_DELAY);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        boolean handled = super.charTyped(codePoint, modifiers);
        sendFocused();
        return handled;
    }

    /** While typing, the inventory key must not close the window. */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (getFocused() instanceof EditBox box && box.isFocused() && minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            return true;
        }
        boolean handled = super.keyPressed(keyCode, scanCode, modifiers);
        sendFocused();
        return handled;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean handled = super.mouseClicked(mouseX, mouseY, button);
        if (!cycles.isMouseOver(mouseX, mouseY) && !delay.isMouseOver(mouseX, mouseY)) {
            setFocused(null);
        }
        return handled;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // The place of the fluid identifier, which this version has no use for: the tank takes any hot fluid.
        guiGraphics.fill(leftPos + 62, topPos + 71, leftPos + 97, topPos + 89, 0xFF99937A);
        renderFluid(guiGraphics, menu.getHot(), leftPos + 44, topPos + 36, 16, 52, HeatExchangerBlockEntity.TANK_CAPACITY);
        renderFluid(guiGraphics, menu.getCold(), leftPos + 116, topPos + 36, 16, 52, HeatExchangerBlockEntity.TANK_CAPACITY);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(44, 36, 16, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getHot(), HeatExchangerBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(116, 36, 16, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getCold(), HeatExchangerBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(70, 26, 36, 18, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, cycles.getMessage(), mouseX, mouseY);
        } else if (isHoveringArea(70, 44, 36, 18, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, delay.getMessage(), mouseX, mouseY);
        }
    }
}
