package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.bomb.BombFiller;
import com.hbm.menu.MultiPurposeBombMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Shows what the two extra items will do. */
public final class MultiPurposeBombScreen extends AbstractMachineScreen<MultiPurposeBombMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/bombgeneric.png");
    private static final int MIXED = 7;
    private static final int PICTURE_SIZE = 18;

    public MultiPurposeBombScreen(MultiPurposeBombMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        BombFiller first = menu.firstFiller();
        BombFiller second = menu.secondFiller();
        if (first.equals(BombFiller.NOTHING) && second.equals(BombFiller.NOTHING)) {
            return;
        }
        blitTexture(guiGraphics, 124, 34, 176, (first.equals(second) ? first.picture() : MIXED) * PICTURE_SIZE, PICTURE_SIZE, PICTURE_SIZE);
    }
}
