package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.bomb.NuclearBomb;
import com.hbm.menu.NuclearBombMenu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/** Shows a cross-section of the bomb with the parts that are in place. */
public final class NuclearBombScreen extends AbstractMachineScreen<NuclearBombMenu> {
    /** A picture of a part, shown while its slot is filled. */
    private record Picture(int slot, int x, int y, int u, int v, int width, int height) {
    }

    private static final List<Picture> IMPLOSION_LENSES = List.of(
        new Picture(1, 82, 19, 176, 0, 24, 24),
        new Picture(2, 106, 19, 200, 0, 24, 24),
        new Picture(3, 82, 43, 176, 24, 24, 24),
        new Picture(4, 106, 43, 200, 24, 24, 24)
    );
    private static final int DARK_BACKGROUND_LABEL = 0xD8D8D8;

    private final NuclearBomb bomb;
    private final List<Picture> pictures;

    public NuclearBombScreen(NuclearBombMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, texture(menu.bomb()), menu.bomb() == NuclearBomb.TSAR_BOMBA ? 256 : 176, height(menu.bomb()),
            8, height(menu.bomb()) - 94, menu.bomb() == NuclearBomb.TSAR_BOMBA ? DARK_BACKGROUND_LABEL : 4210752, 256, 256);
        bomb = menu.bomb();
        pictures = pictures(bomb);
    }

    private static ResourceLocation texture(NuclearBomb bomb) {
        String name = switch (bomb) {
            case GADGET -> "gadgetschematic";
            case LITTLE_BOY -> "lilboyschematic";
            case FAT_MAN -> "fatmanschematic";
            case IVY_MIKE -> "ivymikeschematic";
            case TSAR_BOMBA -> "tsarbombaschematic";
            case FLEIJA -> "fleijaschematic";
            case PROTOTYPE -> "gui_prototype";
            case BLUE_RINSE -> "soliniumschematic";
            case N2_MINE -> "n2schematic";
        };
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/" + name + ".png");
    }

    private static int height(NuclearBomb bomb) {
        return switch (bomb) {
            case GADGET, FAT_MAN, PROTOTYPE -> 166;
            case IVY_MIKE -> 217;
            case TSAR_BOMBA -> 220;
            default -> 222;
        };
    }

    private static List<Picture> pictures(NuclearBomb bomb) {
        return switch (bomb) {
            case GADGET, FAT_MAN -> IMPLOSION_LENSES;
            case LITTLE_BOY -> List.of(
                new Picture(0, 27, 87, 176, 16, 21, 22),
                new Picture(1, 27, 89, 176, 38, 21, 18),
                new Picture(2, 74, 94, 176, 57, 19, 8),
                new Picture(3, 92, 95, 176, 66, 12, 6),
                new Picture(4, 107, 91, 176, 75, 16, 14)
            );
            case IVY_MIKE -> List.of(
                new Picture(5, 75, 25, 176, 49, 80, 36),
                new Picture(6, 79, 30, 180, 88, 58, 26),
                new Picture(7, 140, 30, 240, 88, 12, 26),
                new Picture(0, 24, 20, 209, 1, 23, 23),
                new Picture(2, 47, 20, 232, 1, 23, 23),
                new Picture(1, 24, 43, 209, 24, 23, 23),
                new Picture(3, 47, 43, 232, 24, 23, 23)
            );
            case TSAR_BOMBA -> List.of(
                new Picture(0, 43, 41, 58, 220, 12, 12),
                new Picture(1, 26, 24, 58, 233, 23, 23),
                new Picture(2, 49, 24, 81, 233, 23, 23),
                new Picture(3, 26, 47, 104, 233, 23, 23),
                new Picture(4, 49, 47, 127, 233, 23, 23),
                new Picture(5, 74, 29, 190, 220, 66, 36),
                new Picture(7, 148, 29, 190, 220, 66, 36),
                new Picture(6, 78, 34, 0, 230, 58, 26),
                new Picture(8, 152, 34, 0, 230, 58, 26)
            );
            case FLEIJA -> List.of(
                new Picture(0, 7, 88, 176, 0, 30, 20),
                new Picture(1, 139, 88, 206, 0, 30, 20),
                new Picture(2, 57, 77, 176, 62, 18, 14),
                new Picture(3, 57, 91, 176, 76, 18, 14),
                new Picture(4, 57, 105, 176, 90, 18, 14),
                new Picture(5, 85, 77, 176, 20, 18, 15),
                new Picture(6, 103, 77, 194, 20, 18, 15),
                new Picture(7, 85, 92, 176, 35, 18, 12),
                new Picture(8, 103, 92, 194, 35, 18, 12),
                new Picture(9, 85, 104, 176, 47, 18, 15),
                new Picture(10, 103, 104, 194, 47, 18, 15)
            );
            case BLUE_RINSE -> List.of(
                new Picture(0, 24, 84, 0, 222, 22, 14),
                new Picture(1, 46, 84, 22, 222, 18, 14),
                new Picture(2, 76, 84, 52, 222, 18, 14),
                new Picture(3, 94, 84, 70, 222, 22, 14),
                new Picture(4, 64, 84, 40, 222, 12, 28),
                new Picture(5, 24, 98, 0, 236, 22, 14),
                new Picture(6, 46, 98, 22, 236, 18, 14),
                new Picture(7, 76, 98, 52, 236, 18, 14),
                new Picture(8, 94, 98, 70, 236, 22, 14)
            );
            case PROTOTYPE, N2_MINE -> List.of();
        };
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Container contents = menu.contents();
        for (Picture picture : pictures) {
            if (bomb.isFilled(contents, picture.slot)) {
                blitTexture(guiGraphics, picture.x, picture.y, picture.u, picture.v, picture.width, picture.height);
            }
        }
        renderStatus(guiGraphics, contents);
    }

    /** The light that tells whether the bomb would go off, and how violently. */
    private void renderStatus(GuiGraphics guiGraphics, Container contents) {
        if (bomb == NuclearBomb.N2_MINE) {
            int height = 6 * bomb.charges(contents);
            blitTexture(guiGraphics, 35, 120 - height, 176, 0, 34, height);
            return;
        }
        if (bomb.radius(contents) <= 0) {
            return;
        }
        switch (bomb) {
            case IVY_MIKE -> blitTexture(guiGraphics, 5, 35, 177, bomb.isComplete(contents) ? 19 : 1, 16, 16);
            case TSAR_BOMBA -> {
                boolean first = bomb.isFirstStageFilled(contents);
                boolean second = bomb.isSecondStageFilled(contents);
                blitTexture(guiGraphics, 221, 39, first ? 166 : 150, second ? 224 : 240, 16, 16);
            }
            case GADGET, FAT_MAN -> blitTexture(guiGraphics, 134, 35, 176, 48, 16, 16);
            case LITTLE_BOY -> blitTexture(guiGraphics, 142, 90, 176, 0, 16, 16);
            case BLUE_RINSE -> blitTexture(guiGraphics, 134, 90, 176, 0, 16, 16);
            default -> {
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (bomb == NuclearBomb.TSAR_BOMBA) {
            guiGraphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 6, DARK_BACKGROUND_LABEL, false);
        } else {
            super.renderLabels(guiGraphics, mouseX, mouseY);
        }
    }
}
