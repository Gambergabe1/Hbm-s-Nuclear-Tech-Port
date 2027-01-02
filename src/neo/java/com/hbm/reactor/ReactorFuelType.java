package com.hbm.reactor;

import com.hbm.HbmNuclearTech;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * What a big nuclear reactor can run on. Add more in {@code data/<namespace>/hbm/reactor_fuel}. Amounts are in nuggets.
 *
 * @param heat          what a nugget gives off
 * @param concentration how many units are in a nugget; the more, the longer it lasts
 * @param waste         what an ejector makes of spent fuel
 * @param casks         what spent fuel can be put into by hand
 */
public record ReactorFuelType(Component name, int heat, int concentration, List<Fuel> fuels, Waste waste, List<Cask> casks) {
    public static final ResourceKey<Registry<ReactorFuelType>> REGISTRY =
        ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "reactor_fuel"));
    /** The reactor counts in thousandths. */
    public static final int UNITS = 1_000;

    private static final Codec<ReactorFuelType> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ComponentSerialization.CODEC.fieldOf("name").forGetter(ReactorFuelType::name),
        ExtraCodecs.POSITIVE_INT.fieldOf("heat").forGetter(ReactorFuelType::heat),
        ExtraCodecs.intRange(1, 1_000).optionalFieldOf("concentration", 1).forGetter(ReactorFuelType::concentration),
        ExtraCodecs.nonEmptyList(Fuel.CODEC.listOf()).fieldOf("fuels").forGetter(ReactorFuelType::fuels),
        Waste.CODEC.fieldOf("waste").forGetter(ReactorFuelType::waste),
        Cask.CODEC.listOf().optionalFieldOf("casks", List.of()).forGetter(ReactorFuelType::casks)
    ).apply(instance, ReactorFuelType::new));

    public record Fuel(Ingredient ingredient, int amount) {
        private static final Codec<Fuel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(Fuel::ingredient),
            ExtraCodecs.intRange(1, 1_000).fieldOf("amount").forGetter(Fuel::amount)
        ).apply(instance, Fuel::new));
    }

    public record Waste(Item item, int amount) {
        private static final Codec<Waste> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Waste::item),
            ExtraCodecs.intRange(1, 1_000).fieldOf("amount").forGetter(Waste::amount)
        ).apply(instance, Waste::new));
    }

    public record Cask(Ingredient empty, int amount, ItemStack filled) {
        private static final Codec<Cask> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("empty").forGetter(Cask::empty),
            ExtraCodecs.intRange(1, 1_000).fieldOf("amount").forGetter(Cask::amount),
            ItemStack.CODEC.fieldOf("filled").forGetter(Cask::filled)
        ).apply(instance, Cask::new));
    }

    /** An item that has been recognized as fuel. */
    public record Portion(Holder.Reference<ReactorFuelType> type, int units) {
    }

    public static void register(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(REGISTRY, DIRECT_CODEC, DIRECT_CODEC);
    }

    /** What the reactor counts an amount of nuggets as. */
    public int units(int amount) {
        return amount * concentration * UNITS;
    }

    /** Null if no reactor runs on it. Rods that have been used before hold less. */
    @Nullable
    public static Portion portionOf(RegistryAccess registries, ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (Holder.Reference<ReactorFuelType> type : registries.registryOrThrow(REGISTRY).holders().toList()) {
            for (Fuel fuel : type.value().fuels) {
                if (fuel.ingredient.test(stack)) {
                    return new Portion(type, (int) (type.value().units(fuel.amount) * FuelRod.remaining(stack)));
                }
            }
        }
        return null;
    }

    public static boolean isCask(RegistryAccess registries, ItemStack stack) {
        return registries.registryOrThrow(REGISTRY).stream().flatMap(type -> type.casks.stream()).anyMatch(cask -> cask.empty.test(stack));
    }
}
