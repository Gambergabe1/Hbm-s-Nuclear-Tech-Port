package com.hbm.blockentity.darkfusion;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.block.DarkFusionComponentBlock;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** A machine that points at a dark fusion core or its beam. */
public abstract class AbstractCoreComponentBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int MAX_WATTS = 100;
    /** How far injectors and stabilizers reach. */
    protected static final int CORE_RANGE = 15;
    private static final int COOLANT_PER_TICK = 20;

    /** How many blocks the beam goes, zero if there is none. */
    private int beam;

    protected AbstractCoreComponentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, int slotCount, int maxPower) {
        super(type, pos, blockState, slotCount, maxPower);
    }

    protected final Direction facing() {
        return getBlockState().getValue(DarkFusionComponentBlock.FACING);
    }

    public final int getBeam() {
        return beam;
    }

    protected final void setBeam(int length) {
        if (beam != length) {
            beam = length;
            syncToClients();
        }
    }

    /** Without coolant the machine melts. */
    protected final boolean coolDown(HbmFluidTank coolant) {
        if (coolant.getFluidAmount() < COOLANT_PER_TICK) {
            level.setBlockAndUpdate(worldPosition, Blocks.LAVA.defaultBlockState());
            return false;
        }
        coolant.drain(COOLANT_PER_TICK, IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    @Override
    protected boolean canInsert(int slot) {
        return true;
    }

    @Override
    protected boolean canExtract(int slot) {
        return false;
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("beam", beam);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        beam = tag.getInt("beam");
    }
}
