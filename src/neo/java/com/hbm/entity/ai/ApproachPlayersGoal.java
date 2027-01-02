package com.hbm.entity.ai;

import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.EnumSet;

import javax.annotation.Nullable;

/** Gets to players that are too far away to find a way to, one step after the other. */
public final class ApproachPlayersGoal extends Goal {
    private static final double VERTICAL_RANGE = 10.0D;
    private static final int CHANCE = 20;

    private final Mob mob;
    private final double range;
    private final double step;
    private final double speed;
    @Nullable
    private Player target;

    public ApproachPlayersGoal(Mob mob, double range, double step, double speed) {
        this.mob = mob;
        this.range = range;
        this.step = step;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (mob.getTarget() != null || mob.getRandom().nextInt(reducedTickDelay(CHANCE)) != 0) {
            return false;
        }
        target = mob.level().getEntitiesOfClass(Player.class, mob.getBoundingBox().inflate(range, VERTICAL_RANGE, range), EntitySelector.NO_CREATIVE_OR_SPECTATOR)
            .stream()
            .min(Comparator.comparingDouble(mob::distanceToSqr))
            .orElse(null);
        return target != null;
    }

    @Override
    public void start() {
        if (target == null) {
            return;
        }
        Vec3 path = target.position().subtract(mob.position());
        if (path.length() < step) {
            mob.setTarget(target);
        }
        Vec3 goal = mob.position().add(path.normalize().scale(step));
        mob.getNavigation().moveTo(goal.x, goal.y + mob.getRandom().nextInt(11) - 5, goal.z, speed);
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.getNavigation().isDone();
    }

    @Override
    public void stop() {
        target = null;
    }
}
