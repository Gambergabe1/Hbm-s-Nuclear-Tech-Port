package com.hbm.block;

import com.hbm.blockentity.AbstractEngineBlockEntity;
import com.hbm.blockentity.TurbofanBlockEntity;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.List;

/** The air goes through it from one side to the other, past whoever places it. */
public final class TurbofanBlock extends AbstractFrontMachineBlock {
    public static final MapCodec<TurbofanBlock> CODEC = simpleCodec(TurbofanBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-3, 0, -1, 3, 2, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public TurbofanBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<TurbofanBlock> codec() {
        return CODEC;
    }

    @Override
    protected BoundingBox bounds() {
        return BOUNDS;
    }

    @Override
    protected IntegerProperty partProperty() {
        return PART;
    }

    @Override
    protected Vec3i anchor() {
        return new Vec3i(0, 0, -1);
    }

    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getY() == 0 && offset.getZ() != 0 && (offset.getX() == 0 || offset.getX() == -1);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        AbstractEngineBlockEntity.addEfficiencyTooltip(TurbofanBlockEntity.EFFICIENCY, tooltip);
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new TurbofanBlockEntity(pos, state);
    }
}
