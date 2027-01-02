package com.hbm.satellite;

import com.hbm.registry.HbmAdvancements;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * An advancement that several players get at once; written as its name alone if everyone in the dimension gets it.
 *
 * @param range how far away they may be, in blocks
 */
public record Award(ResourceLocation advancement, Optional<Integer> range) {
    public static final Codec<Award> CODEC = Codec.either(
        ResourceLocation.CODEC,
        RecordCodecBuilder.<Award>create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("advancement").forGetter(Award::advancement),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("range").forGetter(Award::range)
        ).apply(instance, Award::new))
    ).xmap(either -> either.map(name -> new Award(name, Optional.empty()), award -> award), award -> award.range.isEmpty() ? Either.left(award.advancement) : Either.right(award));

    public void give(ServerLevel level, Vec3 pos) {
        for (ServerPlayer player : level.players()) {
            if (range.isEmpty() || player.position().closerThan(pos, range.get())) {
                HbmAdvancements.award(player, advancement);
            }
        }
    }
}
