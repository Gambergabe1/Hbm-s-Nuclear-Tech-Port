package com.hbm.client.renderer.blockentity;

import com.hbm.client.model.ObjModel;
import com.hbm.registry.HbmItems;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Draws machines in inventories and hands as they look when they are placed, as large as a block. */
public final class MachineItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final String TURBOFAN = "machines/turbofan";
    private static final String MICROWAVE = "machines/microwave";

    /** The first part is the one that has to fit. */
    private static final Map<Supplier<? extends Item>, List<MachinePart>> MODELS = new HashMap<>(Map.of(
        HbmItems.FURNACE_IRON, List.of(
            new MachinePart("machines/furnace_iron", "Main", "furnace_iron"), new MachinePart("machines/furnace_iron", "Off", "furnace_iron")
        ),
        HbmItems.FURNACE_STEEL, List.of(new MachinePart("machines/furnace_steel", "furnace_steel")),
        HbmItems.MACHINE_MICROWAVE, List.of(
            new MachinePart(MICROWAVE, "mainbody_Cube.001", "microwave"), new MachinePart(MICROWAVE, "window_Cube.002", "microwave"),
            new MachinePart(MICROWAVE, "plate_Cylinder", "microwave")
        ),
        HbmItems.MACHINE_BAT9000, List.of(new MachinePart("machines/bat9000", "bat9000")),
        HbmItems.MACHINE_ORBUS, List.of(new MachinePart("machines/orbus", "orbus")),
        HbmItems.MACHINE_TURBOFAN, List.of(
            new MachinePart(TURBOFAN, "Body", "turbofan"), new MachinePart(TURBOFAN, "Blades", "turbofan"), new MachinePart(TURBOFAN, "Afterburner", "turbofan_back")
        ),
        HbmItems.MACHINE_RADGEN, List.of(new MachinePart("radgen", "Base", "rad_gen_body"), new MachinePart("radgen", "Rotor", "rad_gen_body")),
        HbmItems.TESLA, List.of(new MachinePart("tesla", "tesla"))
    ));

    static {
        MODELS.put(HbmItems.LAMP_DEMON, List.of(DemonLampRenderer.LAMP));
        MODELS.put(HbmItems.NUKE_FSTBMB, List.of(
            new MachinePart(BalefireBombRenderer.MODEL, "Body", BalefireBombRenderer.TEXTURE), new MachinePart(BalefireBombRenderer.MODEL, "Balefire", BalefireBombRenderer.TEXTURE)
        ));
        MODELS.put(HbmItems.SPINNY_LIGHT, List.of(
            new MachinePart(SpinnyLightRenderer.MODEL, "base", SpinnyLightRenderer.SOLID), new MachinePart(SpinnyLightRenderer.MODEL, "light", SpinnyLightRenderer.SOLID),
            new MachinePart(SpinnyLightRenderer.MODEL, "dome", SpinnyLightRenderer.GLASS)
        ));
    }

    private final List<MachinePart> parts;

    private MachineItemRenderer(Minecraft minecraft, List<MachinePart> parts) {
        super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
        this.parts = parts;
    }

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        MODELS.forEach((item, parts) -> event.registerItem(new IClientItemExtensions() {
            private MachineItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new MachineItemRenderer(Minecraft.getInstance(), parts);
                }
                return renderer;
            }
        }, item.get()));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        ObjModel.Bounds bounds = ObjModel.get(parts.getFirst().model(), parts.getFirst().object()).bounds();
        float scale = 1.0F / Math.max(bounds.width(), bounds.maxY() - bounds.minY());
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-bounds.centerX(), -(bounds.minY() + bounds.maxY()) * 0.5F, -bounds.centerZ());
        for (MachinePart part : parts) {
            part.render(poseStack, buffers, light);
        }
        poseStack.popPose();
    }
}
