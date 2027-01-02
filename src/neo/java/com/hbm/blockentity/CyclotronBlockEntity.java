package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.entity.effect.BalefireExplosionEntity;
import com.hbm.entity.effect.BlackHoleEntity;
import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.machine.MachinePort;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.CyclotronMenu;
import com.hbm.recipe.CyclotronRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmRecipeSerializers;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

/** Runs up to three targets at once. Without coolant it overheats, and after a minute it blows up. */
public final class CyclotronBlockEntity extends AbstractPoweredMachineBlockEntity {
    /** Each of these three ranges has one slot for each lane. */
    public static final int BOX_START = 1;
    public static final int TARGET_START = 4;
    public static final int OUTPUT_START = 7;
    public static final int SLOT_ANTIMATTER_EMPTY = 10;
    public static final int SLOT_ANTIMATTER_FILLED = 11;
    public static final int SLOT_COOLANT = 12;
    public static final int SLOT_COOLANT_EMPTIED = 13;
    public static final int UPGRADE_START = 14;
    public static final int SLOT_COUNT = UPGRADE_START + 2;
    public static final int LANES = 3;

    public static final int MAX_POWER = 1_000_000_000;
    public static final int COOLANT_CAPACITY = 32_000;
    public static final int ANTIMATTER_CAPACITY = 8_000;

    private static final int DURATION = 690;
    private static final int CONSUMPTION = 1_000_000;
    private static final int SAVED_PER_LEVEL = 100_000;
    private static final int EXPORT_INTERVAL = 10;
    /** What fits into the four holes around the machine. With all of them filled it is faster and needs no coolant. */
    private static final List<Supplier<Item>> PLUGS = List.of(
        HbmItems.POWDER_BALEFIRE::get, HbmItems.BOOK_OF_BOXCARS::get, HbmItems.DIAMOND_GAVEL::get, HbmItems.COIN_MASKMAN::get
    );
    private static final int ALL_PLUGS = (1 << PLUGS.size()) - 1;
    private static final int PLUGGED_SPEED = 8;

    private static final int WARNING_HEAT = 600;
    private static final int CRITICAL_HEAT = 1_000;
    private static final int SHUTDOWN_SOUND_HEAT = 1_140;
    private static final int EXPLOSION_HEAT = 1_200;
    private static final int NUKE_RADIUS = 52;

    private static final List<MachinePort> PORTS = List.of(
        new MachinePort(3, 0, 1, Direction.EAST), new MachinePort(3, 0, -1, Direction.EAST),
        new MachinePort(-3, 0, 1, Direction.WEST), new MachinePort(-3, 0, -1, Direction.WEST),
        new MachinePort(1, 0, 3, Direction.SOUTH), new MachinePort(-1, 0, 3, Direction.SOUTH),
        new MachinePort(1, 0, -3, Direction.NORTH), new MachinePort(-1, 0, -3, Direction.NORTH)
    );

