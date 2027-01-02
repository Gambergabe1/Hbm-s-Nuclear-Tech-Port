package com.hbm.block;

import com.hbm.blockentity.FreeElectronLaserBlockEntity;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

public final class FreeElectronLaserBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<FreeElectronLaserBlock> CODEC = simpleCodec(FreeElectronLaserBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -2, 1, 2, 4);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public FreeElectronLaserBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<FreeElectronLaserBlock> codec() {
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

    @Override
    protected Vec3i anchor() {
        return new Vec3i(0, 0, -2);
    }

    /** The middle of the back; the beam comes out of the front. */
    @Override
    public boolean isPort(BlockState state) {
        return offsetOf(state).equals(new Vec3i(0, 1, 4));
    }

    @Nullable
    @Override
    protected SoundEvent operatingSound() {
        return HbmSoundEvents.BLOCK_FEL;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new FreeElectronLaserBlockEntity(pos, state);
    }
}
