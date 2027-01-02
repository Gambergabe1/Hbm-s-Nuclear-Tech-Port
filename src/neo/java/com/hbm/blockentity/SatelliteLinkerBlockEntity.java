package com.hbm.blockentity;

import com.hbm.menu.SatelliteLinkerMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.satellite.Satellite;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Copies the frequency of one satellite chip to another and makes up new ones. */
public final class SatelliteLinkerBlockEntity extends AbstractMachineBlockEntity {
    public static final int SLOT_TEMPLATE = 0;
    public static final int SLOT_COPY = 1;
    public static final int SLOT_RANDOM = 2;
    public static final int SLOT_COUNT = 3;
    private static final int FREQUENCIES = 100_000;

    public SatelliteLinkerBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.MACHINE_SATLINKER.get(), pos, state, SLOT_COUNT);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        if (level == null || level.isClientSide) {
            return;
        }
        if (slot == SLOT_RANDOM) {
            Satellite.setFrequency(stack, level.random.nextInt(FREQUENCIES));
        } else if (Satellite.isChip(items.get(SLOT_TEMPLATE))) {
            Satellite.setFrequency(items.get(SLOT_COPY), Satellite.frequency(items.get(SLOT_TEMPLATE)));
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return Satellite.isChip(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.satLinker");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new SatelliteLinkerMenu(containerId, inventory, this);
    }
}
