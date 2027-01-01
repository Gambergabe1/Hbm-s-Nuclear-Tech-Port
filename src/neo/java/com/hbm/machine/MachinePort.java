package com.hbm.machine;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.block.AbstractMultiblockMachineBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Where pipes and cables meet a machine.
 *
 * @param offset the block next to the machine, relative to its origin while it faces north
 * @param outward the way from the machine to that block
 */
public record MachinePort(Vec3i offset, Direction outward) {
    /** The six neighbours of a machine that is one block large. */
    public static final List<MachinePort> ALL_SIDES = Arrays.stream(Direction.values()).map(side -> new MachinePort(side.getNormal(), side)).toList();

    public MachinePort(int x, int y, int z, Direction outward) {
        this(new Vec3i(x, y, z), outward);
    }

    public BlockPos pos(BlockPos origin, Direction facing) {
        return origin.offset(AbstractMultiblockMachineBlock.rotate(offset, facing));
    }

    /** The side of the neighbour that touches the machine. */
    public Direction neighbourSide(Direction facing) {
        if (outward.getAxis().isVertical()) {
            return outward.getOpposite();
        }
        Rotation rotation = switch (facing) {
            case EAST -> Rotation.CLOCKWISE_90;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
        return rotation.rotate(outward).getOpposite();
    }

    /** Hands power out to whatever is connected to the ports. */
    public static void pushEnergy(Level level, BlockPos origin, Direction facing, List<MachinePort> ports, IEnergyStorage energy) {
        List<HbmEnergyHelper.EnergyTransferEndpoint> endpoints = new ArrayList<>();
        for (MachinePort port : ports) {
            BlockPos pos = port.pos(origin, facing);
            IEnergyStorage target = level.isLoaded(pos) ? level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, port.neighbourSide(facing)) : null;
            if (target != null && target.canReceive()) {
                endpoints.add(HbmEnergyHelper.createTransferEndpoint(target, level.getBlockEntity(pos), pos.asLong()));
            }
        }
        if (!endpoints.isEmpty() && energy.getEnergyStored() > 0) {
            energy.extractEnergy(HbmEnergyHelper.fairReceive(endpoints, energy.getEnergyStored(), false), false);
        }
    }

    /** Pumps the tank into whatever is connected to the ports. */
    public static void pushFluid(Level level, BlockPos origin, Direction facing, List<MachinePort> ports, HbmFluidTank tank) {
        for (MachinePort port : ports) {
            if (tank.isEmpty()) {
                return;
            }
            BlockPos pos = port.pos(origin, facing);
            IFluidHandler target = level.isLoaded(pos) ? level.getCapability(Capabilities.FluidHandler.BLOCK, pos, port.neighbourSide(facing)) : null;
            if (target != null) {
                FluidUtil.tryFluidTransfer(target, tank, tank.getFluidAmount(), true);
            }
        }
    }
}
