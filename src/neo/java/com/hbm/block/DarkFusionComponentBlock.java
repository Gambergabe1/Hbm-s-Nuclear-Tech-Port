package com.hbm.block;

import com.hbm.blockentity.darkfusion.DarkFusionEmitterBlockEntity;
import com.hbm.blockentity.darkfusion.DarkFusionInjectorBlockEntity;
import com.hbm.blockentity.darkfusion.DarkFusionReceiverBlockEntity;
import com.hbm.blockentity.darkfusion.DarkFusionStabilizerBlockEntity;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

import org.jetbrains.annotations.Nullable;

/** The machines around a dark fusion core, which face it in any direction. */
public final class DarkFusionComponentBlock extends AbstractMachineBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final MapCodec<DarkFusionComponentBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        StringRepresentable.fromEnum(Kind::values).fieldOf("kind").forGetter(block -> block.kind),
        propertiesCodec()
    ).apply(instance, DarkFusionComponentBlock::new));

    public enum Kind implements StringRepresentable {
        EMITTER("emitter"),
        RECEIVER("receiver"),
        INJECTOR("injector"),
        STABILIZER("stabilizer");

        private final String name;

        Kind(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private final Kind kind;

    public DarkFusionComponentBlock(Kind kind, Properties properties) {
        super(properties, true);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<DarkFusionComponentBlock> codec() {
        return CODEC;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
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
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (kind) {
            case EMITTER -> new DarkFusionEmitterBlockEntity(pos, state);
            case RECEIVER -> new DarkFusionReceiverBlockEntity(pos, state);
            case INJECTOR -> new DarkFusionInjectorBlockEntity(pos, state);
            case STABILIZER -> new DarkFusionStabilizerBlockEntity(pos, state);
        };
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return machineTicker(level);
    }
}
