package com.hbm.registry;

import com.hbm.HbmNuclearTech;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

public final class HbmTags {
    /** What the clock of a balefire bomb runs on; they have to be full. */
    public static final TagKey<Item> BALEFIRE_BOMB_BATTERIES = modItem("balefire_bomb_batteries");
    /** A modular bomb with one of these falls to the ground before it goes off. */
    public static final TagKey<Item> DROPS_MODULAR_BOMB = modItem("drops_modular_bomb");
    /** What an arc furnace takes as electrodes; those with durability wear out. */
    public static final TagKey<Item> ARC_ELECTRODES = modItem("arc_electrodes");
    /** Armor that keeps out what a dark fusion core radiates, if all four pieces are worn. */
    public static final TagKey<Item> CORE_PROTECTION = modItem("core_protection");
    /** The same, but even right next to the core. */
    public static final TagKey<Item> HEAVY_CORE_PROTECTION = modItem("heavy_core_protection");

    /** Armor that keeps digamma radiation out, if all four pieces are worn. */
    public static final TagKey<Item> DIGAMMA_PROTECTION = modItem("digamma_protection");

    /** Only some tools and explosions get through these. */
    public static final TagKey<Block> DEPTH_ROCK = modBlock("depth_rock");
    /** Blocks that there is too much of to mine all that are connected. */
    public static final TagKey<Block> VEIN_MINER_IMMUNE = modBlock("vein_miner_immune");
    /** What goes into missiles that burn solid fuel. */
    public static final TagKey<Item> MISSILE_SOLID_FUEL = modItem("missile_solid_fuel");
    /** What a Soyuz burns. */
    public static final TagKey<Fluid> SOYUZ_FUEL = modFluid("soyuz_fuel");
    public static final TagKey<Fluid> SOYUZ_OXIDIZER = modFluid("soyuz_oxidizer");
    /** What the legs of the Soyuz launcher can be made of. */
    public static final TagKey<Block> SOYUZ_LAUNCHER_CONCRETE = modBlock("soyuz_launcher_concrete");
    /** What shows up on a radar. */
    public static final TagKey<EntityType<?>> MISSILES = modEntityType("missiles");
    /** Money. */
    public static final TagKey<Item> BOTTLE_CAPS = modItem("bottle_caps");
    /** Held, it keeps one away from dangerous items: no burns and much less radiation. */
    public static final TagKey<Item> REACHERS = modItem("reachers");
    /** Helmets with which one can eat metal. */
    public static final TagKey<Item> IRON_TEETH = modItem("iron_teeth");
    /** Loads a bolt gun. */
    public static final TagKey<Item> BOLTS = modItem("bolts");
    /** Four pieces of it keep electric arcs away. */
    public static final TagKey<Item> FARADAY_ARMOR = modItem("faraday_armor");
    /** What the FBI smashes on its way. */
    public static final TagKey<Block> RAIDED = modBlock("raided");
    /** What a chainsaw gets out of creatures. */
    public static final TagKey<Item> CHAINSAW_DROPS = modItem("chainsaw_drops");

    /** What may surround the coils of a particle accelerator. */
    /** Radiation of a reactor does not get through these. */
    public static final TagKey<Block> RADIATION_SHIELDING = modBlock("radiation_shielding");
    /** What may be at the top and the bottom of a factory. */
    public static final TagKey<Block> TITANIUM_FACTORY_PORTS = modBlock("titanium_factory_ports");
    public static final TagKey<Block> ADVANCED_FACTORY_PORTS = modBlock("advanced_factory_ports");
    /** A tesla coil on top of one of these always has power. */
    public static final TagKey<Block> TESLA_POWER_SOURCES = modBlock("tesla_power_sources");
    public static final TagKey<Block> COLLIDER_PLATING = modBlock("collider_plating");
    /** What its analysis chamber is made of. */
    public static final TagKey<Block> COLLIDER_ANALYSIS = modBlock("collider_analysis");
    /** What a Watz reactor can be cooled with, as long as there is a heat boiling recipe for it. */
    public static final TagKey<Fluid> WATZ_COOLANTS = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "watz_coolants"));

    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static final String COMMON_NAMESPACE = "c";

    private HbmTags() {
    }

    public static TagKey<Item> commonItem(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(COMMON_NAMESPACE, path));
    }

    public static TagKey<Block> commonBlock(String path) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(COMMON_NAMESPACE, path));
    }

    public static TagKey<Item> commonIngot(String material) {
        return commonItem("ingots/" + material);
    }

    public static TagKey<Item> commonPlate(String material) {
        return commonItem("plates/" + material);
    }

    public static TagKey<Item> commonOreItem(String material) {
        return commonItem("ores/" + material);
    }

    public static TagKey<Block> commonOreBlock(String material) {
        return commonBlock("ores/" + material);
    }

    public static TagKey<Item> commonStorageBlockItem(String material) {
        return commonItem("storage_blocks/" + material);
    }

    public static TagKey<Block> commonStorageBlock(String material) {
        return commonBlock("storage_blocks/" + material);
    }

    public static TagKey<EntityType<?>> modEntityType(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, path));
    }

    public static TagKey<Fluid> modFluid(String path) {
        return TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, path));
    }

    public static TagKey<Item> modItem(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, path));
    }

    public static TagKey<Block> modBlock(String path) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, path));
    }

    public static TagKey<Item> monoMasks() {
        return modItem("mono_masks");
    }

    public static TagKey<Item> monoMaskAttachments() {
        return modItem("mono_mask_attachments");
    }

    public static TagKey<Item> pressStamps() {
        return modItem("press_stamps");
    }

    /** Whether every piece of armor belongs to the tag. */
    public static boolean wearsFully(LivingEntity living, TagKey<Item> armor) {
        for (EquipmentSlot slot : ARMOR) {
            if (!living.getItemBySlot(slot).is(armor)) {
                return false;
            }
        }
        return true;
    }

    public static boolean itemMatches(ItemStack stack, TagKey<Item> tag) {
        return !stack.isEmpty() && stack.is(tag);
    }
}
