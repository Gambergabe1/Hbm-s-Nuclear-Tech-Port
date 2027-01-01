package com.hbm.block;

import com.hbm.radiation.ChunkRadiation;
import com.hbm.radiation.RadiationReadout;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Clicks according to the radiation of the chunk that it stands in. A comparator can read it. */
public final class GeigerCounterBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<GeigerCounterBlock> CODEC = simpleCodec(GeigerCounterBlock::new);
    private static final VoxelShape ALONG_X = box(2.0D, 0.0D, 1.0D, 14.0D, 9.0D, 15.0D);
    private static final VoxelShape ALONG_Z = box(1.0D, 0.0D, 2.0D, 15.0D, 9.0D, 14.0D);
    private static final int INTERVAL = 5;

    public GeigerCounterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<GeigerCounterBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? ALONG_X : ALONG_Z;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        SoundEvent sound = RadiationReadout.geigerSound(ChunkRadiation.at(level, pos), random);
        if (sound != null) {
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        level.updateNeighbourForOutputSignal(pos, this);
        level.scheduleTick(pos, this, INTERVAL);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return Math.min(15, Mth.ceil(ChunkRadiation.at(level, pos)));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            level.playSound(null, pos, HbmSoundEvents.ITEM_TECH_BOOP, SoundSource.BLOCKS, 1.0F, 1.0F);
            RadiationReadout.sendGeigerCounter(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
