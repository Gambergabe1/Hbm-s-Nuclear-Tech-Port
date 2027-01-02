package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.item.RedcoilCapacitorItem;
import com.hbm.menu.TransmutatorMenu;
import com.hbm.recipe.ConversionRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

/** Needs the energy for the whole item at once, and a charge of its coil. */
public final class TransmutatorBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_INPUT = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int SLOT_COIL = 3;
    public static final int SLOT_COUNT = 4;
    public static final int MAX_POWER = 50_000_000;
    private static final int DURATION = 600;

    public TransmutatorBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_TRANSMUTATOR.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        maxProgress = DURATION;
    }

    public static boolean isCoil(ItemStack stack) {
        return stack.is(HbmItems.REDCOIL_CAPACITOR) || stack.is(HbmItems.EUPHEMIUM_CAPACITOR);
    }

    private static boolean isCharged(ItemStack coil) {
        return coil.is(HbmItems.EUPHEMIUM_CAPACITOR) || coil.is(HbmItems.REDCOIL_CAPACITOR) && RedcoilCapacitorItem.charges(coil) > 0;
    }

    @Override
    public void serverTick() {
        chargeFromBatterySlot(SLOT_BATTERY);
        ItemStack input = items.get(SLOT_INPUT);
        ConversionRecipe recipe = input.isEmpty() || !isCharged(items.get(SLOT_COIL)) ? null : level.getRecipeManager()
            .getRecipeFor(ConversionRecipe.Kind.TRANSMUTING.type(), new SingleRecipeInput(input), level)
            .map(RecipeHolder::value)
            .filter(found -> found.cost() <= energyStorage.getEnergyStored() && canMergeResultIntoSlot(SLOT_OUTPUT, found.result()))
            .orElse(null);
        setActive(recipe != null);
        if (recipe == null) {
            progress = 0;
            return;
        }
        if (++progress >= DURATION) {
            progress = 0;
            energyStorage.consumeEnergy(recipe.cost());
            mergeResultIntoSlot(SLOT_OUTPUT, recipe.result());
            input.shrink(1);
            ItemStack coil = items.get(SLOT_COIL);
            if (coil.isDamageableItem()) {
                coil.setDamageValue(coil.getDamageValue() + 1);
            }
            level.playSound(null, worldPosition, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.BLOCKS, 10_000.0F, 0.8F + level.random.nextFloat() * 0.2F);
        }
        setChanged();
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot != SLOT_OUTPUT;
    }

    /** An empty coil has to go back to the lightning. */
    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_OUTPUT || slot == SLOT_COIL && !isCharged(items.get(SLOT_COIL));
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_INPUT -> ConversionRecipe.isIngredient(level, ConversionRecipe.Kind.TRANSMUTING, stack);
            case SLOT_COIL -> isCoil(stack);
            default -> false;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machine_schrabidium_transmutator");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new TransmutatorMenu(containerId, inventory, this, menuData);
    }
}
