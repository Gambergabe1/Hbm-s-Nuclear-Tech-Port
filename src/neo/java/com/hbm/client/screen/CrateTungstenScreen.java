package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.menu.CrateTungstenMenu;
import com.hbm.util.ShortNumber;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class CrateTungstenScreen extends AbstractStorageScreen<CrateTungstenMenu> {
    private static final ResourceLocation TEXTURE = texture("gui_crate_tungsten");
    private static final ResourceLocation HOT_TEXTURE = texture("gui_crate_tungsten_hot");
    private static final int COLOR = 0xA0A0A0;
    private static final int HOT_COLOR = 0xFFCA53;

    public CrateTungstenScreen(CrateTungstenMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 168, 8, 74, COLOR);
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/storage/" + name + ".png");
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(menu.getSparks() > 0L ? HOT_TEXTURE : TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        boolean hot = menu.getSparks() > 0L;
        int color = hot ? HOT_COLOR : COLOR;
        guiGraphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 6, color, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, color, false);
        if (hot) {
            String sparks = ShortNumber.format(menu.getSparks()) + "SPK";
            guiGraphics.drawString(font, sparks, imageWidth - 8 - font.width(sparks), inventoryLabelY, color, false);
        }
    }
}
