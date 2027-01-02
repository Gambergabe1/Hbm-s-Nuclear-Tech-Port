package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.TurretBlockEntity;
import com.hbm.menu.TurretMenu;
import com.hbm.network.payload.MachineSettingPayload;
import com.hbm.network.payload.TurretNamePayload;
import com.hbm.registry.HbmBlocks;
import com.hbm.turret.Turret;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class TurretScreen extends AbstractMachineScreen<TurretMenu> {
    private static final int NAME_COLOR = 0x00FF00;
    private static final int SETTINGS_X = 8;
    private static final int SETTINGS_Y = 30;
    private static final int SETTING_SPACING = 14;
    private static final int SETTING_SIZE = 10;
    private static final String[] SETTINGS = {"turret.players", "turret.animals", "turret.mobs", "turret.machines"};
    private static final int BUTTON_SIZE = 18;
    private static final int MANY_KILLS = 36;
    private static final int MAX_LISTED_AMMO = 12;

    private enum Button {
        PREVIOUS(7, 81, 176, 58),
        NEXT(43, 81, 194, 58),
        ADD(7, 99, 176, 76),
        REMOVE(43, 99, 194, 76);

        private final int x;
        private final int y;
        private final int u;
        private final int v;

        Button(int x, int y, int u, int v) {
            this.x = x;
            this.y = y;
            this.u = u;
            this.v = v;
        }
    }

    private EditBox nameField;
    private int shownName;

    public TurretScreen(TurretMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, texture(menu.getBlock()), 176, 222, 8, 222 - 94, labelColor(menu.getBlock()), 256, 256);
    }

    private static ResourceLocation texture(Block block) {
        String name = "base";
        if (block == HbmBlocks.TURRET_FRIENDLY.get()) {
            name = "friendly";
        } else if (block == HbmBlocks.TURRET_JEREMY.get()) {
            name = "cannon";
        } else if (block == HbmBlocks.TURRET_TAUON.get()) {
            name = "tau";
        } else if (block == HbmBlocks.TURRET_RICHARD.get()) {
            name = "richard";
        } else if (block == HbmBlocks.TURRET_HOWARD.get()) {
            name = "howard";
        } else if (block == HbmBlocks.TURRET_MAXWELL.get()) {
            name = "maxwell";
        } else if (block == HbmBlocks.TURRET_FRITZ.get()) {
            name = "fritz";
        }
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/weapon/gui_turret_" + name + ".png");
    }

    private static int labelColor(Block block) {
        if (block == HbmBlocks.TURRET_TAUON.get()) {
            return 0x121514;
        }
        if (block == HbmBlocks.TURRET_HOWARD.get()) {
            return 0x04141C;
        }
        if (block == HbmBlocks.TURRET_RICHARD.get()) {
            return 0x433B33;
        }
        if (block == HbmBlocks.TURRET_FRITZ.get()) {
            return 0x808080;
        }
        return block == HbmBlocks.TURRET_MAXWELL.get() ? 0x0C0C0C : 0x373737;
    }

    @Override
    protected void init() {
        super.init();
        String typed = nameField == null ? "" : nameField.getValue();
        nameField = new EditBox(font, leftPos + 11, topPos + 68, 48, 9, Component.empty()) {
            /** Names are written small, so that they fit. */
            @Override
            public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
                String text = getValue();
                if (isFocused() && Util.getMillis() / 500L % 2L == 0L) {
                    text = text.substring(0, getCursorPosition()) + "|" + text.substring(getCursorPosition());
                }
                drawSmall(guiGraphics, Component.literal(text), 12, 69);
            }
        };
        nameField.setBordered(false);
        nameField.setMaxLength(TurretBlockEntity.MAX_NAME_LENGTH);
        nameField.setValue(typed);
        addRenderableWidget(nameField);
    }

    private void drawSmall(GuiGraphics guiGraphics, Component text, int x, int y) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(leftPos + x, topPos + y, 0.0F);
        guiGraphics.pose().scale(0.5F, 0.5F, 1.0F);
        guiGraphics.drawString(font, text, 0, 0, NAME_COLOR, false);
        guiGraphics.pose().popPose();
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        for (Button button : Button.values()) {
            if (isHoveringArea(button.x, button.y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
                blitTexture(guiGraphics, button.x, button.y, button.u, button.v, BUTTON_SIZE, BUTTON_SIZE);
            }
        }
        blitVerticalBar(guiGraphics, 152, 45, 194, 0, 16, 52, (int) (52L * menu.getPower() / menu.getMaxPower()));
        if (menu.hasSetting(TurretBlockEntity.ON)) {
            blitTexture(guiGraphics, 115, 26, 176, 40, BUTTON_SIZE, BUTTON_SIZE);
        }
        for (int i = 0; i < SETTINGS.length; i++) {
            if (menu.hasSetting(TurretBlockEntity.PLAYERS << i)) {
                blitTexture(guiGraphics, SETTINGS_X + SETTING_SPACING * i, SETTINGS_Y, 176, SETTING_SIZE * i, SETTING_SIZE, SETTING_SIZE);
            }
        }
        renderTally(guiGraphics, menu.getKills());
        Turret turret = menu.getTurret();
        if (turret != null && turret.fluid().isPresent()) {
            renderFluid(guiGraphics, menu.getFluid(0), leftPos + 134, topPos + 63, 7, 52, turret.fluid().get().capacity());
        }
        List<String> names = menu.getWhitelist();
        shownName = names.isEmpty() ? 0 : Math.floorMod(shownName, names.size());
        drawSmall(guiGraphics, names.isEmpty() ? Component.translatable("turret.none").withStyle(ChatFormatting.ITALIC) : Component.literal(names.get(shownName)), 12, 51);
    }

    /** One line for each kill, and every fifth goes across. */
    private void renderTally(GuiGraphics guiGraphics, int kills) {
        if (kills >= MANY_KILLS) {
            blitTexture(guiGraphics, 77, 50, 176, 120, 63, 6);
            return;
        }
        for (int group = 0; group * 5 < kills; group++) {
            int lines = Math.min(5, kills - group * 5);
            if (lines == 5) {
                blitTexture(guiGraphics, 77 + 9 * group, 50, 194, 94, 9, 6);
            } else {
                blitTexture(guiGraphics, 77 + 9 * group, 50, 176, 94, lines * 2, 6);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(115, 26, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            toggle(0);
            return true;
        }
        for (int i = 0; i < SETTINGS.length; i++) {
            if (isClickWithinArea(SETTINGS_X + SETTING_SPACING * i, SETTINGS_Y, SETTING_SIZE, SETTING_SIZE, mouseX, mouseY)) {
                toggle(i + 1);
                return true;
            }
        }
        for (Button pressed : Button.values()) {
            if (isClickWithinArea(pressed.x, pressed.y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
                press(pressed);
                return true;
            }
        }
        boolean handled = super.mouseClicked(mouseX, mouseY, button);
        if (!nameField.isMouseOver(mouseX, mouseY)) {
            setFocused(null);
        }
        return handled;
    }

    private void toggle(int setting) {
        PacketDistributor.sendToServer(new MachineSettingPayload(setting, 0));
        playButtonClick();
    }

    private void press(Button button) {
        List<String> names = menu.getWhitelist();
        switch (button) {
            case PREVIOUS -> shownName--;
            case NEXT -> shownName++;
            case ADD -> addName();
            case REMOVE -> {
                if (shownName < names.size()) {
                    PacketDistributor.sendToServer(new TurretNamePayload(names.get(shownName), false));
                }
            }
        }
        playButtonClick();
    }

    private void addName() {
        String name = nameField.getValue().strip();
        if (!name.isEmpty()) {
            PacketDistributor.sendToServer(new TurretNamePayload(name, true));
            nameField.setValue("");
        }
    }

    /** Keeps the key for the inventory from closing the window while a name is being typed. */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (nameField.canConsumeInput() && keyCode != GLFW.GLFW_KEY_ESCAPE) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                addName();
            } else {
                nameField.keyPressed(keyCode, scanCode, modifiers);
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(152, 45, 16, 52, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        }
        for (int i = 0; i < SETTINGS.length; i++) {
            if (isHoveringArea(SETTINGS_X + SETTING_SPACING * i, SETTINGS_Y, SETTING_SIZE, SETTING_SIZE, mouseX, mouseY)) {
                boolean on = menu.hasSetting(TurretBlockEntity.PLAYERS << i);
                Component state = Component.translatable(on ? "turret.on" : "turret.off").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED);
                guiGraphics.renderTooltip(font, Component.translatable(SETTINGS[i], state), mouseX, mouseY);
            }
        }
        Turret turret = menu.getTurret();
        if (turret == null) {
            return;
        }
        if (turret.fluid().isPresent() && isHoveringArea(134, 63, 7, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), turret.fluid().get().capacity(), mouseX, mouseY);
        }
        if (isHoveringArea(79, 62, 54, 54, mouseX, mouseY) && hoveredSlot != null && !hoveredSlot.hasItem() && menu.getCarried().isEmpty()) {
            renderAmmoTooltip(guiGraphics, turret.ammoItems(), mouseX, mouseY);
        }
    }

    /** What goes into the slots for ammunition. */
    private void renderAmmoTooltip(GuiGraphics guiGraphics, List<Item> ammo, int mouseX, int mouseY) {
        if (ammo.isEmpty()) {
            return;
        }
        int highlighted = (int) (Util.getMillis() / 1000L % ammo.size());
        int first = Math.clamp(highlighted - MAX_LISTED_AMMO / 2, 0, Math.max(0, ammo.size() - MAX_LISTED_AMMO));
        List<Component> lines = new ArrayList<>();
        for (int i = first; i < Math.min(ammo.size(), first + MAX_LISTED_AMMO); i++) {
            lines.add(ammo.get(i).getDescription().copy().withStyle(i == highlighted ? ChatFormatting.WHITE : ChatFormatting.DARK_GRAY));
        }
        guiGraphics.renderComponentTooltip(font, lines, mouseX, mouseY);
    }
}
