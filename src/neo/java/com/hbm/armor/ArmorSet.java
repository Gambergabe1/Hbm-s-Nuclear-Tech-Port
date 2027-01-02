package com.hbm.armor;

import com.hbm.item.EnergyItem;
import com.hbm.registry.HbmDataMaps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceKey;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

/**
 * What a full set of armor does: {@code data/hbm/data_maps/item/armor_sets.json}, by chestplate.
 * The set is complete when everything worn is of the same armor material and nothing of it is out of power.
 *
 * @param resistances factors for damage types and, with a leading {@code #}, for tags of them; 0 is immunity
 */
public record ArmorSet(List<Effect> effects, Map<ExtraCodecs.TagOrElementLocation, Float> resistances, Protection protection, Sounds sounds, Set<Feature> features) {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static final Codec<ArmorSet> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Effect.CODEC.listOf().optionalFieldOf("effects", List.of()).forGetter(ArmorSet::effects),
        Codec.unboundedMap(ExtraCodecs.TAG_OR_ELEMENT_ID, Codec.floatRange(0.0F, Float.MAX_VALUE)).optionalFieldOf("resistances", Map.of()).forGetter(ArmorSet::resistances),
        Protection.CODEC.optionalFieldOf("protection", Protection.NONE).forGetter(ArmorSet::protection),
        Sounds.CODEC.optionalFieldOf("sounds", Sounds.NONE).forGetter(ArmorSet::sounds),
        Feature.CODEC.listOf().<Set<Feature>>xmap(HashSet::new, List::copyOf).optionalFieldOf("features", Set.of()).forGetter(ArmorSet::features)
    ).apply(instance, ArmorSet::new));

    public record Effect(Holder<MobEffect> effect, int amplifier) {
        private static final Codec<Effect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf("effect").forGetter(Effect::effect),
            ExtraCodecs.UNSIGNED_BYTE.optionalFieldOf("amplifier", 0).forGetter(Effect::amplifier)
        ).apply(instance, Effect::new));
    }

    /**
     * @param threshold damage up to this much does nothing, and every hit loses as much
     * @param modifier what is left of any other damage
     * @param cap the most a hit can do
     * @param yield whatever a hit has beyond this is not reduced
     */
    public record Protection(float threshold, float modifier, Optional<Float> cap, Optional<Float> yield, float explosions, float projectiles) {
        private static final Protection NONE = new Protection(0.0F, 1.0F, Optional.empty(), Optional.empty(), 1.0F, 1.0F);
        private static final Codec<Float> FACTOR = Codec.floatRange(0.0F, Float.MAX_VALUE);
        private static final Codec<Protection> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            FACTOR.optionalFieldOf("threshold", 0.0F).forGetter(Protection::threshold),
            FACTOR.optionalFieldOf("modifier", 1.0F).forGetter(Protection::modifier),
            FACTOR.optionalFieldOf("cap").forGetter(Protection::cap),
            FACTOR.optionalFieldOf("yield").forGetter(Protection::yield),
            FACTOR.optionalFieldOf("explosions", 1.0F).forGetter(Protection::explosions),
            FACTOR.optionalFieldOf("projectiles", 1.0F).forGetter(Protection::projectiles)
        ).apply(instance, Protection::new));
    }

    public record Sounds(Optional<Holder<SoundEvent>> step, Optional<Holder<SoundEvent>> jump, Optional<Holder<SoundEvent>> land) {
        private static final Sounds NONE = new Sounds(Optional.empty(), Optional.empty(), Optional.empty());
        private static final Codec<Sounds> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SoundEvent.CODEC.optionalFieldOf("step").forGetter(Sounds::step),
            SoundEvent.CODEC.optionalFieldOf("jump").forGetter(Sounds::jump),
            SoundEvent.CODEC.optionalFieldOf("land").forGetter(Sounds::land)
        ).apply(instance, Sounds::new));
    }

    public enum Feature implements StringRepresentable {
        /** Fire goes out and does nothing. */
        FIREPROOF("armor.fireproof"),
        /** Nothing but explosions does any damage. */
        DEFLECTS("armor.deflects"),
        /** Does not need a helmet. */
        NO_HELMET(""),
        /** Shows the health of others. */
        VATS("armor.vats"),
        /** Shows others through walls. */
        THERMAL("armor.thermal"),
        GEIGER("armor.geigerSound"),
        /** Replaces the health bar with health, charge and radiation. */
        HUD("armor.geigerHUD"),
        /** Falling far hurts everyone around. */
        HARD_LANDING("armor.hardLanding"),
        JETPACK("armor.electricJetpack"),
        GLIDER("armor.glider"),
        /** A stronger jetpack that also hovers. */
        ROCKET_BOOTS("armor.rocketBoots"),
        FAST_FALL("armor.fastFall"),
        SLOW_FALL("armor.slowFall"),
        SPRINT_BOOST("armor.sprintBoost"),
        /** The wearer depends on it and dies when the power runs out. */
        LIFE_SUPPORT("armor.lifeSupport");

        public static final Codec<Feature> CODEC = StringRepresentable.fromEnum(Feature::values);
        private final String translationKey;

        Feature(String translationKey) {
            this.translationKey = translationKey;
        }

        public String translationKey() {
            return translationKey;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public boolean has(Feature feature) {
        return features.contains(feature);
    }

    public float resistance(DamageSource source) {
        float factor = 1.0F;
        for (Map.Entry<ExtraCodecs.TagOrElementLocation, Float> entry : resistances.entrySet()) {
            ResourceLocation id = entry.getKey().id();
            if (entry.getKey().tag() ? source.is(TagKey.create(Registries.DAMAGE_TYPE, id)) : source.is(ResourceKey.<DamageType>create(Registries.DAMAGE_TYPE, id))) {
                factor *= entry.getValue();
            }
        }
        return factor;
    }

    /** The set that the piece of armor belongs to. */
    @Nullable
    public static ArmorSet of(ItemStack piece) {
        if (!(piece.getItem() instanceof ArmorItem armor)) {
            return null;
        }
        ArmorSet own = piece.getItemHolder().getData(HbmDataMaps.ARMOR_SETS);
        if (own != null || armor.getEquipmentSlot() == EquipmentSlot.CHEST) {
            return own;
        }
        for (Map.Entry<ResourceKey<net.minecraft.world.item.Item>, ArmorSet> entry : BuiltInRegistries.ITEM.getDataMap(HbmDataMaps.ARMOR_SETS).entrySet()) {
            if (BuiltInRegistries.ITEM.get(entry.getKey()) instanceof ArmorItem chestplate && chestplate.getMaterial().equals(armor.getMaterial())) {
                return entry.getValue();
            }
        }
        return null;
    }

    /** The set that is worn and working. */
    @Nullable
    public static ArmorSet worn(LivingEntity wearer) {
        return worn(wearer, true);
    }

    @Nullable
    public static ArmorSet worn(LivingEntity wearer, boolean needsPower) {
        ItemStack chest = wearer.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof ArmorItem chestplate)) {
            return null;
        }
        ArmorSet set = chest.getItemHolder().getData(HbmDataMaps.ARMOR_SETS);
        if (set == null) {
            return null;
        }
        for (EquipmentSlot slot : SLOTS) {
            if (slot == EquipmentSlot.HEAD && set.has(Feature.NO_HELMET)) {
                continue;
            }
            ItemStack piece = wearer.getItemBySlot(slot);
            if (!(piece.getItem() instanceof ArmorItem armor) || !armor.getMaterial().equals(chestplate.getMaterial())
                || needsPower && piece.getItem() instanceof EnergyItem item && item.getStoredEnergy(piece) <= 0) {
                return null;
            }
        }
        return set;
    }

    public static boolean wears(LivingEntity wearer, Feature feature) {
        ArmorSet set = worn(wearer);
        return set != null && set.has(feature);
    }
}
