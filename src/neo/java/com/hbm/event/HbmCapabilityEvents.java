package com.hbm.event;

import com.hbm.blockentity.BlastFurnaceBlockEntity;
import com.hbm.registry.HbmBlocks;
import com.hbm.blockentity.AbstractJobMachineBlockEntity;
import com.hbm.block.AbstractJobMachineBlock;
import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.blockentity.rbmk.RBMKBoilerBlockEntity;
import com.hbm.blockentity.rbmk.RBMKFuelRodBlockEntity;
import com.hbm.item.BatteryItem;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmRBMKBlocks;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public final class HbmCapabilityEvents {
    private HbmCapabilityEvents() {
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
            Capabilities.EnergyStorage.ITEM,
            (stack, context) -> stack.getItem() instanceof BatteryItem batteryItem ? batteryItem.createEnergyStorage(stack) : null,
            HbmItems.BATTERY_GENERIC.get(),
            HbmItems.BATTERY_RED_CELL.get(),
            HbmItems.BATTERY_RED_CELL_6.get(),
            HbmItems.BATTERY_RED_CELL_24.get(),
            HbmItems.BATTERY_ADVANCED.get(),
            HbmItems.BATTERY_ADVANCED_CELL.get(),
            HbmItems.BATTERY_ADVANCED_CELL_4.get(),
            HbmItems.BATTERY_ADVANCED_CELL_12.get(),
            HbmItems.BATTERY_LITHIUM.get(),
            HbmItems.BATTERY_LITHIUM_CELL.get(),
            HbmItems.BATTERY_LITHIUM_CELL_3.get(),
            HbmItems.BATTERY_LITHIUM_CELL_6.get()
        );
        event.registerBlockEntity(
            Capabilities.EnergyStorage.BLOCK,
            HbmBlockEntityTypes.MACHINE_EPRESS.get(),
            (blockEntity, context) -> blockEntity.getEnergyStorage()
        );
        event.registerBlockEntity(
            Capabilities.EnergyStorage.BLOCK,
            HbmBlockEntityTypes.MACHINE_ELECTRIC_FURNACE.get(),
            (blockEntity, context) -> blockEntity.getEnergyStorage()
        );
        event.registerBlockEntity(
            Capabilities.EnergyStorage.BLOCK,
            HbmBlockEntityTypes.MACHINE_TRANSFORMER.get(),
            (blockEntity, context) -> blockEntity.getEnergyCapability()
        );
        event.registerBlockEntity(
            Capabilities.EnergyStorage.BLOCK,
            HbmBlockEntityTypes.MACHINE_BATTERY.get(),
            (blockEntity, context) -> blockEntity.getEnergyCapability()
        );
        event.registerBlockEntity(
            Capabilities.EnergyStorage.BLOCK,
            HbmBlockEntityTypes.ENERGY_TRANSPORT.get(),
            (blockEntity, context) -> blockEntity.getEnergyCapability(context)
        );
        event.registerBlockEntity(
            Capabilities.EnergyStorage.BLOCK,
            HbmBlockEntityTypes.MACHINE_SHREDDER.get(),
            (blockEntity, context) -> blockEntity.getEnergyStorage()
        );
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            HbmBlockEntityTypes.BARREL.get(),
            (blockEntity, context) -> blockEntity
        );
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            HbmBlockEntityTypes.FLUID_DUCT.get(),
            (blockEntity, context) -> blockEntity.getFluidCapability(context)
        );
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            HbmBlockEntityTypes.MACHINE_DIFURNACE.get(),
            (blockEntity, context) -> blockEntity.getItemHandler()
        );
        event.registerBlock(
            Capabilities.ItemHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                level.getBlockEntity(pos.below()) instanceof BlastFurnaceBlockEntity furnace ? furnace.getItemHandler() : null,
            HbmBlocks.MACHINE_DIFURNACE_EXT.get()
        );
        registerLargeMachine(event, HbmBlocks.MACHINE_ASSEMBLER.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_CHEMPLANT.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_CENTRIFUGE.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_GASCENT.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_SOLDERING_STATION.get());
        // Columns are four blocks tall but only the lowest has a block entity, so these are bound to the blocks.
        event.registerBlock(
            Capabilities.FluidHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                RBMKColumnBlock.column(level, state, pos) instanceof RBMKBoilerBlockEntity boiler ? boiler.getFluidHandler() : null,
            HbmRBMKBlocks.RBMK_BOILER.get()
        );
        event.registerBlock(
            Capabilities.ItemHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                RBMKColumnBlock.column(level, state, pos) instanceof RBMKFuelRodBlockEntity rod ? new InvWrapper(rod) {
                    @Override
                    public ItemStack extractItem(int slot, int amount, boolean simulate) {
                        return rod.canExtract() ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
                    }
                } : null,
            HbmRBMKBlocks.RBMK_ROD.get(),
            HbmRBMKBlocks.RBMK_ROD_MOD.get()
        );
    }

    /** Hoppers reach a large machine from any of its blocks, cables and pipes from its ports. */
    private static void registerLargeMachine(RegisterCapabilitiesEvent event, AbstractJobMachineBlock machine) {
        event.registerBlock(
            Capabilities.EnergyStorage.BLOCK,
            (level, pos, state, blockEntity, side) ->
                machine.isPort(state) && machine.machineAt(level, state, pos) instanceof AbstractJobMachineBlockEntity found ? found.getEnergyStorage() : null,
            machine
        );
        event.registerBlock(
            Capabilities.FluidHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                machine.isPort(state) && machine.machineAt(level, state, pos) instanceof AbstractJobMachineBlockEntity found ? found.getFluidHandler() : null,
            machine
        );
        event.registerBlock(
            Capabilities.ItemHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                machine.machineAt(level, state, pos) instanceof AbstractJobMachineBlockEntity found ? found.getItemHandler() : null,
            machine
        );
    }
}
