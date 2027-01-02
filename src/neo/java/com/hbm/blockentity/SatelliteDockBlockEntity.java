package com.hbm.blockentity;

import com.hbm.entity.projectile.CargoRocketEntity;
import com.hbm.menu.SatelliteDockMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.satellite.Satellite;
import com.hbm.satellite.Satellites;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** Calls for a rocket whenever the satellite on the frequency of its chip has something to deliver, and hands the goods on to containers next to it. */
public final class SatelliteDockBlockEntity extends AbstractMachineBlockEntity {
    public static final int STORAGE_SIZE = 15;
    public static final int SLOT_CHIP = 15;
    public static final int SLOT_COUNT = 16;
    private static final int CALL_INTERVAL = 20;
    /** From the middle to the blocks next to the pad. */
    private static final int REACH = 2;

    /** Only takes things out; the chip stays. */
    private final IItemHandler itemHandler = new InvWrapper(this) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == SLOT_CHIP ? super.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == SLOT_CHIP ? ItemStack.EMPTY : super.extractItem(slot, amount, simulate);
        }
    };

    public SatelliteDockBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.SAT_DOCK.get(), pos, state, SLOT_COUNT);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public void serverTick() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), CALL_INTERVAL) == 0) {
            callRocket(serverLevel);
        }
        unload();
    }

    private void callRocket(ServerLevel level) {
        ItemStack chip = items.get(SLOT_CHIP);
        Satellites.Orbiter orbiter = Satellite.isChip(chip) ? Satellites.get(level).at(Satellite.frequency(chip)) : null;
        Satellite satellite = orbiter == null ? null : orbiter.satellite();
        if (satellite != null && satellite.cargo().isPresent() && orbiter.use(level, satellite.cargo().get().interval())) {
            CargoRocketEntity.sendTo(level, worldPosition, new ItemStack(orbiter.item()));
        }
    }

    /** One item at a time. */
    private void unload() {
        int slot = 0;
        while (slot < STORAGE_SIZE && items.get(slot).isEmpty()) {
            slot++;
        }
        if (slot == STORAGE_SIZE) {
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            IItemHandler neighbor = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(side, REACH), side.getOpposite());
            if (neighbor != null && ItemHandlerHelper.insertItemStacked(neighbor, items.get(slot).copyWithCount(1), false).isEmpty()) {
                items.get(slot).shrink(1);
                setChanged();
                return;
            }
        }
    }

    /** What does not fit is lost. */
    public void store(Iterable<ItemStack> cargo) {
        for (ItemStack stack : cargo) {
            ItemStack rest = stack.copy();
            for (int slot = 0; slot < STORAGE_SIZE && !rest.isEmpty(); slot++) {
                ItemStack stored = items.get(slot);
                if (stored.isEmpty()) {
                    items.set(slot, rest.split(rest.getMaxStackSize()));
                } else if (ItemStack.isSameItemSameComponents(stored, rest)) {
                    stored.grow(rest.split(stored.getMaxStackSize() - stored.getCount()).getCount());
                }
            }
        }
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_CHIP && Satellite.isChip(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.satDock");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new SatelliteDockMenu(containerId, inventory, this);
    }
}
