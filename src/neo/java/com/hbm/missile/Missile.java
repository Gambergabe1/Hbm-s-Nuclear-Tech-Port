package com.hbm.missile;

import com.hbm.registry.HbmDataMaps;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * An item that a launch pad can fire; {@code data/hbm/data_maps/item/missiles.json}.
 *
 * @param label        what kind of missile the tooltip calls it
 * @param acceleration how fast it picks up speed
 * @param health       how much damage it takes before it breaks apart
 * @param warhead      what happens where it comes down
 * @param split        what it breaks up into on its way
 * @param interceptor  makes it chase other missiles instead of flying to a place
 * @param debris       what is left of it if it gets shot down
 * @param burnTime     after how many ticks it runs out of fuel and falls; never if absent
 * @param models       what it looks like, piece by piece
 * @param tier         which symbol it gets on a radar, from 0 to 4
 */
public record Missile(
    Optional<Component> label,
    float acceleration,
    float health,
    Warhead warhead,
    Optional<Split> split,
    Optional<Interceptor> interceptor,
    List<Debris> debris,
    Optional<Integer> burnTime,
    List<Model> models,
    int tier
) {
    public static final Codec<Missile> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ComponentSerialization.CODEC.optionalFieldOf("label").forGetter(Missile::label),
        Codec.floatRange(0.01F, 20.0F).optionalFieldOf("acceleration", 1.0F).forGetter(Missile::acceleration),
        ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("health", 30.0F).forGetter(Missile::health),
        Warhead.CODEC.optionalFieldOf("warhead", Warhead.NONE).forGetter(Missile::warhead),
        Split.CODEC.optionalFieldOf("split").forGetter(Missile::split),
        Interceptor.CODEC.optionalFieldOf("interceptor").forGetter(Missile::interceptor),
        Debris.CODEC.listOf().optionalFieldOf("debris", List.of()).forGetter(Missile::debris),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("burn_time").forGetter(Missile::burnTime),
        Model.LIST_CODEC.fieldOf("model").forGetter(Missile::models),
        Codec.intRange(0, 4).optionalFieldOf("tier", 1).forGetter(Missile::tier)
    ).apply(instance, Missile::new));

    /** Null if the item is not a missile. */
    @Nullable
    public static Missile of(ItemStack stack) {
        MissileAssembly assembly = MissileAssembly.of(stack);
        return assembly != null ? assembly.toMissile() : stack.getItemHolder().getData(HbmDataMaps.MISSILES);
    }

    /** Whether a launch pad can fire it; missiles that were put together from parts need tanks as well. */
    public static boolean isStandard(ItemStack stack) {
        return of(stack) != null && MissileAssembly.of(stack) == null;
    }

    /** Whether somebody has to tell it where to go. */
    public boolean needsTarget() {
        return interceptor.isEmpty();
    }

    /**
     * @param early  whether it does so at the highest point of its flight, and not just before it comes down
     * @param spread how far the bomblets stray
     */
    public record Split(int count, Bomblet into, boolean early, float spread) {
        public static final Codec<Split> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 200).fieldOf("count").forGetter(Split::count),
            Bomblet.CODEC.fieldOf("into").forGetter(Split::into),
            Codec.BOOL.optionalFieldOf("early", false).forGetter(Split::early),
            Codec.floatRange(0.0F, 10.0F).optionalFieldOf("spread", 0.5F).forGetter(Split::spread)
        ).apply(instance, Split::new));
    }

    /**
     * @param gravity how much faster it falls by the tick; those that are released early follow the path of the missile instead
     * @param sheds   smaller ones that it scatters while it falls
     */
    public record Bomblet(Warhead warhead, float gravity, float scale, Optional<Bomblet> sheds) {
        public static final Codec<Bomblet> CODEC = Codec.recursive("bomblet", self -> RecordCodecBuilder.create(instance -> instance.group(
            Warhead.CODEC.fieldOf("warhead").forGetter(Bomblet::warhead),
            Codec.floatRange(0.001F, 1.0F).optionalFieldOf("gravity", 0.05F).forGetter(Bomblet::gravity),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("scale", 1.0F).forGetter(Bomblet::scale),
            self.optionalFieldOf("sheds").forGetter(Bomblet::sheds)
        ).apply(instance, Bomblet::new)));
    }

    /**
     * @param range  how far away it notices missiles, in blocks
     * @param radius how close it has to get
     * @param damage to everything just within that radius; what is closer suffers more
     */
    public record Interceptor(int range, float radius, float damage) {
        private static final Codec<Interceptor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("range", 1000).forGetter(Interceptor::range),
            Codec.floatRange(1.0F, 128.0F).optionalFieldOf("radius", 25.0F).forGetter(Interceptor::radius),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("damage", 50.0F).forGetter(Interceptor::damage)
        ).apply(instance, Interceptor::new));
    }

    /** @param count the most that there can be */
    public record Debris(Holder<Item> item, int count) {
        private static final Codec<Debris> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(Debris::item),
            Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(Debris::count)
        ).apply(instance, Debris::new));
    }

    /** @param y how far up it is, in blocks */
    public record Model(ResourceLocation model, ResourceLocation texture, float scale, float y) {
        public static final MapCodec<Model> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("model").forGetter(Model::model),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(Model::texture),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("scale", 1.0F).forGetter(Model::scale),
            Codec.FLOAT.optionalFieldOf("y", 0.0F).forGetter(Model::y)
        ).apply(instance, Model::new));
        private static final Codec<List<Model>> LIST_CODEC = Codec.either(MAP_CODEC.codec(), MAP_CODEC.codec().listOf(1, 64))
            .xmap(either -> either.map(List::of, models -> models), models -> models.size() == 1 ? Either.left(models.getFirst()) : Either.right(models));

        Model at(float height) {
            return new Model(model, texture, scale, y + height);
        }
    }
}
