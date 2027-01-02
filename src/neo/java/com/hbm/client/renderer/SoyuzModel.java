package com.hbm.client.renderer;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.satellite.SoyuzSkin;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** The rocket, its launcher and its capsule, which are drawn in the world, in flight and in inventories. */
public final class SoyuzModel {
    public static final float HEIGHT = 52.4F;
    private static final ResourceLocation ROCKET = ObjModel.location("soyuz");
    private static final ResourceLocation LANDER = ObjModel.location("soyuz_lander");
    private static final ResourceLocation MEMENTO = texture("items/polaroid_memento");
    private static final ResourceLocation CAPSULE = texture("models/soyuz_capsule/soyuz_lander");
    private static final ResourceLocation RUSTY_CAPSULE = texture("models/soyuz_capsule/soyuz_lander_rust");
    private static final ResourceLocation CHUTE = texture("models/soyuz_capsule/soyuz_chute");
    private static final int BOOSTERS = 4;

    /** Objects of the model and their textures. */
    private static final String[][] PARTS = {
        {"EngineBlock", "engineblock"},
        {"BottomStage", "bottomstage"},
        {"TopStage", "topstage"},
        {"Payload", "payload"},
        {"PayloadBlocks", "payloadblocks"},
        {"LES", "les"},
        {"LESThrusters", "lesthrusters"},
        {"MainEngines", "mainengines"},
        {"SideEngines", "sideengines"}
    };
    private static final String[][] BOOSTER_PARTS = {
        {"Booster", "booster"},
        {"BoosterEngines", "mainengines"},
        {"BoosterSide", "boosterside"}
    };

    private SoyuzModel() {
    }

    private static ResourceLocation texture(String path) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/" + path + ".png");
    }

    private static void draw(ResourceLocation model, String object, ResourceLocation texture, PoseStack poseStack, MultiBufferSource buffers, int light) {
        ObjModel.get(model, object).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light);
    }

    public static void renderRocket(SoyuzSkin skin, PoseStack poseStack, MultiBufferSource buffers, int light) {
        for (String[] part : PARTS) {
            draw(ROCKET, part[0], skin.texture(part[1]), poseStack, buffers, light);
        }
        for (String[] part : BOOSTER_PARTS) {
            for (int booster = 0; booster < BOOSTERS; booster++) {
                draw(ROCKET, part[0] + ".00" + booster, skin.texture(part[1]), poseStack, buffers, light);
            }
        }
        draw(ROCKET, "Memento", MEMENTO, poseStack, buffers, light);
    }

    public static void renderCapsule(boolean rusty, PoseStack poseStack, MultiBufferSource buffers, int light) {
        draw(LANDER, "Capsule", rusty ? RUSTY_CAPSULE : CAPSULE, poseStack, buffers, light);
    }

    public static void renderChute(PoseStack poseStack, MultiBufferSource buffers, int light) {
        draw(LANDER, "Chute", CHUTE, poseStack, buffers, light);
    }

    /** @param opened how far the tower and the arm lean away from the rocket, in degrees */
    public static void renderLauncher(float opened, PoseStack poseStack, MultiBufferSource buffers, int light) {
        drawLauncher("legs", "leg", poseStack, buffers, light);
        drawLauncher("table", "table", poseStack, buffers, light);
        drawLauncher("tower_base", "tower_base", poseStack, buffers, light);
        drawLauncher("support_base", "support_base", poseStack, buffers, light);
        poseStack.pushPose();
        poseStack.rotateAround(Axis.XP.rotationDegrees(opened), 0.0F, 5.5F, 5.5F);
        drawLauncher("tower", "tower", poseStack, buffers, light);
        poseStack.popPose();
        poseStack.pushPose();
        poseStack.rotateAround(Axis.XN.rotationDegrees(opened), 0.0F, 5.5F, -6.5F);
        drawLauncher("support", "support", poseStack, buffers, light);
        poseStack.popPose();
    }

    private static void drawLauncher(String model, String texture, PoseStack poseStack, MultiBufferSource buffers, int light) {
        ObjModel.get(ObjModel.location("launch_table/soyuz_launcher_" + model))
            .render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(texture("models/soyuz_launcher/launcher_" + texture))), light);
    }
}
