package com.hbm.registry;

import com.hbm.HbmNuclearTech;
import com.hbm.recipe.AlloyRecipe;
import com.hbm.recipe.AnvilConstructionRecipe;
import com.hbm.recipe.AnvilSmithingRecipe;
import com.hbm.recipe.AssemblerRecipe;
import com.hbm.recipe.BobmazonOffer;
import com.hbm.recipe.BoilingRecipe;
import com.hbm.recipe.BookCraftingRecipe;
import com.hbm.recipe.CastingRecipe;
import com.hbm.recipe.CentrifugeRecipe;
import com.hbm.recipe.ChemistryRecipe;
import com.hbm.recipe.CombinationRecipe;
import com.hbm.recipe.ConversionRecipe;
import com.hbm.recipe.CrucibleAlloyingRecipe;
import com.hbm.recipe.CrucibleSmeltingRecipe;
import com.hbm.recipe.CrystallizingRecipe;
import com.hbm.recipe.CyclotronRecipe;
import com.hbm.recipe.FluidEnergyRecipe;
import com.hbm.recipe.FluidProcessRecipe;
import com.hbm.recipe.FluidToItemRecipe;
import com.hbm.recipe.GasCentrifugeRecipe;
import com.hbm.recipe.IsotopeSeparatingRecipe;
import com.hbm.recipe.LiquefyingRecipe;
import com.hbm.recipe.MixingRecipe;
import com.hbm.recipe.OutgassingRecipe;
import com.hbm.recipe.ParticleCollisionRecipe;
import com.hbm.recipe.PlasmaHeatingRecipe;
import com.hbm.recipe.PressRecipe;
import com.hbm.recipe.RBMKPelletRecipe;
import com.hbm.recipe.ShredderRecipe;
import com.hbm.recipe.SolderingRecipe;
import com.hbm.recipe.SparkInfusionRecipe;
import com.hbm.recipe.UnloadRodRecipe;
import com.hbm.recipe.WasteDecayingRecipe;
import com.hbm.recipe.WeldingRecipe;

