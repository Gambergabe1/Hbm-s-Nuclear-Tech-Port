package com.hbm.missile;

import com.hbm.entity.effect.BalefireExplosionEntity;
import com.hbm.entity.effect.HeatWaveEntity;
import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.gun.Ammunition;
import com.hbm.gun.BulletImpact;
import com.hbm.util.HbmEffectUtil;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

/**
 * What happens where a missile comes down.
 *
 * @param blast  an explosion that digs a crater
 * @param ignites radius in which everything that burns is on fire, in blocks
 * @param burns  radius in which everything is on fire, in blocks
 * @param heat   a wave of heat or cold that changes the land
 * @param builds what it puts there, one after the other
 * @param impact everything else, the same that ammunition can do
 */
public record Warhead(Optional<Blast> blast, int ignites, int burns, Optional<Heat> heat, List<Cube> builds, Ammunition.Impact impact) {
    public static final Warhead NONE = new Warhead(Optional.empty(), 0, 0, Optional.empty(), List.of(), Ammunition.Impact.NOTHING);
    private static final Codec<Integer> RADIUS = Codec.intRange(0, 64);
    public static final Codec<Warhead> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Blast.CODEC.optionalFieldOf("blast").forGetter(Warhead::blast),
        RADIUS.optionalFieldOf("ignites", 0).forGetter(Warhead::ignites),
        RADIUS.optionalFieldOf("burns", 0).forGetter(Warhead::burns),
        Heat.CODEC.optionalFieldOf("heat").forGetter(Warhead::heat),
        Cube.CODEC.listOf().optionalFieldOf("builds", List.of()).forGetter(Warhead::builds),
        Ammunition.Impact.CODEC.optionalFieldOf("impact", Ammunition.Impact.NOTHING).forGetter(Warhead::impact)
    ).apply(instance, Warhead::new));
    /** How far apart the explosions of a penetrating warhead are, in blocks. */
    private static final int PENETRATION_STEP = 3;
    private static final float FIRE_PER_RADIUS = 20.0F;

    /**
     * @param fallout       whether it leaves radiation behind
     * @param fire          whether it sets creatures on fire
     * @param mushroomCloud whether one can see it from afar
     * @param balefire      whether it is a balefire bomb, which has its own kind of crater, fallout and cloud
     * @param depth         how deep it goes before it is done, in blocks
     */
    public record Blast(int radius, boolean fallout, boolean fire, boolean mushroomCloud, boolean balefire, int depth) {
        private static final Codec<Blast> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 1000).fieldOf("radius").forGetter(Blast::radius),
            Codec.BOOL.optionalFieldOf("fallout", false).forGetter(Blast::fallout),
            Codec.BOOL.optionalFieldOf("fire", false).forGetter(Blast::fire),
            Codec.BOOL.optionalFieldOf("mushroom_cloud", false).forGetter(Blast::mushroomCloud),
            Codec.BOOL.optionalFieldOf("balefire", false).forGetter(Blast::balefire),
            Codec.intRange(0, 100).optionalFieldOf("depth", 0).forGetter(Blast::depth)
        ).apply(instance, Blast::new));
    }

    /** @param cold whether everything freezes instead */
    public record Heat(int radius, boolean cold) {
        private static final Codec<Heat> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 128).fieldOf("radius").forGetter(Heat::radius),
            Codec.BOOL.optionalFieldOf("cold", false).forGetter(Heat::cold)
        ).apply(instance, Heat::new));
    }

    /** @param reach how many blocks in each direction; none means a single one */
    public record Cube(BlockState block, int reach) {
        private static final Codec<Cube> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockState.CODEC.fieldOf("block").forGetter(Cube::block),
            Codec.intRange(0, 16).optionalFieldOf("reach", 0).forGetter(Cube::reach)
        ).apply(instance, Cube::new));
    }

    /** @param motion where it was going */
    public void goOff(ServerLevel level, Entity source, Vec3 pos, Vec3 motion) {
        BlockPos block = BlockPos.containing(pos);
        blast.ifPresent(explosion -> explode(level, pos, motion, explosion));
        BulletImpact.apply(level, source, null, impact, false, pos, block);
        heat.ifPresent(wave -> HeatWaveEntity.start(level, pos, wave.radius(), wave.cold()));
        if (ignites > 0) {
            spreadFire(level, block, ignites, false);
        }
        if (burns > 0) {
            spreadFire(level, block, burns, true);
        }
        for (Cube cube : builds) {
            int reach = cube.reach();
            for (BlockPos target : BlockPos.betweenClosed(block.offset(-reach, -reach, -reach), block.offset(reach, reach, reach))) {
                if (level.getBlockState(target).getDestroySpeed(level, target) >= 0.0F) {
                    level.setBlockAndUpdate(target, cube.block());
                }
            }
        }
    }

    private static void explode(ServerLevel level, Vec3 pos, Vec3 motion, Blast blast) {
        if (blast.balefire()) {
            BalefireExplosionEntity.detonate(level, pos, blast.radius());
            return;
        }
        Vec3 direction = motion.lengthSqr() > 1.0E-6D ? motion.normalize() : new Vec3(0.0D, -1.0D, 0.0D);
        for (int depth = 0; depth <= blast.depth(); depth += PENETRATION_STEP) {
            NuclearExplosionEntity.detonate(level, pos.add(direction.scale(depth)), blast.radius(), blast.fallout(), blast.mushroomCloud() && depth == 0);
        }
        if (blast.fire()) {
            HbmEffectUtil.radiate(level, pos, blast.radius(), 0.0F, blast.radius() * FIRE_PER_RADIUS);
        }
        if (!blast.mushroomCloud()) {
            ExplosionLarge.spawnParticles(level, pos.x, pos.y + 2.0D, pos.z, ExplosionLarge.cloudFunction(blast.radius()));
            ExplosionLarge.spawnRubble(level, pos.x, pos.y + 2.0D, pos.z, ExplosionLarge.rubbleFunction(blast.radius()));
            ExplosionLarge.spawnShrapnels(level, pos.x, pos.y + 2.0D, pos.z, ExplosionLarge.shrapnelFunction(blast.radius()));
        }
    }

    private static void spreadFire(ServerLevel level, BlockPos center, int radius, boolean everywhere) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            BlockPos below = pos.below();
            if (pos.distSqr(center) < radius * radius && level.isEmptyBlock(pos) && (everywhere
                ? level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
                : level.getBlockState(below).isFlammable(level, below, Direction.UP))) {
                level.setBlock(pos, BaseFireBlock.getState(level, pos), Block.UPDATE_ALL);
            }
        }
    }
}
