package com.hbm.client.screen.rbmk;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.rbmk.RBMKBoilerBlockEntity;
import com.hbm.blockentity.rbmk.RBMKBoilerBlockEntity.SteamType;
import com.hbm.blockentity.rbmk.RBMKColumnType;
import com.hbm.blockentity.rbmk.RBMKConsoleBlockEntity;
import com.hbm.blockentity.rbmk.RBMKConsoleBlockEntity.Reading;
import com.hbm.menu.rbmk.RBMKConsoleMenu;
import com.hbm.network.HbmNetwork;
import com.hbm.network.payload.RBMKConsolePayload.Action;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Locale;

/** Ported from the 1.12.2 GUIRBMKConsole. */
public final class RBMKConsoleScreen extends AbstractContainerScreen<RBMKConsoleMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/reactors/gui_rbmk_console.png");
    private static final String[] GROUPS = {"red", "yellow", "green", "blue", "purple"};
    private static final int GRID_X = 86;
    private static final int GRID_Y = 11;
    private static final int CELL = 10;
    private static final int GRAPH_COLOR = 0xFF4CFF00;
    private static final long SHUTDOWN_COOLDOWN_MS = 3000L;

    private BitSet selection = new BitSet(RBMKConsoleBlockEntity.COLUMNS);
    private boolean shutdownCovered = true;
    private long lastShutdown = -SHUTDOWN_COOLDOWN_MS;
    private EditBox extractionField;

    public RBMKConsoleScreen(RBMKConsoleMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 244;
        imageHeight = 172;
    }

    @Override
    protected void init() {
        super.init();
        String previous = extractionField == null ? "" : extractionField.getValue();
        extractionField = new EditBox(font, leftPos + 9, topPos + 84, 35, 9, Component.translatable("container.rbmkControl"));
        extractionField.setTextColor(0x00FF00);
        extractionField.setBordered(false);
        extractionField.setMaxLength(3);
        extractionField.setFilter(text -> text.chars().allMatch(Character::isDigit));
        extractionField.setValue(previous);
        addRenderableWidget(extractionField);
    }

    @Nullable
    private RBMKConsoleBlockEntity console() {
        return minecraft.level != null && minecraft.level.getBlockEntity(menu.getPos()) instanceof RBMKConsoleBlockEntity console
            ? console : null;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        RBMKConsoleBlockEntity console = console();
        if (console != null) {
            List<Component> tooltip = tooltip(console, mouseX, mouseY);
            if (!tooltip.isEmpty()) {
                guiGraphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        blit(guiGraphics, 0, 0, 0, 0, imageWidth, imageHeight);
        if (shutdownCovered) {
            blit(guiGraphics, 30, 138, 228, 172, 28, 28);
        } else if (lastShutdown + SHUTDOWN_COOLDOWN_MS >= Util.getMillis()) {
            blit(guiGraphics, 30, 136, 228, 228, 28, 28);
        }

        RBMKConsoleBlockEntity console = console();
        if (console == null) {
            return;
        }
        for (int slot = 0; slot < RBMKConsoleBlockEntity.SCREENS; slot++) {
            blit(guiGraphics, 6 + 40 * (slot % 2), 8 + 21 * (slot / 2), console.reading(slot).textureX(), 238, 18, 18);
        }
        blit(guiGraphics, 62, 83, console.reading(RBMKConsoleBlockEntity.GRAPH).textureX() * 10 / 18, 228, 10, 10);

        for (int i = 0; i < RBMKConsoleBlockEntity.COLUMNS; i++) {
            CompoundTag column = console.column(i);
            if (column != null) {
                int x = GRID_X + CELL * (i % RBMKConsoleBlockEntity.WIDTH);
                int y = GRID_Y + CELL * (i / RBMKConsoleBlockEntity.WIDTH);
                renderColumn(guiGraphics, console.columnType(i), column, x, y);
                if (selection.get(i)) {
                    blit(guiGraphics, x, y, 0, 192, CELL, CELL);
                }
            }
        }
        renderGraph(guiGraphics, console.history());
    }

    private void renderColumn(GuiGraphics guiGraphics, RBMKColumnType type, CompoundTag column, int x, int y) {
        blit(guiGraphics, x, y, type.consoleTextureX(), 172, CELL, CELL);
        gauge(guiGraphics, x, y + CELL, 0, 192, 10, 10, (column.getDouble("heat") - 20.0D) / column.getDouble("max_heat"));

        switch (type) {
            case CONTROL -> {
                int color = column.getInt("color");
                if (color >= 0) {
                    blit(guiGraphics, x, y, color * CELL, 202, CELL, CELL);
                }
                int inserted = 8 - Mth.ceil(column.getDouble("level") * 8.0D);
                if (inserted > 0) {
                    blit(guiGraphics, x + 4, y + 1, 24, 183, 2, inserted);
                }
            }
            case FUEL -> {
                if (column.contains("c_heat")) {
                    double heat = (column.getDouble("c_heat") - 20.0D) / column.getDouble("c_max_heat");
                    gauge(guiGraphics, x + 1, y + CELL - 1, 11, 191, 2, 8, heat);
                    gauge(guiGraphics, x + 4, y + CELL - 1, 14, 191, 2, 8, column.getDouble("enrichment"));
                }
            }
            case BOILER -> {
                gauge(guiGraphics, x + 1, y + CELL - 1, 41, 191, 3, 8, column.getInt("water") / (double) column.getInt("max_water"));
                gauge(guiGraphics, x + 6, y + CELL - 1, 46, 191, 3, 8, column.getInt("steam") / (double) column.getInt("max_steam"));
                int steamType = column.getInt("steam_type");
                blit(guiGraphics, x + 4, y + 1 + 2 * steamType, 44, 183 + 2 * steamType, 2, 2);
            }
            case OUTGASSER -> gauge(guiGraphics, x + 6, y + CELL - 1, 46, 191, 3, 8, column.getInt("gas") / (double) column.getInt("max_gas"));
            default -> {
            }
        }
    }

    /** Draws a bar upwards from {@code bottom}; {@code v} is the lower edge of the bar in the texture. */
    private void gauge(GuiGraphics guiGraphics, int x, int bottom, int u, int v, int width, int height, double fill) {
        int filled = Mth.clamp(Mth.ceil(fill * height), 0, height);
        if (filled > 0) {
            blit(guiGraphics, x, bottom - filled, u, v - filled, width, filled);
        }
    }

    private void renderGraph(GuiGraphics guiGraphics, int[] history) {
        int max = 2 * history[history.length / 2];
        for (int value : history) {
            max = Math.max(max, value);
        }
        int width = 72;
        int height = 34;
        int previousY = -1;
        for (int x = 0; x < width; x++) {
            double index = x * (history.length - 1) / (double) (width - 1);
            int left = (int) index;
            int right = Math.min(left + 1, history.length - 1);
            double value = max <= 0 ? 0.0D : Mth.lerp(index - left, history[left], history[right]) / max;
            int y = topPos + 98 + height - 1 - (int) Math.round(value * (height - 1));
            int from = previousY < 0 ? y : Math.min(y, previousY);
            int to = previousY < 0 ? y : Math.max(y, previousY);
            guiGraphics.fill(leftPos + 8 + x, from, leftPos + 9 + x, to + 1, GRAPH_COLOR);
            previousY = y;
        }
    }

    private List<Component> tooltip(RBMKConsoleBlockEntity console, double mouseX, double mouseY) {
        int hovered = cellAt(mouseX, mouseY);
        if (hovered >= 0) {
            CompoundTag column = console.column(hovered);
            return column == null ? List.of() : describe(console.columnType(hovered), column);
        }
        for (int slot = 0; slot < RBMKConsoleBlockEntity.SCREENS; slot++) {
            int x = 6 + 40 * (slot % 2);
            int y = 8 + 21 * (slot / 2);
            if (within(x, y, 18, 18, mouseX, mouseY)) {
                return describeDisplay(console, slot);
            }
            if (within(x + 18, y, 18, 18, mouseX, mouseY)) {
                return List.of(Component.translatable("rbmk.console.assign", slot + 1));
            }
        }
        if (within(62, 83, 10, 10, mouseX, mouseY)) {
            return List.of(name(console.reading(RBMKConsoleBlockEntity.GRAPH)));
        }
        if (within(72, 83, 10, 10, mouseX, mouseY)) {
            return List.of(Component.translatable("rbmk.console.assignG"));
        }
        if (within(6, 96, 76, 38, mouseX, mouseY)) {
            return describeDisplay(console, RBMKConsoleBlockEntity.GRAPH);
        }
        if (within(61, 70, 10, 10, mouseX, mouseY)) {
            return List.of(Component.literal("Select all control rods"));
        }
        if (within(72, 70, 10, 10, mouseX, mouseY)) {
            return List.of(Component.literal("Deselect all"));
        }
        for (int i = 0; i < GROUPS.length; i++) {
            if (within(6 + i * 11, 70, 10, 10, mouseX, mouseY)) {
                return List.of(Component.literal("Select " + GROUPS[i] + " group"));
            }
        }
        return List.of();
    }

    private static Component name(Reading reading) {
        return Component.translatable("rbmk.console." + reading.name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.YELLOW);
    }

    private static List<Component> describeDisplay(RBMKConsoleBlockEntity console, int slot) {
        Reading reading = console.reading(slot);
        if (reading == Reading.NONE) {
            return List.of(name(reading));
        }
        String value = Double.toString(Math.floor(console.value(slot) * 10.0D) / 10.0D);
        Component text = switch (reading) {
            case COL_TEMP -> Component.translatable("rbmk.screen.temp", value + "°C");
            case FUEL_TEMP -> Component.translatable("rbmk.screen.core", value + "°C");
            case ROD_EXTRACTION -> Component.translatable("rbmk.screen.rod", value + "%");
            case FUEL_DEPLETION -> Component.translatable("rbmk.screen.depletion", value + "%");
            case FUEL_POISON -> Component.translatable("rbmk.screen.xenon", value + "%");
            default -> Component.translatable("rbmk.screen.flux", value);
        };
        return List.of(name(reading), text);
    }

    private static List<Component> describe(RBMKColumnType type, CompoundTag column) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(type.name()));
        line(lines, ChatFormatting.YELLOW, "rbmk.heat", celsius(column, "heat"));
        switch (type) {
            case FUEL -> {
                Component rod = Component.translatable("rbmk.rod.name");
                if (!column.contains("rod_name")) {
                    lines.add(rod.copy().withStyle(ChatFormatting.DARK_AQUA));
                    break;
                }
                lines.add(rod.copy().append(" ").append(Component.translatable(column.getString("rod_name"))).withStyle(ChatFormatting.DARK_AQUA));
                line(lines, ChatFormatting.GREEN, "rbmk.rod.flux", (int) column.getDouble("flux"));
                line(lines, ChatFormatting.DARK_GREEN, "rbmk.rod.depletion", round((1.0D - column.getDouble("enrichment")) * 100.0D, 1000) + "%");
                line(lines, ChatFormatting.DARK_PURPLE, "rbmk.rod.xenon", round(column.getDouble("xenon"), 1000) + "%");
                line(lines, ChatFormatting.RED, "rbmk.rod.skinTemp", celsius(column, "c_heat"), celsius(column, "c_max_heat"));
                line(lines, ChatFormatting.DARK_RED, "rbmk.rod.coreTemp", celsius(column, "c_core_heat"));
                line(lines, ChatFormatting.DARK_RED, "trait.rbmk.meltdown", round(column.getDouble("meltdown"), 1000) + "%");
            }
            case BOILER -> {
                int water = column.getInt("water");
                int maxWater = column.getInt("max_water");
                int steam = column.getInt("steam");
                int maxSteam = column.getInt("max_steam");
                double permeability = RBMKBoilerBlockEntity.permeability(steam / (double) maxSteam, water / (double) maxWater);
                line(lines, ChatFormatting.GOLD, "rbmk.boiler.fluxop", round(permeability * 100.0D, 100));
                line(lines, ChatFormatting.BLUE, "rbmk.boiler.water", water, maxWater);
                line(lines, ChatFormatting.WHITE, "rbmk.boiler.steam", steam, maxSteam);
                Component fluid = SteamType.byIndex(column.getInt("steam_type")).fluid().getFluidType().getDescription();
                line(lines, ChatFormatting.YELLOW, "rbmk.boiler.type", fluid);
            }
            case CONTROL -> {
                int color = column.getInt("color");
                if (color >= 0 && color < GROUPS.length) {
                    line(lines, ChatFormatting.YELLOW, "rbmk.control." + GROUPS[color]);
                }
                line(lines, ChatFormatting.YELLOW, "rbmk.control.level", (int) (column.getDouble("level") * 100.0D) + "%");
            }
            case OUTGASSER -> {
                double flux = column.getDouble("used_flux");
                double progress = column.getDouble("progress");
                double required = column.getDouble("max_progress");
                line(lines, ChatFormatting.GREEN, "rbmk.outgasser.flux", round(flux, 100));
                line(lines, ChatFormatting.YELLOW, "rbmk.outgasser.gas", column.getInt("gas"), column.getInt("max_gas"));
                if (required > 0.0D) {
                    line(lines, ChatFormatting.AQUA, "rbmk.outgasser.progress", round(progress, 10), required, round(progress / required * 100.0D, 10));
                    if (flux > 0.0D) {
                        line(lines, ChatFormatting.GREEN, "rbmk.outgasser.eta", round((required - progress) / flux / 20.0D, 10) + "s");
                    }
                }
            }
            default -> {
            }
        }
        if (column.getBoolean("moderated")) {
            line(lines, ChatFormatting.GREEN, "rbmk.moderated");
        }
        return lines;
    }

    private static void line(List<Component> lines, ChatFormatting color, String key, Object... values) {
        lines.add(Component.translatable(key, values).withStyle(color));
    }

    private static String celsius(CompoundTag column, String key) {
        return round(column.getDouble(key), 10) + "°C";
    }

    private static double round(double value, int precision) {
        return Math.floor(value * precision) / precision;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        RBMKConsoleBlockEntity console = console();
        if (console != null && press(console, mouseX, mouseY)) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean press(RBMKConsoleBlockEntity console, double mouseX, double mouseY) {
        int cell = cellAt(mouseX, mouseY);
        if (cell >= 0 && console.column(cell) != null) {
            selection.flip(cell);
            return click(selection.get(cell) ? 1.0F : 0.75F);
        }
        if (within(72, 70, 10, 10, mouseX, mouseY)) {
            selection = new BitSet(RBMKConsoleBlockEntity.COLUMNS);
            return click(0.5F);
        }
        if (within(61, 70, 10, 10, mouseX, mouseY)) {
            selection = console.select(type -> type == RBMKColumnType.CONTROL);
            return click(1.5F);
        }
        for (int i = 0; i < GROUPS.length; i++) {
            if (within(6 + i * 11, 70, 10, 10, mouseX, mouseY)) {
                int group = i;
                selection = console.select(type -> type == RBMKColumnType.CONTROL);
                selection.stream().filter(index -> console.column(index).getInt("color") != group).forEach(selection::clear);
                return click(0.8F + i * 0.1F);
            }
        }
        if (within(30, 138, 28, 28, mouseX, mouseY)) {
            return pressShutdown(console);
        }
        if (within(48, 82, 12, 12, mouseX, mouseY)) {
            return applyExtraction();
        }
        for (int slot = 0; slot < RBMKConsoleBlockEntity.SCREENS; slot++) {
            int x = 6 + 40 * (slot % 2);
            int y = 8 + 21 * (slot / 2);
            if (within(x, y, 18, 18, mouseX, mouseY)) {
                return send(Action.CYCLE_READING, slot);
            }
            if (within(x + 18, y, 18, 18, mouseX, mouseY)) {
                return send(Action.ASSIGN_COLUMNS, slot);
            }
        }
        if (within(62, 83, 10, 10, mouseX, mouseY)) {
            return send(Action.CYCLE_READING, RBMKConsoleBlockEntity.GRAPH);
        }
        if (within(72, 83, 10, 10, mouseX, mouseY)) {
            return send(Action.ASSIGN_COLUMNS, RBMKConsoleBlockEntity.GRAPH);
        }
        return false;
    }

    /** AZ-5: the first press opens the cover, the next one inserts every control rod. */
    private boolean pressShutdown(RBMKConsoleBlockEntity console) {
        if (shutdownCovered) {
            shutdownCovered = false;
            return play(HbmSoundEvents.BLOCK_RBMK_AZ5_COVER, 0.5F);
        }
        if (lastShutdown + SHUTDOWN_COOLDOWN_MS < Util.getMillis()) {
            lastShutdown = Util.getMillis();
            play(HbmSoundEvents.BLOCK_SHUTDOWN, 1.0F);
            HbmNetwork.sendConsoleAction(menu.getPos(), Action.SET_RODS, 0, console.select(type -> type == RBMKColumnType.CONTROL));
            click(1.0F);
        }
        return true;
    }

    private boolean applyExtraction() {
        if (extractionField.getValue().isEmpty()) {
            return true;
        }
        int percent = Mth.clamp(Integer.parseInt(extractionField.getValue()), 0, 100);
        extractionField.setValue(Integer.toString(percent));
        return send(Action.SET_RODS, percent);
    }

    private boolean send(Action action, int value) {
        HbmNetwork.sendConsoleAction(menu.getPos(), action, value, selection);
        return click(1.0F);
    }

    private boolean click(float pitch) {
        return play(SoundEvents.UI_BUTTON_CLICK.value(), pitch);
    }

    private boolean play(SoundEvent sound, float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (extractionField.isFocused() && keyCode != GLFW.GLFW_KEY_ESCAPE) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                return applyExtraction();
            }
            // Keeps the inventory key from closing the console while typing.
            extractionField.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private int cellAt(double mouseX, double mouseY) {
        int size = CELL * RBMKConsoleBlockEntity.WIDTH;
        if (!within(GRID_X, GRID_Y, size, size, mouseX, mouseY)) {
            return -1;
        }
        int column = (int) (mouseX - leftPos - GRID_X) / CELL;
        int row = (int) (mouseY - topPos - GRID_Y) / CELL;
        return column + row * RBMKConsoleBlockEntity.WIDTH;
    }

    private boolean within(int x, int y, int width, int height, double mouseX, double mouseY) {
        double localX = mouseX - leftPos;
        double localY = mouseY - topPos;
        return localX >= x && localX < x + width && localY >= y && localY < y + height;
    }

    private void blit(GuiGraphics guiGraphics, int x, int y, int u, int v, int width, int height) {
        guiGraphics.blit(TEXTURE, leftPos + x, topPos + y, u, v, width, height);
    }
}
