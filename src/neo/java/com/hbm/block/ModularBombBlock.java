package com.hbm.block;

import com.hbm.blockentity.ModularBombBlockEntity;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Does what it is filled with. */
public final class ModularBombBlock extends AbstractBombBlock {
    public static final MapCodec<ModularBombBlock> CODEC = simpleCodec(ModularBombBlock::new);

    public ModularBombBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<ModularBombBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ModularBombBlockEntity(pos, state);
    }

    @Override
    public boolean detonate(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ModularBombBlockEntity bomb && bomb.detonate(level);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(NuclearBombBlock.trait("trait.modularbomb", ChatFormatting.LIGHT_PURPLE));
    }
}
