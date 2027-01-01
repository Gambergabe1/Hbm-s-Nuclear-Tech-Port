package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.CentrifugeMenu;
import com.hbm.recipe.CentrifugeRecipe;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmRecipeSerializers;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class CentrifugeBlockEntity extends AbstractJobMachineBlockEntity {
    public static final int SLOT_INPUT = 1;
    public static final int OUTPUT_START = 2;
    public static final int OUTPUT_END = OUTPUT_START + CentrifugeRecipe.MAX_RESULTS;
    public static final int UPGRADE_START = OUTPUT_END;
    public static final int SLOT_COUNT = UPGRADE_START + 2;
    public static final int MAX_POWER = 1_000_000;
    public static final int DURATION = 200;

    private static final int BASE_CONSUMPTION = 200;
    private static final int MAX_SPEED = 6;
    private static final int MAX_LEVEL = 3;

    @Nullable
    private RecipeHolder<CentrifugeRecipe> recipe;

    public CentrifugeBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_CENTRIFUGE.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        maxProgress = DURATION;
    }

    @Override
    public void serverTick() {
        SingleRecipeInput input = new SingleRecipeInput(items.get(SLOT_INPUT));
        recipe = input.isEmpty() ? null : level.getRecipeManager()
            .getRecipeFor(HbmRecipeSerializers.CENTRIFUGING_TYPE.get(), input, level, recipe)
            .orElse(null);
        applyUpgrades();
        tickJob();
    }

    private void applyUpgrades() {
        List<ItemStack> upgrades = items.subList(UPGRADE_START, SLOT_COUNT);
        int speed = MachineUpgrades.SPEED.level(upgrades, MAX_SPEED);
        int overdrive = MachineUpgrades.OVERDRIVE.level(upgrades, MAX_LEVEL);
        progressPerTick = (1 + speed) * (1 + 2 * overdrive);
        consumption = (BASE_CONSUMPTION * (1 + speed) + 10_000 * overdrive) / (1 + MachineUpgrades.POWER.level(upgrades, MAX_LEVEL));
    }

    @Override
    protected boolean hasInputs() {
        return recipe != null;
    }

    @Override
    protected boolean hasOutputSpace() {
        List<ItemStack> results = recipe.value().results();
        for (int i = 0; i < results.size(); i++) {
            if (!canMergeResultIntoSlot(OUTPUT_START + i, results.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void finishJob() {
        List<ItemStack> results = recipe.value().results();
        for (int i = 0; i < results.size(); i++) {
            mergeResultIntoSlot(OUTPUT_START + i, results.get(i));
        }
        items.get(SLOT_INPUT).shrink(1);
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot < OUTPUT_START;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot >= OUTPUT_START && slot < OUTPUT_END;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == SLOT_BATTERY) {
            return HbmEnergyHelper.canDischargeIntoMachine(stack);
        }
        return slot == SLOT_INPUT || slot >= UPGRADE_START && MachineUpgrades.isUpgrade(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.centrifuge");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CentrifugeMenu(containerId, inventory, this, menuData);
    }
}
