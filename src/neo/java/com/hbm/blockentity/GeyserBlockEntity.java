package com.hbm.blockentity;

import com.hbm.block.gas.GeyserBlock;
import com.hbm.entity.effect.PoisonCloudEntity;
import com.hbm.entity.projectile.VolcanicBombEntity;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class GeyserBlockEntity extends BlockEntity {
    private static final double RANGE = 32.0D;
    /** How many clouds or rocks may be around before it stops making more. */
    private static final int LIMIT = 25;
    private static final int DROP_LIFE = 80;

    private int timer;
    /** The fountain, which is only there on the client. */
    private final List<Drop> drops = new ArrayList<>();

    private static final class Drop {
        private Vec3 pos;
        private Vec3 motion;
        private int age;

        private Drop(Vec3 pos, Vec3 motion) {
            this.pos = pos;
            this.motion = motion;
        }
    }

    public GeyserBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.GEYSER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GeyserBlockEntity geyser) {
        if (!level.isEmptyBlock(pos.above()) || !(state.getBlock() instanceof GeyserBlock block)) {
            return;
        }
        boolean active = state.getValue(GeyserBlock.ACTIVE);
        if (--geyser.timer <= 0) {
            active = !active;
            geyser.timer = block.kind().duration(active, level.random);
            level.setBlock(pos, state.setValue(GeyserBlock.ACTIVE, active), Block.UPDATE_CLIENTS);
        }
        if (active) {
            geyser.erupt((ServerLevel) level, block.kind());
        }
    }

    private void erupt(ServerLevel level, GeyserBlock.Kind kind) {
        RandomSource random = level.random;
        Vec3 mouth = worldPosition.getCenter().add(0.0D, 1.0D, 0.0D);
        switch (kind) {
            case CHLORINE -> {
                if (isCrowded(level, mouth, PoisonCloudEntity.class)) {
                    return;
                }
                for (int i = 0; i < 3; i++) {
                    PoisonCloudEntity.release(level, mouth,
                        new Vec3(random.nextGaussian() * 0.45D, Math.min(timer * 0.3D, 30.0D), random.nextGaussian() * 0.45D), PoisonCloudEntity.Kind.ORANGE);
                }
            }
            case VAPOR -> {
                for (LivingEntity bather : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition.above()).inflate(0.5D, 0.0D, 0.5D))) {
                    bather.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 0));
                }
            }
            case NETHER -> {
                if (random.nextInt(3) == 0 && level.hasNearbyAlivePlayer(mouth.x, mouth.y, mouth.z, RANGE) && !isCrowded(level, mouth, VolcanicBombEntity.class)) {
                    VolcanicBombEntity.launchRock(level, mouth,
                        new Vec3(random.nextGaussian() * 0.05D, 0.5D + random.nextDouble() * timer * 0.01D, random.nextGaussian() * 0.05D));
                }
                for (Entity victim : level.getEntities(null, new AABB(worldPosition.above()).expandTowards(0.0D, 1.0D, 0.0D))) {
                    if (!(victim instanceof VolcanicBombEntity)) {
                        victim.igniteForSeconds(3.0F);
                    }
                }
            }
            case WATER -> {
            }
        }
    }

    private static boolean isCrowded(ServerLevel level, Vec3 center, Class<? extends Entity> type) {
        return level.getEntitiesOfClass(type, new AABB(center, center).inflate(RANGE)).size() >= LIMIT;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, GeyserBlockEntity geyser) {
        if (!(state.getBlock() instanceof GeyserBlock block) || block.kind() != GeyserBlock.Kind.WATER && block.kind() != GeyserBlock.Kind.NETHER) {
            return;
        }
        RandomSource random = level.random;
        Vec3 mouth = pos.getCenter().add(0.0D, 0.6D, 0.0D);
        if (block.kind() == GeyserBlock.Kind.NETHER) {
            if (state.getValue(GeyserBlock.ACTIVE) && level.isEmptyBlock(pos.above())) {
                for (int i = 0; i < 3; i++) {
                    level.addParticle(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, random.nextGaussian() * 0.05D, 0.2D + random.nextDouble() * 0.2D, random.nextGaussian() * 0.05D);
                }
                level.addParticle(ParticleTypes.LARGE_SMOKE, mouth.x, mouth.y + 1.0D, mouth.z, random.nextGaussian() * 0.02D, 0.15D, random.nextGaussian() * 0.02D);
            }
            return;
        }
        if (state.getValue(GeyserBlock.ACTIVE) && level.isEmptyBlock(pos.above())) {
            geyser.drops.add(new Drop(mouth, new Vec3(random.nextGaussian() * 0.35D, 2.0D, random.nextGaussian() * 0.35D)));
        }
        geyser.drops.removeIf(drop -> {
            drop.pos = drop.pos.add(drop.motion);
            drop.motion = drop.motion.scale(0.99D).add(0.0D, -0.03D, 0.0D);
            level.addAlwaysVisibleParticle(ParticleTypes.CLOUD, true, drop.pos.x, drop.pos.y, drop.pos.z, drop.motion.x * 0.25D, drop.motion.y * 0.25D, drop.motion.z * 0.25D);
            BlockPos at = BlockPos.containing(drop.pos);
            boolean landed = drop.age > 5 && !level.getBlockState(at).getCollisionShape(level, at).isEmpty();
            if (landed) {
                for (int i = 0; i < 5; i++) {
                    level.addParticle(ParticleTypes.SPLASH, drop.pos.x, at.getY() + 1.1D, drop.pos.z, 0.0D, 0.0D, 0.0D);
                }
            }
            return ++drop.age > DROP_LIFE || landed;
        });
    }
}
