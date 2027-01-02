package com.hbm.block.heater;

import com.mojang.serialization.MapCodec;

import com.hbm.api.block.Toolable;
import com.hbm.blockentity.heater.ElectricHeaterBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

/** Turns power into heat. */
public final class ElectricHeaterBlock extends AbstractHeaterBlock implements Toolable {
    public static final MapCodec<ElectricHeaterBlock> CODEC = simpleCodec(ElectricHeaterBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -2, 1, 0, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public ElectricHeaterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ElectricHeaterBlock> codec() {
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

    /** The plug in front. */
    @Override
    public boolean isPort(BlockState state) {
        return offsetOf(state).equals(anchor());
    }

    /** A screwdriver turns it up, a hand drill turns it down. */
    @Override
    public boolean onTool(Level level, BlockState state, BlockPos pos, Direction side, @Nullable Player player, Tool tool) {
        if (!level.isClientSide && heaterAt(level, state, pos) instanceof ElectricHeaterBlockEntity heater) {
            heater.turn(tool == Tool.SCREWDRIVER ? 1 : -1);
        }
        return true;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new ElectricHeaterBlockEntity(pos, state);
    }
}
