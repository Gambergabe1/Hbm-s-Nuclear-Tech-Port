package com.hbm.block;

import java.util.List;

import com.hbm.blockentity.PylonBlockEntity;
import com.hbm.util.LegacyTooltipUtil;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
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

/** Connects the four wires of a {@link LargePylonBlock} to cables, which go next to its four corners. */
public final class SubstationBlock extends AbstractMultiblockMachineBlock implements PowerPylon {
    public static final MapCodec<SubstationBlock> CODEC = simpleCodec(SubstationBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-2, 0, -1, 2, 4, 1);
    private static final IntegerProperty PART = createPartProperty(BOUNDS);
    private static final Vec3 CENTER = new Vec3(0.5D, 5.25D, 0.5D);

    public SubstationBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SubstationBlock> codec() {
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
    public List<Vec3> mounts(BlockState state) {
        Vec3 along = Vec3.atLowerCornerOf(state.getValue(FACING).getClockWise().getNormal());
        return List.of(CENTER.add(along.scale(0.5D)), CENTER.add(along.scale(1.5D)), CENTER.subtract(along.scale(0.5D)), CENTER.subtract(along.scale(1.5D)));
    }

    /** Whether cables connect to this side of one of its blocks. */
    public boolean isPort(BlockState state, Direction side) {
        Vec3i offset = offsetOf(state);
        return offset.getY() == 0 && Math.abs(offset.getX()) == 1 && offset.getZ() != 0
            && side.getNormal().equals(rotate(new Vec3i(0, 0, offset.getZ()), state.getValue(FACING)));
    }

    @Override
    protected Direction facingForPlacement(BlockPlaceContext context) {
        return context.getHorizontalDirection().getOpposite();
    }

    @Override
    public int range() {
        return 20;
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