    private final HbmFluidTank coolant = new HbmFluidTank(COOLANT_CAPACITY, fluid -> fluid.is(HbmFluids.COOLANT.source().get())).setChangeListener(this::setChanged);
    private final HbmFluidTank antimatter = new HbmFluidTank(ANTIMATTER_CAPACITY).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(coolant, antimatter);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(coolant), List.of(antimatter));

    private boolean on;
    private int plugs;
    private int heat;

    public CyclotronBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_CYCLOTRON.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        maxProgress = DURATION;
    }

    public void toggle() {
        on = !on;
        setChanged();
        syncToClients();
    }

    public boolean isOn() {
        return on;
    }

    public boolean hasPlug(int plug) {
        return (plugs & 1 << plug) != 0;
    }

    public boolean isPlugged() {
        return plugs == ALL_PLUGS;
    }

    /** Which hole the item fits into, or -1. */
    private int plugFor(ItemStack stack) {
        for (int plug = 0; plug < PLUGS.size(); plug++) {
            if (stack.is(PLUGS.get(plug).get()) && !hasPlug(plug)) {
                return plug;
            }
        }
        return -1;
    }

    public boolean canPlug(ItemStack stack) {
        return plugFor(stack) >= 0;
    }

    public void plug(ItemStack stack) {
        plugs |= 1 << plugFor(stack);
        setChanged();
        syncToClients();
    }

    @Override
    protected int option() {
        return on ? 1 : 0;
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    private static List<CyclotronRecipe> recipes(Level level) {
        return level.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.CYCLOTRON_TYPE.get()).stream().map(holder -> holder.value()).toList();
    }

    public static boolean isBox(@Nullable Level level, ItemStack stack) {
        return level != null && recipes(level).stream().anyMatch(recipe -> recipe.box().test(stack));
    }

    public static boolean isTarget(@Nullable Level level, ItemStack stack) {
        return level != null && recipes(level).stream().anyMatch(recipe -> recipe.ingredient().test(stack));
    }

    /** Null if the lane has nothing to do, or no room for the result. */
    @Nullable
    private CyclotronRecipe recipeInLane(int lane) {
        ItemStack box = items.get(BOX_START + lane);
        ItemStack target = items.get(TARGET_START + lane);
        if (box.isEmpty() || target.isEmpty()) {
            return null;
        }
        return level.getRecipeManager().getRecipeFor(HbmRecipeSerializers.CYCLOTRON_TYPE.get(), new CyclotronRecipe.Input(target, box), level)
            .map(holder -> holder.value())
            .filter(recipe -> canMergeResultIntoSlot(OUTPUT_START + lane, recipe.result()))
            .orElse(null);
    }

    private boolean canWork() {
        for (int lane = 0; lane < LANES; lane++) {
            if (recipeInLane(lane) != null) {
                return true;
            }
        }
        return false;
    }

    private List<ItemStack> upgrades() {
        return items.subList(UPGRADE_START, SLOT_COUNT);
    }

    @Override
    public void serverTick() {
        Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
        if (level.getGameTime() % EXPORT_INTERVAL == 0L) {
            MachinePort.pushFluid(level, worldPosition, facing, PORTS, antimatter);
            for (int lane = 0; lane < LANES; lane++) {
                loadLane(lane, containerAt(lane, facing, true));
                unloadLane(lane, containerAt(lane, facing, false));
            }
        }
        chargeFromBatterySlot(SLOT_BATTERY);
        emptyContainerSlot(SLOT_COOLANT, SLOT_COOLANT_EMPTIED, coolant);
        fillContainerSlot(SLOT_ANTIMATTER_EMPTY, SLOT_ANTIMATTER_FILLED, antimatter);

        int consumption = CONSUMPTION - SAVED_PER_LEVEL * MachineUpgrades.POWER.level(upgrades(), 3);
        boolean working = on && energyStorage.getEnergyStored() >= consumption && canWork();
        setActive(working);
        if (!working) {
            progress = 0;
            return;
        }
        energyStorage.consumeEnergy(consumption);
        progress += 1 + MachineUpgrades.SPEED.level(upgrades(), 3) + (isPlugged() ? PLUGGED_SPEED : 0);
        if (progress >= DURATION) {
            progress = 0;
            for (int lane = 0; lane < LANES; lane++) {
                finish(lane);
            }
        }
        setChanged();
        if (!isPlugged()) {
            cool((ServerLevel) level);
        }
    }

    private void finish(int lane) {
        CyclotronRecipe recipe = recipeInLane(lane);
        if (recipe != null) {
            items.get(BOX_START + lane).shrink(1);
            items.get(TARGET_START + lane).shrink(1);
            mergeResultIntoSlot(OUTPUT_START + lane, recipe.result());
            if (recipe.antimatter() > 0) {
                antimatter.fill(new FluidStack(HbmFluids.AMAT.source().get(), recipe.antimatter()), IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    private void cool(ServerLevel level) {
        if (!coolant.isEmpty()) {
            heat = 0;
            if (level.random.nextInt(3) == 0) {
                coolant.drain(1, IFluidHandler.FluidAction.EXECUTE);
            }
            return;
        }
        if (level.random.nextInt(1 + MachineUpgrades.EFFECT.level(upgrades(), 3)) != 0) {
            return;
        }
        heat++;
        double x = worldPosition.getX() + 0.5D;
        double y = worldPosition.getY() + 1.5D;
        double z = worldPosition.getZ() + 0.5D;
        if (level.random.nextInt(7 - Math.min(Mth.positiveCeilDiv(heat, 200), 6)) == 0) {
            ExplosionLarge.spawnTracers(level, x, y + 1.75D, z, 1);
        }
        if (heat > WARNING_HEAT) {
            burnEntities(level, heat > CRITICAL_HEAT ? 25.0D : 10.0D);
        }
        if (heat > CRITICAL_HEAT && heat % 4 == 0) {
            ExplosionLarge.spawnBurst(level, x, y + 1.75D, z, 18, 1.0D);
        }
        if (heat == SHUTDOWN_SOUND_HEAT) {
            level.playSound(null, x, y, z, HbmSoundEvents.BLOCK_SHUTDOWN, SoundSource.BLOCKS, 10.0F, 1.0F);
        }
        if (heat > EXPLOSION_HEAT) {
            explode(level, new Vec3(x, y, z));
        }
    }

    private void burnEntities(ServerLevel level, double range) {
        Vec3 center = worldPosition.getCenter().add(0.0D, 1.0D, 0.0D);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, 2.0D * range, 2.0D * range, 2.0D * range))) {
            if (living.distanceToSqr(center) <= range * range) {
                living.igniteForSeconds(5.0F);
            }
        }
    }

    private void explode(ServerLevel level, Vec3 center) {
        level.removeBlock(worldPosition, false);
        ExplosionLarge.explodeFire(level, center.x, center.y, center.z, 25.0F, true, false, true);
        int accident = level.random.nextInt(10);
        if (accident < 2) {
            NuclearExplosionEntity.detonate(level, center, NUKE_RADIUS, true);
        } else if (accident < 4) {
            BalefireExplosionEntity.detonate(level, center, NUKE_RADIUS);
        } else if (accident == 4) {
            BlackHoleEntity.open(level, center, 1.5F + level.random.nextFloat(), BlackHoleEntity.Kind.BLACK_HOLE);
        }
    }

    /** Boxes and targets come from containers at the back; the results go to containers at the front. */
    @Nullable
    private IItemHandler containerAt(int lane, Direction facing, boolean input) {
        Vec3i offset = new Vec3i(lane - 1, 0, input ? 3 : -3);
        BlockPos pos = worldPosition.offset(AbstractMultiblockMachineBlock.rotate(offset, facing));
        return level.isLoaded(pos) ? level.getCapability(Capabilities.ItemHandler.BLOCK, pos, input ? facing : facing.getOpposite()) : null;
    }

    private void loadLane(int lane, @Nullable IItemHandler source) {
        if (source == null) {
            return;
        }
        for (int slot = 0; slot < source.getSlots(); slot++) {
            ItemStack offered = source.extractItem(slot, Item.ABSOLUTE_MAX_STACK_SIZE, true);
            if (!offered.isEmpty()) {
                int target = isBox(level, offered) ? BOX_START + lane : TARGET_START + lane;
                int accepted = offered.getCount() - getItemHandler().insertItem(target, offered, true).getCount();
                if (accepted > 0) {
                    getItemHandler().insertItem(target, source.extractItem(slot, accepted, false), false);
                }
            }
        }
    }

    private void unloadLane(int lane, @Nullable IItemHandler destination) {
        ItemStack product = items.get(OUTPUT_START + lane);
        if (destination != null && !product.isEmpty()) {
            items.set(OUTPUT_START + lane, ItemHandlerHelper.insertItem(destination, product, false));
            setChanged();
        }
    }

    public static boolean isUpgrade(ItemStack stack) {
        return MachineUpgrades.SPEED.matches(stack) || MachineUpgrades.POWER.matches(stack) || MachineUpgrades.EFFECT.matches(stack);
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot < OUTPUT_START || slot == SLOT_ANTIMATTER_EMPTY || slot == SLOT_COOLANT;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot >= OUTPUT_START && slot < SLOT_ANTIMATTER_EMPTY || slot == SLOT_ANTIMATTER_FILLED || slot == SLOT_COOLANT_EMPTIED;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == SLOT_BATTERY) {
            return HbmEnergyHelper.canDischargeIntoMachine(stack);
        }
        if (slot < TARGET_START) {
            return isBox(level, stack);
        }
        if (slot < OUTPUT_START) {
            return isTarget(level, stack);
        }
        return switch (slot) {
            case SLOT_ANTIMATTER_EMPTY -> stack.getCapability(Capabilities.FluidHandler.ITEM) != null;
            case SLOT_COOLANT -> FluidUtil.getFluidContained(stack).isPresent();
            default -> slot >= UPGRADE_START && isUpgrade(stack);
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.cyclotron");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CyclotronMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("on", on);
        tag.putInt("plugs", plugs);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        saveClientData(tag, registries);
        tag.putInt("heat", heat);
        tag.put("coolant", coolant.save(registries, new CompoundTag()));
        tag.put("antimatter", antimatter.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        on = tag.getBoolean("on");
        plugs = tag.getInt("plugs");
        heat = tag.getInt("heat");
        coolant.load(registries, tag.getCompound("coolant"));
        antimatter.load(registries, tag.getCompound("antimatter"));
    }
}
