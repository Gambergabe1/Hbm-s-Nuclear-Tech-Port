package com.hbm.item;

import com.hbm.armor.Flight;
import com.hbm.attachment.HbmPlayerData;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.phys.Vec3;

/** Slow down every fall. Those that beat can also fly. */
public class WingsItem extends ModularArmorItem {
    private final boolean beating;

    public WingsItem(Holder<ArmorMaterial> material, Properties properties, ResourceLocation texture, boolean beating) {
        super(material, Type.CHESTPLATE, properties, texture, texture, null, 0.0F);
        this.beating = beating;
    }

    public boolean isBeating() {
        return beating;
    }

    public void fly(Player player, HbmPlayerData data) {
        if (player.onGround() || player.isInWater()) {
            return;
        }
        Flight.limitFall(player, 0.4);
        if (!beating) {
            if (player.isShiftKeyDown()) {
                Flight.glide(player, 0.2);
            }
            return;
        }
        if (data.isJetpackActive()) {
            Flight.rise(player, 0.2, 0.8);
        } else if (data.isBackpackEnabled() && !player.isShiftKeyDown()) {
            Flight.hover(player);
        }
        if (data.isBackpackEnabled() && player.isLocalPlayer()) {
            double speed = player.isShiftKeyDown() ? 0.25 : 1.0;
            Vec3 ahead = Vec3.directionFromRotation(0.0F, player.getYRot());
            player.setDeltaMovement(player.getDeltaMovement()
                .add(ahead.scale(0.35 * speed * Math.signum(player.zza)))
                .add(new Vec3(ahead.z, 0.0, -ahead.x).scale(0.15 * speed * Math.signum(player.xxa))));
        }
    }
}
