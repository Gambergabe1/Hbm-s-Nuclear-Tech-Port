package com.hbm.entity.projectile;

import com.hbm.blockentity.SatelliteDockBlockEntity;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.satellite.Satellite;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Lands on a cargo pad, gets unloaded and returns to its satellite. */
public final class CargoRocketEntity extends Entity {
    private static final EntityDataAccessor<ItemStack> SATELLITE = SynchedEntityData.defineId(CargoRocketEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Byte> STAGE = SynchedEntityData.defineId(CargoRocketEntity.class, EntityDataSerializers.BYTE);
    private static final double HEIGHT = 300.0D;
    private static final double LANDING_SPEED = 0.75D;
    private static final double TAKEOFF_SPEED = 1.0D;
    /** Of the middle of the pad. */
    private static final double PAD_HEIGHT = 0.75D;
    private static final int TIME_ON_PAD = 100;
    private static final int UNLOADING_TIME = 50;
    private static final int KEEP_LOADED_INTERVAL = 10;
    private static final float CRASH_STRENGTH = 10.0F;

    private static final byte LANDING = 0;
    private static final byte ON_PAD = 1;
    private static final byte LEAVING = 2;

    private BlockPos dock = BlockPos.ZERO;
    private int timeOnPad;

    public CargoRocketEntity(EntityType<? extends CargoRocketEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static void sendTo(ServerLevel level, BlockPos dock, ItemStack satellite) {
        CargoRocketEntity rocket = new CargoRocketEntity(HbmEntityTypes.CARGO_ROCKET.get(), level);
        rocket.setPos(Vec3.atBottomCenterOf(dock).with(Direction.Axis.Y, Math.max(HEIGHT, dock.getY() + HEIGHT / 2.0D)));
        rocket.entityData.set(SATELLITE, satellite);
        rocket.dock = dock;
        level.addFreshEntity(rocket);
    }

    /** The satellite that has sent it. */
    public ItemStack getSatellite() {
        return entityData.get(SATELLITE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SATELLITE, ItemStack.EMPTY);
        builder.define(STAGE, LANDING);
    }

    @Override
    public void tick() {
        baseTick();
        byte stage = entityData.get(STAGE);
        if (!(level() instanceof ServerLevel level)) {
            if (stage != ON_PAD) {
                for (int i = 0; i < 3; i++) {
                    level().addAlwaysVisibleParticle(ParticleTypes.FLAME, true, getX(), getY(), getZ(), random.nextGaussian() * 0.05D, -0.5D, random.nextGaussian() * 0.05D);
                }
                level().addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, getX(), getY(), getZ(), 0.0D, -0.1D, 0.0D);
            }
            return;
        }
        if (tickCount % KEEP_LOADED_INTERVAL == 1) {
            MissileEntity.keepLoaded(level, position());
        }
        switch (stage) {
            case LANDING -> land(level);
            case ON_PAD -> waitOnPad(level);
            default -> {
                setDeltaMovement(0.0D, TAKEOFF_SPEED, 0.0D);
                setPos(getX(), getY() + TAKEOFF_SPEED, getZ());
                if (getY() > Math.max(HEIGHT, dock.getY() + HEIGHT / 2.0D)) {
                    discard();
                }
            }
        }
    }

    private void land(ServerLevel level) {
        double pad = dock.getY() + PAD_HEIGHT;
        setDeltaMovement(0.0D, -LANDING_SPEED, 0.0D);
        Vec3 to = new Vec3(getX(), Math.max(pad, getY() - LANDING_SPEED), getZ());
        HitResult hit = level.clip(new ClipContext(position(), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        setPos(hit.getLocation());
        if (getY() <= pad + 1.0E-3D && level.getBlockEntity(dock) instanceof SatelliteDockBlockEntity) {
            entityData.set(STAGE, ON_PAD);
            setDeltaMovement(Vec3.ZERO);
            ExplosionLarge.spawnShock(level, getX(), getY(), getZ(), 24, 1.0D);
            Satellite satellite = Satellite.of(getSatellite());
            if (satellite != null) {
                satellite.cargo().flatMap(Satellite.Cargo::award).ifPresent(award -> award.give(level, position()));
            }
        } else if (hit.getType() != HitResult.Type.MISS || getY() <= pad) {
            discard();
            ExplosionLarge.explodeFire(level, getX(), getY(), getZ(), CRASH_STRENGTH, true, false, true);
        }
    }

    private void waitOnPad(ServerLevel level) {
        timeOnPad++;
        if (timeOnPad == UNLOADING_TIME && level.getBlockEntity(dock) instanceof SatelliteDockBlockEntity pad) {
            Satellite satellite = Satellite.of(getSatellite());
            if (satellite != null) {
                satellite.cargo().ifPresent(cargo -> {
                    LootTable table = level.getServer().reloadableRegistries().getLootTable(cargo.lootTable());
                    pad.store(table.getRandomItems(new LootParams.Builder(level).create(LootContextParamSets.EMPTY)));
                });
            }
        }
        if (timeOnPad >= TIME_ON_PAD) {
            entityData.set(STAGE, LEAVING);
            ExplosionLarge.spawnShock(level, getX(), getY(), getZ(), 24, 1.0D);
        }
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 512.0D * 512.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(SATELLITE, ItemStack.parseOptional(registryAccess(), tag.getCompound("satellite")));
        entityData.set(STAGE, tag.getByte("stage"));
        timeOnPad = tag.getInt("time_on_pad");
        dock = NbtUtils.readBlockPos(tag, "dock").orElse(blockPosition());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("satellite", getSatellite().saveOptional(registryAccess()));
        tag.putByte("stage", entityData.get(STAGE));
        tag.putInt("time_on_pad", timeOnPad);
        tag.put("dock", NbtUtils.writeBlockPos(dock));
    }
}
