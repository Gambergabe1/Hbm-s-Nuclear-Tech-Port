package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.client.state.HbmClientState;
import com.hbm.menu.FluidBarrelMenu;
import com.hbm.network.HbmNetwork;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

public final class FluidBarrelScreen extends AbstractMachineScreen<FluidBarrelMenu> {
    private static final ResourceLocation TEXTURE =
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/storage/gui_barrel.png");

    public FluidBarrelScreen(FluidBarrelMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 176, 166);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitTexture(guiGraphics, 151, 34, 176, menu.getMode() * 18, 18, 18);

        FluidStack fluid = HbmClientState.getBarrelState(menu.getPos());
        if (!fluid.isEmpty()) {
            renderFluid(guiGraphics, fluid, leftPos + 71, topPos + 16, 34, 52, Math.max(menu.getCapacity(), 1));
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isClickWithinArea(151, 34, 18, 18, mouseX, mouseY)) {
            HbmNetwork.cycleBarrelMode(menu.getPos());
            playButtonClick();
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(151, 34, 18, 18, mouseX, mouseY)) {
            String modeName;
            switch (menu.getMode()) {
                case 0: modeName = "Fill Only"; break;
                case 1: modeName = "Balanced"; break;
                case 2: modeName = "Drain Only"; break;
                case 3: modeName = "Locked"; break;
                default: modeName = "Unknown Mode"; break;
            }
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.literal(modeName));
            guiGraphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
        }
        if (isHoveringArea(71, 16, 34, 52, mouseX, mouseY)) {
            renderFluidTooltip(guiGraphics, HbmClientState.getBarrelState(menu.getPos()), Math.max(menu.getCapacity(), 1), mouseX, mouseY);
        }
    }
}
