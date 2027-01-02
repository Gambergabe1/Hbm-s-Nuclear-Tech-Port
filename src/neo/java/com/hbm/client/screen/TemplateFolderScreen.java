package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.item.SirenTrackItem;
import com.hbm.item.machine.ChemistryTemplateItem;
import com.hbm.item.machine.CrucibleTemplateItem;
import com.hbm.machine.PressRecipeRegistry;
import com.hbm.network.payload.TemplatePayload;
import com.hbm.recipe.AssemblerRecipe;
import com.hbm.recipe.ChemistryRecipe;
import com.hbm.recipe.CrucibleAlloyingRecipe;
import com.hbm.registry.HbmRecipeSerializers;
import com.hbm.siren.SirenTrack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Catalogue of press stamps and of the templates for assemblers, chemical plants and crucibles. */
public final class TemplateFolderScreen extends Screen {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_planner.png");
    private static final int WIDTH = 176;
    private static final int HEIGHT = 229;
    private static final int COLUMNS = 5;
    private static final int PAGE_SIZE = COLUMNS * 7;
    private static final int SPACING = 27;
    private static final int BUTTON = 18;

    private final List<Entry> entries = new ArrayList<>();
    private List<Entry> shown = List.of();
    private EditBox search;
    private int left;
    private int top;
    private int page;

    /** @param texture drawn instead of the icon, if not null */
    private record Entry(Component name, ItemStack icon, @Nullable ResourceLocation texture, TemplatePayload payload) {
        Entry(ItemStack icon, TemplatePayload payload) {
            this(icon.getHoverName(), icon, null, payload);
        }
    }

