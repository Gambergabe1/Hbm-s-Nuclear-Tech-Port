package com.hbm.world.feature.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record OilBubbleConfig(IntProvider radius) implements FeatureConfiguration {
    public static final Codec<OilBubbleConfig> CODEC = RecordCodecBuilder.create(
        builder -> builder.group(
            IntProvider.codec(1, 20).fieldOf("radius").forGetter(OilBubbleConfig::radius)
        ).apply(builder, OilBubbleConfig::new)
    );
}
