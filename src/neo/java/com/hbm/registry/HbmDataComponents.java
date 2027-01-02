package com.hbm.registry;

import com.hbm.airstrike.Airstrike;
import com.hbm.guide.GuideBook;
import com.hbm.machine.InstantStructure;
import com.hbm.missile.MissileAssembly;
import com.hbm.missile.MissileTarget;
import com.hbm.HbmNuclearTech;
import com.hbm.foundry.Metal;
import com.hbm.rbmk.RBMKFuelState;
import com.hbm.gun.LoadedMagazine;
import com.hbm.siren.SirenTrack;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

public final class HbmDataComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, HbmNuclearTech.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> ENERGY = register("energy", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> ITEM_RADIATION = register("item_radiation", builder -> builder.persistent(Codec.FLOAT).networkSynchronized(ByteBufCodecs.FLOAT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> ARMOR_MODS = register("armor_mods", builder -> builder.persistent(CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.COMPOUND_TAG));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> GAS_MASK_FILTER = register("gas_mask_filter", builder -> builder.persistent(CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.COMPOUND_TAG));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<RBMKFuelState>> RBMK_FUEL = register("rbmk_fuel", builder -> builder.persistent(RBMKFuelState.CODEC).networkSynchronized(RBMKFuelState.STREAM_CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> RBMK_PELLET_GRADE = register("rbmk_pellet_grade", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> RBMK_LINK = register("rbmk_link", builder -> builder.persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC));
    /** The blocks that a detonator sets off. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<BlockPos>>> DETONATOR_TARGETS = register("detonator_targets", builder -> builder.persistent(BlockPos.CODEC.listOf()).networkSynchronized(BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list())));
    /** Whether a survey scanner looks for buildings instead of ores. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SCANS_STRUCTURES = register("scans_structures", builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    /** Ticks until a hot piece of metal is cold. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> HEAT = register("heat", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** When a pellet started to decay, in ticks of real time. */
    /** For how many ticks an unstable item has been carried around. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> INSTABILITY = register("instability", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> DECAY_START = register("decay_start", builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TIMES_FORGED = register("times_forged", builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** Food that kills whoever eats it. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> POISONED = register("poisoned", builder -> builder.persistent(Unit.CODEC).networkSynchronized(StreamCodec.unit(Unit.INSTANCE)));
    /** Where a missile is supposed to go. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MissileAssembly>> MISSILE_ASSEMBLY = register("missile_assembly", builder -> builder.persistent(MissileAssembly.CODEC).networkSynchronized(MissileAssembly.STREAM_CODEC));
    /** The channel of a satellite and of everything that talks to it. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SATELLITE_FREQUENCY = register("satellite_frequency", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MissileTarget>> MISSILE_TARGET = register("missile_target", builder -> builder.persistent(MissileTarget.CODEC).networkSynchronized(MissileTarget.STREAM_CODEC));
    /** What a fluid container holds. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID = register("fluid", builder -> builder.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));
    /** The recipe an assembly template stands for. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> ASSEMBLY_RECIPE = register("assembly_recipe", builder -> builder.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC));

    /** The recipe a chemistry template stands for. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> CHEMISTRY_RECIPE = register("chemistry_recipe", builder -> builder.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC));

    /** The recipe a crucible template stands for. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> CRUCIBLE_RECIPE = register("crucible_recipe", builder -> builder.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC));
    /** What foundry scraps are made of. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Metal>> METAL = register("metal", builder -> builder.persistent(Metal.CODEC).networkSynchronized(Metal.STREAM_CODEC).cacheEncoding());
    /** What is in the magazine of a gun. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<LoadedMagazine>> LOADED_MAGAZINE = register("loaded_magazine", builder -> builder.persistent(LoadedMagazine.CODEC).networkSynchronized(LoadedMagazine.STREAM_CODEC));

    /** What is in a manual. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<GuideBook>>> GUIDE_BOOK = register("guide_book", builder -> builder.persistent(GuideBook.CODEC).networkSynchronized(GuideBook.STREAM_CODEC));
    /** How many shots an energy gun or cell holds. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> GUN_CHARGE = register("gun_charge", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** When the charge that is being put in is there, in game time. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> GUN_PUMPED_AT = register("gun_pumped_at", builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));
    /** Whom a dart gun has hit last. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> TRACKED_PLAYER = register("tracked_player", builder -> builder.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    /** Names of the players whom a turret with this chip leaves alone. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<String>>> TURRET_WHITELIST = register("turret_whitelist", builder -> builder.persistent(Codec.STRING.listOf()).networkSynchronized(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list())));
    /** The turret that a controller aims. */
    /** What a tool will connect something to. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> LINKED_POS = register("linked_pos", builder -> builder.persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> TURRET_LINK = register("turret_link", builder -> builder.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC));

    /** How much the lens of a stabilizer has been through. */
    /** How much flux a pellet has given off or taken in so far. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Double>> WATZ_FLUX_USED = register("watz_flux_used", builder -> builder.persistent(Codec.DOUBLE).networkSynchronized(ByteBufCodecs.DOUBLE));
    /** For how many ticks a fuel rod has been used. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> REACTOR_ROD_USE = register("reactor_rod_use", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** What a structure wand builds. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<InstantStructure>>> WAND_STRUCTURE = register("wand_structure", builder -> builder.persistent(InstantStructure.CODEC).networkSynchronized(InstantStructure.STREAM_CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> LENS_WEAR = register("lens_wear", builder -> builder.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    /** Which of its abilities a tool uses, counted from 1; 0 is none. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TOOL_MODE = register("tool_mode", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** How many strikes the blade of a crucible has left. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CRUCIBLE_CHARGES = register("crucible_charges", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** Where a compass points to. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> COMPASS_TARGET = register("compass_target", builder -> builder.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC));
    /** MK Unicorn is on it. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> CONTAMINATED = register("contaminated", builder -> builder.persistent(Unit.CODEC));

    /** The pin configuration of a key or padlock. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> KEY_PINS = register("key_pins", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    /** How likely a bobby pin opens a padlock. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> PICK_CHANCE = register("pick_chance", builder -> builder.persistent(Codec.floatRange(0.0F, 1.0F)).networkSynchronized(ByteBufCodecs.FLOAT));
    /** What is on a cassette. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<SirenTrack>>> SIREN_TRACK = register("siren_track", builder -> builder.persistent(SirenTrack.CODEC).networkSynchronized(SirenTrack.STREAM_CODEC));
    /** What an airstrike designator calls. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<Airstrike>>> AIRSTRIKE = register("airstrike", builder -> builder.persistent(Airstrike.CODEC).networkSynchronized(Airstrike.STREAM_CODEC));

    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return COMPONENTS.register(name, () -> builder.apply(DataComponentType.builder()).build());
    }

    private HbmDataComponents() {
    }
}
