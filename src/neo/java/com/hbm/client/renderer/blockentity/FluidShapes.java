package com.hbm.client.renderer.blockentity;

import com.hbm.client.model.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** Draws fluids with their own texture and colour. Those that glow do so here too. */
final class FluidShapes {
    private static final RenderType RENDER_TYPE = RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS);

    private FluidShapes() {
    }

    private static TextureAtlasSprite sprite(FluidStack fluid) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(IClientFluidTypeExtensions.of(fluid.getFluidType()).getStillTexture(fluid));
    }

    private static int color(FluidStack fluid) {
        return 0xFF000000 | IClientFluidTypeExtensions.of(fluid.getFluidType()).getTintColor(fluid);
    }

    private static int light(FluidStack fluid, int light) {
        return LightTexture.pack(Math.max(LightTexture.block(light), fluid.getFluidType().getLightLevel(fluid)), LightTexture.sky(light));
    }

    static void model(ObjModel model, PoseStack poseStack, MultiBufferSource buffers, FluidStack fluid, int light) {
        model.render(poseStack.last(), buffers.getBuffer(RENDER_TYPE), sprite(fluid), light(fluid, light), color(fluid));
    }

    /** An upright surface that is one block wide and faces south. */
    static void window(PoseStack poseStack, MultiBufferSource buffers, FluidStack fluid, float z, float bottom, float height, int light) {
        TextureAtlasSprite sprite = sprite(fluid);
        VertexConsumer buffer = buffers.getBuffer(RENDER_TYPE);
        int color = color(fluid);
        int fluidLight = light(fluid, light);
        for (float from = 0.0F; from < height; from++) {
            float to = Math.min(from + 1.0F, height);
            float[][] corners = {{-0.5F, from, 0.0F, 0.0F}, {0.5F, from, 1.0F, 0.0F}, {0.5F, to, 1.0F, to - from}, {-0.5F, to, 0.0F, to - from}};
            for (float[] corner : corners) {
                buffer.addVertex(poseStack.last(), corner[0], bottom + corner[1], z)
                    .setColor(color)
                    .setUv(sprite.getU(corner[2]), sprite.getV(corner[3]))
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(fluidLight)
                    .setNormal(poseStack.last(), 0.0F, 0.0F, 1.0F);
            }
        }
    }
}
