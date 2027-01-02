package com.hbm.client.armor;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * How armor, or something built into it, looks on whoever wears it: {@code assets/hbm/armor_models/<item>.json}.
 * The meshes are in the same space as the model of the player, in pixels and with y pointing down.
 */
public record ArmorModel(List<Part> parts) {
    public static final Codec<ArmorModel> CODEC = Part.CODEC.listOf().fieldOf("parts").xmap(ArmorModel::new, ArmorModel::parts).codec();

    public record Part(Bone bone, ResourceLocation model, Optional<String> part, ResourceLocation texture, float scale, boolean glow, Optional<Condition> when) {
        private static final Codec<Part> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Bone.CODEC.fieldOf("bone").forGetter(Part::bone),
            ResourceLocation.CODEC.fieldOf("model").forGetter(Part::model),
            Codec.STRING.optionalFieldOf("part").forGetter(Part::part),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(Part::texture),
            Codec.FLOAT.optionalFieldOf("scale", 1.0F).forGetter(Part::scale),
            Codec.BOOL.optionalFieldOf("glow", false).forGetter(Part::glow),
            Condition.CODEC.optionalFieldOf("when").forGetter(Part::when)
        ).apply(instance, Part::new));
    }

    public enum Bone implements StringRepresentable {
        HEAD(0.0F, 0.0F),
        BODY(0.0F, 0.0F),
        LEFT_ARM(5.0F, 2.0F),
        RIGHT_ARM(-5.0F, 2.0F),
        LEFT_LEG(1.9F, 12.0F),
        RIGHT_LEG(-1.9F, 12.0F),
        /** Hangs from the shoulders and trails behind. */
        CAPE(0.0F, 0.0F);

        private static final Codec<Bone> CODEC = StringRepresentable.fromEnum(Bone::values);
        /** Where the meshes expect the joint. */
        final float x;
        final float y;

        Bone(float x, float y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public enum Condition implements StringRepresentable {
        /** With a filter in the mask. */
        FILTER,
        FLYING,
        GROUNDED;

        private static final Codec<Condition> CODEC = StringRepresentable.fromEnum(Condition::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
