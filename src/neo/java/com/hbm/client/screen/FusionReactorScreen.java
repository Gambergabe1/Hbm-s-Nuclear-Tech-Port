package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.FusionReactorBlockEntity;
import com.hbm.menu.FusionReactorMenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class FusionReactorScreen extends AbstractMachineScreen<FusionReactorMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/reactors/gui_fusion_multiblock.png");
    /** Where water, steam and plasma are: left edge, upper edge, width and height. */
    private static final int[][] TANKS = {{26, 54, 16, 52}, {134, 54, 16, 52}, {71, 54, 34, 34}};
    private static final int[] CAPACITIES = {
        FusionReactorBlockEntity.WATER_CAPACITY, FusionReactorBlockEntity.STEAM_CAPACITY, FusionReactorBlockEntity.PLASMA_CAPACITY
    };
    private static final int BUTTON_X = 52;
    private static final int BUTTON_Y = 107;
    private static final int BUTTON_SIZE = 18;

    public FusionReactorScreen(FusionReactorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 222);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (menu.isOn()) {
            blitTexture(guiGraphics, BUTTON_X, BUTTON_Y, 176, 0, BUTTON_SIZE, BUTTON_SIZE);
        }
        if (menu.areMagnetsOn()) {
            blitTexture(guiGraphics, 76, 94, 194, 0, 24, 12);
        }
        if (menu.isShielded()) {
            blitTexture(guiGraphics, 97, 17, 218, 0, 18, 18);
        }
        blitHorizontalBar(guiGraphics, 71, 108, 176, 25, 34, 16, (int) ((long) menu.getPower() * 34 / menu.getMaxPower()));
        blitHorizontalBar(guiGraphics, 44, 22, 176, 18, 17, 7, menu.getProgressScaled(17));
        for (int tank = 0; tank < TANKS.length; tank++) {
            int[] area = TANKS[tank];
            renderFluid(guiGraphics, menu.getFluid(tank), leftPos + area[0], topPos + area[1], area[2], area[3], CAPACITIES[tank]);
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        for (int tank = 0; tank < TANKS.length; tank++) {
            int[] area = TANKS[tank];
            if (isHoveringArea(area[0], area[1], area[2], area[3], mouseX, mouseY)) {
                renderFluidTooltip(guiGraphics, menu.getFluid(tank), CAPACITIES[tank], mouseX, mouseY);
            }
        }
        if (isHoveringArea(71, 108, 34, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        } else if (isHoveringArea(76, 94, 24, 12, mouseX, mouseY)) {
            boolean running = menu.areMagnetsOn();
            Component state = CommonComponents.optionStatus(running).copy().withStyle(running ? ChatFormatting.GREEN : ChatFormatting.RED);
            guiGraphics.renderTooltip(font, Component.translatable("gui.hbm.fusion.magnets", state), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(BUTTON_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, FusionReactorMenu.BUTTON_TOGGLE);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
