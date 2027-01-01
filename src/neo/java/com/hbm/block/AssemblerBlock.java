package com.hbm.block;

import com.hbm.blockentity.AssemblerBlockEntity;
import com.hbm.client.sound.MachineLoopSound;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

public final class AssemblerBlock extends AbstractMultiblockMachineBlock {
    public static final MapCodec<AssemblerBlock> CODEC = simpleCodec(AssemblerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -2, 2, 1, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public AssemblerBlock(Properties properties) {
        super(properties);
    }

    /** Cables connect to the two middle blocks on the front and back, at the bottom. */
    public boolean isPowerPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getY() == 0
            && (offset.getX() == 0 || offset.getX() == 1)
            && (offset.getZ() == BOUNDS.minZ() || offset.getZ() == BOUNDS.maxZ());
    }

    @Override
    protected MapCodec<AssemblerBlock> codec() {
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
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new AssemblerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return createTickerHelper(type, HbmBlockEntityTypes.MACHINE_ASSEMBLER.get(), (clientLevel, pos, clientState, assembler) ->
                MachineLoopSound.update(assembler, HbmSoundEvents.BLOCK_ASSEMBLEROPERATE, assembler.isActive()));
        }
        return createTickerHelper(type, HbmBlockEntityTypes.MACHINE_ASSEMBLER.get(), (serverLevel, pos, serverState, assembler) -> assembler.serverTick());
    }
}
