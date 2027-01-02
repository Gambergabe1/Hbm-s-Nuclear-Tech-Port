package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.client.state.SatelliteLink;
import com.hbm.network.payload.SatelliteCommandPayload;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.satellite.Satellite;
import com.mojang.blaze3d.platform.NativeImage;

import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.network.PacketDistributor;

/** What a satellite sees of the land around the player. */
public final class SatelliteMapScreen extends Screen {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/satellites/gui_sat_interface.png");
    private static final ResourceLocation MAP = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "satellite_map");
    private static final int SIZE = 216;
    private static final int MAP_START = 8;
    private static final int MAP_SIZE = 200;
    private static final int STEP = 50;
    private static final long ROW_TIME = 15L;
    private static final int MAX_ROWS_PER_FRAME = 10;
    private static final int OPAQUE = 0xFF000000;

    /** For ores without a color of their own. */
    private static final int UNKNOWN_ORE = 0xC0C0C0;

    private static final int BLIP_OTHER = 5;
    private static final int BLIP_MONSTER = 6;
    private static final int BLIP_PLAYER = 7;
    private static final double BLIP_HEIGHT = 5000.0D;
    private static final double LEAST_VOLUME = 0.5D;

    private final Reference2IntMap<Block> oreColors = new Reference2IntOpenHashMap<>();
    private int centerX;
    private int centerZ;
    private int left;
    private int top;
    private DynamicTexture map;
    private int row;
    private long lastRowTime;

    private SatelliteMapScreen() {
        super(Component.translatable("item.hbm.sat_interface"));
        centerX = Minecraft.getInstance().player.getBlockX();
        centerZ = Minecraft.getInstance().player.getBlockZ();
        oreColors.defaultReturnValue(-1);
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new SatelliteMapScreen());
    }

    @Override
    protected void init() {
        left = (width - SIZE) / 2;
        top = (height - SIZE) / 2;
        if (map == null) {
            map = new DynamicTexture(MAP_SIZE, MAP_SIZE, true);
            minecraft.getTextureManager().register(MAP, map);
        }
    }

    @Override
    public void removed() {
        minecraft.getTextureManager().release(MAP);
        map = null;
    }

    private void clear() {
        map.getPixels().fillRect(0, 0, MAP_SIZE, MAP_SIZE, 0);
        map.upload();
        row = 0;
    }

    private boolean isOnMap(double mouseX, double mouseY) {
        return mouseX >= left + MAP_START && mouseX < left + MAP_START + MAP_SIZE && mouseY >= top + MAP_START && mouseY < top + MAP_START + MAP_SIZE;
    }

    private int worldX(double mouseX) {
        return centerX + (int) Math.floor(mouseX) - left - MAP_START - MAP_SIZE / 2;
    }

    private int worldZ(double mouseY) {
        return centerZ + (int) Math.floor(mouseY) - top - MAP_START - MAP_SIZE / 2;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        Satellite satellite = SatelliteLink.satellite();
        if (satellite != null && satellite.strike().isPresent() && isOnMap(mouseX, mouseY)) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(HbmSoundEvents.ITEM_TECH_BLEEP, 1.0F));
            PacketDistributor.sendToServer(new SatelliteCommandPayload(SatelliteLink.frequency(), worldX(mouseX), 0, worldZ(mouseY)));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        Options options = minecraft.options;
        if (options.keyUp.matches(key, scanCode)) {
            move(0, -STEP);
        } else if (options.keyDown.matches(key, scanCode)) {
            move(0, STEP);
        } else if (options.keyLeft.matches(key, scanCode)) {
            move(-STEP, 0);
        } else if (options.keyRight.matches(key, scanCode)) {
            move(STEP, 0);
        } else if (options.keyInventory.matches(key, scanCode)) {
            onClose();
        } else {
            return super.keyPressed(key, scanCode, modifiers);
        }
        return true;
    }

    private void move(int x, int z) {
        centerX += x;
        centerZ += z;
        clear();
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.blit(TEXTURE, left, top, 0, 0, SIZE, SIZE);
        Satellite satellite = SatelliteLink.satellite();
        if (satellite == null) {
            guiGraphics.blit(TEXTURE, left + (SIZE - 121) / 2, top + (SIZE - 12) / 2, 0, 216, 121, 12);
        } else if (satellite.views().isEmpty()) {
            guiGraphics.blit(TEXTURE, left + (SIZE - 77) / 2, top + (SIZE - 12) / 2, 0, 228, 77, 12);
        } else {
            boolean ores = satellite.views().contains(Satellite.View.ORES);
            if (ores || satellite.views().contains(Satellite.View.MAP)) {
                scan(minecraft.level, ores);
                guiGraphics.blit(MAP, left + MAP_START, top + MAP_START, 0, 0, MAP_SIZE, MAP_SIZE, MAP_SIZE, MAP_SIZE);
            }
            if (satellite.views().contains(Satellite.View.RADAR)) {
                drawBlips(guiGraphics);
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        Satellite satellite = SatelliteLink.satellite();
        if (satellite != null && satellite.strike().isPresent() && isOnMap(mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(worldX(mouseX) + " / " + worldZ(mouseY)), mouseX, mouseY);
        }
    }

    /** The image comes in row by row. */
    private void scan(ClientLevel level, boolean ores) {
        long now = Util.getMillis();
        int rows = (int) Math.min(MAX_ROWS_PER_FRAME, (now - lastRowTime) / ROW_TIME);
        if (rows <= 0) {
            return;
        }
        lastRowTime = now;
        NativeImage image = map.getPixels();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (; rows > 0; rows--) {
            for (int column = 0; column < MAP_SIZE; column++) {
                pos.set(centerX + column - MAP_SIZE / 2, 0, centerZ + row - MAP_SIZE / 2);
                int color = ores ? oreColor(level, pos) : surfaceColor(level, pos);
                // The image wants blue where others have red.
                image.setPixelRGBA(column, row, OPAQUE | (color & 0xFF) << 16 | color & 0xFF00 | color >> 16 & 0xFF);
            }
            row = (row + 1) % MAP_SIZE;
        }
        map.upload();
    }

    private static int surfaceColor(ClientLevel level, BlockPos.MutableBlockPos pos) {
        pos.setY(level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) - 1);
        return level.getBlockState(pos).getMapColor(level, pos).col;
    }

    /** The topmost ore under the feet of the player, or black. */
    private int oreColor(ClientLevel level, BlockPos.MutableBlockPos pos) {
        for (int y = Math.min(minecraft.player.getBlockY(), level.getMaxBuildHeight() - 1); y >= level.getMinBuildHeight(); y--) {
            Block block = level.getBlockState(pos.setY(y)).getBlock();
            int color = oreColors.getInt(block);
            if (color < 0) {
                TextColor known = block.builtInRegistryHolder().getData(HbmDataMaps.ORE_SCAN_COLORS);
                color = known != null ? known.getValue() : block.defaultBlockState().is(Tags.Blocks.ORES) ? UNKNOWN_ORE : 0;
                oreColors.put(block, color);
            }
            if (color != 0) {
                return color;
            }
        }
        return 0;
    }

    private void drawBlips(GuiGraphics guiGraphics) {
        double reach = MAP_SIZE / 2.0D;
        AABB area = new AABB(centerX - reach, minecraft.level.getMinBuildHeight(), centerZ - reach, centerX + reach, BLIP_HEIGHT, centerZ + reach);
        for (Entity entity : minecraft.level.getEntities(minecraft.player, area)) {
            if (entity.getBbWidth() * entity.getBbWidth() * entity.getBbHeight() < LEAST_VOLUME) {
                continue;
            }
            int x = (int) ((entity.getX() - centerX) * 192.0D / 201.0D);
            int z = (int) ((entity.getZ() - centerZ) * 192.0D / 201.0D);
            int blip = entity instanceof Player ? BLIP_PLAYER : entity instanceof Enemy ? BLIP_MONSTER : BLIP_OTHER;
            guiGraphics.blit(TEXTURE, left + SIZE / 2 + x - 4, top + SIZE / 2 + z - 4, 216, 8 * blip, 8, 8);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
