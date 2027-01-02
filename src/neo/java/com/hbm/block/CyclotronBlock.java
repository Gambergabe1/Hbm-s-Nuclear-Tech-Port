package com.hbm.block;

import com.hbm.blockentity.CyclotronBlockEntity;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;

public final class CyclotronBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<CyclotronBlock> CODEC = simpleCodec(CyclotronBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-2, 0, -2, 2, 2, 2);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public CyclotronBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<CyclotronBlock> codec() {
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

    /** Two on each side, left and right of the middle. */
    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getY() == 0 && Math.abs(offset.getX() * offset.getZ()) == 2;
    }

    /** Some odd items fit into the holes around the machine. */
    @Override
    protected ItemInteractionResult useItemOn(
        ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult
    ) {
        if (!player.isShiftKeyDown() && machineAt(level, state, pos) instanceof CyclotronBlockEntity cyclotron && cyclotron.canPlug(stack)) {
            if (!level.isClientSide) {
                cyclotron.plug(stack);
                stack.consume(1, player);
                level.playSound(null, pos, HbmSoundEvents.ITEM_UPGRADE_PLUG, SoundSource.BLOCKS, 1.5F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new CyclotronBlockEntity(pos, state);
    }
}
