package com.hbm.block;

import com.hbm.blockentity.BlastFurnaceBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Chimney for the blast furnace; opens the furnace below when used. */
public final class BlastFurnaceExtensionBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
        box(0, 0, 0, 16, 4, 16), box(1, 4, 1, 15, 8, 15), box(3, 8, 3, 13, 12, 13), box(4, 12, 4, 12, 16, 12)
    );

    public BlastFurnaceExtensionBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos.below()) instanceof BlastFurnaceBlockEntity furnace)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.openMenu(furnace);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
