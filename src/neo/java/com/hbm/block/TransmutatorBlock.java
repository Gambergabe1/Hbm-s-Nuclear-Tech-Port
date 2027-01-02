package com.hbm.block;

import com.hbm.blockentity.TransmutatorBlockEntity;
import com.hbm.client.sound.MachineLoopSound;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class TransmutatorBlock extends AbstractMachineBlock {
    public static final MapCodec<TransmutatorBlock> CODEC = simpleCodec(TransmutatorBlock::new);

    public TransmutatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<TransmutatorBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TransmutatorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (clientLevel, pos, clientState, blockEntity) -> {
            if (blockEntity instanceof TransmutatorBlockEntity transmutator) {
                MachineLoopSound.update(transmutator, HbmSoundEvents.WEAPON_TAU_CHARGE_LOOP, transmutator.isActive());
            }
        } : machineTicker(level);
    }
}
