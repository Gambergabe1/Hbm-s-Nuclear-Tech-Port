package com.hbm.client.armor;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.hbm.HbmNuclearTech;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.JsonOps;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class ArmorModels extends SimpleJsonResourceReloadListener {
    private static final Map<ResourceLocation, ArmorModel> MODELS = new HashMap<>();
    /** Stands in for the flat armor of an item that has meshes. */
    public static final Model NOTHING = new Model(RenderType::entityCutoutNoCull) {
        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        }
    };

    public ArmorModels() {
        super(new Gson(), "armor_models");
    }

    @Nullable
    public static ArmorModel get(ItemStack stack) {
        return stack.isEmpty() ? null : MODELS.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
        MODELS.clear();
        files.forEach((id, json) -> ArmorModel.CODEC.parse(JsonOps.INSTANCE, json)
            .resultOrPartial(error -> HbmNuclearTech.LOGGER.error("Could not read armor model {}: {}", id, error))
            .ifPresent(model -> MODELS.put(id, model)));
    }
}
