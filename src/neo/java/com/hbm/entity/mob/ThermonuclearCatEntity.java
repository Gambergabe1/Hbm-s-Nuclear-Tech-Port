package com.hbm.entity.mob;

import com.hbm.api.entity.IRadiationImmune;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmItems;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OcelotAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** A cat that has survived a large nuclear explosion. Tame ones come in fifteen looks, of which the last five are twice as strong. */
public class ThermonuclearCatEntity extends Cat implements IRadiationImmune {
    public static final int SKINS = 16;
    private static final int COMMON_SKINS = 10;
    private static final float COMMON_CHANCE = 0.8F;
    private static final double AURA_RANGE = 16.0D;
    private static final int WILD_LIFETIME = 24000;
    private static final EntityDataAccessor<Integer> SKIN = SynchedEntityData.defineId(ThermonuclearCatEntity.class, EntityDataSerializers.INT);

    public ThermonuclearCatEntity(EntityType<? extends ThermonuclearCatEntity> type, Level level) {
        super(type, level);
        xpReward = 200;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Cat.createAttributes()
            .add(Attributes.MAX_HEALTH, 100.0D)
            .add(Attributes.ATTACK_DAMAGE, 10.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
            .add(Attributes.ARMOR, 10.0D)
            .add(Attributes.ARMOR_TOUGHNESS, 5.0D);
    }

    /** All cats and ocelots around an explosion become one of these. */
    public static void convertAround(ServerLevel level, Vec3 center, double radius) {
        for (Animal animal : level.getEntitiesOfClass(Animal.class, new AABB(center, center).inflate(radius), animal -> (animal instanceof Cat || animal instanceof Ocelot) && !(animal instanceof ThermonuclearCatEntity))) {
            if (animal.getEyePosition().distanceToSqr(center) < radius * radius) {
                convert(animal);
            }
        }
    }

    private static void convert(Animal animal) {
        int age = animal.getAge();
        TamableAnimal pet = animal instanceof TamableAnimal tamable && tamable.isTame() ? tamable : null;
        ThermonuclearCatEntity cat = animal.convertTo(HbmEntityTypes.ENTITY_THERMO_CAT.get(), false);
        if (cat == null) {
            return;
        }
        cat.setAge(age);
        if (pet != null) {
            cat.setOwnerUUID(pet.getOwnerUUID());
            cat.setTame(true, true);
            cat.setOrderedToSit(pet.isOrderedToSit());
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SKIN, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, new TemptGoal(this, TEMPT_SPEED_MOD, ThermonuclearCatEntity::isTreat, true));
        goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0D, 20.0F, 5.0F));
        goalSelector.addGoal(6, new CatSitOnBlockGoal(this, WALK_SPEED_MOD));
        goalSelector.addGoal(7, new LeapAtTargetGoal(this, 0.3F));
        goalSelector.addGoal(8, new OcelotAttackGoal(this));
        goalSelector.addGoal(9, new BreedGoal(this, WALK_SPEED_MOD));
        goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, WALK_SPEED_MOD, 1.0E-5F));
        goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 10.0F));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Monster.class, 10, false, false, null));
    }

    private static boolean isTreat(ItemStack stack) {
        return stack.is(HbmItems.BILLET_NUCLEAR_WASTE.get());
    }

    /** Waste tames it, and balefire makes more of it. */
    @Override
    public boolean isFood(ItemStack stack) {
        return isTame() ? stack.is(HbmItems.POWDER_BALEFIRE.get()) : isTreat(stack);
    }

    @Override
    protected void applyTamingSideEffects() {
        if (isTame() && getSkin() == 0) {
            setSkin(rollSkin(random));
        }
        updateStrength();
        setHealth(getMaxHealth());
    }

    private static int rollSkin(RandomSource random) {
        return random.nextFloat() < COMMON_CHANCE ? 1 + random.nextInt(COMMON_SKINS) : 1 + COMMON_SKINS + random.nextInt(SKINS - 1 - COMMON_SKINS);
    }

    /** Zero for wild ones. */
    public int getSkin() {
        return entityData.get(SKIN);
    }

    public void setSkin(int skin) {
        entityData.set(SKIN, Mth.clamp(skin, 0, SKINS - 1));
        updateStrength();
    }

    public boolean isLegendary() {
        return getSkin() > COMMON_SKINS;
    }

    private void updateStrength() {
        double factor = isLegendary() ? 2.0D : 1.0D;
        set(Attributes.MAX_HEALTH, (isBaby() ? 10.0D : 100.0D) * factor);
        set(Attributes.ATTACK_DAMAGE, (isBaby() ? 4.0D : 10.0D) * factor);
        set(Attributes.ARMOR, 10.0D * factor);
        set(Attributes.ARMOR_TOUGHNESS, 5.0D * factor);
        setHealth(Math.min(getHealth(), getMaxHealth()));
    }

    private void set(Holder<Attribute> attribute, double value) {
        AttributeInstance instance = getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        updateStrength();
        setHealth(getMaxHealth());
    }

    @Nullable
    @Override
    public ThermonuclearCatEntity getBreedOffspring(ServerLevel level, AgeableMob other) {
        ThermonuclearCatEntity kitten = HbmEntityTypes.ENTITY_THERMO_CAT.get().create(level);
        if (kitten != null && isTame()) {
            kitten.setOwnerUUID(getOwnerUUID());
            kitten.setSkin(getSkin());
            kitten.setTame(true, true);
        }
        return kitten;
    }

    @Override
    public boolean canMate(Animal other) {
        return other instanceof ThermonuclearCatEntity && super.canMate(other);
    }

    @Override
    public void aiStep() {
        if (level() instanceof ServerLevel level && isAlive()) {
            HbmEffectUtil.radiate(level, position(), AURA_RANGE, (isBaby() ? 2.0F : 20.0F) * (isLegendary() ? 2.0F : 1.0F), 0.0F);
        }
        super.aiStep();
    }

    @Override
    protected Component getTypeName() {
        return isTame() ? Component.translatable(getType().getDescriptionId() + "_tamed") : super.getTypeName();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !isTame() && tickCount > WILD_LIFETIME;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("skin", getSkin());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        // Before the rest, since reading that it is tame would give it a new one.
        setSkin(tag.getInt("skin"));
        super.readAdditionalSaveData(tag);
    }
}
