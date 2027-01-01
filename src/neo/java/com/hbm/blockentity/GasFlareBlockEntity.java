package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.GasFlareMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

/** Gets rid of fluids, either through a valve or by burning them, which makes power. */
public final class GasFlareBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_DRAIN = 1;
    public static final int SLOT_DRAINED = 2;
    public static final int UPGRADE_START = 3;
    public static final int SLOT_COUNT = 5;
    public static final int MAX_POWER = 1_000_000;
    public static final int TANK_CAPACITY = 64_000;
    /** Bits of the menu's option. */
    public static final int OPTION_OPEN = 1;
    public static final int OPTION_IGNITED = 2;
    public static final int OPTION_BURNING = 4;

    private static final int VENTED_PER_TICK = 50;
    private static final int BURNED_PER_TICK = 10;
    private static final int MAX_LEVEL = 6;
    private static final int FLAME_HEIGHT = 11;
    private static final int FLAME_RANGE = 5;

    private final HbmFluidTank tank = new HbmFluidTank(TANK_CAPACITY).setRemainder(BURNED_PER_TICK).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(tank);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());
    private boolean open;
    private boolean ignited;

    public GasFlareBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_FLARE.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        energyStorage.setTransferRates(0, MAX_POWER);
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    protected int option() {
        return (open ? OPTION_OPEN : 0) | (ignited ? OPTION_IGNITED : 0) | (isActive() ? OPTION_BURNING : 0);
    }

    public void toggle(int option) {
        if (option == OPTION_OPEN) {
            open = !open;
        } else if (option == OPTION_IGNITED) {
            ignited = !ignited;
        }
        setChanged();
    }

    @Override
    public void serverTick() {
        if (emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, tank)) {
            setChanged();
        }
        boolean burning = false;
        if (open && tank.getFluidAmount() >= BURNED_PER_TICK) {
            List<ItemStack> upgrades = items.subList(UPGRADE_START, SLOT_COUNT);
            int speed = 1 + MachineUpgrades.SPEED.level(upgrades, MAX_LEVEL);
            int energy = HbmDataMaps.flareFuel(tank.getFluid());
            if (ignited && energy > 0) {
                burning = true;
                int burned = tank.drain(BURNED_PER_TICK * speed, IFluidHandler.FluidAction.EXECUTE).getAmount();
                long power = (long) energy * burned;
                power += power * MachineUpgrades.EFFECT.level(upgrades, MAX_LEVEL) / 3;
                energyStorage.setEnergyStored((int) Math.min(energyStorage.getEnergyStored() + power, MAX_POWER));
                burnSurroundings();
            } else {
                tank.drain(VENTED_PER_TICK * speed, IFluidHandler.FluidAction.EXECUTE);
            }
        }
        setActive(burning);
        HbmEnergyHelper.dischargeStorageToItem(energyStorage, items.get(SLOT_BATTERY), Integer.MAX_VALUE);
        MachinePort.pushEnergy(level, worldPosition, getBlockState().getValue(AbstractMultiblockMachineBlock.FACING), OilDerrickBlockEntity.SIDE_PORTS, energyStorage);
    }

    private void burnSurroundings() {
        if (level.getGameTime() % 5 != 0) {
            return;
        }
        BlockPos flame = worldPosition.above(FLAME_HEIGHT);
        level.playSound(null, flame, HbmSoundEvents.WEAPON_FLAMETHROWER_SHOOT, SoundSource.BLOCKS, 1.5F, 1.0F);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(flame).inflate(FLAME_RANGE))) {
            entity.igniteForSeconds(5.0F);
        }
    }

    @Override
    public void clientTick() {
        if (!isActive()) {
            return;
        }
        for (int i = 0; i < 3; i++) {
            level.addAlwaysVisibleParticle(
                i == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, true,
                worldPosition.getX() + 0.5D + level.random.nextGaussian() * 0.15D,
                worldPosition.getY() + FLAME_HEIGHT + 1.0D,
                worldPosition.getZ() + 0.5D + level.random.nextGaussian() * 0.15D,
                level.random.nextGaussian() * 0.02D, 0.15D + level.random.nextDouble() * 0.1D, level.random.nextGaussian() * 0.02D
            );
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot == SLOT_BATTERY || slot == SLOT_DRAIN;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_BATTERY || slot == SLOT_DRAINED;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0;
            case SLOT_DRAIN -> FluidUtil.getFluidContained(stack).isPresent();
            case SLOT_DRAINED -> false;
            default -> isUpgrade(stack);
        };
    }

    public static boolean isUpgrade(ItemStack stack) {
        return MachineUpgrades.SPEED.matches(stack) || MachineUpgrades.EFFECT.matches(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.gasFlare");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new GasFlareMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("open", open);
        tag.putBoolean("ignited", ignited);
        tag.put("tank", tank.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        open = tag.getBoolean("open");
        ignited = tag.getBoolean("ignited");
        tank.load(registries, tag.getCompound("tank"));
    }
}
