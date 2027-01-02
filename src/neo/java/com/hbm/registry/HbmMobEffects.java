package com.hbm.registry;

import com.hbm.HbmNuclearTech;
import com.hbm.effect.BangMobEffect;
import com.hbm.effect.LeadPoisoningMobEffect;
import com.hbm.effect.PhosphorusMobEffect;
import com.hbm.effect.PotionSicknessMobEffect;
import com.hbm.effect.RadawayMobEffect;
import com.hbm.effect.RadiationMobEffect;
import com.hbm.effect.SimpleMobEffect;
import com.hbm.effect.TaintMobEffect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HbmMobEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
        DeferredRegister.create(Registries.MOB_EFFECT, HbmNuclearTech.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> RADX = MOB_EFFECTS.register(
        "radx",
        () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x225900)
    );
    public static final DeferredHolder<MobEffect, RadawayMobEffect> RADAWAY = MOB_EFFECTS.register(
        "radaway",
        () -> new RadawayMobEffect(0xFFE400)
    );
    public static final DeferredHolder<MobEffect, RadiationMobEffect> RADIATION = MOB_EFFECTS.register(
        "radiation",
        () -> new RadiationMobEffect(0x84C128)
    );
    public static final DeferredHolder<MobEffect, MobEffect> STABILITY = MOB_EFFECTS.register(
        "stability",
        () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0xD0D0D0)
    );
    public static final DeferredHolder<MobEffect, PotionSicknessMobEffect> POTION_SICKNESS = MOB_EFFECTS.register(
        "potionsickness",
        () -> new PotionSicknessMobEffect(0xFF8080)
    );
    /** Keeps burning, whatever one tries against it. */
    public static final DeferredHolder<MobEffect, MobEffect> PHOSPHORUS = MOB_EFFECTS.register(
        "phosphorus",
        () -> new PhosphorusMobEffect(0xFF3A00)
    );
    public static final DeferredHolder<MobEffect, MobEffect> LEAD = MOB_EFFECTS.register(
        "lead",
        () -> new LeadPoisoningMobEffect(0x767682)
    );
    /** What creeping taint does to those who touch it. */
    public static final DeferredHolder<MobEffect, MobEffect> TAINT = MOB_EFFECTS.register(
        "taint",
        () -> new TaintMobEffect(0x800080)
    );
    /** Blows up whoever has it once it runs out. */
    public static final DeferredHolder<MobEffect, MobEffect> BANG = MOB_EFFECTS.register(
        "bang",
        () -> new BangMobEffect(0x111111)
    );

    private HbmMobEffects() {
    }
}
