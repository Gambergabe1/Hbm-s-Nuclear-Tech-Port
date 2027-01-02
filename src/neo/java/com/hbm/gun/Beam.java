package com.hbm.gun;

import com.hbm.network.payload.BeamPayload;
import com.hbm.registry.HbmDamageTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Reaches its target at once.
 *
 * @param bounces   how many walls it is thrown back from; it goes into one that it meets head-on
 * @param pierces   whether it passes through creatures
 * @param splash    how far around its end it hurts creatures, in blocks
 * @param splinters whether it scatters behind the wall it goes into, where it does half the damage
 * @param growth    what its damage is multiplied by each time it hits without having missed in between
 * @param sways     whether it wanders around where the gun points
 * @param duration  for how many ticks it can be seen
 */
public record Beam(
    float damage,
    ResourceKey<DamageType> damageType,
    double range,
    int bounces,
    boolean pierces,
    double splash,
    boolean splinters,
    float growth,
    boolean sways,
    TextColor color,
    float width,
    int duration
) {
    static final Codec<Beam> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Ammunition.NON_NEGATIVE.fieldOf("damage").forGetter(Beam::damage),
        ResourceKey.codec(Registries.DAMAGE_TYPE).optionalFieldOf("damage_type", HbmDamageTypes.BULLET).forGetter(Beam::damageType),
        Codec.doubleRange(1.0D, 256.0D).optionalFieldOf("range", 100.0D).forGetter(Beam::range),
        Codec.intRange(0, 16).optionalFieldOf("bounces", 0).forGetter(Beam::bounces),
        Codec.BOOL.optionalFieldOf("pierces", false).forGetter(Beam::pierces),
        Codec.doubleRange(0.0D, 16.0D).optionalFieldOf("splash", 0.0D).forGetter(Beam::splash),
        Codec.BOOL.optionalFieldOf("splinters", false).forGetter(Beam::splinters),
        Codec.floatRange(1.0F, 2.0F).optionalFieldOf("growth", 1.0F).forGetter(Beam::growth),
        Codec.BOOL.optionalFieldOf("sways", false).forGetter(Beam::sways),
        TextColor.CODEC.optionalFieldOf("color", TextColor.fromRgb(0xFFFFFF)).forGetter(Beam::color),
        ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("width", 0.1F).forGetter(Beam::width),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", 5).forGetter(Beam::duration)
    ).apply(instance, Beam::new));

    private static final double HIT_MARGIN = 0.3D;
    /** Meets a wall head-on if it is at most this far from its normal. */
    private static final double HEAD_ON = Math.cos(Math.toRadians(20.0D));
    private static final double SPLINTER_LENGTH = 3.0D;
    private static final double SPLINTER_ANGLE = Math.toRadians(75.0D);

    /** Returns whether it has hit a creature. */
    public boolean shoot(LivingEntity shooter, InteractionHand hand, Vec3 muzzle, float amount) {
        ServerLevel level = (ServerLevel) shooter.level();
        Vec3 from = shooter.getEyePosition();
        Vec3 direction = sways ? sway(shooter, level.getGameTime()) : shooter.getLookAngle();
        List<List<Vec3>> paths = new ArrayList<>();
        List<Vec3> path = new ArrayList<>(List.of(muzzle));
        paths.add(path);
        Set<Entity> struck = new HashSet<>();
        for (int bounce = 0; bounce <= bounces; bounce++) {
            BlockHitResult wall = level.clip(new ClipContext(from, from.add(direction.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter));
            Vec3 end = wall.getLocation();
            List<Entity> targets = targets(level, shooter, from, end);
            if (!pierces && !targets.isEmpty()) {
                targets = List.of(targets.getFirst());
                end = targets.getFirst().getBoundingBox().inflate(HIT_MARGIN).clip(from, end).orElse(from);
            }
            for (Entity target : targets) {
                hurt(level, shooter, target, amount);
                struck.add(target);
            }
            path.add(end);
            boolean stopped = !pierces && !targets.isEmpty();
            if (stopped || wall.getType() == HitResult.Type.MISS) {
                break;
            }
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 3, 0.05D, 0.05D, 0.05D, 0.1D);
            Vec3 normal = Vec3.atLowerCornerOf(wall.getDirection().getNormal());
            if (-direction.dot(normal) >= HEAD_ON) {
                if (splinters) {
                    scatter(level, shooter, end, direction, amount * 0.5F, paths);
                }
                break;
            }
            direction = bounceOff(direction, wall.getDirection());
            from = end.add(direction.scale(0.01D));
        }
        Vec3 end = path.getLast();
        if (splash > 0.0D) {
            for (Entity target : level.getEntities(shooter, new AABB(end, end).inflate(splash), hittable(shooter))) {
                if (struck.add(target)) {
                    hurt(level, shooter, target, amount);
                }
            }
            level.sendParticles(ParticleTypes.CLOUD, end.x, end.y, end.z, 1, 0.0D, 0.0D, 0.0D, 0.02D);
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
            shooter, new BeamPayload(shooter.getId(), hand == InteractionHand.OFF_HAND, paths, color.getValue(), width, duration));
        return !struck.isEmpty();
    }

    private static Vec3 bounceOff(Vec3 direction, Direction side) {
        return switch (side.getAxis()) {
            case X -> new Vec3(-direction.x, direction.y, direction.z);
            case Y -> new Vec3(direction.x, -direction.y, direction.z);
            case Z -> new Vec3(direction.x, direction.y, -direction.z);
        };
    }

    private static Vec3 sway(LivingEntity shooter, long time) {
        float side = (Mth.sin(time * 1.2F) + Mth.sin(time * 0.8F - 10.0F) + Mth.sin(time + 10.0F)) / 9.0F;
        float height = (Mth.sin(time * 0.6F) + Mth.sin(time * 0.2F + 20.0F) + Mth.sin(time * 0.1F + 20.0F)) / 3.0F;
        return Vec3.directionFromRotation(shooter.getXRot() + height * 0.5F, shooter.getYRot() + side * 3.0F);
    }

    private static Predicate<Entity> hittable(LivingEntity shooter) {
        return entity -> entity != shooter && entity.isAlive() && !entity.isSpectator() && entity.isPickable() && !entity.isPassengerOfSameVehicle(shooter);
    }

    /** Nearest first. */
    private static List<Entity> targets(ServerLevel level, LivingEntity shooter, Vec3 from, Vec3 to) {
        List<Entity> targets = new ArrayList<>(level.getEntities(shooter, new AABB(from, to).inflate(1.0D), hittable(shooter).and(entity -> {
            AABB box = entity.getBoundingBox().inflate(HIT_MARGIN);
            return box.contains(from) || box.clip(from, to).isPresent();
        })));
        targets.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(from)));
        return targets;
    }

    private void scatter(ServerLevel level, LivingEntity shooter, Vec3 from, Vec3 direction, float amount, List<List<Vec3>> paths) {
        RandomSource random = level.random;
        Vec3 side = direction.cross(Math.abs(direction.y) > 0.9D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 up = side.cross(direction);
        int count = 3 + random.nextInt(5);
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * SPLINTER_ANGLE;
            double turn = random.nextDouble() * Math.PI * 2.0D;
            Vec3 path = direction.scale(Math.cos(angle))
                .add(side.scale(Math.sin(angle) * Math.cos(turn)))
                .add(up.scale(Math.sin(angle) * Math.sin(turn)))
                .scale(SPLINTER_LENGTH);
            Vec3 to = from.add(path);
            targets(level, shooter, from, to).stream().findFirst().ifPresent(target -> hurt(level, shooter, target, amount));
            paths.add(List.of(from, to));
        }
    }

    private void hurt(ServerLevel level, LivingEntity shooter, Entity target, float amount) {
        // A data pack may have taken it away.
        Holder<DamageType> type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(damageType)
            .map(holder -> (Holder<DamageType>) holder)
            .orElseGet(() -> level.damageSources().generic().typeHolder());
        target.invulnerableTime = 0;
        target.hurt(new DamageSource(type, shooter), amount);
    }
}
