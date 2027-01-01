package com.hbm.foundry;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Molten metals lying on top of each other, oldest first. */
public final class MetalStorage {
    private final Map<Holder<FoundryMaterial>, Integer> amounts = new LinkedHashMap<>();

    public int get(Holder<FoundryMaterial> material) {
        return amounts.getOrDefault(material, 0);
    }

    public int total() {
        return amounts.values().stream().mapToInt(Integer::intValue).sum();
    }

    public boolean isEmpty() {
        return amounts.isEmpty();
    }

    /** @param amount negative to take some away */
    public void add(Holder<FoundryMaterial> material, int amount) {
        amounts.merge(material, amount, (before, added) -> before + added <= 0 ? null : before + added);
    }

    public void clear() {
        amounts.clear();
    }

    public List<Metal> contents() {
        return amounts.entrySet().stream().map(entry -> new Metal(entry.getKey(), entry.getValue())).toList();
    }

    public ListTag save() {
        ListTag list = new ListTag();
        amounts.forEach((material, amount) -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("material", material.getRegisteredName());
            tag.putInt("amount", amount);
            list.add(tag);
        });
        return list;
    }

    /** Materials that no longer exist are lost. */
    public void load(CompoundTag tag, String key, HolderLookup.Provider registries) {
        amounts.clear();
        for (Tag entry : tag.getList(key, Tag.TAG_COMPOUND)) {
            CompoundTag metal = (CompoundTag) entry;
            Holder<FoundryMaterial> material = findMaterial(metal.getString("material"), registries);
            if (material != null && metal.getInt("amount") > 0) {
                amounts.put(material, metal.getInt("amount"));
            }
        }
    }

    /** The material with the given id, or null. */
    @Nullable
    public static Holder<FoundryMaterial> findMaterial(String id, HolderLookup.Provider registries) {
        ResourceLocation location = id.isEmpty() ? null : ResourceLocation.tryParse(id);
        return location == null ? null : registries.lookupOrThrow(FoundryMaterial.REGISTRY)
            .get(ResourceKey.create(FoundryMaterial.REGISTRY, location))
            .orElse(null);
    }
}
