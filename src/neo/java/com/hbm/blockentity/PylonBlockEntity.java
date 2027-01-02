package com.hbm.blockentity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.block.LargePylonBlock;
import com.hbm.block.PowerPylon;
import com.hbm.block.SubstationBlock;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** The part of a power line that is connected to others by wires through the air. */
public final class PylonBlockEntity extends EnergyCableBlockEntity {
    private final Set<BlockPos> wires = new LinkedHashSet<>();

    public PylonBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.PYLON.get(), pos, blockState);
    }

    public enum Connection {
        CONNECTED,
        SAME_PYLON,
        DIFFERENT_WIRES,
        TOO_FAR
    }

    public PowerPylon pylon() {
        return (PowerPylon) getBlockState().getBlock();
    }

    public List<Vec3> mounts() {
        return pylon().mounts(getBlockState());
    }

    public int rangeTo(PylonBlockEntity other) {
        return Math.min(pylon().range(), other.pylon().range());
    }

    public double distanceTo(PylonBlockEntity other) {
        return center().distanceTo(other.center());
    }

    private Vec3 center() {
        List<Vec3> mounts = mounts();
        return Vec3.atLowerCornerOf(worldPosition).add(mounts.stream().reduce(Vec3.ZERO, Vec3::add).scale(1.0D / mounts.size()));
    }

    public Connection connect(PylonBlockEntity other) {
        if (other == this) {
            return Connection.SAME_PYLON;
        }
        if (mounts().size() != other.mounts().size()) {
            return Connection.DIFFERENT_WIRES;
        }
        if (distanceTo(other) > rangeTo(other)) {
            return Connection.TOO_FAR;
        }
        if (wires.add(other.worldPosition)) {
            sync();
        }
        if (other.wires.add(worldPosition)) {
            other.sync();
        }
        return Connection.CONNECTED;
    }

    /** Takes down the wires of a pylon that is about to disappear. */
    public static void disconnect(BlockState state, Level level, BlockPos pos, BlockState newState) {
        if (state.is(newState.getBlock()) || !(level.getBlockEntity(pos) instanceof PylonBlockEntity pylon)) {
            return;
        }
        for (PylonBlockEntity other : pylon.remoteMembers()) {
            other.wires.remove(pos);
            other.sync();
        }
        pylon.wires.clear();
    }

    private void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** The pylons at the other ends of its wires, as far as they are loaded and still know about it. */
    @Override
    public Collection<PylonBlockEntity> remoteMembers() {
        List<PylonBlockEntity> members = new ArrayList<>(wires.size());
        for (BlockPos pos : wires) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof PylonBlockEntity other && other.wires.contains(worldPosition)) {
                members.add(other);
            }
        }
        return members;
    }

    @Override
    protected Collection<Contact> contacts() {
        return switch (getBlockState().getBlock()) {
            case LargePylonBlock mast -> List.of();
            case SubstationBlock substation -> {
                Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
                List<Contact> contacts = new ArrayList<>(4);
                for (int x = -1; x <= 1; x += 2) {
                    contacts.add(new Contact(worldPosition.offset(AbstractMultiblockMachineBlock.rotate(new Vec3i(x, 0, -2), facing)), facing.getOpposite()));
                    contacts.add(new Contact(worldPosition.offset(AbstractMultiblockMachineBlock.rotate(new Vec3i(x, 0, 2), facing)), facing));
                }
                yield contacts;
            }
            default -> super.contacts();
        };
    }

    @Override
    protected boolean connectsTo(BlockPos part, Direction side) {
        BlockState state = level.getBlockState(part);
        return !(state.getBlock() instanceof LargePylonBlock) && (!(state.getBlock() instanceof SubstationBlock substation) || substation.isPort(state, side));
    }

    /** What a cable or a machine gets that touches the given block of a substation. */
    public IEnergyStorage getEnergyCapability(BlockPos part, Direction side) {
        return createEnergyCapability(part, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLongArray("wires", wires.stream().map(BlockPos::asLong).toList());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        wires.clear();
        for (long pos : tag.getLongArray("wires")) {
            wires.add(BlockPos.of(pos));
        }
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
