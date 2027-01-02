package com.hbm.block;

import com.hbm.blockentity.TurretBlockEntity;
import com.hbm.turret.Turret;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A turret on a base of two by two blocks. Everything else about it is in its {@link Turret}. */
public final class TurretBlock extends AbstractPoweredMachineBlock {
    public static final MapCodec<TurretBlock> CODEC = simpleCodec(TurretBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(0, 0, -1, 1, 0, 0);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D);

    public TurretBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<TurretBlock> codec() {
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
    protected Direction facingForPlacement(BlockPlaceContext context) {
        return context.getHorizontalDirection();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        Turret turret = Turret.of(state);
        if (turret == null || turret.autonomous() || player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && machineAt(level, state, pos) instanceof TurretBlockEntity machine) {
            player.openMenu(machine, buffer -> buffer.writeVarInt(BuiltInRegistries.BLOCK.getId(this)));
            onMenuOpened(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new TurretBlockEntity(pos, state);
    }
}
