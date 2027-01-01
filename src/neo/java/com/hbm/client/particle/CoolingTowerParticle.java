package com.hbm.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** Steam from a cooling tower or smoke from a coker that rises, grows, fades and drifts away. */
public final class CoolingTowerParticle extends TextureSheetParticle {
    private static final float ALPHA = 0.25F;

    private final float baseSize;
    private final float growth;
    private final float lift;

    private CoolingTowerParticle(ClientLevel level, double x, double y, double z, float baseSize, float growth, float lift, int lifetime, float brightness) {
        super(level, x, y, z);
        this.baseSize = baseSize;
        this.growth = growth;
        this.lift = lift;
        this.lifetime = lifetime;
        quadSize = baseSize;
        hasPhysics = false;
        alpha = ALPHA;
        setColor(brightness, brightness, brightness);
    }

    /** Steam from the small tower shoots up, that from the large one drifts for longer and gets larger. */
    public static ParticleProvider<SimpleParticleType> provider(SpriteSet sprites, boolean large) {
        return (type, level, x, y, z, speedX, speedY, speedZ) -> {
            CoolingTowerParticle particle = large
                ? new CoolingTowerParticle(level, x, y, z, 1.0F, 5.0F, 1.0F, 750 + level.random.nextInt(750), steam(level))
                : new CoolingTowerParticle(level, x, y, z, 0.5F, 3.0F, 1.5F, 250 + level.random.nextInt(250), steam(level));
            particle.pickSprite(sprites);
            return particle;
        };
    }

    private static float steam(ClientLevel level) {
        return 0.9F + level.random.nextFloat() * 0.05F;
    }

    /** Dark smoke that shoots up from the coker. */
    public static ParticleProvider<SimpleParticleType> smokeProvider(SpriteSet sprites) {
        return (type, level, x, y, z, speedX, speedY, speedZ) -> {
            float brightness = 0.25F + level.random.nextFloat() * 0.05F;
            CoolingTowerParticle particle = new CoolingTowerParticle(level, x, y, z, 0.75F, 3.0F, 10.0F, 200 + level.random.nextInt(50), brightness);
            particle.pickSprite(sprites);
            return particle;
        };
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        float ageScale = (float) age / lifetime;
        alpha = ALPHA - ageScale * ALPHA;
        quadSize = baseSize + growth * ageScale * growth * ageScale;
        if (yd < lift) {
            yd += 0.01D;
        }
        xd += random.nextGaussian() * 0.075D * ageScale + 0.02D * ageScale;
        yd -= 0.01D * ageScale;
        zd += random.nextGaussian() * 0.075D * ageScale;
        move(xd, yd, zd);
        xd *= 0.925D;
        yd *= 0.925D;
        zd *= 0.925D;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
