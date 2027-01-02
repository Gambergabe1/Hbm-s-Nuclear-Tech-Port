package com.hbm.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** A jungle temple brick with one of 16 pictures, which the item keeps. */
public final class GlyphBrickBlock extends Block {
    public static final MapCodec<GlyphBrickBlock> CODEC = simpleCodec(GlyphBrickBlock::new);
    public static final int GLYPHS = 16;
    public static final IntegerProperty TYPE = IntegerProperty.create("type", 0, GLYPHS - 1);

    public GlyphBrickBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TYPE, 0));
    }

    public static int glyph(ItemStack stack) {
        Integer glyph = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).get(TYPE);
        return glyph == null ? 0 : glyph;
    }

    public ItemStack stack(int glyph) {
        ItemStack stack = new ItemStack(this);
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(TYPE, glyph));
        return stack;
    }

    @Override
    protected MapCodec<GlyphBrickBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TYPE);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return stack(state.getValue(TYPE));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tile.brick_jungle_glyph." + glyph(stack)).withStyle(ChatFormatting.GRAY));
    }
}
