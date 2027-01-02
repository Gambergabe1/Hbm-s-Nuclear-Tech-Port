package com.hbm.client.model;

import com.hbm.HbmNuclearTech;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;

import org.joml.Matrix4f;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Moves the objects of an {@link ObjModel}. Each has poses at certain times between 0 and 1, with straight lines in between. */
public final class ModelAnimation {
    private static final Map<ResourceLocation, ModelAnimation> CACHE = new HashMap<>();
    /** The upper three rows of a matrix. */
    private static final int ENTRIES = 12;

    private final Map<String, Track> tracks = new LinkedHashMap<>();

    private record Track(float[] times, float[][] poses) {
    }

    private ModelAnimation() {
    }

    /** Loads the {@code .animation.json} next to the model on first use. */
    public static ModelAnimation get(ResourceLocation model) {
        return CACHE.computeIfAbsent(model, ModelAnimation::load);
    }

    public static void onResourceReload(ResourceManager resources) {
        CACHE.clear();
    }

    public Iterable<String> parts() {
        return tracks.keySet();
    }

    public Matrix4f pose(String part, float time) {
        Track track = tracks.get(part);
        int after = Arrays.binarySearch(track.times, time);
        after = Math.min(after < 0 ? -after - 1 : after, track.times.length - 1);
        int before = Math.max(after - 1, 0);
        float[] from = track.poses[before];
        float[] to = track.poses[after];
        float delta = before == after ? 0.0F : Mth.clamp((time - track.times[before]) / (track.times[after] - track.times[before]), 0.0F, 1.0F);
        Matrix4f pose = new Matrix4f();
        for (int i = 0; i < ENTRIES; i++) {
            pose.setRowColumn(i / 4, i % 4, Mth.lerp(delta, from[i], to[i]));
        }
        return pose;
    }

    private static ModelAnimation load(ResourceLocation model) {
        ModelAnimation animation = new ModelAnimation();
        ResourceLocation location = model.withPath(path -> path.replace(".obj", ".animation.json"));
        try (BufferedReader reader = Minecraft.getInstance().getResourceManager().openAsReader(location)) {
            for (Map.Entry<String, JsonElement> part : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("parts").entrySet()) {
                JsonObject track = part.getValue().getAsJsonObject();
                JsonArray poses = track.getAsJsonArray("poses");
                animation.tracks.put(part.getKey(), new Track(
                    numbers(track.getAsJsonArray("times")),
                    poses.asList().stream().map(pose -> numbers(pose.getAsJsonArray())).toArray(float[][]::new)
                ));
            }
        } catch (IOException | RuntimeException exception) {
            HbmNuclearTech.LOGGER.error("Could not load animation {}", location, exception);
        }
        return animation;
    }

    private static float[] numbers(JsonArray array) {
        float[] numbers = new float[array.size()];
        for (int i = 0; i < numbers.length; i++) {
            numbers[i] = array.get(i).getAsFloat();
        }
        return numbers;
    }
}
