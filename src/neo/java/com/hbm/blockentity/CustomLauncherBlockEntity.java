package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.CustomLauncherBlock;
import com.hbm.entity.projectile.MissileEntity;
import com.hbm.menu.CustomLauncherMenu;
import com.hbm.missile.MissileAssembly;
import com.hbm.missile.MissilePart;
import com.hbm.missile.MissileTarget;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** Fuels a custom missile and sends it on its way; of both the compact and the large launch pad. */
public final class CustomLauncherBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_MISSILE = 1;
    public static final int SLOT_TARGET = 2;
    public static final int SLOT_FUEL = 3;
    public static final int SLOT_OXIDIZER = 4;
    public static final int SLOT_SOLID = 5;
    public static final int SLOT_FUEL_OUTPUT = 6;
    public static final int SLOT_OXIDIZER_OUTPUT = 7;
    public static final int SLOT_COUNT = 8;
    /** Solid fuel is shown in steps of this size, as menu values are small. */
    public static final int SOLID_STEP = 10;
    private static final int SOLID_PER_ITEM = 250;
    private static final int MAX_POWER = 100_000;
    private static final int LAUNCH_POWER = 75_000;
    /** How long it takes for the smoke to clear, in ticks. */
    private static final int CLEARING_TIME = 100;
    private static final double LAUNCH_HEIGHT = 1.5D;
    private static final float LAUNCH_VOLUME = 10.0F;

    private final int capacity;
    private final boolean adjustable;
    private final HbmFluidTank fuel;
    private final HbmFluidTank oxidizer;
    private final List<HbmFluidTank> tanks;
    private final IFluidHandler fluidHandler;
    private int solidFuel;
    private MissilePart.Size padSize = MissilePart.Size.SMALL;
    private int clearing;
    /** What players see standing on it. */
    private ItemStack shown = ItemStack.EMPTY;

    public CustomLauncherBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.CUSTOM_LAUNCHER.get(), pos, state, SLOT_COUNT, MAX_POWER);
        CustomLauncherBlock block = (CustomLauncherBlock) state.getBlock();
        capacity = block.capacity();
        adjustable = block.isAdjustable();
        fuel = new HbmFluidTank(capacity, fluid -> isUseful(fluid, MissilePart.Fuel::fuel)).setChangeListener(this::setChanged);
        oxidizer = new HbmFluidTank(capacity, fluid -> isUseful(fluid, MissilePart.Fuel::oxidizer)).setChangeListener(this::setChanged);
        tanks = List.of(fuel, oxidizer);
        fluidHandler = new MachineFluidHandler(tanks, List.of());
    }

    public ItemStack shownMissile() {
        return shown;
    }

    public MissilePart.Size padSize() {
        return padSize;
    }

    public boolean isAdjustable() {
        return adjustable;
    }

    public void setPadSize(MissilePart.Size size) {
        if (adjustable && padSize != size) {
            padSize = size;
            setChanged();
            syncToClients();
        }
    }

    /** Null if the stack is no missile that a pad of this size can hold. */
    @Nullable
    public static MissileAssembly.Parts fittingParts(ItemStack stack, MissilePart.Size padSize) {
        MissileAssembly missile = MissileAssembly.of(stack);
        return missile == null ? null : missile.parts().filter(parts -> parts.fuselage().top() == padSize).orElse(null);
    }

    @Nullable
    private MissileAssembly.Parts missile() {
        return fittingParts(items.get(SLOT_MISSILE), padSize);
    }

    /** With a missile on the pad only what that burns, otherwise whatever any missile does. */
    private boolean isUseful(FluidStack fluid, Function<MissilePart.Fuel, TagKey<Fluid>> use) {
        MissileAssembly.Parts parts = missile();
        return parts != null
            ? fluid.is(use.apply(parts.fuselage().fuel()))
            : Arrays.stream(MissilePart.Fuel.values()).anyMatch(kind -> fluid.is(use.apply(kind)));
    }

    /** What the missile on the pad cannot burn is let out. */
    private static void clean(HbmFluidTank tank, int needed, TagKey<Fluid> use) {
        if (needed > 0 && !tank.isEmpty() && !tank.getFluid().is(use)) {
            tank.setFluid(FluidStack.EMPTY);
        }
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    /** Nothing if all missiles have to be of the same size. */
    @Override
    protected int option() {
        return adjustable ? padSize.ordinal() + 1 : 0;
    }

    @Override
    public void serverTick() {
        chargeFromBatterySlot(SLOT_BATTERY);
        MissileAssembly.Parts parts = missile();
        if (parts != null) {
            clean(fuel, parts.fuselage().neededFuel(), parts.fuselage().fuel().fuel());
            clean(oxidizer, parts.fuselage().neededOxidizer(), parts.fuselage().fuel().oxidizer());
        }
        emptyContainerSlot(SLOT_FUEL, SLOT_FUEL_OUTPUT, fuel);
        emptyContainerSlot(SLOT_OXIDIZER, SLOT_OXIDIZER_OUTPUT, oxidizer);
        if (items.get(SLOT_SOLID).is(HbmTags.MISSILE_SOLID_FUEL) && solidFuel + SOLID_PER_ITEM <= capacity) {
            items.get(SLOT_SOLID).shrink(1);
            solidFuel += SOLID_PER_ITEM;
            setChanged();
        }
        progress = solidFuel / SOLID_STEP;
        maxProgress = capacity / SOLID_STEP;
        if (clearing > 0) {
            clearing--;
        }
        ItemStack visible = clearing > 0 ? ItemStack.EMPTY : items.get(SLOT_MISSILE);
        if (!ItemStack.isSameItemSameComponents(visible, shown)) {
            shown = visible.copy();
            syncToClients();
        }
    }

    /** @return false if it is not ready */
    public boolean launch(ServerLevel level) {
        ItemStack stack = items.get(SLOT_MISSILE);
        MissileAssembly.Parts parts = missile();
        MissileTarget target = items.get(SLOT_TARGET).get(HbmDataComponents.MISSILE_TARGET);
        if (parts == null || target == null || clearing > 0 || energyStorage.getEnergyStored() < LAUNCH_POWER) {
            return false;
        }
        MissilePart.Fuselage fuselage = parts.fuselage();
        if (fuel.getFluidAmount() < fuselage.neededFuel() || oxidizer.getFluidAmount() < fuselage.neededOxidizer() || solidFuel < fuselage.neededSolidFuel()) {
            return false;
        }
        MissileTarget hit = MissileAssembly.of(stack).stray(target, worldPosition.getX(), worldPosition.getZ(), level.random);
        // Straight up would mean back down onto the launch pad.
        int x = hit.x() == worldPosition.getX() && hit.z() == worldPosition.getZ() ? hit.x() + 1 : hit.x();
        MissileEntity.launch(level, Vec3.atBottomCenterOf(worldPosition).add(0.0D, LAUNCH_HEIGHT, 0.0D), stack, x, hit.z());
        fuel.drain(fuselage.neededFuel(), IFluidHandler.FluidAction.EXECUTE);
        oxidizer.drain(fuselage.neededOxidizer(), IFluidHandler.FluidAction.EXECUTE);
        solidFuel -= fuselage.neededSolidFuel();
        energyStorage.setEnergyStored(energyStorage.getEnergyStored() - LAUNCH_POWER);
        stack.shrink(1);
        clearing = CLEARING_TIME;
        setChanged();
        level.playSound(null, worldPosition, HbmSoundEvents.WEAPON_MISSILE_TAKE_OFF, SoundSource.BLOCKS, LAUNCH_VOLUME, 1.0F);
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_MISSILE -> MissileAssembly.of(stack) != null;
            case SLOT_TARGET -> LaunchPadBlockEntity.isDesignator(stack);
            case SLOT_FUEL -> holds(stack, MissilePart.Fuel::fuel);
            case SLOT_OXIDIZER -> holds(stack, MissilePart.Fuel::oxidizer);
            case SLOT_SOLID -> stack.is(HbmTags.MISSILE_SOLID_FUEL);
            default -> false;
        };
    }

    /** Whether there is something in the container that some missile needs. */
    public static boolean holds(ItemStack stack, Function<MissilePart.Fuel, TagKey<Fluid>> use) {
        return FluidUtil.getFluidContained(stack)
            .filter(fluid -> Arrays.stream(MissilePart.Fuel.values()).anyMatch(kind -> fluid.is(use.apply(kind))))
            .isPresent();
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot < SLOT_FUEL_OUTPUT;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot >= SLOT_FUEL_OUTPUT;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(adjustable ? "container.launchTable" : "container.compactLauncher");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CustomLauncherMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("shown", shown.saveOptional(registries));
        tag.putString("pad_size", padSize.getSerializedName());
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("fuel", fuel.save(registries, new CompoundTag()));
        tag.put("oxidizer", oxidizer.save(registries, new CompoundTag()));
        tag.putInt("solid_fuel", solidFuel);
        tag.putInt("clearing", clearing);
        tag.putString("pad_size", padSize.getSerializedName());
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        fuel.load(registries, tag.getCompound("fuel"));
        oxidizer.load(registries, tag.getCompound("oxidizer"));
        solidFuel = tag.getInt("solid_fuel");
        clearing = tag.getInt("clearing");
        padSize = MissilePart.Size.byName(tag.getString("pad_size"));
        shown = ItemStack.parseOptional(registries, tag.getCompound("shown"));
    }
}
