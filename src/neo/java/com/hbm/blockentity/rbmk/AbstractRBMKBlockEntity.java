package com.hbm.blockentity.rbmk;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.block.rbmk.RBMKLid;
import com.hbm.config.RBMKConfig;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmRBMKBlocks;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.world.Visitors;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Heat handling and meltdown shared by all reactor columns, ported from the 1.12.2 TileEntityRBMKBase. */
public abstract class AbstractRBMKBlockEntity extends BlockEntity {
    public static final double AMBIENT_HEAT = 20.0D;
    protected static final int TOP = RBMKColumnBlock.HEIGHT - 1;

    protected double heat = AMBIENT_HEAT;

    protected AbstractRBMKBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void serverTick() {
        moveHeat();
        heat = Math.max(heat - RBMKConfig.passiveCooling(), AMBIENT_HEAT);
        setChanged();
    }

    public final double getHeat() {
        return heat;
    }

    public final void setHeat(double heat) {
        this.heat = Math.max(heat, AMBIENT_HEAT);
        setChanged();
    }

    public double maxHeat() {
        return 1500.0D;
    }

    public final RBMKColumnType columnType() {
        return getBlockState().getBlock() instanceof RBMKColumnBlock column ? column.columnType() : RBMKColumnType.BLANK;
    }

    public final boolean hasLid() {
        return !(getBlockState().getBlock() instanceof RBMKColumnBlock column) || column.hasLid(getBlockState());
    }

    /** Whether fast neutrons passing through leave as slow ones. */
    public boolean isModerated() {
        return getBlockState().getBlock() instanceof RBMKColumnBlock column && column.isModerated();
    }

    /** How much of the flux passing through gets out again, from 0 to 1. */
    public double fluxPermeability() {
        return 1.0D;
    }

    /** Values shown by the console in addition to the heat. */
    public void writeConsoleData(CompoundTag tag) {
    }

    @Nullable
    protected final AbstractRBMKBlockEntity columnAt(BlockPos pos) {
        return level != null && level.isLoaded(pos) && level.getBlockEntity(pos) instanceof AbstractRBMKBlockEntity rbmk ? rbmk : null;
    }

    private void moveHeat() {
        List<AbstractRBMKBlockEntity> members = new ArrayList<>(5);
        members.add(this);
        double total = heat;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            AbstractRBMKBlockEntity neighbour = columnAt(worldPosition.relative(direction));
            if (neighbour != null) {
                members.add(neighbour);
                total += neighbour.heat;
            }
        }
        if (members.size() == 1) {
            return;
        }

