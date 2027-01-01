package com.hbm.block;

import com.hbm.blockentity.AbstractEngineBlockEntity;
import com.hbm.blockentity.RadialEngineBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class RadialEngineBlock extends AbstractFacingMachineBlock {
    public static final MapCodec<RadialEngineBlock> CODEC = simpleCodec(RadialEngineBlock::new);

    public RadialEngineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<RadialEngineBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RadialEngineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return machineTicker(level);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        AbstractEngineBlockEntity.addEfficiencyTooltip(RadialEngineBlockEntity.EFFICIENCY, tooltip);
    }

    /** The block entity renderer draws it. */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }
}
