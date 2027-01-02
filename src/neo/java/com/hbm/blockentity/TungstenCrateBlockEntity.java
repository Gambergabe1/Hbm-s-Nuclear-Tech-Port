package com.hbm.blockentity;

import com.hbm.darkfusion.LaserReceiver;
import com.hbm.menu.CrateTungstenMenu;
import com.hbm.menu.LongData;
import com.hbm.recipe.SparkInfusionRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

/** A crate that does not melt in the beam of a dark fusion emitter. Its contents are smelted at once, or become something else entirely. */
public final class TungstenCrateBlockEntity extends AbstractStorageBlockEntity implements LaserReceiver {
    public static final int SLOT_COUNT = 27;
    private static final int TICKS_TO_COOL = 5;

    private int heatTimer;
    private long sparks;

    public TungstenCrateBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.CRATE_TUNGSTEN.get(), pos, blockState, SLOT_COUNT, "container.crateTungsten");
    }

    @Override
    public void receiveLaser(long sparks, Direction travel) {
        this.sparks = sparks;
        heatTimer = TICKS_TO_COOL;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack stack = getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack result = transform(stack);
            if (!result.isEmpty() && result.getCount() * stack.getCount() <= result.getMaxStackSize()) {
                setItem(slot, result.copyWithCount(result.getCount() * stack.getCount()));
            }
        }
    }

    /** What one item of the stack becomes, or nothing. */
    private ItemStack transform(ItemStack stack) {
        SingleRecipeInput input = new SingleRecipeInput(stack);
        SparkInfusionRecipe infusion = SparkInfusionRecipe.find(level, stack);
        if (infusion != null && infusion.happens(sparks, stack.getCount(), level.random)) {
            return infusion.result();
        }
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level)
            .map(recipe -> recipe.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    public void serverTick() {
        if (heatTimer == 0) {
            return;
        }
        if (--heatTimer == 0) {
            sparks = 0L;
        }
        ((ServerLevel) level).sendParticles(
            ParticleTypes.FLAME, worldPosition.getX() + 0.5D, worldPosition.getY() + 1.1D, worldPosition.getZ() + 0.5D, 1, 0.25D, 0.0D, 0.25D, 0.01D
        );
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CrateTungstenMenu(containerId, inventory, this, LongData.sending(() -> sparks));
    }
}
