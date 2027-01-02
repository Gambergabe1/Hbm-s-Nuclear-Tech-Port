package com.hbm.blockentity;

import com.hbm.menu.BreederMenu;
import com.hbm.recipe.ConversionRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/** Runs on hot fuel rods instead of power. The hotter the rod, the faster it breeds. */
public final class BreederBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_FUEL = 0;
    public static final int SLOT_INPUT = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int SLOT_COUNT = 3;
    public static final int DURATION = 1_000;
    /** Menu values: progress, heat, operations left. */
    public static final int BREEDER_DATA_COUNT = 3;

    private static final int FOREIGN_CHARGE = 2;
    private static final DustParticleOptions SPARK = new DustParticleOptions(new Vector3f(0.0F, 1.0F, 0.0F), 0.5F);

    private int heat;
    private int charge;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> heat;
                default -> charge;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return BREEDER_DATA_COUNT;
        }
    };

    public BreederBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_REACTOR.get(), pos, blockState, SLOT_COUNT, 0);
    }

    public int getHeat() {
        return heat;
    }

    /** A nuclear reactor next to it can keep it going without fuel. */
    public void heatUp(int newHeat) {
        if (charge <= FOREIGN_CHARGE) {
            charge = FOREIGN_CHARGE;
            if (heat != newHeat) {
                heat = newHeat;
                syncToClients();
            }
        }
    }

    @Override
    public void serverTick() {
        if (charge <= 0) {
            refuel();
        }
        ItemStack input = items.get(SLOT_INPUT);
        ConversionRecipe recipe = heat <= 0 || input.isEmpty() ? null : level.getRecipeManager()
            .getRecipeFor(ConversionRecipe.Kind.BREEDING.type(), new SingleRecipeInput(input), level)
            .map(RecipeHolder::value)
            .filter(found -> heat >= found.cost() && canMergeResultIntoSlot(SLOT_OUTPUT, found.result()))
            .orElse(null);
        setActive(recipe != null);
        if (recipe == null) {
            progress = 0;
            return;
        }
        progress += heat / recipe.cost();
        if (progress >= DURATION) {
            progress = 0;
            charge--;
            input.shrink(1);
            mergeResultIntoSlot(SLOT_OUTPUT, recipe.result());
        }
        setChanged();
    }

    /** Takes the next rod as soon as the last one is spent. */
    private void refuel() {
        int oldHeat = heat;
        heat = 0;
        ItemStack stack = items.get(SLOT_FUEL);
        HbmDataMaps.BreederFuel fuel = HbmDataMaps.breederFuel(stack);
        if (fuel != null) {
            ItemStack remainder = stack.getCraftingRemainingItem();
            heat = fuel.heat();
            charge = fuel.operations();
            stack.shrink(1);
            if (stack.isEmpty()) {
                items.set(SLOT_FUEL, remainder);
            } else if (!remainder.isEmpty()) {
                Block.popResource(level, worldPosition.above(3), remainder);
            }
            setChanged();
        }
        if (heat != oldHeat) {
            syncToClients();
        }
    }

    @Override
    public void clientTick() {
        if (heat > 0 && level.random.nextInt(4) == 0) {
            int sparks = 1 + level.random.nextInt(Mth.clamp(heat, 1, 5));
            for (int i = 0; i < sparks; i++) {
                level.addParticle(
                    SPARK,
                    worldPosition.getX() + 0.5D + level.random.nextGaussian() * 0.1D, worldPosition.getY() + 2.0D, worldPosition.getZ() + 0.5D + level.random.nextGaussian() * 0.1D,
                    level.random.nextGaussian() * 0.1D, 0.05D, level.random.nextGaussian() * 0.1D
                );
            }
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot != SLOT_OUTPUT;
    }

    /** Whatever is left of a spent rod can go out too. */
    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_OUTPUT || slot == SLOT_FUEL && HbmDataMaps.breederFuel(items.get(SLOT_FUEL)) == null;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_FUEL -> HbmDataMaps.breederFuel(stack) != null;
            case SLOT_INPUT -> ConversionRecipe.isIngredient(level, ConversionRecipe.Kind.BREEDING, stack);
            default -> false;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.reactor");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new BreederMenu(containerId, inventory, this, data);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("heat", heat);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("heat", heat);
        tag.putInt("charge", charge);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        heat = tag.getInt("heat");
        charge = tag.getInt("charge");
    }
}
