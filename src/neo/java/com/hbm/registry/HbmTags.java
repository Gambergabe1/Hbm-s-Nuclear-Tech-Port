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

public final class HbmTags {
    /** Armor that keeps out what a dark fusion core radiates, if all four pieces are worn. */
    public static final TagKey<Item> CORE_PROTECTION = modItem("core_protection");
    /** The same, but even right next to the core. */
    public static final TagKey<Item> HEAVY_CORE_PROTECTION = modItem("heavy_core_protection");

    /** Armor that keeps digamma radiation out, if all four pieces are worn. */
    public static final TagKey<Item> DIGAMMA_PROTECTION = modItem("digamma_protection");

    /** What may surround the coils of a particle accelerator. */
    public static final TagKey<Block> COLLIDER_PLATING = modBlock("collider_plating");
    /** What its analysis chamber is made of. */
    public static final TagKey<Block> COLLIDER_ANALYSIS = modBlock("collider_analysis");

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
