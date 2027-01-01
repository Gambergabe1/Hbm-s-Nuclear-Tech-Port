package com.hbm.blockentity;

import com.hbm.item.RTGPelletItem;
import com.hbm.menu.BoilerMenu;
import com.hbm.recipe.BoilingRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/** Heated by two pellets. */
public final class RTGBoilerBlockEntity extends AbstractBoilerBlockEntity {
    public static final int SLOT_SECOND_PELLET = SLOT_COUNT;
    public static final int RTG_SLOT_COUNT = SLOT_COUNT + 1;
    public static final int TANK_CAPACITY = 16_000;
    public static final int MAX_HEAT = 100_000;
    private static final int MAX_PELLET_HEAT = 6_000;
    private static final int HEAT_FACTOR = 5;
    private static final int COOLING_WITHOUT_PELLETS = 100;

    public RTGBoilerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_BOILER_RTG.get(), pos, blockState, RTG_SLOT_COUNT, 0, TANK_CAPACITY, MAX_HEAT, 40, 45);
    }

    /** The menu's progress is the heat of the pellets. */
    @Override
    protected int burn(@Nullable BoilingRecipe recipe) {
        List<ItemStack> pellets = Arrays.asList(items.get(SLOT_HEATING), items.get(SLOT_SECOND_PELLET));
        progress = Math.min(RTGPelletItem.tickAll(pellets), MAX_PELLET_HEAT);
        items.set(SLOT_HEATING, pellets.get(0));
        items.set(SLOT_SECOND_PELLET, pellets.get(1));
        return progress > 0 ? progress * HEAT_FACTOR : -COOLING_WITHOUT_PELLETS;
    }

    @Override
    protected boolean isHeating() {
        return progress > 0;
    }

    @Override
    protected boolean canHeatWith(ItemStack stack) {
        return stack.getItem() instanceof RTGPelletItem;
    }

    @Override
    protected boolean isHeatingSlot(int slot) {
        return slot == SLOT_HEATING || slot == SLOT_SECOND_PELLET;
    }

    @Override
    protected BoilerMenu.Kind menuKind() {
        return BoilerMenu.Kind.RTG;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineRTGBoiler");
    }
}
