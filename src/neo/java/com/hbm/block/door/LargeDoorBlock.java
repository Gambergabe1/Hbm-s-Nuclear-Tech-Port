package com.hbm.block.door;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.block.PartCoordinates;
import com.hbm.blockentity.LargeDoorBlockEntity;
import com.hbm.bomb.Detonatable;
import com.hbm.door.LargeDoor;
import com.hbm.lock.BlockLock;
import com.hbm.registry.HbmBlockEntityTypes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** One block of a {@link LargeDoor}. It faces the way the player looked who placed it. */
public abstract class LargeDoorBlock extends AbstractMultiblockMachineBlock implements Detonatable {
    public static final MapCodec<LargeDoorBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        LargeDoor.CODEC.fieldOf("door").forGetter(LargeDoorBlock::door),
        propertiesCodec()
    ).apply(instance, LargeDoorBlock::create));
    /** Whether this block lets something through at the moment. */
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    private LargeDoorBlock(Properties properties) {
        super(properties.isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false));
        registerDefaultState(defaultBlockState().setValue(OPEN, false));
    }

    /** The constructor of a block asks for its properties already, which a field could not answer yet; a captured variable can. */
    public static LargeDoorBlock create(LargeDoor door, Properties properties) {
        return new LargeDoorBlock(properties) {
            @Override
            public LargeDoor door() {
                return door;
            }
        };
    }

    public abstract LargeDoor door();

    @Override
    protected MapCodec<LargeDoorBlock> codec() {
        return CODEC;
    }

    @Override
    protected BoundingBox bounds() {
        return door().bounds();
    }

    @Override
    protected boolean fills(Vec3i offset) {
        return door().fills(offset);
    }

    @Override
    protected IntegerProperty partProperty() {
        return door().part();
    }

    @Nullable
    @Override
    protected PartCoordinates coordinates() {
        return door().coordinates();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OPEN);
    }

    @Override
    protected Direction facingForPlacement(BlockPlaceContext context) {
        return context.getHorizontalDirection();
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new LargeDoorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, HbmBlockEntityTypes.LARGE_DOOR.get(), level.isClientSide ? LargeDoorBlockEntity::clientTick : LargeDoorBlockEntity::serverTick);
    }

    @Nullable
    public final LargeDoorBlockEntity doorAt(BlockGetter level, BlockState state, BlockPos pos) {
        return machineAt(level, state, pos) instanceof LargeDoorBlockEntity door ? door : null;
    }

    /** Lets something through or blocks the way, for every block that the door has got to. */
    public void update(Level level, BlockPos origin, BlockState originState, float progress, boolean closing) {
        BoundingBox box = bounds();
        Direction facing = originState.getValue(FACING);
        for (BlockPos offset : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            if (!fills(offset) || door().opensAt(offset.getX(), offset.getY(), offset.getZ()) == LargeDoor.NEVER) {
                continue;
            }
            BlockPos pos = origin.offset(rotate(offset, facing));
            BlockState state = level.getBlockState(pos);
            boolean passable = door().isPassable(offset, progress, closing);
            if (state.is(this) && state.getValue(OPEN) != passable && offsetOf(state).equals(offset)) {
                level.setBlock(pos, state.setValue(OPEN, passable), UPDATE_ALL);
            }
        }
    }

    /** Whether any of its blocks gets a redstone signal. */
    public boolean isPowered(Level level, BlockPos origin, BlockState originState) {
        BoundingBox box = bounds();
        return BlockPos.betweenClosedStream(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())
            .filter(this::fills)
            .anyMatch(offset -> level.hasNeighborSignal(origin.offset(rotate(offset, originState.getValue(FACING)))));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
        if (!level.isClientSide && neighbor != this && doorAt(level, state, pos) instanceof LargeDoorBlockEntity door) {
            door.checkPower();
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        LargeDoorBlockEntity door = doorAt(level, state, pos);
        if (door == null || player.isSecondaryUseActive() && door().skins() == 1) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            door.use(player, offsetOf(state), hit);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean detonate(ServerLevel level, BlockPos pos) {
        LargeDoorBlockEntity door = door().isDetonatable() ? doorAt(level, level.getBlockState(pos), pos) : null;
        return door != null && BlockLock.of(level, pos).isEmpty() && door.toggle();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        AABB box = door().shape(offsetOf(state), state.getValue(OPEN));
        if (box == null) {
            return Shapes.empty();
        }
        if (box == LargeDoor.FULL) {
            return Shapes.block();
        }
        return Shapes.create(switch (state.getValue(FACING)) {
            case EAST -> new AABB(1.0D - box.maxZ, box.minY, box.minX, 1.0D - box.minZ, box.maxY, box.maxX);
            case SOUTH -> new AABB(1.0D - box.maxX, box.minY, 1.0D - box.maxZ, 1.0D - box.minX, box.maxY, 1.0D - box.minZ);
            case WEST -> new AABB(box.minZ, box.minY, 1.0D - box.maxX, box.maxZ, box.maxY, 1.0D - box.minX);
            default -> box;
        });
    }

    @Override
    public boolean isLadder(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
        return door().isLadder() && state.getValue(OPEN);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return state.getValue(OPEN);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (door() == LargeDoor.SLIDING_BLAST_DOOR) {
            tooltip.add(Component.translatable("desc.varwin"));
        } else if (door().hasKeypad()) {
            tooltip.add(Component.translatable("desc.varkey"));
        }
    }
}
