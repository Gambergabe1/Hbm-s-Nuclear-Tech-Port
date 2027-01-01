package com.hbm.menu.rbmk;

import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.blockentity.rbmk.RBMKControlRodBlockEntity;
import com.hbm.menu.AbstractMachineMenu;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Buttons 0-4 move the rod to 100-0% extraction, 5-9 select a colour group. */
public final class RBMKControlMenu extends AbstractMachineMenu {
    public static final int LEVELS = 5;

    @Nullable
    private final RBMKControlRodBlockEntity rod;

    public RBMKControlMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, null, new SimpleContainerData(RBMKControlRodBlockEntity.DATA_COUNT));
    }

    public RBMKControlMenu(int containerId, Inventory inventory, @Nullable RBMKControlRodBlockEntity rod, ContainerData data) {
        super(HbmMenuTypes.RBMK_CONTROL.get(), containerId, inventory, new SimpleContainer(0), 0, data, RBMKControlRodBlockEntity.DATA_COUNT);
        this.rod = rod;
        addPlayerInventorySlots(8, 104);
        addDataSlots(data);
    }

    public double getExtraction() {
        return getDataValue(0) / (double) RBMKControlRodBlockEntity.LEVEL_SCALE;
    }

    public int getColor() {
        return getDataValue(1);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (rod == null || id < 0 || id >= LEVELS + RBMKControlRodBlockEntity.COLORS) {
            return false;
        }
        if (id < LEVELS) {
            rod.setTarget(1.0D - id * 0.25D);
        } else {
            rod.toggleColor(id - LEVELS);
        }
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return rod == null || Container.stillValidBlockEntity(rod, player, RBMKColumnBlock.HEIGHT + 4.0F);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveWithinPlayerInventory(stack, index);
    }
}
