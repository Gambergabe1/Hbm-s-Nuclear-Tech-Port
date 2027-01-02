package com.hbm.registry;

import com.hbm.HbmNuclearTech;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;

/** Defined in {@code data/hbm/damage_type}. */
public final class HbmDamageTypes {
    public static final ResourceKey<DamageType> EUTHANIZED_SELF = key("euthanized_self");
    public static final ResourceKey<DamageType> EUTHANIZED_SELF_2 = key("euthanized_self_2");
    public static final ResourceKey<DamageType> RADIATION = key("radiation");
    public static final ResourceKey<DamageType> BLAST = key("blast");
    public static final ResourceKey<DamageType> NUCLEAR_BLAST = key("nuclear_blast");
    public static final ResourceKey<DamageType> BULLET = key("bullet");
    public static final ResourceKey<DamageType> TAU = key("tau");
    public static final ResourceKey<DamageType> TAU_BLAST = key("tau_blast");
    public static final ResourceKey<DamageType> GLUON = key("gluon");
    public static final ResourceKey<DamageType> BLACK_HOLE = key("black_hole");
    public static final ResourceKey<DamageType> SUICIDE = key("suicide");
    public static final ResourceKey<DamageType> LEAD = key("lead");
    public static final ResourceKey<DamageType> SHRAPNEL = key("shrapnel");
    public static final ResourceKey<DamageType> TAINT = key("taint");
    public static final ResourceKey<DamageType> BANG = key("bang");
    public static final ResourceKey<DamageType> MUD_POISONING = key("mud_poisoning");
    public static final ResourceKey<DamageType> PINK_CLOUD = key("pink_cloud");
    /** Corrosive gas. */
    public static final ResourceKey<DamageType> CLOUD = key("cloud");
    public static final ResourceKey<DamageType> MONOXIDE = key("monoxide");
    public static final ResourceKey<DamageType> SPIKES = key("spikes");
    public static final ResourceKey<DamageType> TELEPORTER = key("teleporter");
    /** In the blades of a turbofan. */
    public static final ResourceKey<DamageType> BLENDER = key("blender");
    public static final ResourceKey<DamageType> BOXCAR = key("boxcar");
    public static final ResourceKey<DamageType> BUILDING = key("building");
    public static final ResourceKey<DamageType> BOAT = key("boat");
    public static final ResourceKey<DamageType> METEORITE = key("meteorite");

    /** What a dark fusion core does to those who see it, and to those who get too close or into a beam. */
    public static final ResourceKey<DamageType> CORE_RADIATION = key("core_radiation");
    public static final ResourceKey<DamageType> SINGULARITY = key("singularity");

    /** Driven in with a bolt gun. */
    public static final ResourceKey<DamageType> ELECTRICITY = key("electricity");
    public static final ResourceKey<DamageType> LUNAR = key("lunar");
    public static final ResourceKey<DamageType> BOLT = key("bolt");
    /** Of a Soyuz that takes off. */
    public static final ResourceKey<DamageType> EXHAUST = key("exhaust");
    /** Of the beam of a martian ship. */
    public static final ResourceKey<DamageType> COMBINE = key("combine");
    public static final ResourceKey<DamageType> MKU = key("mku");
    public static final ResourceKey<DamageType> DIGAMMA = key("digamma");

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, name));
    }

    private HbmDamageTypes() {
    }
}
