package com.hbm.gun;

import com.hbm.gun.Ammunition.Modifiers;
import com.hbm.registry.HbmDataMaps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.ExtraCodecs.TagOrElementLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * What makes an item a gun. Any item with an entry in {@code data/hbm/data_maps/item/guns.json} is one.
 *
 * @param primary   what the attack button does
 * @param secondary what the use button does; it always takes its ammunition straight from the inventory
 */
public record Gun(Mode primary, Optional<Mode> secondary, Crosshair crosshair) {
    public static final Codec<Gun> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Mode.CODEC.fieldOf("primary").forGetter(Gun::primary),
        Mode.CODEC.optionalFieldOf("secondary").forGetter(Gun::secondary),
        Crosshair.CODEC.optionalFieldOf("crosshair", Crosshair.CROSS).forGetter(Gun::crosshair)
    ).apply(instance, Gun::new));

    /**
     * @param ammo          items and item tags, in the order in which they are picked
     * @param interval      ticks from one shot to the next
     * @param automatic     whether it goes on for as long as the button is held
     * @param roundsPerShot how many rounds go off at once
     * @param chargeTime    ticks from the button to the shot
     * @param spinUp        ticks before the first shot after the button has been pressed
     * @param ammoUse       how many items a shot takes from the inventory; may be less than one
     * @param recoil        how fast a shot throws its shooter back, in blocks per tick
     * @param backfires     whether it shoots whoever holds it
     * @param modifiers     what the gun changes about the ammunition
     * @param beam          what it shoots instead of projectiles
     * @param overcharge    makes the beam stronger for as long as the button is held, and shoots when it is released
     */
    public record Mode(
        List<TagOrElementLocation> ammo,
        int interval,
        boolean automatic,
        int roundsPerShot,
        Optional<Magazine> magazine,
        int chargeTime,
        int spinUp,
        float ammoUse,
        float recoil,
        boolean backfires,
        Modifiers modifiers,
        Optional<Beam> beam,
        Optional<Overcharge> overcharge,
        Sounds sounds
    ) {
        private static final Codec<Mode> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.nonEmptyList(ExtraCodecs.TAG_OR_ELEMENT_ID.listOf()).fieldOf("ammo").forGetter(Mode::ammo),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("interval", 10).forGetter(Mode::interval),
            Codec.BOOL.optionalFieldOf("automatic", false).forGetter(Mode::automatic),
            Codec.intRange(1, 64).optionalFieldOf("rounds_per_shot", 1).forGetter(Mode::roundsPerShot),
            Magazine.CODEC.optionalFieldOf("magazine").forGetter(Mode::magazine),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("charge_time", 0).forGetter(Mode::chargeTime),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("spin_up", 0).forGetter(Mode::spinUp),
            Ammunition.NON_NEGATIVE.optionalFieldOf("ammo_use", 1.0F).forGetter(Mode::ammoUse),
            Codec.floatRange(0.0F, 4.0F).optionalFieldOf("recoil", 0.0F).forGetter(Mode::recoil),
            Codec.BOOL.optionalFieldOf("backfires", false).forGetter(Mode::backfires),
            Modifiers.CODEC.optionalFieldOf("modifiers", Modifiers.NONE).forGetter(Mode::modifiers),
            Beam.CODEC.optionalFieldOf("beam").forGetter(Mode::beam),
            Overcharge.CODEC.optionalFieldOf("overcharge").forGetter(Mode::overcharge),
            Sounds.CODEC.optionalFieldOf("sounds", Sounds.NONE).forGetter(Mode::sounds)
        ).apply(instance, Mode::new));

        /** Everything the gun takes, in the order in which it is picked. */
        public List<Item> ammoItems() {
            return resolve(ammo);
        }
    }

    /**
     * @param capacity   in rounds
     * @param reloadTime in ticks
     * @param single     whether rounds go in one at a time, each of which takes that long
     */
    public record Magazine(int capacity, int reloadTime, boolean single) {
        private static final Codec<Magazine> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("capacity").forGetter(Magazine::capacity),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("reload_time", 20).forGetter(Magazine::reloadTime),
            Codec.BOOL.optionalFieldOf("single", false).forGetter(Magazine::single)
        ).apply(instance, Magazine::new));
    }

    /**
     * @param interval  ticks until the next item goes in
     * @param max       how many items make a difference
     * @param damage    for each item
     * @param limit     ticks until it blows up, or 0 if it never does
     * @param explosion radius of that explosion
     */
    public record Overcharge(int interval, int max, float damage, int limit, float explosion) {
        private static final Codec<Overcharge> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("interval", 10).forGetter(Overcharge::interval),
            ExtraCodecs.POSITIVE_INT.fieldOf("max").forGetter(Overcharge::max),
            Ammunition.NON_NEGATIVE.fieldOf("damage").forGetter(Overcharge::damage),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("limit", 0).forGetter(Overcharge::limit),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("explosion", 5.0F).forGetter(Overcharge::explosion)
        ).apply(instance, Overcharge::new));
    }

    /**
     * @param every  ticks between two sounds of a gun that shoots faster than that
     * @param reload at the start of reloading
     * @param loaded at the end of it
     * @param start  when the button is pressed on a gun that charges or spins up
     * @param stop   when it is released again
     */
    public record Sounds(
        Optional<Holder<SoundEvent>> shot,
        float pitch,
        int every,
        Optional<Holder<SoundEvent>> reload,
        Optional<Holder<SoundEvent>> loaded,
        Optional<Holder<SoundEvent>> start,
        Optional<Holder<SoundEvent>> stop
    ) {
        private static final Codec<Holder<SoundEvent>> SOUND = BuiltInRegistries.SOUND_EVENT.holderByNameCodec();
        private static final Sounds NONE = new Sounds(Optional.empty(), 1.0F, 1, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        private static final Codec<Sounds> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SOUND.optionalFieldOf("shot").forGetter(Sounds::shot),
            Codec.floatRange(0.0F, 2.0F).optionalFieldOf("pitch", 1.0F).forGetter(Sounds::pitch),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("every", 1).forGetter(Sounds::every),
            SOUND.optionalFieldOf("reload").forGetter(Sounds::reload),
            SOUND.optionalFieldOf("loaded").forGetter(Sounds::loaded),
            SOUND.optionalFieldOf("start").forGetter(Sounds::start),
            SOUND.optionalFieldOf("stop").forGetter(Sounds::stop)
        ).apply(instance, Sounds::new));
    }

    /** Position and size in {@code textures/misc/overlay_misc.png}. */
    public enum Crosshair implements StringRepresentable {
        NONE(0, 0, 0),
        CROSS(0, 90, 32),
        FLUTED_CROSS(32, 90, 32),
        CLASSIC(64, 90, 32),
        CIRCLE(96, 90, 32),
        SPLIT(0, 122, 32),
        ARROWS(32, 122, 32),
        BOX(64, 122, 32),
        CIRCUMFLEX(96, 122, 32),
        RADIATION(0, 154, 32);

        private static final Codec<Crosshair> CODEC = StringRepresentable.fromEnum(Crosshair::values);

        private final int u;
        private final int v;
        private final int size;

        Crosshair(int u, int v, int size) {
            this.u = u;
            this.v = v;
            this.size = size;
        }

        public int u() {
            return u;
        }

        public int v() {
            return v;
        }

        public int size() {
            return size;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** Every item that one of the entries stands for, once. */
    public static List<Item> resolve(List<TagOrElementLocation> entries) {
        List<Item> items = new ArrayList<>();
        for (TagOrElementLocation entry : entries) {
            if (entry.tag()) {
                for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, entry.id()))) {
                    if (!items.contains(holder.value())) {
                        items.add(holder.value());
                    }
                }
            } else {
                BuiltInRegistries.ITEM.getOptional(entry.id()).filter(item -> !items.contains(item)).ifPresent(items::add);
            }
        }
        return items;
    }

    /** Null if the item is not a gun. */
    @Nullable
    public static Gun of(ItemStack stack) {
        return stack.isEmpty() ? null : stack.getItemHolder().getData(HbmDataMaps.GUNS);
    }

    /** Null if no gun can fire the item. */
    @Nullable
    public static Ammunition ammunition(Item item) {
        return item.builtInRegistryHolder().getData(HbmDataMaps.AMMUNITION);
    }
}
