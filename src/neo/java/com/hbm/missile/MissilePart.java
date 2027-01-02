package com.hbm.missile;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import javax.annotation.Nullable;

import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmTags;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;

/**
 * An item that custom missiles are made of; {@code data/hbm/data_maps/item/missile_parts.json}.
 *
 * @param health what it adds to the health of the missile
 * @param rarity how hard it is to come by
 * @param shape  what it looks like; chips are too small to see
 */
public record MissilePart(Kind kind, float health, Optional<Rarity> rarity, Optional<Shape> shape) {
    public static final Codec<MissilePart> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Kind.CODEC.forGetter(MissilePart::kind),
        ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("health", 1.0F).forGetter(MissilePart::health),
        Rarity.CODEC.optionalFieldOf("rarity").forGetter(MissilePart::rarity),
        Shape.CODEC.optionalFieldOf("shape").forGetter(MissilePart::shape)
    ).apply(instance, MissilePart::new));

    /** Null if the item is not a part. */
    @Nullable
    public static MissilePart of(Holder<Item> item) {
        return item.getData(HbmDataMaps.MISSILE_PARTS);
    }

    /** What the part does, depending on where it goes. */
    public sealed interface Kind {
        MapCodec<Kind> CODEC = Type.CODEC.dispatchMap(Kind::type, type -> type.codec);

        Type type();
    }

    /** @param inaccuracy how far it misses, as a fraction of the distance to the target */
    public record Chip(float inaccuracy) implements Kind {
        private static final MapCodec<Chip> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("inaccuracy").forGetter(Chip::inaccuracy)
        ).apply(instance, Chip::new));

        @Override
        public Type type() {
            return Type.CHIP;
        }
    }

    /**
     * @param label    what kind of warhead the tooltip calls it
     * @param strength what the tooltip gives as its strength
     * @param weight   a thruster has to be able to lift that, in tons
     * @param effect   what happens where it comes down
     * @param split    what it breaks up into before that
     */
    public record Tip(Size size, Component label, float strength, float weight, Warhead effect, Optional<Missile.Split> split) implements Kind {
        private static final MapCodec<Tip> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Size.CODEC.fieldOf("size").forGetter(Tip::size),
            ComponentSerialization.CODEC.fieldOf("label").forGetter(Tip::label),
            Codec.FLOAT.optionalFieldOf("strength", 0.0F).forGetter(Tip::strength),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("weight", 1.0F).forGetter(Tip::weight),
            Warhead.CODEC.optionalFieldOf("effect", Warhead.NONE).forGetter(Tip::effect),
            Missile.Split.CODEC.optionalFieldOf("split").forGetter(Tip::split)
        ).apply(instance, Tip::new));

        @Override
        public Type type() {
            return Type.WARHEAD;
        }
    }

    /** @param capacity how much fuel it takes, in millibuckets */
    public record Fuselage(Size top, Size bottom, Fuel fuel, int capacity) implements Kind {
        private static final MapCodec<Fuselage> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Size.CODEC.fieldOf("top").forGetter(Fuselage::top),
            Size.CODEC.fieldOf("bottom").forGetter(Fuselage::bottom),
            Fuel.CODEC.fieldOf("fuel").forGetter(Fuselage::fuel),
            ExtraCodecs.POSITIVE_INT.fieldOf("capacity").forGetter(Fuselage::capacity)
        ).apply(instance, Fuselage::new));

        /** How much has to go into the tank for fuel, in millibuckets. */
        public int neededFuel() {
            return fuel.isFluid() ? capacity : 0;
        }

        public int neededOxidizer() {
            return fuel.needsOxidizer() ? capacity : 0;
        }

        public int neededSolidFuel() {
            return fuel.isFluid() ? 0 : capacity;
        }

        @Override
        public Type type() {
            return Type.FUSELAGE;
        }
    }

    /** @param inaccuracy how much of the inaccuracy of the chip is left */
    public record Fins(Size size, float inaccuracy) implements Kind {
        private static final MapCodec<Fins> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Size.CODEC.fieldOf("size").forGetter(Fins::size),
            Codec.floatRange(0.0F, 1.0F).fieldOf("inaccuracy").forGetter(Fins::inaccuracy)
        ).apply(instance, Fins::new));

        @Override
        public Type type() {
            return Type.FINS;
        }
    }

    /**
     * @param consumption how much fuel it burns by the tick, in millibuckets; it also is how fast it picks up speed
     * @param lift        the heaviest warhead that it gets off the ground, in tons
     */
    public record Thruster(Size size, Fuel fuel, float consumption, float lift) implements Kind {
        private static final MapCodec<Thruster> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Size.CODEC.fieldOf("size").forGetter(Thruster::size),
            Fuel.CODEC.fieldOf("fuel").forGetter(Thruster::fuel),
            Codec.floatRange(0.01F, 20.0F).optionalFieldOf("consumption", 1.0F).forGetter(Thruster::consumption),
            ExtraCodecs.POSITIVE_FLOAT.fieldOf("lift").forGetter(Thruster::lift)
        ).apply(instance, Thruster::new));

        @Override
        public Type type() {
            return Type.THRUSTER;
        }
    }

    public enum Type implements StringRepresentable {
        CHIP(Chip.CODEC),
        WARHEAD(Tip.CODEC),
        FUSELAGE(Fuselage.CODEC),
        FINS(Fins.CODEC),
        THRUSTER(Thruster.CODEC);

        private static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        private final MapCodec<? extends Kind> codec;

        Type(MapCodec<? extends Kind> codec) {
            this.codec = codec;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public enum Size implements StringRepresentable {
        SMALL("1.0m", ChatFormatting.YELLOW),
        MEDIUM("1.5m", ChatFormatting.GOLD),
        LARGE("2.0m", ChatFormatting.RED);

        private static final StringRepresentable.EnumCodec<Size> CODEC = StringRepresentable.fromEnum(Size::values);

        private final Component label;

        Size(String label, ChatFormatting color) {
            this.label = Component.literal(label).withStyle(color);
        }

        /** The smallest one if there is none of that name. */
        public static Size byName(String name) {
            return CODEC.byName(name, SMALL);
        }

        public Component label() {
            return label;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** What is in the tanks; which fluids those are is up to the tags {@code hbm:missile_fuel/<name>} and {@code hbm:missile_oxidizer/<name>}. */
    public enum Fuel implements StringRepresentable {
        KEROSENE(ChatFormatting.LIGHT_PURPLE, true),
        SOLID(ChatFormatting.GOLD, false),
        HYDROGEN(ChatFormatting.DARK_AQUA, true),
        XENON(ChatFormatting.DARK_PURPLE, false),
        BALEFIRE(ChatFormatting.GREEN, true);

        private static final Codec<Fuel> CODEC = StringRepresentable.fromEnum(Fuel::values);

        private final Component label;
        private final boolean oxidized;
        private final TagKey<Fluid> fuel;
        private final TagKey<Fluid> oxidizer;

        Fuel(ChatFormatting color, boolean oxidized) {
            this.label = Component.translatable("fuel." + getSerializedName()).withStyle(color);
            this.oxidized = oxidized;
            this.fuel = HbmTags.modFluid("missile_fuel/" + getSerializedName());
            this.oxidizer = HbmTags.modFluid("missile_oxidizer/" + getSerializedName());
        }

        public Component label() {
            return label;
        }

        /** Solid fuel comes as an item. */
        public boolean isFluid() {
            return this != SOLID;
        }

        public boolean needsOxidizer() {
            return oxidized;
        }

        public TagKey<Fluid> fuel() {
            return fuel;
        }

        public TagKey<Fluid> oxidizer() {
            return oxidizer;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public enum Rarity implements StringRepresentable {
        COMMON, UNCOMMON, RARE, EPIC, LEGENDARY, STRANGE;

        private static final Codec<Rarity> CODEC = StringRepresentable.fromEnum(Rarity::values);

        public Component label() {
            return Component.translatable("rarity." + getSerializedName());
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** @param height where the next part begins, in blocks */
    public record Shape(Missile.Model model, float height) {
        private static final Codec<Shape> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Missile.Model.MAP_CODEC.forGetter(Shape::model),
            Codec.floatRange(0.0F, 64.0F).optionalFieldOf("height", 0.0F).forGetter(Shape::height)
        ).apply(instance, Shape::new));
    }

    /** What an item that is only a part looks like. */
    public List<Missile.Model> models() {
        return shape.map(it -> List.of(it.model())).orElse(List.of());
    }
}
