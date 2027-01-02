package com.hbm.client.renderer;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.registry.HbmBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * What a turret looks like: a base that stands still, a carriage that turns with the gun, and the gun itself.
 *
 * @param front    where the gun points in the model
 * @param pivot    how high above the ground the gun tilts
 * @param centered whether the model of the gun starts at the pivot instead of on the ground
 * @param scale    that makes it fit into the slot of an inventory
 */
public record TurretModel(Front front, float pivot, boolean centered, float scale, List<Part> base, List<Part> carriage, List<Part> gun) {
    private static final ResourceLocation UNIVERSAL = texture("misc/universaldark");
    private static final Part CONNECTOR = part("turrets/turret_chekhov", "Connectors", "connector");
    private static final Map<Block, TurretModel> MODELS = new HashMap<>();
    private static final int[] ROCKETS_PER_ROW_END = {2, 6, 9, 13};

    public enum Front {
        EAST(-90.0F, Axis.ZP),
        NORTH(180.0F, Axis.XP),
        SOUTH(0.0F, Axis.XN);

        private final float yaw;
        private final Axis pitchAxis;

        Front(float yaw, Axis pitchAxis) {
            this.yaw = yaw;
            this.pitchAxis = pitchAxis;
        }
    }

    private enum Motion {
        NONE, SPIN, COUNTER_SPIN, RECOIL, LOADED_ROCKETS
    }

    /** What the turret is doing right now. Angles are in degrees. */
    public record Pose(float yaw, float pitch, float barrelAngle, float recoil, int loaded) {
        public static final Pose RESTING = new Pose(0.0F, 0.0F, 0.0F, 0.0F, 0);
    }

    /** @param axis how high the axis is that it spins around */
    private record Part(ResourceLocation model, @Nullable String part, ResourceLocation texture, Motion motion, float axis) {
        Part spinning(float axis) {
            return new Part(model, part, texture, Motion.SPIN, axis);
        }

        Part with(Motion motion, float axis) {
            return new Part(model, part, texture, motion, axis);
        }

