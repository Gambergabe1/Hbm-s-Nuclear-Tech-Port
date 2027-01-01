package com.hbm.menu;

import com.hbm.blockentity.foundry.CrucibleBlockEntity;
import com.hbm.item.machine.CrucibleTemplateItem;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.recipe.FoundryRecipes;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public final class CrucibleMenu extends AbstractMachineMenu {
    /** What the screen reads the metals from. */
    @Nullable
    private final CrucibleBlockEntity crucible;

    public CrucibleMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, playerInventory, buffer.readBlockPos());
    }

    private CrucibleMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        this(containerId, playerInventory, new SimpleContainer(CrucibleBlockEntity.SLOT_COUNT), new SimpleContainerData(CrucibleBlockEntity.DATA_COUNT),
            playerInventory.player.level().getBlockEntity(pos) instanceof CrucibleBlockEntity found ? found : null);
    }

    public CrucibleMenu(int containerId, Inventory playerInventory, CrucibleBlockEntity crucible, ContainerData data) {
        this(containerId, playerInventory, crucible, data, crucible);
    }

    private CrucibleMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, @Nullable CrucibleBlockEntity crucible) {
        super(HbmMenuTypes.MACHINE_CRUCIBLE.get(), containerId, playerInventory, container, CrucibleBlockEntity.SLOT_COUNT, data, CrucibleBlockEntity.DATA_COUNT);
        this.crucible = crucible;
        Level level = playerInventory.player.level();
        addSlot(new SingleSlot(container, CrucibleBlockEntity.SLOT_TEMPLATE, 107, 81, stack -> stack.getItem() instanceof CrucibleTemplateItem));
        for (int i = 0; i < 9; i++) {
            // Clients do not know the template, so the server has the last word on what fits.
            int slot = i + 1;
            addSlot(new SingleSlot(container, slot, 107 + i % 3 * 18, 18 + i / 3 * 18,
                stack -> level.isClientSide ? !FoundryRecipes.smelt(level, stack).isEmpty() : container.canPlaceItem(slot, stack)));
        }
        addPlayerInventorySlots(8, 132);
        addDataSlots(data);
    }

    private static final class SingleSlot extends FilteredSlot {
        SingleSlot(Container container, int slot, int x, int y, Predicate<ItemStack> filter) {
            super(container, slot, x, y, filter);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    @Nullable
    public CrucibleBlockEntity getCrucible() {
        return crucible;
    }

    public int getProgress() {
        return getDataValue(0);
    }

    public int getHeat() {
        return getDataValue(1) & 0xFFFF | getDataValue(2) << 16;
    }

    @Override
    public boolean stillValid(Player player) {
        return isMachineStillValid(player, HbmBlocks.MACHINE_CRUCIBLE.get());
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        boolean moved = moveToSingleSlot(stack, CrucibleBlockEntity.SLOT_TEMPLATE);
        for (int slot = 1; slot < CrucibleBlockEntity.SLOT_COUNT && !stack.isEmpty(); slot++) {
            moved |= moveToSingleSlot(stack, slot);
        }
        return moved || moveWithinPlayerInventory(stack, index);
    }
}
