package com.hbm.client.renderer.item;

import com.hbm.client.model.ObjModel;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import org.joml.Vector3f;

import java.util.List;
import java.util.Optional;

/**
 * What a held gun looks like: {@code assets/<namespace>/gun_models/<item>.json}.
 * Where it is held comes from the display transforms of the item model, as for any other item.
 */
public record GunModel(float scale, List<Part> parts) {
    private static final Vector3f ORIGIN = new Vector3f();

    public static final Codec<GunModel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.FLOAT.optionalFieldOf("scale", 1.0F).forGetter(GunModel::scale),
        Part.CODEC.listOf().fieldOf("parts").forGetter(GunModel::parts)
    ).apply(instance, GunModel::new));

    /**
     * @param part the object of the model to draw, or all of them
     * @param rounds how many rounds have to be loaded for the part to be there
     * @param charged whether the part is only there while the item is charged
     * @param glow lit no matter how dark it is
     */
    public record Part(ResourceLocation model, Optional<String> part, ResourceLocation texture, Vector3f offset, int rounds, boolean charged, boolean glow, Optional<Spin> spin) {
        private static final Codec<Part> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("model").forGetter(Part::model),
            Codec.STRING.optionalFieldOf("part").forGetter(Part::part),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(Part::texture),
            ExtraCodecs.VECTOR3F.optionalFieldOf("offset", ORIGIN).forGetter(Part::offset),
            Codec.INT.optionalFieldOf("rounds", 0).forGetter(Part::rounds),
            Codec.BOOL.optionalFieldOf("charged", false).forGetter(Part::charged),
            Codec.BOOL.optionalFieldOf("glow", false).forGetter(Part::glow),
            Spin.CODEC.optionalFieldOf("spin").forGetter(Part::spin)
        ).apply(instance, Part::new));

        ObjModel mesh() {
            return ObjModel.get(model, part.orElse(null));
        }
    }

    /** Turns while the trigger is held. */
    public record Spin(Vector3f pivot, Vector3f axis) {
        private static final Codec<Spin> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.VECTOR3F.optionalFieldOf("pivot", ORIGIN).forGetter(Spin::pivot),
            ExtraCodecs.VECTOR3F.fieldOf("axis").forGetter(Spin::axis)
        ).apply(instance, Spin::new));
    }
}
