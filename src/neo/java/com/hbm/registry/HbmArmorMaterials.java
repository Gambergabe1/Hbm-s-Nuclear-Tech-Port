package com.hbm.registry;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.hbm.HbmNuclearTech;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HbmArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
        DeferredRegister.create(Registries.ARMOR_MATERIAL, HbmNuclearTech.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HAZMAT = ARMOR_MATERIALS.register(
        "hazmat",
        () -> createMaterial("hazmat", 2, 5, 4, 1, 5, 0.0F, () -> Ingredient.of(HbmItems.HAZMAT_CLOTH.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HAZMAT_RED = ARMOR_MATERIALS.register(
        "hazmat_red",
        () -> createMaterial("hazmat_red", 2, 5, 4, 1, 5, 0.0F, () -> Ingredient.of(HbmItems.HAZMAT_CLOTH_RED.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HAZMAT_GREY = ARMOR_MATERIALS.register(
        "hazmat_grey",
        () -> createMaterial("hazmat_grey", 2, 5, 4, 1, 5, 0.0F, () -> Ingredient.of(HbmItems.HAZMAT_CLOTH_GREY.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HAZMAT_PAA = ARMOR_MATERIALS.register(
        "hazmat_paa",
        () -> createMaterial("hazmat_paa", 3, 8, 6, 3, 25, 2.0F, () -> Ingredient.of(HbmItems.PLATE_ADVANCED_ALLOY.get()))
    );

    // --- ArmorFSB materials (legacy EnumHelper.addArmorMaterial defense arrays were
    //     [boots, legs, chest, helmet]) ---
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> PAA = ARMOR_MATERIALS.register(
        "paa",
        () -> createMaterial("paa", 3, 8, 6, 3, 25, 2.0F, () -> Ingredient.of(HbmItems.PLATE_PAA.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SCHRABIDIUM = ARMOR_MATERIALS.register(
        "schrabidium",
        () -> createMaterial("schrabidium", 3, 8, 6, 3, 50, 2.0F, () -> Ingredient.of(HbmItems.INGOT_SCHRABIDIUM.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ARMOR_STEEL = ARMOR_MATERIALS.register(
        "armor_steel",
        () -> createMaterial("armor_steel", 2, 6, 5, 2, 5, 0.0F, () -> Ingredient.of(HbmItems.INGOT_STEEL.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ARMOR_ALLOY = ARMOR_MATERIALS.register(
        "armor_alloy",
        () -> createMaterial("armor_alloy", 3, 8, 6, 3, 12, 0.0F, () -> Ingredient.of(HbmItems.INGOT_ADVANCED_ALLOY.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ARMOR_TITANIUM = ARMOR_MATERIALS.register(
        "armor_titanium",
        () -> createMaterial("armor_titanium", 3, 8, 6, 3, 9, 2.0F, () -> Ingredient.of(HbmItems.INGOT_TITANIUM.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CMB = ARMOR_MATERIALS.register(
        "cmb",
        () -> createMaterial("cmb", 3, 8, 6, 3, 50, 2.0F, () -> Ingredient.of(HbmItems.INGOT_COMBINE_STEEL.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SECURITY = ARMOR_MATERIALS.register(
        "security",
        () -> createMaterial("security", 3, 8, 6, 3, 15, 2.0F, () -> Ingredient.of(HbmItems.PLATE_KEVLAR.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ASBESTOS = ARMOR_MATERIALS.register(
        "asbestos",
        () -> createMaterial("asbestos", 1, 4, 3, 1, 5, 0.0F, () -> Ingredient.of(HbmItems.ASBESTOS_CLOTH.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> COBALT = ARMOR_MATERIALS.register(
        "cobalt",
        () -> createMaterial("cobalt", 3, 8, 6, 3, 25, 2.0F, () -> Ingredient.of(HbmItems.INGOT_COBALT.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> STARMETAL = ARMOR_MATERIALS.register(
        "starmetal",
        () -> createMaterial("starmetal", 3, 8, 6, 3, 100, 2.0F, () -> Ingredient.of(HbmItems.INGOT_STARMETAL.get()))
    );

    // --- Suits ---
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> T45 = ARMOR_MATERIALS.register(
        "t45",
        () -> createMaterial("t45", 3, 8, 6, 3, 0, 2.0F, () -> Ingredient.of(HbmItems.PLATE_TITANIUM.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> AJR = ARMOR_MATERIALS.register(
        "ajr",
        () -> createMaterial("ajr", 3, 8, 6, 3, 100, 2.0F, () -> Ingredient.of(HbmItems.PLATE_ARMOR_AJR.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> AJRO = ARMOR_MATERIALS.register(
        "ajro",
        () -> createMaterial("ajro", 3, 8, 6, 3, 100, 2.0F, () -> Ingredient.of(HbmItems.PLATE_ARMOR_AJR.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HEV = ARMOR_MATERIALS.register(
        "hev",
        () -> createMaterial("hev", 3, 8, 6, 3, 100, 2.0F, () -> Ingredient.of(HbmItems.PLATE_ARMOR_HEV.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BJ = ARMOR_MATERIALS.register(
        "bj",
        () -> createMaterial("bj", 3, 8, 6, 3, 100, 2.0F, () -> Ingredient.of(HbmItems.PLATE_ARMOR_LUNAR.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> RPA = ARMOR_MATERIALS.register(
        "rpa",
        () -> createMaterial("rpa", 3, 8, 6, 3, 100, 2.0F, () -> Ingredient.EMPTY)
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FAU = ARMOR_MATERIALS.register(
        "fau",
        () -> createMaterial("fau", 3, 6, 8, 3, 100, 2.0F, () -> Ingredient.of(HbmItems.PLATE_ARMOR_FAU.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DNS = ARMOR_MATERIALS.register(
        "dns",
        () -> createMaterial("dns", 3, 6, 8, 3, 100, 2.0F, () -> Ingredient.of(HbmItems.PLATE_ARMOR_DNT.get()))
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> LIQUIDATOR = ARMOR_MATERIALS.register(
        "liquidator",
        () -> createMaterial("liquidator", 3, 8, 6, 3, 10, 2.0F, () -> Ingredient.of(HbmItems.PLATE_LEAD.get()), 1.0F)
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> EUPHEMIUM = ARMOR_MATERIALS.register(
        "euphemium",
        () -> createMaterial("euphemium", 3, 8, 6, 3, 100, 2.0F, () -> Ingredient.EMPTY)
    );
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> AUSTRALIUM = ARMOR_MATERIALS.register(
        "australium",
        () -> createMaterial("australium", 2, 6, 5, 2, 0, 0.0F, () -> Ingredient.of(HbmItems.INGOT_AUSTRALIUM.get()))
    );

    /** How long armor of each material lasts, as with the numbers for vanilla armor. */
    private static final Map<ResourceKey<ArmorMaterial>, Integer> DURABILITY = Map.ofEntries(
        Map.entry(ArmorMaterials.IRON.unwrapKey().orElseThrow(), 15),
        Map.entry(ArmorMaterials.CHAIN.unwrapKey().orElseThrow(), 15),
        Map.entry(HAZMAT.getKey(), 60),
        Map.entry(HAZMAT_RED.getKey(), 60),
        Map.entry(HAZMAT_GREY.getKey(), 60),
        Map.entry(HAZMAT_PAA.getKey(), 75),
        Map.entry(PAA.getKey(), 75),
        Map.entry(SCHRABIDIUM.getKey(), 100),
        Map.entry(ARMOR_STEEL.getKey(), 20),
        Map.entry(ARMOR_ALLOY.getKey(), 40),
        Map.entry(ARMOR_TITANIUM.getKey(), 25),
        Map.entry(CMB.getKey(), 60),
        Map.entry(SECURITY.getKey(), 100),
        Map.entry(ASBESTOS.getKey(), 20),
        Map.entry(COBALT.getKey(), 70),
        Map.entry(STARMETAL.getKey(), 150),
        Map.entry(LIQUIDATOR.getKey(), 750),
        Map.entry(AUSTRALIUM.getKey(), 375)
    );

    private HbmArmorMaterials() {
    }

    /** Armor of any other material does not wear out. */
    public static Item.Properties properties(Holder<ArmorMaterial> material, ArmorItem.Type type) {
        Integer durability = material.unwrapKey().map(DURABILITY::get).orElse(null);
        return durability == null ? new Item.Properties().stacksTo(1) : new Item.Properties().durability(type.getDurability(durability));
    }

    private static ArmorMaterial createMaterial(
        String layerName,
        int helmetDefense,
        int chestDefense,
        int legsDefense,
        int bootsDefense,
        int enchantmentValue,
        float toughness,
        Supplier<Ingredient> repairIngredient
    ) {
        return createMaterial(layerName, helmetDefense, chestDefense, legsDefense, bootsDefense, enchantmentValue, toughness, repairIngredient, 0.0F);
    }

    private static ArmorMaterial createMaterial(
        String layerName,
        int helmetDefense,
        int chestDefense,
        int legsDefense,
        int bootsDefense,
        int enchantmentValue,
        float toughness,
        Supplier<Ingredient> repairIngredient,
        float knockbackResistance
    ) {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.BOOTS, bootsDefense);
        defense.put(ArmorItem.Type.LEGGINGS, legsDefense);
        defense.put(ArmorItem.Type.CHESTPLATE, chestDefense);
        defense.put(ArmorItem.Type.HELMET, helmetDefense);
        defense.put(ArmorItem.Type.BODY, chestDefense);
        return new ArmorMaterial(
            defense,
            enchantmentValue,
            SoundEvents.ARMOR_EQUIP_GENERIC,
            repairIngredient,
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, layerName))),
            toughness,
            knockbackResistance
        );
    }
}
