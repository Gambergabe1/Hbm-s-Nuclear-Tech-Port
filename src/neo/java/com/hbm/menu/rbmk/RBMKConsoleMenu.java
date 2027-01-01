package com.hbm.menu.rbmk;

import com.hbm.blockentity.rbmk.RBMKConsoleBlockEntity;
import com.hbm.registry.HbmMenuTypes;
import com.hbm.registry.HbmRBMKBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

/** Has no slots; it only marks that a player is using the console. */
public final class RBMKConsoleMenu extends AbstractContainerMenu {
    private final BlockPos pos;
    private final ContainerLevelAccess access;

    public RBMKConsoleMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readBlockPos());
    }

    public RBMKConsoleMenu(int containerId, Inventory inventory, BlockPos pos) {
        super(HbmMenuTypes.RBMK_CONSOLE.get(), containerId);
        this.pos = pos;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
    }

    public BlockPos getPos() {
        return pos;
    }

    public boolean controls(RBMKConsoleBlockEntity console) {
        return console.getBlockPos().equals(pos);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, HbmRBMKBlocks.RBMK_CONSOLE.get());
    }
}
