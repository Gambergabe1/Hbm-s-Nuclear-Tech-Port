package com.hbm.blockentity;

import com.hbm.block.NuclearBombBlock;
import com.hbm.bomb.NuclearBomb;
import com.hbm.entity.effect.EnergySphereEntity;
import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.menu.NuclearBombMenu;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class NuclearBombBlockEntity extends AbstractStorageBlockEntity {
    private final NuclearBomb bomb;

    public NuclearBombBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, ((NuclearBombBlock) state.getBlock()).bomb());
    }

    private NuclearBombBlockEntity(BlockPos pos, BlockState state, NuclearBomb bomb) {
        super(HbmBlockEntityTypes.NUCLEAR_BOMB.get(), pos, state, bomb.parts().size(), bomb.titleKey());
        this.bomb = bomb;
    }

    public NuclearBomb bomb() {
        return bomb;
    }

    /** @return false if parts are missing */
    public boolean detonate(ServerLevel level) {
        int radius = bomb.radius(this);
        if (radius <= 0) {
            return false;
        }
        Vec3 center = Vec3.atCenterOf(worldPosition);
        clearContent();
        level.removeBlock(worldPosition, false);
        level.playSound(null, worldPosition, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0F, 0.9F + level.random.nextFloat() * 0.1F);
        switch (bomb.effect()) {
            case NUCLEAR -> NuclearExplosionEntity.detonate(level, center, radius, true);
            case CONVENTIONAL -> NuclearExplosionEntity.detonate(level, center, radius, false);
            case SCHRABIDIUM -> EnergySphereEntity.detonate(level, center, radius, false);
            case SOLINIUM -> EnergySphereEntity.detonate(level, center, radius, true);
        }
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return bomb.parts().get(slot).accepts(stack) && getItem(slot).isEmpty();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new NuclearBombMenu(containerId, inventory, this, bomb);
    }

    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        buffer.writeEnum(bomb);
    }
}
