package com.hbm.block;

import com.hbm.blockentity.NuclearBombBlockEntity;
import com.hbm.bomb.Detonatable;
import com.hbm.bomb.NuclearBomb;
import com.hbm.config.BombConfig;
import com.mojang.serialization.MapCodec;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Goes off as soon as it gets a redstone signal or a detonator tells it to, provided that the parts that it needs are in place. */
public final class NuclearBombBlock extends AbstractStorageBlock implements Detonatable {
    private final NuclearBomb bomb;

    public NuclearBombBlock(NuclearBomb bomb, Properties properties) {
        super(properties);
        this.bomb = bomb;
    }

    public NuclearBomb bomb() {
        return bomb;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(properties -> new NuclearBombBlock(bomb, properties));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NuclearBombBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    /** Two of the bombs lie across the line of sight. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction direction = context.getHorizontalDirection();
        boolean across = bomb == NuclearBomb.FAT_MAN || bomb == NuclearBomb.FLEIJA;
        return defaultBlockState().setValue(FACING, across ? direction.getCounterClockWise() : direction.getOpposite());
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
        if (level instanceof ServerLevel serverLevel && level.hasNeighborSignal(pos)) {
            detonate(serverLevel, pos);
        }
    }

    @Override
    public boolean detonate(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof NuclearBombBlockEntity entity && entity.detonate(level);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int radius = bomb.maxRadius();
        tooltip.add(trait(bomb.traitKey(), bomb.traitColor()));
        tooltip.add(range(radius));
        switch (bomb.effect()) {
            case NUCLEAR -> {
                if (BombConfig.falloutEnabled()) {
                    tooltip.add(trait("trait.fallout", ChatFormatting.DARK_GREEN));
                    tooltip.add(range(Math.round(radius * 2.5F * BombConfig.falloutRange())));
                }
            }
            case CONVENTIONAL -> tooltip.add(Component.translatable("desc.chargeadds", radius / bomb.parts().size()).withStyle(ChatFormatting.YELLOW));
            case SOLINIUM -> {
                tooltip.add(Component.translatable("desc.nukesolinium1").withStyle(ChatFormatting.LIGHT_PURPLE));
                tooltip.add(Component.translatable("desc.nukesolinium2").withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            case SCHRABIDIUM -> {
            }
        }
    }

    public static Component trait(String key, ChatFormatting color) {
        return Component.literal("[").append(Component.translatable(key)).append("]").withStyle(color);
    }

    public static MutableComponent range(int radius) {
        return Component.literal(" ").append(Component.translatable("desc.radius", radius)).withStyle(ChatFormatting.YELLOW);
    }
}
