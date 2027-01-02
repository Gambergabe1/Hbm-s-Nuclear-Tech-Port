package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.CustomLauncherBlockEntity;
import com.hbm.blockentity.LaunchPadBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.missile.MissileAssembly;
import com.hbm.missile.MissilePart;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmMenuTypes;
import com.hbm.registry.HbmTags;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** The buttons are the sizes that the pad can be set up for. */
public final class CustomLauncherMenu extends AbstractPoweredMachineMenu {
    public static final int TANK_FUEL = 0;
    public static final int TANK_OXIDIZER = 1;
    private static final int TANKS = 2;

    public CustomLauncherMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(CustomLauncherBlockEntity.SLOT_COUNT), new SimpleContainerData(CustomLauncherBlockEntity.dataCount(TANKS)));
    }

    public CustomLauncherMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.CUSTOM_LAUNCHER.get(), containerId, playerInventory, container, CustomLauncherBlockEntity.SLOT_COUNT, data, TANKS, HbmBlocks.COMPACT_LAUNCHER, HbmBlocks.LAUNCH_TABLE);
        addSlot(new FilteredSlot(container, CustomLauncherBlockEntity.SLOT_BATTERY, 116, 108, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FilteredSlot(container, CustomLauncherBlockEntity.SLOT_MISSILE, 26, 36, stack -> MissileAssembly.of(stack) != null));
        addSlot(new FilteredSlot(container, CustomLauncherBlockEntity.SLOT_TARGET, 26, 72, LaunchPadBlockEntity::isDesignator));
        addSlot(new FilteredSlot(container, CustomLauncherBlockEntity.SLOT_FUEL, 116, 72, stack -> CustomLauncherBlockEntity.holds(stack, MissilePart.Fuel::fuel)));
        addSlot(new FilteredSlot(container, CustomLauncherBlockEntity.SLOT_OXIDIZER, 134, 72, stack -> CustomLauncherBlockEntity.holds(stack, MissilePart.Fuel::oxidizer)));
        addSlot(new FilteredSlot(container, CustomLauncherBlockEntity.SLOT_SOLID, 152, 90, stack -> stack.is(HbmTags.MISSILE_SOLID_FUEL)));
        addSlot(new FilteredSlot(container, CustomLauncherBlockEntity.SLOT_FUEL_OUTPUT, 116, 90, stack -> false));
        addSlot(new FilteredSlot(container, CustomLauncherBlockEntity.SLOT_OXIDIZER_OUTPUT, 134, 90, stack -> false));
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    public boolean isAdjustable() {
        return getOption() > 0;
    }

    public MissilePart.Size getPadSize() {
        return MissilePart.Size.values()[Math.max(0, getOption() - 1)];
    }

    public ItemStack getMissile() {
        return slots.get(CustomLauncherBlockEntity.SLOT_MISSILE).getItem();
    }

    /** What the missile on the pad is made of, or null if it does not fit. */
    @Nullable
    public MissileAssembly.Parts getParts() {
        return CustomLauncherBlockEntity.fittingParts(getMissile(), getPadSize());
    }

    public boolean hasTarget() {
        return slots.get(CustomLauncherBlockEntity.SLOT_TARGET).getItem().has(HbmDataComponents.MISSILE_TARGET);
    }

    public int getSolidFuel() {
        return getDataValue(2) * CustomLauncherBlockEntity.SOLID_STEP;
    }

    /** How much of each fuel the launcher holds. */
    public int getCapacity() {
        return Math.max(1, getDataValue(3)) * CustomLauncherBlockEntity.SOLID_STEP;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button >= 0 && button < MissilePart.Size.values().length && getMenuContainer() instanceof CustomLauncherBlockEntity launcher && launcher.isAdjustable()) {
            launcher.setPadSize(MissilePart.Size.values()[button]);
            return true;
        }
        return super.clickMenuButton(player, button);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
