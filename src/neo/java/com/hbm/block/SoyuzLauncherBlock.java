package com.hbm.block;

import com.hbm.blockentity.SoyuzLauncherBlockEntity;
import com.hbm.machine.BlockPattern;
import com.hbm.machine.StructureBlueprint;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * A platform on four legs. The tower on one side and the arm on the other are only for show, but they take a lot of scaffolding.
 * The origin is in the upper layer of the platform.
 */
public final class SoyuzLauncherBlock extends AbstractPoweredMachineBlock {
    public static final MapCodec<SoyuzLauncherBlock> CODEC = simpleCodec(SoyuzLauncherBlock::new);
    private static final BoundingBox BOUNDS = new BoundingBox(-6, -4, -8, 6, 0, 9);
    private static final PartCoordinates COORDINATES = PartCoordinates.of(BOUNDS);
    /** From the core on the ground to the origin. */
    private static final int ORIGIN_HEIGHT = 4;

    public static final StructureBlueprint BLUEPRINT = new StructureBlueprint(structure(), HbmBlocks.SOYUZ_LAUNCHER, new Vec3i(0, ORIGIN_HEIGHT, 0));

    public SoyuzLauncherBlock(Properties properties) {
        super(properties);
    }

    private static Map<Vec3i, Supplier<? extends Block>> structure() {
        Map<Vec3i, Supplier<? extends Block>> blocks = new HashMap<>();
        Supplier<Block> concrete = new BlockPattern.Choice(HbmBlocks.CONCRETE_SMOOTH, HbmTags.SOYUZ_LAUNCHER_CONCRETE);
        BlockPos.betweenClosedStream(BOUNDS).filter(SoyuzLauncherBlock::isSolid).forEach(offset ->
            blocks.put(offset.above(ORIGIN_HEIGHT).immutable(), offset.getY() >= -1 ? HbmBlocks.STRUCT_LAUNCHER : concrete));
        fill(blocks, HbmBlocks.STRUCT_LAUNCHER, -2, 51, 5, 2, 51, 9);
        fill(blocks, HbmBlocks.STRUCT_LAUNCHER, -1, 38, -8, 1, 38, -6);
        fill(blocks, HbmBlocks.STRUCT_SCAFFOLD, -1, 5, 6, 1, 50, 8);
        fill(blocks, HbmBlocks.STRUCT_SCAFFOLD, 0, 5, -7, 0, 37, -7);
        return blocks;
    }

    private static void fill(Map<Vec3i, Supplier<? extends Block>> blocks, Supplier<? extends Block> block, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        BlockPos.betweenClosedStream(minX, minY, minZ, maxX, maxY, maxZ).forEach(offset -> blocks.put(offset.immutable(), block));
    }

    private static boolean isSolid(Vec3i offset) {
        int x = Math.abs(offset.getX());
        int z = offset.getZ();
        if (offset.getY() >= -1) {
            return Math.abs(z) <= 6 || x <= (z < 0 ? 1 : 2);
        }
        return x >= 3 && Math.abs(z) >= 3 && Math.abs(z) <= 6 || z <= -6 && x <= 1 || z >= 5 && x <= 2;
    }

    @Override
    protected MapCodec<SoyuzLauncherBlock> codec() {
        return CODEC;
    }

    @Override
    protected BoundingBox bounds() {
        return BOUNDS;
    }

    @Override
    protected PartCoordinates coordinates() {
        return COORDINATES;
    }

    /** The foot of the arm; the tower stands on the far side. */
    @Override
    protected Vec3i anchor() {
        return new Vec3i(0, BOUNDS.minY(), BOUNDS.minZ());
    }

    @Override
    protected Direction facingForPlacement(BlockPlaceContext context) {
        return context.getHorizontalDirection().getOpposite();
    }

    @Override
    protected boolean fills(Vec3i offset) {
        return isSolid(offset);
    }

    @Override
    protected SoundEvent operatingSound() {
        return HbmSoundEvents.BLOCK_SOYUZ_READY;
    }

    @Override
    protected BlockEntity createMachine(BlockPos pos, BlockState state) {
        return new SoyuzLauncherBlockEntity(pos, state);
    }
}
