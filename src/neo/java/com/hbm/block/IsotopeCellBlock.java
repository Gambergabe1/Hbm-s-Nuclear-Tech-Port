package com.hbm.block;

import com.hbm.blockentity.IsotopeCellBlockEntity;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** A sealed generator with a pellet that never runs out. */
public final class IsotopeCellBlock extends AbstractPassiveGeneratorBlock {
    public static final MapCodec<IsotopeCellBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        propertiesCodec(),
        Codec.INT.fieldOf("production").forGetter(IsotopeCellBlock::getProduction),
        Codec.INT.fieldOf("max_power").forGetter(IsotopeCellBlock::getMaxPower)
    ).apply(instance, IsotopeCellBlock::new));

    private final int production;
    private final int maxPower;

    /** @param production in HE per tick */
    public IsotopeCellBlock(Properties properties, int production, int maxPower) {
        super(properties);
        this.production = production;
        this.maxPower = maxPower;
    }

    public int getProduction() {
        return production;
    }

    public int getMaxPower() {
        return maxPower;
    }

    @Override
    protected MapCodec<IsotopeCellBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IsotopeCellBlockEntity(pos, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(String.format("%,d HE/s", production * 20)).withStyle(ChatFormatting.GREEN));
    }
}
