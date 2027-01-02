package com.hbm.blockentity;

import com.hbm.api.block.HeatSource;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.machine.MachinePort;
import com.hbm.menu.CombinationOvenMenu;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.recipe.CombinationRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.ArrayList;
import java.util.List;

/** Chars coal and wood with the heat of the heater below it and catches what comes out of them. */
public final class CombinationOvenBlockEntity extends AbstractPoweredMachineBlockEntity {
    /** There is no battery. */
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int SLOT_CONTAINER = 2;
    public static final int SLOT_FILLED = 3;
    public static final int SLOT_COUNT = 4;
    public static final int CAPACITY = 24_000;
    public static final int MAX_HEAT = 100_000;
    /** The heat that one item takes. */
    public static final int HEAT_PER_ITEM = 20_000;
    /** The menu shows the heat in steps of this size, as its values are small. */
    public static final int HEAT_STEP = 10;

    private static final double DIFFUSION = 0.25D;
    private static final int PUMP_INTERVAL = 20;
    private static final int SOUND_INTERVAL = 10;
    private static final float BURN_TIME = 5.0F;
    private static final List<MachinePort> PORTS = ports();

    private final HbmFluidTank tank = new HbmFluidTank(CAPACITY).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(tank);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(), tanks);
    private int heat;

    public CombinationOvenBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.FURNACE_COMBINATION.get(), pos, blockState, SLOT_COUNT, 0);
        maxProgress = HEAT_PER_ITEM;
    }

    private static List<MachinePort> ports() {
        List<MachinePort> ports = new ArrayList<>();
        for (int y = 0; y <= 1; y++) {
            for (int i = -1; i <= 1; i++) {
                ports.add(new MachinePort(i, y, -2, Direction.NORTH));
                ports.add(new MachinePort(i, y, 2, Direction.SOUTH));
                ports.add(new MachinePort(-2, y, i, Direction.WEST));
                ports.add(new MachinePort(2, y, i, Direction.EAST));
            }
        }
        return List.copyOf(ports);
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
        return heat / HEAT_STEP;
    }

    @Override
    public void serverTick() {
        int previous = heat;
        heat = HeatSource.pull(level, worldPosition, heat, MAX_HEAT, DIFFUSION);
        CombinationRecipe recipe = CombinationRecipe.find(level, items.get(SLOT_INPUT));
        boolean runs = recipe != null && canRun(recipe);
        int burned = runs ? heat / 100 : 0;
        if (!runs) {
            progress = 0;
        } else if (burned > 0) {
            heat -= burned;
            progress += burned;
            if (progress >= HEAT_PER_ITEM) {
                progress -= HEAT_PER_ITEM;
                run(recipe);
            }
            burnEntities();
        }
        setActive(burned > 0);
        boolean changed = heat != previous || burned > 0;
        changed |= fillContainerSlot(SLOT_CONTAINER, SLOT_FILLED, tank);
        if (changed) {
            setChanged();
        }
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            MachinePort.pushFluid(level, worldPosition, getBlockState().getValue(AbstractMultiblockMachineBlock.FACING), PORTS, tank);
        }
    }

    private boolean canRun(CombinationRecipe recipe) {
        return recipe.result().map(result -> canMergeResultIntoSlot(SLOT_OUTPUT, result)).orElse(true)
            && recipe.byproduct().map(byproduct -> tank.fill(byproduct, IFluidHandler.FluidAction.SIMULATE) == byproduct.getAmount()).orElse(true);
    }

    private void run(CombinationRecipe recipe) {
        items.get(SLOT_INPUT).shrink(1);
        recipe.result().ifPresent(result -> mergeResultIntoSlot(SLOT_OUTPUT, result));
        recipe.byproduct().ifPresent(byproduct -> tank.fill(byproduct.copy(), IFluidHandler.FluidAction.EXECUTE));
    }

    /** The flames burn whatever is above the oven. */
    private void burnEntities() {
        AABB flames = new AABB(worldPosition).inflate(0.5D, 0.0D, 0.5D).setMinY(worldPosition.getY() + 2).setMaxY(worldPosition.getY() + 4);
        level.getEntitiesOfClass(Entity.class, flames).forEach(entity -> entity.igniteForSeconds(BURN_TIME));
        if (level.getGameTime() % SOUND_INTERVAL == 0) {
            level.playSound(
                null, worldPosition.getX() + 0.5D, worldPosition.getY() + 1.0D, worldPosition.getZ() + 0.5D,
                HbmSoundEvents.WEAPON_FLAMETHROWER_SHOOT, SoundSource.BLOCKS, 0.25F, 0.5F
            );
        }
    }

    @Override
    public void clientTick() {
        if (!isActive()) {
            return;
        }
        double x = worldPosition.getX() + 0.5D;
        double y = worldPosition.getY() + 2.0D;
        double z = worldPosition.getZ() + 0.5D;
        level.addParticle(
            ParticleTypes.FLAME, x + spread(0.4D), y, z + spread(0.4D),
            spread(0.01D), 0.05D + level.random.nextDouble() * 0.1D, spread(0.01D)
        );
        if (level.random.nextInt(15) == 0) {
            level.addParticle(ParticleTypes.LAVA, x + spread(0.5D), y, z + spread(0.5D), 0.0D, 0.0D, 0.0D);
        }
    }

    private double spread(double range) {
        return level.random.triangle(0.0D, range);
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot == SLOT_INPUT || slot == SLOT_CONTAINER;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_OUTPUT || slot == SLOT_FILLED;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_INPUT -> CombinationRecipe.find(level, stack) != null;
            case SLOT_CONTAINER -> FluidContainerSlot.hasFluidHandler(stack);
            default -> false;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.furnaceCombination");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CombinationOvenMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("heat", heat);
        tag.put("tank", tank.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        heat = tag.getInt("heat");
        tank.load(registries, tag.getCompound("tank"));
    }
}
