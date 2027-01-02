package com.hbm.radiation;

import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.attachment.HbmLivingData;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** What radiation meters say and how they sound. */
public final class RadiationReadout {
    private static final SoundEvent[] CLICKS = {
        HbmSoundEvents.ITEM_GEIGER1, HbmSoundEvents.ITEM_GEIGER2, HbmSoundEvents.ITEM_GEIGER3, HbmSoundEvents.ITEM_GEIGER4,
        HbmSoundEvents.ITEM_GEIGER5, HbmSoundEvents.ITEM_GEIGER6, HbmSoundEvents.ITEM_GEIGER7, HbmSoundEvents.ITEM_GEIGER8
    };
    /** In RAD/s; the ranges overlap so that the sound changes gradually. */
    private static final float[] GEIGER_RANGES = {2.0F, 5.0F, 15.0F, 30.0F, 60.0F, 120.0F, 240.0F, 480.0F};
    private static final float[] GEIGER_LIMITS = {10.0F, 20.0F, 40.0F, 80.0F, 160.0F, 320.0F, 640.0F, Float.MAX_VALUE};
    private static final int BACKGROUND_CHANCE = 100;
    private static final float TRACE = 0.001F;
    private static final float DOSIMETER_LIMIT = 3.6F;

    private RadiationReadout() {
    }

    /** What a Geiger counter plays four times a second; null for silence. */
    @Nullable
    public static SoundEvent geigerSound(float rads, RandomSource random) {
        if (rads <= TRACE) {
            return random.nextInt(BACKGROUND_CHANCE) == 0 ? CLICKS[0] : null;
        }
        int silences = rads < 1.0F ? 2 : rads < 5.0F ? 1 : 0;
        int matching = silences;
        SoundEvent chosen = null;
        for (int i = 0; i < CLICKS.length; i++) {
            if (rads > GEIGER_RANGES[i] && rads < GEIGER_LIMITS[i] && random.nextInt(++matching) == 0) {
                chosen = CLICKS[i];
            }
        }
        return chosen;
    }

    @Nullable
    public static SoundEvent dosimeterSound(float rads, RandomSource random) {
        if (rads <= TRACE) {
            return random.nextInt(BACKGROUND_CHANCE) == 0 ? CLICKS[0] : null;
        }
        if (rads < 0.5F) {
            return random.nextBoolean() ? CLICKS[0] : null;
        }
        if (rads < 1.0F) {
            return CLICKS[random.nextInt(2)];
        }
        return rads < 2.0F ? CLICKS[1] : CLICKS[2];
    }

    public static void sendGeigerCounter(Player player) {
        HbmLivingData data = HbmAttachmentAccess.living(player);
        float chunk = ChunkRadiation.at(player.level(), player.blockPosition());
        float environment = data.getEnvironmentRads();
        float multiplier = HbmEffectUtil.getRadiationMultiplier(player);
        title(player, "geiger.title", "☢", ChatFormatting.GOLD);
        rate(player, "geiger.chunkRad", chunk, "");
        rate(player, "geiger.envRad", environment, "");
        rate(player, "geiger.recievedRad", environment * multiplier, "");
        line(player, "geiger.playerRad", ChatFormatting.YELLOW, number(data.getRads()) + " RAD", doseColor(data.getRads()));
        line(player, "geiger.playerRes", ChatFormatting.YELLOW, String.format(Locale.ROOT, "%.2f%%", (1.0F - multiplier) * 100.0F),
            multiplier < 1.0F ? ChatFormatting.GREEN : ChatFormatting.WHITE);
    }

    public static void sendDosimeter(Player player) {
        float rads = HbmAttachmentAccess.living(player).getEnvironmentRads() * HbmEffectUtil.getRadiationMultiplier(player);
        title(player, "dosimeter.title", "☢", ChatFormatting.GOLD);
        rate(player, "geiger.recievedRad", Math.min(rads, DOSIMETER_LIMIT), rads > DOSIMETER_LIMIT ? ">" : "");
    }

