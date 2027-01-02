package com.hbm.block;

import java.util.List;

import com.hbm.blockentity.SolarBoilerBlockEntity;
import com.hbm.util.LegacyTooltipUtil;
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

/** Boils whatever it is filled with in the light of the {@link SolarMirrorBlock}s around it. */
public final class SolarBoilerBlock extends AbstractTankMachineBlock {
    public static final MapCodec<SolarBoilerBlock> CODEC = simpleCodec(SolarBoilerBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 2, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);

    public SolarBoilerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SolarBoilerBlock> codec() {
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

    /** The middle of its top and its bottom. */
    @Override
    public boolean isPort(BlockState state) {
        Vec3i offset = offsetOf(state);
        return offset.getX() == 0 && offset.getZ() == 0 && offset.getY() != 1;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new SolarBoilerBlockEntity(pos, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        LegacyTooltipUtil.appendBlockDescription(this, tooltip);
    }
}
