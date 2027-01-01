package com.hbm.block;

import com.hbm.blockentity.BoilerBlockEntity;
import com.hbm.blockentity.ElectricBoilerBlockEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

public final class BoilerBlock extends AbstractLitFacingMachineBlock {
    public static final MapCodec<BoilerBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        propertiesCodec(),
        Codec.BOOL.fieldOf("electric").forGetter(block -> block.electric)
    ).apply(instance, BoilerBlock::new));

    private final boolean electric;

    public BoilerBlock(Properties properties, boolean electric) {
        super(properties);
        this.electric = electric;
    }

    @Override
    protected MapCodec<BoilerBlock> codec() {
        return CODEC;
    }

    /** Flames or sparks in front of the machine. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        if (electric) {
            addFrontParticles(state, level, pos, random, 0.25D, DustParticleOptions.REDSTONE);
            return;
        }
        addFrontParticles(state, level, pos, random, 0.0D, ParticleTypes.SMOKE, ParticleTypes.FLAME);
        if (random.nextInt(10) == 0) {
            level.playLocalSound(pos, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return electric ? new ElectricBoilerBlockEntity(pos, state) : new BoilerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return machineTicker(level);
    }
}
