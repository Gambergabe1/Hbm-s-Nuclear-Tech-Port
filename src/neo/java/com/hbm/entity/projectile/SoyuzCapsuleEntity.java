package com.hbm.entity.projectile;

import com.hbm.blockentity.SoyuzCapsuleBlockEntity;
import com.hbm.missile.MissileTarget;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Floats down on a parachute with the cargo of a Soyuz. */
public final class SoyuzCapsuleEntity extends Entity {
    public static final int PAYLOAD_SIZE = 18;
    private static final double GRAVITY = 0.02D;
    private static final double MAX_SPEED = 0.2D;
    private static final int KEEP_LOADED_INTERVAL = 10;

    private ItemStack rocket = ItemStack.EMPTY;
    private NonNullList<ItemStack> payload = NonNullList.withSize(PAYLOAD_SIZE, ItemStack.EMPTY);

    public SoyuzCapsuleEntity(EntityType<? extends SoyuzCapsuleEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    static void drop(ServerLevel level, MissileTarget target, ItemStack rocket, NonNullList<ItemStack> payload) {
        SoyuzCapsuleEntity capsule = new SoyuzCapsuleEntity(HbmEntityTypes.SOYUZ_CAPSULE.get(), level);
        capsule.setPos(target.x() + 0.5D, SoyuzEntity.ORBIT, target.z() + 0.5D);
        capsule.rocket = rocket;
        capsule.payload = payload;
        MissileEntity.keepLoaded(level, capsule.position());
        level.addFreshEntity(capsule);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        baseTick();
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        double speed = Math.max(-MAX_SPEED, getDeltaMovement().y - GRAVITY);
        setDeltaMovement(0.0D, speed, 0.0D);
        setPos(getX(), getY() + speed, getZ());
        if (tickCount % KEEP_LOADED_INTERVAL == 1) {
            MissileEntity.keepLoaded(level, position());
        }
        BlockPos pos = blockPosition();
        if (pos.getY() < level.getMinBuildHeight() || !level.getBlockState(pos).isAir()) {
            discard();
            settle(level, pos);
        }
    }

    /** It stands on whatever it has hit. */
    private void settle(ServerLevel level, BlockPos hit) {
        BlockPos.MutableBlockPos pos = hit.mutable().setY(Math.max(hit.getY(), level.getMinBuildHeight() - 1) + 1);
        while (!level.getBlockState(pos).canBeReplaced() && pos.getY() < level.getMaxBuildHeight() - 1) {
            pos.move(0, 1, 0);
        }
        level.setBlock(pos, HbmBlocks.SOYUZ_CAPSULE.get().defaultBlockState(), Block.UPDATE_ALL);
        if (level.getBlockEntity(pos) instanceof SoyuzCapsuleBlockEntity capsule) {
            for (int slot = 0; slot < PAYLOAD_SIZE; slot++) {
                capsule.setItem(slot, payload.get(slot));
            }
            capsule.setItem(SoyuzCapsuleBlockEntity.SLOT_ROCKET, rocket);
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 700.0D * 700.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        rocket = ItemStack.parseOptional(registryAccess(), tag.getCompound("rocket"));
        payload = NonNullList.withSize(PAYLOAD_SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, payload, registryAccess());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("rocket", rocket.saveOptional(registryAccess()));
        ContainerHelper.saveAllItems(tag, payload, registryAccess());
    }
}
