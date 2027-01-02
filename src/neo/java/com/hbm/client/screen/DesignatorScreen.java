package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.missile.MissileTarget;
import com.hbm.network.payload.DesignatorPayload;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import org.jetbrains.annotations.Nullable;

/** Where one types the coordinates into a manual designator. */
public final class DesignatorScreen extends Screen {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_designator.png");
    private static final int WIDTH = 176;
    private static final int HEIGHT = 126;
    private static final int FIELD_COLOR = 0xCC24B5;
    private static final int BUTTON_SIZE = 18;
    private static final int PRESSED_TICKS = 5;
    private static final int MAX_DISTANCE = 99_999_999;

    private enum Button {
        FLIP_X(14, 33, "gui.designator.flip_x"),
        FLIP_Z(14, 55, "gui.designator.flip_z"),
        HERE(112, 87, "gui.designator.here"),
        SAVE(139, 87, "gui.designator.save");

        private final int x;
        private final int y;
        private final String hint;

        Button(int x, int y, String hint) {
            this.x = x;
            this.y = y;
            this.hint = hint;
        }
    }

    private final InteractionHand hand;
    @Nullable
    private final MissileTarget saved;
    private EditBox xField;
    private EditBox zField;
    private int left;
    private int top;
    @Nullable
    private Button pressed;
    private int pressedTicks;

    private DesignatorScreen(ItemStack stack, InteractionHand hand) {
        super(Component.translatable("gui.designator"));
        this.hand = hand;
        this.saved = stack.get(HbmDataComponents.MISSILE_TARGET);
    }

    public static void open(ItemStack stack, InteractionHand hand) {
        Minecraft.getInstance().setScreen(new DesignatorScreen(stack, hand));
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        xField = field(xField, 38, "X", saved == null ? 0 : saved.x());
        zField = field(zField, 60, "Z", saved == null ? 0 : saved.z());
    }

    private EditBox field(@Nullable EditBox previous, int y, String name, int value) {
        EditBox field = new EditBox(font, left + 38, top + y, 115, 10, Component.literal(name));
        field.setBordered(false);
        field.setTextColor(FIELD_COLOR);
        field.setMaxLength(10);
        field.setFilter(text -> text.matches("-?\\d*"));
        field.setValue(previous == null ? Integer.toString(value) : previous.getValue());
        return addRenderableWidget(field);
    }

    private static int value(EditBox field) {
        try {
            return Integer.parseInt(field.getValue());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private boolean isOver(Button button, double mouseX, double mouseY) {
        return mouseX >= left + button.x && mouseX < left + button.x + BUTTON_SIZE && mouseY >= top + button.y && mouseY < top + button.y + BUTTON_SIZE;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        for (Button button : Button.values()) {
            if (isOver(button, mouseX, mouseY)) {
                press(button);
                return true;
            }
        }
        if (super.mouseClicked(mouseX, mouseY, mouseButton)) {
            return true;
        }
        setFocused(null);
        return false;
    }

    private void press(Button button) {
        pressed = button;
        pressedTicks = PRESSED_TICKS;
        SoundEvent sound = HbmSoundEvents.BLOCK_BUTTON_YES;
        switch (button) {
            case FLIP_X -> xField.setValue(Integer.toString(-value(xField)));
            case FLIP_Z -> zField.setValue(Integer.toString(-value(zField)));
            case HERE -> {
                xField.setValue(Integer.toString(minecraft.player.getBlockX()));
                zField.setValue(Integer.toString(minecraft.player.getBlockZ()));
            }
            case SAVE -> {
                sound = HbmSoundEvents.ITEM_TECH_BLEEP;
                PacketDistributor.sendToServer(new DesignatorPayload(new MissileTarget(value(xField), value(zField)), hand == InteractionHand.OFF_HAND));
            }
        }
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
    }

    @Override
    public void tick() {
        if (pressedTicks > 0 && --pressedTicks == 0) {
            pressed = null;
        }
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (super.keyPressed(key, scanCode, modifiers)) {
            return true;
        }
        if (getFocused() == null && minecraft.options.keyInventory.matches(key, scanCode)) {
            onClose();
            return true;
        }
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.blit(TEXTURE, left, top, 0, 0, WIDTH, HEIGHT);
        if (xField.isFocused()) {
            guiGraphics.blit(TEXTURE, left + 32, top + 33, 0, 126, 125, 18);
        }
        if (zField.isFocused()) {
            guiGraphics.blit(TEXTURE, left + 32, top + 55, 0, 126, 125, 18);
        }
        if (pressed == Button.HERE) {
            guiGraphics.blit(TEXTURE, left + pressed.x, top + pressed.y, 176, 0, BUTTON_SIZE, BUTTON_SIZE);
        } else if (pressed == Button.SAVE) {
            guiGraphics.blit(TEXTURE, left + pressed.x, top + pressed.y, 194, 0, BUTTON_SIZE, BUTTON_SIZE);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(font, title, left + WIDTH / 2, top + 12, 0xCCCCCC);
        double distance = Mth.length(value(xField) - minecraft.player.getX(), value(zField) - minecraft.player.getZ());
        String text = (int) Math.min(distance, MAX_DISTANCE) + " m";
        guiGraphics.drawString(font, text, left + 97 - font.width(text), top + 93, 0x0091FF, false);
        for (Button button : Button.values()) {
            if (isOver(button, mouseX, mouseY)) {
                guiGraphics.renderTooltip(font, Component.translatable(button.hint), mouseX, mouseY);
            }
        }
        if (mouseX >= left + 34 && mouseX < left + 101 && mouseY >= top + 89 && mouseY < top + 103) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.designator.distance"), mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
