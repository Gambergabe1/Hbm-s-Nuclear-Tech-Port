package com.hbm.block;

import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.client.sound.MachineLoopSound;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A large machine that hums while it works. */
public abstract class AbstractPoweredMachineBlock extends AbstractMultiblockMachineBlock {
    protected AbstractPoweredMachineBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    protected SoundEvent operatingSound() {
        return null;
    }

    /** Whether cables and pipes connect to this block of the machine. */
    public boolean isPort(BlockState state) {
        return true;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return (clientLevel, pos, clientState, blockEntity) -> {
                if (blockEntity instanceof AbstractPoweredMachineBlockEntity machine) {
                    SoundEvent sound = operatingSound();
                    if (sound != null) {
                        MachineLoopSound.update(machine, sound, machine.isActive());
                    }
                    machine.clientTick();
                }
            };
        }
        return (serverLevel, pos, serverState, blockEntity) -> {
            if (blockEntity instanceof AbstractPoweredMachineBlockEntity machine) {
                machine.serverTick();
            }
        };
    }
}
