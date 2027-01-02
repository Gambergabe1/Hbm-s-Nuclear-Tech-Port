package com.hbm.client.renderer;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjMobModel;
import com.hbm.client.renderer.effect.EnergyBeams;
import com.hbm.entity.mob.TeslaCrabEntity;
import com.hbm.util.ElectricArcs;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Of Tesla crabs as well as of taint crabs. */
public final class TeslaCrabRenderer<T extends TeslaCrabEntity> extends MobRenderer<T, ObjMobModel<T>> {
    private static final int ARC_COLOR = 0xFF0051C4;

    private final ResourceLocation texture;

    private TeslaCrabRenderer(EntityRendererProvider.Context context, ObjMobModel<T> model, String texture) {
        super(context, model, 0.0F);
        this.texture = texture(texture);
        addLayer(new GlowLayer<>(this, texture(texture + "_e")));
    }

    public static <T extends TeslaCrabEntity> TeslaCrabRenderer<T> tesla(EntityRendererProvider.Context context) {
        return new TeslaCrabRenderer<>(context, new ObjMobModel.Crab<>("mobs/teslacrab", 0.0F, "Front", "Back"), "teslacrab");
    }

    public static <T extends TeslaCrabEntity> TeslaCrabRenderer<T> taint(EntityRendererProvider.Context context) {
        return new TeslaCrabRenderer<>(context, new ObjMobModel.Crab<>("mobs/taintcrab", 90.0F, "Legs1", "Legs2"), "taintcrab");
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/entity/" + name + ".png");
    }

    @Override
    public void render(T crab, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        super.render(crab, yaw, partialTick, poseStack, buffers, light);
        if (!crab.isAlive()) {
            return;
        }
        Vec3 coil = crab.position().add(0.0D, crab.coilHeight(), 0.0D);
        poseStack.pushPose();
        poseStack.translate(0.0D, crab.coilHeight(), 0.0D);
        for (LivingEntity target : ElectricArcs.targets(crab.level(), coil, crab.arcRange(), crab)) {
            Vec3 path = target.getPosition(partialTick).add(0.0D, target.getBbHeight() * 0.5D, 0.0D).subtract(crab.getPosition(partialTick).add(0.0D, crab.coilHeight(), 0.0D));
            EnergyBeams.renderArc(poseStack, buffers, path, crab.level().getGameTime() * 31L + target.getId(), ARC_COLOR);
        }
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(T crab) {
        return texture;
    }
}
