package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.network.payload.BobmazonOrderPayload;
import com.hbm.recipe.BobmazonOffer;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** The offers in a catalog. */
public final class BobmazonScreen extends Screen {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_bobmazon.png");
    private static final int WIDTH = 176;
    private static final int HEIGHT = 229;
    private static final int PAGE_SIZE = 3;
    private static final int SPACING = 54;
    private static final int BUTTON = 18;
    private static final int ARROW_Y = 107;
    private static final int TEXT_X = 54;
    private static final int TEXT_COLOR = 0x404040;
    private static final int COMMENT_COLOR = 0x222222;
    private static final float NAME_SCALE = 0.65F;
    private static final float COMMENT_SCALE = 0.5F;
    private static final int NAME_WIDTH = 95;

    private final BobmazonOffer.Catalog catalog;
    private List<RecipeHolder<BobmazonOffer>> offers = List.of();
    private int left;
    private int top;
    private int page;

    private BobmazonScreen(BobmazonOffer.Catalog catalog) {
        super(Component.translatable("item.hbm.bobmazon_" + catalog.getSerializedName()));
        this.catalog = catalog;
    }

    public static void open(BobmazonOffer.Catalog catalog) {
        Minecraft.getInstance().setScreen(new BobmazonScreen(catalog));
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        offers = minecraft.level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.BOBMAZON_TYPE.get()).stream()
            .filter(holder -> holder.value().catalog() == catalog)
            .sorted(Comparator.comparingInt((RecipeHolder<BobmazonOffer> holder) -> holder.value().position()).thenComparing(RecipeHolder::id))
            .toList();
        page = Math.min(page, lastPage());
    }

    private int lastPage() {
        return Math.max(0, (offers.size() - 1) / PAGE_SIZE);
    }

    private int countOnPage() {
        return Math.min(PAGE_SIZE, offers.size() - page * PAGE_SIZE);
    }

    private int arrowX(boolean next) {
        return left + (next ? 151 : 7);
    }

    private static boolean over(int x, int y, double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + BUTTON && mouseY >= y && mouseY < y + BUTTON;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.blit(TEXTURE, left, top, 0, 0, WIDTH, HEIGHT);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        String pages = page + 1 + "/" + (lastPage() + 1);
        guiGraphics.drawString(font, pages, left + (WIDTH - font.width(pages)) / 2, top + 205, TEXT_COLOR, false);
        for (boolean next : new boolean[] {false, true}) {
            if (next ? page < lastPage() : page > 0) {
                boolean hovered = over(arrowX(next), top + ARROW_Y, mouseX, mouseY);
                guiGraphics.blit(TEXTURE, arrowX(next), top + ARROW_Y, hovered ? 194 : 176, next ? 36 : 18, BUTTON, BUTTON);
            }
        }
        for (int i = 0; i < countOnPage(); i++) {
            renderOffer(guiGraphics, offers.get(page * PAGE_SIZE + i).value(), top + i * SPACING, mouseX, mouseY);
        }
        for (int i = 0; i < countOnPage(); i++) {
            BobmazonOffer offer = offers.get(page * PAGE_SIZE + i).value();
            if (over(left + 34, top + 35 + i * SPACING, mouseX, mouseY)) {
                guiGraphics.renderTooltip(font, offer.result(), mouseX, mouseY);
            } else if (offer.requirement().isPresent() && over(left + 34, top + 53 + i * SPACING, mouseX, mouseY)) {
                guiGraphics.renderTooltip(font, requirementText(offer.requirement().get()), mouseX, mouseY);
            }
        }
    }

    private void renderOffer(GuiGraphics guiGraphics, BobmazonOffer offer, int y, int mouseX, int mouseY) {
        boolean hovered = over(left + 34, y + 35, mouseX, mouseY);
        guiGraphics.blit(TEXTURE, left + 34, y + 35, hovered ? 194 : 176, 0, BUTTON, BUTTON);
        guiGraphics.renderItem(offer.result(), left + 35, y + 36);
        offer.requirement().ifPresent(requirement -> guiGraphics.renderItem(requirement.icon(), left + 35, y + 54));

        int rating = offer.review().map(BobmazonOffer.Review::rating).orElse(0);
        guiGraphics.blit(TEXTURE, left + 53, y + 49, 176, 62, 39, 8);
        guiGraphics.blit(TEXTURE, left + 53, y + 49, 176, 54, Math.max(0, rating * 4 - 1), 8);

        ItemStack result = offer.result();
        Component name = Component.translatable("gui.hbm.bobmazon.offer", result.getHoverName(), result.getCount());
        drawScaled(guiGraphics, name, y + 41, Math.min(NAME_SCALE, (float) NAME_WIDTH / font.width(name)), TEXT_COLOR);
        Component price = Component.translatable(offer.price() == 1 ? "gui.hbm.bobmazon.price.single" : "gui.hbm.bobmazon.price", offer.price());
        guiGraphics.drawString(font, price, left + 96, y + 50, TEXT_COLOR, false);
        Optional<BobmazonOffer.Review> review = offer.review();
        drawScaled(guiGraphics, review.map(BobmazonOffer.Review::comment).orElseGet(() -> Component.translatable("gui.hbm.bobmazon.unrated")), y + 61, COMMENT_SCALE, COMMENT_COLOR);
        review.flatMap(BobmazonOffer.Review::author)
            .ifPresent(author -> drawScaled(guiGraphics, Component.translatable("gui.hbm.bobmazon.author", author), y + 71, COMMENT_SCALE, COMMENT_COLOR));
    }

    private void drawScaled(GuiGraphics guiGraphics, Component text, int y, float scale, int color) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(left + TEXT_X, y, 0.0F);
        guiGraphics.pose().scale(scale, scale, 1.0F);
        guiGraphics.drawString(font, text, 0, 0, color, false);
        guiGraphics.pose().popPose();
    }

    private Component requirementText(BobmazonOffer.Requirement requirement) {
        var advancement = minecraft.getConnection().getAdvancements().get(requirement.advancement());
        Component title = advancement == null
            ? Component.literal(requirement.advancement().toString())
            : Advancement.name(advancement);
        return Component.translatable("gui.hbm.bobmazon.requires", title).withStyle(ChatFormatting.YELLOW);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int i = 0; i < countOnPage(); i++) {
            if (over(left + 34, top + 35 + i * SPACING, mouseX, mouseY)) {
                PacketDistributor.sendToServer(new BobmazonOrderPayload(offers.get(page * PAGE_SIZE + i).id()));
                return clicked();
            }
        }
        if (page > 0 && over(arrowX(false), top + ARROW_Y, mouseX, mouseY)) {
            page--;
            return clicked();
        }
        if (page < lastPage() && over(arrowX(true), top + ARROW_Y, mouseX, mouseY)) {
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
        if (minecraft.options.keyInventory.matches(keyCode, scanCode)) {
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
