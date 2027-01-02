package com.hbm.client.armor;

import com.hbm.armor.ArmorSet;
import com.hbm.armor.ArmorSet.Feature;
import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.client.renderer.effect.EffectRenderTypes;
import com.hbm.item.EnergyItem;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Locale;

/** What the wearer of a suit sees through its helmet. */
public final class ArmorVision {
    private static final double RANGE = 64.0;
    private static final int MAX_BARS = 100;
    private static final int TEXT = 0xFF8000;
    private static float lastRads;
    private static float radsGained;

    private ArmorVision() {
    }

    private static boolean wears(Feature feature) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && !player.isSpectator() && ArmorSet.wears(player, feature);
    }

    /** One bar for each point of health. */
    public static void onRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        Minecraft minecraft = Minecraft.getInstance();
        LivingEntity entity = event.getEntity();
        if (entity == minecraft.player || entity.isVehicle() || entity.isInvisibleTo(minecraft.player) || !Minecraft.renderNames()
            || entity.distanceToSqr(minecraft.player) > RANGE * RANGE || !wears(Feature.VATS)) {
            return;
        }
        int health = Math.min(Mth.ceil(entity.getHealth()), MAX_BARS);
        int missing = Math.min(Mth.ceil(entity.getMaxHealth()), MAX_BARS) - health;
        Component bar = Component.literal("|".repeat(health)).withStyle(ChatFormatting.RED)
            .append(Component.literal("|".repeat(Math.max(0, missing))).withStyle(ChatFormatting.DARK_GRAY));
        PoseStack poseStack = event.getPoseStack();
        Font font = minecraft.font;
        poseStack.pushPose();
        poseStack.translate(0.0F, entity.getBbHeight() + 0.75F, 0.0F);
        poseStack.mulPose(minecraft.getEntityRenderDispatcher().cameraOrientation());
        poseStack.scale(0.025F, -0.025F, 0.025F);
        font.drawInBatch(bar, -font.width(bar) / 2.0F, 0.0F, -1, false, poseStack.last().pose(), event.getMultiBufferSource(),
            Font.DisplayMode.NORMAL, 0x40000000, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || !wears(Feature.THERMAL)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 camera = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer buffer = buffers.getBuffer(EffectRenderTypes.OUTLINES);
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            int color = color(entity);
            if (entity == minecraft.getCameraEntity() || color == 0 || entity.distanceToSqr(camera) > RANGE * RANGE) {
                continue;
            }
            Vec3 offset = entity.getPosition(partialTick).subtract(entity.position()).subtract(camera);
            AABB box = entity.getBoundingBox().move(offset);
            LevelRenderer.renderLineBox(poseStack, buffer, box, (color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, 1.0F);
        }
        // The render type leaves the depth test as it is.
        RenderSystem.disableDepthTest();
        buffers.endBatch(EffectRenderTypes.OUTLINES);
        RenderSystem.enableDepthTest();
    }

    private static int color(Entity entity) {
        return entity instanceof Enemy ? 0xFF0000
            : entity instanceof Player ? 0xFF00FF
            : entity instanceof LivingEntity ? 0x00FF00
            : entity instanceof ItemEntity ? 0xFFFF80 : 0;
    }

    public static void onRenderLayer(RenderGuiLayerEvent.Pre event) {
        if ((event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH) || event.getName().equals(VanillaGuiLayers.ARMOR_LEVEL)) && wears(Feature.HUD)) {
            event.setCanceled(true);
        }
    }

    /** Health, charge and radiation in place of the hearts. */
    public static void renderHud(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui || minecraft.gameMode == null || !minecraft.gameMode.canHurtPlayer() || !wears(Feature.HUD)) {
            return;
        }
        LocalPlayer player = minecraft.player;
        long charge = 0;
        long capacity = 0;
        for (ItemStack armor : player.getArmorSlots()) {
            if (armor.getItem() instanceof EnergyItem item) {
                charge += item.getStoredEnergy(armor);
                capacity += item.getCapacity(armor);
            }
        }
        float rads = HbmAttachmentAccess.living(player).getRads();
        if (player.tickCount % 20 == 0 && rads != lastRads) {
            radsGained = rads - lastRads;
            lastRads = rads;
        } else if (player.tickCount % 20 == 0) {
            radsGained = 0.0F;
        }
        int left = graphics.guiWidth() / 2 - 91;
        int bottom = graphics.guiHeight() - 39;
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(left, bottom - 10, 0.0F);
        pose.scale(2.0F, 2.0F, 1.0F);
        graphics.drawString(minecraft.font, "+" + Mth.ceil(player.getHealth() * 5.0F), 0, 0, TEXT);
        graphics.drawString(minecraft.font, "||" + (capacity == 0 ? 0 : charge * 100 / capacity), 46 - 23 + 2, 0, TEXT);
        pose.popPose();
        int filled = Math.clamp((int) (rads * 80.0F / 1000.0F), 0, 80);
        graphics.fill(left, bottom - 16, left + 81, bottom - 12, 0x80000000);
        graphics.fill(left, bottom - 15, left + filled, bottom - 13, 0xFF000000 | TEXT);
        String gained = radsGained > 1000.0F ? ">1000 RAD/s" : radsGained > 0.0F ? String.format(Locale.ROOT, "%.1f RAD/s", radsGained) : "";
        graphics.drawString(minecraft.font, gained, left, bottom - 26, TEXT);
    }
}
