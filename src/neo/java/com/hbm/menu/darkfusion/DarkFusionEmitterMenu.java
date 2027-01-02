package com.hbm.menu.darkfusion;

import com.hbm.blockentity.darkfusion.DarkFusionEmitterBlockEntity;
import com.hbm.menu.AbstractPoweredMachineMenu;
import com.hbm.menu.LongData;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class DarkFusionEmitterMenu extends AbstractPoweredMachineMenu implements WattageSetting {
    public static final int BUTTON_TOGGLE = 0;

    private final LongData numbers;

    public DarkFusionEmitterMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(0), new SimpleContainerData(DarkFusionEmitterBlockEntity.dataCount(1)), LongData.receiving(1));
    }

    public DarkFusionEmitterMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, LongData numbers) {
        super(HbmMenuTypes.DFC_EMITTER.get(), containerId, playerInventory, container, 0, data, 1, HbmBlocks.DFC_EMITTER);
        this.numbers = numbers;
        addPlayerInventorySlots(8, 88);
        addDataSlots(data);
        addDataSlots(numbers);
    }

    public long getSparks() {
        return numbers.getLong(0);
    }

    @Override
    public int getWatts() {
        return getOption() & ~DarkFusionEmitterBlockEntity.FLAG_ON;
    }

    public boolean isOn() {
        return (getOption() & DarkFusionEmitterBlockEntity.FLAG_ON) != 0;
    }

    /** Any other button is the power level. */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(getMenuContainer() instanceof DarkFusionEmitterBlockEntity machine)) {
            return false;
        }
        if (button == BUTTON_TOGGLE) {
            machine.toggle();
            return true;
        }
        if (button < 1 || button > DarkFusionEmitterBlockEntity.MAX_WATTS) {
            return false;
        }
        machine.setWatts(button);
        return true;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveWithinPlayerInventory(stack, index);
    }
}
