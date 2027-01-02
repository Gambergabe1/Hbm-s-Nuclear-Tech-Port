package com.hbm.entity.effect;

import com.hbm.registry.HbmEntityTypes;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The mushroom cloud of a nuclear explosion. The client simulates how hot air rises in the middle and rolls up into a ring,
 * and lets thousands of cloudlets drift along; the server only knows how large the cloud is and when it is over.
 */
public class MushroomCloudEntity extends AbstractExplosionEntity {
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(MushroomCloudEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> BALEFIRE = SynchedEntityData.defineId(MushroomCloudEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int LIFETIME = 900;
    private static final int MAX_CLOUDLETS = 20000;
    private static final int SHOCK_RANGE = 160;
    private static final int RING_TICKS = 200;
    /** How far above sea level the shock wave makes clouds condense. */
    private static final int LOWER_CONDENSATION = 67;
    private static final int UPPER_CONDENSATION = 107;
    private static final int CONDENSATION_RANGE = 180;
    private static final int SKY_FLASH_TICKS = 120;
    private static final int SHAKE_TICKS = 40;
    private static final int MIN_SHAKE_TICKS = 15;

    private final List<Cloudlet> cloudlets = new ArrayList<>();
    private double coreHeight;
    private double convectionHeight;
    private double torusWidth;
    private double rollerSize;
    private double heat = 1.0D;
    private double spawnY;

    public MushroomCloudEntity(EntityType<? extends MushroomCloudEntity> type, Level level) {
        super(type, level);
        noCulling = true;
    }

    public static void spawn(ServerLevel level, Vec3 pos, int radius) {
        spawn(level, pos, radius, false);
    }

    /** @param balefire whether it glows green */
    public static void spawn(ServerLevel level, Vec3 pos, int radius, boolean balefire) {
        MushroomCloudEntity cloud = new MushroomCloudEntity(HbmEntityTypes.MUSHROOM_CLOUD.get(), level);
        cloud.setPos(pos);
        cloud.entityData.set(SCALE, Mth.clamp(radius * 0.01F, 0.25F, 5.0F));
        cloud.entityData.set(BALEFIRE, balefire);
        level.addFreshEntity(cloud);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SCALE, 1.0F);
        builder.define(BALEFIRE, false);
    }

    public boolean isBalefire() {
        return entityData.get(BALEFIRE);
    }

    public float scale() {
        return entityData.get(SCALE);
    }

    private int lifetime() {
        return (int) (LIFETIME * scale());
    }

    /** Visible part of the cloud; do not change it. */
    public List<Cloudlet> cloudlets() {
        return cloudlets;
    }

    public double coreHeight() {
        return coreHeight;
    }

    public double rollerSize() {
        return rollerSize;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            simulate();
            shakePlayer();
        }
    }

    @Override
    protected void tickServer(ServerLevel level) {
        if (tickCount > lifetime()) {
            discard();
        }
    }

    private void simulate() {
        float scale = scale();
        if (tickCount == 1) {
            coreHeight = convectionHeight = torusWidth = 3.0D * scale;
            rollerSize = scale;
            spawnY = getY() - 3.0D;
        }
        if (tickCount < SKY_FLASH_TICKS * scale) {
            level().setSkyFlashTime(2);
        }
        double ground = level().getHeight(Heightmap.Types.WORLD_SURFACE, getBlockX(), getBlockZ()) - 3.0D;
        spawnY += Mth.clamp(ground - spawnY, -0.5D, 0.5D);

        spawnSmoke(scale);
        double front = tickCount * HbmEffectUtil.SHOCK_SPEED;
        if (front < SHOCK_RANGE) {
            spawnDust(scale, front);
        }
        if (tickCount < RING_TICKS) {
            spawnRing(scale);
        }
        float humidity = level().getBiome(blockPosition()).value().getModifiedClimateSettings().downfall();
        if (humidity > 0.0F && front < CONDENSATION_RANGE) {
            condense(front - 8.0D, humidity, level().getSeaLevel() + LOWER_CONDENSATION, 4, scale);
            condense(front - 8.0D, humidity, level().getSeaLevel() + UPPER_CONDENSATION, 2, scale);
        }

        cloudlets.removeIf(cloudlet -> !cloudlet.tick());
        coreHeight += 0.15D;
        torusWidth += 0.05D;
        rollerSize = torusWidth * 0.35D;
        convectionHeight = coreHeight + rollerSize;
        int maxHeat = (int) (50 * scale * scale);
        heat = Math.max(1.0D, maxHeat - Math.pow((double) maxHeat * tickCount / lifetime(), 0.6D));
    }