    private TemplateFolderScreen() {
        super(Component.translatable("item.hbm.template_folder"));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new TemplateFolderScreen());
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        entries.clear();
        for (Item stamp : PressRecipeRegistry.getShapedStamps()) {
            entries.add(new Entry(new ItemStack(stamp), new TemplatePayload(BuiltInRegistries.ITEM.getKey(stamp), TemplatePayload.Kind.STAMP)));
        }
        List<RecipeHolder<AssemblerRecipe>> recipes = new ArrayList<>(minecraft.level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.ASSEMBLING_TYPE.get()));
        recipes.sort(Comparator.comparingInt((RecipeHolder<AssemblerRecipe> holder) -> BuiltInRegistries.ITEM.getId(holder.value().result().getItem()))
            .thenComparing(RecipeHolder::id));
        recipes.forEach(holder -> entries.add(new Entry(holder.value().result(), new TemplatePayload(holder.id(), TemplatePayload.Kind.RECIPE))));
        minecraft.level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.CHEMISTRY_TYPE.get()).stream()
            .sorted(Comparator.comparing(RecipeHolder::id))
            .map(this::chemistryEntry)
            .forEach(entries::add);
        minecraft.level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.CRUCIBLE_ALLOYING_TYPE.get()).stream()
            .sorted(Comparator.comparing(RecipeHolder::id))
            .map(TemplateFolderScreen::crucibleEntry)
            .forEach(entries::add);
        minecraft.level.registryAccess().registryOrThrow(SirenTrack.REGISTRY).holders()
            .forEach(track -> entries.add(new Entry(SirenTrackItem.create(track), new TemplatePayload(track.key().location(), TemplatePayload.Kind.SIREN_TRACK))));

        String previous = search == null ? "" : search.getValue();
        search = new EditBox(font, left + 61, top + 213, 48, 12, Component.translatable("itemGroup.search"));
        search.setBordered(false);
        search.setMaxLength(100);
        search.setValue(previous);
        search.setResponder(text -> {
            page = 0;
            filter();
        });
        addRenderableWidget(search);
        filter();
    }

    private Entry chemistryEntry(RecipeHolder<ChemistryRecipe> holder) {
        ChemistryRecipe recipe = holder.value();
        ItemStack icon;
        String product;
        if (recipe.results().isEmpty()) {
            FluidStack fluid = recipe.fluidResults().getFirst();
            icon = FluidUtil.getFilledBucket(fluid);
            product = fluid.getHoverName().getString();
        } else {
            icon = recipe.results().getFirst();
            product = icon.getHoverName().getString();
        }
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(
            holder.id().getNamespace(), "textures/items/chem_icon_" + ChemistryTemplateItem.getShortName(holder.id()) + ".png");
        return new Entry(
            ChemistryTemplateItem.getProcessName(holder.id(), product),
            icon,
            minecraft.getResourceManager().getResource(texture).isPresent() ? texture : null,
            new TemplatePayload(holder.id(), TemplatePayload.Kind.RECIPE)
        );
    }

    private static Entry crucibleEntry(RecipeHolder<CrucibleAlloyingRecipe> holder) {
        String product = holder.value().results().getFirst().material().value().name().getString();
        return new Entry(CrucibleTemplateItem.getProcessName(holder.id(), product), holder.value().iconStack(), null, new TemplatePayload(holder.id(), TemplatePayload.Kind.RECIPE));
    }

    private void filter() {
        String text = search.getValue().toLowerCase(Locale.ROOT);
        shown = entries.stream().filter(entry -> entry.name.getString().toLowerCase(Locale.ROOT).contains(text)).toList();
    }

    private int lastPage() {
        return Math.max(0, (shown.size() - 1) / PAGE_SIZE);
    }

    private static boolean over(int x, int y, double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + BUTTON && mouseY >= y && mouseY < y + BUTTON;
    }

    private int buttonX(int index) {
        return left + 25 + SPACING * (index % COLUMNS);
    }

    private int buttonY(int index) {
        return top + 26 + SPACING * (index / COLUMNS);
    }

    private int arrowX(boolean next) {
        return next ? left + 25 + SPACING * 4 + BUTTON : left + 25 - BUTTON;
    }

    private int arrowY() {
        return top + 26 + SPACING * 3;
    }

    private int countOnPage() {
        return Math.min(PAGE_SIZE, shown.size() - page * PAGE_SIZE);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.blit(TEXTURE, left, top, 0, 0, WIDTH, HEIGHT);
        if (search.isFocused()) {
            guiGraphics.blit(TEXTURE, left + 45, top + 211, 176, 54, 72, 12);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        String pages = page + 1 + "/" + (lastPage() + 1);
        guiGraphics.drawString(font, pages, left + (WIDTH - font.width(pages)) / 2, top + 10, 4210752, false);
        Component tooltip = null;
        for (int i = 0; i < countOnPage(); i++) {
            Entry entry = shown.get(page * PAGE_SIZE + i);
            boolean hovered = over(buttonX(i), buttonY(i), mouseX, mouseY);
            guiGraphics.blit(TEXTURE, buttonX(i), buttonY(i), hovered ? 194 : 176, 0, BUTTON, BUTTON);
            if (entry.texture != null) {
                guiGraphics.blit(entry.texture, buttonX(i) + 1, buttonY(i) + 1, 0, 0, 16, 16, 16, 16);
            } else {
                guiGraphics.renderItem(entry.icon, buttonX(i) + 1, buttonY(i) + 1);
                guiGraphics.renderItemDecorations(font, entry.icon, buttonX(i) + 1, buttonY(i) + 1);
            }
            if (hovered) {
                tooltip = entry.name;
            }
        }
        for (boolean next : new boolean[] {false, true}) {
            if (next ? page < lastPage() : page > 0) {
                boolean hovered = over(arrowX(next), arrowY(), mouseX, mouseY);
                guiGraphics.blit(TEXTURE, arrowX(next), arrowY(), hovered ? 194 : 176, next ? 36 : 18, BUTTON, BUTTON);
            }
        }
        if (tooltip != null) {
            guiGraphics.renderTooltip(font, tooltip, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = 0; i < countOnPage(); i++) {
            if (over(buttonX(i), buttonY(i), mouseX, mouseY)) {
                PacketDistributor.sendToServer(shown.get(page * PAGE_SIZE + i).payload);
                return clicked();
            }
        }
        if (page > 0 && over(arrowX(false), arrowY(), mouseX, mouseY)) {
            page--;
            return clicked();
        }
        if (page < lastPage() && over(arrowX(true), arrowY(), mouseX, mouseY)) {
            page++;
            return clicked();
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean clicked() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        page = Math.clamp(page - (int) Math.signum(scrollY), 0, lastPage());
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!search.isFocused() && minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
