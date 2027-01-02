package com.hbm.collider;

import com.hbm.block.ColliderDiodeBlock;
import com.hbm.blockentity.collider.ColliderPlugBlockEntity;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/**
 * What flies through the channel of a particle accelerator, one block per tick. Around the channel there have to be coils,
 * which speed it up and use charge, and around those plating with power plugs. Three blocks without coils
 * and with a special wall are the analysis chamber.
 */
public final class AcceleratedParticle {
    /** Energy that a plug gives for one unit of charge. */
    private static final int ENERGY_PER_CHARGE = 10_000;
    private static final int ANALYSIS_LENGTH = 3;
    /** In the middle of the analysis chamber it can be seen, and a linear accelerator ends there. */
    private static final int ANALYSIS_CENTER = 2;
    private static final int REACH = 2;

    private final ItemStack first;
    private final ItemStack second;
    private BlockPos pos;
    private Direction direction;
    private long momentum;
    private long charge;
    private int analysis;
    /** At turns and diodes there may be openings in the coils and the plating. */
    private boolean nearOpening;

    public AcceleratedParticle(ItemStack first, ItemStack second, BlockPos pos, Direction direction) {
        this.first = first;
        this.second = second;
        this.pos = pos;
        this.direction = direction;
    }

    public ItemStack first() {
        return first;
    }

    public ItemStack second() {
        return second;
    }

    public BlockPos pos() {
        return pos;
    }

    public long momentum() {
        return momentum;
    }

    /** Whether everything is loaded that the next step looks at. */
    public boolean canMove(Level level) {
        return level.isAreaLoaded(pos, REACH + 1);
    }

    /**
     * Flies on by one block.
     *
     * @param linear whether it ends in the analysis chamber instead of going back to a core
     * @return the error that stopped it, {@link ColliderState#SUCCESS} if it has arrived,
     *         {@link ColliderState#ANALYSIS} if it can be seen now, and otherwise {@link ColliderState#PROGRESS}
     */
    public ColliderState move(Level level, boolean linear) {
        ColliderState error = steer(level);
        if (error != null) {
            return error;
        }
        pos = pos.relative(direction);
        BlockState state = level.getBlockState(pos);
        if (state.is(HbmBlocks.HADRON_CORE)) {
            return analysis == ANALYSIS_LENGTH ? ColliderState.SUCCESS : ColliderState.ERROR_NO_ANALYSIS;
        }
        boolean diode = state.is(HbmBlocks.HADRON_DIODE);
        if (!state.isAir() && !diode) {
            return ColliderState.ERROR_OBSTRUCTED_CHANNEL;
        }
        if (diode || coilStrength(level.getBlockState(pos.relative(direction))) > 0) {
            nearOpening = true;
        }
        boolean chamber = state.isAir() && isAnalysisChamber(level);
        error = chamber ? null : passSegment(level);
        nearOpening = false;
        if (error != null) {
            return error;
        }
        if (chamber) {
            analysis++;
            if (analysis > ANALYSIS_LENGTH) {
                return ColliderState.ERROR_ANALYSIS_TOO_LONG;
            }
        } else if (analysis > 0 && analysis < ANALYSIS_LENGTH) {
            return ColliderState.ERROR_ANALYSIS_TOO_SHORT;
        }
        if (charge <= 0L) {
            return ColliderState.ERROR_NO_CHARGE;
        }
        if (!chamber || analysis != ANALYSIS_CENTER) {
            return ColliderState.PROGRESS;
        }
        return linear ? ColliderState.SUCCESS : ColliderState.ANALYSIS;
    }

