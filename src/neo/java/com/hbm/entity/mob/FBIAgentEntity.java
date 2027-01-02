package com.hbm.entity.mob;

import com.hbm.entity.ai.ApproachPlayersGoal;
import com.hbm.entity.ai.BreakThroughGoal;
import com.hbm.gun.Ammunition;
import com.hbm.gun.BulletImpact;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

import javax.annotation.Nullable;

/** Breaks into bases, to smash machines and burn whatever lies around. */
public class FBIAgentEntity extends Monster implements RangedAttackMob {
    private static final ResourceKey<Ammunition> BULLET = Ammunition.projectile("agent_bullet");
    private static final ResourceKey<Ammunition> PELLET = Ammunition.projectile("agent_pellet");
    private static final int PELLETS = 7;
    private static final int RAID_INTERVAL = 40;
    private static final double RAID_REACH = 2.0D;
    private static final double BURN_RANGE = 1.5D;
    private static final int ARMOR_CHANCE = 5;

    public FBIAgentEntity(EntityType<? extends FBIAgentEntity> type, Level level) {
        super(type, level);
        if (getNavigation() instanceof GroundPathNavigation navigation) {
            navigation.setCanOpenDoors(true);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.3D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
            .add(Attributes.ARMOR, 20.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BreakThroughGoal(this));
        goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0D, 20, 25, 15.0F));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0D, true));
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0D));
        goalSelector.addGoal(6, new ApproachPlayersGoal(this, 100.0D, 16.0D, 1.0D));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        // Walls do not help.
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data) {
        populateDefaultEquipmentSlots(level.getRandom(), difficulty);
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(random.nextBoolean() ? HbmItems.GUN_REVOLVER_NOPIP.get() : HbmItems.GUN_KS23.get()));
        if (level().dimension() != Level.OVERWORLD) {
            wear(HbmItems.PAA_HELMET.get(), HbmItems.PAA_PLATE.get(), HbmItems.PAA_LEGS.get(), HbmItems.PAA_BOOTS.get());
        } else if (random.nextInt(ARMOR_CHANCE) == 0) {
            wear(HbmItems.SECURITY_HELMET.get(), HbmItems.SECURITY_PLATE.get(), HbmItems.SECURITY_LEGS.get(), HbmItems.SECURITY_BOOTS.get());
        }
    }

    private void wear(ItemLike helmet, ItemLike chestplate, ItemLike leggings, ItemLike boots) {
        setItemSlot(EquipmentSlot.HEAD, new ItemStack(helmet));
        setItemSlot(EquipmentSlot.CHEST, new ItemStack(chestplate));
        setItemSlot(EquipmentSlot.LEGS, new ItemStack(leggings));
        setItemSlot(EquipmentSlot.FEET, new ItemStack(boots));
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return super.isInvulnerableTo(source) || source.getEntity() instanceof FBIAgentEntity;
    }

    /** They come prepared. */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (!level().isClientSide && getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            setItemSlot(EquipmentSlot.HEAD, new ItemStack(HbmItems.GAS_MASK_M65.get()));
        }
        return false;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        if (getMainHandItem().is(HbmItems.GUN_REVOLVER_NOPIP.get())) {
            shoot(level, target, BULLET, 1, HbmSoundEvents.WEAPON_REVOLVER_SHOOT_ALT);
        } else if (getMainHandItem().is(HbmItems.GUN_KS23.get())) {
            shoot(level, target, PELLET, PELLETS, HbmSoundEvents.WEAPON_SHOTGUN_SHOOT);
        }
    }

    private void shoot(ServerLevel level, LivingEntity target, ResourceKey<Ammunition> projectile, int count, SoundEvent sound) {
        Vec3 from = getEyePosition();
        Ammunition ammunition = level.registryAccess().registryOrThrow(Ammunition.PROJECTILES).getOrThrow(projectile);
        for (int i = 0; i < count; i++) {
            BulletImpact.fire(level, this, projectile, from, target.getBoundingBox().getCenter().subtract(from), 1.0F, ammunition.flight().spread());
        }
        playSound(sound, 1.0F, 1.0F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level() instanceof ServerLevel level && isAlive() && tickCount % RAID_INTERVAL == 0) {
            raid(level);
        }
    }

    private void raid(ServerLevel level) {
        if (EventHooks.canEntityGrief(level, this)) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            Vec3 from = position().add(0.0D, 0.5D + random.nextFloat(), 0.0D);
            Vec3 to = from.add(Mth.cos(angle) * RAID_REACH, 0.0D, Mth.sin(angle) * RAID_REACH);
            BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() == HitResult.Type.BLOCK && level.getBlockState(hit.getBlockPos()).is(HbmTags.RAIDED)) {
                level.destroyBlock(hit.getBlockPos(), false, this);
            }
        }
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(BURN_RANGE))) {
            item.igniteForSeconds(10.0F);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
