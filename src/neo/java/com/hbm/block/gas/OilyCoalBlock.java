package com.hbm.block.gas;

import com.hbm.registry.HbmBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/** Coal soaked with oil. Metal tools strike sparks, and a burning vein burns to its end. */
public final class OilyCoalBlock extends Block {
    private static final int SPARK_CHANCE = 10;

    public OilyCoalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos neighbourPos, boolean movedByPiston) {
        if (level.isClientSide) {
            return;
        }
        for (Direction side : Direction.values()) {
            BlockPos other = pos.relative(side);
            if (level.isLoaded(other) && burns(level.getBlockState(other))) {
                level.scheduleTick(pos, this, 2 + level.random.nextInt(20));
                return;
            }
        }
    }

    private static boolean burns(BlockState state) {
        return state.is(HbmBlocks.ORE_COAL_OIL_BURNING.get()) || state.getBlock() instanceof BaseFireBlock || state.is(BlockTags.FIRE) || state.getFluidState().is(FluidTags.LAVA);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlockAndUpdate(pos, HbmBlocks.ORE_COAL_OIL_BURNING.get().defaultBlockState());
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        ItemStack tool = player.getMainHandItem();
        boolean sparks = tool.getItem() instanceof DiggerItem digger && digger.getTier() != Tiers.WOOD;
        boolean destroyed = super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
        if (destroyed && !level.isClientSide && sparks && !player.isCreative() && level.random.nextInt(SPARK_CHANCE) == 0) {
            level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
        }
        return destroyed;
    }

    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
    }
}
