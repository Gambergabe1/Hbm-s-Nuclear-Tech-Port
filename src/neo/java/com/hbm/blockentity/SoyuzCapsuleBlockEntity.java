package com.hbm.blockentity;

import com.hbm.entity.projectile.SoyuzCapsuleEntity;
import com.hbm.menu.SoyuzCapsuleMenu;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

public final class SoyuzCapsuleBlockEntity extends AbstractMachineBlockEntity {
    /** The rocket can be used again. */
    public static final int SLOT_ROCKET = SoyuzCapsuleEntity.PAYLOAD_SIZE;
    public static final int SLOT_COUNT = SLOT_ROCKET + 1;

    public SoyuzCapsuleBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.SOYUZ_CAPSULE.get(), pos, state, SLOT_COUNT);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.soyuzCapsule");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new SoyuzCapsuleMenu(containerId, inventory, this);
    }
}
