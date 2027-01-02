package com.hbm.registry;

import com.hbm.machine.LargeTankKind;
import com.hbm.menu.ArcFurnaceMenu;
import com.hbm.menu.BalefireBombMenu;
import com.hbm.menu.BoxcarsBookMenu;
import com.hbm.menu.ColliderMenu;
import com.hbm.menu.CombinationOvenMenu;
import com.hbm.menu.CrateTungstenMenu;
import com.hbm.menu.CustomLauncherMenu;
import com.hbm.menu.FactoryMenu;
import com.hbm.menu.FusionReactorMenu;
import com.hbm.menu.IronFurnaceMenu;
import com.hbm.menu.KeyForgeMenu;
import com.hbm.menu.LargeReactorMenu;
import com.hbm.menu.LaunchPadMenu;
import com.hbm.menu.MicrowaveMenu;
import com.hbm.menu.MissileAssemblyMenu;
import com.hbm.menu.ModularBombMenu;
import com.hbm.menu.MultiPurposeBombMenu;
import com.hbm.menu.NuclearFurnaceMenu;
import com.hbm.menu.PlasmaHeaterMenu;
import com.hbm.menu.RadarMenu;
import com.hbm.menu.RadiationEngineMenu;
import com.hbm.menu.ReactorControlMenu;
import com.hbm.menu.SafeReactorMenu;
import com.hbm.menu.SatelliteDockMenu;
import com.hbm.menu.SatelliteLinkerMenu;
import com.hbm.menu.SirenMenu;
import com.hbm.menu.SmallReactorMenu;
import com.hbm.menu.SoyuzCapsuleMenu;
import com.hbm.menu.SoyuzLauncherMenu;
import com.hbm.menu.SteelFurnaceMenu;
import com.hbm.menu.TurbofanMenu;
import com.hbm.menu.TurretChipLinkerMenu;
import com.hbm.menu.TurretMenu;
import com.hbm.HbmNuclearTech;
import com.hbm.menu.AnvilMenu;
import com.hbm.menu.ArcWelderMenu;
import com.hbm.menu.AssemblerMenu;
import com.hbm.menu.BatteryStorageMenu;
import com.hbm.menu.BlastFurnaceMenu;
import com.hbm.menu.BoilerMenu;
import com.hbm.menu.BreederMenu;
import com.hbm.menu.BurnerPressMenu;
import com.hbm.menu.CentrifugeMenu;
import com.hbm.menu.ChemicalPlantMenu;
import com.hbm.menu.CokerMenu;
import com.hbm.menu.CombustionGeneratorMenu;
import com.hbm.menu.CrateDeshMenu;
import com.hbm.menu.CrateIronMenu;
import com.hbm.menu.CrateSteelMenu;
import com.hbm.menu.CrucibleMenu;
import com.hbm.menu.CrystallizerMenu;
import com.hbm.menu.CyclotronMenu;
import com.hbm.menu.DieselGeneratorMenu;
import com.hbm.menu.ElectricFurnaceMenu;
import com.hbm.menu.ElectricPressMenu;
import com.hbm.menu.FluidBarrelMenu;
import com.hbm.menu.FluidTankMenu;
import com.hbm.menu.FrackingTowerMenu;
import com.hbm.menu.FreeElectronLaserMenu;
import com.hbm.menu.GasCentrifugeMenu;
import com.hbm.menu.GasFlareMenu;
import com.hbm.menu.LiquidConverterMenu;
import com.hbm.menu.MixerMenu;
import com.hbm.menu.NuclearBombMenu;
import com.hbm.menu.OilDrillMenu;
import com.hbm.menu.RTGFurnaceMenu;
import com.hbm.menu.RTGMenu;
import com.hbm.menu.RadialEngineMenu;
import com.hbm.menu.RefineryMenu;
import com.hbm.menu.SafeMenu;
import com.hbm.menu.ShredderMenu;
import com.hbm.menu.SilexMenu;
import com.hbm.menu.SolderingStationMenu;
import com.hbm.menu.StorageDrumMenu;
import com.hbm.menu.TransmutatorMenu;
import com.hbm.menu.TurbineMenu;
import com.hbm.menu.WasteDrumMenu;
import com.hbm.menu.WatzMenu;
import com.hbm.menu.darkfusion.DarkFusionCoreMenu;
import com.hbm.menu.darkfusion.DarkFusionEmitterMenu;
import com.hbm.menu.darkfusion.DarkFusionInjectorMenu;
import com.hbm.menu.darkfusion.DarkFusionReceiverMenu;
import com.hbm.menu.darkfusion.DarkFusionStabilizerMenu;
import com.hbm.menu.heater.FireboxMenu;
import com.hbm.menu.heater.HeatExchangerMenu;
import com.hbm.menu.heater.OilburnerMenu;
import com.hbm.menu.heater.RadioThermalHeaterMenu;
import com.hbm.menu.rbmk.RBMKBoilerMenu;
import com.hbm.menu.rbmk.RBMKConsoleMenu;
import com.hbm.menu.rbmk.RBMKControlMenu;
import com.hbm.menu.rbmk.RBMKFuelRodMenu;
import com.hbm.menu.rbmk.RBMKOutgasserMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class HbmMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
        DeferredRegister.create(Registries.MENU, HbmNuclearTech.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<CrateIronMenu>> CRATE_IRON =
        MENU_TYPES.register("crate_iron", () -> new MenuType<>(CrateIronMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CrateDeshMenu>> CRATE_DESH =
        MENU_TYPES.register("crate_desh", () -> new MenuType<>(CrateDeshMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CrateSteelMenu>> CRATE_STEEL =
        MENU_TYPES.register("crate_steel", () -> new MenuType<>(CrateSteelMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<SafeMenu>> SAFE =
        MENU_TYPES.register("safe", () -> new MenuType<>(SafeMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<BurnerPressMenu>> MACHINE_PRESS =
        MENU_TYPES.register("machine_press", () -> new MenuType<>(BurnerPressMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<ElectricPressMenu>> MACHINE_EPRESS =
        MENU_TYPES.register("machine_epress", () -> new MenuType<>(ElectricPressMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<ElectricFurnaceMenu>> MACHINE_ELECTRIC_FURNACE =
        MENU_TYPES.register("machine_electric_furnace", () -> new MenuType<>(ElectricFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<BatteryStorageMenu>> MACHINE_BATTERY =
        MENU_TYPES.register("machine_battery", () -> IMenuTypeExtension.create(BatteryStorageMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ShredderMenu>> MACHINE_SHREDDER =
        MENU_TYPES.register("machine_shredder", () -> new MenuType<>(ShredderMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<TurretMenu>> TURRET =
        MENU_TYPES.register("turret", () -> IMenuTypeExtension.create(TurretMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<FluidBarrelMenu>> BARREL =
        MENU_TYPES.register("barrel", () -> IMenuTypeExtension.create(FluidBarrelMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<RBMKFuelRodMenu>> RBMK_ROD =
        MENU_TYPES.register("rbmk_rod", () -> new MenuType<>(RBMKFuelRodMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RBMKControlMenu>> RBMK_CONTROL =
        MENU_TYPES.register("rbmk_control", () -> new MenuType<>(RBMKControlMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RBMKBoilerMenu>> RBMK_BOILER =
        MENU_TYPES.register("rbmk_boiler", () -> new MenuType<>(RBMKBoilerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RBMKConsoleMenu>> RBMK_CONSOLE =
        MENU_TYPES.register("rbmk_console", () -> IMenuTypeExtension.create(RBMKConsoleMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<BlastFurnaceMenu>> MACHINE_DIFURNACE =
        MENU_TYPES.register("machine_difurnace", () -> new MenuType<>(BlastFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<AssemblerMenu>> MACHINE_ASSEMBLER =
        MENU_TYPES.register("machine_assembler", () -> new MenuType<>(AssemblerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<ChemicalPlantMenu>> MACHINE_CHEMPLANT =
        MENU_TYPES.register("machine_chemplant", () -> new MenuType<>(ChemicalPlantMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CentrifugeMenu>> MACHINE_CENTRIFUGE =
        MENU_TYPES.register("machine_centrifuge", () -> new MenuType<>(CentrifugeMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<GasCentrifugeMenu>> MACHINE_GASCENT =
        MENU_TYPES.register("machine_gascent", () -> new MenuType<>(GasCentrifugeMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CyclotronMenu>> MACHINE_CYCLOTRON =
        MENU_TYPES.register("machine_cyclotron", () -> new MenuType<>(CyclotronMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<TransmutatorMenu>> MACHINE_TRANSMUTATOR =
        MENU_TYPES.register("machine_schrabidium_transmutator", () -> new MenuType<>(TransmutatorMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<BreederMenu>> MACHINE_REACTOR =
        MENU_TYPES.register("machine_reactor", () -> new MenuType<>(BreederMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<WasteDrumMenu>> MACHINE_WASTE_DRUM =
        MENU_TYPES.register("machine_waste_drum", () -> new MenuType<>(WasteDrumMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<StorageDrumMenu>> MACHINE_STORAGE_DRUM =
        MENU_TYPES.register("machine_storage_drum", () -> new MenuType<>(StorageDrumMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<SilexMenu>> MACHINE_SILEX =
        MENU_TYPES.register("machine_silex", () -> new MenuType<>(SilexMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<FreeElectronLaserMenu>> MACHINE_FEL =
        MENU_TYPES.register("machine_fel", () -> new MenuType<>(FreeElectronLaserMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RBMKOutgasserMenu>> RBMK_OUTGASSER =
        MENU_TYPES.register("rbmk_outgasser", () -> new MenuType<>(RBMKOutgasserMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CrystallizerMenu>> MACHINE_CRYSTALLIZER =
        MENU_TYPES.register("machine_crystallizer", () -> new MenuType<>(CrystallizerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<TurbineMenu>> MACHINE_TURBINE =
        MENU_TYPES.register("machine_turbine", () -> new MenuType<>((id, inventory) -> new TurbineMenu(TurbineMenu.Kind.SMALL, id, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<TurbineMenu>> MACHINE_LARGE_TURBINE =
        MENU_TYPES.register("machine_large_turbine", () -> new MenuType<>((id, inventory) -> new TurbineMenu(TurbineMenu.Kind.LARGE, id, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<FluidTankMenu>> MACHINE_FLUIDTANK =
        MENU_TYPES.register("machine_fluidtank", () -> new MenuType<>((containerId, inventory) -> new FluidTankMenu(LargeTankKind.FLUIDTANK, containerId, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CombustionGeneratorMenu>> MACHINE_COAL =
        MENU_TYPES.register("machine_coal_off", () -> new MenuType<>(CombustionGeneratorMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<DieselGeneratorMenu>> MACHINE_DIESEL =
        MENU_TYPES.register("machine_diesel", () -> new MenuType<>(DieselGeneratorMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RadialEngineMenu>> MACHINE_SELENIUM =
        MENU_TYPES.register("machine_selenium", () -> new MenuType<>(RadialEngineMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<LaunchPadMenu>> LAUNCH_PAD =
        MENU_TYPES.register("launch_pad", () -> new MenuType<>(LaunchPadMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RTGMenu>> MACHINE_RTG_GREY =
        MENU_TYPES.register("machine_rtg_grey", () -> new MenuType<>(RTGMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RTGFurnaceMenu>> MACHINE_RTG_FURNACE =
        MENU_TYPES.register("machine_rtg_furnace_off", () -> new MenuType<>(RTGFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<BoilerMenu>> MACHINE_BOILER_RTG =
        MENU_TYPES.register("machine_boiler_rtg_off", () -> new MenuType<>((id, inventory) -> new BoilerMenu(BoilerMenu.Kind.RTG, id, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RefineryMenu>> MACHINE_VACUUM_DISTILL =
        MENU_TYPES.register("machine_vacuum_distill", () -> new MenuType<>((id, inventory) -> new RefineryMenu(RefineryMenu.Kind.VACUUM_DISTILLERY, id, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RefineryMenu>> MACHINE_CATALYTIC_REFORMER =
        MENU_TYPES.register("machine_catalytic_reformer", () -> new MenuType<>((id, inventory) -> new RefineryMenu(RefineryMenu.Kind.CATALYTIC_REFORMER, id, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RefineryMenu>> MACHINE_HYDROTREATER =
        MENU_TYPES.register("machine_hydrotreater", () -> new MenuType<>((id, inventory) -> new RefineryMenu(RefineryMenu.Kind.HYDROTREATER, id, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CokerMenu>> MACHINE_COKER =
        MENU_TYPES.register("machine_coker", () -> new MenuType<>(CokerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CombinationOvenMenu>> FURNACE_COMBINATION =
        MENU_TYPES.register("furnace_combination", () -> new MenuType<>(CombinationOvenMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<FusionReactorMenu>> ITER =
        MENU_TYPES.register("iter", () -> new MenuType<>(FusionReactorMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<PlasmaHeaterMenu>> PLASMA_HEATER =
        MENU_TYPES.register("plasma_heater", () -> new MenuType<>(PlasmaHeaterMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<DarkFusionCoreMenu>> DFC_CORE =
        MENU_TYPES.register("dfc_core", () -> new MenuType<>(DarkFusionCoreMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<DarkFusionEmitterMenu>> DFC_EMITTER =
        MENU_TYPES.register("dfc_emitter", () -> new MenuType<>(DarkFusionEmitterMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<DarkFusionInjectorMenu>> DFC_INJECTOR =
        MENU_TYPES.register("dfc_injector", () -> new MenuType<>(DarkFusionInjectorMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<DarkFusionReceiverMenu>> DFC_RECEIVER =
        MENU_TYPES.register("dfc_receiver", () -> new MenuType<>(DarkFusionReceiverMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<DarkFusionStabilizerMenu>> DFC_STABILIZER =
        MENU_TYPES.register("dfc_stabilizer", () -> new MenuType<>(DarkFusionStabilizerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CrateTungstenMenu>> CRATE_TUNGSTEN =
        MENU_TYPES.register("crate_tungsten", () -> new MenuType<>(CrateTungstenMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<ColliderMenu>> HADRON =
        MENU_TYPES.register("hadron", () -> new MenuType<>(ColliderMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<SafeReactorMenu>> FWATZ =
        MENU_TYPES.register("fwatz", () -> new MenuType<>(SafeReactorMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<BoxcarsBookMenu>> BOOK_OF_BOXCARS =
        MENU_TYPES.register("book_of_boxcars", () -> new MenuType<>(BoxcarsBookMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<KeyForgeMenu>> MACHINE_KEYFORGE =
        MENU_TYPES.register("machine_keyforge", () -> new MenuType<>(KeyForgeMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<SirenMenu>> MACHINE_SIREN =
        MENU_TYPES.register("machine_siren", () -> new MenuType<>(SirenMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CustomLauncherMenu>> CUSTOM_LAUNCHER =
        MENU_TYPES.register("custom_launcher", () -> new MenuType<>(CustomLauncherMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<MissileAssemblyMenu>> MACHINE_MISSILE_ASSEMBLY =
        MENU_TYPES.register("machine_missile_assembly", () -> new MenuType<>(MissileAssemblyMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<WatzMenu>> WATZ =
        MENU_TYPES.register("watz", () -> new MenuType<>(WatzMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<SatelliteLinkerMenu>> MACHINE_SATLINKER =
        MENU_TYPES.register("machine_satlinker", () -> new MenuType<>(SatelliteLinkerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RadarMenu>> MACHINE_RADAR =
        MENU_TYPES.register("machine_radar", () -> new MenuType<>(RadarMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<SatelliteDockMenu>> SAT_DOCK =
        MENU_TYPES.register("sat_dock", () -> new MenuType<>(SatelliteDockMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<SoyuzLauncherMenu>> SOYUZ_LAUNCHER =
        MENU_TYPES.register("soyuz_launcher", () -> new MenuType<>(SoyuzLauncherMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<SoyuzCapsuleMenu>> SOYUZ_CAPSULE =
        MENU_TYPES.register("soyuz_capsule", () -> new MenuType<>(SoyuzCapsuleMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<SmallReactorMenu>> MACHINE_REACTOR_SMALL =
        MENU_TYPES.register("machine_reactor_small", () -> new MenuType<>(SmallReactorMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<LargeReactorMenu>> REACTOR_COMPUTER =
        MENU_TYPES.register("reactor_computer", () -> new MenuType<>(LargeReactorMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<ReactorControlMenu>> MACHINE_CONTROLLER =
        MENU_TYPES.register("machine_controller", () -> new MenuType<>(ReactorControlMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<FactoryMenu>> FACTORY_TITANIUM =
        MENU_TYPES.register("factory_titanium", () -> new MenuType<>(FactoryMenu::titanium, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<FactoryMenu>> FACTORY_ADVANCED =
        MENU_TYPES.register("factory_advanced", () -> new MenuType<>(FactoryMenu::advanced, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<IronFurnaceMenu>> FURNACE_IRON =
        MENU_TYPES.register("furnace_iron", () -> new MenuType<>(IronFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<SteelFurnaceMenu>> FURNACE_STEEL =
        MENU_TYPES.register("furnace_steel", () -> new MenuType<>(SteelFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<NuclearFurnaceMenu>> MACHINE_NUKE_FURNACE =
        MENU_TYPES.register("machine_nuke_furnace", () -> new MenuType<>(NuclearFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<ArcFurnaceMenu>> MACHINE_ARC_FURNACE =
        MENU_TYPES.register("machine_arc_furnace", () -> new MenuType<>(ArcFurnaceMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<MicrowaveMenu>> MACHINE_MICROWAVE =
        MENU_TYPES.register("machine_microwave", () -> new MenuType<>(MicrowaveMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<TurbofanMenu>> MACHINE_TURBOFAN =
        MENU_TYPES.register("machine_turbofan", () -> new MenuType<>(TurbofanMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RadiationEngineMenu>> MACHINE_RADGEN =
        MENU_TYPES.register("machine_radgen", () -> new MenuType<>(RadiationEngineMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<FluidTankMenu>> MACHINE_BAT9000 =
        MENU_TYPES.register("machine_bat9000", () -> new MenuType<>((containerId, inventory) -> new FluidTankMenu(LargeTankKind.BAT9000, containerId, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<FluidTankMenu>> MACHINE_ORBUS =
        MENU_TYPES.register("machine_orbus", () -> new MenuType<>((containerId, inventory) -> new FluidTankMenu(LargeTankKind.ORBUS, containerId, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<ModularBombMenu>> NUKE_CUSTOM =
        MENU_TYPES.register("nuke_custom", () -> new MenuType<>(ModularBombMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<BalefireBombMenu>> NUKE_FSTBMB =
        MENU_TYPES.register("nuke_fstbmb", () -> new MenuType<>(BalefireBombMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<MultiPurposeBombMenu>> BOMB_MULTI =
        MENU_TYPES.register("bomb_multi", () -> new MenuType<>(MultiPurposeBombMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<TurretChipLinkerMenu>> MACHINE_TELELINKER =
        MENU_TYPES.register("machine_telelinker", () -> new MenuType<>(TurretChipLinkerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<LiquidConverterMenu>> MACHINE_LIQUEFACTOR =
        MENU_TYPES.register("machine_liquefactor", () -> new MenuType<>((id, inventory) -> new LiquidConverterMenu(LiquidConverterMenu.Kind.LIQUEFACTOR, id, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<LiquidConverterMenu>> MACHINE_SOLIDIFIER =
        MENU_TYPES.register("machine_solidifier", () -> new MenuType<>((id, inventory) -> new LiquidConverterMenu(LiquidConverterMenu.Kind.SOLIDIFIER, id, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<MixerMenu>> MACHINE_MIXER =
        MENU_TYPES.register("machine_mixer", () -> new MenuType<>(MixerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<FrackingTowerMenu>> MACHINE_FRACKING_TOWER =
        MENU_TYPES.register("machine_fracking_tower", () -> new MenuType<>(FrackingTowerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<NuclearBombMenu>> NUCLEAR_BOMB =
        MENU_TYPES.register("nuclear_bomb", () -> IMenuTypeExtension.create(NuclearBombMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<ArcWelderMenu>> MACHINE_ARC_WELDER =
        MENU_TYPES.register("machine_arc_welder", () -> new MenuType<>(ArcWelderMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<SolderingStationMenu>> MACHINE_SOLDERING_STATION =
        MENU_TYPES.register("machine_soldering_station", () -> new MenuType<>(SolderingStationMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<OilDrillMenu>> OIL_DRILL =
        MENU_TYPES.register("oil_drill", () -> new MenuType<>(OilDrillMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RefineryMenu>> MACHINE_REFINERY =
        MENU_TYPES.register("machine_refinery", () -> new MenuType<>((id, inventory) -> new RefineryMenu(RefineryMenu.Kind.REFINERY, id, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<GasFlareMenu>> MACHINE_FLARE =
        MENU_TYPES.register("machine_flare", () -> new MenuType<>(GasFlareMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<CrucibleMenu>> MACHINE_CRUCIBLE =
        MENU_TYPES.register("machine_crucible", () -> IMenuTypeExtension.create(CrucibleMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<FireboxMenu>> HEATER_FIREBOX =
        MENU_TYPES.register("heater_firebox", () -> new MenuType<>(FireboxMenu::firebox, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<FireboxMenu>> HEATER_OVEN =
        MENU_TYPES.register("heater_oven", () -> new MenuType<>(FireboxMenu::oven, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<OilburnerMenu>> HEATER_OILBURNER =
        MENU_TYPES.register("heater_oilburner", () -> new MenuType<>(OilburnerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<HeatExchangerMenu>> HEATER_HEATEX =
        MENU_TYPES.register("heater_heatex", () -> new MenuType<>(HeatExchangerMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<RadioThermalHeaterMenu>> HEATER_RT =
        MENU_TYPES.register("heater_rt", () -> new MenuType<>(RadioThermalHeaterMenu::new, FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<AnvilMenu>> ANVIL =
        MENU_TYPES.register("anvil", () -> IMenuTypeExtension.create(AnvilMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<BoilerMenu>> MACHINE_BOILER =
        MENU_TYPES.register("machine_boiler", () -> new MenuType<>((containerId, inventory) -> new BoilerMenu(BoilerMenu.Kind.FUEL, containerId, inventory), FeatureFlags.DEFAULT_FLAGS));
    public static final DeferredHolder<MenuType<?>, MenuType<BoilerMenu>> MACHINE_BOILER_ELECTRIC =
        MENU_TYPES.register("machine_boiler_electric", () -> new MenuType<>((containerId, inventory) -> new BoilerMenu(BoilerMenu.Kind.ELECTRIC, containerId, inventory), FeatureFlags.DEFAULT_FLAGS));

    private HbmMenuTypes() {
    }
}
