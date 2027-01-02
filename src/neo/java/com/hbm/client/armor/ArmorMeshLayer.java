package com.hbm.client.armor;

import com.hbm.HbmNuclearTech;
import com.hbm.armor.ArmorModSlot;
import com.hbm.armor.HbmArmorUtil;
import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.client.armor.ArmorModel.Bone;
import com.hbm.client.armor.ArmorModel.Part;
import com.hbm.client.model.ObjModel;
import com.hbm.item.WingsItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Armor, and things built into it, with meshes of their own. */
public final class ArmorMeshLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final ResourceLocation WINGS = ObjModel.location("armor/murk");
    private static final ResourceLocation WINGS_TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/armor/wings_murk.png");

    public ArmorMeshLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount, float partialTick, float age, float yaw, float pitch) {
        for (EquipmentSlot slot : SLOTS) {
            ItemStack armor = entity.getItemBySlot(slot);
            if (armor.isEmpty()) {
                continue;
            }
            render(poseStack, buffers, light, entity, armor, partialTick);
            if (HbmArmorUtil.hasArmorMods(armor)) {
                render(poseStack, buffers, light, entity, HbmArmorUtil.getInstalledArmorMod(armor, slot == EquipmentSlot.HEAD ? ArmorModSlot.HELMET_ONLY : ArmorModSlot.CHEST_ONLY), partialTick);
            }
            if (armor.getItem() instanceof WingsItem wings) {
                renderWings(poseStack, buffers, light, entity, wings.isBeating(), age, armor.hasFoil());
            }
        }
    }

    private void render(PoseStack poseStack, MultiBufferSource buffers, int light, T entity, ItemStack item, float partialTick) {
        ArmorModel model = ArmorModels.get(item);
        if (model == null) {
            return;
        }
        for (Part part : model.parts()) {
            if (part.when().isPresent() && !matches(part.when().get(), entity, item)) {
                continue;
            }
            poseStack.pushPose();
            pose(poseStack, entity, part.bone(), partialTick);
            poseStack.scale(part.scale() / 16.0F, part.scale() / 16.0F, part.scale() / 16.0F);
            VertexConsumer buffer = ItemRenderer.getArmorFoilBuffer(buffers, RenderType.armorCutoutNoCull(part.texture()), item.hasFoil() && !part.glow());
            ObjModel.get(part.model(), part.part().orElse(null)).render(poseStack.last(), buffer, part.glow() ? LightTexture.FULL_BRIGHT : light);
            poseStack.popPose();
        }
    }

    private boolean matches(ArmorModel.Condition condition, T entity, ItemStack item) {
        return switch (condition) {
            case FILTER -> !HbmArmorUtil.getGasMaskFilter(item).isEmpty();
            case FLYING -> isFlying(entity);
            case GROUNDED -> !isFlying(entity);
        };
    }

    private boolean isFlying(T entity) {
        return entity.isFallFlying() || entity instanceof Player player && !player.onGround()
            && HbmAttachmentAccess.player(player).isHovering() && HbmAttachmentAccess.player(player).isBackpackEnabled();
    }

    private void pose(PoseStack poseStack, T entity, Bone bone, float partialTick) {
        M model = getParentModel();
        if (model.young) {
            if (bone == Bone.HEAD) {
                poseStack.scale(0.75F, 0.75F, 0.75F);
                poseStack.translate(0.0F, 1.0F, 0.0F);
            } else {
                poseStack.scale(0.5F, 0.5F, 0.5F);
                poseStack.translate(0.0F, 1.5F, 0.0F);
            }
        }
        ModelPart joint = switch (bone) {
            case HEAD -> model.head;
            case BODY, CAPE -> model.body;
            case LEFT_ARM -> model.leftArm;
            case RIGHT_ARM -> model.rightArm;
            case LEFT_LEG -> model.leftLeg;
            case RIGHT_LEG -> model.rightLeg;
        };
        joint.translateAndRotate(poseStack);
        poseStack.translate(-bone.x / 16.0F, -bone.y / 16.0F, 0.0F);
        if (bone == Bone.CAPE) {
            poseStack.translate(0.0F, 0.0F, 2.0F / 16.0F);
            trail(poseStack, entity, partialTick);
        }
    }

    /** The way that the cape of a player moves. */
    private void trail(PoseStack poseStack, T entity, float partialTick) {
        float swing = 0.0F;
        float lift = 0.0F;
        float sway = 0.0F;
        if (entity instanceof AbstractClientPlayer player) {
            double x = Mth.lerp(partialTick, player.xCloakO, player.xCloak) - Mth.lerp(partialTick, player.xo, player.getX());
            double y = Mth.lerp(partialTick, player.yCloakO, player.yCloak) - Mth.lerp(partialTick, player.yo, player.getY());
            double z = Mth.lerp(partialTick, player.zCloakO, player.zCloak) - Mth.lerp(partialTick, player.zo, player.getZ());
            float yaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot) * Mth.DEG_TO_RAD;
            double sin = Mth.sin(yaw);
            double cos = -Mth.cos(yaw);
            lift = Mth.clamp((float) y * 10.0F, -6.0F, 32.0F);
            swing = Mth.clamp((float) (x * sin + z * cos) * 100.0F, 0.0F, 150.0F);
            sway = Mth.clamp((float) (x * cos - z * sin) * 100.0F, -20.0F, 20.0F);
            lift += Mth.sin(Mth.lerp(partialTick, player.walkDistO, player.walkDist) * 6.0F) * 32.0F * Mth.lerp(partialTick, player.oBob, player.bob);
        }
        poseStack.mulPose(Axis.XP.rotationDegrees(6.0F + swing / 2.0F + lift));
        poseStack.mulPose(Axis.ZP.rotationDegrees(sway / 2.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - sway / 2.0F));
    }

    private void renderWings(PoseStack poseStack, MultiBufferSource buffers, int light, T entity, boolean beating, float age, boolean foil) {
        float base;
        float tip;
        if (beating) {
            base = entity.onGround() ? 20.0F : Mth.sin(age * 0.2F) * 20.0F;
            tip = entity.onGround() ? 160.0F : -Mth.cos(age * 0.2F) * 50.0F + 30.0F;
        } else if (entity.onGround()) {
            base = 30.0F;
            tip = -30.0F;
        } else {
            boolean falling = entity.getDeltaMovement().y < -0.1;
            base = falling ? 0.0F : 30.0F;
            tip = falling ? 10.0F : 20.0F;
        }
        poseStack.pushPose();
        pose(poseStack, entity, Bone.BODY, 0.0F);
        poseStack.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        poseStack.translate(0.0F, -2.0F, 0.0F);
        VertexConsumer buffer = ItemRenderer.getArmorFoilBuffer(buffers, RenderType.armorCutoutNoCull(WINGS_TEXTURE), foil);
        for (int side = 1; side >= -1; side -= 2) {
            String name = side == 1 ? "Left" : "Right";
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(-10.0F * side));
            poseStack.translate(side, 5.0F, 3.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(base * 0.5F * side));
            poseStack.mulPose(Axis.ZP.rotationDegrees((base + 5.0F) * side));
            poseStack.mulPose(Axis.XP.rotationDegrees(45.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(base * side));
            poseStack.translate(-side, -5.0F, -3.0F);
            ObjModel.get(WINGS, name + "Base").render(poseStack.last(), buffer, light);
            poseStack.translate(16.0F * side, 5.0F, 2.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(tip * side));
            poseStack.mulPose(Axis.ZP.rotationDegrees((tip * 0.25F + 5.0F) * side));
            poseStack.translate(-16.0F * side, -5.0F, -2.0F);
            ObjModel.get(WINGS, name + "Tip").render(poseStack.last(), buffer, light);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
