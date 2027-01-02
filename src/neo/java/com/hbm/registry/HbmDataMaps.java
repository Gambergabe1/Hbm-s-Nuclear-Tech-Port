package com.hbm.registry;

import com.hbm.api.fluid.FluidDanger;
import com.hbm.bomb.BombFiller;
import com.hbm.bomb.ModularCharge;
import com.hbm.darkfusion.DarkFusionCatalyst;
import com.hbm.darkfusion.DarkFusionCore;
import com.hbm.darkfusion.DarkFusionFuel;
import com.hbm.darkfusion.StabilizerLens;
import com.hbm.fusion.FusionPlasma;
import com.hbm.fusion.FusionShield;
import com.hbm.gas.Outgassing;
import com.hbm.gun.Ammunition;
import com.hbm.gun.Gun;
import com.hbm.gun.VolatileItem;
import com.hbm.reactor.FuelRod;
import com.hbm.reactor.SideBlock;
import com.hbm.safe.SafeCore;
import com.hbm.satellite.Satellite;
import com.hbm.satellite.SoyuzSkin;
import com.hbm.turret.Turret;
import com.hbm.HbmNuclearTech;
import com.hbm.armor.ArmorSet;
import com.hbm.armor.HbmHazardClass;
import com.hbm.gun.Grenade;
import com.hbm.missile.Missile;
import com.hbm.missile.MissilePart;
import com.hbm.watz.WatzFuel;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;

import java.util.List;

public final class HbmDataMaps {
    private static final Codec<Integer> TICKS = ExtraCodecs.POSITIVE_INT;
    private static final Codec<Integer> ENERGY = ExtraCodecs.POSITIVE_INT;

