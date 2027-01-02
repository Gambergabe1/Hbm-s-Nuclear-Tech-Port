package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.SilexBlockEntity;
import com.hbm.machine.Wavelength;
import com.hbm.menu.SilexMenu;
import com.hbm.registry.HbmFluids;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public final class SilexScreen extends AbstractMachineScreen<SilexMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_silex.png");
    private static final int WAVE_X = 81;
    private static final int WAVE_Y = 46;
    private static final int WAVE_WIDTH = 84;
    private static final int WAVE_HEIGHT = 16;

    public SilexScreen(SilexMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 222);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, imageWidth / 2 - 54 - font.width(title) / 2, 8, 0x404040, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
        if (menu.getLaser() != Wavelength.NONE) {
            Component name = menu.getLaser().displayName();
            guiGraphics.drawString(font, name, 132 - font.width(name) / 2, 16, 0xFFFFFF, false);
        }
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        var fluid = menu.getFluid(0);
        if (!fluid.isEmpty()) {
            blitTexture(guiGraphics, 7, 41, 176, 118, 54, 9);
            int v = fluid.is(HbmFluids.ACID.source().get()) ? 43 : 50;
            blitHorizontalBar(guiGraphics, 8, 42, 176, v, 52, 7, fluid.getAmount() * 52 / SilexBlockEntity.TANK_CAPACITY);
        }
        blitHorizontalBar(guiGraphics, 45, 82, 176, 0, 69, 43, menu.getProgressScaled(69));
        blitVerticalBar(guiGraphics, 26, 72, 176, 57, 16, 52, menu.getSolution() * 52 / SilexBlockEntity.SOLUTION_CAPACITY);
        if (menu.getLaser() != Wavelength.NONE) {
            drawWave(guiGraphics, menu.getLaser(), partialTick);
        }
    }

    /** The stronger the laser, the shorter the waves. */
    private void drawWave(GuiGraphics guiGraphics, Wavelength laser, float partialTick) {
        long time = minecraft.level.getGameTime();
        int color = 0xFF000000 | laser.screenColor(time);
        double frequency = 0.0125D * (1 << laser.ordinal());
        int previous = waveAt(0, time + partialTick, frequency);
        for (int x = 0; x < WAVE_WIDTH; x++) {
            int y = waveAt(x, time + partialTick, frequency);
            guiGraphics.fill(
                leftPos + WAVE_X + x, topPos + WAVE_Y + Math.min(previous, y) - 1,
                leftPos + WAVE_X + x + 1, topPos + WAVE_Y + Math.max(previous, y) + 1, color
            );
            previous = y;
        }
    }

    private static int waveAt(int x, double time, double frequency) {
        return Mth.floor(WAVE_HEIGHT / 2.0D * Math.sin((WAVE_X + x + time) * frequency));
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(8, 42, 52, 7, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, menu.getFluid(0), SilexBlockEntity.TANK_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(27, 72, 16, 52, mouseX, mouseY) && menu.getSolution() > 0) {
            guiGraphics.renderComponentTooltip(font, List.of(
                Component.literal(menu.getSolution() + " / " + SilexBlockEntity.SOLUTION_CAPACITY + " mB"), menu.getSolutionName()
            ), mouseX, mouseY);
        } else if (isHoveringArea(10, 92, 12, 12, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("info.hbm.silex.discard"), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(10, 92, 12, 12, mouseX, mouseY)) {
            playButtonClick();
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, SilexMenu.BUTTON_DISCARD);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
