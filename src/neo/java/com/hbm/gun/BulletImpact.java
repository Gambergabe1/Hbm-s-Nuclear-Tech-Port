package com.hbm.gun;

import com.hbm.api.energy.DrainableEnergyStorage;
import com.hbm.blockentity.EnergyCableBlockEntity;
import com.hbm.entity.effect.BlackHoleEntity;
import com.hbm.entity.effect.EnergySphereEntity;
import com.hbm.entity.effect.MushroomCloudEntity;
import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.entity.projectile.FallingStructureEntity;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.Freezing;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.energy.IEnergyStorage;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** What projectiles do when they hit something. */
public final class BulletImpact {
    private static final float MAX_HARDNESS = 120.0F;
    private static final float JOLT_DEPTH = 0.25F;
    private static final int SAFE_CLOUD = 15;
    private static final ExplosionDamageCalculator HARMLESS = new ExplosionDamageCalculator() {
        @Override
        public boolean shouldDamageEntity(net.minecraft.world.level.Explosion explosion, Entity entity) {
            return false;
        }
    };

    private BulletImpact() {
    }

    private static DamageSource damageSource(ServerLevel level, BulletEntity bullet) {
        return level.damageSources().source(HbmDamageTypes.BULLET, bullet, bullet.getOwner());
    }

