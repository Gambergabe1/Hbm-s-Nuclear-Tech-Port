package com.hbm.block;

import java.util.List;

import com.hbm.blockentity.PylonBlockEntity;
import com.hbm.util.LegacyTooltipUtil;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;

/** A steel mast with four wires. It needs a {@link SubstationBlock} to hand power on to cables. */
public final class LargePylonBlock extends AbstractMultiblockMachineBlock implements PowerPylon {
    public static final MapCodec<LargePylonBlock> CODEC = simpleCodec(LargePylonBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-1, 0, -1, 1, 13, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);
    private static final Vec3 CENTER = new Vec3(0.5D, 11.5D, 0.5D);
    private static final double ARM_LENGTH = 3.375D;
    private static final double WIRE_OFFSET = 0.8125D;

    public LargePylonBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<LargePylonBlock> codec() {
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

    /** Mounted diagonally when it is placed facing east or west. */
    public static float rotation(Direction facing) {
        return switch (facing) {
            case NORTH -> 90.0F;
            case WEST -> 135.0F;
            case EAST -> 45.0F;
            default -> 0.0F;
        };
    }

    @Override
    public List<Vec3> mounts(BlockState state) {
        Vec3 arm = new Vec3(0.0D, 0.0D, ARM_LENGTH).yRot(rotation(state.getValue(FACING)) * Mth.DEG_TO_RAD);
        return List.of(
            CENTER.add(arm).add(0.0D, WIRE_OFFSET, 0.0D), CENTER.add(arm).add(0.0D, -WIRE_OFFSET, 0.0D),
            CENTER.subtract(arm).add(0.0D, WIRE_OFFSET, 0.0D), CENTER.subtract(arm).add(0.0D, -WIRE_OFFSET, 0.0D)
        );
    }

    @Override
    protected Direction facingForPlacement(BlockPlaceContext context) {
        return context.getHorizontalDirection().getOpposite();
    }

    @Override
    public int range() {
        return 100;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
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
