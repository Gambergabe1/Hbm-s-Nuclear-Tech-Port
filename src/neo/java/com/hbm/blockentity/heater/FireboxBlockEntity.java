package com.hbm.blockentity.heater;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.menu.heater.FireboxMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Burns solid fuel. Its door opens while someone looks inside. */
public class FireboxBlockEntity extends AbstractHeaterBlockEntity {
    public static final int SLOT_COUNT = 2;
    public static final int VALUE_BURN_TIME = FIRST_OWN_VALUE;
    public static final int VALUE_MAX_BURN_TIME = FIRST_OWN_VALUE + 1;
    public static final int VALUE_MAX_HEAT = FIRST_OWN_VALUE + 2;
    public static final int VALUES = FIRST_OWN_VALUE + 3;
    private static final int MAX_HEAT = 100_000;
    private static final int BASE_OUTPUT = 100;
    public static final float DOOR_OPEN = 135.0F;

    private int burnTime;
    private int maxBurnTime;
    private int users;
    private boolean opened;
    private float door;
    private float previousDoor;

    public FireboxBlockEntity(BlockPos pos, BlockState blockState) {
        this(HbmBlockEntityTypes.HEATER_FIREBOX.get(), pos, blockState);
    }

    protected FireboxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState, SLOT_COUNT);
    }

    protected int maxHeat() {
        return MAX_HEAT;
    }

    protected int baseOutput() {
        return BASE_OUTPUT;
    }

    /** Changes how long fuel lasts. */
    protected double timeFactor() {
        return 1.0D;
    }

    @Override
    protected void serverTick() {
        boolean burning = burnTime > 0;
        if (burning) {
            if (heat < maxHeat()) {
                burnTime--;
            }
            if (level.random.nextInt(15) == 0) {
                level.playSound(null, worldPosition, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 0.5F + level.random.nextFloat() * 0.5F);
            }
        } else {
            burning = refuel();
        }
        if (burning) {
            heat = Math.min(heat + output, maxHeat());
        } else {
            coolDown();
            output = 0;
        }
        setActive(burning);
    }

    private boolean refuel() {
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack fuel = items.get(slot);
            int time = (int) (HbmDataMaps.fireboxBurnTime(fuel) * timeFactor());
            if (time > 0) {
                burnTime = maxBurnTime = time;
                output = (int) (baseOutput() * HbmDataMaps.fireboxFuel(fuel).heat());
                ItemStack remainder = fuel.getCraftingRemainingItem();
                fuel.shrink(1);
                if (fuel.isEmpty()) {
                    items.set(slot, remainder);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public void clientTick() {
        previousDoor = door;
        float speed = door / 10.0F + 3.0F;
        door = Mth.clamp(door + (opened ? speed : -speed), 0.0F, DOOR_OPEN);
        if (isActive() && level.getGameTime() % 5 == 0) {
            Direction front = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
            level.addParticle(
                ParticleTypes.FLAME,
                worldPosition.getX() + 0.5D + front.getStepX() + level.random.nextDouble() * 0.5D - 0.25D,
                worldPosition.getY() + 0.25D + level.random.nextDouble() * 0.25D,
                worldPosition.getZ() + 0.5D + front.getStepZ() + level.random.nextDouble() * 0.5D - 0.25D,
                0.0D, 0.0D, 0.0D
            );
        }
    }

    /** How far the door is open, in degrees. */
    public final float doorAngle(float partialTick) {
        return Mth.lerp(partialTick, previousDoor, door);
    }

    @Override
    public void startOpen(Player player) {
        countUser(player, 1);
    }

    @Override
    public void stopOpen(Player player) {
        countUser(player, -1);
    }

    private void countUser(Player player, int change) {
        if (!player.isSpectator()) {
            users = Math.max(0, users + change);
            if (opened != users > 0) {
                opened = users > 0;
                syncToClients();
            }
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return HbmDataMaps.fireboxBurnTime(stack) > 0;
    }

    /** What is left of fuel. */
    @Override
    protected boolean canExtract(int slot) {
        return HbmDataMaps.fireboxBurnTime(items.get(slot)) <= 0;
    }

    @Override
    protected int menuValues() {
        return VALUES;
    }

    @Override
    protected int menuValue(int index) {
        return switch (index) {
            case VALUE_BURN_TIME -> burnTime;
            case VALUE_MAX_BURN_TIME -> maxBurnTime;
            case VALUE_MAX_HEAT -> maxHeat();
            default -> 0;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.heaterFirebox");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return FireboxMenu.firebox(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag) {
        tag.putBoolean("opened", opened);
    }

    @Override
    protected void saveHeaterData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("burn_time", burnTime);
        tag.putInt("max_burn_time", maxBurnTime);
        tag.putInt("output", output);
    }

    @Override
    protected void loadHeaterData(CompoundTag tag, HolderLookup.Provider registries) {
        burnTime = tag.getInt("burn_time");
        maxBurnTime = tag.getInt("max_burn_time");
        opened = tag.getBoolean("opened");
    }
}
