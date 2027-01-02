package com.hbm.client.renderer.projectile;

import com.hbm.HbmNuclearTech;
import com.hbm.client.model.ObjModel;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.gun.Ammunition;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import org.joml.Matrix4f;

/** All models point south. */
public final class BulletRenderer extends EntityRenderer<BulletEntity> {
    private static final ResourceLocation BULLET = projectile("bullet");
    private static final ResourceLocation METEOR = texture("blocks/block_meteor_molten");
    private static final int ORB_SEGMENTS = 16;
    private static final int ORB_RINGS = 8;
    private static final int ORB_COLOR = 0x8080FF;
    private static final int OPAQUE = 0xFF000000;

    public BulletRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    private static ResourceLocation texture(String path) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/" + path + ".png");
    }

    private static ResourceLocation projectile(String name) {
        return texture("models/projectiles/" + name);
    }

    private static ResourceLocation model(String name) {
        return ObjModel.location("projectiles/" + name);
    }

    /** They are long gone from where the game thinks they are. */
    @Override
    public boolean shouldRender(BulletEntity bullet, Frustum frustum, double x, double y, double z) {
        return bullet.shouldRender(x, y, z);
    }

    @Override
    public void render(BulletEntity bullet, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        Ammunition ammunition = bullet.ammunition();
        if (ammunition == null) {
            return;
        }
        Ammunition.Look look = ammunition.look();
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, bullet.yRotO, bullet.getYRot())));
        poseStack.mulPose(Axis.XN.rotationDegrees(Mth.lerp(partialTick, bullet.xRotO, bullet.getXRot())));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Math.floorMod(bullet.getId() * 37, 90) - 45));
        switch (look.shape()) {
            case NONE -> {
            }
            case BULLET -> draw(poseStack, buffers, look, "bullet", BULLET, light);
            case PELLET -> draw(poseStack, buffers, look, "pellet", texture("entity/buckshot"), light);
            case ROCKET -> draw(poseStack, buffers, look, "rocket", texture("entity/modelrocket"), light);
            case GRENADE -> draw(poseStack, buffers, look, "grenade", texture("entity/modelgrenade"), light);
            case NUKE -> draw(poseStack, buffers, look, "mini_nuke", projectile("mininuke"), light);
            case MIRV -> draw(poseStack, buffers, look, "mirv", projectile("mirv"), light);
            case BALEFLARE -> draw(poseStack, buffers, look, "baleflare", projectile("baleflare"), light);
            case FLECHETTE, DART -> {
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                float scale = look.shape() == Ammunition.Shape.DART ? 2.0F : 1.0F;
                poseStack.scale(scale, scale, scale);
                ObjModel.get(model("projectiles"), "Flechette")
                    .render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(look.texture().orElse(projectile("flechette")))), light);
            }
            case SAW_BLADE -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
                poseStack.scale(0.375F, 0.375F, 0.375F);
                ObjModel.get(ObjModel.location("rpc"))
                    .render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(look.texture().orElse(texture("models/weapons/rpc")))), light);
            }
            case METEOR -> ObjModel.get(ObjModel.location("weapons/meteor"))
                .render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(look.texture().orElse(METEOR))), LightTexture.FULL_BRIGHT);
            case BOLT -> drawBolt(poseStack.last().pose(), buffers.getBuffer(EffectRenderTypes.GLOW), color(bullet, look));
            case ORB -> {
                int color = look.color().map(TextColor::getValue).orElse(ORB_COLOR);
                VertexConsumer buffer = buffers.getBuffer(EffectRenderTypes.GLOW);
                drawOrb(poseStack.last().pose(), buffer, 0.5F, 0x80000000 | color);
                drawOrb(poseStack.last().pose(), buffer, 0.3F, OPAQUE | color);
            }
        }
        poseStack.popPose();
    }

    private static void draw(PoseStack poseStack, MultiBufferSource buffers, Ammunition.Look look, String model, ResourceLocation texture, int light) {
        ObjModel.get(model(model)).render(poseStack.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(look.texture().orElse(texture))), light);
    }

    private static int color(BulletEntity bullet, Ammunition.Look look) {
        return look.color().map(TextColor::getValue).orElseGet(() -> Mth.hsvToRgb(RandomSource.create(bullet.getId() * 31L).nextFloat(), 1.0F, 0.8F));
    }

    private static void drawBolt(Matrix4f pose, VertexConsumer buffer, int color) {
        int solid = OPAQUE | color;
        float length = 0.75F;
        float core = 0.1875F;
        for (int side = 0; side < 4; side++) {
            float x1 = side == 0 || side == 3 ? 1.0F : -1.0F;
            float y1 = side < 2 ? 1.0F : -1.0F;
            // The next corner, a quarter turn further.
            float x2 = -y1;
            float y2 = x1;
            // The halo around the tip, the tip and the tail.
            triangle(buffer, pose, length * 6, solid, length * 3, color, x1 * 2 * core, y1 * 2 * core, x2 * 2 * core, y2 * 2 * core);
            triangle(buffer, pose, length * 6, solid, length * 4, solid, x1 * core, y1 * core, x2 * core, y2 * core);
            buffer.addVertex(pose, x1 * core, y1 * core, length * 4).setColor(solid);
            buffer.addVertex(pose, x2 * core, y2 * core, length * 4).setColor(solid);
            buffer.addVertex(pose, x2 * core, y2 * core, 0.0F).setColor(color);
            buffer.addVertex(pose, x1 * core, y1 * core, 0.0F).setColor(color);
        }
    }

    private static void triangle(
        VertexConsumer buffer, Matrix4f pose, float tip, int tipColor, float base, int baseColor, float x1, float y1, float x2, float y2
    ) {
        buffer.addVertex(pose, 0.0F, 0.0F, tip).setColor(tipColor);
        buffer.addVertex(pose, 0.0F, 0.0F, tip).setColor(tipColor);
        buffer.addVertex(pose, x1, y1, base).setColor(baseColor);
        buffer.addVertex(pose, x2, y2, base).setColor(baseColor);
    }

    private static void drawOrb(Matrix4f pose, VertexConsumer buffer, float radius, int color) {
        for (int ring = 0; ring < ORB_RINGS; ring++) {
            for (int segment = 0; segment < ORB_SEGMENTS; segment++) {
                orbVertex(buffer, pose, radius, segment, ring, color);
                orbVertex(buffer, pose, radius, segment, ring + 1, color);
                orbVertex(buffer, pose, radius, segment + 1, ring + 1, color);
                orbVertex(buffer, pose, radius, segment + 1, ring, color);
            }
        }
    }

    private static void orbVertex(VertexConsumer buffer, Matrix4f pose, float radius, int segment, int ring, int color) {
        float longitude = Mth.TWO_PI * segment / ORB_SEGMENTS;
        float latitude = Mth.PI * ring / ORB_RINGS;
        float around = Mth.sin(latitude) * radius;
        buffer.addVertex(pose, Mth.cos(longitude) * around, Mth.cos(latitude) * radius, Mth.sin(longitude) * around).setColor(color);
    }

    @Override
    public ResourceLocation getTextureLocation(BulletEntity bullet) {
        return BULLET;
    }
}