import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HbmRecipeSerializers {
    public static final DeferredRegister<net.minecraft.world.item.crafting.RecipeType<?>> RECIPE_TYPES =
        DeferredRegister.create(Registries.RECIPE_TYPE, HbmNuclearTech.MODID);
    public static final DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> RECIPE_SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, HbmNuclearTech.MODID);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<ShredderRecipe>> SHREDDER_TYPE =
        RECIPE_TYPES.register("shredding", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "shredding")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, ShredderRecipe.Serializer> SHREDDER_SERIALIZER =
        RECIPE_SERIALIZERS.register("shredding", ShredderRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<PressRecipe>> PRESSING_TYPE =
        RECIPE_TYPES.register("pressing", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "pressing")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, PressRecipe.Serializer> PRESSING_SERIALIZER =
        RECIPE_SERIALIZERS.register("pressing", PressRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<AlloyRecipe>> ALLOYING_TYPE =
        RECIPE_TYPES.register("alloying", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "alloying")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, AlloyRecipe.Serializer> ALLOYING_SERIALIZER =
        RECIPE_SERIALIZERS.register("alloying", AlloyRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<AssemblerRecipe>> ASSEMBLING_TYPE =
        RECIPE_TYPES.register("assembling", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "assembling")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, AssemblerRecipe.Serializer> ASSEMBLING_SERIALIZER =
        RECIPE_SERIALIZERS.register("assembling", AssemblerRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<ChemistryRecipe>> CHEMISTRY_TYPE =
        RECIPE_TYPES.register("chemistry", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "chemistry")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, ChemistryRecipe.Serializer> CHEMISTRY_SERIALIZER =
        RECIPE_SERIALIZERS.register("chemistry", ChemistryRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<CentrifugeRecipe>> CENTRIFUGING_TYPE =
        RECIPE_TYPES.register("centrifuging", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "centrifuging")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, CentrifugeRecipe.Serializer> CENTRIFUGING_SERIALIZER =
        RECIPE_SERIALIZERS.register("centrifuging", CentrifugeRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<GasCentrifugeRecipe>> GAS_CENTRIFUGING_TYPE =
        RECIPE_TYPES.register("gas_centrifuging", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "gas_centrifuging")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, GasCentrifugeRecipe.Serializer> GAS_CENTRIFUGING_SERIALIZER =
        RECIPE_SERIALIZERS.register("gas_centrifuging", GasCentrifugeRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<SolderingRecipe>> SOLDERING_TYPE =
        RECIPE_TYPES.register("soldering", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "soldering")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, SolderingRecipe.Serializer> SOLDERING_SERIALIZER =
        RECIPE_SERIALIZERS.register("soldering", SolderingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<FluidProcessRecipe>> REFINING_TYPE =
        RECIPE_TYPES.register("refining", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "refining")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, FluidProcessRecipe.Serializer> REFINING_SERIALIZER =
        RECIPE_SERIALIZERS.register("refining", () -> new FluidProcessRecipe.Serializer(FluidProcessRecipe.Kind.REFINING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<FluidProcessRecipe>> CRACKING_TYPE =
        RECIPE_TYPES.register("cracking", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "cracking")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, FluidProcessRecipe.Serializer> CRACKING_SERIALIZER =
        RECIPE_SERIALIZERS.register("cracking", () -> new FluidProcessRecipe.Serializer(FluidProcessRecipe.Kind.CRACKING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<FluidProcessRecipe>> FRACTIONING_TYPE =
        RECIPE_TYPES.register("fractioning", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "fractioning")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, FluidProcessRecipe.Serializer> FRACTIONING_SERIALIZER =
        RECIPE_SERIALIZERS.register("fractioning", () -> new FluidProcessRecipe.Serializer(FluidProcessRecipe.Kind.FRACTIONING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<BoilingRecipe>> BOILING_TYPE =
        RECIPE_TYPES.register("boiling", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "boiling")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, BoilingRecipe.Serializer> BOILING_SERIALIZER =
        RECIPE_SERIALIZERS.register("boiling", BoilingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<FluidEnergyRecipe>> HEAT_EXCHANGING_TYPE =
        RECIPE_TYPES.register("heat_exchanging", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "heat_exchanging")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, FluidEnergyRecipe.Serializer> HEAT_EXCHANGING_SERIALIZER =
        RECIPE_SERIALIZERS.register("heat_exchanging", () -> new FluidEnergyRecipe.Serializer(FluidEnergyRecipe.Kind.HEAT_EXCHANGING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<FluidEnergyRecipe>> HEAT_BOILING_TYPE =
        RECIPE_TYPES.register("heat_boiling", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "heat_boiling")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, FluidEnergyRecipe.Serializer> HEAT_BOILING_SERIALIZER =
        RECIPE_SERIALIZERS.register("heat_boiling", () -> new FluidEnergyRecipe.Serializer(FluidEnergyRecipe.Kind.HEAT_BOILING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<FluidEnergyRecipe>> TURBINE_TYPE =
        RECIPE_TYPES.register("turbine", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "turbine")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, FluidEnergyRecipe.Serializer> TURBINE_SERIALIZER =
        RECIPE_SERIALIZERS.register("turbine", () -> new FluidEnergyRecipe.Serializer(FluidEnergyRecipe.Kind.TURBINE));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<AnvilConstructionRecipe>> ANVIL_CONSTRUCTION_TYPE =
        RECIPE_TYPES.register("anvil_construction", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "anvil_construction")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, AnvilConstructionRecipe.Serializer> ANVIL_CONSTRUCTION_SERIALIZER =
        RECIPE_SERIALIZERS.register("anvil_construction", AnvilConstructionRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<AnvilSmithingRecipe>> ANVIL_SMITHING_TYPE =
        RECIPE_TYPES.register("anvil_smithing", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "anvil_smithing")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, AnvilSmithingRecipe.Serializer> ANVIL_SMITHING_SERIALIZER =
        RECIPE_SERIALIZERS.register("anvil_smithing", AnvilSmithingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<CrucibleSmeltingRecipe>> CRUCIBLE_SMELTING_TYPE =
        RECIPE_TYPES.register("crucible_smelting", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "crucible_smelting")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, CrucibleSmeltingRecipe.Serializer> CRUCIBLE_SMELTING_SERIALIZER =
        RECIPE_SERIALIZERS.register("crucible_smelting", CrucibleSmeltingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<CrucibleAlloyingRecipe>> CRUCIBLE_ALLOYING_TYPE =
        RECIPE_TYPES.register("crucible_alloying", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "crucible_alloying")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, CrucibleAlloyingRecipe.Serializer> CRUCIBLE_ALLOYING_SERIALIZER =
        RECIPE_SERIALIZERS.register("crucible_alloying", CrucibleAlloyingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<BobmazonOffer>> BOBMAZON_TYPE =
        RECIPE_TYPES.register("bobmazon", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "bobmazon")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, BobmazonOffer.Serializer> BOBMAZON_SERIALIZER =
        RECIPE_SERIALIZERS.register("bobmazon", BobmazonOffer.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<CastingRecipe>> CASTING_TYPE =
        RECIPE_TYPES.register("casting", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "casting")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, CastingRecipe.Serializer> CASTING_SERIALIZER =
        RECIPE_SERIALIZERS.register("casting", CastingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<WeldingRecipe>> WELDING_TYPE =
        RECIPE_TYPES.register("welding", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "welding")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, WeldingRecipe.Serializer> WELDING_SERIALIZER =
        RECIPE_SERIALIZERS.register("welding", WeldingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<CrystallizingRecipe>> CRYSTALLIZING_TYPE =
        RECIPE_TYPES.register("crystallizing", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "crystallizing")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, CrystallizingRecipe.Serializer> CRYSTALLIZING_SERIALIZER =
        RECIPE_SERIALIZERS.register("crystallizing", CrystallizingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<FluidProcessRecipe>> VACUUM_DISTILLING_TYPE =
        RECIPE_TYPES.register("vacuum_distilling", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "vacuum_distilling")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, FluidProcessRecipe.Serializer> VACUUM_DISTILLING_SERIALIZER =
        RECIPE_SERIALIZERS.register("vacuum_distilling", () -> new FluidProcessRecipe.Serializer(FluidProcessRecipe.Kind.VACUUM_DISTILLING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<FluidProcessRecipe>> REFORMING_TYPE =
        RECIPE_TYPES.register("reforming", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "reforming")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, FluidProcessRecipe.Serializer> REFORMING_SERIALIZER =
        RECIPE_SERIALIZERS.register("reforming", () -> new FluidProcessRecipe.Serializer(FluidProcessRecipe.Kind.REFORMING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<FluidProcessRecipe>> HYDROTREATING_TYPE =
        RECIPE_TYPES.register("hydrotreating", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "hydrotreating")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, FluidProcessRecipe.Serializer> HYDROTREATING_SERIALIZER =
        RECIPE_SERIALIZERS.register("hydrotreating", () -> new FluidProcessRecipe.Serializer(FluidProcessRecipe.Kind.HYDROTREATING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<FluidToItemRecipe>> SOLIDIFYING_TYPE =
        RECIPE_TYPES.register("solidifying", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "solidifying")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, FluidToItemRecipe.Serializer> SOLIDIFYING_SERIALIZER =
        RECIPE_SERIALIZERS.register("solidifying", () -> new FluidToItemRecipe.Serializer(FluidToItemRecipe.Kind.SOLIDIFYING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<FluidToItemRecipe>> COKING_TYPE =
        RECIPE_TYPES.register("coking", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "coking")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, FluidToItemRecipe.Serializer> COKING_SERIALIZER =
        RECIPE_SERIALIZERS.register("coking", () -> new FluidToItemRecipe.Serializer(FluidToItemRecipe.Kind.COKING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<LiquefyingRecipe>> LIQUEFYING_TYPE =
        RECIPE_TYPES.register("liquefying", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "liquefying")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, LiquefyingRecipe.Serializer> LIQUEFYING_SERIALIZER =
        RECIPE_SERIALIZERS.register("liquefying", LiquefyingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<MixingRecipe>> MIXING_TYPE =
        RECIPE_TYPES.register("mixing", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "mixing")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, MixingRecipe.Serializer> MIXING_SERIALIZER =
        RECIPE_SERIALIZERS.register("mixing", MixingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<CombinationRecipe>> COMBINATION_TYPE =
        RECIPE_TYPES.register("combination", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "combination")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, CombinationRecipe.Serializer> COMBINATION_SERIALIZER =
        RECIPE_SERIALIZERS.register("combination", CombinationRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<PlasmaHeatingRecipe>> PLASMA_HEATING_TYPE =
        RECIPE_TYPES.register("plasma_heating", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "plasma_heating")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, PlasmaHeatingRecipe.Serializer> PLASMA_HEATING_SERIALIZER =
        RECIPE_SERIALIZERS.register("plasma_heating", PlasmaHeatingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<ConversionRecipe>> FUSION_BREEDING_TYPE =
        RECIPE_TYPES.register("fusion_breeding", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "fusion_breeding")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, ConversionRecipe.Serializer> FUSION_BREEDING_SERIALIZER =
        RECIPE_SERIALIZERS.register("fusion_breeding", () -> new ConversionRecipe.Serializer(ConversionRecipe.Kind.FUSION_BREEDING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<SparkInfusionRecipe>> SPARK_INFUSION_TYPE =
        RECIPE_TYPES.register("spark_infusion", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "spark_infusion")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, SparkInfusionRecipe.Serializer> SPARK_INFUSION_SERIALIZER =
        RECIPE_SERIALIZERS.register("spark_infusion", SparkInfusionRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<ParticleCollisionRecipe>> PARTICLE_COLLISION_TYPE =
        RECIPE_TYPES.register("particle_collision", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "particle_collision")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, ParticleCollisionRecipe.Serializer> PARTICLE_COLLISION_SERIALIZER =
        RECIPE_SERIALIZERS.register("particle_collision", ParticleCollisionRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<BookCraftingRecipe>> BOOK_CRAFTING_TYPE =
        RECIPE_TYPES.register("book_crafting", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "book_crafting")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, BookCraftingRecipe.Serializer> BOOK_CRAFTING_SERIALIZER =
        RECIPE_SERIALIZERS.register("book_crafting", BookCraftingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<CyclotronRecipe>> CYCLOTRON_TYPE =
        RECIPE_TYPES.register("cyclotron", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "cyclotron")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, CyclotronRecipe.Serializer> CYCLOTRON_SERIALIZER =
        RECIPE_SERIALIZERS.register("cyclotron", CyclotronRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<ConversionRecipe>> TRANSMUTING_TYPE =
        RECIPE_TYPES.register("transmuting", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "transmuting")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, ConversionRecipe.Serializer> TRANSMUTING_SERIALIZER =
        RECIPE_SERIALIZERS.register("transmuting", () -> new ConversionRecipe.Serializer(ConversionRecipe.Kind.TRANSMUTING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<ConversionRecipe>> BREEDING_TYPE =
        RECIPE_TYPES.register("breeding", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "breeding")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, ConversionRecipe.Serializer> BREEDING_SERIALIZER =
        RECIPE_SERIALIZERS.register("breeding", () -> new ConversionRecipe.Serializer(ConversionRecipe.Kind.BREEDING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<ConversionRecipe>> WASTE_COOLING_TYPE =
        RECIPE_TYPES.register("waste_cooling", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "waste_cooling")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, ConversionRecipe.Serializer> WASTE_COOLING_SERIALIZER =
        RECIPE_SERIALIZERS.register("waste_cooling", () -> new ConversionRecipe.Serializer(ConversionRecipe.Kind.WASTE_COOLING));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<WasteDecayingRecipe>> WASTE_DECAYING_TYPE =
        RECIPE_TYPES.register("waste_decaying", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "waste_decaying")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, WasteDecayingRecipe.Serializer> WASTE_DECAYING_SERIALIZER =
        RECIPE_SERIALIZERS.register("waste_decaying", WasteDecayingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<IsotopeSeparatingRecipe>> ISOTOPE_SEPARATING_TYPE =
        RECIPE_TYPES.register("isotope_separating", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "isotope_separating")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, IsotopeSeparatingRecipe.Serializer> ISOTOPE_SEPARATING_SERIALIZER =
        RECIPE_SERIALIZERS.register("isotope_separating", IsotopeSeparatingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeType<?>, net.minecraft.world.item.crafting.RecipeType<OutgassingRecipe>> OUTGASSING_TYPE =
        RECIPE_TYPES.register("outgassing", () -> net.minecraft.world.item.crafting.RecipeType.simple(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "outgassing")));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, OutgassingRecipe.Serializer> OUTGASSING_SERIALIZER =
        RECIPE_SERIALIZERS.register("outgassing", OutgassingRecipe.Serializer::new);

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<RBMKPelletRecipe>> RBMK_PELLET_SERIALIZER =
        RECIPE_SERIALIZERS.register("rbmk_pellets", () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(RBMKPelletRecipe::new));

    public static final DeferredHolder<net.minecraft.world.item.crafting.RecipeSerializer<?>, net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<UnloadRodRecipe>> UNLOAD_ROD_SERIALIZER =
        RECIPE_SERIALIZERS.register("unload_reactor_rods", () -> new net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<>(UnloadRodRecipe::new));

    private HbmRecipeSerializers() {
    }

    public static void register(net.neoforged.bus.api.IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
