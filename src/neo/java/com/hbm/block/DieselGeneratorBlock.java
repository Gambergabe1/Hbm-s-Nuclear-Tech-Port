package com.hbm.block;

import com.hbm.blockentity.AbstractEngineBlockEntity;
import com.hbm.blockentity.DieselGeneratorBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class DieselGeneratorBlock extends AbstractMachineBlock {
    public static final MapCodec<DieselGeneratorBlock> CODEC = simpleCodec(DieselGeneratorBlock::new);

    public DieselGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<DieselGeneratorBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DieselGeneratorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return machineTicker(level);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        AbstractEngineBlockEntity.addEfficiencyTooltip(DieselGeneratorBlockEntity.EFFICIENCY, tooltip);
    }
}
