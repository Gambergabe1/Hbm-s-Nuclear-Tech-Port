package com.hbm.client.renderer.effect;

import com.hbm.HbmNuclearTech;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** For explosions, which shine through fog and ignore the light around them. */
public final class EffectRenderTypes extends RenderStateShard {
    private static final int BUFFER_SIZE = 1 << 20;
    private static final ShaderStateShard SHADER = new ShaderStateShard(GameRenderer::getPositionTexColorShader);

    static final RenderType CLOUDLET = create("hbm_cloudlet", "textures/particle/particle_base.png", TRANSLUCENT_TRANSPARENCY);
    static final RenderType FLARE = create("hbm_flare", "textures/particle/flare.png", LIGHTNING_TRANSPARENCY);
    static final RenderType ASH = create("hbm_ash", "textures/entity/fallout.png", TRANSLUCENT_TRANSPARENCY);
    static final RenderType SCHRABIDIUM_SPHERE = createSphere("hbm_schrabidium_sphere", "textures/models/explosion/blastfleija.png");
    static final RenderType SOLINIUM_SPHERE = createSphere("hbm_solinium_sphere", "textures/models/explosion/blastsolinium.png");
    static final RenderType SWIRL = create("hbm_swirl", "textures/entity/bhole.png", TRANSLUCENT_TRANSPARENCY);
    static final RenderType SWIRL_GLOW = create("hbm_swirl_glow", "textures/entity/bhole.png", LIGHTNING_TRANSPARENCY);
    static final RenderType ACCRETION_DISC = create("hbm_accretion_disc", "textures/entity/bholedisc.png", TRANSLUCENT_TRANSPARENCY);
    static final RenderType ACCRETION_DISC_GLOW = create("hbm_accretion_disc_glow", "textures/entity/bholedisc.png", LIGHTNING_TRANSPARENCY);
    static final RenderType IMPACT_WAVE = create("hbm_impact_wave", "textures/models/explosion/tomblast.png", TRANSLUCENT_TRANSPARENCY);
    static final RenderType SATELLITE_FLAME = create("hbm_satellite_flame", "textures/models/explosion/tom_flame.png", LIGHTNING_TRANSPARENCY);
    /** On the egg of a balefire bomb. */
    public static final RenderType BALEFIRE_GLINT = create("hbm_balefire_glint", "textures/misc/glintbf.png", LIGHTNING_TRANSPARENCY);
    /** The glass of a warning light that is on. */
    public static final RenderType WARNING_LIGHT = create("hbm_warning_light", "textures/blocks/spinnylight.png", LIGHTNING_TRANSPARENCY);
    /** Solid color without any light on it. */
    public static final RenderType DARKNESS = RenderType.create("hbm_darkness", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, BUFFER_SIZE, false, false,
        RenderType.CompositeState.builder()
            .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
            .setCullState(NO_CULL)
            .createCompositeState(false));
    /** Light without a texture. */
    public static final RenderType GLOW = RenderType.create("hbm_glow", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, true,
        RenderType.CompositeState.builder()
            .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
            .setTransparencyState(LIGHTNING_TRANSPARENCY)
            .setCullState(NO_CULL)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false));

    /** Lines that nothing is in front of. */
    public static final RenderType OUTLINES = RenderType.create("hbm_outlines", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 1536, false, false,
        RenderType.CompositeState.builder()
            .setShaderState(RENDERTYPE_LINES_SHADER)
            .setLineState(new LineStateShard(java.util.OptionalDouble.of(2.0)))
            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
            .setDepthTestState(NO_DEPTH_TEST)
            .setCullState(NO_CULL)
            .setWriteMaskState(COLOR_WRITE)
            .createCompositeState(false));

    private EffectRenderTypes() {
        super("", () -> {
        }, () -> {
        });
    }

    private static TextureStateShard texture(String path) {
        return new TextureStateShard(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, path), false, false);
    }

    /** Sort the quads yourself, nearest last. */
    private static RenderType create(String name, String texture, TransparencyStateShard transparency) {
        return RenderType.create(name, DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, BUFFER_SIZE, false, false,
            RenderType.CompositeState.builder()
                .setShaderState(SHADER)
                .setTextureState(texture(texture))
                .setTransparencyState(transparency)
                .setCullState(NO_CULL)
                .setWriteMaskState(COLOR_WRITE)
                .createCompositeState(false));
    }

    private static RenderType createSphere(String name, String texture) {
        return RenderType.create(name, DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, BUFFER_SIZE, false, false,
            RenderType.CompositeState.builder()
                .setShaderState(SHADER)
                .setTextureState(texture(texture))
                .setCullState(NO_CULL)
                .createCompositeState(false));
    }
}
