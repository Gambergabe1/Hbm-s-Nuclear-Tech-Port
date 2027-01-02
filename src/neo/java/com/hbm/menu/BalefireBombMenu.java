package com.hbm.menu;

import com.hbm.blockentity.BalefireBombBlockEntity;
import com.hbm.menu.slot.PartSlot;
import com.hbm.network.payload.MachineSettingPayload;
import com.hbm.registry.HbmMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class BalefireBombMenu extends AbstractMachineMenu implements MachineSettingPayload.Receiver {
    public static final int DATA_COUNT = 2;
    public static final int BUTTON_START = 0;
    public static final int SETTING_SECONDS = 0;

    private final ContainerData bombData;

    public BalefireBombMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(BalefireBombBlockEntity.SLOT_COUNT), new SimpleContainerData(DATA_COUNT));
    }

    public BalefireBombMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(HbmMenuTypes.NUKE_FSTBMB.get(), containerId, inventory, container, BalefireBombBlockEntity.SLOT_COUNT, data, DATA_COUNT);
        bombData = data;
        addSlot(new PartSlot(container, BalefireBombBlockEntity.SLOT_EGG, 17, 36, BalefireBombBlockEntity::isEgg));
        addSlot(new PartSlot(container, BalefireBombBlockEntity.SLOT_BATTERY, 53, 36, BalefireBombBlockEntity::isBattery));
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    public int getSeconds() {
        return bombData.get(0) / 20;
    }

    public boolean isStarted() {
        return bombData.get(1) != 0;
    }

    public ItemStack getEgg() {
        return container.getItem(BalefireBombBlockEntity.SLOT_EGG);
    }

    public ItemStack getBattery() {
        return container.getItem(BalefireBombBlockEntity.SLOT_BATTERY);
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != BUTTON_START) {
            return false;
        }
        if (container instanceof BalefireBombBlockEntity bomb) {
            bomb.start();
        }
        return true;
    }

    @Override
    public void setSetting(int setting, int value) {
        if (setting == SETTING_SECONDS && container instanceof BalefireBombBlockEntity bomb) {
            bomb.setSeconds(value);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToRange(stack, 0, BalefireBombBlockEntity.SLOT_COUNT) || moveWithinPlayerInventory(stack, index);
    }
}
