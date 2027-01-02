package com.hbm.blockentity;

import com.hbm.menu.TurretChipLinkerMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataComponents;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Adds the names on one turret chip to another and wipes chips. */
public final class TurretChipLinkerBlockEntity extends AbstractMachineBlockEntity {
    public static final int SLOT_TEMPLATE = 0;
    public static final int SLOT_COPY = 1;
    public static final int SLOT_WIPE = 2;
    public static final int SLOT_COUNT = 3;

    public TurretChipLinkerBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.MACHINE_TELELINKER.get(), pos, state, SLOT_COUNT);
    }

    public static boolean isChip(ItemStack stack) {
        return stack.has(HbmDataComponents.TURRET_WHITELIST);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        if (level == null || level.isClientSide) {
            return;
        }
        if (slot == SLOT_WIPE) {
            if (isChip(stack)) {
                stack.set(HbmDataComponents.TURRET_WHITELIST, List.of());
            }
        } else if (isChip(items.get(SLOT_TEMPLATE)) && isChip(items.get(SLOT_COPY))) {
            Set<String> names = new LinkedHashSet<>(items.get(SLOT_COPY).getOrDefault(HbmDataComponents.TURRET_WHITELIST, List.of()));
            names.addAll(items.get(SLOT_TEMPLATE).getOrDefault(HbmDataComponents.TURRET_WHITELIST, List.of()));
            items.get(SLOT_COPY).set(HbmDataComponents.TURRET_WHITELIST, List.copyOf(names));
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return isChip(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.teleLinker");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new TurretChipLinkerMenu(containerId, inventory, this);
    }
}
