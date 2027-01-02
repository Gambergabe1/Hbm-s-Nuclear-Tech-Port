package com.hbm.blockentity.reactor;

import com.hbm.block.reactor.CoreHatchBlock;
import com.hbm.blockentity.HatchedCore;
import com.hbm.machine.MachinePort;
import com.hbm.menu.LargeReactorMenu;
import com.hbm.menu.LongData;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.reactor.ReactorFuelType;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The middle of the big nuclear reactor. Around it stand four fuel chambers and four control rods; each further layer of them
 * with a boiler in the middle makes the reactor larger.
 */
public final class LargeReactorBlockEntity extends AbstractReactorBlockEntity implements HatchedCore {
    public static final int SLOT_WATER_IN = 0;
    public static final int SLOT_WATER_OUT = 1;
    public static final int SLOT_COOLANT_IN = 2;
    public static final int SLOT_COOLANT_OUT = 3;
    public static final int SLOT_FUEL_IN = 4;
    public static final int SLOT_FUEL_OUT = 5;
    public static final int SLOT_CASK_IN = 6;
    public static final int SLOT_CASK_OUT = 7;
    public static final int SLOT_COUNT = 8;
    public static final int WATER_CAPACITY = 512_000;
    public static final int COOLANT_CAPACITY = 64_000;
    public static final int STEAM_CAPACITY = 512_000;
    public static final int FUEL_PER_LAYER = 240 * ReactorFuelType.UNITS;
    public static final int HATCH_DISTANCE = 2;

    /** How far up and down it may reach. */
    private static final int MAX_LAYERS = 7;
    private static final int CHECK_INTERVAL = 20;
    /** For how long a full load lasts with the rods all the way out. */
    private static final int CYCLE = 24_000;
    /** Of water, in mB per tick and layer. */
    private static final double WATER_PER_TICK = 640.0D;
    private static final float EXPLOSION = 7.5F;
    private static final float DEBRIS_EXPLOSION = 5.0F;
    private static final float FUEL_RADIATION = 25_000.0F / (15.0F * FUEL_PER_LAYER);
    private static final float RADIATION_LIMIT = 75_000.0F;

    private boolean checked;
    private boolean complete;
    private int layersAbove;
    private int layersBelow;
    private int lastRods = MAX_RODS;
    private int fuel;
    private int waste;
    /** What it runs on, or has run on last. */
    @Nullable
    private ResourceLocation fuelType;

