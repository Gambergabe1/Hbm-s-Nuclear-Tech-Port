package com.hbm.machine;

import com.hbm.blockentity.FluidTankBlockEntity;
import com.hbm.menu.FluidTankMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.core.Direction;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;
import java.util.function.Supplier;

/** The tanks that are larger than one block. */
public enum LargeTankKind {
    FLUIDTANK(
        256_000, 5.0F, "container.fluidtank", HbmBlocks.MACHINE_FLUIDTANK, () -> HbmBlockEntityTypes.MACHINE_FLUIDTANK.get(), () -> HbmMenuTypes.MACHINE_FLUIDTANK.get(),
        new MachinePort(1, 0, -2, Direction.NORTH),
        new MachinePort(-1, 0, -2, Direction.NORTH),
        new MachinePort(1, 0, 2, Direction.SOUTH),
        new MachinePort(-1, 0, 2, Direction.SOUTH)
    ),
    BAT9000(
        2_048_000, 10.0F, "container.bat9000", HbmBlocks.MACHINE_BAT9000, () -> HbmBlockEntityTypes.MACHINE_BAT9000.get(), () -> HbmMenuTypes.MACHINE_BAT9000.get(),
        new MachinePort(1, 0, -3, Direction.NORTH),
        new MachinePort(-1, 0, -3, Direction.NORTH),
        new MachinePort(1, 0, 3, Direction.SOUTH),
        new MachinePort(-1, 0, 3, Direction.SOUTH),
        new MachinePort(-3, 0, 1, Direction.WEST),
        new MachinePort(-3, 0, -1, Direction.WEST),
        new MachinePort(3, 0, 1, Direction.EAST),
        new MachinePort(3, 0, -1, Direction.EAST)
    ),
    /** Holds antimatter as well. */
    ORBUS(
        512_000, 0.0F, "container.orbus", HbmBlocks.MACHINE_ORBUS, () -> HbmBlockEntityTypes.MACHINE_ORBUS.get(), () -> HbmMenuTypes.MACHINE_ORBUS.get(),
        new MachinePort(0, -1, 0, Direction.DOWN),
        new MachinePort(1, -1, 0, Direction.DOWN),
        new MachinePort(0, -1, 1, Direction.DOWN),
        new MachinePort(1, -1, 1, Direction.DOWN),
        new MachinePort(0, 5, 0, Direction.UP),
        new MachinePort(1, 5, 0, Direction.UP),
        new MachinePort(0, 5, 1, Direction.UP),
        new MachinePort(1, 5, 1, Direction.UP)
    );

    private final int capacity;
    private final float explosionPower;
    private final String title;
    private final Supplier<? extends Block> block;
    private final Supplier<BlockEntityType<FluidTankBlockEntity>> blockEntityType;
    private final Supplier<MenuType<FluidTankMenu>> menuType;
    private final List<MachinePort> ports;

    LargeTankKind(
        int capacity, float explosionPower, String title, Supplier<? extends Block> block, Supplier<BlockEntityType<FluidTankBlockEntity>> blockEntityType,
        Supplier<MenuType<FluidTankMenu>> menuType, MachinePort... ports
    ) {
        this.capacity = capacity;
        this.explosionPower = explosionPower;
        this.title = title;
        this.block = block;
        this.blockEntityType = blockEntityType;
        this.menuType = menuType;
        this.ports = List.of(ports);
    }

    public int capacity() {
        return capacity;
    }

    /** How strong the explosion is if antimatter gets in, or 0 if the tank can hold it. */
    public float explosionPower() {
        return explosionPower;
    }

    /** The key of its name in the menu. */
    public String title() {
        return title;
    }

    public Supplier<? extends Block> block() {
        return block;
    }

    public BlockEntityType<FluidTankBlockEntity> blockEntityType() {
        return blockEntityType.get();
    }

    public MenuType<FluidTankMenu> menuType() {
        return menuType.get();
    }

    public List<MachinePort> ports() {
        return ports;
    }
}
