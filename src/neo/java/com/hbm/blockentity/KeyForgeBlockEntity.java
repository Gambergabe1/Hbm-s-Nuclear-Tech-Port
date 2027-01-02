package com.hbm.blockentity;

import com.hbm.item.KeyItem;
import com.hbm.menu.KeyForgeMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Copies the pins of one key to another and makes up new ones. */
public final class KeyForgeBlockEntity extends AbstractMachineBlockEntity {
    public static final int SLOT_TEMPLATE = 0;
    public static final int SLOT_COPY = 1;
    public static final int SLOT_RANDOM = 2;
    public static final int SLOT_COUNT = 3;
    private static final int LOWEST_PINS = 100;
    private static final int PIN_RANGE = 900;

    public KeyForgeBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.MACHINE_KEYFORGE.get(), pos, state, SLOT_COUNT);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        if (level == null || level.isClientSide) {
            return;
        }
        if (slot == SLOT_RANDOM) {
            setPins(stack, LOWEST_PINS + level.random.nextInt(PIN_RANGE));
        } else if (KeyItem.canChangePins(items.get(SLOT_TEMPLATE)) && KeyItem.getPins(items.get(SLOT_TEMPLATE)) != 0) {
            setPins(items.get(SLOT_COPY), KeyItem.getPins(items.get(SLOT_TEMPLATE)));
        }
    }

    private static void setPins(ItemStack stack, int pins) {
        if (KeyItem.canChangePins(stack)) {
            stack.set(HbmDataComponents.KEY_PINS, pins);
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return KeyItem.canChangePins(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.keyForge");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new KeyForgeMenu(containerId, inventory, this);
    }
}
