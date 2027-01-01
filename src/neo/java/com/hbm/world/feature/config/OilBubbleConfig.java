package com.hbm.world.feature.config;

import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** @param replaceable what the deposit takes the place of; stone and deepslate if it is not given */
public record OilBubbleConfig(IntProvider radius, Optional<HolderSet<Block>> replaceable, Optional<Block> block) implements FeatureConfiguration {
    public static final Codec<OilBubbleConfig> CODEC = RecordCodecBuilder.create(
        builder -> builder.group(
            IntProvider.codec(1, 64).fieldOf("radius").forGetter(OilBubbleConfig::radius),
            RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("replaceable").forGetter(OilBubbleConfig::replaceable),
            BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("block").forGetter(OilBubbleConfig::block)
        ).apply(builder, OilBubbleConfig::new)
    );
}
