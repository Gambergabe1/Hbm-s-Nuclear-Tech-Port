package com.hbm.client.screen.darkfusion;

import com.hbm.HbmNuclearTech;
import com.hbm.client.screen.AbstractMachineScreen;
import com.hbm.darkfusion.DarkFusionFuel;
import com.hbm.darkfusion.DarkFusionTooltip;
import com.hbm.menu.AbstractPoweredMachineMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/** What the windows of the machines around a dark fusion core have in common. */
abstract class AbstractDarkFusionScreen<T extends AbstractPoweredMachineMenu> extends AbstractMachineScreen<T> {
    protected static final int LABEL_COLOR = 0x404040;

    protected AbstractDarkFusionScreen(T menu, Inventory playerInventory, Component title, String texture, int height) {
        super(menu, playerInventory, title, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/dfc/gui_" + texture + ".png"), 176, height);
    }

    @Override
    protected void init() {
        inventoryLabelX = imageWidth - 8 - font.width(playerInventoryTitle);
        super.init();
    }

    /** A tank with what its fluid is worth as fuel. */
    protected final void renderFuelTooltip(GuiGraphics guiGraphics, int tank, int capacity, int mouseX, int mouseY) {
        FluidStack fluid = menu.getFluid(tank);
        DarkFusionFuel fuel = DarkFusionFuel.of(fluid);
        if (fluid.isEmpty() || fuel == null) {
            renderFluidTooltip(guiGraphics, fluid, capacity, mouseX, mouseY);
            return;
        }
        List<Component> tooltip = new ArrayList<>(List.of(fluid.getHoverName(), Component.literal(fluid.getAmount() + " / " + capacity + " mB")));
        DarkFusionTooltip.addFuel(tooltip, fuel);
        guiGraphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
    }
}
