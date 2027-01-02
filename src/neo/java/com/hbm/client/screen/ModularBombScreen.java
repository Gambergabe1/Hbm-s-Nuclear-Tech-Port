package com.hbm.client.screen;

import com.hbm.HbmNuclearTech;
import com.hbm.bomb.ModularWarhead;
import com.hbm.bomb.Payload;
import com.hbm.config.BombConfig;
import com.hbm.menu.ModularBombMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Lights up the stages of the bomb that are filled, and the one that will go off in another color. */
public final class ModularBombScreen extends AbstractMachineScreen<ModularBombMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/gui/gunbombschematic.png");
    private static final int STAGE_Y = 89;
    private static final int STAGE_SIZE = 18;

    public ModularBombScreen(ModularBombMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TEXTURE, 176, 222);
    }

    private static int stageX(Payload payload) {
        return switch (payload) {
            case CONVENTIONAL -> 16;
            case NUCLEAR -> 34;
            case THERMONUCLEAR, SALTED -> 52;
            case BALEFIRE -> 70;
            case SCHRABIDIUM -> 88;
            case SOLINIUM -> 106;
            case EUPHEMIUM -> 142;
        };
    }

    private static int stageV(Payload payload) {
        return switch (payload) {
            case CONVENTIONAL, SALTED -> 0;
            case NUCLEAR -> 18;
            case THERMONUCLEAR -> 36;
            case BALEFIRE -> 54;
            case SCHRABIDIUM -> 72;
            case SOLINIUM -> 90;
            case EUPHEMIUM -> 108;
        };
    }

    @Override
    protected void renderMachineGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        ModularWarhead warhead = menu.warhead();
        Payload strongest = warhead.strongest();
        for (Payload payload : Payload.values()) {
            if (payload != Payload.SALTED && warhead.amount(payload) > 0.0F) {
                // There is only one picture of the last stage.
                boolean bright = payload == strongest && payload != Payload.EUPHEMIUM;
                blitTexture(guiGraphics, stageX(payload), STAGE_Y, bright ? 194 : 176, stageV(payload), STAGE_SIZE, STAGE_SIZE);
            }
        }
        if (warhead.amount(Payload.SALTED) > 0.0F) {
            boolean used = strongest == Payload.NUCLEAR || strongest == Payload.THERMONUCLEAR;
            blitTexture(guiGraphics, 53, 83, used ? 201 : 176, 125, 25, 29);
        }
    }

    @Override
    protected void renderExtraTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHoveringArea(53, 83, 25, 5, mouseX, mouseY) || isHoveringArea(53, 106, 25, 5, mouseX, mouseY)) {
            renderStage(guiGraphics, Payload.SALTED, mouseX, mouseY);
            return;
        }
        for (Payload payload : Payload.values()) {
            if (payload != Payload.SALTED && isHoveringArea(stageX(payload), STAGE_Y - 1, STAGE_SIZE, STAGE_SIZE, mouseX, mouseY)) {
                renderStage(guiGraphics, payload, mouseX, mouseY);
            }
        }
    }

    private void renderStage(GuiGraphics guiGraphics, Payload payload, int mouseX, int mouseY) {
        ModularWarhead warhead = menu.warhead();
        int cap = BombConfig.modularCap(payload);
        String key = "gui.hbm.modular_bomb." + payload.getSerializedName();
        boolean grows = payload != Payload.CONVENTIONAL && payload != Payload.SALTED && payload != Payload.EUPHEMIUM;
        List<Component> tooltip = new ArrayList<>();
        tooltip.add((grows
            ? Component.translatable("gui.hbm.modular_bomb.radius_adjusted", Component.translatable(key), format(warhead.amount(payload)), format(warhead.radius(payload)), cap)
            : Component.translatable(payload == Payload.EUPHEMIUM ? "gui.hbm.modular_bomb.level" : "gui.hbm.modular_bomb.radius", Component.translatable(key), format(warhead.amount(payload)), cap)
        ).withStyle(ChatFormatting.YELLOW));
        tooltip.addAll(lines(key + ".desc"));
        tooltip.addAll(lines(key + ".quote").stream().<Component>map(line -> line.copy().withStyle(ChatFormatting.ITALIC)).toList());
        guiGraphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
    }

    private static String format(float amount) {
        return amount == (int) amount ? Integer.toString((int) amount) : String.format("%.1f", amount);
    }
}
