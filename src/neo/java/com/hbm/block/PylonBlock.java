package com.hbm.block;

import java.util.List;

import com.hbm.blockentity.PylonBlockEntity;
import com.hbm.util.LegacyTooltipUtil;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A wooden pole with a single wire. Cables and machines connect to its foot. */
public final class PylonBlock extends BaseEntityBlock implements PowerPylon {
    public static final MapCodec<PylonBlock> CODEC = simpleCodec(PylonBlock::new);
    private static final List<Vec3> MOUNTS = List.of(new Vec3(0.5D, 5.4D, 0.5D));

    public PylonBlock(Properties properties) {
        super(properties.noOcclusion());
    }

    @Override
    protected MapCodec<PylonBlock> codec() {
        return CODEC;
    }

    @Override
    public List<Vec3> mounts(BlockState state) {
        return MOUNTS;
    }

    @Override
    public int range() {
        return 25;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PylonBlockEntity(pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        PylonBlockEntity.disconnect(state, level, pos, newState);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        LegacyTooltipUtil.appendBlockDescription(this, tooltip);
    }
}
