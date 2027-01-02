package com.hbm.blockentity;

import com.hbm.bomb.BombFiller;
import com.hbm.entity.effect.PoisonCloudEntity;
import com.hbm.entity.projectile.BombletEntity;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.gun.Ammunition;
import com.hbm.menu.MultiPurposeBombMenu;
import com.hbm.missile.Missile;
import com.hbm.missile.Warhead;
import com.hbm.radiation.Contamination;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class MultiPurposeBombBlockEntity extends AbstractStorageBlockEntity {
    public static final int SLOT_COUNT = 6;
    public static final int SLOT_FIRST_FILLER = 2;
    public static final int SLOT_SECOND_FILLER = 5;
    private static final float BLAST = 8.0F;
    private static final float CLOUDS_PER_SPEED = 50.0F;
    private static final Missile.Bomblet BOMBLET = new Missile.Bomblet(
        new Warhead(Optional.of(new Warhead.Blast(5, false, false, false, false, 0)), 0, 0, Optional.empty(), List.of(), Ammunition.Impact.NOTHING),
        0.5F, 1.0F, Optional.empty()
    );

    public MultiPurposeBombBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.BOMB_MULTI.get(), pos, state, SLOT_COUNT, "container.bombMulti");
    }

    public static boolean isFillerSlot(int slot) {
        return slot == SLOT_FIRST_FILLER || slot == SLOT_SECOND_FILLER;
    }

    public static boolean accepts(int slot, ItemStack stack) {
        return isFillerSlot(slot) ? !HbmDataMaps.bombFiller(stack).equals(BombFiller.NOTHING) : stack.is(Items.TNT);
    }

    /** @return false if some of the TNT is missing */
    public boolean detonate(ServerLevel level) {
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (!isFillerSlot(slot) && !accepts(slot, getItem(slot))) {
                return false;
            }
        }
        BombFiller filler = HbmDataMaps.bombFiller(getItem(SLOT_FIRST_FILLER)).plus(HbmDataMaps.bombFiller(getItem(SLOT_SECOND_FILLER)));
        clearContent();
        level.removeBlock(worldPosition, false);
        Vec3 center = Vec3.atCenterOf(worldPosition);
        RandomSource random = level.random;
        ExplosionLarge.explode(level, center.x, center.y, center.z, BLAST + filler.blast(), true, true, true);
        for (int i = 0; i < filler.bomblets(); i++) {
            BombletEntity.release(level, center, new Vec3(random.nextGaussian() * 0.5D, random.nextGaussian(), random.nextGaussian() * 0.5D),
                BOMBLET, new Vec3(0.0D, -BOMBLET.gravity(), 0.0D));
        }
        if (filler.fire() > 0) {
            Warhead.spreadFire(level, worldPosition, filler.fire(), true);
        }
        if (filler.waste() > 0) {
            Contamination.spoil(level, worldPosition, filler.waste());
        }
        double speed = filler.clouds() / CLOUDS_PER_SPEED;
        for (int i = 0; i < filler.clouds(); i++) {
            PoisonCloudEntity.release(level, center, new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(speed), PoisonCloudEntity.Kind.CHLORINE);
        }
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return accepts(slot, stack) && getItem(slot).isEmpty();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new MultiPurposeBombMenu(containerId, inventory, this);
    }
}
