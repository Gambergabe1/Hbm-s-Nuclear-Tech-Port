package com.hbm.blockentity.foundry;

import com.hbm.api.block.LookInfo;
import com.hbm.block.foundry.FoundryOutletBlock;
import com.hbm.foundry.FoundryMaterial;
import com.hbm.foundry.Metal;
import com.hbm.foundry.MetalAcceptor;
import com.hbm.foundry.MetalStorage;
import com.hbm.foundry.MetalStream;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Pours the metal of a channel into whatever is below. */
public final class FoundryOutletBlockEntity extends BlockEntity implements MetalAcceptor, LookInfo {
    private static final double RANGE = 3.75D;

    private final MetalStream stream = new MetalStream();
    @Nullable
    private Holder<FoundryMaterial> filter;
    /** Lets everything but the filtered material through. */
    private boolean filterInverted;
    /** Needs a redstone signal to open instead of closing with one. */
    private boolean redstoneInverted;

    public FoundryOutletBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.FOUNDRY_OUTLET.get(), pos, state);
    }

    public MetalStream stream() {
        return stream;
    }

    @Override
    public int accept(Metal metal, Direction side) {
        if (side != getBlockState().getValue(FoundryOutletBlock.FACING).getOpposite()
            || getBlockState().getValue(FoundryOutletBlock.CLOSED)
            || filter != null && filter.equals(metal.material()) == filterInverted) {
            return 0;
        }
        Target target = MetalAcceptor.below(level, Vec3.atBottomCenterOf(worldPosition).subtract(0.0D, 0.125D, 0.0D), RANGE);
        if (target == null) {
            return 0;
        }
        int taken = target.acceptor().accept(metal, Direction.UP);
        if (taken > 0) {
            stream.pour(metal.material().value(), target.streamLength(worldPosition.getY()));
        }
        return taken;
    }

    public void tick() {
        if (stream.tick()) {
            syncToClients();
        }
    }

    public void setFilter(@Nullable Holder<FoundryMaterial> material) {
        filter = material;
        if (material == null) {
            filterInverted = false;
        }
        update();
    }

    public void invertFilter() {
        filterInverted = !filterInverted;
        update();
    }

    public void invertRedstone() {
        redstoneInverted = !redstoneInverted;
        update();
    }

    public void updateRedstone() {
        if (getBlockState().getValue(FoundryOutletBlock.CLOSED) != isClosed()) {
            update();
        }
    }

    private boolean isClosed() {
        return level.hasNeighborSignal(worldPosition) != redstoneInverted;
    }

    /** Puts the state of the outlet into its block state, which shows it. */
    private void update() {
        setChanged();
        BlockState state = getBlockState()
            .setValue(FoundryOutletBlock.CLOSED, isClosed())
            .setValue(FoundryOutletBlock.FILTERED, filter != null);
        level.setBlock(worldPosition, state, Block.UPDATE_CLIENTS);
        syncToClients();
    }

    private void syncToClients() {
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public List<Component> getLookInfo() {
        List<Component> lines = new ArrayList<>();
        if (filter != null) {
            lines.add(Component.translatable("foundry.filter", filter.value().name()));
        }
        if (filterInverted) {
            lines.add(Component.translatable("foundry.invertFilter"));
        }
        if (redstoneInverted) {
            lines.add(Component.translatable("foundry.inverted"));
        }
        return lines;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        filter = MetalStorage.findMaterial(tag.getString("filter"), registries);
        filterInverted = tag.getBoolean("filter_inverted");
        redstoneInverted = tag.getBoolean("redstone_inverted");
        stream.load(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (filter != null) {
            tag.putString("filter", filter.getRegisteredName());
        }
        tag.putBoolean("filter_inverted", filterInverted);
        tag.putBoolean("redstone_inverted", redstoneInverted);
        stream.save(tag);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
