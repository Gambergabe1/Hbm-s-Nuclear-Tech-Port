package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.BalefireBombBlockEntity;
import com.hbm.client.renderer.blockentity.BalefireBombRenderer;
import com.hbm.menu.BalefireBombMenu;
import com.hbm.network.payload.MachineSettingPayload;
import com.hbm.registry.HbmItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public final class BalefireBombScreen extends AbstractMachineScreen<BalefireBombMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/weapon/fstbmbschematic.png");
    private static final int CLOCK_COLOR = 0xFF0000;
    private static final float CLOCK_SCALE = 0.75F;

    private EditBox seconds;

    public BalefireBombScreen(BalefireBombMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TEXTURE, 176, 222);
    }

    @Override
    protected void init() {
        super.init();
        seconds = new EditBox(font, leftPos + 94, topPos + 40, 29, 12, Component.translatable("gui.hbm.balefire_bomb.timer"));
        seconds.setBordered(false);
        seconds.setTextColor(CLOCK_COLOR);
        seconds.setMaxLength(3);
        seconds.setFilter(text -> text.chars().allMatch(Character::isDigit));
        addRenderableWidget(seconds);
    }

    /** The time arrives after the screen opens; a box that is being edited keeps what the player typed. */
    @Override
    protected void containerTick() {
        super.containerTick();
        String time = Integer.toString(menu.getSeconds());
        if (!seconds.isFocused() && !seconds.getValue().equals(time)) {
            seconds.setValue(time);
        }
    }

    private void sendTime() {
        if (seconds.isFocused() && !seconds.getValue().isEmpty()) {
            PacketDistributor.sendToServer(new MachineSettingPayload(BalefireBombMenu.SETTING_SECONDS, Integer.parseInt(seconds.getValue())));
        }
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        boolean handled = super.charTyped(codePoint, modifiers);
        sendTime();
        return handled;
    }

    /** While typing, the inventory key must not close the window. */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (seconds.isFocused() && minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            return true;
        }
        boolean handled = super.keyPressed(keyCode, scanCode, modifiers);
        sendTime();
        return handled;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!menu.isStarted() && isClickWithinArea(142, 35, 18, 18, mouseX, mouseY)) {
            playButtonClick();
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, BalefireBombMenu.BUTTON_START);
            return true;
        }
        boolean handled = super.mouseClicked(mouseX, mouseY, button);
        if (!seconds.isMouseOver(mouseX, mouseY)) {
            setFocused(null);
        }
        return handled;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (BalefireBombBlockEntity.isEgg(menu.getEgg())) {
            blitTexture(guiGraphics, 19, 90, 176, 0, 30, 16);
        }
        if (BalefireBombBlockEntity.isFullBattery(menu.getBattery())) {
            blitTexture(guiGraphics, 88, 93, menu.getBattery().is(HbmItems.BATTERY_TRIXITE.get()) ? 194 : 176, 16, 18, 10);
        }
        if (menu.isStarted()) {
            blitTexture(guiGraphics, 142, 35, 176, 26, 18, 18);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);
        if (BalefireBombBlockEntity.isFullBattery(menu.getBattery())) {
            String time = BalefireBombRenderer.clock(menu.getSeconds());
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(69.0F - font.width(time) * 0.5F, 95.5F, 0.0F);
            guiGraphics.pose().scale(CLOCK_SCALE, CLOCK_SCALE, 1.0F);
            guiGraphics.drawString(font, time, 0, 0, CLOCK_COLOR, false);
            guiGraphics.pose().popPose();
        }
    }
}
