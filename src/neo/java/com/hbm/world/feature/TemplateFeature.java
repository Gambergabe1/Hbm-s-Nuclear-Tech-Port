package com.hbm.world.feature;

import com.hbm.world.feature.config.TemplateConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** Places a small structure from a file, turned at random around the chosen place. */
public final class TemplateFeature extends Feature<TemplateConfig> {
    public TemplateFeature() {
        super(TemplateConfig.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<TemplateConfig> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        TemplateConfig config = context.config();
        StructureTemplate template = level.getLevel().getStructureManager().get(config.template()).orElse(null);
        if (template == null) {
            return false;
        }
        // Turns around the corner that it is placed at, so that corner has to turn as well.
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(Rotation.getRandom(random)).setRandom(random).setKnownShape(true);
        BlockPos corner = context.origin().offset(StructureTemplate.calculateRelativePosition(settings, config.offset()));
        return template.placeInWorld(level, corner, corner, settings, random, Block.UPDATE_CLIENTS);
    }
}
