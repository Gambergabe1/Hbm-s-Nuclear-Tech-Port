package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.TurretBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.network.payload.MachineSettingPayload;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmMenuTypes;
import com.hbm.turret.Turret;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class TurretMenu extends AbstractPoweredMachineMenu implements MachineSettingPayload.Receiver {
    private final Block block;

    public TurretMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        this(
            containerId, playerInventory, new SimpleContainer(TurretBlockEntity.SLOT_COUNT), new SimpleContainerData(TurretBlockEntity.dataCount(1)),
            BuiltInRegistries.BLOCK.byId(buffer.readVarInt())
        );
    }

    public TurretMenu(int containerId, Inventory playerInventory, Container container, ContainerData data, Block block) {
        super(HbmMenuTypes.TURRET.get(), containerId, playerInventory, container, TurretBlockEntity.SLOT_COUNT, data, 1, () -> block);
        this.block = block;
        addSlot(new FilteredSlot(container, TurretBlockEntity.SLOT_BATTERY, 152, 99, HbmEnergyHelper::canDischargeIntoMachine));
        for (int i = 0; i < TurretBlockEntity.AMMO_SLOTS; i++) {
            addSlot(new FilteredSlot(container, TurretBlockEntity.SLOT_AMMO + i, 80 + 18 * (i % 3), 63 + 18 * (i / 3), stack -> TurretBlockEntity.isAmmo(getTurret(), stack)));
        }
        addSlot(new FilteredSlot(container, TurretBlockEntity.SLOT_CHIP, 98, 27, stack -> stack.has(HbmDataComponents.TURRET_WHITELIST)));
        addPlayerInventorySlots(8, 140);
        addDataSlots(data);
    }

    public Block getBlock() {
        return block;
    }

    @Nullable
    public Turret getTurret() {
        return Turret.of(block.defaultBlockState());
    }

    public boolean hasSetting(int setting) {
        return (getOption() & setting) != 0;
    }

    public int getKills() {
        return getOption() >> TurretBlockEntity.SETTING_BITS;
    }

    /** The names on the chip. */
    public List<String> getWhitelist() {
        return slots.get(TurretBlockEntity.SLOT_CHIP).getItem().getOrDefault(HbmDataComponents.TURRET_WHITELIST, List.of());
    }

    @Override
    public void setSetting(int setting, int value) {
        if (setting >= 0 && setting < TurretBlockEntity.SETTING_BITS && getMenuContainer() instanceof TurretBlockEntity turret) {
            turret.toggleSetting(1 << setting);
        }
    }

    public void changeWhitelist(String name, boolean add) {
        if (getMenuContainer() instanceof TurretBlockEntity turret) {
            turret.changeWhitelist(name, add);
        }
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
