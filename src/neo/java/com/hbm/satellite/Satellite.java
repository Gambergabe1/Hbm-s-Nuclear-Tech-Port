package com.hbm.satellite;

import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmDataMaps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * An item that stays in orbit once a Soyuz has taken it there; {@code data/hbm/data_maps/item/satellites.json}.
 *
 * @param views       what the control interface shows of the world below
 * @param strike      lets the control interface fire at a place
 * @param teleports   lets the coordinate interface take its holder anywhere
 * @param impact      lets the coordinate interface bring it down; there is not much left afterwards
 * @param cargo       what it sends to cargo landing pads
 * @param needsModule whether the rocket needs an orbital module for it
 * @param award       an advancement for those who see it reach its orbit
 */
public record Satellite(
    List<View> views,
    Optional<Strike> strike,
    boolean teleports,
    Optional<Impact> impact,
    Optional<Cargo> cargo,
    boolean needsModule,
    Optional<Award> award
) {
    private static final int FULL_DAY = 24_000;

    public static final Codec<Satellite> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        View.CODEC.listOf().optionalFieldOf("views", List.of()).forGetter(Satellite::views),
        Strike.CODEC.optionalFieldOf("strike").forGetter(Satellite::strike),
        Codec.BOOL.optionalFieldOf("teleports", false).forGetter(Satellite::teleports),
        Impact.CODEC.optionalFieldOf("impact").forGetter(Satellite::impact),
        Cargo.CODEC.optionalFieldOf("cargo").forGetter(Satellite::cargo),
        Codec.BOOL.optionalFieldOf("needs_module", false).forGetter(Satellite::needsModule),
        Award.CODEC.optionalFieldOf("award").forGetter(Satellite::award)
    ).apply(instance, Satellite::new));

    public enum View implements StringRepresentable {
        /** The surface. */
        MAP("map"),
        /** The ores under it. */
        ORES("ores"),
        /** What moves around there. */
        RADAR("radar");

        private static final Codec<View> CODEC = StringRepresentable.fromEnum(View::values);

        private final String name;

        View(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    /**
     * @param radius   of the crater
     * @param cooldown until it can fire again, in ticks
     */
    public record Strike(int radius, int cooldown) {
        private static final Codec<Strike> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 500).optionalFieldOf("radius", 40).forGetter(Strike::radius),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("cooldown", 200).forGetter(Strike::cooldown)
        ).apply(instance, Strike::new));
    }

    /**
     * @param radius of the crater
     * @param award  an advancement for those who are near when it starts to fall
     */
    public record Impact(int radius, Optional<Award> award) {
        private static final Codec<Impact> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(16, 1000).optionalFieldOf("radius", 600).forGetter(Impact::radius),
            Award.CODEC.optionalFieldOf("award").forGetter(Impact::award)
        ).apply(instance, Impact::new));
    }

    /**
     * @param lootTable what a delivery consists of
     * @param interval  between two deliveries, in ticks
     * @param texture   of the rocket that brings it
     * @param award     an advancement for those who are near when it lands
     */
    public record Cargo(ResourceKey<LootTable> lootTable, int interval, ResourceLocation texture, Optional<Award> award) {
        private static final Codec<Cargo> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("loot_table").forGetter(Cargo::lootTable),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("interval", FULL_DAY / 2).forGetter(Cargo::interval),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(Cargo::texture),
            Award.CODEC.optionalFieldOf("award").forGetter(Cargo::award)
        ).apply(instance, Cargo::new));
    }

    /** Null if the item is no satellite. */
    @Nullable
    public static Satellite of(ItemStack stack) {
        return stack.getItemHolder().getData(HbmDataMaps.SATELLITES);
    }

    /** Whether the item has a frequency: satellites, what controls them, and the chips for both. */
    public static boolean isChip(ItemStack stack) {
        return stack.has(HbmDataComponents.SATELLITE_FREQUENCY) || of(stack) != null;
    }

    public static int frequency(ItemStack stack) {
        return stack.getOrDefault(HbmDataComponents.SATELLITE_FREQUENCY, 0);
    }

    /** Does nothing for items without a frequency. */
    public static void setFrequency(ItemStack stack, int frequency) {
        if (isChip(stack)) {
            stack.set(HbmDataComponents.SATELLITE_FREQUENCY, frequency);
        }
    }

    /** Whether the coordinate interface has any use for it. */
    public boolean takesCoordinates() {
        return teleports || impact.isPresent();
    }
}
