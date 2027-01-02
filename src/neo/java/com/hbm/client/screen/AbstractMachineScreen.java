package com.hbm.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Arrays;
import java.util.List;

public abstract class AbstractMachineScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    private final ResourceLocation texture;
    private final int labelColor;
    private final int textureWidth;
    private final int textureHeight;

    protected AbstractMachineScreen(
        T menu,
        Inventory playerInventory,
        Component title,
        ResourceLocation texture,
        int imageWidth,
        int imageHeight
    ) {
        this(menu, playerInventory, title, texture, imageWidth, imageHeight, 8, imageHeight - 94, 4210752, 256, 256);
    }

    protected AbstractMachineScreen(
        T menu,
        Inventory playerInventory,
        Component title,
        ResourceLocation texture,
        int imageWidth,
        int imageHeight,
        int inventoryLabelX,
        int inventoryLabelY,
        int labelColor,
        int textureWidth,
        int textureHeight
    ) {
        super(menu, playerInventory, title);
        this.texture = texture;
        this.labelColor = labelColor;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.inventoryLabelX = inventoryLabelX;
        this.inventoryLabelY = inventoryLabelY;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderExtraTooltips(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected final void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(texture(), leftPos, topPos, 0, 0, imageWidth, imageHeight, textureWidth, textureHeight);
        renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 6, labelColor, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, labelColor, false);
    }

    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    }

    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    }

    protected ResourceLocation texture() {
        return texture;
    }

    protected final void blitVerticalBar(
        GuiGraphics guiGraphics,
        int x,
        int y,
        int u,
        int v,
        int width,
        int maxHeight,
        int filledHeight
    ) {
        if (filledHeight <= 0) {
            return;
        }

        guiGraphics.blit(
            texture(),
            leftPos + x,
            topPos + y + maxHeight - filledHeight,
            u,
            v + maxHeight - filledHeight,
            width,
            filledHeight,
            textureWidth,
            textureHeight
        );
    }

    protected final void blitHorizontalBar(
        GuiGraphics guiGraphics,
        int x,
        int y,
        int u,
        int v,
        int maxWidth,
        int height,
        int filledWidth
    ) {
        if (filledWidth <= 0) {
            return;
        }

        guiGraphics.blit(
            texture(),
            leftPos + x,
            topPos + y,
            u,
            v,
            Math.min(maxWidth, filledWidth),
            height,
            textureWidth,
            textureHeight
        );
    }

    protected final void blitTexture(GuiGraphics guiGraphics, int x, int y, int u, int v, int width, int height) {
        guiGraphics.blit(texture(), leftPos + x, topPos + y, u, v, width, height, textureWidth, textureHeight);
    }

    protected final boolean isHoveringArea(int x, int y, int width, int height, int mouseX, int mouseY) {
        int localX = mouseX - leftPos;
        int localY = mouseY - topPos;
        return localX >= x && localX < x + width && localY >= y && localY < y + height;
    }

    protected final boolean isClickWithinArea(int x, int y, int width, int height, double mouseX, double mouseY) {
        double localX = mouseX - leftPos;
        double localY = mouseY - topPos;
        return localX >= x && localX < x + width && localY >= y && localY < y + height;
    }

    protected final void playButtonClick() {
        Minecraft.getInstance()
            .getSoundManager()
            .play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    /** Draws a fluid as a column that fills the given area, in screen coordinates, from the bottom. */
    protected final void renderFluid(GuiGraphics guiGraphics, FluidStack fluid, int x, int y, int width, int height, int capacity) {
        int renderHeight = Math.min(height, (int) Math.ceil(height * (double) fluid.getAmount() / capacity));
        if (renderHeight <= 0) {
            return;
        }

        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluid().getFluidType());
        ResourceLocation stillTexture = extensions.getStillTexture(fluid);
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(stillTexture);
        int color = extensions.getTintColor(fluid);

        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        float alpha = ((color >> 24) & 0xFF) / 255.0F;

        guiGraphics.setColor(red, green, blue, alpha);
        int drawnHeight = 0;
        while (drawnHeight < renderHeight) {
            int drawHeight = Math.min(renderHeight - drawnHeight, 16);
            for (int drawnWidth = 0; drawnWidth < width; drawnWidth += 16) {
                int drawWidth = Math.min(width - drawnWidth, 16);
                guiGraphics.blit(x + drawnWidth, y + height - drawnHeight - drawHeight, 0, drawWidth, drawHeight, sprite);
            }
            drawnHeight += drawHeight;
        }
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** Draws a fluid as a bar that fills the given area of the window from the left. */
    protected final void renderHorizontalFluid(GuiGraphics guiGraphics, FluidStack fluid, int x, int y, int width, int height, int capacity) {
        int filled = Math.min(width, (int) Math.ceil(width * (double) fluid.getAmount() / capacity));
        if (filled > 0) {
            renderFluid(guiGraphics, fluid, leftPos + x, topPos + y, filled, height, fluid.getAmount());
        }
    }

    protected final void renderFluidTooltip(GuiGraphics guiGraphics, FluidStack fluid, int capacity, int mouseX, int mouseY) {
        List<Component> tooltip = fluid.isEmpty()
            ? List.of(Component.translatable("hbm.fluid.empty"))
            : List.of(fluid.getHoverName(), Component.literal(fluid.getAmount() + " / " + capacity + " mB"));
        guiGraphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
    }

    /** A small square with a symbol, which explains itself when hovered. */
    protected final void drawInfoTab(GuiGraphics guiGraphics, int x, int y, int size, int color, String symbol) {
        guiGraphics.fill(leftPos + x, topPos + y, leftPos + x + size, topPos + y + size, color);
        guiGraphics.drawString(font, symbol, leftPos + x + (size - font.width(symbol) + 1) / 2, topPos + y + (size - 7) / 2, 0xFFFFFF, false);
    }

    /** Legacy texts use a dollar sign as line break. */
    protected static List<Component> lines(String key) {
        return Arrays.stream(Component.translatable(key).getString().split("\\$")).<Component>map(Component::literal).toList();
    }
}
