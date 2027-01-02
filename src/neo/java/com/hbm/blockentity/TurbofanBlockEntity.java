package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.client.sound.MachineLoopSound;
import com.hbm.machine.MachinePort;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.TurbofanMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.api.energy.HbmEnergyHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;
import java.util.Map;

/** A jet engine that burns aviation fuel. It draws in whatever is in front of it and blows away whatever is behind it. */
public final class TurbofanBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_DRAIN = 1;
    public static final int SLOT_DRAINED = 2;
    public static final int SLOT_UPGRADE = 3;
    public static final int SLOT_COUNT = 4;
    public static final int CAPACITY = 64_000;
    public static final Map<HbmDataMaps.FuelGrade, Double> EFFICIENCY = Map.of(HbmDataMaps.FuelGrade.AERO, 1.0D);

    private static final int MAX_POWER = 1_000_000;
    private static final int MAX_AFTERBURNER = 3;
    private static final double INTAKE_START = 3.5D;
    private static final double INTAKE_END = 12.5D;
    private static final double BLADES_END = 3.75D;
    private static final double EXHAUST_END = 19.5D;
    private static final double INTAKE_PULL = 0.3D;
    private static final double EXHAUST_PUSH = 0.5D;
    private static final int SPIN_PER_STAGE = 50;
    private static final List<MachinePort> PORTS = List.of(
        new MachinePort(0, 0, -2, Direction.NORTH),
        new MachinePort(-1, 0, -2, Direction.NORTH),
        new MachinePort(0, 0, 2, Direction.SOUTH),
        new MachinePort(-1, 0, 2, Direction.SOUTH)
    );

    private final HbmFluidTank tank = new HbmFluidTank(CAPACITY, TurbofanBlockEntity::isFuel).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(tank);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(tanks, List.of());
    private int afterburner;

    /** How fast the blades turn and how far they have come; only clients know. */
    private int momentum;
    private float spin;
    private float previousSpin;

    public TurbofanBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_TURBOFAN.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        energyStorage.setTransferRates(0, Integer.MAX_VALUE);
    }

    public static boolean isFuel(FluidStack fluid) {
        HbmDataMaps.CombustionFuel fuel = HbmDataMaps.combustionFuel(fluid);
        return fuel != null && EFFICIENCY.containsKey(fuel.grade());
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    protected int option() {
        return afterburner;
    }

    public int getAfterburner() {
        return afterburner;
    }

    /** In degrees. */
    public float getSpin(float partialTick) {
        return previousSpin + (spin - previousSpin) * partialTick;
    }

    private Direction facing() {
        return getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
    }

    /** Where the air comes in. */
    private Direction intake() {
        return facing().getClockWise();
    }

    @Override
    public void serverTick() {
        int installed = MachineUpgrades.AFTERBURN.level(List.of(items.get(SLOT_UPGRADE)), MAX_AFTERBURNER);
        if (installed != afterburner) {
            afterburner = installed;
            syncToClients();
        }
        if (emptyContainerSlot(SLOT_DRAIN, SLOT_DRAINED, tank)) {
            setChanged();
        }
        int burned = Math.min(1 + afterburner, tank.getFluidAmount());
        HbmDataMaps.CombustionFuel fuel = HbmDataMaps.combustionFuel(tank.getFluid());
        boolean running = burned > 0 && fuel != null;
        if (running) {
            tank.drain(burned, IFluidHandler.FluidAction.EXECUTE);
            double power = (double) (fuel.energy() / 1_000) * burned * (1.0D + afterburner / 3.0D);
            energyStorage.setEnergyStored((int) Math.min(energyStorage.getEnergyStored() + power, MAX_POWER));
            moveAir((ServerLevel) level);
        }
        setActive(running);
        HbmEnergyHelper.dischargeStorageToItem(energyStorage, items.get(SLOT_BATTERY), Integer.MAX_VALUE);
        MachinePort.pushEnergy(level, worldPosition, facing(), PORTS, energyStorage);
    }

    /** The space in front of the intake, or behind the engine if the distances are negative. */
    private AABB airflow(double from, double to) {
        Direction intake = intake();
        Vec3 center = worldPosition.getBottomCenter();
        return new AABB(center.relative(intake, from), center.relative(intake, to))
            .inflate(Math.abs(intake.getStepZ()) * 1.5D, 0.0D, Math.abs(intake.getStepX()) * 1.5D).expandTowards(0.0D, 3.0D, 0.0D);
    }

    private Vec3 push(double strength) {
        return Vec3.atLowerCornerOf(intake().getNormal()).scale(-strength * (afterburner + 1));
    }

    private void moveAir(ServerLevel level) {
        for (Entity entity : level.getEntitiesOfClass(Entity.class, airflow(INTAKE_START, INTAKE_END), TurbofanBlockEntity::canBeMoved)) {
            entity.push(push(INTAKE_PULL));
        }
        for (Entity entity : level.getEntitiesOfClass(Entity.class, airflow(INTAKE_START, BLADES_END), TurbofanBlockEntity::canBeMoved)) {
            shred(level, entity);
        }
        for (Entity entity : level.getEntitiesOfClass(Entity.class, airflow(-INTAKE_START, -EXHAUST_END), TurbofanBlockEntity::canBeMoved)) {
            if (afterburner > 0) {
                entity.igniteForSeconds(5.0F);
                entity.hurt(level.damageSources().inFire(), 3.0F * afterburner);
            }
            entity.push(push(EXHAUST_PUSH));
        }
    }

    private static boolean canBeMoved(Entity entity) {
        return !entity.isSpectator() && !(entity instanceof Player player && player.isCreative() && player.getAbilities().flying);
    }

    private static void shred(ServerLevel level, Entity entity) {
        boolean wasAlive = entity.isAlive();
        entity.hurt(level.damageSources().source(HbmDamageTypes.BLENDER), 1_000.0F);
        if (wasAlive && !entity.isAlive() && entity instanceof LivingEntity) {
            level.sendParticles(
                new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BEEF)), entity.getX(), entity.getY(0.5D), entity.getZ(), 40,
                entity.getBbWidth() * 0.5D, entity.getBbHeight() * 0.25D, entity.getBbWidth() * 0.5D, 0.15D
            );
            level.playSound(
                null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE,
                2.0F, 0.95F + level.random.nextFloat() * 0.2F
            );
        }
    }

    @Override
    public void clientTick() {
        previousSpin = spin;
        int target = isActive() ? SPIN_PER_STAGE * (afterburner + 1) : 0;
        momentum += Integer.signum(target - momentum);
        spin += momentum * 0.5F;
        if (spin >= 360.0F) {
            spin -= 360.0F;
            previousSpin -= 360.0F;
        }
        MachineLoopSound.update(this, HbmSoundEvents.BLOCK_TURBOFAN_OPERATE, momentum / 25.0F, momentum / 150.0F + 0.75F, momentum > 0);
        if (!isActive()) {
            return;
        }
        // Every client moves its own player.
        for (Player player : level.players()) {
            if (player.isLocalPlayer() && canBeMoved(player)) {
                if (player.getBoundingBox().intersects(airflow(INTAKE_START, INTAKE_END))) {
                    player.push(push(INTAKE_PULL));
                }
                if (player.getBoundingBox().intersects(airflow(-INTAKE_START, -EXHAUST_END))) {
                    player.push(push(EXHAUST_PUSH));
                }
            }
        }
        Direction exhaust = intake().getOpposite();
        Vec3 nozzle = worldPosition.getBottomCenter().relative(exhaust, 3.0D).add(0.0D, 1.5D, 0.0D);
        for (int i = 0; i < afterburner * 2; i++) {
            if (level.random.nextBoolean()) {
                double speed = 0.5D + level.random.nextDouble() * 0.75D;
                double deviation = level.random.nextGaussian() * 0.05D;
                level.addParticle(
                    i % 2 == 0 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, nozzle.x, nozzle.y, nozzle.z,
                    exhaust.getStepX() * speed + deviation, 0.0D, exhaust.getStepZ() * speed + deviation
                );
            }
        }
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot != SLOT_DRAINED;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_DRAINED;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.getMaxStoredEnergy(stack) > 0;
            case SLOT_DRAIN -> FluidUtil.getFluidContained(stack).filter(TurbofanBlockEntity::isFuel).isPresent();
            case SLOT_UPGRADE -> MachineUpgrades.AFTERBURN.matches(stack);
            default -> false;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineTurbofan");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new TurbofanMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("afterburner", afterburner);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("tank", tank.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        afterburner = tag.getInt("afterburner");
        tank.load(registries, tag.getCompound("tank"));
    }
}
