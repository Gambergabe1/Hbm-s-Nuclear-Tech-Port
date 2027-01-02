package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.entity.projectile.SoyuzCapsuleEntity;
import com.hbm.entity.projectile.SoyuzEntity;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.menu.SoyuzLauncherMenu;
import com.hbm.missile.MissileTarget;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;
import com.hbm.satellite.Satellite;
import com.hbm.satellite.SoyuzSkin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Fuels a Soyuz, loads it and counts down. */
public final class SoyuzLauncherBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_ROCKET = 1;
    public static final int SLOT_TARGET = 2;
    public static final int SLOT_SATELLITE = 3;
    public static final int SLOT_MODULE = 4;
    public static final int SLOT_FUEL = 5;
    public static final int SLOT_FUEL_OUTPUT = 6;
    public static final int SLOT_OXIDIZER = 7;
    public static final int SLOT_OXIDIZER_OUTPUT = 8;
    public static final int SLOT_CARGO = 9;
    public static final int SLOT_COUNT = SLOT_CARGO + SoyuzCapsuleEntity.PAYLOAD_SIZE;
    public static final int CAPACITY = 128_000;
    public static final int COUNTDOWN = 600;
    public static final int LAUNCH_POWER = 750_000;
    private static final int MAX_POWER = 1_000_000;
    /** With cargo it only needs enough to reach its target; one more millibucket for each block. */
    private static final int LEAST_CARGO_FUEL = 20_000;
    private static final int ALARM_INTERVAL = 100;
    private static final float VOLUME = 100.0F;
    private static final int SMOKE = 50;

    /** Flags of the option that the menu sees. */
    private static final int OPTION_CARGO = 1;
    private static final int OPTION_FUEL = 2;
    private static final int OPTION_OXIDIZER = 4;

    /** Whether something that not every flight takes is there. */
    public enum Requirement {
        NOT_NEEDED,
        MISSING,
        PRESENT;

        private static Requirement of(boolean present) {
            return present ? PRESENT : MISSING;
        }
    }

    private final HbmFluidTank fuel = new HbmFluidTank(CAPACITY, fluid -> fluid.is(HbmTags.SOYUZ_FUEL)).setChangeListener(this::setChanged);
    private final HbmFluidTank oxidizer = new HbmFluidTank(CAPACITY, fluid -> fluid.is(HbmTags.SOYUZ_OXIDIZER)).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(fuel, oxidizer);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());
    private boolean cargoMode;
    /** What players see standing on it. */
    private ItemStack shown = ItemStack.EMPTY;
    /** Only on the client, where it makes the tower open smoothly. */
    private int clientCountdown = COUNTDOWN;

    public SoyuzLauncherBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.SOYUZ_LAUNCHER.get(), pos, state, SLOT_COUNT, MAX_POWER);
        progress = COUNTDOWN;
        maxProgress = COUNTDOWN;
    }

    public static boolean isCargoMode(int option) {
        return (option & OPTION_CARGO) != 0;
    }

    public static boolean hasFuel(int option) {
        return (option & OPTION_FUEL) != 0;
    }

    public static boolean hasOxidizer(int option) {
        return (option & OPTION_OXIDIZER) != 0;
    }

    public static boolean hasRocket(Container container) {
        return SoyuzSkin.of(container.getItem(SLOT_ROCKET)) != null;
    }

    public static Requirement target(Container container, boolean cargoMode) {
        return cargoMode ? Requirement.of(container.getItem(SLOT_TARGET).has(HbmDataComponents.MISSILE_TARGET)) : Requirement.NOT_NEEDED;
    }

    public static Requirement satellite(Container container, boolean cargoMode) {
        return cargoMode ? Requirement.NOT_NEEDED : Requirement.of(!container.getItem(SLOT_SATELLITE).isEmpty());
    }

    public static Requirement module(Container container, boolean cargoMode) {
        Satellite satellite = Satellite.of(container.getItem(SLOT_SATELLITE));
        return cargoMode || satellite == null || !satellite.needsModule() ? Requirement.NOT_NEEDED : Requirement.of(isModule(container.getItem(SLOT_MODULE)));
    }

    public static boolean isModule(ItemStack stack) {
        return stack.is(HbmItems.MISSILE_SOYUZ_LANDER.get());
    }

    public static boolean isFuel(ItemStack stack) {
        return FluidUtil.getFluidContained(stack).filter(fluid -> fluid.is(HbmTags.SOYUZ_FUEL)).isPresent();
    }

    public static boolean isOxidizer(ItemStack stack) {
        return FluidUtil.getFluidContained(stack).filter(fluid -> fluid.is(HbmTags.SOYUZ_OXIDIZER)).isPresent();
    }

    public ItemStack shownRocket() {
        return shown;
    }

    /** From 1 when the countdown starts to 0 when the rocket leaves. */
    public float countdown(float partialTick) {
        return isActive() ? Math.max(0.0F, clientCountdown - partialTick) / COUNTDOWN : 1.0F;
    }

    public void setCargoMode(boolean cargoMode) {
        this.cargoMode = cargoMode;
        setChanged();
    }

    public void start() {
        if (canLaunch()) {
            setActive(true);
        }
    }

    private int neededFuel() {
        if (!cargoMode) {
            return CAPACITY;
        }
        MissileTarget target = items.get(SLOT_TARGET).get(HbmDataComponents.MISSILE_TARGET);
        return LEAST_CARGO_FUEL + (target == null ? 0 : (int) Math.hypot(target.x() - worldPosition.getX(), target.z() - worldPosition.getZ()));
    }

    private boolean canLaunch() {
        int needed = neededFuel();
        return hasRocket(this) && fuel.getFluidAmount() >= needed && oxidizer.getFluidAmount() >= needed && energyStorage.getEnergyStored() >= LAUNCH_POWER
            && target(this, cargoMode) != Requirement.MISSING
            && satellite(this, cargoMode) != Requirement.MISSING
            && module(this, cargoMode) != Requirement.MISSING;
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
        int needed = neededFuel();
        return (cargoMode ? OPTION_CARGO : 0) | (fuel.getFluidAmount() >= needed ? OPTION_FUEL : 0) | (oxidizer.getFluidAmount() >= needed ? OPTION_OXIDIZER : 0);
    }

    @Override
    public void serverTick() {
        chargeFromBatterySlot(SLOT_BATTERY);
        emptyContainerSlot(SLOT_FUEL, SLOT_FUEL_OUTPUT, fuel);
        emptyContainerSlot(SLOT_OXIDIZER, SLOT_OXIDIZER_OUTPUT, oxidizer);
        if (!isActive() || !canLaunch()) {
            progress = COUNTDOWN;
            setActive(false);
        } else if (--progress <= 0) {
            liftOff((ServerLevel) level);
            progress = COUNTDOWN;
            setActive(false);
        } else if (progress % ALARM_INTERVAL == 0) {
            level.playSound(null, worldPosition, HbmSoundEvents.ALARM_HATCH, SoundSource.BLOCKS, VOLUME, 1.1F);
        }
        ItemStack rocket = hasRocket(this) ? items.get(SLOT_ROCKET) : ItemStack.EMPTY;
        if (!ItemStack.isSameItemSameComponents(rocket, shown)) {
            shown = rocket.copy();
            syncToClients();
        }
    }

    private void liftOff(ServerLevel level) {
        int needed = neededFuel();
        List<ItemStack> payload = new ArrayList<>();
        if (cargoMode) {
            for (int slot = SLOT_CARGO; slot < SLOT_COUNT; slot++) {
                payload.add(items.get(slot));
                items.set(slot, ItemStack.EMPTY);
            }
        } else {
            if (module(this, false) == Requirement.PRESENT) {
                items.get(SLOT_MODULE).shrink(1);
            }
            payload.add(items.get(SLOT_SATELLITE).split(1));
        }
        Optional<MissileTarget> target = cargoMode ? Optional.ofNullable(items.get(SLOT_TARGET).get(HbmDataComponents.MISSILE_TARGET)) : Optional.empty();
        SoyuzEntity.launch(level, Vec3.atBottomCenterOf(worldPosition.above()), items.get(SLOT_ROCKET).split(1), payload, target);
        level.playSound(null, worldPosition, HbmSoundEvents.ENTITY_SOYUZ_TAKEOFF, SoundSource.BLOCKS, VOLUME, 1.1F);
        fuel.drain(needed, IFluidHandler.FluidAction.EXECUTE);
        oxidizer.drain(needed, IFluidHandler.FluidAction.EXECUTE);
        energyStorage.setEnergyStored(energyStorage.getEnergyStored() - LAUNCH_POWER);
        setChanged();
    }

    /** The countdown, and smoke under a rocket that is leaving. */
    @Override
    public void clientTick() {
        clientCountdown = isActive() ? Math.max(0, clientCountdown - 1) : COUNTDOWN;
        AABB above = new AABB(worldPosition).expandTowards(0.0D, 10.0D, 0.0D);
        if (!level.getEntitiesOfClass(SoyuzEntity.class, above).isEmpty()) {
            ExplosionLarge.spawnShock(level, worldPosition.getX() + 0.5D, worldPosition.getY() - 3.0D, worldPosition.getZ() + 0.5D, SMOKE, level.random.nextGaussian() * 3.0D + 6.0D);
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_ROCKET -> SoyuzSkin.of(stack) != null;
            case SLOT_TARGET -> LaunchPadBlockEntity.isDesignator(stack);
            case SLOT_MODULE -> isModule(stack);
            case SLOT_FUEL -> isFuel(stack);
            case SLOT_OXIDIZER -> isOxidizer(stack);
            case SLOT_FUEL_OUTPUT, SLOT_OXIDIZER_OUTPUT -> false;
            case SLOT_SATELLITE -> Satellite.of(stack) != null;
            default -> true;
        };
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot != SLOT_FUEL_OUTPUT && slot != SLOT_OXIDIZER_OUTPUT;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_FUEL_OUTPUT || slot == SLOT_OXIDIZER_OUTPUT;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.soyuzLauncher");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new SoyuzLauncherMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("shown", shown.saveOptional(registries));
        tag.putInt("progress", progress);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("fuel", fuel.save(registries, new CompoundTag()));
        tag.put("oxidizer", oxidizer.save(registries, new CompoundTag()));
        tag.putBoolean("cargo_mode", cargoMode);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        fuel.load(registries, tag.getCompound("fuel"));
        oxidizer.load(registries, tag.getCompound("oxidizer"));
        cargoMode = tag.getBoolean("cargo_mode");
        shown = ItemStack.parseOptional(registries, tag.getCompound("shown"));
        clientCountdown = progress;
    }
}
