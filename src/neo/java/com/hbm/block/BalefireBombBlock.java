package com.hbm.block;

import com.hbm.blockentity.BalefireBombBlockEntity;
import com.hbm.config.BombConfig;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A balefire egg with a clock. */
public final class BalefireBombBlock extends AbstractBombBlock {
    public static final MapCodec<BalefireBombBlock> CODEC = simpleCodec(BalefireBombBlock::new);

    public BalefireBombBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<BalefireBombBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BalefireBombBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (serverLevel, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof BalefireBombBlockEntity bomb) {
                bomb.serverTick((ServerLevel) serverLevel);
            }
        };
    }

    @Override
    public boolean detonate(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof BalefireBombBlockEntity bomb && bomb.detonate(level);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(NuclearBombBlock.trait("trait.balefirebomb", ChatFormatting.GREEN));
        tooltip.add(NuclearBombBlock.range(BombConfig.BALEFIRE_BOMB_RADIUS.get()));
    }
}
