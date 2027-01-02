package com.hbm.blockentity;

import com.hbm.block.ModularBombBlock;
import com.hbm.bomb.ModularWarhead;
import com.hbm.entity.projectile.FallingNukeEntity;
import com.hbm.menu.ModularBombMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class ModularBombBlockEntity extends AbstractStorageBlockEntity {
    public static final int SLOT_COUNT = 27;

    public ModularBombBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.NUKE_CUSTOM.get(), pos, state, SLOT_COUNT, "container.nukeCustom");
    }

    /** @return false if there is nothing in it that explodes */
    public boolean detonate(ServerLevel level) {
        ModularWarhead warhead = ModularWarhead.of(this);
        if (warhead.strongest() == null) {
            return false;
        }
        boolean falls = hasAnyMatching(stack -> stack.is(HbmTags.DROPS_MODULAR_BOMB));
        Direction facing = getBlockState().getValue(ModularBombBlock.FACING);
        clearContent();
        level.removeBlock(worldPosition, false);
        if (falls) {
            FallingNukeEntity.drop(level, Vec3.atBottomCenterOf(worldPosition), facing, warhead);
        } else {
            level.playSound(null, worldPosition, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0F, 0.9F + level.random.nextFloat() * 0.1F);
            warhead.detonate(level, Vec3.atCenterOf(worldPosition));
        }
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return ModularWarhead.accepts(stack) && getItem(slot).isEmpty();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ModularBombMenu(containerId, inventory, this);
    }
}
