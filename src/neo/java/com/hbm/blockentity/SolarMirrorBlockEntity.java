package com.hbm.blockentity;

import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class SolarMirrorBlockEntity extends BlockEntity {
    public static final double RANGE = 64.0D;
    /** In TU per tick at noon. */
    private static final int MAX_HEAT = 500;
    private static final int MAX_LIGHT = 15;

    /** The bottom middle block of a boiler. */
    @Nullable
    private BlockPos boiler;
    private boolean shining;

    public SolarMirrorBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.SOLAR_MIRROR.get(), pos, blockState);
    }

    /** The block that light goes to, or null if it just lies there. */
    @Nullable
    public BlockPos getTarget() {
        return boiler == null ? null : boiler.above();
    }

    /** Whether there is light to reflect; known to clients too. */
    public boolean isShining() {
        return shining;
    }

    /** Returns false if the boiler is too far away, or below the mirror. */
    public boolean aimAt(BlockPos boiler) {
        if (boiler.above().distSqr(worldPosition) >= RANGE * RANGE || boiler.getY() + 1 < worldPosition.getY()) {
            return false;
        }
        this.boiler = boiler.immutable();
        sync();
        return true;
    }

    public void serverTick() {
        int heat = (int) (MAX_HEAT * brightness(level));
        boolean found = heat > 0 && boiler != null && level.isLoaded(boiler) && level.canSeeSky(worldPosition.above())
            && level.getBlockEntity(boiler) instanceof SolarBoilerBlockEntity machine && shineOn(machine, heat);
        if (found != shining) {
            shining = found;
            sync();
        }
    }

    private static boolean shineOn(SolarBoilerBlockEntity machine, int heat) {
        machine.addSunlight(heat);
        return true;
    }

    /** How much the sun shines: 1 at noon if there is no rain, and 0 at night. */
    public static float brightness(Level level) {
        float angle = level.getSunAngle(1.0F);
        angle += ((angle < Mth.PI ? 0.0F : Mth.TWO_PI) - angle) * 0.2F;
        return Mth.clamp(Math.round((MAX_LIGHT - level.getSkyDarken()) * Mth.cos(angle)), 0, MAX_LIGHT) / (float) MAX_LIGHT;
    }

    private void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (boiler != null) {
            tag.put("boiler", NbtUtils.writeBlockPos(boiler));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        boiler = NbtUtils.readBlockPos(tag, "boiler").orElse(null);
        shining = tag.getBoolean("shining");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        tag.putBoolean("shining", shining);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
