package com.hbm.block.hazard;

import com.hbm.block.FluidBarrelBlock;
import com.hbm.block.TaintBlock;
import com.hbm.explosion.Freezing;
import com.hbm.registry.HbmBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/** A barrel that bursts when there is fire next to it or when an explosion hits it. */
public final class VolatileBarrelBlock extends Block {
    public enum Contents {
        FUEL {
            @Override
            void burst(ServerLevel level, BlockPos pos) {
                level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 2.5F, true, Level.ExplosionInteraction.TNT);
            }
        },
        OXYGEN {
            @Override
            void burst(ServerLevel level, BlockPos pos) {
                pop(level, pos);
                Freezing.freeze(level, pos, 7);
            }
        },
        TAINT {
            @Override
            void burst(ServerLevel level, BlockPos pos) {
                pop(level, pos);
                for (int i = 0; i < 100; i++) {
                    BlockPos target = pos.offset(level.random.nextInt(9) - 4, level.random.nextInt(9) - 4, level.random.nextInt(9) - 4);
                    BlockState taint = HbmBlocks.TAINT.get().defaultBlockState().setValue(TaintBlock.TAINTAGE, 4 + level.random.nextInt(3));
                    BlockState replaced = level.getBlockState(target);
                    if (replaced.canBeReplaced() && replaced.getFluidState().isEmpty() && taint.canSurvive(level, target)) {
                        level.setBlock(target, taint, UPDATE_CLIENTS);
                    }
                }
            }
        };

        abstract void burst(ServerLevel level, BlockPos pos);

        private static void pop(ServerLevel level, BlockPos pos) {
            level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 1.0F, Level.ExplosionInteraction.NONE);
        }
    }

    private final Contents contents;

    public VolatileBarrelBlock(Contents contents, Properties properties) {
        super(properties);
        this.contents = contents;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FluidBarrelBlock.SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        catchFire(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
        catchFire(level, pos);
    }

    private void catchFire(Level level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (level.getBlockState(pos.relative(side)).is(BlockTags.FIRE)) {
                level.scheduleTick(pos, this, 1);
                return;
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.removeBlock(pos, false);
        contents.burst(level, pos);
    }

    /** One after the other, because a stack of barrels would otherwise nest too many explosions. */
    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (level instanceof ServerLevel serverLevel) {
            BlockPos origin = pos.immutable();
            serverLevel.getServer().tell(new TickTask(serverLevel.getServer().getTickCount(), () -> contents.burst(serverLevel, origin)));
        }
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.block.static_barrel"));
    }
}
