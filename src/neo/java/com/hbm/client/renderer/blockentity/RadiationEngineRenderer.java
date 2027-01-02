package com.hbm.client.renderer.blockentity;

import com.hbm.blockentity.RadiationEngineBlockEntity;
import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;

/** The rotor behind the glass turns as fast as the engine runs. */
public final class RadiationEngineRenderer implements BlockEntityRenderer<RadiationEngineBlockEntity> {
    private static final String MODEL = "radgen";
    private static final MachinePart BASE = new MachinePart(MODEL, "Base", "rad_gen_body");
    private static final MachinePart ROTOR = new MachinePart(MODEL, "Rotor", "rad_gen_body");
    private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath("neoforge", "white");
    private static final int LIGHT_COLOR = 0xFF00FF00;
    private static final int GLASS_COLOR = 0x4C80BFFF;
    private static final float AXIS_HEIGHT = 1.5F;
    /** In degrees, at full strength. */
    private static final float TURN_PER_TICK = 45.0F;

    @Override
    public void render(RadiationEngineBlockEntity machine, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int packedLight, int packedOverlay) {
        if (machine.getLevel() == null) {
            return;
        }
        int light = MachinePose.light(machine, 3);
        poseStack.pushPose();
        MachinePose.turn(poseStack, machine.getBlockState());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        BASE.render(poseStack, buffers, light);
        poseStack.pushPose();
        if (machine.isActive()) {
            float time = machine.getLevel().getGameTime() % 24_000L + partialTick;
            poseStack.rotateAround(Axis.XP.rotationDegrees(time * machine.getShownStrength() * TURN_PER_TICK % 360.0F), 0.0F, AXIS_HEIGHT, 0.0F);
        }
        ROTOR.render(poseStack, buffers, light);
        poseStack.popPose();
        TextureAtlasSprite white = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(WHITE);
        ResourceLocation model = ObjModel.location(MODEL);
        ObjModel.get(model, "Light").render(
            poseStack.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), white, machine.isActive() ? LightTexture.FULL_BRIGHT : light, LIGHT_COLOR
        );
        ObjModel.get(model, "Glass").render(poseStack.last(), buffers.getBuffer(Sheets.translucentCullBlockSheet()), white, light, GLASS_COLOR);
        poseStack.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(RadiationEngineBlockEntity machine) {
        return MachinePose.bounds(machine);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
