package com.hbm.entity.mob;

import com.hbm.api.entity.IRadiationImmune;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.gun.Ammunition;
import com.hbm.gun.BulletImpact;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import java.util.EnumSet;

/** Keeps its distance and shoots: bullets at those who are close, and heavier things at everybody else. Comes for those who hide from the radiation. */
public class MaskManEntity extends Monster implements Boss, IRadiationImmune {
    private static final ResourceKey<Ammunition> ORB = Ammunition.projectile("maskman_orb");
    private static final ResourceKey<Ammunition> BULLET = Ammunition.projectile("maskman_bullet");
    private static final ResourceKey<Ammunition> TRACER = Ammunition.projectile("maskman_tracer");
    private static final ResourceKey<Ammunition> ROCKET = Ammunition.projectile("maskman_rocket");
    private static final double REWARD_RANGE = 50.0D;
    private static final int FATAL_EGG_CHANCE = 10;
    private static final float SOFT_DAMAGE_CAP = 50.0F;
    private static final double TOO_CLOSE = 5.0D;
    private static final double CLOSE = 10.0D;
    private static final double VIEW_DISTANCE = 256.0D;

    private final ServerBossEvent bar = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);

    public MaskManEntity(EntityType<? extends MaskManEntity> type, Level level) {
        super(type, level);
        xpReward = 100;
        noCulling = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, 1000.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.25D)
            .add(Attributes.FOLLOW_RANGE, 100.0D)
            .add(Attributes.ATTACK_DAMAGE, 15.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new ApproachGoal());
        goalSelector.addGoal(2, new MinigunGoal());
        goalSelector.addGoal(3, new HeavyWeaponsGoal());
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public ServerBossEvent bar() {
        return bar;
    }

    /** Then its mask comes off. */
    public boolean isHalfDead() {
        return getHealth() < getMaxHealth() * 0.5F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        if (source.getDirectEntity() instanceof ThrownEgg && !level().isClientSide && random.nextInt(FATAL_EGG_CHANCE) == 0) {
            // A cheap way out, without any reward.
            xpReward = 0;
            setHealth(0.0F);
            return true;
        }
        if (source.is(DamageTypeTags.IS_FIRE) || source.is(Tags.DamageTypes.IS_MAGIC)) {
            return false;
        }
        float damage = amount;
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            damage *= 0.25F;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            damage *= 0.5F;
        }
        if (damage > SOFT_DAMAGE_CAP) {
            damage = SOFT_DAMAGE_CAP + (damage - SOFT_DAMAGE_CAP) * 0.25F;
        }
        boolean masked = !isHalfDead();
        boolean hurt = super.hurt(source, damage);
        if (masked && isHalfDead() && !level().isClientSide) {
            level().explode(this, getX(), getY() + 4.0D, getZ(), 2.5F, true, Level.ExplosionInteraction.MOB);
        }
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        boolean first = !dead;
        super.die(source);
        if (first && dead && level() instanceof ServerLevel level) {
            reward(level, "bossmaskman", HbmItems.COIN_MASKMAN.get(), REWARD_RANGE);
        }
    }

    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < VIEW_DISTANCE * VIEW_DISTANCE;
    }

    private double distanceToTarget() {
        LivingEntity target = getTarget();
        return target == null ? 0.0D : distanceTo(target);
    }

    /** Stays about ten blocks away, without getting there on a straight way. */
    private final class ApproachGoal extends Goal {
        private static final int FAILURE_PENALTY = 10;

        private int cooldown;
        private int penalty;
        private Vec3 last = Vec3.ZERO;

        private ApproachGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return getTarget() instanceof Player player && player.isAlive();
        }

        @Override
        public void start() {
            cooldown = 0;
            penalty = 0;
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null) {
                return;
            }
            getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (--cooldown > 0 || !getSensing().hasLineOfSight(target) || target.distanceToSqr(last) < 1.0D && random.nextFloat() >= 0.05F) {
                return;
            }
            last = target.position();
            double distance = distanceToSqr(target);
            cooldown = penalty + 4 + random.nextInt(7) + (distance > 1024.0D ? 10 : distance > 256.0D ? 5 : 0);
            Vec3 goal = nextPosition(target);
            if (getNavigation().moveTo(goal.x, goal.y, goal.z, 1.0D)) {
                penalty = 0;
            } else {
                penalty = Math.min(penalty + FAILURE_PENALTY, 6 * FAILURE_PENALTY);
            }
        }

        private Vec3 nextPosition(LivingEntity target) {
            Vec3 away = position().subtract(target.position());
            // Closer if it is further away than that, and the other way round.
            Vec3 step = away.normalize().scale(CLOSE - Math.min(away.length(), 2.0D * CLOSE));
            RandomSource random = getRandom();
            return position().add(step.x + random.nextGaussian() * 2.0D, random.nextInt(11) - 5, step.z + random.nextGaussian() * 2.0D);
        }
    }

    private abstract class WeaponGoal extends Goal {
        private int cooldown;

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (--cooldown <= 0 && target != null && level() instanceof ServerLevel level) {
                cooldown = shoot(level, target);
            }
            setYRot(getYHeadRot());
        }

        /** Returns for how many ticks it cannot shoot again. */
        protected abstract int shoot(ServerLevel level, LivingEntity target);

        protected final void fire(ServerLevel level, LivingEntity target, ResourceKey<Ammunition> projectile, float speed, float spread) {
            BulletImpact.fire(level, MaskManEntity.this, projectile, getEyePosition(), path(target), speed, spread);
        }

        protected final Vec3 path(LivingEntity target) {
            return target.getBoundingBox().getCenter().subtract(getEyePosition());
        }
    }

    private final class MinigunGoal extends WeaponGoal {
        private static final int INTERVAL = 3;

        @Override
        public boolean canUse() {
            return distanceToTarget() > TOO_CLOSE && distanceToTarget() < CLOSE;
        }

        @Override
        protected int shoot(ServerLevel level, LivingEntity target) {
            fire(level, target, BULLET, 1.0F, 0.0F);
            playSound(HbmSoundEvents.WEAPON_CAL_SHOOT, 1.0F, 1.0F);
            return INTERVAL;
        }
    }

    private enum HeavyWeapon {
        ORB(60, 5),
        ROCKETS(10, 10),
        METEORS(40, 3);

        private final int interval;
        private final int shots;

        HeavyWeapon(int interval, int shots) {
            this.interval = interval;
            this.shots = shots;
        }
    }

    private final class HeavyWeaponsGoal extends WeaponGoal {
        private static final int TRACERS = 5;

        private HeavyWeapon weapon = HeavyWeapon.values()[getRandom().nextInt(HeavyWeapon.values().length)];
        private int shots;

        @Override
        public boolean canUse() {
            return distanceToTarget() > CLOSE;
        }

        @Override
        protected int shoot(ServerLevel level, LivingEntity target) {
            int interval = weapon.interval;
            switch (weapon) {
                case ORB -> {
                    launch(level, ORB, path(target).normalize().scale(2.0D).add(0.0D, 0.5D, 0.0D));
                    playSound(HbmSoundEvents.WEAPON_TESLA_SHOOT, 1.0F, 1.0F);
                }
                case ROCKETS -> {
                    Vec3 path = target.position().subtract(position()).scale(0.05D);
                    launch(level, ROCKET, new Vec3(path.x, 0.5D + random.nextDouble() * 0.5D, path.z));
                    playSound(HbmSoundEvents.WEAPON_HK_SHOOT, 1.0F, 1.0F);
                }
                case METEORS -> {
                    for (int i = 0; i < TRACERS; i++) {
                        fire(level, target, TRACER, 1.0F, 0.05F);
                    }
                }
            }
            if (++shots >= weapon.shots) {
                shots = 0;
                HeavyWeapon[] weapons = HeavyWeapon.values();
                weapon = weapons[(weapon.ordinal() + random.nextInt(weapons.length)) % weapons.length];
            }
            return interval;
        }

        private void launch(ServerLevel level, ResourceKey<Ammunition> projectile, Vec3 motion) {
            BulletEntity bullet = new BulletEntity(level, MaskManEntity.this, projectile);
            bullet.launch(getEyePosition(), motion);
            level.addFreshEntity(bullet);
        }
    }
}
