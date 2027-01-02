package com.hbm.client.renderer.blockentity;

import com.hbm.HbmNuclearTech;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.LargeDoorBlockEntity;
import com.hbm.client.model.ClippedModelRenderer;
import com.hbm.client.model.ModelAnimation;
import com.hbm.client.model.ObjModel;
import com.hbm.door.LargeDoor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

public final class LargeDoorRenderer implements BlockEntityRenderer<LargeDoorBlockEntity> {
    private static final int VIEW_DISTANCE = 256;
    private static final String[] SLIDING_BLAST_TEXTURES = {"sliding_blast_door", "sliding_blast_door_variant1", "sliding_blast_door_variant2"};
    private static final int VAULT_LABELS = 8;

    private final KeypadRenderer keypads;

    public LargeDoorRenderer(BlockEntityRendererProvider.Context context) {
        keypads = new KeypadRenderer(context.getFont());
    }

    @Override
    public void render(LargeDoorBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - blockEntity.getBlockState().getValue(AbstractMultiblockMachineBlock.FACING).toYRot()));
        renderDoor(blockEntity.door(), blockEntity.skin(), blockEntity.progress(partialTick), poseStack, buffers, packedLight);
        if (blockEntity.door().hasKeypad()) {
            keypads.renderPair(blockEntity.keypad(), poseStack, buffers, packedLight);
        }
        poseStack.popPose();
    }

    /** Draws a door above the middle of its origin's floor, with its front towards positive z. */
    public static void renderDoor(LargeDoor door, int skin, float progress, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        Painter painter = new Painter(door, skin, progress, poseStack, buffers, light);
        switch (door) {
            case SMALL_HATCH -> painter.smallHatch();
            case SLIDING_SEAL_DOOR, SLIDING_GATE_DOOR -> painter.slidingSeal();
            case QE_CONTAINMENT -> painter.containment();
            case QE_SLIDING -> painter.sliding();
            case FIRE_DOOR -> painter.fireDoor();
            case WATER_DOOR -> painter.waterDoor();
            case SECURE_ACCESS_DOOR -> painter.secureAccess();
            case ROUND_AIRLOCK_DOOR -> painter.roundAirlock();
            case LARGE_VEHICLE_DOOR -> painter.largeVehicle();
            case TRANSITION_SEAL -> painter.transitionSeal();
            case SLIDING_BLAST_DOOR, SLIDING_BLAST_DOOR_2 -> painter.slidingBlast();
            case VAULT_DOOR -> painter.vault();
            case BLAST_DOOR -> painter.blastDoor();
            case SILO_HATCH -> painter.siloHatch();
        }
        poseStack.popPose();
    }

    /** The vault door's rail is much longer than the door, so only its cog is shown. */
    public static void renderItem(LargeDoor door, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (door != LargeDoor.VAULT_DOOR) {
            renderDoor(door, 0, 0.0F, poseStack, buffers, light);
            return;
        }
        poseStack.pushPose();
        Painter painter = new Painter(door, 0, 0.0F, poseStack, buffers, light);
        painter.turn(270.0F);
        painter.vaultCog();
        poseStack.popPose();
    }

    /** One drawing of a door. */
    private static final class Painter {
        private final LargeDoor door;
        private final int skin;
        private final float progress;
        private final PoseStack poseStack;
        private final MultiBufferSource buffers;
        private final int light;
        private final List<Vector4f> planes = new ArrayList<>();

        private Painter(LargeDoor door, int skin, float progress, PoseStack poseStack, MultiBufferSource buffers, int light) {
            this.door = door;
            this.skin = skin;
            this.progress = progress;
            this.poseStack = poseStack;
            this.buffers = buffers;
            this.light = light;
        }

        private void smallHatch() {
            turn(180.0F);
            part("hatch", "base", still());
            Matrix4f lid = around(0.0F, 1.03157F, 0.591647F, new Matrix4f().rotationX((smooth(0.5F, 1.0F) * 90.0F - 90.0F) * Mth.DEG_TO_RAD));
            part("hatch", "hatch", lid);
            part("hatch", "spinny", lid.mul(around(0.0F, 1.62322F, 0.434233F, new Matrix4f().rotationZ(smooth(0.0F, 0.5F) * Mth.TWO_PI))));
        }

        private void slidingSeal() {
            turn(270.0F);
            poseStack.translate(0.375F, 0.0F, 0.0F);
            planes.add(new Vector4f(0.0F, 0.0F, -1.0F, 0.5001F));
            draw("doors/sliding_seal_door", "frame", texture(door.getSerializedName(), false), still());
            draw("doors/sliding_seal_door", "door", texture(door.getSerializedName(), false), moved(0.0F, smooth(0.0F, 1.0F)));
        }

        private void containment() {
            turn(270.0F);
            poseStack.translate(0.25F, 0.0F, 0.0F);
            planes.add(new Vector4f(0.0F, -1.0F, 0.0F, 3.0001F));
            part("qe_containment", "frame", still());
            part("qe_containment", "door", moved(3.0F * progress, 0.0F));
            draw("doors/qe_containment", "decal", texture("qe_containment_decal", false), moved(3.0F * progress, 0.0F));
        }

        private void sliding() {
            turn(270.0F);
            poseStack.translate(0.4375F, 0.0F, 0.5F);
            part("qe_sliding_door", "leftDoor", moved(0.0F, progress));
            part("qe_sliding_door", "rightDoor", moved(0.0F, -progress));
        }

        private void fireDoor() {
            turn(270.0F);
            poseStack.translate(0.0F, 0.0F, 0.5F);
            planes.add(new Vector4f(0.0F, -1.0F, 0.0F, 3.0001F));
            part("fire_door", "frame", still());
            part("fire_door", "door", moved(3.0F * progress, 0.0F));
        }

        private void waterDoor() {
            turn(270.0F);
            poseStack.translate(0.375F, 0.0F, 0.0F);
            part("water_door", "frame", still());
            Matrix4f swing = new Matrix4f().rotationY(-134.0F * smooth(0.5F, 1.0F) * Mth.DEG_TO_RAD);
            Matrix4f panel = around(0.125F, 1.5F, 1.18F, swing);
            part("water_door", "door", panel);
            part("water_door", "bolt", new Matrix4f(panel).translate(0.0F, 0.0F, 0.4F * smooth(0.0F, 0.5F)));
            Matrix4f spin = new Matrix4f().rotationX(smooth(0.0F, 0.5F) * Mth.TWO_PI);
            part("water_door", "spinny_upper", new Matrix4f(panel).mul(around(0.041499F, 2.43569F, -0.587849F, spin)));
            part("water_door", "spinny_lower", new Matrix4f(panel).mul(around(0.041499F, 0.571054F, -0.587849F, spin)));
        }

        private void secureAccess() {
            planes.add(new Vector4f(0.0F, -1.0F, 0.0F, 5.0F));
            part("secure_access_door", "base", still());
            part("secure_access_door", "door", moved(3.5F * progress, 0.0F));
        }

        private void roundAirlock() {
            turn(270.0F);
            poseStack.translate(0.0F, 0.0F, 0.5F);
            planes.add(new Vector4f(0.0F, 0.0F, 1.0F, 2.0001F));
            planes.add(new Vector4f(0.0F, 0.0F, -1.0F, 2.0001F));
            part("round_airlock_door", "frame", still());
            part("round_airlock_door", "doorLeft", moved(0.0F, 1.5F * progress));
            part("round_airlock_door", "doorRight", moved(0.0F, -1.5F * progress));
        }

        private void largeVehicle() {
            turn(270.0F);
            planes.add(new Vector4f(0.0F, 0.0F, 1.0F, 3.50001F));
            planes.add(new Vector4f(0.0F, 0.0F, -1.0F, 3.50001F));
            part("large_vehicle_door", "frame", still());
            part("large_vehicle_door", "doorLeft", moved(0.0F, 3.0F * progress));
            part("large_vehicle_door", "doorRight", moved(0.0F, -3.0F * progress));
        }

        private void transitionSeal() {
            turn(270.0F);
            poseStack.translate(0.0F, 0.0F, 0.5F);
            animated("transition_seal", texture("transition_seal", false));
        }

        private void slidingBlast() {
            turn(180.0F);
            planes.add(new Vector4f(1.0F, 0.0F, 0.0F, 3.50001F));
            planes.add(new Vector4f(-1.0F, 0.0F, 0.0F, 3.50001F));
            if (door.hasKeypad()) {
                animated("sliding_blast_door_keypad", texture("slidingblast/sliding_blast_door_keypad", true));
            } else {
                animated("sliding_blast_door", texture("slidingblast/" + SLIDING_BLAST_TEXTURES[skin], true));
            }
        }

        /** The cog comes out towards the back and rolls to the side. */
        private void vault() {
            turn(270.0F);
            draw("vault_frame", null, texture("vault/vault_frame", false), still());
            draw("vault_teeth", null, MISC_METAL, new Matrix4f().translation(-1.0F, 0.0F, 0.0F));
            vaultCog();
        }

        private void vaultCog() {
            float out = Mth.clamp(progress * 3.0F, 0.0F, 1.0F) + 0.0005F;
            float side = 5.0F * Mth.clamp(progress * 1.5F - 0.5F, 0.0F, 1.0F);
            Matrix4f cog = new Matrix4f()
                .translation(-out, 2.5F, side)
                .rotateX(side / 2.25F)
                .translate(0.0F, -2.5F, 0.0F);
            draw("vault_cog", null, texture("vault/vault_cog_" + (skin / VAULT_LABELS + 1), false), cog);
            draw("vault_label", null, texture("vault/vault_label_" + (skin % VAULT_LABELS + 1), false), cog);
        }

        /** The tooth hangs on sliders, of which there are more the lower it is. */
        private void blastDoor() {
            turn(270.0F);
            float extent = 5.0F * (1.0F - progress);
            draw("blast_door_base", null, texture("blast/blast_door_base", false), still());
            draw("blast_door_block", null, texture("blast/blast_door_block", false), moved(3.0F, 0.0F));
            draw("blast_door_tooth", null, texture("blast/blast_door_tooth", false), moved(5.0F - extent, 0.0F));
            for (int i = 0; i < 4 && extent > i + 1; i++) {
                draw("blast_door_slider", null, texture("blast/blast_door_slider", false), moved(5.0F - extent + i, 0.0F));
            }
        }

        private void siloHatch() {
            turn(90.0F);
            poseStack.translate(3.0F, 0.595F, 0.0F);
            animated("silo_hatch", texture("hatchtexture", false));
        }

        private void turn(float degrees) {
            poseStack.mulPose(Axis.YP.rotationDegrees(degrees));
        }

        private static Matrix4f still() {
            return new Matrix4f();
        }

        private static Matrix4f moved(float y, float z) {
            return new Matrix4f().translation(0.0F, y, z);
        }

        private static Matrix4f around(float x, float y, float z, Matrix4f rotation) {
            return new Matrix4f().translation(x, y, z).mul(rotation).translate(-x, -y, -z);
        }

        /** Goes from 0 to 1 while the door opens between both points. */
        private float smooth(float from, float to) {
            float delta = Mth.clamp((progress - from) / (to - from), 0.0F, 1.0F);
            return delta * delta * (3.0F - 2.0F * delta);
        }

        private void animated(String model, RenderType renderType) {
            ModelAnimation animation = ModelAnimation.get(ObjModel.location("doors/" + model));
            for (String part : animation.parts()) {
                draw("doors/" + model, part, renderType, animation.pose(part, progress));
            }
        }

        /** For models that have a texture of the same name. */
        private void part(String model, String object, Matrix4f local) {
            draw("doors/" + model, object, texture(model, door == LargeDoor.SECURE_ACCESS_DOOR), local);
        }

        private void draw(String model, String object, RenderType renderType, Matrix4f local) {
            new ClippedModelRenderer(poseStack.last(), planes, light)
                .render(ObjModel.get(ObjModel.location(model), object), local, buffers.getBuffer(renderType));
        }
    }

    private static final RenderType MISC_METAL = RenderType.entityCutoutNoCull(
        ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/misc/universaldark.png"));

    private static RenderType texture(String name, boolean translucent) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/doors/" + name + ".png");
        return translucent ? RenderType.entityTranslucent(location) : RenderType.entityCutoutNoCull(location);
    }

    @Override
    public int getViewDistance() {
        return VIEW_DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(LargeDoorBlockEntity blockEntity) {
        AbstractMultiblockMachineBlock block = (AbstractMultiblockMachineBlock) blockEntity.getBlockState().getBlock();
        AABB bounds = block.boundsInWorld(blockEntity.getBlockState(), blockEntity.getBlockPos());
        // Some doors stand out while they are open.
        return blockEntity.door() == LargeDoor.TRANSITION_SEAL ? bounds.inflate(10.0D).expandTowards(0.0D, 15.0D, 0.0D) : bounds.inflate(5.0D);
    }
}
