package com.hbm.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

/**
 * A machine that fills a box of blocks. Every block of it knows its place in the box; the one at the origin, where the
 * player clicked, holds the block entity.
 */
public abstract class AbstractMultiblockMachineBlock extends AbstractMachineBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    /**
     * Origin of the machine that is being taken down. Its first part removes all the others; if each of them did the same,
     * the largest machines would run out of stack. Only the server thread removes blocks with their side effects.
     */
    @Nullable
    private BlockPos removing;

    protected AbstractMultiblockMachineBlock(Properties properties) {
        super(properties.noOcclusion().pushReaction(PushReaction.BLOCK));
        registerDefaultState(withPart(stateDefinition.any().setValue(FACING, Direction.NORTH), Vec3i.ZERO));
    }

    /** The blocks the machine fills when it faces north, relative to the origin. */
    protected abstract BoundingBox bounds();

    /** Whether the machine fills this block of its box. */
    protected boolean fills(Vec3i offset) {
        return true;
    }

    /** The block that appears where the player clicks; large machines stretch away from there. */
    protected Vec3i anchor() {
        return Vec3i.ZERO;
    }

    /** Has to cover one value for each block in {@link #bounds()}. Not used if there are {@link #coordinates()}. */
    protected IntegerProperty partProperty() {
        throw new IllegalStateException(getClass().getSimpleName() + " has no part property");
    }

    /**
     * Machines of several hundred blocks tell them apart by three properties instead: every block state keeps a list of
     * all values of its properties, which would be very long otherwise.
     */
    @Nullable
    protected PartCoordinates coordinates() {
        return null;
    }

    protected static IntegerProperty createPartProperty(BoundingBox bounds) {
        return IntegerProperty.create("part", 0, bounds.getXSpan() * bounds.getYSpan() * bounds.getZSpan() - 1);
    }

    private int partAt(Vec3i offset) {
        BoundingBox box = bounds();
        return ((offset.getY() - box.minY()) * box.getZSpan() + offset.getZ() - box.minZ()) * box.getXSpan() + offset.getX() - box.minX();
    }

    private BlockState withPart(BlockState state, Vec3i offset) {
        PartCoordinates coordinates = coordinates();
        return coordinates != null ? coordinates.set(state, offset) : state.setValue(partProperty(), partAt(offset));
    }

    /** Where this block sits relative to the origin while the machine faces north. */
    protected final Vec3i offsetOf(BlockState state) {
        PartCoordinates coordinates = coordinates();
        if (coordinates != null) {
            return coordinates.get(state);
        }
        BoundingBox box = bounds();
        int part = state.getValue(partProperty());
        int layer = box.getXSpan() * box.getZSpan();
        return new Vec3i(
            part % box.getXSpan() + box.minX(),
            part / layer + box.minY(),
            part % layer / box.getXSpan() + box.minZ()
        );
    }

    /** Turns an offset from the north-facing layout to the given direction. */
    public static Vec3i rotate(Vec3i offset, Direction facing) {
        return switch (facing) {
            case EAST -> new Vec3i(-offset.getZ(), offset.getY(), offset.getX());
            case SOUTH -> new Vec3i(-offset.getX(), offset.getY(), -offset.getZ());
            case WEST -> new Vec3i(offset.getZ(), offset.getY(), -offset.getX());
            default -> offset;
        };
    }

    public final BlockPos originOf(BlockState state, BlockPos pos) {
        return pos.subtract(rotate(offsetOf(state), state.getValue(FACING)));
    }

    public final boolean isOrigin(BlockState state) {
        return offsetOf(state).equals(Vec3i.ZERO);
    }

    /** The machine's block entity, found from any of its blocks. */
    @Nullable
    public final BlockEntity machineAt(BlockGetter level, BlockState state, BlockPos pos) {
        return state.is(this) ? level.getBlockEntity(originOf(state, pos)) : null;
    }

    private Iterable<BlockPos> offsets() {
        BoundingBox box = bounds();
        return () -> BlockPos.betweenClosedStream(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())
            .map(BlockPos::immutable)
            .filter(this::fills)
            .iterator();
    }

    /** The space around the whole machine. */
    public final AABB boundsInWorld(BlockState state, BlockPos origin) {
        BoundingBox box = bounds();
        Direction facing = state.getValue(FACING);
        return AABB.encapsulatingFullBlocks(
            origin.offset(rotate(new Vec3i(box.minX(), box.minY(), box.minZ()), facing)),
            origin.offset(rotate(new Vec3i(box.maxX(), box.maxY(), box.maxZ()), facing))
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        PartCoordinates coordinates = coordinates();
        if (coordinates != null) {
            builder.add(FACING, coordinates.x(), coordinates.y(), coordinates.z());
        } else {
            builder.add(FACING, partProperty());
        }
    }

    protected Direction facingForPlacement(BlockPlaceContext context) {
        return context.getHorizontalDirection().getCounterClockWise();
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        Direction facing = facingForPlacement(context);
        BlockState state = withPart(defaultBlockState().setValue(FACING, facing), anchor());
        BlockPos origin = originOf(state, context.getClickedPos());
        CollisionContext collision = context.getPlayer() == null ? CollisionContext.empty() : CollisionContext.of(context.getPlayer());
        for (BlockPos offset : offsets()) {
            BlockPos pos = origin.offset(rotate(offset, facing));
            if (level.isOutsideBuildHeight(pos)
                || !level.getWorldBorder().isWithinBounds(pos)
                || !level.getBlockState(pos).canBeReplaced(context)
                || !level.isUnobstructed(state, pos, collision)) {
                return null;
            }
        }
        return state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        placeOtherParts(level, pos, state);
    }

    /** Puts a whole machine into the world, whatever is there. */
    public final void build(Level level, BlockPos origin, Direction facing) {
        BlockState state = withPart(defaultBlockState().setValue(FACING, facing), Vec3i.ZERO);
        level.setBlock(origin, state, UPDATE_ALL);
        placeOtherParts(level, origin, state);
    }

    /** Adds the rest of a machine that has one block in the world already. */
    public final void placeOtherParts(Level level, BlockPos placed, BlockState state) {
        BlockPos origin = originOf(state, placed);
        for (BlockPos offset : offsets()) {
            BlockPos pos = origin.offset(rotate(offset, state.getValue(FACING)));
            if (!pos.equals(placed)) {
                level.setBlock(pos, withPart(state, offset), UPDATE_ALL);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        super.onRemove(state, level, pos, newState, isMoving);
        if (state.is(newState.getBlock())) {
            return;
        }
        BlockPos origin = originOf(state, pos);
        if (origin.equals(removing)) {
            return;
        }
        BlockPos outer = removing;
        removing = origin;
        try {
            for (BlockPos offset : offsets()) {
                BlockPos otherPos = origin.offset(rotate(offset, state.getValue(FACING)));
                BlockState other = level.getBlockState(otherPos);
                if (other.is(this) && other.getValue(FACING) == state.getValue(FACING) && offsetOf(other).equals(offset)) {
                    level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), UPDATE_ALL);
                }
            }
        } finally {
            removing = outer;
        }
    }

    @Nullable
    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return machineAt(level, state, pos) instanceof MenuProvider provider ? provider : null;
    }

    /** The block entity renderer draws the whole machine. */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public final BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isOrigin(state) ? createMachine(pos, state) : null;
    }

    protected abstract BlockEntity createMachine(BlockPos pos, BlockState state);
}