    public static void sendDigammaDiagnostic(Player player) {
        float digamma = HbmAttachmentAccess.living(player).getDigamma();
        double depletion = (1.0D - Math.pow(0.5D, digamma)) * 100.0D;
        title(player, "digamma.title", "Ϝ", ChatFormatting.DARK_PURPLE);
        line(player, "digamma.playerDigamma", ChatFormatting.LIGHT_PURPLE, number(digamma) + " DRX", ChatFormatting.RED);
        line(player, "digamma.playerHealth", ChatFormatting.LIGHT_PURPLE, String.format(Locale.ROOT, "%.2f%%", depletion),
            depletion < 25.0D ? ChatFormatting.GREEN : depletion < 50.0D ? ChatFormatting.YELLOW : depletion < 75.0D ? ChatFormatting.GOLD : ChatFormatting.RED);
    }

    public static void sendLungDiagnostic(Player player) {
        HbmLivingData data = HbmAttachmentAccess.living(player);
        float asbestos = 1.0F - Math.min((float) data.getAsbestos() / Disease.MAX_LUNG_DAMAGE, 1.0F);
        float coal = 1.0F - Math.min((float) data.getBlacklung() / Disease.MAX_LUNG_DAMAGE, 1.0F);
        title(player, "lung_scanner.title", "☣", ChatFormatting.WHITE);
        health(player, "lung_scanner.player_asbestos_health", asbestos);
        health(player, "lung_scanner.player_coal_health", coal);
        health(player, "lung_scanner.player_total_health", asbestos * coal);
        int contagion = data.getContagion();
        player.sendSystemMessage(Component.translatable("lung_scanner.player_mku").withStyle(ChatFormatting.YELLOW)
            .append(Component.translatable(contagion > 0 ? "lung_scanner.pos" : "lung_scanner.neg")));
        if (contagion > 0) {
            int seconds = contagion / 20;
            line(player, "lung_scanner.player_mku_duration", ChatFormatting.YELLOW,
                String.format(Locale.ROOT, "%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60), ChatFormatting.RED);
        }
    }

    private static void health(Player player, String key, float health) {
        line(player, key, ChatFormatting.YELLOW, String.format(Locale.ROOT, "%.2f%%", health * 100.0F),
            health > 0.75F ? ChatFormatting.GREEN : health > 0.5F ? ChatFormatting.YELLOW : health > 0.25F ? ChatFormatting.GOLD : ChatFormatting.RED);
    }

    private static void title(Player player, String key, String symbol, ChatFormatting color) {
        player.sendSystemMessage(Component.literal("===== " + symbol + " ").append(Component.translatable(key)).append(" " + symbol + " =====").withStyle(color));
    }

    private static void rate(Player player, String key, float rads, String prefix) {
        line(player, key, ChatFormatting.YELLOW, prefix + number(rads) + " RAD/s", rateColor(rads));
    }

    private static void line(Player player, String key, ChatFormatting labelColor, String value, ChatFormatting valueColor) {
        player.sendSystemMessage(Component.translatable(key).append(" ").withStyle(labelColor).append(Component.literal(value).withStyle(valueColor)));
    }

    private static String number(float value) {
        return String.format(Locale.ROOT, "%.3f", value);
    }

    private static ChatFormatting rateColor(float rads) {
        return rads < TRACE ? ChatFormatting.GREEN
            : rads < 1.0F ? ChatFormatting.YELLOW
            : rads < 10.0F ? ChatFormatting.GOLD
            : rads < 100.0F ? ChatFormatting.RED
            : rads < 1000.0F ? ChatFormatting.DARK_RED
            : ChatFormatting.DARK_GRAY;
    }

    private static ChatFormatting doseColor(float rads) {
        return rads < 200.0F ? ChatFormatting.GREEN
            : rads < 400.0F ? ChatFormatting.YELLOW
            : rads < 600.0F ? ChatFormatting.GOLD
            : rads < 800.0F ? ChatFormatting.RED
            : rads < 1000.0F ? ChatFormatting.DARK_RED
            : ChatFormatting.DARK_GRAY;
    }
}
