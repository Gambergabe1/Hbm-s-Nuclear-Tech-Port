package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.WatzBlock;
import com.hbm.block.WatzPumpBlock;
import com.hbm.entity.projectile.VolcanicBombEntity;
import com.hbm.machine.MachinePort;
import com.hbm.menu.WatzMenu;
import com.hbm.radiation.ChunkRadiation;
import com.hbm.recipe.FluidEnergyRecipe;
import com.hbm.registry.HbmAdvancements;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;
import com.hbm.watz.WatzFuel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * One segment of a Watz reactor. Segments on top of each other work as one: the topmost runs all of them, they share
 * their fluids, and fresh pellets fall down while depleted ones move up.
 */
public final class WatzBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_COUNT = 24;
    public static final int TANK_CAPACITY = 64_000;
    public static final int TANKS = 3;
    public static final int FLAG_ON = 1;
    public static final int FLAG_LOCKED = 2;
    /** Heat and ten times the flux, in two halves each, and the number of segments. */
    public static final int EXTRA_DATA_COUNT = 5;

    private static final double COOLING = 0.2D;
    private static final double HEAT_KEPT = 0.99D;
    private static final int SHRAPNEL_PER_SEGMENT = 100;
    private static final float MELTDOWN_RADIATION = 1_000.0F;
    private static final List<MachinePort> OUTLETS = List.of(
        new MachinePort(0, -1, 0, Direction.DOWN), new MachinePort(2, -1, 0, Direction.DOWN), new MachinePort(-2, -1, 0, Direction.DOWN),
        new MachinePort(0, -1, 2, Direction.DOWN), new MachinePort(0, -1, -2, Direction.DOWN)
    );

    private final HbmFluidTank coolant = new HbmFluidTank(TANK_CAPACITY, fluid -> fluid.is(HbmTags.WATZ_COOLANTS)).setChangeListener(this::setChanged);
    private final HbmFluidTank hotCoolant = new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::setChanged);
    private final HbmFluidTank mud = new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(coolant, hotCoolant, mud);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(coolant), List.of(hotCoolant, mud));
    /** What all segments have together. */
    private List<HbmFluidTank> shared = tanks;
    private int segmentCount = 1;
    private int heat;
    private double passiveFlux;
    /** What the last reaction gave off, which is what the next one starts with. */
    private double reactionFlux;
    private boolean on;
    private boolean locked;
    private NonNullList<ItemStack> lockedItems = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);

    private final ContainerData extraData = new ContainerData() {
        @Override
        public int get(int index) {
            int flux = (int) Math.min(Integer.MAX_VALUE, (passiveFlux + reactionFlux) * 10.0D);
            return switch (index) {
                case 0 -> heat & 0xFFFF;
                case 1 -> heat >>> 16;
                case 2 -> flux & 0xFFFF;
                case 3 -> flux >>> 16;
                default -> segmentCount;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return EXTRA_DATA_COUNT;
        }
    };

    public WatzBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.WATZ.get(), pos, blockState, SLOT_COUNT, 0);
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return shared;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    protected int option() {
        return (on ? FLAG_ON : 0) | (locked ? FLAG_LOCKED : 0);
    }

    /** While it is locked, each slot only takes what was in it at that moment. */
    public void toggleLock() {
        locked = !locked;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            lockedItems.set(slot, locked ? items.get(slot).copyWithCount(1) : ItemStack.EMPTY);
        }
        setChanged();
    }

    private static WatzBlockEntity segmentAt(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof WatzBlockEntity segment ? segment : null;
    }

    @Override
    public void serverTick() {
        ServerLevel serverLevel = (ServerLevel) level;
        if (segmentAt(serverLevel, worldPosition.above(WatzBlock.HEIGHT)) != null) {
            return;
        }
        List<WatzBlockEntity> segments = new ArrayList<>();
        for (WatzBlockEntity segment = this; segment != null; segment = segmentAt(serverLevel, segment.worldPosition.below(WatzBlock.HEIGHT))) {
            segments.add(segment);
        }
        List<HbmFluidTank> pool = pool(segments);
        FluidEnergyRecipe cooling = FluidEnergyRecipe.Kind.HEAT_BOILING.find(level, pool.get(0).getFluid());
        for (int i = segments.size() - 1; i >= 0 && cooling != null; i--) {
            WatzBlockEntity segment = segments.get(i);
            segment.heat -= (int) (cooling.run(pool.get(0), pool.get(1), (int) (segment.heat * COOLING / cooling.energy())) * cooling.energy());
        }
        boolean running = isPumpOn(serverLevel);
        WatzBlockEntity above = null;
        for (WatzBlockEntity segment : segments) {
            segment.react(running, pool.get(2));
            if (above != null) {
                segment.exchangePellets(above);
            }
            above = segment;
        }
        boolean flooded = pool.get(2).getSpace() == 0;
        for (WatzBlockEntity segment : segments) {
            segment.heat = (int) (segment.heat * HEAT_KEPT);
            segment.on = running;
            segment.shared = pool;
            segment.segmentCount = segments.size();
            segment.setActive(running);
            segment.setChanged();
        }
        distribute(pool, segments);
        if (flooded) {
            burst(serverLevel, segments);
            return;
        }
        WatzBlockEntity lowest = segments.getLast();
        for (HbmFluidTank output : List.of(lowest.hotCoolant, lowest.mud)) {
            MachinePort.pushFluid(level, lowest.worldPosition, Direction.NORTH, OUTLETS, output);
        }
        if (running && reactionFlux > 0.0D && level.getGameTime() % 20 == 0) {
            HbmAdvancements.awardNearby(serverLevel, new AABB(worldPosition).inflate(50.0D, 10.0D, 50.0D), "progress_watz");
        }
    }

    private boolean isPumpOn(ServerLevel serverLevel) {
        BlockPos pump = worldPosition.above(WatzBlock.HEIGHT);
        BlockState state = serverLevel.getBlockState(pump);
        if (!state.is(HbmBlocks.WATZ_PUMP.get()) || !HbmBlocks.WATZ_PUMP.get().isOrigin(state)) {
            return false;
        }
        BlockPos signal = pump.above(WatzPumpBlock.HEIGHT);
        return serverLevel.getSignal(signal, Direction.UP) > 0 || serverLevel.getSignal(signal, Direction.DOWN) > 0;
    }

    private static List<HbmFluidTank> pool(List<WatzBlockEntity> segments) {
        List<HbmFluidTank> pool = new ArrayList<>();
        for (int i = 0; i < TANKS; i++) {
            HbmFluidTank together = new HbmFluidTank(TANK_CAPACITY * segments.size());
            for (WatzBlockEntity segment : segments) {
                HbmFluidTank tank = segment.tanks.get(i);
                int moved = together.fill(tank.getFluid(), IFluidHandler.FluidAction.EXECUTE);
                // Another coolant stays where it is until there is room for it.
                tank.drain(moved, IFluidHandler.FluidAction.EXECUTE);
            }
            pool.add(together);
        }
        return pool;
    }

    /** Puts the fluids back, the lowest segment first. */
    private static void distribute(List<HbmFluidTank> pool, List<WatzBlockEntity> segments) {
        for (int i = 0; i < TANKS; i++) {
            FluidStack rest = pool.get(i).getFluid().copy();
            for (WatzBlockEntity segment : segments.reversed()) {
                rest.shrink(segment.tanks.get(i).fill(rest, IFluidHandler.FluidAction.EXECUTE));
            }
        }
    }

    private void react(boolean running, HbmFluidTank mudTank) {
        double flux = 0.0D;
        double given = 0.0D;
        if (running) {
            for (ItemStack stack : items) {
                WatzFuel fuel = WatzFuel.of(stack);
                flux += fuel == null ? 0.0D : fuel.passiveFlux();
            }
            double around = flux + reactionFlux;
            double addedHeat = 0.0D;
            for (int slot = 0; slot < SLOT_COUNT; slot++) {
                ItemStack stack = items.get(slot);
                WatzFuel fuel = WatzFuel.of(stack);
                if (fuel == null) {
                    continue;
                }
                double burned = fuel.reactionAt(around, heat);
                double absorbed = fuel.absorptionAt(around);
                given += burned;
                addedHeat += fuel.heatPerFlux() * burned + absorbed;
                WatzFuel.use(stack, burned + absorbed);
                int mudMade = (int) Math.round(fuel.mudPerFlux() * burned) + (int) Math.round(fuel.mudPerFlux() * absorbed);
                if (mudMade > 0) {
                    mudTank.fill(new FluidStack(HbmFluids.MUD_FLUID.source().get(), mudMade), IFluidHandler.FluidAction.EXECUTE);
                }
                if (fuel.isUsedUp(stack)) {
                    items.set(slot, new ItemStack(fuel.depleted()));
                }
            }
            heat = (int) Math.min(Integer.MAX_VALUE / 2, heat + addedHeat);
        }
        passiveFlux = flux;
        reactionFlux = given;
    }

    private void exchangePellets(WatzBlockEntity above) {
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack lower = items.get(slot);
            ItemStack upper = above.items.get(slot);
            boolean falls = lower.isEmpty() && !upper.isEmpty();
            boolean rises = WatzFuel.of(lower) != null && !upper.isEmpty() && WatzFuel.of(upper) == null;
            if (falls || rises) {
                items.set(slot, upper);
                above.items.set(slot, lower);
            }
        }
    }

    /** The mud has nowhere to go: all segments break apart, and it runs out. */
    private void burst(ServerLevel serverLevel, List<WatzBlockEntity> segments) {
        Vec3 top = Vec3.upFromBottomCenterOf(worldPosition, 2.0D);
        for (BlockPos pos : BlockPos.betweenClosed(worldPosition.offset(-3, 3, -3), worldPosition.offset(3, 5, 3))) {
            serverLevel.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
        for (WatzBlockEntity segment : segments) {
            segment.breakApart(serverLevel);
        }
        ChunkRadiation.increase(serverLevel, worldPosition.above(), MELTDOWN_RADIATION, Float.MAX_VALUE);
        serverLevel.playSound(null, top.x, top.y, top.z, HbmSoundEvents.BLOCK_RBMK_EXPLOSION, SoundSource.BLOCKS, 50.0F, 1.0F);
        serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, top.x, top.y, top.z, 8, 3.0D, 1.0D, 3.0D, 0.0D);
        serverLevel.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, top.x, top.y, top.z, 150, 3.0D, 3.0D, 3.0D, 0.05D);
        HbmAdvancements.awardNearby(serverLevel, new AABB(worldPosition).inflate(50.0D, 10.0D, 50.0D), "progress_watz_boom");
    }

    private void breakApart(ServerLevel serverLevel) {
        RandomSource random = serverLevel.random;
        clearContent();
        serverLevel.removeBlock(worldPosition, false);
        BlockState mudBlock = HbmFluids.MUD_FLUID.block().get().defaultBlockState();
        Map<Vec3i, Integer> heights = new TreeMap<>();
        WatzBlock.BLUEPRINT.pattern().blocks().forEach((offset, piece) -> {
            Vec3i column = offset.below(offset.getY());
            boolean casing = piece.get() == HbmBlocks.WATZ_CASING_TOOLED.get();
            int height = column.equals(Vec3i.ZERO) ? 0
                : heights.computeIfAbsent(column, key -> casing ? random.nextIntBetweenInclusive(2, 3) : random.nextIntBetweenInclusive(1, 3));
            BlockState left = casing ? HbmBlocks.WATZ_CASING.get().defaultBlockState() : piece.get().defaultBlockState();
            serverLevel.setBlockAndUpdate(worldPosition.offset(offset), offset.getY() < height ? left : mudBlock);
        });
        serverLevel.setBlockAndUpdate(worldPosition, mudBlock);
        Vec3 from = Vec3.upFromBottomCenterOf(worldPosition, WatzBlock.HEIGHT);
        for (int i = 0; i < SHRAPNEL_PER_SEGMENT; i++) {
            double speed = (random.nextDouble() * 0.5D + 0.5D) * (1.0D + 20.0D / (15 + random.nextInt(21))) + random.nextDouble() * 0.4D;
            VolcanicBombEntity.launchMud(serverLevel, from, new Vec3(random.nextGaussian() * 1.2D, speed, random.nextGaussian() * 1.2D));
        }
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    protected boolean canInsert(int slot) {
        return true;
    }

    @Override
    protected boolean canExtract(int slot) {
        return WatzFuel.of(items.get(slot)) == null;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return WatzFuel.of(stack) != null && (!locked || stack.is(lockedItems.get(slot).getItem()));
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.watzPowerplant");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new WatzMenu(containerId, inventory, this, menuData, extraData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < TANKS; i++) {
            tag.put("tank" + i, tanks.get(i).save(registries, new CompoundTag()));
        }
        tag.putInt("heat", heat);
        tag.putDouble("passive_flux", passiveFlux);
        tag.putDouble("reaction_flux", reactionFlux);
        tag.putBoolean("locked", locked);
        tag.put("locked_items", ContainerHelper.saveAllItems(new CompoundTag(), lockedItems, registries));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < TANKS; i++) {
            tanks.get(i).load(registries, tag.getCompound("tank" + i));
        }
        heat = tag.getInt("heat");
        passiveFlux = tag.getDouble("passive_flux");
        reactionFlux = tag.getDouble("reaction_flux");
        locked = tag.getBoolean("locked");
        lockedItems = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag.getCompound("locked_items"), lockedItems, registries);
    }
}