    private void spawnSmoke(float scale) {
        double range = (torusWidth - rollerSize) * 0.5D;
        double speed = simulationSpeed();
        int life = Math.min(tickCount * tickCount + 200, lifetime() - tickCount + 200);
        double wanted = Math.ceil(10.0D * speed * speed * Math.min(1.0D, 1200.0D / life));
        int count = (int) (0.6D * Math.min(Math.max(0, MAX_CLOUDLETS - cloudlets.size()), wanted));
        float size = (float) Math.sqrt(scale) * 3.0F + tickCount * 0.0025F * scale;
        float growth = (float) Math.sqrt(scale) * 3.0F + tickCount * 0.0225F * scale;
        for (int i = 0; i < count; i++) {
            Vec3 pos = new Vec3(getX() + random.nextGaussian() * range, spawnY, getZ() + random.nextGaussian() * range);
            cloudlets.add(new Cloudlet(Kind.SMOKE, pos, randomAngle(), life, size, growth, 1.0D));
        }
    }

    private void spawnDust(float scale, double front) {
        int count = (int) Math.min(front, 100.0D);
        int life = (int) Math.max(scale * 300.0F - front * 10.0D, 60.0D);
        double speed = Mth.clamp(0.25D * tickCount - 5.0D, 0.0D, 1.0D);
        for (int i = 0; i < count; i++) {
            float angle = randomAngle();
            Vec3 offset = new Vec3((tickCount + random.nextDouble() * 2.0D - 2.0D) * HbmEffectUtil.SHOCK_SPEED, 0.0D, 0.0D).yRot(angle);
            double x = getX() + offset.x;
            double z = getZ() + offset.z;
            int y = level().getHeight(Heightmap.Types.WORLD_SURFACE, Mth.floor(x) + 1, Mth.floor(z));
            cloudlets.add(new Cloudlet(Kind.DUST, new Vec3(x, y, z), angle, life, scale * 5.0F, scale * 2.0F, speed));
        }
    }

    private void spawnRing(float scale) {
        int life = Math.min(tickCount * tickCount + 200, lifetime() - tickCount + 200) * Math.max(1, (int) scale);
        float size = (float) Math.sqrt(scale) * 1.5F + tickCount * 0.0015F * scale;
        float growth = (float) Math.sqrt(scale) * 1.5F + tickCount * 0.0135F * scale;
        for (int i = 0; i < 2; i++) {
            cloudlets.add(new Cloudlet(Kind.RING, position().add(0.0D, coreHeight, 0.0D), randomAngle(), life, size, growth, 1.0D));
        }
    }

    private void condense(double range, float humidity, int height, int spread, float scale) {
        if (range <= 0.0D || getY() + range <= height || getY() - range >= height) {
            return;
        }
        int count = (int) (400.0F * humidity / spread);
        for (int i = 0; i < count; i++) {
            for (int j = 1; j < spread; j++) {
                float angle = randomAngle();
                double tilt = Math.acos((height - getY()) / range) + Math.toRadians(humidity * humidity * 90.0D * j * (0.1D * random.nextDouble() - 0.05D));
                Vec3 pos = position().add(new Vec3(0.0D, range, 0.0D).zRot((float) tilt).yRot(angle));
                int life = (int) ((20.0D + range / 10.0D) * (1.0D + random.nextDouble() * 0.1D));
                cloudlets.add(new Cloudlet(Kind.CONDENSATION, pos, angle, life, 4.5F * scale, 6.0F * scale, 1.0D));
            }
        }
    }

    private float randomAngle() {
        return random.nextFloat() * Mth.TWO_PI;
    }

    /** Everything slows down towards the end. */
    private double simulationSpeed() {
        int slowdown = lifetime() / 4;
        return tickCount <= slowdown ? 1.0D : Math.max(0.0D, 1.0D - (double) (tickCount - slowdown) / (lifetime() - slowdown));
    }

    private float opacity() {
        int fadeOut = lifetime() * 3 / 4;
        return tickCount <= fadeOut ? 1.0F : Math.max(0.0F, 1.0F - (float) (tickCount - fadeOut) / (lifetime() - fadeOut));
    }

