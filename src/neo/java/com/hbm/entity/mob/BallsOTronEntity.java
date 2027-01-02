package com.hbm.entity.mob;

import com.hbm.gun.Ammunition;
import com.hbm.gun.BulletImpact;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

/** The head of a mechanical worm that digs through anything. Its body follows it, and only as long as it lives. */
public class BallsOTronEntity extends BossMob {
    private static final ResourceKey<Ammunition> LASER = Ammunition.projectile("laser");
    private static final ResourceKey<Ammunition> BOLT = Ammunition.projectile("worm_bolt");
    private static final int BODY_LENGTH = 74;
    private static final int BODY_CHECK_INTERVAL = 20;
    private static final double SIGHT = 128.0D;
    private static final double ATTACK_RANGE = 150.0D;
    private static final double VIEW_DISTANCE = 512.0D;
    private static final int TARGET_INTERVAL = 20;
    private static final int LASER_INTERVAL = 30;
    private static final int LASERS = 5;
    private static final double SPEED = 0.15D;
    private static final double MAX_SPEED = 1.0D;
    private static final double FALL_SPEED = 0.006D;
    private static final int WANDER_INTERVAL = 100;
    /** How far below the sea it dives before it comes up under its target. */
    private static final int DIVE = 53;

    private final List<Segment> body = new ArrayList<>();
    private int bodyLength = BODY_LENGTH;
    @Nullable
    private BlockPos home;
    private Vec3 waypoint = Vec3.ZERO;
    private int courseCooldown;
    private int laserTicks;
    private boolean attacks;

    protected BallsOTronEntity(EntityType<? extends BallsOTronEntity> type, Level level, @Nullable BossEvent.BossBarColor color) {
        super(type, level, color);
        noPhysics = true;
        setNoGravity(true);
    }

    public BallsOTronEntity(EntityType<? extends BallsOTronEntity> type, Level level) {
        this(type, level, BossEvent.BossBarColor.GREEN);
        xpReward = 1000;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 1000.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
            .add(Attributes.MOVEMENT_SPEED, SPEED)
            .add(Attributes.ATTACK_DAMAGE, 1000.0D)
            .add(Attributes.FOLLOW_RANGE, SIGHT);
    }

    @Override
    protected float resilience() {
        return 15.0F;
    }

    /** Where it stays around as long as nobody is there. */
    public void setHome(BlockPos pos) {
        home = pos;
    }

