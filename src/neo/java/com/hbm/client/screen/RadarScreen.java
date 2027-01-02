package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.RadarBlockEntity;
import com.hbm.menu.RadarMenu;
import com.hbm.radar.Radar;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Locale;

public final class RadarScreen extends AbstractMachineScreen<RadarMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gui_radar.png");
    private static final int BUTTON_X = -10;
    private static final int BUTTON_Y = 98;
    private static final int BUTTON_DISTANCE = 10;
    private static final int BUTTON_SIZE = 8;
    private static final int POWER_Y = 221;
    private static final int POWER_WIDTH = 200;
    private static final int CENTER_X = 108;
    private static final int CENTER_Y = 117;
    private static final double SCREEN_SIZE = 192.0D;
    private static final int NOISE_TILES = 5;
    private static final int NOISE_SIZE = 40;

    private final RandomSource random = RandomSource.create();

    public RadarScreen(RadarMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 216, 234);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 6, 4210752, false);
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        blitTexture(guiGraphics, BUTTON_X - 4, BUTTON_Y - 4, 216, 198, 14, 46);
        for (RadarBlockEntity.Mode mode : RadarBlockEntity.Mode.values()) {
            if (menu.isOn(mode)) {
                int y = mode.ordinal() * BUTTON_DISTANCE;
                blitTexture(guiGraphics, BUTTON_X, BUTTON_Y + y, 230, 202 + y, BUTTON_SIZE, BUTTON_SIZE);
            }
        }
        if (menu.getPower() <= 0) {
            return;
        }
        blitHorizontalBar(guiGraphics, 8, POWER_Y, 0, 234, POWER_WIDTH, 16, (int) ((long) menu.getPower() * POWER_WIDTH / menu.getMaxPower()));
        if (menu.isJammed()) {
            for (int column = 0; column < NOISE_TILES; column++) {
                for (int row = 0; row < NOISE_TILES; row++) {
                    blitTexture(guiGraphics, 8 + column * NOISE_SIZE, 17 + row * NOISE_SIZE, 216, 118 + random.nextInt(41), NOISE_SIZE, NOISE_SIZE);
                }
            }
            return;
        }
        for (Radar.Blip blip : menu.getBlips()) {
            blitTexture(guiGraphics, blipX(blip) - 4, blipY(blip) - 4, 216, blip.contact().ordinal() * 8, 8, 8);
        }
    }

    private int blipX(Radar.Blip blip) {
        return CENTER_X + onScreen(blip.pos().getX() - menu.getCenter().getX());
    }

    private int blipY(Radar.Blip blip) {
        return CENTER_Y + onScreen(blip.pos().getZ() - menu.getCenter().getZ());
    }

    private static int onScreen(int distance) {
        return (int) (distance * SCREEN_SIZE / (2 * RadarBlockEntity.RANGE + 1));
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int mode = modeAt(mouseX, mouseY);
        if (mode >= 0) {
            guiGraphics.renderComponentTooltip(font, lines("desc.radar.mode." + RadarBlockEntity.Mode.values()[mode].name().toLowerCase(Locale.ROOT)), mouseX, mouseY);
        } else if (isHoveringArea(8, POWER_Y, POWER_WIDTH, 7, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.literal(menu.getPower() + " / " + menu.getMaxPower() + " HE"), mouseX, mouseY);
        } else if (!menu.isJammed()) {
            menu.getBlips().stream()
                .filter(blip -> isHoveringArea(blipX(blip) - 4, blipY(blip) - 4, 8, 8, mouseX, mouseY))
                .findFirst()
                .ifPresent(blip -> guiGraphics.renderComponentTooltip(font, describe(blip), mouseX, mouseY));
        }
    }

    private List<Component> describe(Radar.Blip blip) {
        BlockPos pos = blip.pos();
        BlockPos way = pos.subtract(menu.getCenter());
        return List.of(
            blip.contact().label(),
            Component.translatable("desc.radar.speed", blip.speed()),
            Component.translatable("desc.radar.distance", (int) Math.sqrt(way.distSqr(BlockPos.ZERO))),
            Component.translatable("desc.radar.horizontal_distance", (int) Math.hypot(way.getX(), way.getZ())),
            Component.translatable("desc.radar.coordinates", pos.getX(), pos.getY(), pos.getZ())
        );
    }

    /** The mode that the button under the mouse stands for, or -1. */
    private int modeAt(double mouseX, double mouseY) {
        for (int mode = 0; mode < RadarBlockEntity.Mode.values().length; mode++) {
            if (isClickWithinArea(BUTTON_X, BUTTON_Y + mode * BUTTON_DISTANCE, BUTTON_SIZE, BUTTON_SIZE, mouseX, mouseY)) {
                return mode;
            }
        }
        return -1;
    }

    /** The buttons are outside of the window; items must not be thrown away there. */
    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int button) {
        return modeAt(mouseX, mouseY) < 0 && super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, button);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int mode = modeAt(mouseX, mouseY);
        if (mode >= 0) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, mode);
            playButtonClick();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
