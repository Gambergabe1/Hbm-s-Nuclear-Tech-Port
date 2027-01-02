package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.client.state.SatelliteLink;
import com.hbm.network.payload.SatelliteCommandPayload;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.satellite.Satellite;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Where one types the coordinates for a satellite. */
public final class SatelliteCoordinateScreen extends Screen {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/satellites/gui_sat_coord.png");
    private static final int WIDTH = 176;
    private static final int HEIGHT = 126;
    private static final int[] FIELD_Y = {21, 56, 92};
    private static final int[] FRAME_Y = {16, 52, 88};
    private static final int FIELD_X = 66;
    private static final int FRAME_X = 61;
    private static final int BUTTON_X = 133;
    private static final int BUTTON_Y = 52;
    private static final int BUTTON_SIZE = 18;
    private static final int COLOR = 0x00FF00;

    private final EditBox[] fields = new EditBox[FIELD_Y.length];
    private int left;
    private int top;

    private SatelliteCoordinateScreen() {
        super(Component.translatable("item.hbm.sat_coord"));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new SatelliteCoordinateScreen());
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        int[] here = {minecraft.player.getBlockX(), minecraft.player.getBlockY(), minecraft.player.getBlockZ()};
        for (int i = 0; i < fields.length; i++) {
            fields[i] = field(fields[i], FIELD_Y[i], List.of("X", "Y", "Z").get(i), here[i]);
        }
    }

    private EditBox field(@Nullable EditBox previous, int y, String name, int value) {
        EditBox field = new EditBox(font, left + FIELD_X, top + y, 48, 12, Component.literal(name));
        field.setBordered(false);
        field.setTextColor(COLOR);
        field.setMaxLength(9);
        field.setFilter(text -> text.matches("-?\\d*"));
        field.setValue(previous == null ? Integer.toString(value) : previous.getValue());
        return addRenderableWidget(field);
    }

    private static boolean needsHeight(@Nullable Satellite satellite) {
        return satellite != null && satellite.teleports();
    }

    @Nullable
    private static Integer value(EditBox field) {
        try {
            return Integer.valueOf(field.getValue());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public void tick() {
        fields[1].setEditable(needsHeight(SatelliteLink.satellite()));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= left + BUTTON_X && mouseX < left + BUTTON_X + BUTTON_SIZE && mouseY >= top + BUTTON_Y && mouseY < top + BUTTON_Y + BUTTON_SIZE) {
            send();
            return true;
        }
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        setFocused(null);
        return false;
    }

    private void send() {
        Satellite satellite = SatelliteLink.satellite();
        Integer x = value(fields[0]);
        Integer y = needsHeight(satellite) ? value(fields[1]) : Integer.valueOf(0);
        Integer z = value(fields[2]);
        if (satellite != null && satellite.takesCoordinates() && x != null && y != null && z != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(HbmSoundEvents.ITEM_TECH_BLEEP, 1.0F));
            PacketDistributor.sendToServer(new SatelliteCommandPayload(SatelliteLink.frequency(), x, y, z));
            onClose();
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
        for (int i = 0; i < fields.length; i++) {
            if (fields[i].isFocused()) {
                guiGraphics.blit(TEXTURE, left + FRAME_X, top + FRAME_Y[i], 0, 126, 54, 18);
            }
        }
        Satellite satellite = SatelliteLink.satellite();
        if (satellite != null) {
            guiGraphics.blit(TEXTURE, left + 120, top + 17, 194, 0, 7, 7);
            if (satellite.takesCoordinates()) {
                guiGraphics.blit(TEXTURE, left + 120, top + 25, 194, 0, 7, 7);
            }
        }
        if (!needsHeight(satellite)) {
            guiGraphics.blit(TEXTURE, left + FRAME_X, top + FRAME_Y[1], 0, 144, 54, 18);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        fields[1].visible = needsHeight(SatelliteLink.satellite());
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
