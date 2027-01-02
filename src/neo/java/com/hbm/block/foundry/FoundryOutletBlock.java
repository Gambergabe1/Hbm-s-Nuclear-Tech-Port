package com.hbm.block.foundry;

import com.hbm.api.block.Toolable;
import com.hbm.blockentity.foundry.FoundryOutletBlockEntity;
import com.hbm.foundry.Metal;
import com.hbm.item.ScrapsItem;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Hangs at the end of a channel and lets the metal out, unless redstone closes it. */
public final class FoundryOutletBlock extends BaseEntityBlock implements Toolable {
    public static final MapCodec<FoundryOutletBlock> CODEC = simpleCodec(FoundryOutletBlock::new);
    /** Away from the channel. */
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty CLOSED = BooleanProperty.create("closed");
    public static final BooleanProperty FILTERED = BooleanProperty.create("filtered");
    private static final VoxelShape NORTH = box(5.0D, 0.0D, 10.0D, 11.0D, 8.0D, 16.0D);
    private static final VoxelShape SOUTH = box(5.0D, 0.0D, 0.0D, 11.0D, 8.0D, 6.0D);
    private static final VoxelShape WEST = box(10.0D, 0.0D, 5.0D, 16.0D, 8.0D, 11.0D);
    private static final VoxelShape EAST = box(0.0D, 0.0D, 5.0D, 6.0D, 8.0D, 11.0D);

    public FoundryOutletBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CLOSED, false).setValue(FILTERED, false));
    }

    @Override
    protected MapCodec<FoundryOutletBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CLOSED, FILTERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        return defaultBlockState()
            .setValue(FACING, face.getAxis().isHorizontal() ? face : context.getHorizontalDirection().getOpposite())
            .setValue(CLOSED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case EAST -> EAST;
            default -> NORTH;
        };
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FoundryOutletBlockEntity outlet) {
            outlet.updateRedstone();
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FoundryOutletBlockEntity outlet) {
            outlet.invertRedstone();
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        Metal scraps = ScrapsItem.contents(stack);
        if (scraps == null) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FoundryOutletBlockEntity outlet) {
            outlet.setFilter(scraps.material());
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The screwdriver removes the filter, the hand drill inverts it. */
    @Override
    public boolean onTool(Level level, BlockState state, BlockPos pos, Direction side, @Nullable Player player, Tool tool) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FoundryOutletBlockEntity outlet) {
            if (tool == Tool.SCREWDRIVER) {
                outlet.setFilter(null);
            } else {
                outlet.invertFilter();
            }
        }
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FoundryOutletBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (tickedLevel, pos, tickedState, blockEntity) -> {
            if (blockEntity instanceof FoundryOutletBlockEntity outlet) {
                outlet.tick();
            }
        };
    }
}
