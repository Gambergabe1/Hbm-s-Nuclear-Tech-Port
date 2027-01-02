package com.hbm.blockentity;

import com.hbm.block.SirenBlock;
import com.hbm.client.sound.SirenSound;
import com.hbm.item.SirenTrackItem;
import com.hbm.menu.SirenMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.siren.SirenTrack;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class SirenBlockEntity extends AbstractMachineBlockEntity {
    public static final int SLOT_COUNT = 1;

    /** What the client plays at the moment. */
    @Nullable
    private SirenTrack playing;

    public SirenBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.MACHINE_SIREN.get(), pos, state, SLOT_COUNT);
    }

    /** @return what should be heard, null for silence */
    @Nullable
    public SirenTrack sounding() {
        return !isRemoved() && getBlockState().getValue(SirenBlock.POWERED) ? SirenTrackItem.getTrack(items.getFirst()) : null;
    }

    public void clientTick() {
        SirenTrack track = sounding();
        if (track != playing) {
            playing = track;
            if (track != null) {
                SirenSound.play(this, track);
            }
        }
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        update();
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = super.removeItem(slot, amount);
        update();
        return removed;
    }

    private void update() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.getItem() instanceof SirenTrackItem;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.siren");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new SirenMenu(containerId, inventory, this);
    }
}
