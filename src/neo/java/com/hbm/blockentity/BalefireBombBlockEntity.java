package com.hbm.blockentity;

import com.hbm.config.BombConfig;
import com.hbm.entity.effect.BalefireExplosionEntity;
import com.hbm.menu.BalefireBombMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class BalefireBombBlockEntity extends AbstractStorageBlockEntity {
    public static final int SLOT_EGG = 0;
    public static final int SLOT_BATTERY = 1;
    public static final int SLOT_COUNT = 2;
    public static final int MAX_SECONDS = 999;
    private static final int TICKS_PER_SECOND = 20;
    private static final int DEFAULT_TIMER = 18_000;
    private static final float VOLUME = 5.0F;

    private int timer = DEFAULT_TIMER;
    private boolean started;
    /** For the clock on the bomb, which only runs on power. */
    private boolean loaded;

    private final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            return index == 0 ? timer : started ? 1 : 0;
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return BalefireBombMenu.DATA_COUNT;
        }
    };

    public BalefireBombBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.NUKE_FSTBMB.get(), pos, state, SLOT_COUNT, "container.nukeFstbmb");
    }

    public int getTimer() {
        return timer;
    }

    public boolean isLoaded() {
        return loaded;
    }

    public static boolean isEgg(ItemStack stack) {
        return stack.is(HbmItems.EGG_BALEFIRE.get());
    }

    public static boolean isBattery(ItemStack stack) {
        return stack.is(HbmTags.BALEFIRE_BOMB_BATTERIES);
    }

    public static boolean isFullBattery(ItemStack stack) {
        IEnergyStorage energy = isBattery(stack) ? stack.getCapability(Capabilities.EnergyStorage.ITEM) : null;
        return energy != null && energy.getEnergyStored() >= energy.getMaxEnergyStored();
    }

    private boolean hasParts() {
        return isEgg(getItem(SLOT_EGG)) && isFullBattery(getItem(SLOT_BATTERY));
    }

    public void serverTick(ServerLevel level) {
        boolean complete = hasParts();
        boolean changed = complete != loaded;
        loaded = complete;
        if (started && !complete) {
            started = false;
            changed = true;
        }
        if (started) {
            timer--;
            if (timer % TICKS_PER_SECOND == 0) {
                level.playSound(null, worldPosition, HbmSoundEvents.WEAPON_FSTBMB_PING, SoundSource.BLOCKS, VOLUME, 1.0F);
                changed = true;
            }
            if (timer <= 0) {
                detonate(level);
                return;
            }
        }
        if (changed) {
            sync();
        }
    }

    public void start() {
        if (level != null && !started && hasParts()) {
            started = true;
            level.playSound(null, worldPosition, HbmSoundEvents.WEAPON_FSTBMB_START, SoundSource.BLOCKS, VOLUME, 1.0F);
            sync();
        }
    }

    public void setSeconds(int seconds) {
        timer = Math.clamp(seconds, 1, MAX_SECONDS) * TICKS_PER_SECOND;
        sync();
    }

    private void sync() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** @return false if the egg or the power is missing */
    public boolean detonate(ServerLevel level) {
        if (!hasParts()) {
            return false;
        }
        clearContent();
        level.removeBlock(worldPosition, false);
        BalefireExplosionEntity.detonate(level, Vec3.atCenterOf(worldPosition), BombConfig.BALEFIRE_BOMB_RADIUS.get());
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return getItem(slot).isEmpty() && (slot == SLOT_EGG ? isEgg(stack) : isBattery(stack));
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new BalefireBombMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("timer", timer);
        tag.putBoolean("started", started);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        timer = tag.contains("timer") ? tag.getInt("timer") : DEFAULT_TIMER;
        started = tag.getBoolean("started");
        loaded = tag.getBoolean("loaded");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("timer", timer);
        tag.putBoolean("started", started);
        tag.putBoolean("loaded", loaded);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
