package com.hbm.gun;

import com.hbm.registry.HbmDataMaps;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * What an item does when it is thrown; {@code data/hbm/data_maps/item/grenades.json}.
 *
 * @param fuse        in how many ticks it goes off; without one it does when it hits something
 * @param bounce      how much of its speed it keeps when it bounces
 * @param armingTime  how many ticks it has to fly; if it hits something before, it lies there as an item
 * @param persistence how likely it is to live through going off, and to go on
 * @param fire        whether its explosion sets fires; any does if the grenade itself is burning
 * @param loosens     radius in which blocks come loose and fall, in blocks
 * @param erases      how far it makes everything disappear in each direction, in blocks
 * @param sputters    what it throws around before it goes off
 */
public record Grenade(
    Optional<Integer> fuse,
    float speed,
    float bounce,
    int armingTime,
    float persistence,
    boolean fire,
    int loosens,
    int erases,
    Ammunition.Impact impact,
    List<Fragments> fragments,
    Optional<Sputter> sputters,
    Optional<Flare> flare,
    Optional<Holder<SoundEvent>> sound,
    Optional<Model> model
) {
    public static final Codec<Grenade> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("fuse").forGetter(Grenade::fuse),
        Codec.floatRange(0.0F, 10.0F).optionalFieldOf("speed", 1.5F).forGetter(Grenade::speed),
        Codec.floatRange(0.0F, 2.0F).optionalFieldOf("bounce", 0.375F).forGetter(Grenade::bounce),
        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("arming_time", 0).forGetter(Grenade::armingTime),
        Codec.floatRange(0.0F, 0.95F).optionalFieldOf("persistence", 0.0F).forGetter(Grenade::persistence),
        Codec.BOOL.optionalFieldOf("fire", false).forGetter(Grenade::fire),
        Codec.intRange(0, 16).optionalFieldOf("loosens", 0).forGetter(Grenade::loosens),
        Codec.intRange(0, 16).optionalFieldOf("erases", 0).forGetter(Grenade::erases),
        Ammunition.Impact.CODEC.optionalFieldOf("impact", Ammunition.Impact.NOTHING).forGetter(Grenade::impact),
        Fragments.CODEC.listOf().optionalFieldOf("fragments", List.of()).forGetter(Grenade::fragments),
        Sputter.CODEC.optionalFieldOf("sputters").forGetter(Grenade::sputters),
        Flare.CODEC.optionalFieldOf("flare").forGetter(Grenade::flare),
        SoundEvent.CODEC.optionalFieldOf("sound").forGetter(Grenade::sound),
        Model.CODEC.optionalFieldOf("model").forGetter(Grenade::model)
    ).apply(instance, Grenade::new));

    /** Null if the item is not a grenade. */
    @Nullable
    public static Grenade of(ItemStack stack) {
        return stack.getItemHolder().getData(HbmDataMaps.GRENADES);
    }

    /** Whether it rolls around until its time is up. */
    public boolean bounces() {
        return fuse.isPresent() && flare.isEmpty();
    }

    public enum Direction implements StringRepresentable {
        /** All around. */
        ANY,
        /** All around, but not down. */
        UP,
        /** Straight down. */
        DOWN,
        /** Wherever the grenade was going. */
        ALONG;

        private static final Codec<Direction> CODEC = StringRepresentable.fromEnum(Direction::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * @param item   ammunition, arrows or other grenades
     * @param spread how far they stray from a direction that is not random
     * @param damage of arrows; ammunition has its own
     */
    public record Fragments(Holder<Item> item, int count, Direction direction, float speed, float spread, float damage) {
        private static final Codec<Fragments> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(Fragments::item),
            Codec.intRange(1, 500).optionalFieldOf("count", 1).forGetter(Fragments::count),
            Direction.CODEC.optionalFieldOf("direction", Direction.ANY).forGetter(Fragments::direction),
            Codec.floatRange(0.0F, 20.0F).optionalFieldOf("speed", 1.0F).forGetter(Fragments::speed),
            Codec.floatRange(0.0F, 10.0F).optionalFieldOf("spread", 0.0F).forGetter(Fragments::spread),
            Ammunition.NON_NEGATIVE.optionalFieldOf("damage", 2.0F).forGetter(Fragments::damage)
        ).apply(instance, Fragments::new));
    }

    /** Throws fragments in every tick once it is old enough. */
    public record Sputter(int after, Fragments fragments) {
        private static final Codec<Sputter> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("after").forGetter(Sputter::after),
            Fragments.CODEC.fieldOf("fragments").forGetter(Sputter::fragments)
        ).apply(instance, Sputter::new));
    }

    /** Sticks to what it hits and shines. */
    public record Flare(int duration, TextColor color) {
        private static final Codec<Flare> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", 250).forGetter(Flare::duration),
            TextColor.CODEC.optionalFieldOf("color", TextColor.fromRgb(0xFFFFFF)).forGetter(Flare::color)
        ).apply(instance, Flare::new));
    }

    /** What it looks like in flight, instead of its item. */
    public record Model(ResourceLocation model, ResourceLocation texture, float scale) {
        private static final Codec<Model> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("model").forGetter(Model::model),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(Model::texture),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("scale", 0.125F).forGetter(Model::scale)
        ).apply(instance, Model::new));
    }
}
