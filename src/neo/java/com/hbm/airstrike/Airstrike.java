package com.hbm.airstrike;

import java.util.List;
import java.util.Optional;

import com.hbm.HbmNuclearTech;
import com.hbm.gun.FallingStructure;
import com.hbm.gun.Ammunition;
import com.hbm.missile.Missile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.random.Weight;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

/**
 * What a bomber does to the place it was called to. Add more in {@code data/<namespace>/hbm/airstrike}.
 *
 * @param glint whether the designator shines
 */
public record Airstrike(Component name, boolean glint, Timing timing, Payload payload, List<Plane> planes) {
    public static final ResourceKey<Registry<Airstrike>> REGISTRY =
        ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "airstrike"));

    private static final Codec<Airstrike> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ComponentSerialization.CODEC.fieldOf("name").forGetter(Airstrike::name),
        Codec.BOOL.optionalFieldOf("glint", false).forGetter(Airstrike::glint),
        Timing.CODEC.forGetter(Airstrike::timing),
        Payload.CODEC.forGetter(Airstrike::payload),
        ExtraCodecs.nonEmptyList(Plane.CODEC.listOf()).fieldOf("planes").forGetter(Airstrike::planes)
    ).apply(instance, Airstrike::new));

    public static final Codec<Holder<Airstrike>> CODEC = RegistryFixedCodec.create(REGISTRY);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Airstrike>> STREAM_CODEC = ByteBufCodecs.holderRegistry(REGISTRY);

    public static void register(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(REGISTRY, DIRECT_CODEC, DIRECT_CODEC);
    }

    /**
     * In ticks. The plane is above its target after {@link com.hbm.entity.projectile.BomberEntity#DISTANCE} of them.
     *
     * @param duration how long it stays
     */
    public record Timing(int duration, int start, int stop, int interval) {
        private static final MapCodec<Timing> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", 200).forGetter(Timing::duration),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("start", 50).forGetter(Timing::start),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("stop", 100).forGetter(Timing::stop),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("interval", 5).forGetter(Timing::interval)
        ).apply(instance, Timing::new));
    }

    /**
     * @param scatter    how far bomblets stray from the course of the plane
     * @param ammo       something that it fires downwards
     * @param gasOnGround whether the gas appears on the ground instead of around the plane
     */
    public record Payload(
        Optional<Missile.Bomblet> bomblet,
        float scatter,
        Optional<Holder<Item>> ammo,
        Optional<FallingStructure> structure,
        Optional<Ammunition.GasCloud> gas,
        boolean gasOnGround,
        Optional<Holder<SoundEvent>> sound
    ) {
        private static final MapCodec<Payload> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Missile.Bomblet.CODEC.optionalFieldOf("bomblet").forGetter(Payload::bomblet),
            Codec.floatRange(0.0F, 4.0F).optionalFieldOf("scatter", 0.0F).forGetter(Payload::scatter),
            BuiltInRegistries.ITEM.holderByNameCodec().optionalFieldOf("ammo").forGetter(Payload::ammo),
            FallingStructure.CODEC.optionalFieldOf("structure").forGetter(Payload::structure),
            Ammunition.GasCloud.CODEC.optionalFieldOf("gas").forGetter(Payload::gas),
            Codec.BOOL.optionalFieldOf("gas_on_ground", false).forGetter(Payload::gasOnGround),
            SoundEvent.CODEC.optionalFieldOf("sound").forGetter(Payload::sound)
        ).apply(instance, Payload::new));
    }

    /**
     * @param yaw    how far the model is turned from the course, in degrees
     * @param weight how likely this one comes
     */
    public record Plane(ResourceLocation model, ResourceLocation texture, float scale, float yaw, Holder<SoundEvent> sound, Weight weight) implements WeightedEntry {
        private static final Codec<Plane> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("model").forGetter(Plane::model),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(Plane::texture),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("scale", 1.0F).forGetter(Plane::scale),
            Codec.FLOAT.optionalFieldOf("yaw", 0.0F).forGetter(Plane::yaw),
            SoundEvent.CODEC.fieldOf("sound").forGetter(Plane::sound),
            Weight.CODEC.optionalFieldOf("weight", Weight.of(1)).forGetter(Plane::weight)
        ).apply(instance, Plane::new));

        @Override
        public Weight getWeight() {
            return weight;
        }
    }
}
