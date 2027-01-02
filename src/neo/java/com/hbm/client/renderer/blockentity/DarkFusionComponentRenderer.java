package com.hbm.client.renderer.blockentity;

import com.hbm.block.DarkFusionComponentBlock;
import com.hbm.blockentity.darkfusion.AbstractCoreComponentBlockEntity;
import com.hbm.blockentity.darkfusion.DarkFusionEmitterBlockEntity;
import com.hbm.blockentity.darkfusion.DarkFusionInjectorBlockEntity;
import com.hbm.client.FluidColors;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;

import org.joml.Matrix4f;
import org.joml.Vector2f;

import java.util.Map;
import java.util.function.IntFunction;

/** The machines around a dark fusion core, each with its own kind of beam. Models and beams point south. */
public final class DarkFusionComponentRenderer<T extends AbstractCoreComponentBlockEntity> implements BlockEntityRenderer<T> {
    private static final Map<DarkFusionComponentBlock.Kind, MachinePart> BODIES = Map.of(
        DarkFusionComponentBlock.Kind.EMITTER, new MachinePart("core_emitter", "core_emitter"),
        DarkFusionComponentBlock.Kind.RECEIVER, new MachinePart("core_receiver", "core_receiver"),
        DarkFusionComponentBlock.Kind.INJECTOR, new MachinePart("core_injector", "core_injector"),
        DarkFusionComponentBlock.Kind.STABILIZER, new MachinePart("core_injector", "core_stabilizer")
    );
    private static final int CORE_COLOR = 0xFF2C2C2C;
    private static final int STABILIZER_COLOR = 0xFF002333;
    private static final int STABILIZER_SECOND_COLOR = 0xFF003C56;
    private static final int EMITTER_COLOR = 0xFF401500;
    private static final int EMITTER_SECOND_COLOR = 0xFF5B1D00;
    /** Beams get wider from this power of ten on. */
    private static final int WIDE_BEAM = 7;
    private static final float TURN_PER_SEGMENT = Mth.PI / 4.0F;

    public DarkFusionComponentRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(T machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null || !(machine.getBlockState().getBlock() instanceof DarkFusionComponentBlock block)) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(switch (machine.getBlockState().getValue(DarkFusionComponentBlock.FACING)) {
            case UP -> Axis.XP.rotationDegrees(-90.0F);
            case DOWN -> Axis.XP.rotationDegrees(90.0F);
            case NORTH -> Axis.YP.rotationDegrees(180.0F);
            case EAST -> Axis.YP.rotationDegrees(90.0F);
            case WEST -> Axis.YP.rotationDegrees(-90.0F);
            case SOUTH -> Axis.YP.rotationDegrees(0.0F);
        });
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.5D, 0.0D);
        BODIES.get(block.kind()).render(poseStack, buffers, LevelRenderer.getLightColor(machine.getLevel(), machine.getBlockPos()));
        poseStack.popPose();
        int length = machine.getBeam();
        if (length > 0) {
            float time = machine.getLevel().getGameTime() % 360L + partialTick;
            renderBeams(machine, poseStack.last().pose(), buffers.getBuffer(EffectRenderTypes.GLOW), length, time);
        }
        poseStack.popPose();
    }

    private static void renderBeams(AbstractCoreComponentBlockEntity machine, Matrix4f pose, VertexConsumer buffer, int length, float time) {
        switch (machine) {
            case DarkFusionEmitterBlockEntity emitter -> {
                float width = Math.max(1, emitter.getMagnitude() - WIDE_BEAM + 1) / 8.0F;
                int segments = Math.max(1, (int) (0.3F * length / width));
                renderBeam(buffer, pose, length, 1, width, EMITTER_COLOR, segment -> new Vector2f());
                renderBeam(buffer, pose, length, segments, width * 0.5F, EMITTER_COLOR, jitter((long) time, width * 0.75F));
                renderBeam(buffer, pose, length, segments, width * 0.5F, EMITTER_SECOND_COLOR, jitter((long) time + 1L, width * 0.75F));
            }
            case DarkFusionInjectorBlockEntity injector -> {
                for (int i = 0; i < injector.getShownFuels().size(); i++) {
                    var fuel = injector.getShownFuels().get(i).fluid();
                    if (!fuel.isEmpty()) {
                        renderBeam(buffer, pose, length, length * 2, 0.0625F, FluidColors.of(fuel), spiral(time * -2.0F + 180.0F * i, 0.09F));
                    }
                }
            }
            default -> {
                renderBeam(buffer, pose, length, 1, 0.125F, STABILIZER_COLOR, segment -> new Vector2f());
                renderBeam(buffer, pose, length, length * 3, 0.04F, STABILIZER_COLOR, spiral(time * -8.0F, 0.125F));
                renderBeam(buffer, pose, length, length * 3, 0.04F, STABILIZER_SECOND_COLOR, spiral(time * -8.0F + 180.0F, 0.125F));
            }
        }
    }

    private static IntFunction<Vector2f> spiral(float degrees, float radius) {
        return segment -> {
            float angle = degrees * Mth.DEG_TO_RAD + TURN_PER_SEGMENT * segment;
            return new Vector2f(Mth.cos(angle) * radius, Mth.sin(angle) * radius);
        };
    }

    private static IntFunction<Vector2f> jitter(long seed, float radius) {
        RandomSource random = RandomSource.create(seed);
        return segment -> {
            float angle = random.nextFloat() * Mth.TWO_PI;
            return new Vector2f(Mth.cos(angle) * radius, Mth.sin(angle) * radius);
        };
    }

    /** Each beam is bright in the middle and colored around it. */
    private static void renderBeam(
        VertexConsumer buffer, Matrix4f pose, int length, int segments, float radius, int color, IntFunction<Vector2f> offsets
    ) {
        Vector2f from = offsets.apply(0);
        for (int segment = 1; segment <= segments; segment++) {
            Vector2f to = offsets.apply(segment);
            float start = (float) length * (segment - 1) / segments;
            float end = (float) length * segment / segments;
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

    @Override
    public boolean shouldRenderOffScreen(T machine) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(T machine) {
        return new AABB(machine.getBlockPos()).inflate(1.0D + machine.getBeam());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
