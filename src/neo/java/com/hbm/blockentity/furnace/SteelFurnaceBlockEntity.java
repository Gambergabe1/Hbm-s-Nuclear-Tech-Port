package com.hbm.blockentity.furnace;

import com.hbm.api.block.HeatSource;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.machine.Smelting;
import com.hbm.menu.SteelFurnaceMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

/** Three furnaces in one that run on the heat of the heater below. Ores and logs give something extra now and then. */
public final class SteelFurnaceBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int LANES = 3;
    /** First the inputs, then the outputs. */
    public static final int SLOT_COUNT = 2 * LANES;
    public static final int MAX_HEAT = 100_000;
    /** The menu shows heat in steps of this size, as its values are small. */
    public static final int HEAT_STEP = 10;
    /** For each lane the progress and the bonus, both in percent. */
    public static final int LANE_DATA_COUNT = 2 * LANES;

    private static final int HEAT_PER_ITEM = 40_000;
    private static final int MIN_HEAT = MAX_HEAT / 3;
    private static final double DIFFUSION = 0.05D;
    private static final int FULL_BONUS = 100;

    private final int[] laneProgress = new int[LANES];
    private final int[] laneBonus = new int[LANES];
    /** What each lane was working on; anything else starts from scratch. */
    private final Item[] laneInputs = new Item[LANES];
    private final ContainerData laneData = new ContainerData() {
        @Override
        public int get(int index) {
            return index < LANES ? (int) (laneProgress[index] * 100L / HEAT_PER_ITEM) : laneBonus[index - LANES];
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return LANE_DATA_COUNT;
        }
    };
    private int heat;

    public SteelFurnaceBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.FURNACE_STEEL.get(), pos, blockState, SLOT_COUNT, 0);
        Arrays.fill(laneInputs, Items.AIR);
    }

    @Override
    protected int option() {
        return heat / HEAT_STEP;
    }

    @Override
    public void serverTick() {
        int previous = heat;
        heat = HeatSource.pull(level, worldPosition, heat, MAX_HEAT, DIFFUSION);
        int burned = (heat - MIN_HEAT) / 10;
        boolean working = false;
        for (int lane = 0; lane < LANES; lane++) {
            ItemStack input = items.get(lane);
            if (!input.is(laneInputs[lane])) {
                laneInputs[lane] = input.getItem();
                laneProgress[lane] = 0;
                laneBonus[lane] = 0;
            }
            ItemStack result = burned > 0 ? Smelting.result(level, input) : ItemStack.EMPTY;
            if (canMergeResultIntoSlot(LANES + lane, result)) {
                heat -= burned;
                laneProgress[lane] += burned;
                working = true;
                if (laneProgress[lane] >= HEAT_PER_ITEM) {
                    laneProgress[lane] = 0;
                    finish(lane, input, result);
                }
            }
        }
        setActive(working);
        if (working || heat != previous) {
            setChanged();
        }
    }

    private void finish(int lane, ItemStack input, ItemStack result) {
        mergeResultIntoSlot(LANES + lane, result);
        laneBonus[lane] += HbmDataMaps.steelFurnaceBonus(input);
        while (laneBonus[lane] >= FULL_BONUS) {
            laneBonus[lane] -= FULL_BONUS;
            ItemStack output = items.get(LANES + lane);
            output.setCount(Math.min(output.getMaxStackSize(), output.getCount() + result.getCount()));
        }
        input.shrink(1);
    }

    @Override
    public void clientTick() {
        if (!isActive()) {
            return;
        }
        Direction front = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
        Direction side = front.getClockWise();
        Vec3 center = worldPosition.getBottomCenter();
        Vec3 chimney = center.relative(front, -1.125D).relative(side, -0.75D);
        level.addParticle(ParticleTypes.SMOKE, chimney.x, chimney.y + 2.625D, chimney.z, 0.0D, 0.05D, 0.0D);
        if (level.random.nextInt(20) == 0) {
            Vec3 vent = center.relative(front, 0.75D);
            level.addParticle(ParticleTypes.CLOUD, vent.x, vent.y + 2.0D, vent.z, 0.0D, 0.05D, 0.0D);
        }
        if (level.random.nextInt(15) == 0) {
            Vec3 opening = center.relative(front, 1.5D).relative(side, level.random.nextDouble() - 0.5D);
            level.addParticle(ParticleTypes.LAVA, opening.x, opening.y + 0.75D, opening.z, front.getStepX() * 0.5D, 0.05D, front.getStepZ() * 0.5D);
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot < LANES;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot >= LANES;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot < LANES && Smelting.canSmelt(level, stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.furnaceSteel");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new SteelFurnaceMenu(containerId, inventory, this, menuData, laneData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("heat", heat);
        tag.putIntArray("lane_progress", laneProgress);
        tag.putIntArray("lane_bonus", laneBonus);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        heat = tag.getInt("heat");
        int[] progress = tag.getIntArray("lane_progress");
        int[] bonus = tag.getIntArray("lane_bonus");
        for (int lane = 0; lane < LANES; lane++) {
            laneProgress[lane] = lane < progress.length ? progress[lane] : 0;
            laneBonus[lane] = lane < bonus.length ? bonus[lane] : 0;
            laneInputs[lane] = items.get(lane).getItem();
        }
    }
}
