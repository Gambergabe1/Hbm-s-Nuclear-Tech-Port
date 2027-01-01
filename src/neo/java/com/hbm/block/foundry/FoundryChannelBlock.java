package com.hbm.block.foundry;

import com.hbm.blockentity.foundry.FoundryChannelBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/** Leads molten metal to molds and outlets. */
public final class FoundryChannelBlock extends BaseEntityBlock {
    public static final MapCodec<FoundryChannelBlock> CODEC = simpleCodec(FoundryChannelBlock::new);
    private static final VoxelShape CENTER = box(5.0D, 0.0D, 5.0D, 11.0D, 8.0D, 11.0D);
    private static final Map<Direction, VoxelShape> ARMS = Map.of(
        Direction.NORTH, box(5.0D, 0.0D, 0.0D, 11.0D, 8.0D, 5.0D),
        Direction.SOUTH, box(5.0D, 0.0D, 11.0D, 11.0D, 8.0D, 16.0D),
        Direction.WEST, box(0.0D, 0.0D, 5.0D, 5.0D, 8.0D, 11.0D),
        Direction.EAST, box(11.0D, 0.0D, 5.0D, 16.0D, 8.0D, 11.0D)
    );

    private final Map<BlockState, VoxelShape> shapes;

    public FoundryChannelBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), false);
        }
        registerDefaultState(state);
        shapes = getShapeForEachState(FoundryChannelBlock::shape);
    }

    private static VoxelShape shape(BlockState state) {
        VoxelShape shape = CENTER;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (isConnected(state, direction)) {
                shape = Shapes.or(shape, ARMS.get(direction));
            }
        }
        return shape;
    }

    public static boolean isConnected(BlockState state, Direction direction) {
        return state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction));
    }

    @Override
    protected MapCodec<FoundryChannelBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PipeBlock.NORTH, PipeBlock.EAST, PipeBlock.SOUTH, PipeBlock.WEST);
    }

    private static boolean connectsTo(BlockState neighbor, Direction direction) {
        return neighbor.getBlock() instanceof FoundryChannelBlock
            || neighbor.getBlock() instanceof FoundryMoldBlock mold && !mold.isLarge()
            || neighbor.getBlock() instanceof FoundryOutletBlock && neighbor.getValue(FoundryOutletBlock.FACING) == direction;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            state = state.setValue(
                PipeBlock.PROPERTY_BY_DIRECTION.get(direction),
                connectsTo(context.getLevel().getBlockState(context.getClickedPos().relative(direction)), direction)
            );
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction.getAxis().isHorizontal()
            ? state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), connectsTo(neighborState, direction))
            : state;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes.get(state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.canPerformAction(ItemAbilities.SHOVEL_DIG) || !(level.getBlockEntity(pos) instanceof FoundryChannelBlockEntity channel) || channel.material() == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            player.getInventory().placeItemBackInInventory(channel.scrape());
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FoundryChannelBlockEntity channel) {
            popResource(level, pos, channel.scrape());
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FoundryChannelBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (tickedLevel, pos, tickedState, blockEntity) -> {
            if (blockEntity instanceof FoundryChannelBlockEntity channel) {
                channel.tick();
            }
        };
    }
}
