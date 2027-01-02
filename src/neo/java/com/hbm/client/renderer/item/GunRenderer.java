package com.hbm.client.renderer.item;

import com.hbm.HbmNuclearTech;
import com.hbm.client.GunClient;
import com.hbm.gun.GunItem;
import com.hbm.gun.LoadedMagazine;
import com.hbm.item.CrucibleItem;
import com.hbm.item.MeshItem;
import com.hbm.registry.HbmDataComponents;
import com.google.gson.JsonElement;
import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.JsonOps;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/** Guns and some other items in hands, in frames and on the ground. In inventories most of them are flat icons. */
public final class GunRenderer extends BlockEntityWithoutLevelRenderer {
    private static final Map<ResourceLocation, GunModel> MODELS = new HashMap<>();

    private GunRenderer(Minecraft minecraft) {
        super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
    }

    /** Reads {@code gun_models} from resource packs. */
    public static final class Loader extends SimpleJsonResourceReloadListener {
        public Loader() {
            super(new Gson(), "gun_models");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
            MODELS.clear();
            files.forEach((id, json) -> GunModel.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(error -> HbmNuclearTech.LOGGER.error("Could not read gun model {}: {}", id, error))
                .ifPresent(model -> MODELS.put(id, model)));
        }
    }

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        Item[] guns = BuiltInRegistries.ITEM.stream().filter(GunItem.class::isInstance).toArray(Item[]::new);
        Item[] others = BuiltInRegistries.ITEM.stream().filter(MeshItem.class::isInstance).toArray(Item[]::new);
        event.registerItem(new IClientItemExtensions() {
            private GunRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new GunRenderer(Minecraft.getInstance());
                }
                return renderer;
            }
        }, others);
        event.registerItem(new IClientItemExtensions() {
            private GunRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new GunRenderer(Minecraft.getInstance());
                }
                return renderer;
            }

            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return HumanoidModel.ArmPose.BOW_AND_ARROW;
            }

            @Override
            public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack stack, float partialTick, float equipped, float swing) {
                float kick = GunClient.kick(partialTick);
                poseStack.translate(0.0F, 0.02F * kick, 0.1F * kick);
                poseStack.mulPose(Axis.XP.rotationDegrees(4.0F * kick));
                return false;
            }
        }, guns);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        GunModel model = MODELS.get(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        if (model == null) {
            return;
        }
        LoadedMagazine loaded = stack.get(HbmDataComponents.LOADED_MAGAZINE);
        int rounds = loaded == null ? 0 : loaded.rounds();
        poseStack.pushPose();
        // Item models are centred on the middle of a block.
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.scale(model.scale(), model.scale(), model.scale());
        for (GunModel.Part part : model.parts()) {
            if (rounds < part.rounds() || part.charged() && stack.getItem() instanceof CrucibleItem && CrucibleItem.charges(stack) == 0) {
                continue;
            }
            poseStack.pushPose();
            poseStack.translate(part.offset().x, part.offset().y, part.offset().z);
            if (part.spin().isPresent() && context.firstPerson()) {
                GunModel.Spin spin = part.spin().get();
                Vector3f pivot = spin.pivot();
                poseStack.rotateAround(Axis.of(spin.axis()).rotationDegrees(GunClient.spin()), pivot.x, pivot.y, pivot.z);
            }
            // Some of the models are open, so both sides have to be drawn.
            RenderType type = part.glow() ? RenderType.entityTranslucentEmissive(part.texture()) : RenderType.entityCutoutNoCull(part.texture());
            part.mesh().render(poseStack.last(), buffers.getBuffer(type), part.glow() ? LightTexture.FULL_BRIGHT : light);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