    public LargeReactorBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.REACTOR_COMPUTER.get(), pos, blockState, SLOT_COUNT, WATER_CAPACITY, COOLANT_CAPACITY, STEAM_CAPACITY);
    }

    @Override
    public boolean isComplete() {
        return complete;
    }

    @Override
    public boolean isOn() {
        return rods > 0;
    }

    @Override
    public void setOn(boolean on) {
        if (on != isOn()) {
            if (!on) {
                lastRods = rods;
            }
            rods = on ? lastRods : 0;
            setChanged();
        }
    }

    @Override
    public void setRods(int rods) {
        this.rods = Mth.clamp(rods, 0, MAX_RODS);
        if (this.rods > 0) {
            lastRods = this.rods;
        }
        setChanged();
    }

    private int layers() {
        return 1 + layersAbove + layersBelow;
    }

    private int capacity() {
        return layers() * FUEL_PER_LAYER;
    }

    @Override
    public int getFuelPercent() {
        return (int) Math.min(100L, fuel * 100L / capacity());
    }

    private Registry<ReactorFuelType> types() {
        return level.registryAccess().registryOrThrow(ReactorFuelType.REGISTRY);
    }

    private Optional<Holder.Reference<ReactorFuelType>> type() {
        return Optional.ofNullable(fuelType).flatMap(id -> types().getHolder(ResourceKey.create(ReactorFuelType.REGISTRY, id)));
    }

    private int typeId() {
        return type().map(type -> types().getId(type.value())).orElse(-1);
    }

    @Override
    protected LongData numbers() {
        return LongData.sending(() -> coreHeat, () -> hullHeat, () -> rods, this::layers, () -> fuel, () -> waste, () -> typeId() + 1);
    }

    @Override
    public void serverTick() {
        if (!checked || level.getGameTime() % CHECK_INTERVAL == 0) {
            checked = true;
            measure();
        }
        if (!complete) {
            setActive(false);
            return;
        }
        emptyContainerSlot(SLOT_WATER_IN, SLOT_WATER_OUT, water);
        emptyContainerSlot(SLOT_COOLANT_IN, SLOT_COOLANT_OUT, coolant);
        loadFuel();
        fillCask();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            usePort(side);
        }
        burn();
        cool(1.0D);
        boil(WATER_PER_TICK * layers() * getGrade().perWater());
        setActive(coreHeat > 0);
        if (isOverheated()) {
            explode((ServerLevel) level);
            return;
        }
        if (coreHeat > 0 && level.getGameTime() % CHECK_INTERVAL == 0) {
            radiate((float) coreHeat / MAX_CORE_HEAT * openShare(), 1.0F);
        }
        MachinePort.pushFluid(level, worldPosition, Direction.NORTH, steamPorts(), steam);
        setChanged();
    }

    private void measure() {
        boolean wasComplete = complete;
        complete = isLayer(worldPosition);
        layersAbove = complete ? countLayers(Direction.UP) : 0;
        layersBelow = complete ? countLayers(Direction.DOWN) : 0;
        fuel = Math.min(fuel, capacity());
        waste = Math.min(waste, capacity());
        if (complete != wasComplete) {
            setChanged();
        }
    }

    private int countLayers(Direction direction) {
        int count = 0;
        while (count < MAX_LAYERS) {
            BlockPos middle = worldPosition.relative(direction, count + 1);
            if (!level.isLoaded(middle) || !level.getBlockState(middle).is(HbmBlocks.REACTOR_CONDUCTOR.get()) || !isLayer(middle)) {
                break;
            }
            count++;
        }
        return count;
    }

    private boolean isLayer(BlockPos middle) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x == 0 && z == 0) {
                    continue;
                }
                Block expected = (x != 0 && z != 0 ? HbmBlocks.REACTOR_ELEMENT : HbmBlocks.REACTOR_CONTROL).get();
                BlockPos pos = middle.offset(x, 0, z);
                if (!level.isLoaded(pos) || !level.getBlockState(pos).is(expected)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Takes one piece of fuel from the slot. A blade that is as hot as the fuel already is changed by the heat of the core. */
    private void loadFuel() {
        ItemStack stack = items.get(SLOT_FUEL_IN);
        if (coreHeat > 0 && stack.is(HbmItems.METEORITE_SWORD_BRED)) {
            items.set(SLOT_FUEL_IN, HbmItems.METEORITE_SWORD_IRRADIATED.get().getDefaultInstance());
            return;
        }
        ReactorFuelType.Portion portion = ReactorFuelType.portionOf(level.registryAccess(), stack);
        ItemStack remainder = stack.getCraftingRemainingItem();
        if (portion == null || !accepts(portion) || !remainder.isEmpty() && !canMergeResultIntoSlot(SLOT_FUEL_OUT, remainder)) {
            return;
        }
        take(portion);
        stack.shrink(1);
        mergeResultIntoSlot(SLOT_FUEL_OUT, remainder);
    }

    /** It has to run out before it gets another kind. */
    private boolean accepts(ReactorFuelType.Portion portion) {
        return fuel + portion.units() <= capacity() && (fuel == 0 || portion.type().key().location().equals(fuelType));
    }

    private void take(ReactorFuelType.Portion portion) {
        fuelType = portion.type().key().location();
        fuel += portion.units();
    }

    private void fillCask() {
        ItemStack stack = items.get(SLOT_CASK_IN);
        if (stack.isEmpty() || waste == 0) {
            return;
        }
        type().map(Holder::value).ifPresent(type -> {
            for (ReactorFuelType.Cask cask : type.casks()) {
                int units = type.units(cask.amount());
                if (units <= waste && cask.empty().test(stack) && canMergeResultIntoSlot(SLOT_CASK_OUT, cask.filled())) {
                    waste -= units;
                    stack.shrink(1);
                    mergeResultIntoSlot(SLOT_CASK_OUT, cask.filled());
                    return;
                }
            }
        });
    }

    /** Ejectors and inserters move items between the reactor and the inventory in front of them. */
    private void usePort(Direction side) {
        BlockPos pos = worldPosition.relative(side, HATCH_DISTANCE);
        if (!level.isLoaded(pos.relative(side))) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        boolean ejector = state.is(HbmBlocks.REACTOR_EJECTOR.get());
        if (!ejector && !state.is(HbmBlocks.REACTOR_INSERTER.get()) || state.getValue(CoreHatchBlock.FACING) != side) {
            return;
        }
        IItemHandler inventory = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(side), side.getOpposite());
        if (inventory == null) {
            return;
        }
        if (ejector) {
            eject(inventory);
        } else {
            insert(inventory);
        }
    }

    private void eject(IItemHandler inventory) {
        type().map(Holder::value).ifPresent(type -> {
            int units = type.units(type.waste().amount());
            if (waste >= units && ItemHandlerHelper.insertItemStacked(inventory, new ItemStack(type.waste().item()), false).isEmpty()) {
                waste -= units;
            }
        });
    }

    private void insert(IItemHandler inventory) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ReactorFuelType.Portion portion = ReactorFuelType.portionOf(level.registryAccess(), inventory.extractItem(slot, 1, true));
            if (portion != null && accepts(portion)) {
                ItemStack remainder = inventory.extractItem(slot, 1, false).getCraftingRemainingItem();
                take(portion);
                Block.popResource(level, worldPosition.above(layersAbove + 1), ItemHandlerHelper.insertItemStacked(inventory, remainder, false));
                return;
            }
        }
    }

    private void burn() {
        Optional<ReactorFuelType> type = type().map(Holder::value);
        int burned = Math.min((int) ((long) capacity() / CYCLE * rods / MAX_RODS), Math.min(fuel, capacity() - waste));
        if (burned > 0 && type.isPresent()) {
            fuel -= burned;
            waste += burned;
            coreHeat += (int) ((double) burned / layers() * type.get().heat() / ReactorFuelType.UNITS);
        }
    }

    /** Steam leaves through hatches, and at both ends of the column. */
    private List<MachinePort> steamPorts() {
        List<MachinePort> ports = new ArrayList<>();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState state = level.getBlockState(worldPosition.relative(side, HATCH_DISTANCE));
            if (state.is(HbmBlocks.REACTOR_HATCH.get()) && state.getValue(CoreHatchBlock.FACING) == side) {
                ports.add(new MachinePort(side.getNormal().multiply(HATCH_DISTANCE + 1), side));
            }
        }
        ports.add(new MachinePort(0, layersAbove + 1, 0, Direction.UP));
        ports.add(new MachinePort(0, -layersBelow - 1, 0, Direction.DOWN));
        return ports;
    }

    /** How much of its surface is not covered by anything that holds radiation back. */
    private float openShare() {
        int open = 0;
        for (int y = -layersBelow; y <= layersAbove; y++) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                for (int along = -1; along <= 1; along++) {
                    BlockState state = level.getBlockState(worldPosition.relative(side, HATCH_DISTANCE).relative(side.getClockWise(), along).above(y));
                    if (!isShielding(state) && !(state.getBlock() instanceof CoreHatchBlock)) {
                        open++;
                    }
                }
            }
        }
        return open / (12.0F * layers());
    }

    private void explode(ServerLevel serverLevel) {
        BlockPos center = worldPosition;
        int above = layersAbove;
        int below = layersBelow;
        meltDown(serverLevel, EXPLOSION, fuel * FUEL_RADIATION, RADIATION_LIMIT, () -> {
            scatterCorium(serverLevel, center, above, below);
            serverLevel.setBlockAndUpdate(center, HbmBlocks.SELLAFIELD_CORE.get().defaultBlockState());
        });
    }

    /** About half of the molten chambers stays where they were. */
    private static void scatterCorium(ServerLevel level, BlockPos center, int above, int below) {
        RandomSource random = level.random;
        for (int y = -below; y <= above; y++) {
            for (int corner = 0; corner < 4; corner++) {
                if (random.nextBoolean()) {
                    continue;
                }
                BlockPos pos = center.offset((corner & 1) * 2 - 1, y, (corner >> 1) * 2 - 1);
                int kind = random.nextInt(10);
                Block block = kind < 1 ? HbmFluids.CORIUM_FLUID.block().get() : kind < 4 ? HbmBlocks.BLOCK_CORIUM.get() : HbmBlocks.BLOCK_CORIUM_COBBLE.get();
                level.setBlockAndUpdate(pos, block.defaultBlockState());
                if (random.nextInt(5) == 0) {
                    level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, DEBRIS_EXPLOSION, Level.ExplosionInteraction.BLOCK);
                }
            }
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot == SLOT_WATER_IN || slot == SLOT_COOLANT_IN || slot == SLOT_FUEL_IN || slot == SLOT_CASK_IN;
    }

    @Override
    protected boolean canExtract(int slot) {
        return !canInsert(slot);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_WATER_IN, SLOT_COOLANT_IN -> FluidContainerSlot.hasFluidHandler(stack);
            case SLOT_FUEL_IN -> isFuel(level, stack);
            case SLOT_CASK_IN -> ReactorFuelType.isCask(level.registryAccess(), stack);
            default -> false;
        };
    }

    public static boolean isFuel(Level level, ItemStack stack) {
        return stack.is(HbmItems.METEORITE_SWORD_BRED) || ReactorFuelType.portionOf(level.registryAccess(), stack) != null;
    }

    /** Players stand at the hatches. */
    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player, HATCH_DISTANCE + Container.DEFAULT_DISTANCE_BUFFER);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.reactorLarge");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new LargeReactorMenu(containerId, inventory, this, menuData, numbers());
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveTankData(tag, registries);
        tag.putInt("last_rods", lastRods);
        tag.putInt("fuel", fuel);
        tag.putInt("waste", waste);
        if (fuelType != null) {
            tag.putString("fuel_type", fuelType.toString());
        }
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTankData(tag, registries);
        lastRods = tag.contains("last_rods") ? tag.getInt("last_rods") : MAX_RODS;
        fuel = tag.getInt("fuel");
        waste = tag.getInt("waste");
        fuelType = tag.contains("fuel_type") ? ResourceLocation.tryParse(tag.getString("fuel_type")) : null;
    }
}