        double target = total / members.size();
        double flow = RBMKConfig.columnHeatFlow();
        for (AbstractRBMKBlockEntity member : members) {
            member.heat += (target - member.heat) * flow;
        }
    }

    /** Fluids leave through the top, and around a fluid loader placed up to two blocks below the column. */
    protected final void exportFluid(HbmFluidTank tank, IFluidHandler own) {
        push(tank, own, worldPosition.above(RBMKColumnBlock.HEIGHT), Direction.DOWN);
        for (int depth = 1; depth <= 2; depth++) {
            BlockPos loader = worldPosition.below(depth);
            if (level == null || !level.getBlockState(loader).is(HbmRBMKBlocks.RBMK_LOADER.get())) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                if (direction != Direction.UP || depth == 2) {
                    push(tank, own, loader.relative(direction), direction.getOpposite());
                }
            }
        }
    }

    private void push(HbmFluidTank tank, IFluidHandler own, BlockPos pos, Direction side) {
        if (level == null || tank.isEmpty() || !level.isLoaded(pos)) {
            return;
        }
        IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side);
        if (target != null && target != own) {
            tank.drain(target.fill(tank.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** Destroys every connected column. Columns further inside are flattened more. */
    public final void meltdown() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        List<AbstractRBMKBlockEntity> columns = connectedColumns();
        int minX = worldPosition.getX();
        int maxX = minX;
        int minZ = worldPosition.getZ();
        int maxZ = minZ;
        for (AbstractRBMKBlockEntity column : columns) {
            minX = Math.min(minX, column.worldPosition.getX());
            maxX = Math.max(maxX, column.worldPosition.getX());
            minZ = Math.min(minZ, column.worldPosition.getZ());
            maxZ = Math.max(maxZ, column.worldPosition.getZ());
        }

        Visitors.markWitnesses(serverLevel, worldPosition);
        boolean digamma = false;
        List<BlockPos> corium = new ArrayList<>();
        for (AbstractRBMKBlockEntity column : columns) {
            if (column instanceof RBMKFuelRodBlockEntity rod && rod.hasFuel()) {
                digamma |= rod.holdsDigammaFuel();
                corium.add(rod.worldPosition);
            }
        }

        int west = minX;
        int east = maxX;
        int north = minZ;
        int south = maxZ;
        RBMKColumnBlock.withoutLidDrops(() -> {
            for (AbstractRBMKBlockEntity column : columns) {
                BlockPos pos = column.worldPosition;
                int edgeDistance = Math.min(
                    Math.min(pos.getX() - west, east - pos.getX()),
                    Math.min(pos.getZ() - north, south - pos.getZ())
                );
                column.onMelt(serverLevel, edgeDistance + 1);
            }
        });

        Block irradiated = digamma ? HbmRBMKBlocks.PRIBRIS_DIGAMMA.get() : HbmRBMKBlocks.PRIBRIS_RADIATING.get();
        for (BlockPos center : corium) {
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
                BlockState state = serverLevel.getBlockState(pos);
                boolean debris = state.is(HbmRBMKBlocks.PRIBRIS.get()) || state.is(HbmRBMKBlocks.PRIBRIS_BURNING.get());
                if (debris && serverLevel.random.nextInt(3) == 0) {
                    serverLevel.setBlockAndUpdate(pos.immutable(), irradiated.defaultBlockState());
                }
            }
        }

        double centerX = (minX + maxX) / 2.0D + 0.5D;
        double centerZ = (minZ + maxZ) / 2.0D + 0.5D;
        double top = worldPosition.getY() + RBMKColumnBlock.HEIGHT;
        double spread = Math.max(maxX - minX, maxZ - minZ) / 2.0D + 1.0D;
        serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, centerX, top, centerZ, 8, spread, 1.0D, spread, 0.0D);
        serverLevel.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, centerX, top, centerZ, 150, spread, 3.0D, spread, 0.05D);
        serverLevel.playSound(null, centerX, top, centerZ, HbmSoundEvents.BLOCK_RBMK_EXPLOSION, SoundSource.BLOCKS, 50.0F, 1.0F);
    }

    private List<AbstractRBMKBlockEntity> connectedColumns() {
        List<AbstractRBMKBlockEntity> columns = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(worldPosition);
        seen.add(worldPosition);
        while (!queue.isEmpty()) {
            BlockPos pos = queue.remove();
            AbstractRBMKBlockEntity column = columnAt(pos);
            if (column == null) {
                continue;
            }
            columns.add(column);
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = pos.relative(direction);
                if (seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return columns;
    }

    /** @param reduce how many blocks the column loses, counted from the top */
    protected void onMelt(ServerLevel level, int reduce) {
        meltToDebris(level, reduce);
        launchLid(level);
    }

    protected final void launchLid(ServerLevel level) {
        if (getBlockState().getValue(RBMKColumnBlock.LID) == RBMKLid.CONCRETE) {
            launchDebris(level, RBMKColumnBlock.lidItem(RBMKLid.CONCRETE), true);
        }
    }

    protected final void meltToDebris(ServerLevel level, int reduce) {
        reduce = rollReduction(level.random, reduce);
        int height = TOP + 1 - reduce;
        for (int part = TOP; part >= 0; part--) {
            Block block = Blocks.AIR;
            if (part <= height) {
                block = reduce > 1 && part == height ? HbmRBMKBlocks.PRIBRIS_BURNING.get() : HbmRBMKBlocks.PRIBRIS.get();
            }
            level.setBlockAndUpdate(worldPosition.above(part), block.defaultBlockState());
        }
    }

    protected final void meltToCorium(ServerLevel level, int reduce) {
        reduce = rollReduction(level.random, reduce);
        BlockState corium = HbmFluids.CORIUM_FLUID.block().get().defaultBlockState();
        for (int part = TOP; part >= 0; part--) {
            level.setBlockAndUpdate(worldPosition.above(part), part <= TOP + 1 - reduce ? corium : Blocks.AIR.defaultBlockState());
        }
    }

    private static int rollReduction(RandomSource random, int reduce) {
        reduce = Mth.clamp(reduce, 1, TOP);
        return random.nextInt(3) == 0 ? reduce + 1 : reduce;
    }

    protected final void launchDebris(ServerLevel level, ItemLike item, int count) {
        for (int i = 0; i < count; i++) {
            launchDebris(level, new ItemStack(item), false);
        }
    }

    private void launchDebris(ServerLevel level, ItemStack stack, boolean lid) {
        RandomSource random = level.random;
        double spread = lid ? 0.125D : 0.25D;
        ItemEntity debris = new ItemEntity(
            level,
            worldPosition.getX() + 0.5D,
            worldPosition.getY() + RBMKColumnBlock.HEIGHT + 0.5D,
            worldPosition.getZ() + 0.5D,
            stack,
            random.nextGaussian() * spread,
            (lid ? 1.0D : 0.5D) + random.nextDouble() * 1.5D,
            random.nextGaussian() * spread
        );
        debris.setPickUpDelay(40);
        level.addFreshEntity(debris);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        heat = tag.contains("heat") ? tag.getDouble("heat") : AMBIENT_HEAT;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("heat", heat);
    }
}
