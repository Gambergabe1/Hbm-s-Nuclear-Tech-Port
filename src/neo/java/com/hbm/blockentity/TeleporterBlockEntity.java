package com.hbm.blockentity;

import java.util.List;

import com.hbm.api.block.LookInfo;
import com.hbm.api.energy.HbmEnergyStorage;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.util.ShortNumber;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/** Without a destination, it takes its passengers apart and does not put them together again. */
public final class TeleporterBlockEntity extends BlockEntity implements LookInfo {
    public static final int CAPACITY = 1_000_000_000;
    public static final int CONSUMPTION = 100_000_000;
    /** Newly arrived entities get a moment before they leave again. */
    private static final int MIN_AGE = 10;
    private static final float DAMAGE = 10_000.0F;
    private static final int SYNC_INTERVAL = 10;

    private boolean changedSinceSync;
    private final HbmEnergyStorage energy = new HbmEnergyStorage(CAPACITY, CAPACITY, 0) {
        @Override
        protected void onEnergyChanged() {
            changedSinceSync = true;
            setChanged();
        }
    };
    @Nullable
    private BlockPos target;

    public TeleporterBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_TELEPORTER.get(), pos, blockState);
    }

    public HbmEnergyStorage getEnergyStorage() {
        return energy;
    }

    /** The block whose top it sends everything to. */
    public void setTarget(BlockPos target) {
        this.target = target.immutable();
        changedSinceSync = true;
        setChanged();
    }

    public void serverTick() {
        ServerLevel serverLevel = (ServerLevel) level;
        if (energy.getEnergyStored() >= CONSUMPTION) {
            AABB pad = new AABB(worldPosition).deflate(0.25D, 0.0D, 0.25D).expandTowards(0.0D, 1.0D, 0.0D);
            for (Entity entity : serverLevel.getEntitiesOfClass(Entity.class, pad, entity -> entity.tickCount >= MIN_AGE && entity.isAlive() && !entity.isSpectator() && !entity.isPassenger())) {
                if (energy.getEnergyStored() < CONSUMPTION) {
                    break;
                }
                if (teleport(serverLevel, entity)) {
                    energy.consumeEnergy(CONSUMPTION);
                }
            }
        }
        if (changedSinceSync && level.getGameTime() % SYNC_INTERVAL == 0) {
            changedSinceSync = false;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** Returns whether anything happened to the entity. */
    private boolean teleport(ServerLevel serverLevel, Entity entity) {
        if (target == null && !entity.hurt(serverLevel.damageSources().source(HbmDamageTypes.TELEPORTER), DAMAGE)) {
            return false;
        }
        serverLevel.playSound(null, worldPosition, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0F, 1.0F);
        serverLevel.sendParticles(ParticleTypes.PORTAL, worldPosition.getX() + 0.5D, worldPosition.getY() + 1.5D, worldPosition.getZ() + 0.5D, 32, 0.25D, 0.5D, 0.25D, 0.5D);
        if (target == null) {
            return true;
        }
        entity.teleportTo(serverLevel, target.getX() + 0.5D, target.getY() + 1.0D, target.getZ() + 0.5D, RelativeMovement.ROTATION, entity.getYRot(), entity.getXRot());
        serverLevel.playSound(null, target, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public List<Component> getLookInfo() {
        return List.of(
            Component.literal(ShortNumber.format(energy.getEnergyStored()) + "HE / " + ShortNumber.format(CAPACITY) + "HE"),
            target == null
                ? Component.translatable("hbm.teleporter.no_destination").withStyle(ChatFormatting.RED)
                : Component.translatable("hbm.teleporter.destination", target.getX(), target.getY(), target.getZ())
        );
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("power", energy.getEnergyStored());
        if (target != null) {
            tag.put("target", NbtUtils.writeBlockPos(target));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy.setEnergyStored(tag.getInt("power"));
        target = NbtUtils.readBlockPos(tag, "target").orElse(null);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
