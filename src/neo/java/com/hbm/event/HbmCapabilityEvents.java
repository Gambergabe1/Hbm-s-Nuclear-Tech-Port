package com.hbm.event;

import com.hbm.api.fluid.HbmFluidContainers;
import com.hbm.block.AbstractPoweredMachineBlock;
import com.hbm.block.AbstractTankMachineBlock;
import com.hbm.block.ColliderAccessBlock;
import com.hbm.block.SafeHatchBlock;
import com.hbm.block.heater.AbstractHeaterBlock;
import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.block.reactor.CoreHatchBlock;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.blockentity.AbstractTankMachineBlockEntity;
import com.hbm.blockentity.BlastFurnaceBlockEntity;
import com.hbm.blockentity.FactoryCoreBlockEntity;
import com.hbm.blockentity.PylonBlockEntity;
import com.hbm.blockentity.SatelliteDockBlockEntity;
import com.hbm.blockentity.collider.ColliderCoreBlockEntity;
import com.hbm.blockentity.foundry.CrucibleBlockEntity;
import com.hbm.blockentity.heater.AbstractHeaterBlockEntity;
import com.hbm.blockentity.rbmk.RBMKBoilerBlockEntity;
import com.hbm.blockentity.rbmk.RBMKFuelRodBlockEntity;
import com.hbm.blockentity.rbmk.RBMKOutgasserBlockEntity;
import com.hbm.blockentity.safe.SafeCoreBlockEntity;
import com.hbm.item.EnergyItem;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmRBMKBlocks;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

import java.util.List;

