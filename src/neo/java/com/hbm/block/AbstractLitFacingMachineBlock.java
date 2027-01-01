package com.hbm.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public abstract class AbstractLitFacingMachineBlock extends AbstractFacingMachineBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    protected AbstractLitFacingMachineBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    /** Flames, smoke or sparks in front of the machine, from {@code bottom} upwards. */
    protected static void addFrontParticles(BlockState state, Level level, BlockPos pos, RandomSource random, double bottom, ParticleOptions... particles) {
        Direction front = state.getValue(FACING);
        double side = random.nextDouble() * 0.6D - 0.3D;
        double x = pos.getX() + 0.5D + front.getStepX() * 0.52D + front.getStepZ() * side;
        double y = pos.getY() + bottom + random.nextDouble() * 0.375D;
        double z = pos.getZ() + 0.5D + front.getStepZ() * 0.52D + front.getStepX() * side;
        for (ParticleOptions particle : particles) {
            level.addParticle(particle, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }
}
