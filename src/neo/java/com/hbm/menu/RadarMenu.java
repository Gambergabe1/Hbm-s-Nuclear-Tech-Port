package com.hbm.menu;

import com.hbm.blockentity.RadarBlockEntity;
import com.hbm.network.payload.RadarBlipsPayload;
import com.hbm.radar.Radar;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** The buttons are the modes of the radar. There is no room for items. */
public final class RadarMenu extends AbstractPoweredMachineMenu {
    private BlockPos center = BlockPos.ZERO;
    private List<Radar.Blip> blips = List.of();
    private List<Radar.Blip> sent;

    public RadarMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(0), new SimpleContainerData(RadarBlockEntity.dataCount(0)));
    }

    public RadarMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(HbmMenuTypes.MACHINE_RADAR.get(), containerId, playerInventory, container, 0, data, 0, HbmBlocks.MACHINE_RADAR);
        addDataSlots(data);
    }

    public boolean isOn(RadarBlockEntity.Mode mode) {
        return mode.isOn(getOption());
    }

    public boolean isJammed() {
        return RadarBlockEntity.isJammed(getOption());
    }

    /** Where the radar is; known on the client as soon as the first image has come. */
    public BlockPos getCenter() {
        return center;
    }

    public List<Radar.Blip> getBlips() {
        return blips;
    }

    public void show(BlockPos center, List<Radar.Blip> blips) {
        this.center = center;
        this.blips = blips;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (container instanceof RadarBlockEntity radar && radar.blips() != sent && playerInventory.player instanceof ServerPlayer player) {
            sent = radar.blips();
            PacketDistributor.sendToPlayer(player, new RadarBlipsPayload(containerId, radar.getBlockPos(), sent));
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button >= 0 && button < RadarBlockEntity.Mode.values().length && container instanceof RadarBlockEntity radar) {
            radar.toggle(RadarBlockEntity.Mode.values()[button]);
            return true;
        }
        return super.clickMenuButton(player, button);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return false;
    }
}