public final class HbmCapabilityEvents {
    private HbmCapabilityEvents() {
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        HbmFluidContainers.register(event);
        HbmItems.ITEMS.getEntries().stream().map(holder -> (Item) holder.get()).filter(EnergyItem.class::isInstance).forEach(item -> event.registerItem(
            Capabilities.EnergyStorage.ITEM, (stack, context) -> new EnergyItem.Storage((EnergyItem) item, stack), item));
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
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.LAUNCH_PAD.get(), (pad, side) -> pad.getEnergyStorage());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.LAUNCH_PAD.get(), (pad, side) -> pad.getItemHandler());
        registerLargeMachine(event, HbmBlocks.MACHINE_ASSEMBLER.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_CHEMPLANT.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_CENTRIFUGE.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_GASCENT.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_SOLDERING_STATION.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_ARC_WELDER.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_FRACKING_TOWER.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_MIXER.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_SOLIDIFIER.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_LIQUEFACTOR.get());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_RADAR.get(), (radar, side) -> radar.getEnergyStorage());
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, blockEntity, side) ->
            HbmBlocks.SAT_DOCK.get().machineAt(level, state, pos) instanceof SatelliteDockBlockEntity dock ? dock.getItemHandler() : null, HbmBlocks.SAT_DOCK.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.SOYUZ_CAPSULE.get(), (capsule, side) -> new InvWrapper(capsule));
        registerLargeMachine(event, HbmBlocks.SOYUZ_LAUNCHER.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_REACTOR_SMALL.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_CONTROLLER.get(), (control, side) -> control.getItemHandler());
        event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, blockEntity, side) -> {
            AbstractPoweredMachineBlockEntity core = HbmBlocks.REACTOR_HATCH.get().coreBehind(level, pos, state);
            return core == null ? null : core.getFluidHandler();
        }, HbmBlocks.REACTOR_HATCH.get());
        for (CoreHatchBlock hatch : List.of(HbmBlocks.REACTOR_HATCH.get(), HbmBlocks.FACTORY_TITANIUM_FURNACE.get(), HbmBlocks.FACTORY_ADVANCED_FURNACE.get())) {
            event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, blockEntity, side) -> {
                AbstractPoweredMachineBlockEntity core = hatch.coreBehind(level, pos, state);
                return core == null ? null : core.getItemHandler();
            }, hatch);
        }
        event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, blockEntity, side) -> {
            BlockEntity above = level.getBlockEntity(pos.above());
            BlockEntity core = above instanceof FactoryCoreBlockEntity ? above : level.getBlockEntity(pos.below());
            return core instanceof FactoryCoreBlockEntity factory ? factory.getEnergyStorage() : null;
        }, HbmBlocks.FACTORY_TITANIUM_CONDUCTOR.get(), HbmBlocks.FACTORY_ADVANCED_CONDUCTOR.get());
        registerLargeMachine(event, HbmBlocks.FURNACE_IRON.get());
        registerLargeMachine(event, HbmBlocks.FURNACE_STEEL.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_BAT9000.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_ORBUS.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_TURBOFAN.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_RADGEN.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_NUKE_FURNACE.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_ARC_FURNACE.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_MICROWAVE.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_ARC_FURNACE.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_MICROWAVE.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.TESLA.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        registerLargeMachine(event, HbmBlocks.MACHINE_COKER.get());
        registerLargeMachine(event, HbmBlocks.WATZ.get());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_TELEPORTER.get(), (teleporter, side) -> teleporter.getEnergyStorage());
        event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, blockEntity, side) ->
            blockEntity instanceof PylonBlockEntity pylon ? pylon.getEnergyCapability(side) : null, HbmBlocks.RED_PYLON.get());
        event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, blockEntity, side) ->
            side != null && HbmBlocks.SUBSTATION.get().isPort(state, side) && HbmBlocks.SUBSTATION.get().machineAt(level, state, pos) instanceof PylonBlockEntity substation
                ? substation.getEnergyCapability(pos, side) : null, HbmBlocks.SUBSTATION.get());
        registerTankMachine(event, HbmBlocks.MACHINE_SOLAR_BOILER.get());
        registerLargeMachine(event, HbmBlocks.COMPACT_LAUNCHER.get());
        registerLargeMachine(event, HbmBlocks.LAUNCH_TABLE.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_MISSILE_ASSEMBLY.get(), (station, side) -> station.getItemHandler());
        event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, blockEntity, side) -> {
            SafeCoreBlockEntity core = SafeHatchBlock.coreBehind(level, pos, state);
            return core == null ? null : core.getFluidHandler();
        }, HbmBlocks.FWATZ_HATCH.get());
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, blockEntity, side) -> {
            SafeCoreBlockEntity core = SafeHatchBlock.coreBehind(level, pos, state);
            return core == null ? null : core.getItemHandler();
        }, HbmBlocks.FWATZ_HATCH.get());
        event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, blockEntity, side) -> {
            SafeCoreBlockEntity core = SafeHatchBlock.coreBehind(level, pos, state);
            return core == null ? null : core.getPowerOutput();
        }, HbmBlocks.FWATZ_HATCH.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.HADRON_CORE.get(), (core, side) -> core.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.HADRON_POWER.get(), (plug, side) -> plug.getEnergyStorage());
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, blockEntity, side) -> {
            ColliderCoreBlockEntity core = ColliderAccessBlock.coreBehind(level, pos, state);
            return core == null ? null : core.getItemHandler();
        }, HbmBlocks.HADRON_ACCESS.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.DFC_CORE.get(), (core, side) -> core.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.DFC_EMITTER.get(), (emitter, side) -> emitter.getEnergyStorage());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HbmBlockEntityTypes.DFC_EMITTER.get(), (emitter, side) -> emitter.getFluidHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.DFC_RECEIVER.get(), (receiver, side) -> receiver.getEnergyStorage());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HbmBlockEntityTypes.DFC_RECEIVER.get(), (receiver, side) -> receiver.getFluidHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HbmBlockEntityTypes.DFC_INJECTOR.get(), (injector, side) -> injector.getFluidHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.DFC_STABILIZER.get(), (stabilizer, side) -> stabilizer.getPowerInput());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.DFC_STABILIZER.get(), (stabilizer, side) -> stabilizer.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.CRATE_TUNGSTEN.get(), (crate, side) -> new InvWrapper(crate));
        registerLargeMachine(event, HbmBlocks.FURNACE_COMBINATION.get());
        registerLargeMachine(event, HbmBlocks.ITER.get());
        registerLargeMachine(event, HbmBlocks.PLASMA_HEATER.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_HYDROTREATER.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_CATALYTIC_REFORMER.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_VACUUM_DISTILL.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_FLUIDTANK.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_LARGE_TURBINE.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_CRYSTALLIZER.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_WELL.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_PUMPJACK.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_REFINERY.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_FLARE.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_CYCLOTRON.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_REACTOR.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_SILEX.get());
        registerLargeMachine(event, HbmBlocks.MACHINE_FEL.get());
        for (var turret : List.of(HbmBlocks.TURRET_CHEKHOV, HbmBlocks.TURRET_FRIENDLY, HbmBlocks.TURRET_JEREMY, HbmBlocks.TURRET_TAUON, HbmBlocks.TURRET_RICHARD, HbmBlocks.TURRET_HOWARD, HbmBlocks.TURRET_MAXWELL, HbmBlocks.TURRET_FRITZ, HbmBlocks.TURRET_BRANDON)) {
            registerLargeMachine(event, turret.get());
        }
        for (var heater : List.of(HbmBlocks.HEATER_FIREBOX, HbmBlocks.HEATER_OVEN, HbmBlocks.HEATER_ELECTRIC, HbmBlocks.HEATER_OILBURNER, HbmBlocks.HEATER_HEATEX, HbmBlocks.HEATER_RT)) {
            registerHeater(event, heater.get());
        }
        event.registerBlock(
            Capabilities.ItemHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                HbmBlocks.MACHINE_CRUCIBLE.get().machineAt(level, state, pos) instanceof CrucibleBlockEntity crucible ? crucible.getItemHandler() : null,
            HbmBlocks.MACHINE_CRUCIBLE.get()
        );
        event.registerBlockEntity(
            Capabilities.ItemHandler.BLOCK,
            HbmBlockEntityTypes.FOUNDRY_MOLD.get(),
            (blockEntity, context) -> blockEntity.getItemHandler()
        );
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HbmBlockEntityTypes.MACHINE_CONDENSER.get(), (blockEntity, context) -> blockEntity.getFluidHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_TURBINE.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HbmBlockEntityTypes.MACHINE_TURBINE.get(), (blockEntity, context) -> blockEntity.getFluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_TURBINE.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_COAL.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HbmBlockEntityTypes.MACHINE_COAL.get(), (blockEntity, context) -> blockEntity.getFluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_COAL.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_DIESEL.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HbmBlockEntityTypes.MACHINE_DIESEL.get(), (blockEntity, context) -> blockEntity.getFluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_DIESEL.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_SELENIUM.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HbmBlockEntityTypes.MACHINE_SELENIUM.get(), (blockEntity, context) -> blockEntity.getFluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_SELENIUM.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_RTG_GREY.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_RTG_GREY.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_RTG_FURNACE.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HbmBlockEntityTypes.MACHINE_BOILER_RTG.get(), (blockEntity, context) -> blockEntity.getFluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_BOILER_RTG.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_GEO.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_AMGEN.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.ISOTOPE_CELL.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HbmBlockEntityTypes.MACHINE_TRANSMUTATOR.get(), (blockEntity, context) -> blockEntity.getEnergyStorage());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_TRANSMUTATOR.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_WASTE_DRUM.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HbmBlockEntityTypes.MACHINE_STORAGE_DRUM.get(), (blockEntity, context) -> blockEntity.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HbmBlockEntityTypes.MACHINE_STORAGE_DRUM.get(), (blockEntity, context) -> blockEntity.getFluidHandler());
        registerTankMachine(event, HbmBlocks.MACHINE_FRACTION_TOWER.get());
        registerTankMachine(event, HbmBlocks.MACHINE_TOWER_LARGE.get());
        registerTankMachine(event, HbmBlocks.MACHINE_TOWER_SMALL.get());
        registerTankMachine(event, HbmBlocks.MACHINE_CONDENSER_POWERED.get());
        registerTankMachine(event, HbmBlocks.MACHINE_CHUNGUS.get());
        registerTankMachine(event, HbmBlocks.HEAT_BOILER.get());
        registerTankMachine(event, HbmBlocks.MACHINE_CATALYTIC_CRACKER.get());
        event.registerBlockEntity(
            Capabilities.EnergyStorage.BLOCK,
            HbmBlockEntityTypes.MACHINE_BOILER_ELECTRIC.get(),
            (blockEntity, context) -> blockEntity.getEnergyStorage()
        );
        for (var boiler : List.of(HbmBlockEntityTypes.MACHINE_BOILER.get(), HbmBlockEntityTypes.MACHINE_BOILER_ELECTRIC.get())) {
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, boiler, (blockEntity, context) -> blockEntity.getFluidHandler());
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, boiler, (blockEntity, context) -> blockEntity.getItemHandler());
        }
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
        event.registerBlock(
            Capabilities.FluidHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                RBMKColumnBlock.column(level, state, pos) instanceof RBMKOutgasserBlockEntity outgasser ? outgasser.getFluidHandler() : null,
            HbmRBMKBlocks.RBMK_OUTGASSER.get()
        );
        event.registerBlock(
            Capabilities.ItemHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                RBMKColumnBlock.column(level, state, pos) instanceof RBMKOutgasserBlockEntity outgasser ? outgasser.getItemHandler() : null,
            HbmRBMKBlocks.RBMK_OUTGASSER.get()
        );
    }

    private static void registerTankMachine(RegisterCapabilitiesEvent event, AbstractTankMachineBlock tower) {
        event.registerBlock(
            Capabilities.EnergyStorage.BLOCK,
            (level, pos, state, blockEntity, side) ->
                tower.isPort(state) && tower.machineAt(level, state, pos) instanceof AbstractTankMachineBlockEntity found ? found.getEnergyStorage() : null,
            tower
        );
        event.registerBlock(
            Capabilities.FluidHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                tower.isPort(state) && tower.machineAt(level, state, pos) instanceof AbstractTankMachineBlockEntity found ? found.getFluidHandler() : null,
            tower
        );
    }

    private static void registerHeater(RegisterCapabilitiesEvent event, AbstractHeaterBlock heater) {
        event.registerBlock(
            Capabilities.EnergyStorage.BLOCK,
            (level, pos, state, blockEntity, side) ->
                heater.isPort(state) && heater.machineAt(level, state, pos) instanceof AbstractHeaterBlockEntity found ? found.getEnergyStorage() : null,
            heater
        );
        event.registerBlock(
            Capabilities.FluidHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                heater.isPort(state) && heater.machineAt(level, state, pos) instanceof AbstractHeaterBlockEntity found ? found.getFluidHandler() : null,
            heater
        );
        event.registerBlock(
            Capabilities.ItemHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                heater.machineAt(level, state, pos) instanceof AbstractHeaterBlockEntity found ? found.getItemHandler() : null,
            heater
        );
    }

    /** Hoppers reach a large machine from any of its blocks, cables and pipes from its ports. */
    private static void registerLargeMachine(RegisterCapabilitiesEvent event, AbstractPoweredMachineBlock machine) {
        event.registerBlock(
            Capabilities.EnergyStorage.BLOCK,
            (level, pos, state, blockEntity, side) ->
                machine.isPort(state) && machine.machineAt(level, state, pos) instanceof AbstractPoweredMachineBlockEntity found
                    && found.getEnergyStorage().getMaxEnergyStored() > 0 ? found.getEnergyStorage() : null,
            machine
        );
        event.registerBlock(
            Capabilities.FluidHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                machine.isPort(state) && machine.machineAt(level, state, pos) instanceof AbstractPoweredMachineBlockEntity found ? found.getFluidHandler() : null,
            machine
        );
        event.registerBlock(
            Capabilities.ItemHandler.BLOCK,
            (level, pos, state, blockEntity, side) ->
                machine.machineAt(level, state, pos) instanceof AbstractPoweredMachineBlockEntity found ? found.getItemHandler() : null,
            machine
        );
    }
}
