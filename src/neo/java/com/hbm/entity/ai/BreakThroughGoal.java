package com.hbm.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

import java.util.EnumSet;

import javax.annotation.Nullable;

/** Digs through whatever is between it and its target, if there is no way around it. Nothing is left of the blocks. */
public final class BreakThroughGoal extends Goal {
    private static final double REACH = 2.0D;
    private static final double MAX_DISTANCE = 4.0D;
    private static final int SWING_INTERVAL = 5;
    /** For each point of hardness. */
    private static final float TICKS_PER_HARDNESS = 20.0F / 3.0F;

    private final Mob mob;
    @Nullable
    private BlockPos block;
    private int scans;
    private int ticks;

    public BreakThroughGoal(Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        if (target == null || !mob.getNavigation().isDone() || mob.distanceTo(target) <= 1.0F || !target.onGround() && mob.hasLineOfSight(target)) {
            return false;
        }
        block = nextObstacle(target);
        return block != null && EventHooks.canEntityGrief(mob.level(), mob);
    }

    @Override
    public boolean canContinueToUse() {
        return block != null && block.getCenter().distanceTo(mob.getEyePosition()) <= MAX_DISTANCE;
    }

    @Override
    public void start() {
        ticks = 0;
    }

    @Override
    public void stop() {
        if (block != null) {
            mob.level().destroyBlockProgress(mob.getId(), block, -1);
        }
        block = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        Level level = mob.level();
        LivingEntity target = mob.getTarget();
        if (block == null) {
            return;
        }
        BlockState state = level.getBlockState(block);
        if (state.isAir() || target == null) {
            stop();
            return;
        }
        mob.getLookControl().setLookAt(Vec3.atCenterOf(block));
        ticks++;
        float progress = ticks / Math.max(1.0F, state.getDestroySpeed(level, block) * TICKS_PER_HARDNESS);
        if (progress >= 1.0F) {
            BlockPos broken = block;
            stop();
            level.destroyBlock(broken, false, mob);
            mob.getNavigation().moveTo(target, 1.0D);
        } else if (ticks % SWING_INTERVAL == 0) {
            SoundType sound = state.getSoundType(level, block, mob);
            level.playSound(null, mob.blockPosition(), sound.getBreakSound(), SoundSource.BLOCKS, sound.getVolume() + 1.0F, sound.getPitch());
            mob.swing(InteractionHand.MAIN_HAND);
            level.destroyBlockProgress(mob.getId(), block, (int) (progress * 10.0F));
        }
    }

    /** At the height of its feet and of its head, by turns. */
    @Nullable
    private BlockPos nextObstacle(LivingEntity target) {
        Level level = mob.level();
        for (int i = 0; i < Mth.ceil(mob.getBbHeight()); i++) {
            Vec3 from = mob.position().add(0.0D, 0.5D + scans++ % Mth.ceil(mob.getBbHeight()), 0.0D);
            Vec3 path = target.position().subtract(mob.position());
            BlockHitResult hit = level.clip(new ClipContext(from, from.add(path.normalize().scale(REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob));
            if (hit.getType() == HitResult.Type.BLOCK && level.getBlockState(hit.getBlockPos()).getDestroySpeed(level, hit.getBlockPos()) >= 0.0F) {
                return hit.getBlockPos();
            }
        }
        return null;
    }
}
