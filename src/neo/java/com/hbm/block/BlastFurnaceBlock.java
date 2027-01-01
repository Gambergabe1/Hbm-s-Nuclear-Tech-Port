package com.hbm.block;

import com.hbm.blockentity.BlastFurnaceBlockEntity;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmBlocks;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Alloys two metals; runs three times as fast with a {@link BlastFurnaceExtensionBlock} on top. */
public final class BlastFurnaceBlock extends AbstractLitFacingMachineBlock {
    public static final MapCodec<BlastFurnaceBlock> CODEC = simpleCodec(BlastFurnaceBlock::new);
    public static final BooleanProperty EXTENDED = BooleanProperty.create("extended");

    public BlastFurnaceBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(EXTENDED, false));
    }

    @Override
    protected MapCodec<BlastFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(EXTENDED);
    }

    private static boolean isExtension(BlockState above) {
        return above.is(HbmBlocks.MACHINE_DIFURNACE_EXT.get());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context)
            .setValue(EXTENDED, isExtension(context.getLevel().getBlockState(context.getClickedPos().above())));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BlockState updated = super.updateShape(state, direction, neighbor, level, pos, neighborPos);
        return direction == Direction.UP ? updated.setValue(EXTENDED, isExtension(neighbor)) : updated;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double side = random.nextDouble() * 0.5D - 0.25D;
        double x = pos.getX() + 0.5D + facing.getStepX() * 0.52D + facing.getStepZ() * side;
        double y = pos.getY() + 0.2D + random.nextDouble() * 0.375D;
        double z = pos.getZ() + 0.5D + facing.getStepZ() * 0.52D + facing.getStepX() * side;
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
        level.addParticle(ParticleTypes.FLAME, x, y, z, 0.0D, 0.0D, 0.0D);

        double top = state.getValue(EXTENDED) ? 2.0D : 1.0D;
        level.addParticle(
            ParticleTypes.SMOKE,
            pos.getX() + 0.5D + random.nextDouble() * 0.375D - 0.1875D, pos.getY() + top, pos.getZ() + 0.5D + random.nextDouble() * 0.375D - 0.1875D,
            0.0D, 0.0D, 0.0D
        );
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlastFurnaceBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(
            type, HbmBlockEntityTypes.MACHINE_DIFURNACE.get(), (serverLevel, pos, serverState, furnace) -> furnace.serverTick()
        );
    }
}
