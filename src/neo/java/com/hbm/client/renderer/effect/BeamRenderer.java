package com.hbm.client.renderer.effect;

import com.hbm.client.GunClient;
import com.hbm.network.payload.BeamPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Shows the beams of guns for as long as they last. */
public final class BeamRenderer {
    private static final int SIDES = 6;
    private static final float CORE = 0.3F;
    /** Where the gun ends, to the side of the eyes, above them and in front of them. */
    private static final Vec3 MUZZLE = new Vec3(0.3D, -0.24D, 0.95D);
    private static final List<Beam> BEAMS = new ArrayList<>();

    private static final class Beam {
        private final BeamPayload payload;
        private int age;

        private Beam(BeamPayload payload) {
            this.payload = payload;
        }
    }

    private BeamRenderer() {
    }

    public static void add(BeamPayload payload) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.getId() == payload.shooter()) {
            GunClient.kickBack(payload.duration());
        }
        BEAMS.add(new Beam(payload));
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().level == null) {
            BEAMS.clear();
        } else if (!Minecraft.getInstance().isPaused()) {
            BEAMS.removeIf(beam -> ++beam.age >= beam.payload.duration());
        }
    }

    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BEAMS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Camera camera = event.getCamera();
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.translate(-camera.getPosition().x, -camera.getPosition().y, -camera.getPosition().z);
        Matrix4f pose = poseStack.last().pose();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer buffer = buffers.getBuffer(EffectRenderTypes.GLOW);
        for (Beam beam : BEAMS) {
            BeamPayload payload = beam.payload;
            float fade = Mth.clamp(1.0F - (beam.age + partialTick) / payload.duration(), 0.0F, 1.0F);
            boolean own = minecraft.player != null && minecraft.player.getId() == payload.shooter() && !camera.isDetached();
            boolean first = true;
            for (List<Vec3> path : payload.paths()) {
                Iterator<Vec3> points = path.iterator();
                Vec3 from = points.next();
                if (own && first) {
                    from = muzzle(minecraft.player, payload.offhand(), partialTick);
                }
                float width = payload.width() * (first ? 1.0F : 0.5F);
                while (points.hasNext()) {
                    Vec3 to = points.next();
                    draw(buffer, pose, from, to, width, payload.color(), fade);
                    from = to;
                }
                first = false;
            }
        }
        buffers.endBatch(EffectRenderTypes.GLOW);
        poseStack.popPose();
    }

    private static Vec3 muzzle(LocalPlayer player, boolean offhand, float partialTick) {
        boolean right = offhand != (player.getMainArm() == HumanoidArm.RIGHT);
        return new Vec3(right ? -MUZZLE.x : MUZZLE.x, MUZZLE.y, MUZZLE.z)
            .xRot(-player.getViewXRot(partialTick) * Mth.DEG_TO_RAD)
            .yRot(-player.getViewYRot(partialTick) * Mth.DEG_TO_RAD)
            .add(player.getEyePosition(partialTick));
    }

    private static void draw(VertexConsumer buffer, Matrix4f pose, Vec3 from, Vec3 to, float width, int color, float fade) {
        Vec3 path = to.subtract(from);
        if (path.lengthSqr() < 1.0E-6D) {
            return;
        }
        Vec3 direction = path.normalize();
        Vec3 side = direction.cross(Math.abs(direction.y) > 0.9D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 up = side.cross(direction);
        tube(buffer, pose, from, to, side, up, width * 0.5F, (int) (fade * 96.0F) << 24 | color);
        tube(buffer, pose, from, to, side, up, width * 0.5F * CORE, (int) (fade * 255.0F) << 24 | 0xFFFFFF);
    }

    private static void tube(VertexConsumer buffer, Matrix4f pose, Vec3 from, Vec3 to, Vec3 side, Vec3 up, float radius, int color) {
        Vec3 last = side.scale(radius);
        for (int i = 1; i <= SIDES; i++) {
            float angle = Mth.TWO_PI * i / SIDES;
            Vec3 next = side.scale(Mth.cos(angle) * radius).add(up.scale(Mth.sin(angle) * radius));
            vertex(buffer, pose, from.add(last), color);
            vertex(buffer, pose, to.add(last), color);
            vertex(buffer, pose, to.add(next), color);
            vertex(buffer, pose, from.add(next), color);
            last = next;
        }
    }

    private static void vertex(VertexConsumer buffer, Matrix4f pose, Vec3 point, int color) {
        buffer.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(color);
    }
}
