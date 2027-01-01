package com.hbm.block.foundry;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.foundry.CrucibleBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** An open tub, which items can be thrown into. */
public final class CrucibleBlock extends AbstractMultiblockMachineBlock {
    public static final MapCodec<CrucibleBlock> CODEC = simpleCodec(CrucibleBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 1, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);
    /** All of it, relative to the block in the middle of the bottom. It looks the same from all sides. */
    private static final VoxelShape SHAPE = Shapes.or(
        Shapes.create(-1.0D, 0.0D, -1.0D, 2.0D, 0.5D, 2.0D),
        Shapes.create(-0.75D, 0.5D, -0.75D, 1.75D, 1.5D, -0.5D),
        Shapes.create(-0.75D, 0.5D, 1.5D, 1.75D, 1.5D, 1.75D),
        Shapes.create(-0.75D, 0.5D, -0.5D, -0.5D, 1.5D, 1.5D),
        Shapes.create(1.5D, 0.5D, -0.5D, 1.75D, 1.5D, 1.5D)
    );
    private static final Map<Vec3i, VoxelShape> PART_SHAPES = new HashMap<>();

    static {
        BlockPos.betweenClosedStream(-1, 0, -1, 1, 1, 1).map(BlockPos::immutable).forEach(offset -> PART_SHAPES.put(
            offset, Shapes.join(SHAPE.move(-offset.getX(), -offset.getY(), -offset.getZ()), Shapes.block(), BooleanOp.AND)));
    }

    public CrucibleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<CrucibleBlock> codec() {
        return CODEC;
    }

    @Override
    protected BoundingBox bounds() {
        return BOUNDS;
    }

    @Override
    protected IntegerProperty partProperty() {
        return PART;
    }

    @Override
    protected Vec3i anchor() {
        return new Vec3i(0, 0, BOUNDS.minZ());
    }

    @Override
    protected Direction facingForPlacement(BlockPlaceContext context) {
        return context.getHorizontalDirection().getOpposite();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return PART_SHAPES.get(new BlockPos(rotate(offsetOf(state), state.getValue(FACING))));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.canPerformAction(ItemAbilities.SHOVEL_DIG)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }
        if (!level.isClientSide && machineAt(level, state, pos) instanceof CrucibleBlockEntity crucible) {
            crucible.scrape().forEach(scraps -> player.getInventory().placeItemBackInInventory(scraps));
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CrucibleBlockEntity crucible) {
            crucible.scrape().forEach(scraps -> popResource(level, pos, scraps));
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new CrucibleBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (tickedLevel, pos, tickedState, blockEntity) -> {
            if (blockEntity instanceof CrucibleBlockEntity crucible) {
                crucible.tick();
            }
        };
    }
}
