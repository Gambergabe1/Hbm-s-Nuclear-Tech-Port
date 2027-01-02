package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.entity.projectile.CarrierRocketEntity;
import com.hbm.entity.projectile.MissileEntity;
import com.hbm.menu.LaunchPadMenu;
import com.hbm.missile.Missile;
import com.hbm.missile.MissileTarget;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.satellite.Satellites;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class LaunchPadBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_MISSILE = 1;
    public static final int SLOT_TARGET = 2;
    public static final int SLOT_COUNT = 3;
    private static final int MAX_POWER = 100_000;
    private static final int LAUNCH_POWER = 75_000;
    /** How long it takes for the smoke to clear, in ticks. */
    private static final int CLEARING_TIME = 100;
    private static final double LAUNCH_HEIGHT = 1.5D;

    private int clearing;
    /** What players see standing on it. */
    private ItemStack shown = ItemStack.EMPTY;

    public LaunchPadBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.LAUNCH_PAD.get(), pos, state, SLOT_COUNT, MAX_POWER);
    }

    public ItemStack shownMissile() {
        return shown;
    }

    @Override
    public void serverTick() {
        chargeFromBatterySlot(SLOT_BATTERY);
        if (clearing > 0) {
            clearing--;
        }
        ItemStack visible = clearing > 0 ? ItemStack.EMPTY : items.get(SLOT_MISSILE);
        if (!ItemStack.isSameItem(visible, shown)) {
            shown = visible.copy();
            syncToClients();
        }
    }

    /** @return false if it is not ready */
    public boolean launch(ServerLevel level) {
        ItemStack stack = items.get(SLOT_MISSILE);
        if (isCarrier(stack)) {
            return launchCarrier(level, stack);
        }
        Missile missile = Missile.of(stack);
        MissileTarget target = items.get(SLOT_TARGET).get(HbmDataComponents.MISSILE_TARGET);
        if (missile == null || clearing > 0 || energyStorage.getEnergyStored() < LAUNCH_POWER || missile.needsTarget() && target == null) {
            return false;
        }
        int x = missile.needsTarget() ? target.x() : worldPosition.getX();
        int z = missile.needsTarget() ? target.z() : worldPosition.getZ();
        // Straight up would mean back down onto the launch pad.
        if (x == worldPosition.getX() && z == worldPosition.getZ()) {
            x++;
        }
        Vec3 from = Vec3.atBottomCenterOf(worldPosition).add(0.0D, LAUNCH_HEIGHT, 0.0D);
        MissileEntity.launch(level, from, stack, x, z);
        useUp(stack);
        level.playSound(null, worldPosition, HbmSoundEvents.WEAPON_MISSILE_TAKE_OFF, SoundSource.BLOCKS, 2.0F, 1.0F);
        return true;
    }

    /** It flies without a satellite as well. */
    private boolean launchCarrier(ServerLevel level, ItemStack rocket) {
        if (clearing > 0 || energyStorage.getEnergyStored() < LAUNCH_POWER) {
            return false;
        }
        ItemStack payload = Satellites.isPayload(items.get(SLOT_TARGET)) ? items.get(SLOT_TARGET).split(1) : ItemStack.EMPTY;
        CarrierRocketEntity.launch(level, Vec3.atBottomCenterOf(worldPosition).add(0.0D, LAUNCH_HEIGHT, 0.0D), payload);
        useUp(rocket);
        level.playSound(null, worldPosition, HbmSoundEvents.ENTITY_ROCKET_TAKEOFF, SoundSource.BLOCKS, 100.0F, 1.0F);
        return true;
    }

    private void useUp(ItemStack missile) {
        energyStorage.setEnergyStored(energyStorage.getEnergyStored() - LAUNCH_POWER);
        missile.shrink(1);
        clearing = CLEARING_TIME;
        setChanged();
    }

    public static boolean isCarrier(ItemStack stack) {
        return stack.is(HbmItems.MISSILE_CARRIER.get());
    }

    public static boolean isRocket(ItemStack stack) {
        return Missile.isStandard(stack) || isCarrier(stack);
    }

    /** A designator for missiles, or a satellite for the carrier rocket. */
    public static boolean isTargetOrPayload(ItemStack stack) {
        return isDesignator(stack) || Satellites.isPayload(stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_MISSILE -> isRocket(stack);
            case SLOT_TARGET -> isTargetOrPayload(stack);
            default -> false;
        };
    }

    public static boolean isDesignator(ItemStack stack) {
        return stack.has(HbmDataComponents.MISSILE_TARGET) || stack.getItem() instanceof com.hbm.item.DesignatorItem;
    }

    @Override
    protected boolean canInsert(int slot) {
        return true;
    }

    @Override
    protected boolean canExtract(int slot) {
        return false;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.launchPad");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new LaunchPadMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("shown", shown.saveOptional(registries));
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("clearing", clearing);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        clearing = tag.getInt("clearing");
        shown = ItemStack.parseOptional(registries, tag.getCompound("shown"));
    }
}
