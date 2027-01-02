package com.hbm.client.particle;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/** The flash in the analysis chamber of a particle accelerator, which grows and fades. */
public final class CollisionParticle extends TextureSheetParticle {
    private static final int LIFETIME = 10;
    private static final float GROWTH = 0.15F;
    private static final ParticleRenderType LIGHT = new ParticleRenderType() {
        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
            RenderSystem.depthMask(false);
            RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public boolean isTranslucent() {
            return true;
        }

        @Override
        public String toString() {
            return "hbm:light";
        }
    };

    private CollisionParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        lifetime = LIFETIME;
        hasPhysics = false;
    }

    public static ParticleProvider<SimpleParticleType> provider(SpriteSet sprites) {
        return (type, level, x, y, z, speedX, speedY, speedZ) -> {
            CollisionParticle particle = new CollisionParticle(level, x, y, z);
            particle.pickSprite(sprites);
            return particle;
        };
    }

    @Override
    public float getQuadSize(float partialTick) {
        setAlpha(Mth.clamp(1.0F - (age + partialTick) / lifetime, 0.0F, 1.0F));
        return (age + partialTick) * GROWTH;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return LIGHT;
    }
}
