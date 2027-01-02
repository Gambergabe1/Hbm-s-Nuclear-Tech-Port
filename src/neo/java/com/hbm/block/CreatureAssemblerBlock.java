package com.hbm.block;

import com.hbm.blockentity.CreatureAssemblerBlockEntity;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.function.Function;

import javax.annotation.Nullable;

/** Puts creatures on top of itself every now and then, until there are enough of them. Needs no player nearby. */
public final class CreatureAssemblerBlock extends Block implements EntityBlock {
    private static final int CHANCE = 400;

    private final Function<RandomSource, EntityType<? extends Mob>> creatures;
    private final Class<? extends Mob> counted;
    private final int limit;
    private final double range;

    /** @param counted of which there may be up to {@code limit} within {@code range} blocks */
    public CreatureAssemblerBlock(
        Function<RandomSource, EntityType<? extends Mob>> creatures, Class<? extends Mob> counted, int limit, double range, Properties properties
    ) {
        super(properties);
        this.creatures = creatures;
        this.counted = counted;
        this.limit = limit;
        this.range = range;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CreatureAssemblerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel && type == HbmBlockEntityTypes.CREATURE_ASSEMBLER.get() ? (world, pos, block, assembler) -> assemble((ServerLevel) world, pos) : null;
    }

    private void assemble(ServerLevel level, BlockPos pos) {
        if (level.random.nextInt(CHANCE) != 0 || !level.isEmptyBlock(pos.above())) {
            return;
        }
        AABB area = new AABB(pos.getX() - range, pos.getY() - 1.0D, pos.getZ() - range, pos.getX() + range, pos.getY() + 3.0D, pos.getZ() + range);
        if (level.getEntitiesOfClass(counted, area).size() >= limit) {
            return;
        }
        Mob creature = creatures.apply(level.random).create(level);
        if (creature != null) {
            creature.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(creature);
        }
    }
}
