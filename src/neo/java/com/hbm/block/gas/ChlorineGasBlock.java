package com.hbm.block.gas;

import com.hbm.armor.HbmHazardClass;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A thick wall of gas that is gone as quickly as it came. */
public final class ChlorineGasBlock extends Block {
    public ChlorineGasBlock(Properties properties) {
        super(properties.replaceable().noCollission().noOcclusion().noLootTable().instabreak().randomTicks().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbour, Direction side) {
        return neighbour.is(this) || super.skipRendering(state, neighbour, side);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.removeBlock(pos, false);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity living) {
            poison(living, HbmHazardClass.GAS_CHLORINE);
        }
    }

    /** What chlorine does to those without the right protection. */
    public static void poison(LivingEntity living, HbmHazardClass hazard) {
        if (HbmEffectUtil.isProtectedFrom(living, hazard)) {
            return;
        }
        living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
        living.addEffect(new MobEffectInstance(MobEffects.POISON, 400, 2));
        living.addEffect(new MobEffectInstance(MobEffects.WITHER, 20, 1));
        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600, 1));
        living.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 600, 2));
    }
}
