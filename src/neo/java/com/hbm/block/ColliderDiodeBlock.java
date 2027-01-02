package com.hbm.block;

import com.hbm.api.block.Toolable;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** A junction in a particle accelerator. A screwdriver sets what each side does. */
public final class ColliderDiodeBlock extends Block implements Toolable {
    public static final MapCodec<ColliderDiodeBlock> CODEC = simpleCodec(ColliderDiodeBlock::new);

    public enum Port implements StringRepresentable {
        NONE, IN, OUT;

        private Port next() {
            return values()[(ordinal() + 1) % values().length];
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private static final Map<Direction, EnumProperty<Port>> PORTS = Arrays.stream(Direction.values())
        .collect(Collectors.toUnmodifiableMap(Function.identity(), side -> EnumProperty.create(side.getSerializedName(), Port.class)));

    public ColliderDiodeBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any();
        for (EnumProperty<Port> port : PORTS.values()) {
            state = state.setValue(port, Port.NONE);
        }
        registerDefaultState(state);
    }

    @Override
    protected MapCodec<ColliderDiodeBlock> codec() {
        return CODEC;
    }

    public static Port portAt(BlockState state, Direction side) {
        return state.getValue(PORTS.get(side));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        PORTS.values().forEach(builder::add);
    }

    @Override
    public boolean onTool(Level level, BlockState state, BlockPos pos, Direction side, @Nullable Player player, Tool tool) {
        if (tool != Tool.SCREWDRIVER) {
            return false;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(PORTS.get(side), portAt(state, side).next()), UPDATE_ALL);
        }
        return true;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState rotated = state;
        for (Direction side : Direction.values()) {
            rotated = rotated.setValue(PORTS.get(rotation.rotate(side)), portAt(state, side));
        }
        return rotated;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state;
        for (Direction side : Direction.values()) {
            mirrored = mirrored.setValue(PORTS.get(mirror.mirror(side)), portAt(state, side));
        }
        return mirrored;
    }
}