    /** Decides where to go next. Returns what is wrong, if anything. */
    @Nullable
    private ColliderState steer(Level level) {
        BlockState next = level.getBlockState(pos.relative(direction));
        if (next.is(HbmBlocks.HADRON_DIODE)) {
            nearOpening = true;
            return ColliderDiodeBlock.portAt(next, direction.getOpposite()) == ColliderDiodeBlock.Port.IN ? null : ColliderState.ERROR_DIODE_COLLISION;
        }
        BlockState here = level.getBlockState(pos);
        if (here.is(HbmBlocks.HADRON_DIODE)) {
            nearOpening = true;
            if (ColliderDiodeBlock.portAt(here, direction) == ColliderDiodeBlock.Port.OUT) {
                return null;
            }
            for (Direction side : Direction.allShuffled(level.random)) {
                if (side.getAxis() != direction.getAxis() && ColliderDiodeBlock.portAt(here, side) == ColliderDiodeBlock.Port.OUT) {
                    direction = side;
                    return null;
                }
            }
        }
        if (next.isAir() || next.is(HbmBlocks.HADRON_CORE)) {
            return null;
        }
        if (coilStrength(next) == 0) {
            return ColliderState.ERROR_OBSTRUCTED_CHANNEL;
        }
        Direction turn = null;
        for (Direction side : Direction.values()) {
            if (side.getAxis() != direction.getAxis() && level.isEmptyBlock(pos.relative(side))) {
                if (turn != null) {
                    return ColliderState.ERROR_BRANCHING_TURN;
                }
                turn = side;
            }
        }
        if (turn == null) {
            return ColliderState.ERROR_OBSTRUCTED_CHANNEL;
        }
        direction = turn;
        nearOpening = true;
        return null;
    }

    /** Goes through the blocks around the particle, in the plane that it flies through. */
    private boolean forEachAround(SegmentVisitor visitor) {
        Direction.Axis axis = direction.getAxis();
        for (int a = -REACH; a <= REACH; a++) {
            for (int b = -REACH; b <= REACH; b++) {
                int distance = Math.abs(a) + Math.abs(b);
                if (distance == 0 || distance > REACH + 1) {
                    continue;
                }
                BlockPos around = switch (axis) {
                    case X -> pos.offset(0, a, b);
                    case Y -> pos.offset(a, 0, b);
                    case Z -> pos.offset(a, b, 0);
                };
                boolean inner = Math.abs(a) < REACH && Math.abs(b) < REACH;
                boolean mayBeOpen = nearOpening && (a == 0 || b == 0);
                if (!visitor.visit(around, inner, mayBeOpen)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isAnalysisChamber(Level level) {
        return forEachAround((around, inner, mayBeOpen) -> {
            BlockState state = level.getBlockState(around);
            return inner ? mayBeOpen || state.isAir() : state.is(HbmTags.COLLIDER_ANALYSIS);
        });
    }

    /** Takes power from the plugs and speed from the coils. Returns what is wrong with the segment, if anything. */
    @Nullable
    private ColliderState passSegment(Level level) {
        ColliderState[] error = new ColliderState[1];
        forEachAround((around, inner, mayBeOpen) -> {
            BlockState state = level.getBlockState(around);
            if (inner) {
                if (!mayBeOpen) {
                    int strength = coilStrength(state);
                    momentum += strength;
                    charge -= strength;
                    error[0] = strength > 0 ? null : ColliderState.ERROR_EXPECTED_COIL;
                }
            } else if (level.getBlockEntity(around) instanceof ColliderPlugBlockEntity plug) {
                charge += plug.takeCharges(ENERGY_PER_CHARGE);
            } else if (!mayBeOpen && !state.is(HbmTags.COLLIDER_PLATING) && !state.is(HbmTags.COLLIDER_ANALYSIS)) {
                error[0] = ColliderState.ERROR_MALFORMED_SEGMENT;
            }
            return error[0] == null;
        });
        return error[0];
    }

    private static int coilStrength(BlockState state) {
        Integer strength = state.getBlockHolder().getData(HbmDataMaps.COLLIDER_COILS);
        return strength == null ? 0 : strength;
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("first", first.saveOptional(registries));
        tag.put("second", second.saveOptional(registries));
        tag.putLong("pos", pos.asLong());
        tag.putInt("direction", direction.get3DDataValue());
        tag.putLong("momentum", momentum);
        tag.putLong("charge", charge);
        tag.putInt("analysis", analysis);
        return tag;
    }

    public static AcceleratedParticle load(HolderLookup.Provider registries, CompoundTag tag) {
        AcceleratedParticle particle = new AcceleratedParticle(
            ItemStack.parseOptional(registries, tag.getCompound("first")), ItemStack.parseOptional(registries, tag.getCompound("second")),
            BlockPos.of(tag.getLong("pos")), Direction.from3DDataValue(tag.getInt("direction"))
        );
        particle.momentum = tag.getLong("momentum");
        particle.charge = tag.getLong("charge");
        particle.analysis = tag.getInt("analysis");
        return particle;
    }

    @FunctionalInterface
    private interface SegmentVisitor {
        /** Returns whether to go on. */
        boolean visit(BlockPos around, boolean inner, boolean mayBeOpen);
    }
}
