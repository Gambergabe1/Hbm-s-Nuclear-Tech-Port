package com.hbm.blockentity;

import com.hbm.menu.MissileAssemblyMenu;
import com.hbm.missile.MissileAssembly;
import com.hbm.missile.MissilePart;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmSoundEvents;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.Nullable;

/** Puts the parts of a missile together. */
public final class MissileAssemblyBlockEntity extends AbstractMachineBlockEntity {
    public static final int SLOT_CHIP = 0;
    public static final int SLOT_WARHEAD = 1;
    public static final int SLOT_FUSELAGE = 2;
    public static final int SLOT_FINS = 3;
    public static final int SLOT_THRUSTER = 4;
    public static final int SLOT_OUTPUT = 5;
    public static final int SLOT_COUNT = 6;
    /** What goes into each slot. */
    private static final MissilePart.Type[] TYPES = {
        MissilePart.Type.CHIP, MissilePart.Type.WARHEAD, MissilePart.Type.FUSELAGE, MissilePart.Type.FINS, MissilePart.Type.THRUSTER
    };

    private final IItemHandler itemHandler = new InvWrapper(this) {
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == SLOT_OUTPUT ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    };

    public MissileAssemblyBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.MACHINE_MISSILE_ASSEMBLY.get(), pos, state, SLOT_COUNT);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public static boolean fitsSlot(int slot, ItemStack stack) {
        MissilePart part = MissilePart.of(stack.getItemHolder());
        return slot < TYPES.length && part != null && part.kind().type() == TYPES[slot];
    }

    @Nullable
    private static <T extends MissilePart.Kind> T kind(Container parts, int slot, Class<T> type) {
        MissilePart part = MissilePart.of(parts.getItem(slot).getItemHolder());
        return part != null && type.isInstance(part.kind()) ? type.cast(part.kind()) : null;
    }

    /** Whether the part in this slot goes together with the others. */
    public static boolean matches(Container parts, int slot) {
        MissilePart.Tip warhead = kind(parts, SLOT_WARHEAD, MissilePart.Tip.class);
        MissilePart.Fuselage fuselage = kind(parts, SLOT_FUSELAGE, MissilePart.Fuselage.class);
        MissilePart.Fins fins = kind(parts, SLOT_FINS, MissilePart.Fins.class);
        MissilePart.Thruster thruster = kind(parts, SLOT_THRUSTER, MissilePart.Thruster.class);
        return switch (slot) {
            case SLOT_CHIP -> kind(parts, SLOT_CHIP, MissilePart.Chip.class) != null;
            case SLOT_WARHEAD -> warhead != null && fuselage != null && warhead.size() == fuselage.top() && (thruster == null || warhead.weight() <= thruster.lift());
            case SLOT_FUSELAGE -> fuselage != null;
            case SLOT_FINS -> fins != null && fuselage != null && fins.size() == fuselage.bottom();
            case SLOT_THRUSTER -> thruster != null && fuselage != null && thruster.size() == fuselage.bottom() && thruster.fuel() == fuselage.fuel();
            default -> false;
        };
    }

    /** What the parts make, or nothing if they do not go together. */
    public static Optional<MissileAssembly> result(Container parts) {
        ItemStack fins = parts.getItem(SLOT_FINS);
        MissileAssembly missile = new MissileAssembly(
            parts.getItem(SLOT_CHIP).getItemHolder(), parts.getItem(SLOT_WARHEAD).getItemHolder(), parts.getItem(SLOT_FUSELAGE).getItemHolder(),
            fins.isEmpty() ? Optional.empty() : Optional.of(fins.getItemHolder()), parts.getItem(SLOT_THRUSTER).getItemHolder()
        );
        return missile.parts().filter(MissileAssembly.Parts::fits).map(fitting -> missile);
    }

    public boolean assemble() {
        ItemStack missile = result(this).map(MissileAssembly::toStack).orElse(ItemStack.EMPTY);
        if (!canMergeResultIntoSlot(SLOT_OUTPUT, missile)) {
            return false;
        }
        for (int slot = 0; slot < SLOT_OUTPUT; slot++) {
            items.get(slot).shrink(1);
        }
        mergeResultIntoSlot(SLOT_OUTPUT, missile);
        setChanged();
        level.playSound(null, worldPosition, HbmSoundEvents.BLOCK_MISSILE_ASSEMBLY2, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return fitsSlot(slot, stack);
    }

    /** The parts are to be seen on top of the block. */
    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return ContainerHelper.saveAllItems(new CompoundTag(), items, registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.missileAssembly");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new MissileAssemblyMenu(containerId, inventory, this);
    }
}