        private void render(PoseStack poseStack, MultiBufferSource buffers, int light) {
            ObjModel.get(model, part).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light);
        }
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/" + name + ".png");
    }

    private static Part part(String model, @Nullable String part, String texture) {
        return new Part(ObjModel.location(model), part, texture("turrets/" + texture), Motion.NONE, 0.0F);
    }

    private static Part universal(String model) {
        return new Part(ObjModel.location(model), null, UNIVERSAL, Motion.NONE, 0.0F);
    }

    private static TurretModel large(float pivot, String base, Part carriage, Part... gun) {
        return new TurretModel(Front.EAST, pivot, false, 0.3F, List.of(part("turrets/turret_chekhov", "Base", base)), List.of(carriage), List.of(gun));
    }

    private static TurretModel small(String name, float pivot, Part... gun) {
        return new TurretModel(
            Front.NORTH, pivot, false, 0.65F,
            List.of(part("turrets/freons/" + name, "base", "freons/" + name)),
            List.of(part("turrets/freons/" + name, "rotor", "freons/" + name)),
            List.of(gun)
        );
    }

    private static Part freon(String name, String part) {
        return part("turrets/freons/" + name, part, "freons/" + name);
    }

    private static void register(Supplier<? extends Block> block, TurretModel model) {
        MODELS.put(block.get(), model);
    }

    /** Null if the block is not a turret. */
    @Nullable
    public static TurretModel of(Block block) {
        if (MODELS.isEmpty()) {
            registerAll();
        }
        return MODELS.get(block);
    }

    private static void registerAll() {
        Part carriage = part("turrets/turret_chekhov", "Carriage", "carriage");
        Part[] chaingun = {
            part("turrets/turret_chekhov", "Body", "chekhov"),
            part("turrets/turret_chekhov", "Barrels", "chekhov_barrels").spinning(1.5F)
        };
        register(HbmBlocks.TURRET_CHEKHOV, large(1.5F, "base", carriage, chaingun));
        register(HbmBlocks.TURRET_FRIENDLY, large(1.5F, "base_friendly", part("turrets/turret_chekhov", "Carriage", "carriage_friendly"), chaingun));
        register(HbmBlocks.TURRET_JEREMY, large(1.5F, "base", carriage, part("turrets/turret_jeremy", "Gun", "jeremy")));
        register(HbmBlocks.TURRET_TAUON, large(
            1.5F, "base", carriage,
            part("turrets/turret_tauon", "Cannon", "tauon"),
            part("turrets/turret_tauon", "Rotor", "tauon").with(Motion.COUNTER_SPIN, 1.375F)
        ));
        register(HbmBlocks.TURRET_RICHARD, large(
            1.5F, "base", carriage,
            part("turrets/turret_richard", "Launcher", "richard"),
            part("turrets/turret_richard", "MissileLoaded", "richard").with(Motion.LOADED_ROCKETS, 0.0F)
        ));
        register(HbmBlocks.TURRET_HOWARD, large(
            2.25F, "base", part("turrets/turret_howard", "Carriage", "carriage_ciws"),
            part("turrets/turret_howard", "Body", "howard"),
            part("turrets/turret_howard", "BarrelsTop", "howard_barrels").with(Motion.COUNTER_SPIN, 2.5F),
            part("turrets/turret_howard", "BarrelsBottom", "howard_barrels").spinning(2.0F)
        ));
        register(HbmBlocks.TURRET_HOWARD_DAMAGED, large(
            2.25F, "rusted/base", part("turrets/turret_howard_damaged", "Carriage", "rusted/carriage_ciws"),
            part("turrets/turret_howard_damaged", "Body", "rusted/howard"),
            part("turrets/turret_howard_damaged", "BarrelsTop", "rusted/howard_barrels").with(Motion.COUNTER_SPIN, 2.5F),
            part("turrets/turret_howard_damaged", "BarrelsBottom", "rusted/howard_barrels")
        ));
        register(HbmBlocks.TURRET_MAXWELL, large(
            1.5F, "base", part("turrets/turret_howard", "Carriage", "carriage_ciws"), part("turrets/turret_microwave", "Microwave", "maxwell")
        ));
        register(HbmBlocks.TURRET_FRITZ, large(1.5F, "base", carriage, part("turrets/turret_fritz", "Gun", "fritz")));
        register(HbmBlocks.TURRET_BRANDON, new TurretModel(
            Front.EAST, 1.5F, false, 0.35F, List.of(part("turrets/turret_chekhov", "Base", "base")), List.of(),
            List.of(part("turrets/turret_brandon", "Launcher", "brandon"), part("turrets/turret_brandon", "Barrel", "brandon_drum"))
        ));

        register(HbmBlocks.TURRET_LIGHT, small("turret_mg", 0.75F, freon("turret_mg", "gun"), freon("turret_mg", "barrels").spinning(0.875F)));
        register(HbmBlocks.TURRET_HEAVY, small("turret_cannon", 0.75F, freon("turret_cannon", "gun"), freon("turret_cannon", "barrel").with(Motion.RECOIL, 0.0F)));
        register(HbmBlocks.TURRET_ROCKET, small("turret_rocket_launcher", 0.75F, freon("turret_rocket_launcher", "gun")));
        register(HbmBlocks.TURRET_FLAMER, small("turret_flamethower", 0.75F, freon("turret_flamethower", "gun")));
        register(HbmBlocks.TURRET_TAU, small("turret_tau", 0.95F, freon("turret_tau", "gun")));
        register(HbmBlocks.TURRET_SPITFIRE, new TurretModel(
            Front.SOUTH, 1.5F, true, 0.35F,
            List.of(universal("turret_spitfire_base")), List.of(universal("turret_spitfire_rotor")), List.of(universal("turret_spitfire_gun"))
        ));
        register(HbmBlocks.TURRET_CWIS, new TurretModel(
            Front.SOUTH, 1.5F, true, 0.35F,
            List.of(part("cwis_base", null, "cwis_base")), List.of(part("cwis_rotor", null, "cwis_rotor")),
            List.of(part("cwis_head", null, "cwis_head"), part("cwis_gun", null, "cwis_gun").spinning(0.0F))
        ));
        register(HbmBlocks.TURRET_CHEAPO, new TurretModel(
            Front.SOUTH, 1.25F, true, 0.55F,
            List.of(part("turret_cheapo_base", null, "turret_cheapo_base")), List.of(part("turret_cheapo_rotor", null, "turret_cheapo_rotor")),
            List.of(part("turret_cheapo_head", null, "turret_cheapo_head"), part("turret_cheapo_gun", null, "turret_cheapo_gun").spinning(0.25F))
        ));
    }

    /** Draws the turret around the middle of its base. */
    public void render(Pose pose, PoseStack poseStack, MultiBufferSource buffers, int light) {
        base.forEach(part -> part.render(poseStack, buffers, light));
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(front.yaw - pose.yaw));
        carriage.forEach(part -> part.render(poseStack, buffers, light));
        poseStack.translate(0.0F, pivot, 0.0F);
        poseStack.mulPose(front.pitchAxis.rotationDegrees(pose.pitch));
        if (!centered) {
            poseStack.translate(0.0F, -pivot, 0.0F);
        }
        for (Part part : gun) {
            poseStack.pushPose();
            switch (part.motion) {
                case SPIN -> spin(poseStack, pose.barrelAngle, part.axis);
                case COUNTER_SPIN -> spin(poseStack, -pose.barrelAngle, part.axis);
                case RECOIL -> poseStack.translate(0.0F, 0.0F, 0.5F * pose.recoil);
                case NONE, LOADED_ROCKETS -> {
                }
            }
            if (part.motion == Motion.LOADED_ROCKETS) {
                renderRockets(part, pose.loaded, poseStack, buffers, light);
            } else {
                part.render(poseStack, buffers, light);
            }
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private void spin(PoseStack poseStack, float angle, float axis) {
        poseStack.rotateAround((front == Front.EAST ? Axis.XP : Axis.ZP).rotationDegrees(angle), 0.0F, axis, 0.0F);
    }

    private static void renderRockets(Part rocket, int count, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.translate(0.0F, 0.375F, 0.1875F);
        int row = 0;
        for (int i = 0; i < count; i++) {
            rocket.render(poseStack, buffers, light);
            if (row < ROCKETS_PER_ROW_END.length && i == ROCKETS_PER_ROW_END[row]) {
                poseStack.translate(0.0F, -0.1875F, 0.46875F);
                row++;
            } else {
                poseStack.translate(0.0F, 0.0F, -0.1875F);
            }
        }
    }

    /** Draws a plug on the west side of a large base. */
    public static void renderConnector(PoseStack poseStack, MultiBufferSource buffers, int light) {
        CONNECTOR.render(poseStack, buffers, light);
    }
}
