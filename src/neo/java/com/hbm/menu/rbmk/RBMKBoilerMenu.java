package com.hbm.menu.rbmk;

import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.blockentity.rbmk.RBMKBoilerBlockEntity;
import com.hbm.blockentity.rbmk.RBMKBoilerBlockEntity.SteamType;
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

/** Button 0 switches the steam compression. */
public final class RBMKBoilerMenu extends AbstractMachineMenu {
    @Nullable
    private final RBMKBoilerBlockEntity boiler;

    public RBMKBoilerMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, null, new SimpleContainerData(RBMKBoilerBlockEntity.DATA_COUNT));
    }

    public RBMKBoilerMenu(int containerId, Inventory inventory, @Nullable RBMKBoilerBlockEntity boiler, ContainerData data) {
        super(HbmMenuTypes.RBMK_BOILER.get(), containerId, inventory, new SimpleContainer(0), 0, data, RBMKBoilerBlockEntity.DATA_COUNT);
        this.boiler = boiler;
        addPlayerInventorySlots(8, 104);
        addDataSlots(data);
    }

    public int getFeed() {
        return joined(0);
    }

    public int getSteam() {
        return joined(2);
    }

    public SteamType getSteamType() {
        return SteamType.byIndex(getDataValue(4));
    }

    private int joined(int index) {
        return (getDataValue(index) & 0xFFFF) | (getDataValue(index + 1) & 0xFFFF) << 16;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (boiler == null || id != 0) {
            return false;
        }
        boiler.cycleSteamType();
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return boiler == null || Container.stillValidBlockEntity(boiler, player, RBMKColumnBlock.HEIGHT + 4.0F);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveWithinPlayerInventory(stack, index);
    }
}
