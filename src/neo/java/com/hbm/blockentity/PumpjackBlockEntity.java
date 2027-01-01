package com.hbm.blockentity;

import com.hbm.machine.MachinePort;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public final class PumpjackBlockEntity extends AbstractOilDrillBlockEntity {
    private static final List<MachinePort> PORTS = List.of(
        new MachinePort(-2, 0, -2, Direction.NORTH),
        new MachinePort(-4, 0, -2, Direction.NORTH),
        new MachinePort(-2, 0, 2, Direction.SOUTH),
        new MachinePort(-4, 0, 2, Direction.SOUTH)
    );
    private static final float TURN_PER_TICK = 5.0F;

    private float rotation;
    private float previousRotation;

    public PumpjackBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_PUMPJACK.get(), pos, blockState, 200_000, 200, 25, 650, 110);
    }

    @Override
    protected List<MachinePort> ports() {
        return PORTS;
    }

    /** The angle of the crank in degrees, for the renderer. */
    public float getRotation(float partialTick) {
        return Mth.lerp(partialTick, previousRotation, rotation);
    }

    @Override
    public void clientTick() {
        if (rotation >= 360.0F) {
            rotation -= 360.0F;
        }
        previousRotation = rotation;
        if (isWorking()) {
            rotation += TURN_PER_TICK;
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.hbm.machine_pumpjack");
    }
}
