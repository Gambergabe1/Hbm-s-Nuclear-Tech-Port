package com.hbm.event;

import com.hbm.registry.HbmItems;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Random;
import java.util.Set;

/** Signs with the right words on them turn into the hidden catalog. */
public final class HiddenCatalogEvents {
    /** What the words are is for players to find out. */
    private static final Set<String> HASHES = Set.of(
        "41de5c372b0589bbdb80571e87efa95ea9e34b0d74c6005b8eab495b7afd9994",
        "31da6223a100ed348ceb3254ceab67c9cc102cb2a04ac24de0df3ef3479b1036"
    );
    private static final int SALT_BOUND = 0xFFFFFF;

    private HiddenCatalogEvents() {
    }

    public static void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
        BlockPos pos = event.getPos();
        if (event.getLevel() instanceof ServerLevel level && level.getBlockEntity(pos) instanceof SignBlockEntity sign
            && (HASHES.contains(hash(sign.getFrontText())) || HASHES.contains(hash(sign.getBackText())))) {
            level.destroyBlock(pos, false);
            Block.popResource(level, pos, HbmItems.BOBMAZON_HIDDEN.toStack());
            event.setCanceled(true);
        }
    }

    private static String hash(SignText text) {
        StringBuilder salted = new StringBuilder();
        for (int i = 0; i < SignText.LINES; i++) {
            String line = text.getMessage(i, false).getString();
            if (line.isEmpty()) {
                return "";
            }
            salted.append(line).append(new Random(line.getBytes(StandardCharsets.UTF_8)[0]).nextInt(SALT_BOUND));
        }
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(salted.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
