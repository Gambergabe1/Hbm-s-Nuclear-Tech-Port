package com.hbm.block.heater;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.heater.AbstractHeaterBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

/** A machine that heats the one on top of it. It is placed with its front to the player. */
public abstract class AbstractHeaterBlock extends AbstractMultiblockMachineBlock {
    protected static final BoundingBox FLAT = new BoundingBox(-1, 0, -1, 1, 0, 1);
    protected static final IntegerProperty FLAT_PART = createPartProperty(FLAT);

    protected AbstractHeaterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BoundingBox bounds() {
        return FLAT;
    }

    @Override
    protected IntegerProperty partProperty() {
        return FLAT_PART;
    }

    @Override
    protected Vec3i anchor() {
        return new Vec3i(0, 0, bounds().minZ());
    }

    @Override
    protected final Direction facingForPlacement(BlockPlaceContext context) {
        return context.getHorizontalDirection().getOpposite();
    }

    /** Whether cables and pipes connect to this block of the machine. */
    public boolean isPort(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (tickedLevel, pos, tickedState, blockEntity) -> {
            if (blockEntity instanceof AbstractHeaterBlockEntity heater) {
                if (tickedLevel.isClientSide) {
                    heater.clientTick();
                } else {
                    heater.tick();
                }
            }
        };
    }

    @Nullable
    protected final AbstractHeaterBlockEntity heaterAt(Level level, BlockState state, BlockPos pos) {
        return machineAt(level, state, pos) instanceof AbstractHeaterBlockEntity heater ? heater : null;
    }
}
