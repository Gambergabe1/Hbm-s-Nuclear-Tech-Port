package com.hbm.registry;

import com.hbm.blockentity.AmbientRadiationGeneratorBlockEntity;
import com.hbm.blockentity.BalefireBombBlockEntity;
import com.hbm.blockentity.CombinationOvenBlockEntity;
import com.hbm.blockentity.CreatureAssemblerBlockEntity;
import com.hbm.blockentity.CustomLauncherBlockEntity;
import com.hbm.blockentity.DecontaminatorBlockEntity;
import com.hbm.blockentity.DemonLampBlockEntity;
import com.hbm.blockentity.DudBlockEntity;
import com.hbm.blockentity.FactoryCoreBlockEntity;
import com.hbm.blockentity.FireworkBatteryBlockEntity;
import com.hbm.blockentity.FusionReactorBlockEntity;
import com.hbm.blockentity.GeyserBlockEntity;
import com.hbm.blockentity.KeyForgeBlockEntity;
import com.hbm.blockentity.LandmineBlockEntity;
import com.hbm.blockentity.LargeDoorBlockEntity;
import com.hbm.blockentity.LaunchPadBlockEntity;
import com.hbm.blockentity.MissileAssemblyBlockEntity;
import com.hbm.blockentity.ModularBombBlockEntity;
import com.hbm.blockentity.MultiPurposeBombBlockEntity;
import com.hbm.blockentity.PlasmaHeaterBlockEntity;
import com.hbm.blockentity.PylonBlockEntity;
import com.hbm.blockentity.RadarBlockEntity;
import com.hbm.blockentity.RadiationEngineBlockEntity;
import com.hbm.blockentity.RadiationSensorBlockEntity;
import com.hbm.blockentity.SatelliteDockBlockEntity;
import com.hbm.blockentity.SatelliteLinkerBlockEntity;
import com.hbm.blockentity.SirenBlockEntity;
import com.hbm.blockentity.SolarBoilerBlockEntity;
import com.hbm.blockentity.SolarMirrorBlockEntity;
import com.hbm.blockentity.SoyuzCapsuleBlockEntity;
import com.hbm.blockentity.SoyuzLauncherBlockEntity;
import com.hbm.blockentity.SpinnyLightBlockEntity;
import com.hbm.blockentity.StructureCoreBlockEntity;
import com.hbm.blockentity.TeleporterBlockEntity;
import com.hbm.blockentity.TeslaCoilBlockEntity;
import com.hbm.blockentity.TrapBrickBlockEntity;
import com.hbm.blockentity.TungstenCrateBlockEntity;
import com.hbm.blockentity.TurbofanBlockEntity;
import com.hbm.blockentity.TurretBlockEntity;
import com.hbm.HbmNuclearTech;
import com.hbm.blockentity.ArcWelderBlockEntity;
import com.hbm.blockentity.AssemblerBlockEntity;
import com.hbm.blockentity.BatteryStorageBlockEntity;
import com.hbm.blockentity.BlastFurnaceBlockEntity;
import com.hbm.blockentity.BoilerBlockEntity;
import com.hbm.blockentity.BreederBlockEntity;
import com.hbm.blockentity.BurnerPressBlockEntity;
import com.hbm.blockentity.CatalyticCrackerBlockEntity;
import com.hbm.blockentity.CatalyticReformerBlockEntity;
import com.hbm.blockentity.CentrifugeBlockEntity;
import com.hbm.blockentity.ChemicalPlantBlockEntity;
import com.hbm.blockentity.CokerBlockEntity;
import com.hbm.blockentity.CombustionGeneratorBlockEntity;
import com.hbm.blockentity.CondenserBlockEntity;
import com.hbm.blockentity.CoolingTowerBlockEntity;
import com.hbm.blockentity.CrystallizerBlockEntity;
import com.hbm.blockentity.CyclotronBlockEntity;
import com.hbm.blockentity.DeshCrateBlockEntity;
import com.hbm.blockentity.DieselGeneratorBlockEntity;
import com.hbm.blockentity.ElectricBoilerBlockEntity;
import com.hbm.blockentity.ElectricFurnaceBlockEntity;
import com.hbm.blockentity.ElectricPressBlockEntity;
import com.hbm.blockentity.EnergyCableBlockEntity;
import com.hbm.blockentity.FluidBarrelBlockEntity;
import com.hbm.blockentity.FluidDuctBlockEntity;
import com.hbm.blockentity.FluidTankBlockEntity;
import com.hbm.blockentity.FrackingTowerBlockEntity;
import com.hbm.blockentity.FractionSpacerBlockEntity;
import com.hbm.blockentity.FractionTowerBlockEntity;
import com.hbm.blockentity.FreeElectronLaserBlockEntity;
import com.hbm.blockentity.GasCentrifugeBlockEntity;
import com.hbm.blockentity.GasFlareBlockEntity;
import com.hbm.blockentity.GeothermalGeneratorBlockEntity;
import com.hbm.blockentity.HeatBoilerBlockEntity;
import com.hbm.blockentity.HydrotreaterBlockEntity;
import com.hbm.blockentity.IronCrateBlockEntity;
import com.hbm.blockentity.IsotopeCellBlockEntity;
import com.hbm.blockentity.LargeCoolingTowerBlockEntity;
import com.hbm.blockentity.LargeTurbineBlockEntity;
import com.hbm.blockentity.LeviathanTurbineBlockEntity;
import com.hbm.blockentity.LiquefactorBlockEntity;
import com.hbm.blockentity.MixerBlockEntity;
import com.hbm.blockentity.NuclearBombBlockEntity;
import com.hbm.blockentity.OilDerrickBlockEntity;
import com.hbm.blockentity.PoweredCondenserBlockEntity;
import com.hbm.blockentity.PumpjackBlockEntity;
import com.hbm.blockentity.RTGBlockEntity;
import com.hbm.blockentity.RTGBoilerBlockEntity;
import com.hbm.blockentity.RTGFurnaceBlockEntity;
import com.hbm.blockentity.RadialEngineBlockEntity;
import com.hbm.blockentity.RefineryBlockEntity;
import com.hbm.blockentity.SafeBlockEntity;
import com.hbm.blockentity.ShredderBlockEntity;
import com.hbm.blockentity.SilexBlockEntity;
import com.hbm.blockentity.SolderingStationBlockEntity;
import com.hbm.blockentity.SolidifierBlockEntity;
import com.hbm.blockentity.SteelCrateBlockEntity;
import com.hbm.blockentity.StorageDrumBlockEntity;
import com.hbm.blockentity.TransformerChargerBlockEntity;
import com.hbm.blockentity.TransmutatorBlockEntity;
import com.hbm.blockentity.TurbineBlockEntity;
import com.hbm.blockentity.TurretChipLinkerBlockEntity;
import com.hbm.blockentity.VacuumDistilleryBlockEntity;
import com.hbm.blockentity.WasteDrumBlockEntity;
import com.hbm.blockentity.WatzBlockEntity;
import com.hbm.blockentity.WatzPumpBlockEntity;
import com.hbm.blockentity.collider.ColliderCoreBlockEntity;
import com.hbm.blockentity.collider.ColliderPlugBlockEntity;
import com.hbm.blockentity.darkfusion.DarkFusionCoreBlockEntity;
import com.hbm.blockentity.darkfusion.DarkFusionEmitterBlockEntity;
import com.hbm.blockentity.darkfusion.DarkFusionInjectorBlockEntity;
import com.hbm.blockentity.darkfusion.DarkFusionReceiverBlockEntity;
import com.hbm.blockentity.darkfusion.DarkFusionStabilizerBlockEntity;
import com.hbm.blockentity.foundry.CrucibleBlockEntity;
import com.hbm.blockentity.foundry.FoundryChannelBlockEntity;
import com.hbm.blockentity.foundry.FoundryMoldBlockEntity;
import com.hbm.blockentity.foundry.FoundryOutletBlockEntity;
import com.hbm.blockentity.furnace.ArcFurnaceBlockEntity;
import com.hbm.blockentity.furnace.IronFurnaceBlockEntity;
import com.hbm.blockentity.furnace.MicrowaveBlockEntity;
import com.hbm.blockentity.furnace.NuclearFurnaceBlockEntity;
import com.hbm.blockentity.furnace.SteelFurnaceBlockEntity;
import com.hbm.blockentity.heater.ElectricHeaterBlockEntity;
import com.hbm.blockentity.heater.FireboxBlockEntity;
import com.hbm.blockentity.heater.HeatExchangerBlockEntity;
import com.hbm.blockentity.heater.HeatingOvenBlockEntity;
import com.hbm.blockentity.heater.OilburnerBlockEntity;
import com.hbm.blockentity.heater.RadioThermalHeaterBlockEntity;
import com.hbm.blockentity.reactor.LargeReactorBlockEntity;
import com.hbm.blockentity.reactor.ReactorControlBlockEntity;
import com.hbm.blockentity.reactor.SmallReactorBlockEntity;
import com.hbm.blockentity.safe.SafeCoreBlockEntity;
import com.hbm.machine.LargeTankKind;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HbmBlockEntityTypes {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, HbmNuclearTech.MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronCrateBlockEntity>> CRATE_IRON =
        BLOCK_ENTITY_TYPES.register(
            "crate_iron",
            () -> BlockEntityType.Builder.of(IronCrateBlockEntity::new, HbmBlocks.CRATE_IRON.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DeshCrateBlockEntity>> CRATE_DESH =
        BLOCK_ENTITY_TYPES.register(
            "crate_desh",
            () -> BlockEntityType.Builder.of(DeshCrateBlockEntity::new, HbmBlocks.CRATE_DESH.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SafeBlockEntity>> SAFE =
        BLOCK_ENTITY_TYPES.register(
            "safe",
            () -> BlockEntityType.Builder.of(SafeBlockEntity::new, HbmBlocks.SAFE.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelCrateBlockEntity>> CRATE_STEEL =
        BLOCK_ENTITY_TYPES.register(
            "crate_steel",
            () -> BlockEntityType.Builder.of(SteelCrateBlockEntity::new, HbmBlocks.CRATE_STEEL.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BurnerPressBlockEntity>> MACHINE_PRESS =
        BLOCK_ENTITY_TYPES.register(
            "machine_press",
            () -> BlockEntityType.Builder.of(BurnerPressBlockEntity::new, HbmBlocks.MACHINE_PRESS.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricPressBlockEntity>> MACHINE_EPRESS =
        BLOCK_ENTITY_TYPES.register(
            "machine_epress",
            () -> BlockEntityType.Builder.of(ElectricPressBlockEntity::new, HbmBlocks.MACHINE_EPRESS.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricFurnaceBlockEntity>> MACHINE_ELECTRIC_FURNACE =
        BLOCK_ENTITY_TYPES.register(
            "tileentity_machine_electric_furnace",
            () -> BlockEntityType.Builder.of(ElectricFurnaceBlockEntity::new, HbmBlocks.MACHINE_ELECTRIC_FURNACE.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransformerChargerBlockEntity>> MACHINE_TRANSFORMER =
        BLOCK_ENTITY_TYPES.register(
            "machine_transformer",
            () -> BlockEntityType.Builder.of(
                TransformerChargerBlockEntity::new,
                HbmBlocks.MACHINE_TRANSFORMER.get(),
                HbmBlocks.MACHINE_TRANSFORMER_20.get(),
                HbmBlocks.MACHINE_TRANSFORMER_DNT.get(),
                HbmBlocks.MACHINE_TRANSFORMER_DNT_20.get()
            ).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryStorageBlockEntity>> MACHINE_BATTERY =
        BLOCK_ENTITY_TYPES.register(
            "machine_battery",
            () -> BlockEntityType.Builder.of(
                BatteryStorageBlockEntity::new,
                HbmBlocks.MACHINE_BATTERY_POTATO.get(),
                HbmBlocks.MACHINE_BATTERY.get(),
                HbmBlocks.MACHINE_LITHIUM_BATTERY.get(),
                HbmBlocks.MACHINE_DESH_BATTERY.get(),
                HbmBlocks.MACHINE_SATURNITE_BATTERY.get(),
                HbmBlocks.MACHINE_SCHRABIDIUM_BATTERY.get(),
                HbmBlocks.MACHINE_EUPHEMIUM_BATTERY.get(),
                HbmBlocks.MACHINE_RADSPICE_BATTERY.get(),
                HbmBlocks.MACHINE_DINEUTRONIUM_BATTERY.get(),
                HbmBlocks.MACHINE_ELECTRONIUM_BATTERY.get()
            ).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyCableBlockEntity>> ENERGY_TRANSPORT =
        BLOCK_ENTITY_TYPES.register(
            "energy_transport",
            () -> BlockEntityType.Builder.of(
                EnergyCableBlockEntity::new,
                HbmBlocks.RED_CABLE.get(),
                HbmBlocks.RED_WIRE_SEALED.get(),
                HbmBlocks.RED_WIRE_COATED.get(),
                HbmBlocks.CABLE_SWITCH.get(),
                HbmBlocks.CABLE_DETECTOR.get(),
                HbmBlocks.CABLE_DIODE.get(),
                HbmBlocks.RED_CABLE_GAUGE.get(),
                HbmBlocks.RED_CONNECTOR.get()
            ).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidDuctBlockEntity>> FLUID_DUCT =
        BLOCK_ENTITY_TYPES.register(
            "fluid_duct",
            () -> BlockEntityType.Builder.of(
                FluidDuctBlockEntity::new,
                HbmBlocks.FLUID_DUCT_MK2.get(),
                HbmBlocks.FLUID_DUCT_SOLID.get(),
                HbmBlocks.FLUID_DUCT_SOLID_SEALED.get()
            ).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShredderBlockEntity>> MACHINE_SHREDDER =
        BLOCK_ENTITY_TYPES.register(
            "machine_shredder",
            () -> BlockEntityType.Builder.of(ShredderBlockEntity::new, HbmBlocks.MACHINE_SHREDDER.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlastFurnaceBlockEntity>> MACHINE_DIFURNACE =
        BLOCK_ENTITY_TYPES.register(
            "machine_difurnace",
            () -> BlockEntityType.Builder.of(BlastFurnaceBlockEntity::new, HbmBlocks.MACHINE_DIFURNACE.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssemblerBlockEntity>> MACHINE_ASSEMBLER =
        BLOCK_ENTITY_TYPES.register(
            "machine_assembler",
            () -> BlockEntityType.Builder.of(AssemblerBlockEntity::new, HbmBlocks.MACHINE_ASSEMBLER.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChemicalPlantBlockEntity>> MACHINE_CHEMPLANT =
        BLOCK_ENTITY_TYPES.register(
            "machine_chemplant",
            () -> BlockEntityType.Builder.of(ChemicalPlantBlockEntity::new, HbmBlocks.MACHINE_CHEMPLANT.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CentrifugeBlockEntity>> MACHINE_CENTRIFUGE =
        BLOCK_ENTITY_TYPES.register(
            "machine_centrifuge",
            () -> BlockEntityType.Builder.of(CentrifugeBlockEntity::new, HbmBlocks.MACHINE_CENTRIFUGE.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasCentrifugeBlockEntity>> MACHINE_GASCENT =
        BLOCK_ENTITY_TYPES.register(
            "machine_gascent",
            () -> BlockEntityType.Builder.of(GasCentrifugeBlockEntity::new, HbmBlocks.MACHINE_GASCENT.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CyclotronBlockEntity>> MACHINE_CYCLOTRON =
        BLOCK_ENTITY_TYPES.register("machine_cyclotron", () -> BlockEntityType.Builder.of(CyclotronBlockEntity::new, HbmBlocks.MACHINE_CYCLOTRON.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransmutatorBlockEntity>> MACHINE_TRANSMUTATOR =
        BLOCK_ENTITY_TYPES.register("machine_schrabidium_transmutator", () -> BlockEntityType.Builder.of(TransmutatorBlockEntity::new, HbmBlocks.MACHINE_TRANSMUTATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BreederBlockEntity>> MACHINE_REACTOR =
        BLOCK_ENTITY_TYPES.register("machine_reactor", () -> BlockEntityType.Builder.of(BreederBlockEntity::new, HbmBlocks.MACHINE_REACTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WasteDrumBlockEntity>> MACHINE_WASTE_DRUM =
        BLOCK_ENTITY_TYPES.register("machine_waste_drum", () -> BlockEntityType.Builder.of(WasteDrumBlockEntity::new, HbmBlocks.MACHINE_WASTE_DRUM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StorageDrumBlockEntity>> MACHINE_STORAGE_DRUM =
        BLOCK_ENTITY_TYPES.register("machine_storage_drum", () -> BlockEntityType.Builder.of(StorageDrumBlockEntity::new, HbmBlocks.MACHINE_STORAGE_DRUM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SilexBlockEntity>> MACHINE_SILEX =
        BLOCK_ENTITY_TYPES.register("machine_silex", () -> BlockEntityType.Builder.of(SilexBlockEntity::new, HbmBlocks.MACHINE_SILEX.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FreeElectronLaserBlockEntity>> MACHINE_FEL =
        BLOCK_ENTITY_TYPES.register("machine_fel", () -> BlockEntityType.Builder.of(FreeElectronLaserBlockEntity::new, HbmBlocks.MACHINE_FEL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrystallizerBlockEntity>> MACHINE_CRYSTALLIZER =
        BLOCK_ENTITY_TYPES.register("machine_crystallizer", () -> BlockEntityType.Builder.of(CrystallizerBlockEntity::new, HbmBlocks.MACHINE_CRYSTALLIZER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatBoilerBlockEntity>> HEAT_BOILER =
        BLOCK_ENTITY_TYPES.register("heat_boiler", () -> BlockEntityType.Builder.of(HeatBoilerBlockEntity::new, HbmBlocks.HEAT_BOILER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TurbineBlockEntity>> MACHINE_TURBINE =
        BLOCK_ENTITY_TYPES.register("machine_turbine", () -> BlockEntityType.Builder.of(TurbineBlockEntity::new, HbmBlocks.MACHINE_TURBINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LargeTurbineBlockEntity>> MACHINE_LARGE_TURBINE =
        BLOCK_ENTITY_TYPES.register("machine_large_turbine", () -> BlockEntityType.Builder.of(LargeTurbineBlockEntity::new, HbmBlocks.MACHINE_LARGE_TURBINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LeviathanTurbineBlockEntity>> MACHINE_CHUNGUS =
        BLOCK_ENTITY_TYPES.register("machine_chungus", () -> BlockEntityType.Builder.of(LeviathanTurbineBlockEntity::new, HbmBlocks.MACHINE_CHUNGUS.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CondenserBlockEntity>> MACHINE_CONDENSER =
        BLOCK_ENTITY_TYPES.register("machine_condenser", () -> BlockEntityType.Builder.of(CondenserBlockEntity::new, HbmBlocks.MACHINE_CONDENSER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PoweredCondenserBlockEntity>> MACHINE_CONDENSER_POWERED =
        BLOCK_ENTITY_TYPES.register("machine_condenser_powered", () -> BlockEntityType.Builder.of(PoweredCondenserBlockEntity::new, HbmBlocks.MACHINE_CONDENSER_POWERED.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolingTowerBlockEntity>> MACHINE_TOWER_SMALL =
        BLOCK_ENTITY_TYPES.register("machine_tower_small", () -> BlockEntityType.Builder.of(CoolingTowerBlockEntity::new, HbmBlocks.MACHINE_TOWER_SMALL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LargeCoolingTowerBlockEntity>> MACHINE_TOWER_LARGE =
        BLOCK_ENTITY_TYPES.register("machine_tower_large", () -> BlockEntityType.Builder.of(LargeCoolingTowerBlockEntity::new, HbmBlocks.MACHINE_TOWER_LARGE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidTankBlockEntity>> MACHINE_FLUIDTANK =
        BLOCK_ENTITY_TYPES.register("machine_fluidtank", () -> BlockEntityType.Builder.of((pos, state) -> new FluidTankBlockEntity(LargeTankKind.FLUIDTANK, pos, state), HbmBlocks.MACHINE_FLUIDTANK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CombustionGeneratorBlockEntity>> MACHINE_COAL =
        BLOCK_ENTITY_TYPES.register("machine_coal_off", () -> BlockEntityType.Builder.of(CombustionGeneratorBlockEntity::new, HbmBlocks.MACHINE_COAL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DieselGeneratorBlockEntity>> MACHINE_DIESEL =
        BLOCK_ENTITY_TYPES.register("machine_diesel", () -> BlockEntityType.Builder.of(DieselGeneratorBlockEntity::new, HbmBlocks.MACHINE_DIESEL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LaunchPadBlockEntity>> LAUNCH_PAD =
        BLOCK_ENTITY_TYPES.register("launch_pad", () -> BlockEntityType.Builder.of(LaunchPadBlockEntity::new, HbmBlocks.LAUNCH_PAD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TurretBlockEntity>> TURRET =
        BLOCK_ENTITY_TYPES.register("turret", () -> BlockEntityType.Builder.of(
            TurretBlockEntity::new,
            HbmBlocks.TURRET_CHEKHOV.get(),
            HbmBlocks.TURRET_FRIENDLY.get(),
            HbmBlocks.TURRET_JEREMY.get(),
            HbmBlocks.TURRET_TAUON.get(),
            HbmBlocks.TURRET_RICHARD.get(),
            HbmBlocks.TURRET_HOWARD.get(),
            HbmBlocks.TURRET_HOWARD_DAMAGED.get(),
            HbmBlocks.TURRET_MAXWELL.get(),
            HbmBlocks.TURRET_FRITZ.get(),
            HbmBlocks.TURRET_BRANDON.get(),
            HbmBlocks.TURRET_LIGHT.get(),
            HbmBlocks.TURRET_HEAVY.get(),
            HbmBlocks.TURRET_ROCKET.get(),
            HbmBlocks.TURRET_FLAMER.get(),
            HbmBlocks.TURRET_TAU.get(),
            HbmBlocks.TURRET_SPITFIRE.get(),
            HbmBlocks.TURRET_CWIS.get(),
            HbmBlocks.TURRET_CHEAPO.get()
        ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadialEngineBlockEntity>> MACHINE_SELENIUM =
        BLOCK_ENTITY_TYPES.register("machine_selenium", () -> BlockEntityType.Builder.of(RadialEngineBlockEntity::new, HbmBlocks.MACHINE_SELENIUM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RTGBlockEntity>> MACHINE_RTG_GREY =
        BLOCK_ENTITY_TYPES.register("machine_rtg_grey", () -> BlockEntityType.Builder.of(RTGBlockEntity::new, HbmBlocks.MACHINE_RTG_GREY.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RTGFurnaceBlockEntity>> MACHINE_RTG_FURNACE =
        BLOCK_ENTITY_TYPES.register("machine_rtg_furnace_off", () -> BlockEntityType.Builder.of(RTGFurnaceBlockEntity::new, HbmBlocks.MACHINE_RTG_FURNACE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RTGBoilerBlockEntity>> MACHINE_BOILER_RTG =
        BLOCK_ENTITY_TYPES.register("machine_boiler_rtg_off", () -> BlockEntityType.Builder.of(RTGBoilerBlockEntity::new, HbmBlocks.MACHINE_BOILER_RTG.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AmbientRadiationGeneratorBlockEntity>> MACHINE_AMGEN =
        BLOCK_ENTITY_TYPES.register("machine_amgen", () -> BlockEntityType.Builder.of(AmbientRadiationGeneratorBlockEntity::new, HbmBlocks.MACHINE_AMGEN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeothermalGeneratorBlockEntity>> MACHINE_GEO =
        BLOCK_ENTITY_TYPES.register("machine_geo", () -> BlockEntityType.Builder.of(GeothermalGeneratorBlockEntity::new, HbmBlocks.MACHINE_GEO.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IsotopeCellBlockEntity>> ISOTOPE_CELL =
        BLOCK_ENTITY_TYPES.register("isotope_cell", () -> BlockEntityType.Builder.of(
            IsotopeCellBlockEntity::new,
            HbmBlocks.MACHINE_MINIRTG.get(),
            HbmBlocks.MACHINE_RTG.get(),
            HbmBlocks.RTG_POLONIUM.get()
        ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VacuumDistilleryBlockEntity>> MACHINE_VACUUM_DISTILL =
        BLOCK_ENTITY_TYPES.register("machine_vacuum_distill", () -> BlockEntityType.Builder.of(VacuumDistilleryBlockEntity::new, HbmBlocks.MACHINE_VACUUM_DISTILL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CatalyticReformerBlockEntity>> MACHINE_CATALYTIC_REFORMER =
        BLOCK_ENTITY_TYPES.register("machine_catalytic_reformer", () -> BlockEntityType.Builder.of(CatalyticReformerBlockEntity::new, HbmBlocks.MACHINE_CATALYTIC_REFORMER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HydrotreaterBlockEntity>> MACHINE_HYDROTREATER =
        BLOCK_ENTITY_TYPES.register("machine_hydrotreater", () -> BlockEntityType.Builder.of(HydrotreaterBlockEntity::new, HbmBlocks.MACHINE_HYDROTREATER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CokerBlockEntity>> MACHINE_COKER =
        BLOCK_ENTITY_TYPES.register("machine_coker", () -> BlockEntityType.Builder.of(CokerBlockEntity::new, HbmBlocks.MACHINE_COKER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CombinationOvenBlockEntity>> FURNACE_COMBINATION =
        BLOCK_ENTITY_TYPES.register("furnace_combination", () -> BlockEntityType.Builder.of(CombinationOvenBlockEntity::new, HbmBlocks.FURNACE_COMBINATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StructureCoreBlockEntity>> STRUCTURE_CORE =
        BLOCK_ENTITY_TYPES.register("structure_core", () -> BlockEntityType.Builder.of(
            StructureCoreBlockEntity::new, HbmBlocks.STRUCT_ITER_CORE.get(), HbmBlocks.STRUCT_PLASMA_CORE.get(), HbmBlocks.STRUCT_LAUNCHER_CORE.get(), HbmBlocks.STRUCT_LAUNCHER_CORE_LARGE.get(),
            HbmBlocks.STRUCT_WATZ_CORE.get(), HbmBlocks.STRUCT_SOYUZ_CORE.get()
        ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FusionReactorBlockEntity>> ITER =
        BLOCK_ENTITY_TYPES.register("iter", () -> BlockEntityType.Builder.of(FusionReactorBlockEntity::new, HbmBlocks.ITER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlasmaHeaterBlockEntity>> PLASMA_HEATER =
        BLOCK_ENTITY_TYPES.register("plasma_heater", () -> BlockEntityType.Builder.of(PlasmaHeaterBlockEntity::new, HbmBlocks.PLASMA_HEATER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DarkFusionCoreBlockEntity>> DFC_CORE =
        BLOCK_ENTITY_TYPES.register("dfc_core", () -> BlockEntityType.Builder.of(DarkFusionCoreBlockEntity::new, HbmBlocks.DFC_CORE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DarkFusionEmitterBlockEntity>> DFC_EMITTER =
        BLOCK_ENTITY_TYPES.register("dfc_emitter", () -> BlockEntityType.Builder.of(DarkFusionEmitterBlockEntity::new, HbmBlocks.DFC_EMITTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DarkFusionInjectorBlockEntity>> DFC_INJECTOR =
        BLOCK_ENTITY_TYPES.register("dfc_injector", () -> BlockEntityType.Builder.of(DarkFusionInjectorBlockEntity::new, HbmBlocks.DFC_INJECTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DarkFusionReceiverBlockEntity>> DFC_RECEIVER =
        BLOCK_ENTITY_TYPES.register("dfc_receiver", () -> BlockEntityType.Builder.of(DarkFusionReceiverBlockEntity::new, HbmBlocks.DFC_RECEIVER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DarkFusionStabilizerBlockEntity>> DFC_STABILIZER =
        BLOCK_ENTITY_TYPES.register("dfc_stabilizer", () -> BlockEntityType.Builder.of(DarkFusionStabilizerBlockEntity::new, HbmBlocks.DFC_STABILIZER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TungstenCrateBlockEntity>> CRATE_TUNGSTEN =
        BLOCK_ENTITY_TYPES.register("crate_tungsten", () -> BlockEntityType.Builder.of(TungstenCrateBlockEntity::new, HbmBlocks.CRATE_TUNGSTEN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ColliderCoreBlockEntity>> HADRON_CORE =
        BLOCK_ENTITY_TYPES.register("hadron_core", () -> BlockEntityType.Builder.of(ColliderCoreBlockEntity::new, HbmBlocks.HADRON_CORE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ColliderPlugBlockEntity>> HADRON_POWER =
        BLOCK_ENTITY_TYPES.register("hadron_power", () -> BlockEntityType.Builder.of(ColliderPlugBlockEntity::new, HbmBlocks.HADRON_POWER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SafeCoreBlockEntity>> FWATZ_CORE =
        BLOCK_ENTITY_TYPES.register("fwatz_core", () -> BlockEntityType.Builder.of(SafeCoreBlockEntity::new, HbmBlocks.FWATZ_CORE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KeyForgeBlockEntity>> MACHINE_KEYFORGE =
        BLOCK_ENTITY_TYPES.register("machine_keyforge", () -> BlockEntityType.Builder.of(KeyForgeBlockEntity::new, HbmBlocks.MACHINE_KEYFORGE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SirenBlockEntity>> MACHINE_SIREN =
        BLOCK_ENTITY_TYPES.register("machine_siren", () -> BlockEntityType.Builder.of(SirenBlockEntity::new, HbmBlocks.MACHINE_SIREN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeyserBlockEntity>> GEYSER =
        BLOCK_ENTITY_TYPES.register("geyser", () -> BlockEntityType.Builder.of(GeyserBlockEntity::new,
            HbmBlocks.GEYSIR_WATER.get(), HbmBlocks.GEYSIR_CHLORINE.get(), HbmBlocks.GEYSIR_VAPOR.get(), HbmBlocks.GEYSIR_NETHER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DudBlockEntity>> DUD =
        BLOCK_ENTITY_TYPES.register("dud", () -> BlockEntityType.Builder.of(
            DudBlockEntity::new,
            HbmBlocks.CRASHED_BOMB_BALEFIRE.get(), HbmBlocks.CRASHED_BOMB_CONVENTIONAL.get(), HbmBlocks.CRASHED_BOMB_NUKE.get(), HbmBlocks.CRASHED_BOMB_SALTED.get()
        ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CustomLauncherBlockEntity>> CUSTOM_LAUNCHER =
        BLOCK_ENTITY_TYPES.register("custom_launcher", () -> BlockEntityType.Builder.of(CustomLauncherBlockEntity::new, HbmBlocks.COMPACT_LAUNCHER.get(), HbmBlocks.LAUNCH_TABLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MissileAssemblyBlockEntity>> MACHINE_MISSILE_ASSEMBLY =
        BLOCK_ENTITY_TYPES.register("machine_missile_assembly", () -> BlockEntityType.Builder.of(MissileAssemblyBlockEntity::new, HbmBlocks.MACHINE_MISSILE_ASSEMBLY.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TeleporterBlockEntity>> MACHINE_TELEPORTER =
        BLOCK_ENTITY_TYPES.register("machine_teleporter", () -> BlockEntityType.Builder.of(TeleporterBlockEntity::new, HbmBlocks.MACHINE_TELEPORTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PylonBlockEntity>> PYLON =
        BLOCK_ENTITY_TYPES.register("pylon", () -> BlockEntityType.Builder.of(PylonBlockEntity::new, HbmBlocks.RED_PYLON.get(), HbmBlocks.RED_PYLON_LARGE.get(), HbmBlocks.SUBSTATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarBoilerBlockEntity>> MACHINE_SOLAR_BOILER =
        BLOCK_ENTITY_TYPES.register("machine_solar_boiler", () -> BlockEntityType.Builder.of(SolarBoilerBlockEntity::new, HbmBlocks.MACHINE_SOLAR_BOILER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarMirrorBlockEntity>> SOLAR_MIRROR =
        BLOCK_ENTITY_TYPES.register("solar_mirror", () -> BlockEntityType.Builder.of(SolarMirrorBlockEntity::new, HbmBlocks.SOLAR_MIRROR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WatzBlockEntity>> WATZ =
        BLOCK_ENTITY_TYPES.register("watz", () -> BlockEntityType.Builder.of(WatzBlockEntity::new, HbmBlocks.WATZ.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WatzPumpBlockEntity>> WATZ_PUMP =
        BLOCK_ENTITY_TYPES.register("watz_pump", () -> BlockEntityType.Builder.of(WatzPumpBlockEntity::new, HbmBlocks.WATZ_PUMP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LandmineBlockEntity>> LANDMINE =
        BLOCK_ENTITY_TYPES.register("landmine", () -> BlockEntityType.Builder.of(LandmineBlockEntity::new, HbmBlocks.MINE_AP.get(), HbmBlocks.MINE_HE.get(), HbmBlocks.MINE_SHRAP.get(), HbmBlocks.MINE_FAT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DecontaminatorBlockEntity>> DECONTAMINATOR =
        BLOCK_ENTITY_TYPES.register("decontaminator", () -> BlockEntityType.Builder.of(DecontaminatorBlockEntity::new, HbmBlocks.DECON.get(), HbmBlocks.DECON_DIGAMMA.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadiationSensorBlockEntity>> RADSENSOR =
        BLOCK_ENTITY_TYPES.register("radsensor", () -> BlockEntityType.Builder.of(RadiationSensorBlockEntity::new, HbmBlocks.RADSENSOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LargeDoorBlockEntity>> LARGE_DOOR =
        BLOCK_ENTITY_TYPES.register("large_door", () -> BlockEntityType.Builder.of(
            LargeDoorBlockEntity::new,
            HbmBlocks.SMALL_HATCH.get(),
            HbmBlocks.SLIDING_SEAL_DOOR.get(),
            HbmBlocks.SLIDING_GATE_DOOR.get(),
            HbmBlocks.QE_CONTAINMENT.get(),
            HbmBlocks.QE_SLIDING.get(),
            HbmBlocks.FIRE_DOOR.get(),
            HbmBlocks.WATER_DOOR.get(),
            HbmBlocks.SECURE_ACCESS_DOOR.get(),
            HbmBlocks.ROUND_AIRLOCK_DOOR.get(),
            HbmBlocks.LARGE_VEHICLE_DOOR.get(),
            HbmBlocks.TRANSITION_SEAL.get(),
            HbmBlocks.SLIDING_BLAST_DOOR.get(),
            HbmBlocks.SLIDING_BLAST_DOOR_2.get(),
            HbmBlocks.VAULT_DOOR.get(),
            HbmBlocks.BLAST_DOOR.get(),
            HbmBlocks.SILO_HATCH.get()
        ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SatelliteLinkerBlockEntity>> MACHINE_SATLINKER =
        BLOCK_ENTITY_TYPES.register("machine_satlinker", () -> BlockEntityType.Builder.of(SatelliteLinkerBlockEntity::new, HbmBlocks.MACHINE_SATLINKER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadarBlockEntity>> MACHINE_RADAR =
        BLOCK_ENTITY_TYPES.register("machine_radar", () -> BlockEntityType.Builder.of(RadarBlockEntity::new, HbmBlocks.MACHINE_RADAR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SatelliteDockBlockEntity>> SAT_DOCK =
        BLOCK_ENTITY_TYPES.register("sat_dock", () -> BlockEntityType.Builder.of(SatelliteDockBlockEntity::new, HbmBlocks.SAT_DOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoyuzLauncherBlockEntity>> SOYUZ_LAUNCHER =
        BLOCK_ENTITY_TYPES.register("soyuz_launcher", () -> BlockEntityType.Builder.of(SoyuzLauncherBlockEntity::new, HbmBlocks.SOYUZ_LAUNCHER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoyuzCapsuleBlockEntity>> SOYUZ_CAPSULE =
        BLOCK_ENTITY_TYPES.register("soyuz_capsule", () -> BlockEntityType.Builder.of(SoyuzCapsuleBlockEntity::new, HbmBlocks.SOYUZ_CAPSULE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmallReactorBlockEntity>> MACHINE_REACTOR_SMALL =
        BLOCK_ENTITY_TYPES.register("machine_reactor_small", () -> BlockEntityType.Builder.of(SmallReactorBlockEntity::new, HbmBlocks.MACHINE_REACTOR_SMALL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LargeReactorBlockEntity>> REACTOR_COMPUTER =
        BLOCK_ENTITY_TYPES.register("reactor_computer", () -> BlockEntityType.Builder.of(LargeReactorBlockEntity::new, HbmBlocks.REACTOR_COMPUTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReactorControlBlockEntity>> MACHINE_CONTROLLER =
        BLOCK_ENTITY_TYPES.register("machine_controller", () -> BlockEntityType.Builder.of(ReactorControlBlockEntity::new, HbmBlocks.MACHINE_CONTROLLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FactoryCoreBlockEntity>> FACTORY_CORE =
        BLOCK_ENTITY_TYPES.register("factory_core", () -> BlockEntityType.Builder.of(
            FactoryCoreBlockEntity::new, HbmBlocks.FACTORY_TITANIUM_CORE.get(), HbmBlocks.FACTORY_ADVANCED_CORE.get()
        ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CreatureAssemblerBlockEntity>> CREATURE_ASSEMBLER =
        BLOCK_ENTITY_TYPES.register("creature_assembler", () -> BlockEntityType.Builder.of(CreatureAssemblerBlockEntity::new, HbmBlocks.METEOR_SPAWNER.get(), HbmBlocks.GLOW_SPAWNER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronFurnaceBlockEntity>> FURNACE_IRON =
        BLOCK_ENTITY_TYPES.register("furnace_iron", () -> BlockEntityType.Builder.of(IronFurnaceBlockEntity::new, HbmBlocks.FURNACE_IRON.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteelFurnaceBlockEntity>> FURNACE_STEEL =
        BLOCK_ENTITY_TYPES.register("furnace_steel", () -> BlockEntityType.Builder.of(SteelFurnaceBlockEntity::new, HbmBlocks.FURNACE_STEEL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NuclearFurnaceBlockEntity>> MACHINE_NUKE_FURNACE =
        BLOCK_ENTITY_TYPES.register("machine_nuke_furnace", () -> BlockEntityType.Builder.of(NuclearFurnaceBlockEntity::new, HbmBlocks.MACHINE_NUKE_FURNACE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ArcFurnaceBlockEntity>> MACHINE_ARC_FURNACE =
        BLOCK_ENTITY_TYPES.register("machine_arc_furnace", () -> BlockEntityType.Builder.of(ArcFurnaceBlockEntity::new, HbmBlocks.MACHINE_ARC_FURNACE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MicrowaveBlockEntity>> MACHINE_MICROWAVE =
        BLOCK_ENTITY_TYPES.register("machine_microwave", () -> BlockEntityType.Builder.of(MicrowaveBlockEntity::new, HbmBlocks.MACHINE_MICROWAVE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TurbofanBlockEntity>> MACHINE_TURBOFAN =
        BLOCK_ENTITY_TYPES.register("machine_turbofan", () -> BlockEntityType.Builder.of(TurbofanBlockEntity::new, HbmBlocks.MACHINE_TURBOFAN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadiationEngineBlockEntity>> MACHINE_RADGEN =
        BLOCK_ENTITY_TYPES.register("machine_radgen", () -> BlockEntityType.Builder.of(RadiationEngineBlockEntity::new, HbmBlocks.MACHINE_RADGEN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TeslaCoilBlockEntity>> TESLA =
        BLOCK_ENTITY_TYPES.register("tesla", () -> BlockEntityType.Builder.of(TeslaCoilBlockEntity::new, HbmBlocks.TESLA.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidTankBlockEntity>> MACHINE_BAT9000 =
        BLOCK_ENTITY_TYPES.register("machine_bat9000", () -> BlockEntityType.Builder.of((pos, state) -> new FluidTankBlockEntity(LargeTankKind.BAT9000, pos, state), HbmBlocks.MACHINE_BAT9000.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidTankBlockEntity>> MACHINE_ORBUS =
        BLOCK_ENTITY_TYPES.register("machine_orbus", () -> BlockEntityType.Builder.of((pos, state) -> new FluidTankBlockEntity(LargeTankKind.ORBUS, pos, state), HbmBlocks.MACHINE_ORBUS.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ModularBombBlockEntity>> NUKE_CUSTOM =
        BLOCK_ENTITY_TYPES.register("nuke_custom", () -> BlockEntityType.Builder.of(ModularBombBlockEntity::new, HbmBlocks.NUKE_CUSTOM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BalefireBombBlockEntity>> NUKE_FSTBMB =
        BLOCK_ENTITY_TYPES.register("nuke_fstbmb", () -> BlockEntityType.Builder.of(BalefireBombBlockEntity::new, HbmBlocks.NUKE_FSTBMB.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MultiPurposeBombBlockEntity>> BOMB_MULTI =
        BLOCK_ENTITY_TYPES.register("bomb_multi", () -> BlockEntityType.Builder.of(MultiPurposeBombBlockEntity::new, HbmBlocks.BOMB_MULTI.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireworkBatteryBlockEntity>> FIREWORKS =
        BLOCK_ENTITY_TYPES.register("fireworks", () -> BlockEntityType.Builder.of(FireworkBatteryBlockEntity::new, HbmBlocks.FIREWORKS.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DemonLampBlockEntity>> LAMP_DEMON =
        BLOCK_ENTITY_TYPES.register("lamp_demon", () -> BlockEntityType.Builder.of(DemonLampBlockEntity::new, HbmBlocks.LAMP_DEMON.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpinnyLightBlockEntity>> SPINNY_LIGHT =
        BLOCK_ENTITY_TYPES.register("spinny_light", () -> BlockEntityType.Builder.of(SpinnyLightBlockEntity::new, HbmBlocks.SPINNY_LIGHT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TurretChipLinkerBlockEntity>> MACHINE_TELELINKER =
        BLOCK_ENTITY_TYPES.register("machine_telelinker", () -> BlockEntityType.Builder.of(TurretChipLinkerBlockEntity::new, HbmBlocks.MACHINE_TELELINKER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TrapBrickBlockEntity>> BRICK_JUNGLE_TRAP =
        BLOCK_ENTITY_TYPES.register("brick_jungle_trap", () -> BlockEntityType.Builder.of(TrapBrickBlockEntity::new, HbmBlocks.BRICK_JUNGLE_TRAP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LiquefactorBlockEntity>> MACHINE_LIQUEFACTOR =
        BLOCK_ENTITY_TYPES.register("machine_liquefactor", () -> BlockEntityType.Builder.of(LiquefactorBlockEntity::new, HbmBlocks.MACHINE_LIQUEFACTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolidifierBlockEntity>> MACHINE_SOLIDIFIER =
        BLOCK_ENTITY_TYPES.register("machine_solidifier", () -> BlockEntityType.Builder.of(SolidifierBlockEntity::new, HbmBlocks.MACHINE_SOLIDIFIER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MixerBlockEntity>> MACHINE_MIXER =
        BLOCK_ENTITY_TYPES.register("machine_mixer", () -> BlockEntityType.Builder.of(MixerBlockEntity::new, HbmBlocks.MACHINE_MIXER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FrackingTowerBlockEntity>> MACHINE_FRACKING_TOWER =
        BLOCK_ENTITY_TYPES.register("machine_fracking_tower", () -> BlockEntityType.Builder.of(FrackingTowerBlockEntity::new, HbmBlocks.MACHINE_FRACKING_TOWER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NuclearBombBlockEntity>> NUCLEAR_BOMB =
        BLOCK_ENTITY_TYPES.register("nuclear_bomb", () -> BlockEntityType.Builder.of(
            NuclearBombBlockEntity::new,
            HbmBlocks.NUKE_GADGET.get(),
            HbmBlocks.NUKE_BOY.get(),
            HbmBlocks.NUKE_MAN.get(),
            HbmBlocks.NUKE_MIKE.get(),
            HbmBlocks.NUKE_TSAR.get(),
            HbmBlocks.NUKE_FLEIJA.get(),
            HbmBlocks.NUKE_PROTOTYPE.get(),
            HbmBlocks.NUKE_SOLINIUM.get(),
            HbmBlocks.NUKE_N2.get()
        ).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ArcWelderBlockEntity>> MACHINE_ARC_WELDER =
        BLOCK_ENTITY_TYPES.register("machine_arc_welder", () -> BlockEntityType.Builder.of(ArcWelderBlockEntity::new, HbmBlocks.MACHINE_ARC_WELDER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolderingStationBlockEntity>> MACHINE_SOLDERING_STATION =
        BLOCK_ENTITY_TYPES.register(
            "machine_soldering_station",
            () -> BlockEntityType.Builder.of(SolderingStationBlockEntity::new, HbmBlocks.MACHINE_SOLDERING_STATION.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OilDerrickBlockEntity>> MACHINE_WELL =
        BLOCK_ENTITY_TYPES.register(
            "machine_well",
            () -> BlockEntityType.Builder.of(OilDerrickBlockEntity::new, HbmBlocks.MACHINE_WELL.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpjackBlockEntity>> MACHINE_PUMPJACK =
        BLOCK_ENTITY_TYPES.register(
            "machine_pumpjack",
            () -> BlockEntityType.Builder.of(PumpjackBlockEntity::new, HbmBlocks.MACHINE_PUMPJACK.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RefineryBlockEntity>> MACHINE_REFINERY =
        BLOCK_ENTITY_TYPES.register(
            "machine_refinery",
            () -> BlockEntityType.Builder.of(RefineryBlockEntity::new, HbmBlocks.MACHINE_REFINERY.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FractionTowerBlockEntity>> MACHINE_FRACTION_TOWER =
        BLOCK_ENTITY_TYPES.register(
            "machine_fraction_tower",
            () -> BlockEntityType.Builder.of(FractionTowerBlockEntity::new, HbmBlocks.MACHINE_FRACTION_TOWER.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FractionSpacerBlockEntity>> FRACTION_SPACER =
        BLOCK_ENTITY_TYPES.register(
            "fraction_spacer",
            () -> BlockEntityType.Builder.of(FractionSpacerBlockEntity::new, HbmBlocks.FRACTION_SPACER.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CatalyticCrackerBlockEntity>> MACHINE_CATALYTIC_CRACKER =
        BLOCK_ENTITY_TYPES.register(
            "machine_catalytic_cracker",
            () -> BlockEntityType.Builder.of(CatalyticCrackerBlockEntity::new, HbmBlocks.MACHINE_CATALYTIC_CRACKER.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GasFlareBlockEntity>> MACHINE_FLARE =
        BLOCK_ENTITY_TYPES.register(
            "machine_flare",
            () -> BlockEntityType.Builder.of(GasFlareBlockEntity::new, HbmBlocks.MACHINE_FLARE.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrucibleBlockEntity>> MACHINE_CRUCIBLE =
        BLOCK_ENTITY_TYPES.register("machine_crucible", () -> BlockEntityType.Builder.of(CrucibleBlockEntity::new, HbmBlocks.MACHINE_CRUCIBLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoundryMoldBlockEntity>> FOUNDRY_MOLD =
        BLOCK_ENTITY_TYPES.register("foundry_mold", () -> BlockEntityType.Builder.of(FoundryMoldBlockEntity::new, HbmBlocks.FOUNDRY_MOLD.get(), HbmBlocks.FOUNDRY_BASIN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoundryChannelBlockEntity>> FOUNDRY_CHANNEL =
        BLOCK_ENTITY_TYPES.register("foundry_channel", () -> BlockEntityType.Builder.of(FoundryChannelBlockEntity::new, HbmBlocks.FOUNDRY_CHANNEL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoundryOutletBlockEntity>> FOUNDRY_OUTLET =
        BLOCK_ENTITY_TYPES.register("foundry_outlet", () -> BlockEntityType.Builder.of(FoundryOutletBlockEntity::new, HbmBlocks.FOUNDRY_OUTLET.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireboxBlockEntity>> HEATER_FIREBOX =
        BLOCK_ENTITY_TYPES.register("heater_firebox", () -> BlockEntityType.Builder.of(FireboxBlockEntity::new, HbmBlocks.HEATER_FIREBOX.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatingOvenBlockEntity>> HEATER_OVEN =
        BLOCK_ENTITY_TYPES.register("heater_oven", () -> BlockEntityType.Builder.of(HeatingOvenBlockEntity::new, HbmBlocks.HEATER_OVEN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricHeaterBlockEntity>> HEATER_ELECTRIC =
        BLOCK_ENTITY_TYPES.register("heater_electric", () -> BlockEntityType.Builder.of(ElectricHeaterBlockEntity::new, HbmBlocks.HEATER_ELECTRIC.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OilburnerBlockEntity>> HEATER_OILBURNER =
        BLOCK_ENTITY_TYPES.register("heater_oilburner", () -> BlockEntityType.Builder.of(OilburnerBlockEntity::new, HbmBlocks.HEATER_OILBURNER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatExchangerBlockEntity>> HEATER_HEATEX =
        BLOCK_ENTITY_TYPES.register("heater_heatex", () -> BlockEntityType.Builder.of(HeatExchangerBlockEntity::new, HbmBlocks.HEATER_HEATEX.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadioThermalHeaterBlockEntity>> HEATER_RT =
        BLOCK_ENTITY_TYPES.register("heater_rt", () -> BlockEntityType.Builder.of(RadioThermalHeaterBlockEntity::new, HbmBlocks.HEATER_RT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BoilerBlockEntity>> MACHINE_BOILER =
        BLOCK_ENTITY_TYPES.register(
            "machine_boiler_off",
            () -> BlockEntityType.Builder.of(BoilerBlockEntity::new, HbmBlocks.MACHINE_BOILER.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricBoilerBlockEntity>> MACHINE_BOILER_ELECTRIC =
        BLOCK_ENTITY_TYPES.register(
            "machine_boiler_electric_off",
            () -> BlockEntityType.Builder.of(ElectricBoilerBlockEntity::new, HbmBlocks.MACHINE_BOILER_ELECTRIC.get()).build(null)
        );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidBarrelBlockEntity>> BARREL =
        BLOCK_ENTITY_TYPES.register(
            "barrel",
            () -> BlockEntityType.Builder.of(FluidBarrelBlockEntity::new,
                HbmBlocks.BARREL_PLASTIC.get(),
                HbmBlocks.BARREL_CORRODED.get(),
                HbmBlocks.BARREL_IRON.get(),
                HbmBlocks.BARREL_STEEL.get(),
                HbmBlocks.BARREL_TCALLOY.get(),
                HbmBlocks.BARREL_ANTIMATTER.get()
            ).build(null)
        );

    private HbmBlockEntityTypes() {
    }
}
