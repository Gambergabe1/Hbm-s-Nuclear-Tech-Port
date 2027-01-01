package com.hbm.client.screen.rbmk;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.rbmk.RBMKBoilerBlockEntity;
import com.hbm.client.screen.AbstractMachineScreen;
import com.hbm.menu.rbmk.RBMKBoilerMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

public final class RBMKBoilerScreen extends AbstractMachineScreen<RBMKBoilerMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/reactors/gui_rbmk_boiler.png");

    public RBMKBoilerScreen(RBMKBoilerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 186);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitVerticalBar(guiGraphics, 126, 24, 176, 0, 14, 58, menu.getFeed() * 58 / RBMKBoilerBlockEntity.FEED_CAPACITY);

        int steam = (int) (menu.getSteam() * 22L / menu.getSteamType().capacity());
        if (steam > 0) {
            steam++;
        }
        if (steam > 22) {
            steam++;
        }
        blitVerticalBar(guiGraphics, 91, 41, 190, 0, 4, 24, steam);
        blitTexture(guiGraphics, 36, 24, 194 + 14 * menu.getSteamType().ordinal(), 0, 14, 58);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(33, 21, 20, 64, mouseX, mouseY)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(126, 24, 16, 56, mouseX, mouseY)) {
            tankTooltip(guiGraphics, Fluids.WATER, menu.getFeed(), RBMKBoilerBlockEntity.FEED_CAPACITY, mouseX, mouseY);
        } else if (isHoveringArea(89, 39, 8, 28, mouseX, mouseY)) {
            tankTooltip(guiGraphics, menu.getSteamType().fluid(), menu.getSteam(), menu.getSteamType().capacity(), mouseX, mouseY);
        } else if (isHoveringArea(33, 21, 20, 64, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, menu.getSteamType().fluid().getFluidType().getDescription(), mouseX, mouseY);
        }
    }

    private void tankTooltip(GuiGraphics guiGraphics, Fluid fluid, int amount, int capacity, int mouseX, int mouseY) {
        guiGraphics.renderComponentTooltip(
            font,
            List.of(fluid.getFluidType().getDescription(), Component.literal(amount + " / " + capacity + " mB")),
            mouseX,
            mouseY
        );
    }
}
