package com.hbm.blockentity.foundry;

import com.hbm.foundry.FoundryMaterial;
import com.hbm.foundry.Metal;
import com.hbm.foundry.MetalAcceptor;
import com.hbm.foundry.MetalStorage;
import com.hbm.item.ScrapsItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Holds one kind of molten metal at a time. */
public abstract class AbstractMetalBlockEntity extends BlockEntity implements MetalAcceptor {
    @Nullable
    private Holder<FoundryMaterial> material;
    private int amount;

    protected AbstractMetalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract int capacity();

    /** What is inside, or null if it is empty. */
    @Nullable
    public final Holder<FoundryMaterial> material() {
        return material;
    }

    public final int amount() {
        return amount;
    }

    protected final void setMetal(@Nullable Holder<FoundryMaterial> newMaterial, int newAmount) {
        material = newAmount > 0 ? newMaterial : null;
        amount = material == null ? 0 : newAmount;
        syncToClients();
    }

    /** Adds as much as fits, unless there is something else inside. */
    protected final int fill(Metal metal) {
        if (material != null && !material.equals(metal.material())) {
            return 0;
        }
        int taken = Math.min(metal.amount(), capacity() - amount);
        if (taken <= 0) {
            return 0;
        }
        setMetal(metal.material(), amount + taken);
        return taken;
    }

    /** Empties the block; gives what was inside as scraps. */
    public ItemStack scrape() {
        if (material == null) {
            return ItemStack.EMPTY;
        }
        ItemStack scraps = ScrapsItem.create(material, amount);
        setMetal(null, 0);
        return scraps;
    }

    protected final void syncToClients() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        material = MetalStorage.findMaterial(tag.getString("material"), registries);
        amount = material == null ? 0 : tag.getInt("amount");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (material != null) {
            tag.putString("material", material.getRegisteredName());
            tag.putInt("amount", amount);
        }
    }

    @Override
    public final CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public final Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
