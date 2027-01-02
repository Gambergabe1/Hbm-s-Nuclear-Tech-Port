package com.hbm.item;

import com.hbm.client.screen.SatelliteCoordinateScreen;
import com.hbm.client.screen.SatelliteMapScreen;
import com.hbm.network.payload.SatelliteStatePayload;
import com.hbm.satellite.Satellite;
import com.hbm.satellite.Satellites;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Optional;

/** Talks to the satellite with the same frequency while its holder has it in the main hand. */
public final class SatelliteControllerItem extends Item {
    private static final int SYNC_INTERVAL = 5;

    public enum Kind {
        /** Shows what the satellite sees. */
        MAP,
        /** Takes coordinates. */
        COORDINATES
    }

    private final Kind kind;

    public SatelliteControllerItem(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide) {
            switch (kind) {
                case MAP -> SatelliteMapScreen.open();
                case COORDINATES -> SatelliteCoordinateScreen.open();
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (selected && level instanceof ServerLevel serverLevel && holder instanceof ServerPlayer player && player.tickCount % SYNC_INTERVAL == 0) {
            int frequency = Satellite.frequency(stack);
            Satellites.Orbiter orbiter = Satellites.get(serverLevel).at(frequency);
            PacketDistributor.sendToPlayer(player, new SatelliteStatePayload(frequency, Optional.ofNullable(orbiter).map(Satellites.Orbiter::item)));
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }
}
