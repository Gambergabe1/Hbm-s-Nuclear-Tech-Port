package com.hbm.registry;

import com.hbm.entity.effect.FallingSatelliteEntity;
import com.hbm.entity.effect.HeatWaveEntity;
import com.hbm.entity.effect.OrbitalStrikeEntity;
import com.hbm.entity.effect.PoisonCloudEntity;
import com.hbm.entity.effect.SatelliteImpactEntity;
import com.hbm.entity.mob.BallsOTronEntity;
import com.hbm.entity.mob.DuckEntity;
import com.hbm.entity.mob.FBIAgentEntity;
import com.hbm.entity.mob.HunterChopperEntity;
import com.hbm.entity.mob.MartianShipEntity;
import com.hbm.entity.mob.MaskManEntity;
import com.hbm.entity.mob.QuackosEntity;
import com.hbm.entity.mob.RadiationBeastEntity;
import com.hbm.entity.mob.TaintCrabEntity;
import com.hbm.entity.mob.TeslaCrabEntity;
import com.hbm.entity.mob.ThermonuclearCatEntity;
import com.hbm.entity.projectile.BomberEntity;
import com.hbm.entity.projectile.BombletEntity;
import com.hbm.entity.projectile.CargoRocketEntity;
import com.hbm.entity.projectile.CarrierRocketEntity;
import com.hbm.entity.projectile.DeliveryRocketEntity;
import com.hbm.entity.projectile.FireworkLetterEntity;
import com.hbm.entity.projectile.MeteorEntity;
import com.hbm.entity.projectile.MissileEntity;
import com.hbm.entity.projectile.RocketBoosterEntity;
import com.hbm.entity.projectile.SoyuzCapsuleEntity;
import com.hbm.entity.projectile.SoyuzEntity;
import com.hbm.entity.projectile.VolcanicBombEntity;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.entity.projectile.FallingStructureEntity;
import com.hbm.HbmNuclearTech;
import com.hbm.entity.effect.BalefireExplosionEntity;
import com.hbm.entity.effect.BlackHoleEntity;
import com.hbm.entity.effect.BuriedFalloutEntity;
import com.hbm.entity.effect.EnergySphereEntity;
import com.hbm.entity.effect.FalloutEntity;
import com.hbm.entity.effect.MushroomCloudEntity;
import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.entity.mob.CyberCrabEntity;
import com.hbm.entity.mob.GlowingOneEntity;
import com.hbm.entity.mob.NuclearCreeperEntity;
import com.hbm.entity.mob.TaintedCreeperEntity;
import com.hbm.entity.projectile.AAShellEntity;
import com.hbm.entity.projectile.ChopperMineEntity;
import com.hbm.entity.projectile.FallingNukeEntity;
import com.hbm.entity.projectile.GrenadeEntity;
import com.hbm.entity.projectile.RocketEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HbmEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
        DeferredRegister.create(Registries.ENTITY_TYPE, HbmNuclearTech.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<GlowingOneEntity>> ENTITY_GLOWING_ONE = ENTITY_TYPES.register(
        "entity_glowing_one",
        () -> EntityType.Builder.of(GlowingOneEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.95F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("entity_glowing_one")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<NuclearCreeperEntity>> ENTITY_NUCLEAR_CREEPER = ENTITY_TYPES.register(
        "entity_nuclear_creeper",
        () -> EntityType.Builder.of(NuclearCreeperEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("entity_nuclear_creeper")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<TaintedCreeperEntity>> ENTITY_TAINTED_CREEPER = ENTITY_TYPES.register(
        "entity_tainted_creeper",
        () -> EntityType.Builder.of(TaintedCreeperEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.7F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("entity_tainted_creeper")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<CyberCrabEntity>> ENTITY_CYBER_CRAB = ENTITY_TYPES.register(
        "entity_cyber_crab",
        () -> EntityType.Builder.of(CyberCrabEntity::new, MobCategory.MONSTER)
            .sized(0.5F, 0.4F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("entity_cyber_crab")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<TeslaCrabEntity>> ENTITY_TESLA_CRAB = ENTITY_TYPES.register(
        "entity_tesla_crab",
        () -> EntityType.Builder.of(TeslaCrabEntity::new, MobCategory.MONSTER)
            .sized(0.75F, 1.25F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("entity_tesla_crab")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<TaintCrabEntity>> ENTITY_TAINT_CRAB = ENTITY_TYPES.register(
        "entity_taint_crab",
        () -> EntityType.Builder.of(TaintCrabEntity::new, MobCategory.MONSTER)
            .sized(1.25F, 1.25F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .build("entity_taint_crab")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<MaskManEntity>> ENTITY_MASK_MAN = ENTITY_TYPES.register(
        "entity_mask_man",
        () -> EntityType.Builder.of(MaskManEntity::new, MobCategory.MONSTER)
            .sized(2.0F, 5.0F)
            .eyeHeight(4.0F)
            .clientTrackingRange(16)
            .updateInterval(3)
            .fireImmune()
            .build("entity_mask_man")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<RadiationBeastEntity>> ENTITY_NTM_RADIATION_BLAZE = ENTITY_TYPES.register(
        "entity_ntm_radiation_blaze",
        () -> EntityType.Builder.of(RadiationBeastEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.8F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .fireImmune()
            .build("entity_ntm_radiation_blaze")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<FBIAgentEntity>> ENTITY_NTM_FBI = ENTITY_TYPES.register(
        "entity_ntm_fbi",
        () -> EntityType.Builder.of(FBIAgentEntity::new, MobCategory.MONSTER)
            .sized(0.6F, 1.8F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .fireImmune()
            .build("entity_ntm_fbi")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<DuckEntity>> ENTITY_FUCC_A_DUCC = ENTITY_TYPES.register(
        "entity_fucc_a_ducc",
        () -> EntityType.Builder.of(DuckEntity::new, MobCategory.CREATURE)
            .sized(0.4F, 0.7F)
            .clientTrackingRange(10)
            .updateInterval(3)
            .build("entity_fucc_a_ducc")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<QuackosEntity>> ENTITY_ELDER_ONE = ENTITY_TYPES.register(
        "entity_elder_one",
        () -> EntityType.Builder.of(QuackosEntity::new, MobCategory.CREATURE)
            .sized(7.5F, 17.5F)
            .clientTrackingRange(16)
            .updateInterval(3)
            .fireImmune()
            .build("entity_elder_one")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<ThermonuclearCatEntity>> ENTITY_THERMO_CAT = ENTITY_TYPES.register(
        "entity_thermo_cat",
        () -> EntityType.Builder.of(ThermonuclearCatEntity::new, MobCategory.CREATURE)
            .sized(0.6F, 0.7F)
            .clientTrackingRange(8)
            .updateInterval(3)
            .fireImmune()
            .build("entity_thermo_cat")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<GrenadeEntity>> ENTITY_GRENADE_GENERIC = ENTITY_TYPES.register(
        "entity_grenade_generic",
        () -> EntityType.Builder.<GrenadeEntity>of((type, level) -> new GrenadeEntity(type, level), MobCategory.MISC)
            .sized(0.25F, 0.25F)
            .clientTrackingRange(16)
            .updateInterval(1)
            .build("entity_grenade_generic")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<AAShellEntity>> ENTITY_AA_SHELL = ENTITY_TYPES.register(
        "entity_aa_shell",
        () -> EntityType.Builder.<AAShellEntity>of(AAShellEntity::new, MobCategory.MISC)
            .sized(0.25F, 0.25F)
            .clientTrackingRange(8)
            .updateInterval(2)
            .build("entity_aa_shell")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<MissileEntity>> MISSILE = ENTITY_TYPES.register(
        "missile",
        () -> EntityType.Builder.<MissileEntity>of(MissileEntity::new, MobCategory.MISC)
            .sized(1.5F, 9.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("missile")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<BomberEntity>> BOMBER = ENTITY_TYPES.register(
        "bomber",
        () -> EntityType.Builder.<BomberEntity>of(BomberEntity::new, MobCategory.MISC)
            .sized(8.0F, 4.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("bomber")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<MeteorEntity>> METEOR = ENTITY_TYPES.register(
        "meteor",
        () -> EntityType.Builder.<MeteorEntity>of(MeteorEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("meteor")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<DeliveryRocketEntity>> DELIVERY_ROCKET = ENTITY_TYPES.register(
        "delivery_rocket",
        () -> EntityType.Builder.<DeliveryRocketEntity>of(DeliveryRocketEntity::new, MobCategory.MISC)
            .sized(1.0F, 3.0F)
            .clientTrackingRange(32)
            .updateInterval(1)
            .fireImmune()
            .build("delivery_rocket")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<FireworkLetterEntity>> FIREWORK_LETTER = ENTITY_TYPES.register(
        "firework_letter",
        () -> EntityType.Builder.<FireworkLetterEntity>of(FireworkLetterEntity::new, MobCategory.MISC)
            .sized(0.25F, 0.25F)
            .clientTrackingRange(16)
            .updateInterval(1)
            .fireImmune()
            .build("firework_letter")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<BombletEntity>> BOMBLET = ENTITY_TYPES.register(
        "bomblet",
        () -> EntityType.Builder.<BombletEntity>of(BombletEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(32)
            .updateInterval(2)
            .fireImmune()
            .build("bomblet")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<VolcanicBombEntity>> VOLCANIC_BOMB = ENTITY_TYPES.register(
        "volcanic_bomb",
        () -> EntityType.Builder.<VolcanicBombEntity>of(VolcanicBombEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(16)
            .updateInterval(5)
            .fireImmune()
            .build("volcanic_bomb")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<HeatWaveEntity>> HEAT_WAVE = ENTITY_TYPES.register(
        "heat_wave",
        () -> EntityType.Builder.<HeatWaveEntity>of(HeatWaveEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(1)
            .updateInterval(200)
            .fireImmune()
            .build("heat_wave")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<RocketEntity>> ENTITY_ROCKET = ENTITY_TYPES.register(
        "entity_rocket",
        () -> EntityType.Builder.<RocketEntity>of(RocketEntity::new, MobCategory.MISC)
            .sized(0.25F, 0.25F)
            .clientTrackingRange(8)
            .updateInterval(2)
            .build("entity_rocket")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<FallingNukeEntity>> ENTITY_FALLING_NUKE = ENTITY_TYPES.register(
        "entity_falling_nuke",
        () -> EntityType.Builder.<FallingNukeEntity>of(FallingNukeEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(16)
            .updateInterval(2)
            .build("entity_falling_nuke")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<ChopperMineEntity>> ENTITY_CHOPPER_MINE = ENTITY_TYPES.register(
        "entity_chopper_mine",
        () -> EntityType.Builder.<ChopperMineEntity>of(ChopperMineEntity::new, MobCategory.MISC)
            .sized(0.75F, 0.75F)
            .clientTrackingRange(16)
            .updateInterval(2)
            .build("entity_chopper_mine")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<NuclearExplosionEntity>> NUCLEAR_EXPLOSION = ENTITY_TYPES.register(
        "nuclear_explosion",
        () -> EntityType.Builder.<NuclearExplosionEntity>of(NuclearExplosionEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(0)
            .updateInterval(1000)
            .fireImmune()
            .build("nuclear_explosion")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<BalefireExplosionEntity>> BALEFIRE_EXPLOSION = ENTITY_TYPES.register(
        "balefire_explosion",
        () -> EntityType.Builder.<BalefireExplosionEntity>of(BalefireExplosionEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(0)
            .updateInterval(1000)
            .fireImmune()
            .build("balefire_explosion")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<PoisonCloudEntity>> POISON_CLOUD = ENTITY_TYPES.register(
        "poison_cloud",
        () -> EntityType.Builder.<PoisonCloudEntity>of(PoisonCloudEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(8)
            .updateInterval(20)
            .fireImmune()
            .build("poison_cloud")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<BuriedFalloutEntity>> BURIED_FALLOUT = ENTITY_TYPES.register(
        "buried_fallout",
        () -> EntityType.Builder.<BuriedFalloutEntity>of(BuriedFalloutEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(0)
            .updateInterval(1000)
            .fireImmune()
            .build("buried_fallout")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<SoyuzEntity>> SOYUZ = ENTITY_TYPES.register(
        "soyuz",
        () -> EntityType.Builder.<SoyuzEntity>of(SoyuzEntity::new, MobCategory.MISC)
            .sized(5.0F, 50.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("soyuz")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<SoyuzCapsuleEntity>> SOYUZ_CAPSULE = ENTITY_TYPES.register(
        "soyuz_capsule",
        () -> EntityType.Builder.<SoyuzCapsuleEntity>of(SoyuzCapsuleEntity::new, MobCategory.MISC)
            .sized(2.0F, 2.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("soyuz_capsule")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<CargoRocketEntity>> CARGO_ROCKET = ENTITY_TYPES.register(
        "cargo_rocket",
        () -> EntityType.Builder.<CargoRocketEntity>of(CargoRocketEntity::new, MobCategory.MISC)
            .sized(1.0F, 3.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("cargo_rocket")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<OrbitalStrikeEntity>> ORBITAL_STRIKE = ENTITY_TYPES.register(
        "orbital_strike",
        () -> EntityType.Builder.<OrbitalStrikeEntity>of(OrbitalStrikeEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("orbital_strike")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<FallingSatelliteEntity>> FALLING_SATELLITE = ENTITY_TYPES.register(
        "falling_satellite",
        () -> EntityType.Builder.<FallingSatelliteEntity>of(FallingSatelliteEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("falling_satellite")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<SatelliteImpactEntity>> SATELLITE_IMPACT = ENTITY_TYPES.register(
        "satellite_impact",
        () -> EntityType.Builder.<SatelliteImpactEntity>of(SatelliteImpactEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("satellite_impact")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<CarrierRocketEntity>> CARRIER_ROCKET = ENTITY_TYPES.register(
        "carrier_rocket",
        () -> EntityType.Builder.<CarrierRocketEntity>of(CarrierRocketEntity::new, MobCategory.MISC)
            .sized(3.0F, 26.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("carrier_rocket")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<RocketBoosterEntity>> ROCKET_BOOSTER = ENTITY_TYPES.register(
        "rocket_booster",
        () -> EntityType.Builder.<RocketBoosterEntity>of(RocketBoosterEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("rocket_booster")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<HunterChopperEntity>> ENTITY_HUNTER_CHOPPER = ENTITY_TYPES.register(
        "entity_hunter_chopper",
        () -> EntityType.Builder.<HunterChopperEntity>of(HunterChopperEntity::new, MobCategory.MONSTER)
            .sized(8.25F, 3.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("entity_hunter_chopper")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<MartianShipEntity>> ENTITY_NTM_UFO = ENTITY_TYPES.register(
        "entity_ntm_ufo",
        () -> EntityType.Builder.<MartianShipEntity>of(MartianShipEntity::new, MobCategory.MONSTER)
            .sized(15.0F, 4.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("entity_ntm_ufo")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<BallsOTronEntity>> ENTITY_BALLS_O_TRON = ENTITY_TYPES.register(
        "entity_balls_o_tron",
        () -> EntityType.Builder.<BallsOTronEntity>of(BallsOTronEntity::new, MobCategory.MONSTER)
            .sized(3.0F, 3.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .build("entity_balls_o_tron")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<BallsOTronEntity.Segment>> ENTITY_BALLS_O_TRON_SEG = ENTITY_TYPES.register(
        "entity_balls_o_tron_seg",
        () -> EntityType.Builder.<BallsOTronEntity.Segment>of(BallsOTronEntity.Segment::new, MobCategory.MONSTER)
            .sized(2.0F, 2.0F)
            .clientTrackingRange(64)
            .updateInterval(1)
            .fireImmune()
            .noSave()
            .noSummon()
            .build("entity_balls_o_tron_seg")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<FalloutEntity>> FALLOUT = ENTITY_TYPES.register(
        "fallout",
        () -> EntityType.Builder.<FalloutEntity>of(FalloutEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(64)
            .updateInterval(20)
            .fireImmune()
            .build("fallout")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<EnergySphereEntity>> ENERGY_SPHERE = ENTITY_TYPES.register(
        "energy_sphere",
        () -> EntityType.Builder.<EnergySphereEntity>of(EnergySphereEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(64)
            .updateInterval(20)
            .fireImmune()
            .build("energy_sphere")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<MushroomCloudEntity>> MUSHROOM_CLOUD = ENTITY_TYPES.register(
        "mushroom_cloud",
        () -> EntityType.Builder.<MushroomCloudEntity>of(MushroomCloudEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(64)
            .updateInterval(20)
            .fireImmune()
            .build("mushroom_cloud")
    );
    /** Flies the same on both sides, so it is only tracked when it changes its course. */
    public static final DeferredHolder<EntityType<?>, EntityType<BlackHoleEntity>> BLACK_HOLE = ENTITY_TYPES.register(
        "black_hole",
        () -> EntityType.Builder.<BlackHoleEntity>of(BlackHoleEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(16)
            .updateInterval(10)
            .fireImmune()
            .build("black_hole")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<BulletEntity>> BULLET = ENTITY_TYPES.register(
        "bullet",
        () -> EntityType.Builder.<BulletEntity>of(BulletEntity::new, MobCategory.MISC)
            .sized(0.25F, 0.25F)
            .clientTrackingRange(12)
            .updateInterval(1000)
            .noSave()
            .build("bullet")
    );
    public static final DeferredHolder<EntityType<?>, EntityType<FallingStructureEntity>> FALLING_STRUCTURE = ENTITY_TYPES.register(
        "falling_structure",
        () -> EntityType.Builder.<FallingStructureEntity>of(FallingStructureEntity::new, MobCategory.MISC)
            .sized(1.0F, 1.0F)
            .clientTrackingRange(12)
            .updateInterval(1000)
            .fireImmune()
            .build("falling_structure")
    );

    private HbmEntityTypes() {
    }
}
