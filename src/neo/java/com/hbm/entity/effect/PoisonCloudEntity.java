package com.hbm.entity.effect;

import com.hbm.armor.HbmHazardClass;
import com.hbm.block.gas.ChlorineGasBlock;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmMobEffects;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A puff of something that should not be breathed in. */
public class PoisonCloudEntity extends Entity {
    /** How often vents make one. */
    public static final int SPAWN_INTERVAL = 4;
    public static final int FRAMES = 8;
    private static final EntityDataAccessor<Byte> KIND = SynchedEntityData.defineId(PoisonCloudEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> FRAME = SynchedEntityData.defineId(PoisonCloudEntity.class, EntityDataSerializers.BYTE);
    private static final int STEPS = 4;
    /** How often it harms what is near, in ticks on average. */
    private static final int HARM_INTERVAL = 12;
    private static final double REACH = 4.0D;

    /** They are never quite still. */
    private static final double DRIFT = 0.01D;

    private int age;
    private int lifetime = 1;

    public enum Kind {
        CHLORINE("chlorine", 700, 100, 0.76D),
        CORROSIVE("cloud", 900, 300, 0.76D),
        PINK("pc", 900, 300, 0.76D),
        /** From geysers. It falls down and kills the ground it lands on. */
        ORANGE("orange", 900, 300, 0.86D);

        private final String texture;
        private final int lifetime;
        private final int variance;
        private final double drag;

        Kind(String texture, int lifetime, int variance, double drag) {
            this.texture = texture;
            this.lifetime = lifetime;
            this.variance = variance;
            this.drag = drag;
        }

        public String texture() {
            return texture;
        }
    }

    public PoisonCloudEntity(EntityType<? extends PoisonCloudEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public static void release(ServerLevel level, Vec3 pos, Vec3 motion, Kind kind) {
        PoisonCloudEntity cloud = new PoisonCloudEntity(HbmEntityTypes.POISON_CLOUD.get(), level);
        cloud.setPos(pos);
        cloud.setDeltaMovement(motion.add(level.random.nextGaussian() * DRIFT, DRIFT, level.random.nextGaussian() * DRIFT));
        cloud.entityData.set(KIND, (byte) kind.ordinal());
        cloud.lifetime = kind.lifetime + level.random.nextInt(kind.variance + 1);
        level.addFreshEntity(cloud);
    }

    public Kind kind() {
        return Kind.values()[Mth.clamp(entityData.get(KIND), 0, Kind.values().length - 1)];
    }

    /** How thin it is already, from 0 to {@link #FRAMES} - 1. */
    public int frame() {
        return Mth.clamp(entityData.get(FRAME), 0, FRAMES - 1);
    }

    @Override
    public void tick() {
        super.tick();
        Kind kind = kind();
        if (level() instanceof ServerLevel level) {
            if (++age >= lifetime) {
                discard();
                return;
            }
            entityData.set(FRAME, (byte) (age * FRAMES / lifetime));
            if (random.nextInt(HARM_INTERVAL) == 0) {
                harm(level, kind);
            }
        }
        Vec3 motion = getDeltaMovement().scale(kind.drag);
        if (kind == Kind.ORANGE) {
            motion = motion.add(0.0D, -0.1D, 0.0D);
        } else if (level().isRainingAt(blockPosition())) {
            motion = motion.add(0.0D, -0.01D, 0.0D);
        }
        setDeltaMovement(motion);
        Vec3 step = motion.scale(1.0D / STEPS);
        for (int i = 0; i < STEPS; i++) {
            Vec3 from = position();
            Vec3 to = from.add(step);
            BlockPos pos = BlockPos.containing(to);
            BlockState state = level().getBlockState(pos);
            if (kind == Kind.ORANGE ? !state.isAir() : state.isCollisionShapeFullBlock(level(), pos)) {
                setDeltaMovement(Vec3.ZERO);
                if (level() instanceof ServerLevel level) {
                    hit(level, kind, pos, BlockPos.containing(from));
                }
                return;
            }
            setPos(to);
        }
    }

    private void hit(ServerLevel level, Kind kind, BlockPos wall, BlockPos last) {
        if (kind == Kind.ORANGE) {
            discard();
            for (BlockPos target : BlockPos.betweenClosed(wall.offset(-1, -1, -1), wall.offset(1, 1, 1))) {
                BlockState dead = EnergySphereEntity.cleanse(level.getBlockState(target), random);
                if (dead != null) {
                    level.setBlockAndUpdate(target, dead);
                }
            }
        } else if (random.nextInt(5) != 0) {
            discard();
            BlockState residue = HbmBlocks.RESIDUE.get().defaultBlockState();
            if (kind == Kind.CORROSIVE && level.getBlockState(last).canBeReplaced() && level.getFluidState(last).isEmpty() && residue.canSurvive(level, last)) {
                level.setBlockAndUpdate(last, residue);
            }
        }
    }

    private void harm(ServerLevel level, Kind kind) {
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(REACH + 1.0D))) {
            if (victim.getEyePosition().distanceTo(position()) >= REACH || victim instanceof Player player && (player.isCreative() || player.isSpectator())) {
                continue;
            }
            switch (kind) {
                case CHLORINE, ORANGE -> ChlorineGasBlock.poison(victim, HbmHazardClass.NERVE_AGENT);
                case CORROSIVE -> {
                    corrode(victim, 5);
                    if (victim.hasEffect(HbmMobEffects.TAINT)) {
                        victim.removeEffect(HbmMobEffects.TAINT);
                    } else if (!HbmEffectUtil.isProtectedFrom(victim, HbmHazardClass.BACTERIA)) {
                        victim.hurt(level.damageSources().source(HbmDamageTypes.CLOUD), 3.0F);
                    }
                }
                case PINK -> {
                    corrode(victim, 25);
                    if (!HbmEffectUtil.isProtectedFrom(victim, HbmHazardClass.BACTERIA) || !HbmEffectUtil.isProtectedFrom(victim, HbmHazardClass.SAND)) {
                        victim.hurt(level.damageSources().source(HbmDamageTypes.PINK_CLOUD), 5.0F);
                    }
                }
            }
        }
    }

    private static void corrode(LivingEntity victim, int damage) {
        if (victim instanceof Player && !HbmEffectUtil.isProtectedFrom(victim, HbmHazardClass.GAS_CORROSIVE)) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                    victim.getItemBySlot(slot).hurtAndBreak(damage, victim, slot);
                }
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, (byte) 0);
        builder.define(FRAME, (byte) 0);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(KIND, tag.getByte("Kind"));
        age = tag.getInt("Age");
        lifetime = Math.max(tag.getInt("Lifetime"), 1);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putByte("Kind", entityData.get(KIND));
        tag.putInt("Age", age);
        tag.putInt("Lifetime", lifetime);
    }
}
