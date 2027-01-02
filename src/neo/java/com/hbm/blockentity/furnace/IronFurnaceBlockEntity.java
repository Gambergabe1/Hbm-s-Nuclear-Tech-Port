package com.hbm.blockentity.furnace;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.machine.MachineUpgrades;
import com.hbm.machine.Smelting;
import com.hbm.menu.IronFurnaceMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Burns solid fuel, but only while there is something to smelt, and gets more out of good fuel than other furnaces. */
public final class IronFurnaceBlockEntity extends AbstractPoweredMachineBlockEntity {
    /** There is no battery. */
    public static final int SLOT_INPUT = 0;
    public static final int FIRST_FUEL_SLOT = 1;
    public static final int SLOT_OUTPUT = 3;
    public static final int SLOT_UPGRADE = 4;
    public static final int SLOT_COUNT = 5;
    /** How long the fuel lasts, and how long it did when it was lit, in seconds. */
    public static final int FUEL_DATA_COUNT = 2;

    private static final int BASE_DURATION = 200;
    private static final int TICKS_PER_SPEED_LEVEL = 15;
    private static final int MAX_SPEED_LEVEL = 3;
    private static final int SOUND_INTERVAL = 15;

    private final ContainerData fuelData = new ContainerData() {
        @Override
        public int get(int index) {
            return Math.ceilDiv(index == 0 ? burnTime : maxBurnTime, 20);
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return FUEL_DATA_COUNT;
        }
    };
    private int burnTime;
    private int maxBurnTime;

    public IronFurnaceBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.FURNACE_IRON.get(), pos, blockState, SLOT_COUNT, 0);
        maxProgress = BASE_DURATION;
    }

    @Override
    public void serverTick() {
        maxProgress = BASE_DURATION - TICKS_PER_SPEED_LEVEL * MachineUpgrades.SPEED.level(List.of(items.get(SLOT_UPGRADE)), MAX_SPEED_LEVEL);
        ItemStack result = Smelting.result(level, items.get(SLOT_INPUT));
        boolean ready = canMergeResultIntoSlot(SLOT_OUTPUT, result);
        if (ready && burnTime <= 0) {
            lightFuel();
        }
        boolean working = ready && burnTime > 0;
        if (working) {
            burnTime--;
            progress++;
            if (progress % SOUND_INTERVAL == 0) {
                level.playSound(null, worldPosition, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 0.5F + level.random.nextFloat() * 0.5F);
            }
            if (progress >= maxProgress) {
                progress = 0;
                mergeResultIntoSlot(SLOT_OUTPUT, result);
                items.get(SLOT_INPUT).shrink(1);
            }
            setChanged();
        } else {
            progress = 0;
        }
        setActive(working);
    }

    private void lightFuel() {
        for (int slot = FIRST_FUEL_SLOT; slot < SLOT_OUTPUT; slot++) {
            ItemStack fuel = items.get(slot);
            int time = HbmDataMaps.ironFurnaceBurnTime(fuel);
            if (time > 0) {
                burnTime = time;
                maxBurnTime = time;
                ItemStack remainder = fuel.getCraftingRemainingItem();
                fuel.shrink(1);
                if (fuel.isEmpty()) {
                    items.set(slot, remainder);
                }
                return;
            }
        }
    }

    @Override
    public void clientTick() {
        if (!isActive()) {
            return;
        }
        Direction front = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
        Direction side = front.getClockWise();
        Vec3 center = worldPosition.getBottomCenter().relative(front.getOpposite(), 0.5D).relative(side, 0.5D);
        long time = level.getGameTime();
        Vec3 chimney = center.relative(front, time % 2 == 0 ? -0.5D : 0.0D).relative(side, -0.6875D);
        level.addParticle(ParticleTypes.SMOKE, chimney.x, chimney.y + 2.0D, chimney.z, 0.0D, 0.01D, 0.0D);
        if (time % 5 == 0) {
            Vec3 fire = center.relative(front, 0.75D).relative(side, level.random.nextDouble() - 0.5D);
            level.addParticle(ParticleTypes.FLAME, fire.x, fire.y + 0.25D + level.random.nextDouble() * 0.25D, fire.z, 0.0D, 0.0D, 0.0D);
        }
    }

    private static boolean isFuelSlot(int slot) {
        return slot >= FIRST_FUEL_SLOT && slot < SLOT_OUTPUT;
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot == SLOT_INPUT || isFuelSlot(slot);
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_OUTPUT || isFuelSlot(slot) && HbmDataMaps.ironFurnaceBurnTime(items.get(slot)) <= 0;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_INPUT -> Smelting.canSmelt(level, stack);
            case SLOT_UPGRADE -> MachineUpgrades.SPEED.matches(stack);
            default -> isFuelSlot(slot) && HbmDataMaps.ironFurnaceBurnTime(stack) > 0;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.furnaceIron");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new IronFurnaceMenu(containerId, inventory, this, menuData, fuelData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("burn_time", burnTime);
        tag.putInt("max_burn_time", maxBurnTime);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        burnTime = tag.getInt("burn_time");
        maxBurnTime = tag.getInt("max_burn_time");
    }
}
