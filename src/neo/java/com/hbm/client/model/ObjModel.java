package com.hbm.client.model;

import com.hbm.HbmNuclearTech;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A Wavefront model drawn by a block entity renderer with a texture of its own, outside the block atlas. */
public final class ObjModel {
    private static final Map<Key, ObjModel> CACHE = new HashMap<>();
    /** Position, texture coordinates and normal. */
    static final int STRIDE = 8;

    private record Key(ResourceLocation location, @Nullable String part) {
    }

    private final float[] vertices;
    @Nullable
    private Bounds bounds;

    private ObjModel(float[] vertices) {
        this.vertices = vertices;
    }

    /** Four corners for each face, {@link #STRIDE} numbers for each corner. */
    float[] vertices() {
        return vertices;
    }

    /** @param width the larger one of both horizontal directions */
    public record Bounds(float minY, float maxY, float width, float centerX, float centerZ) {
    }

    public Bounds bounds() {
        if (bounds == null) {
            float[] min = new float[3];
            float[] max = new float[3];
            for (int i = 0; i < vertices.length; i += STRIDE) {
                for (int axis = 0; axis < 3; axis++) {
                    min[axis] = i == 0 ? vertices[axis] : Math.min(min[axis], vertices[i + axis]);
                    max[axis] = i == 0 ? vertices[axis] : Math.max(max[axis], vertices[i + axis]);
                }
            }
            bounds = new Bounds(min[1], max[1], Math.max(max[0] - min[0], max[2] - min[2]), (min[0] + max[0]) * 0.5F, (min[2] + max[2]) * 0.5F);
        }
        return bounds;
    }

    /** Loads {@code assets/hbm/models/<name>.obj} on first use. */
    public static ObjModel get(ResourceLocation location) {
        return get(location, null);
    }

    /** Loads only the object with the given name. */
    public static ObjModel get(ResourceLocation location, @Nullable String part) {
        return CACHE.computeIfAbsent(new Key(location, part), ObjModel::load);
    }

    public static ResourceLocation location(String name) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "models/" + name + ".obj");
    }

    public static void onResourceReload(ResourceManager resources) {
        CACHE.clear();
    }

    public void render(PoseStack.Pose pose, VertexConsumer buffer, int light) {
        render(pose, buffer, light, -1);
    }

    public void render(PoseStack.Pose pose, VertexConsumer buffer, int light, int color) {
        render(pose, buffer, light, OverlayTexture.NO_OVERLAY, color);
    }

    public void render(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color) {
        for (int i = 0; i < vertices.length; i += STRIDE) {
            addVertex(pose, buffer, i, vertices[i + 3], vertices[i + 4], light, overlay, color);
        }
    }

    /** For effects that shine on their own: position, texture and color only, with the texture moved along. */
    public void renderShifted(PoseStack.Pose pose, VertexConsumer buffer, float shiftU, float shiftV, int color) {
        for (int i = 0; i < vertices.length; i += STRIDE) {
            buffer.addVertex(pose, vertices[i], vertices[i + 1], vertices[i + 2]).setUv(vertices[i + 3] + shiftU, vertices[i + 4] + shiftV).setColor(color);
        }
    }

    /** Draws the model with a tinted sprite of the block atlas in place of a texture of its own. */
    public void render(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int light, int color) {
        for (int i = 0; i < vertices.length; i += STRIDE) {
            // Textures repeat, sprites do not.
            float u = vertices[i + 3] < 0.0F ? vertices[i + 3] + 1.0F : vertices[i + 3];
            addVertex(pose, buffer, i, sprite.getU(inset(u)), sprite.getV(inset(vertices[i + 4])), light, OverlayTexture.NO_OVERLAY, color);
        }
    }

    /** Keeps away from the edge of a sprite, where the next one begins. */
    private static float inset(float coordinate) {
        return Math.clamp(coordinate, 0.02F, 0.98F);
    }

    private void addVertex(PoseStack.Pose pose, VertexConsumer buffer, int i, float u, float v, int light, int overlay, int color) {
        buffer.addVertex(pose, vertices[i], vertices[i + 1], vertices[i + 2])
            .setColor(color)
            .setUv(u, v)
            .setOverlay(overlay)
            .setLight(light)
            .setNormal(pose, vertices[i + 5], vertices[i + 6], vertices[i + 7]);
    }

    private static ObjModel load(Key key) {
        ResourceLocation location = key.location;
        try (BufferedReader reader = Minecraft.getInstance().getResourceManager().openAsReader(location)) {
            return new ObjModel(parse(reader, key.part));
        } catch (IOException | RuntimeException exception) {
            HbmNuclearTech.LOGGER.error("Could not load model {}", location, exception);
            return new ObjModel(new float[0]);
        }
    }

    private static float[] parse(BufferedReader reader, @Nullable String part) throws IOException {
        List<float[]> positions = new ArrayList<>();
        List<float[]> textures = new ArrayList<>();
        List<float[]> normals = new ArrayList<>();
        List<float[]> corners = new ArrayList<>();
        boolean included = part == null;
        for (String line = reader.readLine(); line != null; line = reader.readLine()) {
            String[] parts = line.trim().split("\\s+");
            switch (parts[0]) {
                case "v" -> positions.add(numbers(parts, 3));
                case "vt" -> textures.add(numbers(parts, 2));
                case "vn" -> normals.add(numbers(parts, 3));
                case "o" -> included = part == null || parts[1].equals(part);
                case "f" -> {
                    if (!included) {
                        continue;
                    }
                    float[][] face = new float[parts.length - 1][];
                    for (int i = 0; i < face.length; i++) {
                        face[i] = corner(parts[i + 1].split("/"), positions, textures, normals);
                    }
                    // The buffer takes quads, so the last corner of a triangle is repeated.
                    for (int i = 1; i + 1 < face.length; i += 2) {
                        corners.add(face[0]);
                        corners.add(face[i]);
                        corners.add(face[i + 1]);
                        corners.add(face[Math.min(i + 2, face.length - 1)]);
                    }
                }
                default -> {
                }
            }
        }
        float[] result = new float[corners.size() * STRIDE];
        for (int i = 0; i < corners.size(); i++) {
            System.arraycopy(corners.get(i), 0, result, i * STRIDE, STRIDE);
        }
        return result;
    }

    private static float[] numbers(String[] parts, int count) {
        float[] values = new float[count];
        for (int i = 0; i < count; i++) {
            values[i] = Float.parseFloat(parts[i + 1]);
        }
        return values;
    }

    private static float[] corner(String[] indices, List<float[]> positions, List<float[]> textures, List<float[]> normals) {
        float[] position = positions.get(Integer.parseInt(indices[0]) - 1);
        float[] texture = indices.length > 1 && !indices[1].isEmpty() ? textures.get(Integer.parseInt(indices[1]) - 1) : new float[2];
        float[] normal = indices.length > 2 ? normals.get(Integer.parseInt(indices[2]) - 1) : new float[] {0.0F, 1.0F, 0.0F};
        return new float[] {position[0], position[1], position[2], texture[0], 1.0F - texture[1], normal[0], normal[1], normal[2]};
    }
}
