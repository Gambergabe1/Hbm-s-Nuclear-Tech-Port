package com.hbm.client.renderer.effect;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import org.joml.Matrix4f;
import org.joml.Vector2f;

import java.util.function.IntFunction;

/** Beams made of straight pieces; where those meet is up to whoever draws them. Needs {@link EffectRenderTypes#GLOW}. */
public final class EnergyBeams {
    private static final int CORE_COLOR = 0xFF2C2C2C;
    private static final float TURN_PER_SEGMENT = Mth.PI / 4.0F;

    private EnergyBeams() {
    }

    public static IntFunction<Vector2f> spiral(float degrees, float radius) {
        return segment -> {
            float angle = degrees * Mth.DEG_TO_RAD + TURN_PER_SEGMENT * segment;
            return new Vector2f(Mth.cos(angle) * radius, Mth.sin(angle) * radius);
        };
    }

    public static IntFunction<Vector2f> jitter(long seed, float radius) {
        RandomSource random = RandomSource.create(seed);
        return segment -> {
            float angle = random.nextFloat() * Mth.TWO_PI;
            return new Vector2f(Mth.cos(angle) * radius, Mth.sin(angle) * radius);
        };
    }

    /** Goes along the z axis; bright in the middle and colored around it. */
    public static void render(
        VertexConsumer buffer, Matrix4f pose, float length, int segments, float radius, int color, IntFunction<Vector2f> offsets
    ) {
        Vector2f from = offsets.apply(0);
        for (int segment = 1; segment <= segments; segment++) {
            Vector2f to = offsets.apply(segment);
            float start = length * (segment - 1) / segments;
            float end = length * segment / segments;
            renderTube(buffer, pose, from, to, start, end, radius * 0.5F, CORE_COLOR);
            renderTube(buffer, pose, from, to, start, end, radius, color);
            from = to;
        }
    }

    private static void renderTube(VertexConsumer buffer, Matrix4f pose, Vector2f from, Vector2f to, float start, float end, float radius, int color) {
        for (int side = 0; side < 4; side++) {
            float x = side == 0 || side == 3 ? -radius : radius;
            float y = side < 2 ? -radius : radius;
            float nextX = side < 2 ? radius : -radius;
            float nextY = side == 0 || side == 3 ? -radius : radius;
            buffer.addVertex(pose, from.x + x, from.y + y, start).setColor(color);
            buffer.addVertex(pose, from.x + nextX, from.y + nextY, start).setColor(color);
            buffer.addVertex(pose, to.x + nextX, to.y + nextY, end).setColor(color);
            buffer.addVertex(pose, to.x + x, to.y + y, end).setColor(color);
        }
    }
}
