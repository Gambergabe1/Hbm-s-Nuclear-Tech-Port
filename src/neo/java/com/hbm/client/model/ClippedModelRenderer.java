package com.hbm.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.texture.OverlayTexture;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

/** Cuts off what sticks out of planes, such as the part of a sliding door that is inside the wall. */
public final class ClippedModelRenderer {
    private final PoseStack.Pose pose;
    private final List<Vector4f> planes;
    private final int light;
    private final Vector3f position = new Vector3f();
    private final Vector3f normal = new Vector3f();

    /** @param planes what is kept is where {@code x * plane.x + y * plane.y + z * plane.z + plane.w} is positive */
    public ClippedModelRenderer(PoseStack.Pose pose, List<Vector4f> planes, int light) {
        this.pose = pose;
        this.planes = planes;
        this.light = light;
    }

    /** @param local where the model is, relative to the planes */
    public void render(ObjModel model, Matrix4f local, VertexConsumer buffer) {
        float[] vertices = model.vertices();
        for (int quad = 0; quad < vertices.length; quad += 4 * ObjModel.STRIDE) {
            List<float[]> polygon = new ArrayList<>(4);
            for (int i = quad; i < quad + 4 * ObjModel.STRIDE; i += ObjModel.STRIDE) {
                local.transformPosition(vertices[i], vertices[i + 1], vertices[i + 2], position);
                local.transformDirection(vertices[i + 5], vertices[i + 6], vertices[i + 7], normal).normalize();
                polygon.add(new float[] {position.x, position.y, position.z, vertices[i + 3], vertices[i + 4], normal.x, normal.y, normal.z});
            }
            for (Vector4f plane : planes) {
                polygon = clip(polygon, plane);
            }
            for (int i = 1; i + 1 < polygon.size(); i += 2) {
                addVertex(buffer, polygon.get(0));
                addVertex(buffer, polygon.get(i));
                addVertex(buffer, polygon.get(i + 1));
                addVertex(buffer, polygon.get(Math.min(i + 2, polygon.size() - 1)));
            }
        }
    }

    private static List<float[]> clip(List<float[]> polygon, Vector4f plane) {
        if (polygon.stream().allMatch(vertex -> distance(vertex, plane) >= 0.0F)) {
            return polygon;
        }
        List<float[]> kept = new ArrayList<>(polygon.size() + 1);
        for (int i = 0; i < polygon.size(); i++) {
            float[] from = polygon.get(i);
            float[] to = polygon.get((i + 1) % polygon.size());
            float before = distance(from, plane);
            float after = distance(to, plane);
            if (before >= 0.0F) {
                kept.add(from);
            }
            if (before >= 0.0F != after >= 0.0F) {
                float delta = before / (before - after);
                float[] edge = new float[ObjModel.STRIDE];
                for (int j = 0; j < edge.length; j++) {
                    edge[j] = from[j] + delta * (to[j] - from[j]);
                }
                kept.add(edge);
            }
        }
        return kept;
    }

    private static float distance(float[] vertex, Vector4f plane) {
        return vertex[0] * plane.x + vertex[1] * plane.y + vertex[2] * plane.z + plane.w;
    }

    private void addVertex(VertexConsumer buffer, float[] vertex) {
        buffer.addVertex(pose, vertex[0], vertex[1], vertex[2])
            .setColor(-1)
            .setUv(vertex[3], vertex[4])
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(light)
            .setNormal(pose, vertex[5], vertex[6], vertex[7]);
    }
}
