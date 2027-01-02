package com.hbm.block.rbmk;

import com.hbm.api.block.Toolable;
import com.hbm.blockentity.rbmk.AbstractRBMKBlockEntity;
import com.hbm.blockentity.rbmk.RBMKBoilerBlockEntity;
import com.hbm.blockentity.rbmk.RBMKColumnType;
import com.hbm.blockentity.rbmk.RBMKControlRodBlockEntity;
import com.hbm.blockentity.rbmk.RBMKFuelRodBlockEntity;
import com.hbm.blockentity.rbmk.RBMKOutgasserBlockEntity;
import com.hbm.blockentity.rbmk.RBMKPassiveBlockEntity;
import com.hbm.registry.HbmRBMKItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** A reactor column: four blocks tall, with its block entity in the lowest one. */
public class RBMKColumnBlock extends BaseEntityBlock implements Toolable {
    public static final int HEIGHT = 4;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, HEIGHT - 1);
    public static final EnumProperty<RBMKLid> LID = EnumProperty.create("lid", RBMKLid.class);

    private static final MapCodec<RBMKColumnBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        propertiesCodec(),
        Codec.STRING.xmap(RBMKColumnType::valueOf, RBMKColumnType::name).fieldOf("column_type").forGetter(RBMKColumnBlock::columnType),
        Codec.BOOL.fieldOf("moderated").forGetter(RBMKColumnBlock::isModerated)
    ).apply(instance, RBMKColumnBlock::new));
    private static final VoxelShape FULL = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 16.0D, 16.0D);
    private static final VoxelShape WITH_LID = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 20.0D, 16.0D);

    /** Set while a column is taken apart by a meltdown, so that it leaves debris instead of its items. */
    private static boolean meltingDown;

    private final RBMKColumnType columnType;
    private final boolean moderated;

    public RBMKColumnBlock(Properties properties, RBMKColumnType columnType, boolean moderated) {
        super(properties);
        this.columnType = columnType;
        this.moderated = moderated;
        registerDefaultState(stateDefinition.any().setValue(PART, 0).setValue(LID, RBMKLid.NONE));
    }

    /** A screwdriver takes the lid off. */
    @Override
    public boolean onTool(Level level, BlockState state, BlockPos pos, Direction side, @Nullable Player player, Tool tool) {
        if (tool != Tool.SCREWDRIVER || state.getValue(LID) == RBMKLid.NONE) {
            return false;
        }
        if (!level.isClientSide) {
            popResource(level, basePos(state, pos).above(HEIGHT), lidItem(state.getValue(LID)));
            setLid(level, state, pos, RBMKLid.NONE);
        }
        return true;
    }

    public RBMKColumnType columnType() {
        return columnType;
    }

    public boolean isModerated() {
        return moderated;
    }

    /** Control rods carry their drive on top, so they always count as covered. */
    public boolean takesLid() {
        return columnType != RBMKColumnType.CONTROL;
    }

    public boolean hasLid(BlockState state) {
        return !takesLid() || state.getValue(LID) != RBMKLid.NONE;
    }

    public static BlockPos basePos(BlockState state, BlockPos pos) {
        return pos.below(state.getValue(PART));
    }

    @Nullable
    public static AbstractRBMKBlockEntity column(BlockGetter level, BlockState state, BlockPos pos) {
        return state.getBlock() instanceof RBMKColumnBlock
            && level.getBlockEntity(basePos(state, pos)) instanceof AbstractRBMKBlockEntity rbmk ? rbmk : null;
    }

    public static void setLid(Level level, BlockState state, BlockPos pos, RBMKLid lid) {
        BlockPos base = basePos(state, pos);
        for (int part = 0; part < HEIGHT; part++) {
            BlockState current = level.getBlockState(base.above(part));
            if (current.is(state.getBlock())) {
                level.setBlock(base.above(part), current.setValue(LID, lid), Block.UPDATE_ALL);
            }
        }
    }

    public static ItemStack lidItem(RBMKLid lid) {
        return switch (lid) {
            case NONE -> ItemStack.EMPTY;
            case CONCRETE -> HbmRBMKItems.RBMK_LID.toStack();
            case GLASS -> HbmRBMKItems.RBMK_LID_GLASS.toStack();
        };
    }

    /** Runs {@code action} without the removed columns dropping their lids. */
    public static void withoutLidDrops(Runnable action) {
        meltingDown = true;
        try {
            action.run();
        } finally {
            meltingDown = false;
        }
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, LID);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() + HEIGHT > level.getMaxBuildHeight()) {
            return null;
        }
        for (int part = 1; part < HEIGHT; part++) {
            if (!level.getBlockState(pos.above(part)).canBeReplaced(context)) {
                return null;
            }
        }
        return defaultBlockState();
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        placeUpperParts(level, pos, state);
    }

    public static void placeUpperParts(Level level, BlockPos base, BlockState state) {
        for (int part = 1; part < HEIGHT; part++) {
            level.setBlock(base.above(part), state.setValue(PART, part), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.is(newState.getBlock())) {
            return;
        }

        int part = state.getValue(PART);
        BlockPos base = basePos(state, pos);
        if (part == 0) {
            if (level.getBlockEntity(pos) instanceof Container container) {
                Containers.dropContents(level, pos, container);
            }
            if (!meltingDown && state.getValue(LID) != RBMKLid.NONE) {
                Containers.dropItemStack(level, pos.getX(), pos.getY() + HEIGHT, pos.getZ(), lidItem(state.getValue(LID)));
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);

        for (int other = 0; other < HEIGHT; other++) {
            BlockPos otherPos = base.above(other);
            BlockState otherState = level.getBlockState(otherPos);
            if (other != part && otherState.is(this) && otherState.getValue(PART) == other) {
                level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        BlockPos base = basePos(state, pos);
        if (player.isShiftKeyDown() || !(level.getBlockEntity(base) instanceof MenuProvider menuProvider)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.openMenu(menuProvider);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(PART) == HEIGHT - 1 && hasLid(state) ? WITH_LID : FULL;
    }

    /** The lid sticks out, but the column itself still hides its neighbours and blocks light. */
    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return FULL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (state.getValue(PART) != 0) {
            return null;
        }
        return switch (columnType) {
            case FUEL -> new RBMKFuelRodBlockEntity(pos, state);
            case CONTROL -> new RBMKControlRodBlockEntity(pos, state);
            case BOILER -> new RBMKBoilerBlockEntity(pos, state);
            case OUTGASSER -> new RBMKOutgasserBlockEntity(pos, state);
            case BLANK, MODERATOR, ABSORBER, REFLECTOR -> new RBMKPassiveBlockEntity(pos, state);
        };
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || state.getValue(PART) != 0) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof AbstractRBMKBlockEntity rbmk) {
                rbmk.serverTick();
            }
        };
    }
}
