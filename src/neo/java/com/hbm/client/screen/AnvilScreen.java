package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.AnvilMenu;
import com.hbm.network.payload.AnvilCraftPayload;
import com.hbm.recipe.AnvilConstructionRecipe;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public final class AnvilScreen extends AbstractMachineScreen<AnvilMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_anvil.png");
    private static final int COLUMNS = 5;
    private static final int ROWS = 2;
    private static final int GRID_X = 16;
    private static final int GRID_Y = 71;
    private static final int CELL = 18;
    private static final int PANEL_X = 125;
    private static final int PANEL_STEP = 51;
    private static final int PANEL_TEXT_WIDTH = 42;

    private final List<RecipeHolder<AnvilConstructionRecipe>> recipes;
    private List<RecipeHolder<AnvilConstructionRecipe>> shown;
    private int column;
    @Nullable
    private RecipeHolder<AnvilConstructionRecipe> selected;
    private EditBox search;

    public AnvilScreen(AnvilMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 222);
        recipes = playerInventory.player.level().getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.ANVIL_CONSTRUCTION_TYPE.get()).stream()
            .filter(holder -> holder.value().worksOn(menu.getTier()))
            .sorted(Comparator.comparing((RecipeHolder<AnvilConstructionRecipe> holder) -> holder.value().kindOrDefault())
                .thenComparingInt(holder -> BuiltInRegistries.ITEM.getId(holder.value().icon().getItem()))
                .thenComparing(RecipeHolder::id))
            .toList();
        shown = recipes;
    }

    @Override
    protected void init() {
        super.init();
        String previous = search == null ? "" : search.getValue();
        search = new EditBox(font, leftPos + 10, topPos + 112, 84, 12, Component.translatable("itemGroup.search"));
        search.setBordered(false);
        search.setMaxLength(25);
        search.setValue(previous);
        search.setResponder(text -> filter());
        addRenderableWidget(search);
    }

    private void filter() {
        String text = search.getValue().toLowerCase(Locale.ROOT);
        shown = recipes.stream().filter(holder -> text.isEmpty() || names(holder.value()).anyMatch(name -> name.contains(text))).toList();
        column = 0;
        selected = null;
    }

    private static Stream<String> names(AnvilConstructionRecipe recipe) {
        return Stream.concat(recipe.sizedIngredients().stream().flatMap(ingredient -> Arrays.stream(ingredient.getItems())), recipe.results().stream())
            .map(stack -> stack.getHoverName().getString().toLowerCase(Locale.ROOT));
    }

    private int lastColumn() {
        return Math.max(0, (shown.size() + ROWS - 1) / ROWS - COLUMNS);
    }

    @Nullable
    private RecipeHolder<AnvilConstructionRecipe> recipeAt(int cell) {
        int index = column * ROWS + cell;
        return index < shown.size() ? shown.get(index) : null;
    }

    private static int cellX(int cell) {
        return GRID_X + cell / ROWS * CELL;
    }

    private static int cellY(int cell) {
        return GRID_Y + cell % ROWS * CELL;
    }

    private void scroll(int by) {
        column = Math.clamp(column + by, 0, lastColumn());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean clicked = true;
        if (isClickWithinArea(7, 71, 9, 36, mouseX, mouseY)) {
            scroll(-1);
        } else if (isClickWithinArea(106, 71, 9, 36, mouseX, mouseY)) {
            scroll(1);
        } else if (isClickWithinArea(52, 53, 18, 18, mouseX, mouseY) && selected != null) {
            PacketDistributor.sendToServer(new AnvilCraftPayload(selected.id(), hasShiftDown()));
        } else if (isClickWithinArea(97, 107, 18, 18, mouseX, mouseY)) {
            filter();
        } else {
            clicked = false;
            for (int cell = 0; cell < COLUMNS * ROWS; cell++) {
                RecipeHolder<AnvilConstructionRecipe> recipe = recipeAt(cell);
                if (recipe != null && isClickWithinArea(cellX(cell), cellY(cell), CELL, CELL, mouseX, mouseY)) {
                    selected = recipe == selected ? null : recipe;
                    clicked = true;
                }
            }
        }
        if (clicked) {
            playButtonClick();
            return true;
        }
        if (!search.isMouseOver(mouseX, mouseY)) {
            search.setFocused(false);
            setFocused(null);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (isClickWithinArea(7, GRID_Y, 108, 36, mouseX, mouseY)) {
            scroll(scrollY > 0.0D ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    /** Typing an E into the search box does not close the window. */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return keyCode != GLFW.GLFW_KEY_ESCAPE && (search.keyPressed(keyCode, scanCode, modifiers) || search.canConsumeInput())
            || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top, int button) {
        return super.hasClickedOutside(mouseX, mouseY, left, top, button)
            && !isClickWithinArea(PANEL_X, 17, panelSlide() + 54, 108, mouseX, mouseY);
    }

    private List<Component> describe(AnvilConstructionRecipe recipe) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("info.template_in_p").withStyle(ChatFormatting.YELLOW));
        for (SizedIngredient ingredient : recipe.sizedIngredients()) {
            ItemStack[] items = ingredient.getItems();
            if (items.length > 0) {
                ItemStack item = items[(int) (System.currentTimeMillis() / 1000L % items.length)];
                lines.add(Component.literal(">" + ingredient.count() + "x ").append(item.getHoverName()));
            }
        }
        lines.add(Component.empty());
        lines.add(Component.translatable("info.template_out_p").withStyle(ChatFormatting.YELLOW));
        for (int i = 0; i < recipe.results().size(); i++) {
            ItemStack result = recipe.results().get(i);
            float chance = recipe.chance(i);
            lines.add(Component.literal(">" + result.getCount() + "x ").append(result.getHoverName())
                .append(chance < 1.0F ? " (" + Math.round(chance * 1000.0F) / 10.0F + "%)" : ""));
        }
        return lines;
    }

    /** How far the panel on the right has to come out for its text, which is drawn at half size. */
    private int panelSlide() {
        int width = selected == null ? 0 : describe(selected.value()).stream().mapToInt(font::width).max().orElse(0) / 2;
        return Math.max(0, width - PANEL_TEXT_WIDTH);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int slide = panelSlide();
        for (int x = PANEL_STEP; x <= slide; x += PANEL_STEP) {
            blitTexture(guiGraphics, PANEL_X + x, 17, PANEL_X, 17, 54, 108);
        }
        blitTexture(guiGraphics, PANEL_X + slide, 17, PANEL_X, 17, 54, 108);
        if (search.isFocused()) {
            blitTexture(guiGraphics, 8, 108, 168, 222, 88, 16);
        }
        if (isHoveringArea(7, 71, 9, 36, mouseX, mouseY)) {
            blitTexture(guiGraphics, 7, 71, 176, 186, 9, 36);
        }
        if (isHoveringArea(106, 71, 9, 36, mouseX, mouseY)) {
            blitTexture(guiGraphics, 106, 71, 185, 186, 9, 36);
        }
        if (isHoveringArea(52, 53, 18, 18, mouseX, mouseY)) {
            blitTexture(guiGraphics, 52, 53, 176, 150, 18, 18);
        }
        if (isHoveringArea(97, 107, 18, 18, mouseX, mouseY)) {
            blitTexture(guiGraphics, 97, 107, 176, 168, 18, 18);
        }
        for (int cell = 0; cell < COLUMNS * ROWS; cell++) {
            RecipeHolder<AnvilConstructionRecipe> recipe = recipeAt(cell);
            if (recipe == null) {
                break;
            }
            ItemStack icon = recipe.value().icon();
            guiGraphics.renderItem(icon, leftPos + cellX(cell) + 1, topPos + cellY(cell) + 1);
            guiGraphics.renderItemDecorations(font, icon, leftPos + cellX(cell) + 1, topPos + cellY(cell) + 1);
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, 300.0F);
            blitTexture(guiGraphics, cellX(cell), cellY(cell), CELL + CELL * recipe.value().kindOrDefault().ordinal(), 222, CELL, CELL);
            if (recipe == selected) {
                blitTexture(guiGraphics, cellX(cell), cellY(cell), 0, 222, CELL, CELL);
            }
            guiGraphics.pose().popPose();
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, 61 - font.width(title) / 2, 8, 4210752, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
        if (selected != null) {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().scale(0.5F, 0.5F, 1.0F);
            int y = 50;
            for (Component line : describe(selected.value())) {
                guiGraphics.drawString(font, line, 260, y, 0xFFFFFF, false);
                y += 9;
            }
            guiGraphics.pose().popPose();
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (int cell = 0; cell < COLUMNS * ROWS; cell++) {
            RecipeHolder<AnvilConstructionRecipe> recipe = recipeAt(cell);
            if (recipe != null && isHoveringArea(cellX(cell), cellY(cell), CELL, CELL, mouseX, mouseY)) {
                guiGraphics.renderTooltip(font, recipe.value().icon(), mouseX, mouseY);
            }
        }
    }
}
