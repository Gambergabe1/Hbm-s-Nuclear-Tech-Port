package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.MixerBlockEntity;
import com.hbm.menu.MixerMenu;
import com.hbm.recipe.MixingRecipe;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class MixerScreen extends AbstractPoweredMachineScreen<MixerMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_mixer.png");
    private static final int[] TANK_X = {43, 52, 117};
    private static final int TANK_Y = 23;
    private static final int TANK_HEIGHT = 52;
    /** The place where the product is chosen. */
    private static final int SELECTOR_X = 117;
    private static final int SELECTOR_Y = 77;

    public MixerScreen(MixerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 204, 23, TANK_Y, TANK_HEIGHT);
    }

    private static int tankWidth(int tank) {
        return tank == 2 ? 16 : 7;
    }

    private static int capacity(int tank) {
        return tank == 2 ? MixerBlockEntity.OUTPUT_CAPACITY : MixerBlockEntity.INPUT_CAPACITY;
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderMachineGraphics(guiGraphics, mouseX, mouseY, partialTick);
        blitHorizontalBar(guiGraphics, 62, 36, 192, 0, 53, 44, menu.getProgressScaled(53));
        for (int tank = 0; tank < TANK_X.length; tank++) {
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + TANK_X[tank], topPos + TANK_Y, tankWidth(tank), TANK_HEIGHT, capacity(tank));
        }
        MixingRecipe recipe = menu.getRecipe();
        if (recipe == null) {
            guiGraphics.drawString(font, "?", leftPos + SELECTOR_X + 5, topPos + SELECTOR_Y + 4, 4210752, false);
        } else {
            renderFluid(guiGraphics, recipe.result(), leftPos + SELECTOR_X, topPos + SELECTOR_Y, 16, 16, recipe.result().getAmount());
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderExtraTooltips(guiGraphics, mouseX, mouseY);
        for (int tank = 0; tank < TANK_X.length; tank++) {
            if (isHoveringArea(TANK_X[tank], TANK_Y, tankWidth(tank), TANK_HEIGHT, mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), capacity(tank), mouseX, mouseY);
            }
        }
        if (isHoveringArea(SELECTOR_X, SELECTOR_Y, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderComponentTooltip(font, describeSelection(), mouseX, mouseY);
        }
    }

    private List<Component> describeSelection() {
        List<Component> lines = new ArrayList<>();
        MixingRecipe recipe = menu.getRecipe();
        if (recipe == null) {
            lines.add(Component.translatable("info.hbm.mixer.none"));
        } else {
            lines.add(amount(recipe.result()));
            recipe.fluidIngredients().forEach(needed -> Arrays.stream(needed.getFluids()).findFirst()
                .ifPresent(fluid -> lines.add(Component.literal("- ").append(amount(fluid)).withStyle(ChatFormatting.GRAY))));
            recipe.ingredient().ifPresent(needed -> Arrays.stream(needed.getItems()).findFirst()
                .ifPresent(stack -> lines.add(Component.literal("- " + needed.count() + "x ").append(stack.getHoverName()).withStyle(ChatFormatting.GRAY))));
        }
        lines.add(Component.translatable("info.hbm.mixer.select").withStyle(ChatFormatting.YELLOW));
        return lines;
    }

    private static Component amount(FluidStack fluid) {
        return Component.literal(fluid.getAmount() + " mB ").append(fluid.getHoverName());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(SELECTOR_X, SELECTOR_Y, 16, 16, mouseX, mouseY)) {
            select(button == 0);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0.0D && isClickWithinArea(SELECTOR_X, SELECTOR_Y, 16, 16, mouseX, mouseY)) {
            select(scrollY < 0.0D);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void select(boolean next) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, next ? MixerMenu.BUTTON_NEXT : MixerMenu.BUTTON_PREVIOUS);
    }
}
