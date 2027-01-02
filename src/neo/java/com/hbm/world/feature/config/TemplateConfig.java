package com.hbm.world.feature.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * @param template a file in {@code data/<namespace>/structure}
 * @param offset from the chosen place to the lowest corner, before it is turned
 */
public record TemplateConfig(ResourceLocation template, BlockPos offset) implements FeatureConfiguration {
    public static final Codec<TemplateConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ResourceLocation.CODEC.fieldOf("template").forGetter(TemplateConfig::template),
        BlockPos.CODEC.optionalFieldOf("offset", BlockPos.ZERO).forGetter(TemplateConfig::offset)
    ).apply(instance, TemplateConfig::new));
}
