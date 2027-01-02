package com.hbm.registry;

import com.hbm.HbmNuclearTech;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HbmParticleTypes {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, HbmNuclearTech.MODID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> COOLING_TOWER_SMALL = register("cooling_tower_small");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> COOLING_TOWER_LARGE = register("cooling_tower_large");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> COKER_SMOKE = register("coker_smoke");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> COLLISION = register("collision");

    private HbmParticleTypes() {
    }

    private static DeferredHolder<ParticleType<?>, SimpleParticleType> register(String name) {
        return PARTICLE_TYPES.register(name, () -> new SimpleParticleType(true));
    }
}
