package com.hbm.block.foundry;

import com.hbm.api.block.Toolable;
import com.hbm.blockentity.foundry.FoundryMoldBlockEntity;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;
import org.jetbrains.annotations.Nullable;

/** Holds a mold for molten metal. The large one takes only large molds, the shallow one only small ones. */
public final class FoundryMoldBlock extends BaseEntityBlock implements Toolable {
    public static final MapCodec<FoundryMoldBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        propertiesCodec(),
        Codec.BOOL.fieldOf("large").forGetter(FoundryMoldBlock::isLarge)
    ).apply(instance, FoundryMoldBlock::new));
    private static final VoxelShape SMALL = basin(8.0D);
    private static final VoxelShape LARGE = basin(16.0D);

    private final boolean large;

    public FoundryMoldBlock(Properties properties, boolean large) {
        super(properties);
        this.large = large;
    }

    private static VoxelShape basin(double height) {
        return Shapes.join(box(0.0D, 0.0D, 0.0D, 16.0D, height, 16.0D), box(2.0D, 2.0D, 2.0D, 14.0D, height, 14.0D), BooleanOp.ONLY_FIRST);
    }

    public boolean isLarge() {
        return large;
    }

    @Override
    protected MapCodec<FoundryMoldBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return large ? LARGE : SMALL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof FoundryMoldBlockEntity basin) || basin.result().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.getInventory().placeItemBackInInventory(basin.takeResult());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof FoundryMoldBlockEntity basin) || !basin.result().isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (basin.fits(stack) && basin.material() == null) {
            if (!level.isClientSide) {
                ItemStack previous = basin.mold();
                basin.setMold(stack.consumeAndReturn(1, player));
                player.getInventory().placeItemBackInInventory(previous);
                level.playSound(null, pos, HbmSoundEvents.ITEM_UPGRADE_PLUG, SoundSource.BLOCKS, 1.5F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.canPerformAction(ItemAbilities.SHOVEL_DIG) && basin.material() != null) {
            if (!level.isClientSide) {
                player.getInventory().placeItemBackInInventory(basin.scrape());
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    /** Takes the mold out. */
    @Override
    public boolean onTool(Level level, BlockState state, BlockPos pos, Direction side, @Nullable Player player, Tool tool) {
        if (tool != Tool.SCREWDRIVER || !(level.getBlockEntity(pos) instanceof FoundryMoldBlockEntity basin) || basin.mold().isEmpty() || basin.material() != null) {
            return false;
        }
        if (!level.isClientSide) {
            ItemStack mold = basin.mold();
            basin.setMold(ItemStack.EMPTY);
            if (player == null) {
                popResource(level, pos, mold);
            } else {
                player.getInventory().placeItemBackInInventory(mold);
            }
        }
        return true;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FoundryMoldBlockEntity basin) {
            popResource(level, pos, basin.scrape());
            popResource(level, pos, basin.mold());
            popResource(level, pos, basin.result());
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof FoundryMoldBlockEntity basin && basin.isFull()) {
            level.addParticle(ParticleTypes.SMOKE,
                pos.getX() + 0.25D + random.nextDouble() * 0.5D, pos.getY() + (large ? 0.875D : 0.375D), pos.getZ() + 0.25D + random.nextDouble() * 0.5D,
                0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FoundryMoldBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (tickedLevel, pos, tickedState, blockEntity) -> {
            if (blockEntity instanceof FoundryMoldBlockEntity basin) {
                basin.tick();
            }
        };
    }
}