    protected BallsOTronEntity head() {
        return this;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return super.isInvulnerableTo(source) || source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypes.IN_WALL)
            || source.is(DamageTypes.CRAMMING) || source.getEntity() instanceof BallsOTronEntity other && other.head() == head();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        if (home == null) {
            home = blockPosition();
        }
        if (tickCount % BODY_CHECK_INTERVAL == 1) {
            growBody(level);
        }
        if (tickCount % TARGET_INTERVAL == 0) {
            setTarget(findTarget(level));
        }
        LivingEntity target = getTarget();
        if (tickCount % 6 == 0) {
            heal((target == null ? 4.0F : 1.0F) / resilience());
        }
        dig(level, target);
        face(getDeltaMovement());
        touch(level);
        if (target != null && distanceToSqr(target) < ATTACK_RANGE * ATTACK_RANGE && canSee(target)) {
            if (++laserTicks >= LASER_INTERVAL) {
                laserTicks = 0;
                for (int i = 0; i < LASERS; i++) {
                    shoot(level, target, LASER, 1.0F, i * 0.05F);
                }
                playSound(HbmSoundEvents.WEAPON_BALLS_LASER, 5.0F, 0.75F);
            }
        } else {
            laserTicks = 0;
        }
    }

    /** Replaces whatever has been left behind in unloaded chunks. */
    private void growBody(ServerLevel level) {
        BallsOTronEntity leader = this;
        for (int i = 0; i < bodyLength; i++) {
            Segment segment = i < body.size() ? body.get(i) : null;
            if (segment == null || segment.isRemoved()) {
                segment = HbmEntityTypes.ENTITY_BALLS_O_TRON_SEG.get().create(level);
                if (segment == null) {
                    return;
                }
                segment.moveTo(leader.getX(), leader.getY(), leader.getZ(), leader.getYRot(), leader.getXRot());
                segment.head = this;
                segment.leader = leader;
                level.addFreshEntity(segment);
                if (i < body.size()) {
                    body.set(i, segment);
                } else {
                    body.add(segment);
                }
            }
            segment.leader = leader;
            leader = segment;
        }
    }

    @Nullable
    protected LivingEntity findTarget(ServerLevel level) {
        LivingEntity target = getTarget();
        if (target != null && isPrey(target)) {
            return target;
        }
        LivingEntity attacker = getLastHurtByMob();
        if (attacker != null && isPrey(attacker)) {
            return attacker;
        }
        return level.getNearestPlayer(getX(), getY(), getZ(), SIGHT, entity -> entity instanceof Player player && isPrey(player));
    }

    private boolean isPrey(LivingEntity entity) {
        return entity.isAlive() && entity.canBeSeenAsEnemy() && entity.level() == level() && distanceToSqr(entity) < ATTACK_RANGE * ATTACK_RANGE
            && !(entity instanceof BallsOTronEntity other && other.head() == head());
    }

    /** Dives below its target, comes up through it and flies on until it happens to go down again. */
    private void dig(ServerLevel level, @Nullable LivingEntity target) {
        boolean inGround = isInsideBlocks();
        double distance = waypoint.distanceTo(position());
        int bottom = level.getMinBuildHeight();
        if (target != null) {
            int depth = Math.max(bottom + 10, level.getSeaLevel() - DIVE);
            waypoint = attacks ? target.position() : new Vec3(target.getX(), depth, target.getZ());
            if (!attacks && getY() < depth + 5) {
                attacks = true;
            } else if (attacks && !inGround && getY() > level.getSeaLevel() - 3 && random.nextInt(80) == 0) {
                attacks = false;
            }
        } else if (home != null && (distance < 5.0D || tickCount % WANDER_INTERVAL == 1)) {
            waypoint = Vec3.atCenterOf(home).add(random.nextInt(60) - 30, random.nextInt(20) - 10, random.nextInt(60) - 30);
        }
        Vec3 motion = getDeltaMovement();
        if (courseCooldown-- <= 0) {
            courseCooldown += random.nextInt(5) + 2;
            if (motion.lengthSqr() < MAX_SPEED) {
                // There is little to push against in the air.
                motion = motion.add(waypoint.subtract(position()).normalize().scale(getAttributeValue(Attributes.MOVEMENT_SPEED) * (inGround ? 1.0D : 0.125D)));
            }
        }
        if (!inGround) {
            motion = motion.subtract(0.0D, FALL_SPEED, 0.0D);
        }
        if (getY() < bottom + 3) {
            motion = new Vec3(motion.x, 0.3D, motion.z);
        }
        setDeltaMovement(motion);
    }

    protected boolean isInsideBlocks() {
        BlockPos center = BlockPos.containing(getBoundingBox().getCenter());
        double reach = getBbWidth() * 0.4D;
        for (int i = 0; i < 4; i++) {
            BlockPos corner = BlockPos.containing(getX() + (i % 2 == 0 ? reach : -reach), center.getY(), getZ() + (i < 2 ? reach : -reach));
            if (level().getBlockState(corner).isRedstoneConductor(level(), corner)) {
                return true;
            }
        }
        return false;
    }

    protected float contactDamage(LivingEntity target) {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    /** Runs over whatever is in the way. */
    protected void touch(ServerLevel level) {
        if (tickCount % 5 != 0) {
            return;
        }
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.5D),
            entity -> !(entity instanceof BallsOTronEntity other && other.head() == head()))) {
            if (victim.hurt(damageSources().mobAttack(this), contactDamage(victim))) {
                Vec3 path = victim.position().subtract(getBoundingBox().getCenter());
                victim.push(path.scale(1.0D / (path.lengthSqr() + 0.1D)));
                victim.hurtMarked = true;
            }
        }
    }

    /** From anywhere, as it usually sits inside something. */
    protected boolean canSee(LivingEntity target) {
        return !isInsideBlocks() && hasLineOfSight(target);
    }

    protected void shoot(ServerLevel level, LivingEntity target, ResourceKey<Ammunition> projectile, float speed, float spread) {
        Vec3 from = getBoundingBox().getCenter();
        BulletImpact.fire(level, this, projectile, from, target.getBoundingBox().getCenter().subtract(from), speed, spread);
    }

    @Override
    public void travel(Vec3 input) {
        if (isControlledByLocalInstance()) {
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(drag()));
        }
    }

    protected double drag() {
        return isInsideBlocks() || isInWater() || isInLava() ? 0.98D : 0.995D;
    }

    @Override
    protected void tickDeath() {
        if (deathTime == 19 && level() instanceof ServerLevel level && head() == this) {
            reward(level, "bossworm", HbmItems.COIN_WORM.get(), REWARD_RANGE);
        }
        super.tickDeath();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("body", bodyLength);
        if (home != null) {
            tag.put("home", NbtUtils.writeBlockPos(home));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("body")) {
            bodyLength = Mth.clamp(tag.getInt("body"), 0, 256);
        }
        home = NbtUtils.readBlockPos(tag, "home").orElse(null);
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < VIEW_DISTANCE * VIEW_DISTANCE;
    }

    @Override
    protected float getSoundVolume() {
        return 5.0F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return HbmSoundEvents.ENTITY_BOMB_DET;
    }

    /** Everything that hits it goes to the head; it falls apart once whatever it follows is gone. Comes back with the head, so it is never saved. */
    public static class Segment extends BallsOTronEntity {
        private static final double DISTANCE = 3.5D;
        private static final double TELEPORT_DISTANCE = 70.0D;
        private static final double MAX_SPEED = 1.4D;
        private static final float DECAY = 133.0F;
        private static final int BOLT_DELAY = 10;
        private static final int BOLT_COOLDOWN = -20;

        @Nullable
        private BallsOTronEntity head;
        @Nullable
        private BallsOTronEntity leader;
        private int boltTicks;

        public Segment(EntityType<? extends Segment> type, Level level) {
            super(type, level, null);
        }

        @Override
        protected BallsOTronEntity head() {
            return head == null ? this : head;
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            return head != null && head.isAlive() && !isInvulnerableTo(source) ? head.hurt(source, amount) : super.hurt(source, amount);
        }

        @Override
        protected void customServerAiStep() {
            if (!(level() instanceof ServerLevel level)) {
                return;
            }
            if (head == null || head.isRemoved() && head.getRemovalReason() != RemovalReason.KILLED) {
                discard();
                return;
            }
            if (leader == null || !leader.isAlive()) {
                if (random.nextInt(60) == 0) {
                    level.explode(this, getX(), getY(), getZ(), 2.0F, Level.ExplosionInteraction.NONE);
                }
                setHealth(getHealth() - DECAY);
                if (isDeadOrDying()) {
                    die(damageSources().generic());
                }
                return;
            }
            Vec3 path = leader.position().subtract(position());
            double distance = path.length();
            if (distance > TELEPORT_DISTANCE) {
                setPos(leader.position());
            } else if (distance < DISTANCE * 0.895D) {
                setDeltaMovement(getDeltaMovement().scale(0.8D));
            } else {
                setDeltaMovement(path.scale(Mth.clamp(distance - DISTANCE, 0.0D, MAX_SPEED) / distance));
            }
            face(path);
            touch(level);
            LivingEntity target = head.getTarget();
            if (head.isAlive() && target != null && target.isAlive() && canSee(target)) {
                if (++boltTicks == BOLT_DELAY) {
                    boltTicks = BOLT_COOLDOWN;
                    shoot(level, target, BOLT, 0.5F, 0.125F);
                    playSound(HbmSoundEvents.WEAPON_BALLS_LASER, 5.0F, 1.0F);
                }
            } else if (boltTicks > 0) {
                boltTicks--;
            }
        }

        @Override
        protected float contactDamage(LivingEntity target) {
            return target.getHealth() * 0.75F;
        }

        @Override
        protected double drag() {
            return super.drag() * 0.9D;
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }

        @Override
        public boolean canBeAffected(MobEffectInstance effect) {
            return false;
        }
    }
}
