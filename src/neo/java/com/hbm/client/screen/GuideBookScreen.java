package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.guide.GuideBook;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

public final class GuideBookScreen extends Screen {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/book/book.png");
    private static final ResourceLocation COVER = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/book/book_cover.png");
    private static final int TEXTURE_SIZE = 512;
    private static final int WIDTH = 272;
    private static final int HEIGHT = 182;
    private static final int ARROW_Y = 155;
    private static final int ARROW_WIDTH = 18;
    private static final int ARROW_HEIGHT = 10;
    private static final int PAGE_X = 20;
    private static final int PAGE_SPACING = 130;
    private static final int PAGE_WIDTH = 100;
    private static final int LINE_HEIGHT = 12;
    private static final float TEXT_SCALE = 0.5F;
    private static final float COVER_SCALE = 1.5F;
    private static final int COVER_COLOR = 0xFECE00;
    private static final int TITLE_COLOR = 0x800000;
    private static final int TEXT_COLOR = 0x404040;
    private static final int CLOSED = -1;

    private final GuideBook book;
    private int left;
    private int top;
    /** Which two pages it is open at. */
    private int spread = CLOSED;

    private GuideBookScreen(GuideBook book) {
        super(book.name());
        this.book = book;
    }

    public static void open(GuideBook book) {
        Minecraft.getInstance().setScreen(new GuideBookScreen(book));
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
    }

    private int lastSpread() {
        return (book.pages().size() - 1) / 2;
    }

    private int arrowX(boolean next) {
        return left + (next ? 230 : 24);
    }

    private boolean overArrow(boolean next, double mouseX, double mouseY) {
        return (next ? spread < lastSpread() : spread > 0)
            && mouseX >= arrowX(next) && mouseX < arrowX(next) + ARROW_WIDTH && mouseY >= top + ARROW_Y && mouseY < top + ARROW_Y + ARROW_HEIGHT;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.blit(spread == CLOSED ? COVER : TEXTURE, left, top, 0, 0, WIDTH, HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if (spread == CLOSED) {
            String[] lines = book.title().getString().split("\\$");
            for (int i = 0; i < lines.length; i++) {
                drawCentered(guiGraphics, Component.literal(lines[i]), left + WIDTH / 2, top + 50 + i * 10 * COVER_SCALE, COVER_SCALE, COVER_COLOR);
            }
            return;
        }
        for (boolean next : new boolean[] {false, true}) {
            if (next ? spread < lastSpread() : spread > 0) {
                int u = overArrow(next, mouseX, mouseY) ? 26 : 3;
                guiGraphics.blit(TEXTURE, arrowX(next), top + ARROW_Y, u, next ? 194 : 207, ARROW_WIDTH, ARROW_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
            }
        }
        for (int side = 0; side < 2; side++) {
            int index = spread * 2 + side;
            if (index < book.pages().size()) {
                renderPage(guiGraphics, book.pages().get(index), left + PAGE_X + side * PAGE_SPACING);
                String number = index + 1 + "/" + book.pages().size();
                guiGraphics.drawString(font, number, side == 0 ? left + 44 : left + 229 - font.width(number), top + 156, TEXT_COLOR, false);
            }
        }
    }

    private void renderPage(GuiGraphics guiGraphics, GuideBook.Page page, int x) {
        page.title().ifPresent(title ->
            drawCentered(guiGraphics, title, x + PAGE_WIDTH / 2, top + 20, Math.min(1.0F, (float) PAGE_WIDTH / font.width(title)), TITLE_COLOR));
        page.text().ifPresent(text -> {
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(x, top + (page.title().isPresent() ? 36 : 30), 0.0F);
            guiGraphics.pose().scale(TEXT_SCALE, TEXT_SCALE, 1.0F);
            int y = 0;
            for (FormattedCharSequence line : font.split(text, (int) (PAGE_WIDTH / TEXT_SCALE))) {
                guiGraphics.drawString(font, line, 0, y, TEXT_COLOR, false);
                y += LINE_HEIGHT;
            }
            guiGraphics.pose().popPose();
        });
        page.image().ifPresent(image -> guiGraphics.blit(
            image.texture(), x + (PAGE_WIDTH - image.width()) / 2, top + image.y(), image.width(), image.height(), 0.0F, 0.0F, 1, 1, 1, 1));
    }

    private void drawCentered(GuiGraphics guiGraphics, Component text, int x, float y, float scale, int color) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(x, y, 0.0F);
        guiGraphics.pose().scale(scale, scale, 1.0F);
        guiGraphics.drawString(font, text, -font.width(text) / 2, 0, color, false);
        guiGraphics.pose().popPose();
    }

    private boolean turn(int pages) {
        int target = Math.clamp(spread + pages, 0, lastSpread());
        if (target != spread) {
            spread = target;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
        }
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (spread == CLOSED || overArrow(true, mouseX, mouseY)) {
            return turn(1);
        }
        if (overArrow(false, mouseX, mouseY)) {
            return turn(-1);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return turn(-(int) Math.signum(scrollY));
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
