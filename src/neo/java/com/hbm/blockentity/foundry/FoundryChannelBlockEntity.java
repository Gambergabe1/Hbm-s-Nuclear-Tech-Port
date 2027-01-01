package com.hbm.blockentity.foundry;

import com.hbm.foundry.FoundryMaterial;
import com.hbm.foundry.FoundryUnits;
import com.hbm.foundry.Metal;
import com.hbm.foundry.MetalAcceptor;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Spreads molten metal to the channels next to it and into molds and outlets. */
public final class FoundryChannelBlockEntity extends AbstractMetalBlockEntity {
    private static final int CAPACITY = 2 * FoundryUnits.INGOT;
    private static final int INTERVAL = 5;

    private int delay = INTERVAL;
    /** Where the metal came from; it goes back there only if there is no other way. */
    @Nullable
    private Direction source;

    public FoundryChannelBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.FOUNDRY_CHANNEL.get(), pos, state);
    }

    @Override
    public int capacity() {
        return CAPACITY;
    }

    /** Takes only the metal that runs in the connected channels, as two kinds would block each other. */
    @Override
    public int accept(Metal metal, Direction side) {
        return side == Direction.UP && (metal.material().equals(material()) || !networkHoldsOther(metal.material())) ? fill(metal) : 0;
    }

    private boolean networkHoldsOther(Holder<FoundryMaterial> wanted) {
        Set<BlockPos> visited = new HashSet<>(Set.of(worldPosition));
        Deque<FoundryChannelBlockEntity> open = new ArrayDeque<>(List.of(this));
        while (!open.isEmpty()) {
            FoundryChannelBlockEntity channel = open.remove();
            if (channel.material() != null && !channel.material().equals(wanted)) {
                return true;
            }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                FoundryChannelBlockEntity next = channel.neighbor(direction);
                if (next != null && visited.add(next.worldPosition)) {
                    open.add(next);
                }
            }
        }
        return false;
    }

    @Nullable
    private FoundryChannelBlockEntity neighbor(Direction direction) {
        return level.getBlockEntity(worldPosition.relative(direction)) instanceof FoundryChannelBlockEntity channel ? channel : null;
    }

    public void tick() {
        if (material() == null) {
            delay = INTERVAL;
            source = null;
        } else if (--delay <= 0) {
            delay = INTERVAL;
            List<Direction> directions = Direction.Plane.HORIZONTAL.shuffledCopy(level.random);
            if (source != null) {
                directions.remove(source);
                directions.add(source);
            }
            if (!drainInto(directions)) {
                directions.forEach(this::balanceWith);
            }
        }
    }

    private boolean drainInto(List<Direction> directions) {
        for (Direction direction : directions) {
            MetalAcceptor acceptor = MetalAcceptor.at(level, worldPosition.relative(direction));
            if (acceptor != null && !(acceptor instanceof FoundryChannelBlockEntity)) {
                int taken = acceptor.accept(new Metal(material(), amount()), direction.getOpposite());
                if (taken > 0) {
                    setMetal(material(), amount() - taken);
                    return true;
                }
            }
        }
        return false;
    }

    private void balanceWith(Direction direction) {
        FoundryChannelBlockEntity other = neighbor(direction);
        Holder<FoundryMaterial> material = material();
        if (other == null || material == null || other.material() != null && !other.material().equals(material)) {
            return;
        }
        int own = amount();
        int others = other.amount();
        int moved;
        if (own == 1 || level.random.nextInt(5) == 0) {
            // Swapping now and then keeps small amounts moving, which would not even out otherwise.
            moved = own - others;
        } else {
            moved = Math.max(0, (own - others) / 2);
        }
        if (moved != 0) {
            other.source = direction.getOpposite();
            other.setMetal(material, others + moved);
            setMetal(material, own - moved);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        source = tag.contains("source") ? Direction.byName(tag.getString("source")) : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (source != null) {
            tag.putString("source", source.getSerializedName());
        }
    }
}
