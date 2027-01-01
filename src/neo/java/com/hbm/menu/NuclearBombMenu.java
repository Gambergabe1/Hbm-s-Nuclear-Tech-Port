package com.hbm.menu;

import com.hbm.bomb.NuclearBomb;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class NuclearBombMenu extends AbstractMachineMenu {
    private final NuclearBomb bomb;

    public NuclearBombMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, inventory, buffer.readEnum(NuclearBomb.class));
    }

    private NuclearBombMenu(int containerId, Inventory inventory, NuclearBomb bomb) {
        this(containerId, inventory, new SimpleContainer(bomb.parts().size()), bomb);
    }

    public NuclearBombMenu(int containerId, Inventory inventory, Container container, NuclearBomb bomb) {
        super(HbmMenuTypes.NUCLEAR_BOMB.get(), containerId, inventory, container, bomb.parts().size(), new SimpleContainerData(0), 0);
        this.bomb = bomb;
        for (int i = 0; i < bomb.parts().size(); i++) {
            addSlot(new PartSlot(container, i, bomb.parts().get(i)));
        }
        switch (bomb) {
            case GADGET, FAT_MAN, PROTOTYPE -> addPlayerInventorySlots(8, 84);
            case IVY_MIKE -> addPlayerInventorySlots(8, 135);
            case TSAR_BOMBA -> addPlayerInventorySlots(48, 138);
            default -> addPlayerInventorySlots(8, 140);
        }
    }

    public NuclearBomb bomb() {
        return bomb;
    }

    /** For the client, which only sees what is in the slots. */
    public Container contents() {
        return container;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToRange(stack, 0, bomb.parts().size()) || moveWithinPlayerInventory(stack, index);
    }

    private static final class PartSlot extends Slot {
        private final NuclearBomb.Part part;

        private PartSlot(Container container, int slot, NuclearBomb.Part part) {
            super(container, slot, part.x(), part.y());
            this.part = part;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return part.accepts(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }
}