    /** Hurts a creature. */
    public static void strike(ServerLevel level, BulletEntity bullet, Ammunition ammunition, Entity target) {
        Ammunition.Hit hit = ammunition.hit();
        float damage = bullet.damage(ammunition);
        if (damage > 0.0F) {
            target.hurt(damageSource(level, bullet), damage);
        }
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        if (hit.fire() > 0) {
            target.igniteForSeconds(hit.fire());
        }
        if (!(target instanceof LivingEntity living)) {
            return;
        }
        if (hit.cures()) {
            living.removeAllEffects();
        }
        hit.effects().forEach(effect -> effect.applyTo(living));
        if (hit.radiation() > 0.0F) {
            HbmEffectUtil.applyRadiation(living, hit.radiation());
        }
        if (hit.armorDamage() > 0) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                    living.getItemBySlot(slot).hurtAndBreak(hit.armorDamage(), living, slot);
                }
            }
        }
        if (hit.trueDamage() > 0.0F && living.isAlive()) {
            loseHealth(level, bullet, living, hit.trueDamage());
        }
        if (hit.killChance() > 0.0F && living.isAlive() && level.random.nextFloat() < hit.killChance()) {
            loseHealth(level, bullet, living, living.getHealth());
        }
        hit.drops().ifPresent(structure -> FallingStructureEntity.drop(level, structure, target.position()));
        if (hit.emptiesInventory() && living instanceof Player player) {
            player.getInventory().dropAll();
        }
    }

    private static void loseHealth(ServerLevel level, BulletEntity bullet, LivingEntity target, float amount) {
        target.setHealth(target.getHealth() - amount);
        if (target.isDeadOrDying()) {
            target.die(damageSource(level, bullet));
        }
    }

    /** @param block what it ran into, or where the creature it hit stands */
    public static void apply(ServerLevel level, BulletEntity bullet, Ammunition ammunition, Vec3 pos, BlockPos block) {
        BlockState state = level.getBlockState(block);
        apply(level, bullet, bullet.getOwner(), ammunition.impact(), ammunition.hit().fire() > 0, pos, block);
        breakBlock(level, bullet, ammunition.flight(), block, state);
    }

    /**
     * @param source what it comes from
     * @param owner  who is to blame
     * @param fire   whether it sets fire to its surroundings
     */
    public static void apply(ServerLevel level, Entity source, @Nullable Entity owner, Ammunition.Impact impact, boolean fire, Vec3 pos, BlockPos block) {
        if (fire) {
            light(level, BlockPos.containing(pos));
        }
        impact.particles().ifPresent(spray -> level.sendParticles(spray.type(), pos.x, pos.y, pos.z, spray.count(), 0.0D, 0.0D, 0.0D, spray.speed()));
        impact.burst().ifPresent(burst -> burst(level, source, burst, pos));
        impact.gas().ifPresent(gas -> release(level, owner, gas, pos));
        impact.barrage().ifPresent(barrage -> callDown(level, owner, barrage, pos));
        impact.explosion().ifPresent(explosion -> explode(level, source, owner, explosion, pos, fire));
        if (impact.emp() > 0) {
            drainMachines(level, pos, impact.emp());
        }
        if (impact.annihilates() > 0) {
            annihilate(level, block, impact.annihilates());
        }
        if (impact.shrapnel() > 0) {
            ExplosionLarge.spawnShrapnelShower(level, pos.x, pos.y, pos.z, 0.0D, 0.0D, 0.0D, impact.shrapnel(), 0.5D);
        }
        if (impact.jolt() > 0.0F) {
            ExplosionLarge.jolt(level, pos.x, pos.y, pos.z, source.getDeltaMovement(), impact.jolt(), JOLT_DEPTH);
        }
        if (impact.energySphere().radius() > 0) {
            EnergySphereEntity.detonate(level, pos, impact.energySphere().radius(), impact.energySphere().cleansing());
        }
        if (impact.nuclear() > 0) {
            level.playSound(null, pos.x, pos.y, pos.z, HbmSoundEvents.WEAPON_MUKE_EXPLOSION, SoundSource.HOSTILE, 15.0F, 1.0F);
            NuclearExplosionEntity.detonate(level, pos.add(0.0D, 0.5D, 0.0D), impact.nuclear(), true);
        } else if (impact.mushroomCloud()) {
            level.playSound(null, pos.x, pos.y, pos.z, HbmSoundEvents.WEAPON_MUKE_EXPLOSION, SoundSource.HOSTILE, 15.0F, 1.0F);
            MushroomCloudEntity.spawn(level, pos, SAFE_CLOUD);
        }
        impact.blackHole().ifPresent(hole -> BlackHoleEntity.open(level, pos, hole.size(), hole.kind()));
        if (impact.freezes() > 0) {
            Freezing.freeze(level, block, impact.freezes());
        }
        if (impact.lightning()) {
            LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
            bolt.setPos(pos);
            bolt.setCause(owner instanceof ServerPlayer player ? player : null);
            level.addFreshEntity(bolt);
        }
        impact.places().forEach(placement -> place(level, placement, BlockPos.containing(pos)));
    }

    private static void breakBlock(ServerLevel level, BulletEntity bullet, Ammunition.Flight flight, BlockPos pos, BlockState state) {
        float hardness = state.getDestroySpeed(level, pos);
        boolean glass = state.is(Tags.Blocks.GLASS_BLOCKS) || state.is(Tags.Blocks.GLASS_PANES);
        if (flight.breaksBlocks() && !state.isAir() && hardness >= 0.0F && hardness <= MAX_HARDNESS
            || flight.breaksGlass() && glass && level.getBlockState(pos) == state) {
            level.destroyBlock(pos, false, bullet);
        }
    }

    private static void place(ServerLevel level, Ammunition.Placement placement, BlockPos center) {
        int radius = placement.radius();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            if (pos.distSqr(center) > radius * radius || level.random.nextFloat() >= placement.chance()
                || !level.getBlockState(pos).canBeReplaced() || !level.getFluidState(pos).isEmpty()
                || placement.onGround() && level.getBlockState(pos.below()).canBeReplaced()) {
                continue;
            }
            BlockState state = placement.block().is(Blocks.FIRE) ? BaseFireBlock.getState(level, pos) : placement.block();
            if (state.canSurvive(level, pos)) {
                level.setBlockAndUpdate(pos, state);
            }
        }
    }

    private static void light(ServerLevel level, BlockPos pos) {
        List<BlockPos> candidates = new ArrayList<>(List.of(pos));
        for (Direction direction : Direction.values()) {
            candidates.add(pos.relative(direction));
        }
        for (BlockPos candidate : candidates) {
            if (level.random.nextInt(3) == 0 && level.isEmptyBlock(candidate) && BaseFireBlock.canBePlacedAt(level, candidate, Direction.UP)) {
                level.setBlockAndUpdate(candidate, BaseFireBlock.getState(level, candidate));
            }
        }
    }

    private static void explode(ServerLevel level, Entity source, @Nullable Entity owner, Ammunition.Explosion explosion, Vec3 pos, boolean fire) {
        level.explode(
            source,
            level.damageSources().explosion(source, owner),
            explosion.hurtsCreatures() ? null : HARMLESS,
            pos.x, pos.y, pos.z,
            explosion.radius(),
            fire,
            explosion.breaksBlocks() ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE
        );
        if (explosion.balefire()) {
            spreadBalefire(level, pos, explosion.radius());
        }
    }

    private static void spreadBalefire(ServerLevel level, Vec3 pos, float radius) {
        int reach = (int) Math.ceil(radius);
        BlockPos center = BlockPos.containing(pos);
        for (BlockPos target : BlockPos.betweenClosed(center.offset(-reach, -reach, -reach), center.offset(reach, reach, reach))) {
            if (target.distSqr(center) <= radius * radius && level.random.nextInt(3) == 0 && level.isEmptyBlock(target)
                && level.getBlockState(target.below()).isFaceSturdy(level, target.below(), Direction.UP)) {
                level.setBlockAndUpdate(target, HbmBlocks.BALEFIRE.get().defaultBlockState());
            }
        }
    }

    private static void burst(ServerLevel level, Entity source, Ammunition.Burst burst, Vec3 pos) {
        burst.sound().ifPresent(sound -> level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.HOSTILE, 5.0F, 0.9F + level.random.nextFloat() * 0.2F));
        if (burst.heat() > 0.0F) {
            HbmEffectUtil.radiate(level, pos, burst.radius(), 0.0F, burst.heat());
        }
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(burst.radius()), LivingEntity::isAlive)) {
            // Starts a little off the wall it hit.
            Vec3 from = pos.lerp(target.getEyePosition(), 0.05D);
            HitResult cover = level.clip(new ClipContext(from, target.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source));
            if (cover.getType() != HitResult.Type.MISS) {
                continue;
            }
            if (burst.fire() > 0) {
                target.igniteForSeconds(burst.fire());
            }
            burst.effects().forEach(effect -> effect.applyTo(target));
        }
    }

    public static void release(ServerLevel level, @Nullable Entity owner, Ammunition.GasCloud gas, Vec3 pos) {
        AreaEffectCloud cloud = new AreaEffectCloud(level, pos.x, pos.y, pos.z);
        if (owner instanceof LivingEntity living) {
            cloud.setOwner(living);
        }
        cloud.setRadius(gas.radius());
        cloud.setDuration(gas.duration());
        cloud.setWaitTime(0);
        cloud.setRadiusPerTick(-gas.radius() / gas.duration() / 2.0F);
        cloud.setPotionContents(new PotionContents(
            Optional.empty(),
            Optional.of(gas.color().getValue()),
            gas.effects().stream().map(effect -> new MobEffectInstance(effect.id(), effect.duration(), effect.amplifier())).toList()
        ));
        level.addFreshEntity(cloud);
    }

    private static void callDown(ServerLevel level, @Nullable Entity owner, Ammunition.Barrage barrage, Vec3 pos) {
        RandomSource random = level.random;
        for (int i = 0; i < barrage.count(); i++) {
            Vec3 from = pos.add(
                random.nextGaussian() * barrage.radius(),
                barrage.height() + random.nextDouble() * barrage.height() / 3.0D,
                random.nextGaussian() * barrage.radius()
            );
            fire(level, owner, barrage.ammo().value(), from, pos.subtract(from), barrage.speed(), barrage.spread());
        }
    }

    public static void split(ServerLevel level, BulletEntity bullet, Ammunition.Split split) {
        for (Ammunition.Payload payload : split.into()) {
            for (int i = 0; i < payload.count(); i++) {
                BulletEntity piece = new BulletEntity(level, bullet.getOwner(), payload.ammo().value(), Items.AIR, false);
                if (split.falls()) {
                    RandomSource random = level.random;
                    piece.launch(bullet.position(), new Vec3(random.nextGaussian() * split.spread(), -split.speed(), random.nextGaussian() * split.spread()));
                } else {
                    piece.launch(bullet.position(), bullet.getDeltaMovement(), split.speed(), split.spread());
                }
                level.addFreshEntity(piece);
            }
        }
    }

    public static void fire(ServerLevel level, @Nullable Entity owner, Item ammo, Vec3 from, Vec3 direction, float speed, float spread) {
        BulletEntity bullet = new BulletEntity(level, owner, ammo, Items.AIR, false);
        bullet.launch(from, direction, speed, spread);
        level.addFreshEntity(bullet);
    }

    public static void fire(
        ServerLevel level, @Nullable Entity owner, ResourceKey<Ammunition> projectile, Vec3 from, Vec3 direction, float speed, float spread
    ) {
        BulletEntity bullet = new BulletEntity(level, owner, projectile);
        bullet.launch(from, direction, speed, spread);
        level.addFreshEntity(bullet);
    }

    /** Takes all energy out of the machines around it, and turns some of them into scrap. */
    public static void drainMachines(ServerLevel level, Vec3 pos, int radius) {
        BlockPos center = BlockPos.containing(pos);
        List<BlockEntity> machines = new ArrayList<>();
        for (int x = center.getX() - radius >> 4; x <= center.getX() + radius >> 4; x++) {
            for (int z = center.getZ() - radius >> 4; z <= center.getZ() + radius >> 4; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk != null) {
                    chunk.getBlockEntities().values().stream().filter(machine -> machine.getBlockPos().distSqr(center) <= radius * radius).forEach(machines::add);
                }
            }
        }
        for (BlockEntity machine : machines) {
            if (drain(level, machine) && !(machine instanceof EnergyCableBlockEntity) && level.random.nextInt(5) == 0) {
                level.setBlockAndUpdate(machine.getBlockPos(), HbmBlocks.BLOCK_ELECTRICAL_SCRAP.get().defaultBlockState());
            }
        }
    }

    private static boolean drain(ServerLevel level, BlockEntity machine) {
        boolean powered = false;
        for (Direction side : Direction.values()) {
            IEnergyStorage storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, machine.getBlockPos(), machine.getBlockState(), machine, side);
            if (storage != null) {
                powered = true;
                if (storage instanceof DrainableEnergyStorage drainable) {
                    drainable.drain();
                } else {
                    while (storage.extractEnergy(Integer.MAX_VALUE, false) > 0) {
                        // Some storages only give away a little at a time.
                        continue;
                    }
                }
            }
        }
        return powered;
    }

    private static void annihilate(ServerLevel level, BlockPos center, int radius) {
        level.playSound(null, center, HbmSoundEvents.ENTITY_BOMB_DET, SoundSource.HOSTILE, 5.0F, 1.0F);
        ExplosionLarge.spawnParticles(level, center.getX() + 0.5D, center.getY() + 0.5D, center.getZ() + 0.5D, 5);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            BlockState state = level.getBlockState(pos);
            if (pos.distSqr(center) * 2.0D < radius * radius && !state.isAir() && state.getDestroySpeed(level, pos) >= 0.0F) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }
}
