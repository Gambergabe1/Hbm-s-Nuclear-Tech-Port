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

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, name));
    }

    private HbmDamageTypes() {
    }
}
