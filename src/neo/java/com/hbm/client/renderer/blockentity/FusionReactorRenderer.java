package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.FusionReactorBlockEntity;
import com.hbm.client.model.ObjModel;
import com.hbm.fusion.FusionPlasma;
import com.hbm.machine.ShownFluid;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The solenoid turns while the magnets run, and the plasma glows in the torus around it. */
public final class FusionReactorRenderer implements BlockEntityRenderer<FusionReactorBlockEntity> {
    static final ResourceLocation MODEL = ObjModel.location("reactors/iter");
    private static final MachinePart WINDOWS = part("Windows", "glass");
    private static final MachinePart MOTORS = part("Motors", "motor");
    private static final MachinePart RAILS = part("Rails", "rails");
    private static final MachinePart TOROIDAL = part("Toroidal", "toroidal");
    private static final MachinePart SOLENOID = part("Solenoid", "solenoid");
    private static final RenderType PLASMA =
        RenderType.eyes(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/iter/plasma.png"));
    /** The model stands on the floor; the origin of the machine is two blocks above it. */
    private static final float FLOOR = -2.0F;
    private static final float TORUS_HEIGHT = 2.5F;
    private static final float TURN = 15.0F;

    public FusionReactorRenderer(BlockEntityRendererProvider.Context context) {
    }

    static MachinePart part(String object, String texture) {
        return new MachinePart(MODEL, object, RenderType.entityCutoutNoCull(
            ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/iter/" + texture + ".png")));
    }

    @Override
    public void render(FusionReactorBlockEntity reactor, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (reactor.getLevel() == null) {
            return;
        }
        int light = LevelRenderer.getLightColor(reactor.getLevel(), reactor.getBlockPos().above(3));
        poseStack.pushPose();
        poseStack.translate(0.5F, FLOOR, 0.5F);
        WINDOWS.render(poseStack, buffers, light);
        MOTORS.render(poseStack, buffers, light);
        RAILS.render(poseStack, buffers, light);
        TOROIDAL.render(poseStack, buffers, light);
        ObjModel.get(MODEL, "Torus").render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(reactor.getTorusTexture())), light);

        // 24 ticks make a whole turn.
        float turn = reactor.isActive() ? (reactor.getLevel().getGameTime() % 24L + partialTick) * TURN : 0.0F;
        poseStack.mulPose(Axis.YP.rotationDegrees(turn));
        SOLENOID.render(poseStack, buffers, light);
        renderPlasma(reactor.getShownFluid(), poseStack, buffers);
        poseStack.popPose();
    }

    /** The more plasma there is, the brighter and thicker it gets. */
    private static void renderPlasma(ShownFluid plasma, PoseStack poseStack, MultiBufferSource buffers) {
        FusionPlasma kind = plasma.fluid().isEmpty() ? null : FusionPlasma.of(plasma.fluid());
        if (kind == null) {
            return;
        }
        poseStack.translate(0.0F, TORUS_HEIGHT, 0.0F);
        poseStack.scale(1.0F, plasma.level(), 1.0F);
        poseStack.translate(0.0F, -TORUS_HEIGHT, 0.0F);
        int color = FastColor.ARGB32.colorFromFloat(
            1.0F,
            FastColor.ARGB32.red(kind.color()) / 510.0F * plasma.level(),
            FastColor.ARGB32.green(kind.color()) / 510.0F * plasma.level(),
            FastColor.ARGB32.blue(kind.color()) / 510.0F * plasma.level()
        );
        ObjModel.get(MODEL, "Plasma").render(poseStack.last(), buffers.getBuffer(PLASMA), LightTexture.FULL_BRIGHT, color);
    }

    @Override
    public AABB getRenderBoundingBox(FusionReactorBlockEntity reactor) {
        BlockState state = reactor.getBlockState();
        return state.getBlock() instanceof AbstractMultiblockMachineBlock block ? block.boundsInWorld(state, reactor.getBlockPos()) : new AABB(reactor.getBlockPos());
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