    /** What the decontaminator turns a block into, and how likely each attempt is to succeed. */
    public record Decontamination(Holder<Block> into, float chance) {
        public static final Codec<Decontamination> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            net.minecraft.core.registries.BuiltInRegistries.BLOCK.holderByNameCodec().fieldOf("into").forGetter(Decontamination::into),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(Decontamination::chance)
        ).apply(instance, Decontamination::new));
    }

    /** {@code data/hbm/data_maps/block/decontamination.json}. */
    public static final DataMapType<Block, Decontamination> DECONTAMINATION = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "decontamination"), Registries.BLOCK, Decontamination.CODEC).synced(Decontamination.CODEC, true).build();

    /** What tools do besides digging and hitting. */
    public static final DataMapType<Item, com.hbm.tool.ToolAbilities> TOOL_ABILITIES = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "tool_abilities"), Registries.ITEM, com.hbm.tool.ToolAbilities.CODEC).synced(com.hbm.tool.ToolAbilities.CODEC, true).build();

    /** How many ticks an item keeps the blast furnace running; {@code data/hbm/data_maps/item/blast_furnace_fuels.json}. */
    public static final DataMapType<Item, Integer> BLAST_FURNACE_FUELS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "blast_furnace_fuels"), Registries.ITEM, TICKS)
        .synced(TICKS, true)
        .build();

    /** How a firebox burns an item, compared to a furnace; items without an entry burn as in one. */
    public record FireboxFuel(float time, float heat) {
        private static final FireboxFuel DEFAULT = new FireboxFuel(1.0F, 1.0F);
        private static final Codec<FireboxFuel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("time", 1.0F).forGetter(FireboxFuel::time),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("heat", 1.0F).forGetter(FireboxFuel::heat)
        ).apply(instance, FireboxFuel::new));
    }

    /** {@code data/hbm/data_maps/item/firebox_fuels.json}. */
    public static final DataMapType<Item, FireboxFuel> FIREBOX_FUELS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "firebox_fuels"), Registries.ITEM, FireboxFuel.CODEC)
        .synced(FireboxFuel.CODEC, true)
        .build();

    /** What a gas flare makes out of a fluid, in HE per mB, and a fluid burner, in TU per mB; {@code data/hbm/data_maps/fluid/flare_fuels.json}. */
    public static final DataMapType<Fluid, Integer> FLARE_FUELS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "flare_fuels"), Registries.FLUID, ENERGY)
        .synced(ENERGY, true)
        .build();

    /** What kind of engine burns a fuel. */
    public enum FuelGrade implements StringRepresentable {
        LOW, MEDIUM, HIGH, AERO, GAS;

        private static final Codec<FuelGrade> CODEC = StringRepresentable.fromEnum(FuelGrade::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public Component displayName() {
            return Component.translatable("trait.fuelgrade." + getSerializedName());
        }
    }

    /**
     * How a fluid burns in an engine.
     *
     * @param energy what an engine without losses makes out of a bucket, in HE
     */
    public record CombustionFuel(FuelGrade grade, int energy) {
        private static final Codec<CombustionFuel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            FuelGrade.CODEC.fieldOf("grade").forGetter(CombustionFuel::grade),
            ENERGY.fieldOf("energy").forGetter(CombustionFuel::energy)
        ).apply(instance, CombustionFuel::new));
    }

    /** {@code data/hbm/data_maps/fluid/combustion_fuels.json}. */
    public static final DataMapType<Fluid, CombustionFuel> COMBUSTION_FUELS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "combustion_fuels"), Registries.FLUID, CombustionFuel.CODEC)
        .synced(CombustionFuel.CODEC, true)
        .build();

    /**
     * What makes an item a mold.
     *
     * @param capacity how much metal it takes
     * @param large    whether it goes into the full size basin instead of the shallow one
     */
    public record Mold(int capacity, boolean large) {
        private static final Codec<Mold> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("capacity").forGetter(Mold::capacity),
            Codec.BOOL.optionalFieldOf("large", false).forGetter(Mold::large)
        ).apply(instance, Mold::new));
    }

    /** What an item adds to a modular bomb. */
    public static final DataMapType<Item, ModularCharge> MODULAR_BOMB_ITEMS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "modular_bomb_items"), Registries.ITEM, ModularCharge.CODEC).synced(ModularCharge.CODEC, true).build();
    /** What a bucket of a fluid adds to a modular bomb, in whatever container it is. */
    public static final DataMapType<Fluid, ModularCharge> MODULAR_BOMB_FLUIDS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "modular_bomb_fluids"), Registries.FLUID, ModularCharge.CODEC).synced(ModularCharge.CODEC, true).build();
    /** What the two extra items in a multi purpose bomb do. */
    public static final DataMapType<Item, BombFiller> MULTI_BOMB_FILLERS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "multi_bomb_fillers"), Registries.ITEM, BombFiller.CODEC).synced(BombFiller.CODEC, true).build();

    /** For how much longer than in other furnaces a fuel burns in an iron furnace. */
    public static final DataMapType<Item, Float> IRON_FURNACE_FUELS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "iron_furnace_fuels"), Registries.ITEM, ExtraCodecs.POSITIVE_FLOAT).synced(ExtraCodecs.POSITIVE_FLOAT, true).build();
    /** What share of another result an item gives in a steel furnace, in percent. */
    public static final DataMapType<Item, Integer> STEEL_FURNACE_BONUS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "steel_furnace_bonus"), Registries.ITEM, ExtraCodecs.POSITIVE_INT).synced(ExtraCodecs.POSITIVE_INT, true).build();
    /** What the signs on large tanks warn of. */
    public static final DataMapType<Fluid, FluidDanger> FLUID_DANGERS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "fluid_dangers"), Registries.FLUID, FluidDanger.CODEC).synced(FluidDanger.CODEC, true).build();

    /** {@code data/hbm/data_maps/item/molds.json}. */
    public static final DataMapType<Item, Mold> MOLDS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "molds"), Registries.ITEM, Mold.CODEC)
        .synced(Mold.CODEC, true)
        .build();

    /**
     * What an item does to whoever carries it.
     *
     * @param radiation in RAD/s for a single item
     * @param heat      for how many seconds it sets the carrier on fire, unless they are wet
     * @param blinding  whether looking at it blinds
     * @param digamma   in DRX/s for a single item
     * @param explosionRadius how large it blows up after some time, or 0 if it does not
     * @param asbestos  how much asbestos gets into the lungs
     * @param coal      how much coal dust gets into the lungs
     */
    public record Hazards(float radiation, float heat, boolean blinding, float digamma, int explosionRadius, float asbestos, float coal) {
        public static final Hazards NONE = new Hazards(0.0F, 0.0F, false, 0.0F, 0, 0.0F, 0.0F);
        private static final Codec<Hazards> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("radiation", 0.0F).forGetter(Hazards::radiation),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("heat", 0.0F).forGetter(Hazards::heat),
            Codec.BOOL.optionalFieldOf("blinding", false).forGetter(Hazards::blinding),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("digamma", 0.0F).forGetter(Hazards::digamma),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("explosion_radius", 0).forGetter(Hazards::explosionRadius),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("asbestos", 0.0F).forGetter(Hazards::asbestos),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("coal", 0.0F).forGetter(Hazards::coal)
        ).apply(instance, Hazards::new));
    }

    /** {@code data/hbm/data_maps/item/hazards.json}. */
    public static final DataMapType<Item, Hazards> HAZARDS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "hazards"), Registries.ITEM, Hazards.CODEC)
        .synced(Hazards.CODEC, true)
        .build();

    /**
     * What becomes of a creature that has taken too much radiation.
     *
     * @param rads   how much it has to take
     * @param chance how likely it is to survive as something else instead of dying
     */
    public record Mutation(EntityType<?> into, float rads, float chance) {
        private static final Codec<Mutation> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("into").forGetter(Mutation::into),
            ExtraCodecs.POSITIVE_FLOAT.fieldOf("rads").forGetter(Mutation::rads),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(Mutation::chance)
        ).apply(instance, Mutation::new));
    }

    /** {@code data/hbm/data_maps/entity_type/radiation_mutations.json}. */
    public static final DataMapType<EntityType<?>, Mutation> RADIATION_MUTATIONS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "radiation_mutations"), Registries.ENTITY_TYPE, Mutation.CODEC)
        .build();

    /**
     * What a fuel does in a breeding reactor.
     *
     * @param heat       how hot it gets; recipes that need more do not run, and those that need less run faster
     * @param operations how many items one piece of fuel is good for
     */
    public record BreederFuel(int heat, int operations) {
        private static final Codec<BreederFuel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("heat").forGetter(BreederFuel::heat),
            ExtraCodecs.POSITIVE_INT.fieldOf("operations").forGetter(BreederFuel::operations)
        ).apply(instance, BreederFuel::new));
    }

    /** {@code data/hbm/data_maps/item/breeder_fuels.json}. */
    public static final DataMapType<Item, BreederFuel> BREEDER_FUELS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "breeder_fuels"), Registries.ITEM, BreederFuel.CODEC)
        .synced(BreederFuel.CODEC, true)
        .build();

    private HbmDataMaps() {
    }

    /** {@code data/hbm/data_maps/block/turrets.json}. */
    public static final DataMapType<Block, Turret> TURRETS = DataMapType
        .builder(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "turrets"), Registries.BLOCK, Turret.CODEC)
        .synced(Turret.CODEC, true)
        .build();

    /** Items that shoot. */
    public static final DataMapType<Item, Gun> GUNS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "guns"), Registries.ITEM, Gun.CODEC).synced(Gun.CODEC, true).build();
    /** Items that guns can fire; which guns is up to the guns. */
    public static final DataMapType<Item, Ammunition> AMMUNITION = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "ammunition"), Registries.ITEM, Ammunition.CODEC).synced(Ammunition.CODEC, true).build();
    /** Items that can be thrown and go off. */
    public static final DataMapType<Item, Grenade> GRENADES = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "grenades"), Registries.ITEM, Grenade.CODEC).synced(Grenade.CODEC, true).build();
    /** Items that launch pads can fire. */
    public static final DataMapType<Item, Missile> MISSILES = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "missiles"), Registries.ITEM, Missile.CODEC).synced(Missile.CODEC, true).build();
    /** Items that custom missiles are made of. */
    public static final DataMapType<Item, MissilePart> MISSILE_PARTS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "missile_parts"), Registries.ITEM, MissilePart.CODEC).synced(MissilePart.CODEC, true).build();
    /** Items that a Soyuz can take into orbit. */
    public static final DataMapType<Item, Satellite> SATELLITES = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "satellites"), Registries.ITEM, Satellite.CODEC).synced(Satellite.CODEC, true).build();
    /** Items that the Soyuz launcher takes as a rocket. */
    public static final DataMapType<Item, SoyuzSkin> SOYUZ_ROCKETS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "soyuz_rockets"), Registries.ITEM, SoyuzSkin.CODEC).synced(SoyuzSkin.CODEC, true).build();
    /** The color in which a scanning satellite shows a block; it does not show those without one. */
    public static final DataMapType<Block, TextColor> ORE_SCAN_COLORS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "ore_scan_colors"), Registries.BLOCK, TextColor.CODEC).synced(TextColor.CODEC, true).build();
    /** What ores there are in meteorites, and how common they are. */
    public static final DataMapType<Block, Integer> METEORITE_ORES = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "meteorite_ores"), Registries.BLOCK, ExtraCodecs.POSITIVE_INT).build();
    /** What items do when they are dropped. */
    public static final DataMapType<Item, VolatileItem> VOLATILE_ITEMS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "volatile_items"), Registries.ITEM, VolatileItem.CODEC).build();

    /** What fluids do in a fusion reactor. */
    public static final DataMapType<Fluid, FusionPlasma> FUSION_PLASMAS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "fusion_plasmas"), Registries.FLUID, FusionPlasma.CODEC).synced(FusionPlasma.CODEC, true).build();
    /** Items that line a fusion reactor. */
    public static final DataMapType<Item, FusionShield> FUSION_SHIELDS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "fusion_shields"), Registries.ITEM, FusionShield.CODEC).synced(FusionShield.CODEC, true).build();

    /** Items that start the reaction in a dark fusion core. */
    public static final DataMapType<Item, DarkFusionCatalyst> DFC_CATALYSTS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "dfc_catalysts"), Registries.ITEM, DarkFusionCatalyst.CODEC).synced(DarkFusionCatalyst.CODEC, true).build();
    /** Items at the heart of a dark fusion core. */
    public static final DataMapType<Item, DarkFusionCore> DFC_CORES = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "dfc_cores"), Registries.ITEM, DarkFusionCore.CODEC).synced(DarkFusionCore.CODEC, true).build();
    /** Lenses for the stabilizers of a dark fusion core. */
    public static final DataMapType<Item, StabilizerLens> DFC_LENSES = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "dfc_lenses"), Registries.ITEM, StabilizerLens.CODEC).synced(StabilizerLens.CODEC, true).build();
    /** Fluids that a dark fusion core burns. */
    public static final DataMapType<Fluid, DarkFusionFuel> DFC_FUELS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "dfc_fuels"), Registries.FLUID, DarkFusionFuel.CODEC).synced(DarkFusionFuel.CODEC, true).build();
    /** How much speed a coil gives to the particles in an accelerator, which costs them as much charge. */
    public static final DataMapType<Block, Integer> COLLIDER_COILS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "collider_coils"), Registries.BLOCK, ExtraCodecs.POSITIVE_INT).synced(ExtraCodecs.POSITIVE_INT, true).build();
    /** Items that the S.A.F.E. reactor makes power with. */
    public static final DataMapType<Item, SafeCore> SAFE_CORES = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "safe_cores"), Registries.ITEM, SafeCore.CODEC).synced(SafeCore.CODEC, true).build();

    /** The hazards that a helmet, or something built into it, keeps out without a filter. */
    public static final DataMapType<Item, List<HbmHazardClass>> HAZARD_PROTECTION = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "hazard_protection"), Registries.ITEM, HbmHazardClass.CODEC.listOf()).synced(HbmHazardClass.CODEC.listOf(), true).build();
    /** What a full set of armor does, by chestplate. */
    public static final DataMapType<Item, ArmorSet> ARMOR_SETS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "armor_sets"), Registries.ITEM, ArmorSet.CODEC).synced(ArmorSet.CODEC, true).build();

    /** Rods that nuclear reactors burn. */
    public static final DataMapType<Item, FuelRod> REACTOR_RODS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "reactor_rods"), Registries.ITEM, FuelRod.CODEC).synced(FuelRod.CODEC, true).build();

    /** Blocks that change how a nuclear reactor they touch works. */
    public static final DataMapType<Block, SideBlock> REACTOR_SIDE_BLOCKS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "reactor_side_blocks"), Registries.BLOCK, SideBlock.CODEC).synced(SideBlock.CODEC, true).build();

    /** Items that a Watz reactor runs on or is slowed down with. */
    public static final DataMapType<Item, WatzFuel> WATZ_FUELS = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "watz_fuels"), Registries.ITEM, WatzFuel.CODEC).synced(WatzFuel.CODEC, true).build();

    /** What a rivet gun turns a block into, and which bolts it takes. */
    public record Bolting(Holder<Block> into, SizedIngredient bolts) {
        private static final Codec<Bolting> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.BLOCK.holderByNameCodec().fieldOf("into").forGetter(Bolting::into),
            SizedIngredient.FLAT_CODEC.fieldOf("bolts").forGetter(Bolting::bolts)
        ).apply(instance, Bolting::new));
    }

    /** {@code data/hbm/data_maps/block/bolting.json}. */
    public static final DataMapType<Block, Bolting> BOLTING = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "bolting"), Registries.BLOCK, Bolting.CODEC).synced(Bolting.CODEC, true).build();

    /** Gas that gets out of blocks; {@code data/hbm/data_maps/block/outgassing.json}. */
    public static final DataMapType<Block, Outgassing> OUTGASSING = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "outgassing"), Registries.BLOCK, Outgassing.CODEC).synced(Outgassing.CODEC, true).build();

    /** How much a geothermal generator next to a block makes, in HE per tick; {@code data/hbm/data_maps/block/geothermal_heat.json}. Hot liquids work without an entry. */
    public static final DataMapType<Block, Integer> GEOTHERMAL_HEAT = DataMapType.builder(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "geothermal_heat"), Registries.BLOCK, ENERGY).synced(ENERGY, true).build();

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(GEOTHERMAL_HEAT);
        event.register(OUTGASSING);
        event.register(WATZ_FUELS);
        event.register(REACTOR_RODS);
        event.register(REACTOR_SIDE_BLOCKS);
        event.register(BOLTING);
        event.register(TOOL_ABILITIES);
        event.register(HAZARD_PROTECTION);
        event.register(ARMOR_SETS);
        event.register(DECONTAMINATION);
        event.register(BLAST_FURNACE_FUELS);
        event.register(FLARE_FUELS);
        event.register(COMBUSTION_FUELS);
        event.register(FIREBOX_FUELS);
        event.register(IRON_FURNACE_FUELS);
        event.register(STEEL_FURNACE_BONUS);
        event.register(FLUID_DANGERS);
        event.register(MODULAR_BOMB_ITEMS);
        event.register(MODULAR_BOMB_FLUIDS);
        event.register(MULTI_BOMB_FILLERS);
        event.register(MOLDS);
        event.register(BREEDER_FUELS);
        event.register(HAZARDS);
        event.register(RADIATION_MUTATIONS);
        event.register(GUNS);
        event.register(AMMUNITION);
        event.register(VOLATILE_ITEMS);
        event.register(GRENADES);
        event.register(MISSILES);
        event.register(MISSILE_PARTS);
        event.register(SATELLITES);
        event.register(SOYUZ_ROCKETS);
        event.register(ORE_SCAN_COLORS);
        event.register(METEORITE_ORES);
        event.register(TURRETS);
        event.register(FUSION_PLASMAS);
        event.register(FUSION_SHIELDS);
        event.register(COLLIDER_COILS);
        event.register(SAFE_CORES);
        event.register(DFC_CATALYSTS);
        event.register(DFC_CORES);
        event.register(DFC_LENSES);
        event.register(DFC_FUELS);
    }

    public static int flareFuel(FluidStack fluid) {
        Integer energy = fluid.getFluidHolder().getData(FLARE_FUELS);
        return energy == null ? 0 : energy;
    }

    /** Null if no engine burns the fluid. */
    @Nullable
    public static CombustionFuel combustionFuel(FluidStack fluid) {
        return fluid.getFluidHolder().getData(COMBUSTION_FUELS);
    }

    public static FireboxFuel fireboxFuel(ItemStack stack) {
        FireboxFuel fuel = stack.getItemHolder().getData(FIREBOX_FUELS);
        return fuel == null ? FireboxFuel.DEFAULT : fuel;
    }

    /** How long an item burns in a firebox, in ticks. */
    public static int fireboxBurnTime(ItemStack stack) {
        return stack.isEmpty() ? 0 : (int) (stack.getBurnTime(null) * fireboxFuel(stack).time());
    }

    /** Null if the item is not a mold. */
    @Nullable
    public static Mold mold(ItemStack stack) {
        return stack.getItemHolder().getData(MOLDS);
    }

    /** Null if breeding reactors do not run on the item. */
    @Nullable
    public static BreederFuel breederFuel(ItemStack stack) {
        return stack.getItemHolder().getData(BREEDER_FUELS);
    }

    public static int blastFurnaceFuel(ItemStack stack) {
        Integer ticks = stack.getItemHolder().getData(BLAST_FURNACE_FUELS);
        return ticks == null ? 0 : ticks;
    }

    public static Hazards hazards(ItemStack stack) {
        Hazards hazards = stack.getItemHolder().getData(HAZARDS);
        return hazards == null ? Hazards.NONE : hazards;
    }

    /** In RAD/s for a single item, with what it was contaminated with. */
    public static float radiation(ItemStack stack) {
        return stack.isEmpty() ? 0.0F : hazards(stack).radiation() + stack.getOrDefault(HbmDataComponents.ITEM_RADIATION, 0.0F);
    }

    /** How long an item burns in an iron furnace, in ticks. */
    public static int ironFurnaceBurnTime(ItemStack stack) {
        Float factor = stack.isEmpty() ? null : stack.getItemHolder().getData(IRON_FURNACE_FUELS);
        return (int) (stack.getBurnTime(RecipeType.SMELTING) * (factor == null ? 1.0F : factor));
    }

    /** What share of another result an item gives in a steel furnace, in percent. */
    public static int steelFurnaceBonus(ItemStack stack) {
        Integer bonus = stack.getItemHolder().getData(STEEL_FURNACE_BONUS);
        return bonus == null ? 0 : bonus;
    }

    public static BombFiller bombFiller(ItemStack stack) {
        BombFiller filler = stack.isEmpty() ? null : stack.getItemHolder().getData(MULTI_BOMB_FILLERS);
        return filler == null ? BombFiller.NOTHING : filler;
    }

    public static FluidDanger fluidDanger(FluidStack fluid) {
        FluidDanger danger = fluid.getFluidHolder().getData(FLUID_DANGERS);
        return danger == null ? FluidDanger.NONE : danger;
    }

    /** Null if radiation simply kills the creature. */
    @Nullable
    public static Mutation mutation(EntityType<?> type) {
        return type.builtInRegistryHolder().getData(RADIATION_MUTATIONS);
    }
}