    /** The ground shakes and it thunders as soon as the shock wave arrives. */
    private void shakePlayer() {
        for (Player player : level().players()) {
            double distance = player.distanceTo(this);
            double remaining = distance - tickCount * HbmEffectUtil.SHOCK_SPEED;
            if (!player.isLocalPlayer() || remaining < 0.0D || remaining >= HbmEffectUtil.SHOCK_SPEED) {
                continue;
            }
            float strength = scale() * 100.0F;
            level().playLocalSound(
                player.getX(), player.getY(), player.getZ(),
                SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.AMBIENT, strength, 0.8F + random.nextFloat() * 0.2F, false
            );
            int duration = (int) (SHAKE_TICKS * Math.min(1.5D, strength * strength / (distance * distance)));
            if (duration >= MIN_SHAKE_TICKS) {
                player.hurtTime = duration * 2;
                player.hurtDuration = duration;
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(SCALE, tag.getFloat("scale"));
        entityData.set(BALEFIRE, tag.getBoolean("balefire"));
        tickCount = tag.getInt("age");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("scale", scale());
        tag.putBoolean("balefire", isBalefire());
        tag.putInt("age", tickCount);
    }

    public enum Kind {
        /** Rises in the stem and circles around the ring of the cap. */
        SMOKE,
        /** The ring around the stem. */
        RING,
        CONDENSATION,
        /** Whirled up by the shock wave. */
        DUST
    }

    public final class Cloudlet {
        private final Kind kind;
        private final float angle;
        private final int life;
        private final float startSize;
        private final float growth;
        private final double speed;
        private final float reach;
        private final float shade;
        private Vec3 previous;
        private Vec3 current;
        private float previousGlow;
        private float glow;
        private int age;

        private Cloudlet(Kind kind, Vec3 pos, float angle, int life, float startSize, float growth, double speed) {
            RandomSource random = MushroomCloudEntity.this.random;
            this.kind = kind;
            this.current = pos;
            this.previous = pos;
            this.angle = angle;
            this.life = life;
            this.startSize = startSize;
            this.growth = growth;
            this.speed = speed;
            this.reach = 0.3F + random.nextFloat() * 0.7F;
            this.shade = 0.8F + random.nextFloat() * 0.2F;
            this.glow = glowAt(pos);
            this.previousGlow = glow;
        }

        /** @return false once it has faded */
        private boolean tick() {
            previous = current;
            previousGlow = glow;
            current = current.add(motion().scale(speed * simulationSpeed()));
            glow = glowAt(current);
            return ++age <= life;
        }

        private Vec3 motion() {
            Vec3 outwards = new Vec3(current.x - getX(), 0.0D, current.z - getZ());
            return switch (kind) {
                case SMOKE -> {
                    double distance = outwards.length();
                    double height = Mth.clamp((current.y - getY()) / coreHeight, 0.0D, 1.0D);
                    yield roll(distance, coreHeight, rollerSize * reach).scale(0.5D * height).add(lift(distance).scale(1.0D - height));
                }
                case RING -> roll(outwards.length(), coreHeight * 0.5D, rollerSize * reach * 0.25D).scale(0.25D);
                case CONDENSATION -> outwards.normalize().scale(0.125D * scale());
                case DUST -> outwards.normalize().scale(0.25D * scale());
            };
        }

        /** Towards the middle and up. */
        private Vec3 lift(double distance) {
            Vec3 target = MushroomCloudEntity.this.position().add(0.0D, convectionHeight, 0.0D);
            return target.subtract(current).normalize().scale(0.625D * Mth.clamp(1.0D - (distance - torusWidth), 0.0D, 1.0D));
        }

        /**
         * Circles around a ring, looked at as a flat cross-section and then turned to where the cloudlet is.
         *
         * @param distance from the axis of the cloud
         * @param height   of the ring above the explosion
         * @param radius   of the path around the ring
         */
        private Vec3 roll(double distance, double height, double radius) {
            if (distance > torusWidth * 2.0D) {
                return Vec3.ZERO;
            }
            Vec3 offset = new Vec3(distance - torusWidth, current.y - getY() - height, 0.0D);
            double excess = offset.length() / radius - 1.0D;
            if (Math.abs(excess) < 1.0E-4D) {
                excess = 1.0E-4D;
            }
            float turn = (float) ((1.0D - Math.exp(-excess)) * Math.PI * 0.5D);
            return offset.scale(1.0D / excess).zRot(turn).subtract(offset).normalize().yRot(angle);
        }

        /** Cloudlets shine brighter the closer they are to the hot core. */
        private float glowAt(Vec3 pos) {
            double reachOfHeat = kind == Kind.DUST ? heat * 3.0D : heat;
            return (float) (2.0D / Math.max(1.0D, pos.distanceToSqr(getX(), getY() + coreHeight, getZ()) / reachOfHeat));
        }

        public Kind kind() {
            return kind;
        }

        public Vec3 position(float partialTick) {
            return previous.lerp(current, partialTick);
        }

        /** From 0 for cold smoke to 2 for the fireball. */
        public float glow(float partialTick) {
            return Mth.lerp(partialTick, previousGlow, glow);
        }

        /** Makes cloudlets slightly different from each other. */
        public float shade() {
            return shade;
        }

        public float opacity() {
            float alpha = (1.0F - (float) age / life) * MushroomCloudEntity.this.opacity();
            return Mth.clamp(kind == Kind.CONDENSATION ? alpha * 0.25F : alpha, 0.0F, 1.0F);
        }

        public float size() {
            return startSize + growth * age / life;
        }
    }
}
