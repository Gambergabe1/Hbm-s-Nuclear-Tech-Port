package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.foundry.CrucibleBlockEntity;
import com.hbm.foundry.FoundryMaterial;
import com.hbm.foundry.Metal;
import com.hbm.foundry.MetalStorage;
import com.hbm.menu.CrucibleMenu;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

public final class CrucibleScreen extends AbstractMachineScreen<CrucibleMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/processing/gui_crucible.png");
    private static final int TANK_HEIGHT = 79;
    private static final int GAUGE_WIDTH = 33;

    public CrucibleScreen(CrucibleMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 214);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 6, 0xFFFFFF, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitHorizontalBar(guiGraphics, 126, 82, 176, 0, GAUGE_WIDTH, 5, menu.getProgress() * GAUGE_WIDTH / CrucibleBlockEntity.MELTING_HEAT);
        blitHorizontalBar(guiGraphics, 126, 91, 176, 5, GAUGE_WIDTH, 5, menu.getHeat() * GAUGE_WIDTH / CrucibleBlockEntity.MAX_HEAT);
        CrucibleBlockEntity crucible = menu.getCrucible();
        if (crucible != null) {
            renderMetals(guiGraphics, crucible.waste(), 17);
            renderMetals(guiGraphics, crucible.alloy(), 62);
        }
    }

    private void renderMetals(GuiGraphics guiGraphics, MetalStorage storage, int x) {
        int amount = 0;
        int drawn = 0;
        for (Metal metal : storage.contents()) {
            FoundryMaterial material = metal.material().value();
            amount += metal.amount();
            int height = Math.min(TANK_HEIGHT, amount * TANK_HEIGHT / CrucibleBlockEntity.CAPACITY);
            int color = material.moltenColor();
            guiGraphics.setColor((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, 1.0F);
            blitTexture(guiGraphics, x, 97 - height, material.castable() ? 176 : 210, 89 - height, 34, height - drawn);
            drawn = height;
        }
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        CrucibleBlockEntity crucible = menu.getCrucible();
        if (isHoveringArea(125, 80, 34, 7, mouseX, mouseY)) {
            heatTooltip(guiGraphics, menu.getProgress(), CrucibleBlockEntity.MELTING_HEAT, mouseX, mouseY);
        } else if (isHoveringArea(125, 89, 34, 7, mouseX, mouseY)) {
            heatTooltip(guiGraphics, menu.getHeat(), CrucibleBlockEntity.MAX_HEAT, mouseX, mouseY);
        } else if (crucible != null && isHoveringArea(16, 16, 36, 81, mouseX, mouseY)) {
            metalTooltip(guiGraphics, crucible.waste(), "gui.crucible.side.smelt", mouseX, mouseY);
        } else if (crucible != null && isHoveringArea(61, 16, 36, 81, mouseX, mouseY)) {
            metalTooltip(guiGraphics, crucible.alloy(), "gui.crucible.side.alloy", mouseX, mouseY);
        }
    }

    private void heatTooltip(GuiGraphics guiGraphics, int value, int max, int mouseX, int mouseY) {
        guiGraphics.renderTooltip(font, Component.literal(String.format("%,d / %,d TU", value, max)), mouseX, mouseY);
    }

    private void metalTooltip(GuiGraphics guiGraphics, MetalStorage storage, String title, int mouseX, int mouseY) {
        List<Component> tooltip = new ArrayList<>();
        tooltip.add(Component.translatable(title).withStyle(ChatFormatting.GOLD));
        if (storage.isEmpty()) {
            tooltip.add(Component.translatable("gui.crucible.empty").withStyle(ChatFormatting.RED));
        }
        // From top to bottom, like the picture.
        storage.contents().reversed().forEach(metal -> tooltip.add(metal.describe(hasShiftDown()).withStyle(ChatFormatting.YELLOW)));
        guiGraphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
    }
}
