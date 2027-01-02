package com.hbm.blockentity;

import com.hbm.block.hazard.LandmineBlock;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Arms the mine once whoever placed it has stepped away. */
public final class LandmineBlockEntity extends BlockEntity {
    private boolean primed;
    private boolean defused;

    public LandmineBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.LANDMINE.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LandmineBlockEntity mine) {
        if (!(level instanceof ServerLevel serverLevel) || !(state.getBlock() instanceof LandmineBlock block)) {
            return;
        }
        boolean clear = level.getEntitiesOfClass(LivingEntity.class, block.type().trigger(pos), EntitySelector.NO_SPECTATORS).isEmpty();
        if (!clear && mine.primed) {
            block.detonate(serverLevel, pos);
        } else if (clear && !mine.primed) {
            level.playSound(null, pos, HbmSoundEvents.ITEM_TECH_BOOP, SoundSource.BLOCKS, 2.0F, 1.0F);
            mine.primed = true;
            mine.setChanged();
        }
    }

    public boolean isDefused() {
        return defused;
    }

    public void defuse() {
        defused = true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("primed", primed);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        primed = tag.getBoolean("primed");
    }
}
