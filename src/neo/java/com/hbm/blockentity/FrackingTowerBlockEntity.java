package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.machine.MachinePort;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.FrackingTowerMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmFluids;
import com.hbm.world.feature.OilSpotFeature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Presses oil even out of bedrock with fracking solution, and ruins the land around it. */
public final class FrackingTowerBlockEntity extends AbstractOilDrillBlockEntity {
    public static final int UPGRADE_SLOTS = 3;
    public static final int TOWER_SLOT_COUNT = SLOT_COUNT + UPGRADE_SLOTS;
    public static final int SOLUTION_CAPACITY = 64_000;

    private static final int BASE_CONSUMPTION = 5_000;
    private static final int BASE_INTERVAL = 20;
    private static final int SOLUTION_PER_BLOCK = 10;
    private static final int MAX_LEVEL = 3;
    private static final int SPOILED_RANGE = 32;
    private static final int SPOILED_BLOCKS = 10;
    /** All pipes go to the drill in the middle. */
    private static final List<MachinePort> PORTS = Direction.Plane.HORIZONTAL.stream()
        .map(side -> new MachinePort(side.getNormal(), side))
        .toList();

    public FrackingTowerBlockEntity(BlockPos pos, BlockState blockState) {
        super(
            HbmBlockEntityTypes.MACHINE_FRACKING_TOWER.get(), pos, blockState, TOWER_SLOT_COUNT, 5_000_000, BASE_CONSUMPTION, BASE_INTERVAL,
            1_000, 200, new HbmFluidTank(SOLUTION_CAPACITY, fluid -> fluid.is(HbmFluids.FRACKSOL.source().get()))
        );
        solution.setChangeListener(this::setChanged);
    }

    @Override
    protected List<MachinePort> ports() {
        return PORTS;
    }

    @Override
    protected void applyUpgrades() {
        List<ItemStack> upgrades = items.subList(SLOT_COUNT, TOWER_SLOT_COUNT);
        int speed = MachineUpgrades.SPEED.level(upgrades, MAX_LEVEL);
        int saving = MachineUpgrades.POWER.level(upgrades, MAX_LEVEL);
        int overdrive = MachineUpgrades.OVERDRIVE.level(upgrades, MAX_LEVEL) + 1;
        consumption = (BASE_CONSUMPTION + speed * BASE_CONSUMPTION / 4 - saving * BASE_CONSUMPTION / 4) * overdrive;
        maxProgress = Math.max((BASE_INTERVAL - speed * BASE_INTERVAL / 4 + saving * BASE_INTERVAL / 10) / overdrive, 1);
    }

    @Override
    protected boolean hasInputs() {
        return solution.getFluidAmount() >= SOLUTION_PER_BLOCK;
    }

    @Override
    protected boolean pumpsBedrock() {
        return true;
    }

    @Override
    protected void onPumped() {
        solution.drain(SOLUTION_PER_BLOCK, IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i < SPOILED_BLOCKS; i++) {
            int x = worldPosition.getX() + (int) (level.random.nextGaussian() * SPOILED_RANGE);
            int z = worldPosition.getZ() + (int) (level.random.nextGaussian() * SPOILED_RANGE);
            if (level instanceof ServerLevel serverLevel && level.isLoaded(new BlockPos(x, worldPosition.getY(), z))) {
                OilSpotFeature.spoil(serverLevel, x, z, level.random);
            }
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.frackingTower");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new FrackingTowerMenu(containerId, inventory, this, menuData);
    }
}
