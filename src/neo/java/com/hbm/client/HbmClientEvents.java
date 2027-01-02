package com.hbm.client;

import com.hbm.block.GlyphBrickBlock;
import com.hbm.client.armor.ArmorMeshLayer;
import com.hbm.client.armor.ArmorModels;
import com.hbm.client.model.ModelAnimation;
import com.hbm.client.particle.CollisionParticle;
import com.hbm.client.renderer.BallsOTronRenderer;
import com.hbm.client.renderer.DuckRenderer;
import com.hbm.client.renderer.FBIAgentRenderer;
import com.hbm.client.renderer.HunterChopperRenderer;
import com.hbm.client.renderer.MartianShipRenderer;
import com.hbm.client.renderer.MaskManRenderer;
import com.hbm.client.renderer.RadiationBeastRenderer;
import com.hbm.client.renderer.TeslaCrabRenderer;
import com.hbm.client.renderer.ThermonuclearCatRenderer;
import com.hbm.client.renderer.blockentity.BalefireBombRenderer;
import com.hbm.client.renderer.blockentity.BigTankRenderer;
import com.hbm.client.renderer.blockentity.CustomLauncherRenderer;
import com.hbm.client.renderer.blockentity.DarkFusionComponentRenderer;
import com.hbm.client.renderer.blockentity.DarkFusionCoreRenderer;
import com.hbm.client.renderer.blockentity.DemonLampRenderer;
import com.hbm.client.renderer.blockentity.DudRenderer;
import com.hbm.client.renderer.blockentity.FusionReactorRenderer;
import com.hbm.client.renderer.blockentity.IronFurnaceRenderer;
import com.hbm.client.renderer.blockentity.LargeDoorRenderer;
import com.hbm.client.renderer.blockentity.MachineItemRenderer;
import com.hbm.client.renderer.blockentity.MagneticTankRenderer;
import com.hbm.client.renderer.blockentity.MicrowaveRenderer;
import com.hbm.client.renderer.blockentity.MissileAssemblyRenderer;
import com.hbm.client.renderer.blockentity.ModularBombRenderer;
import com.hbm.client.renderer.blockentity.MultiPurposeBombRenderer;
import com.hbm.client.renderer.blockentity.PlasmaHeaterRenderer;
import com.hbm.client.renderer.blockentity.PylonRenderer;
import com.hbm.client.renderer.blockentity.RadarRenderer;
import com.hbm.client.renderer.blockentity.RadiationEngineRenderer;
import com.hbm.client.renderer.blockentity.SafeCoreRenderer;
import com.hbm.client.renderer.blockentity.SatelliteDockRenderer;
import com.hbm.client.renderer.blockentity.SmallReactorRenderer;
import com.hbm.client.renderer.blockentity.SolarMirrorRenderer;
import com.hbm.client.renderer.blockentity.SoyuzCapsuleBlockRenderer;
import com.hbm.client.renderer.blockentity.SoyuzLauncherRenderer;
import com.hbm.client.renderer.blockentity.SpinnyLightRenderer;
import com.hbm.client.renderer.blockentity.StructureCoreRenderer;
import com.hbm.client.renderer.blockentity.TeslaCoilRenderer;
import com.hbm.client.renderer.blockentity.TurbofanRenderer;
import com.hbm.client.renderer.effect.FallingSatelliteRenderer;
import com.hbm.client.renderer.effect.OrbitalStrikeRenderer;
import com.hbm.client.renderer.effect.PoisonCloudRenderer;
import com.hbm.client.renderer.effect.SatelliteImpactRenderer;
import com.hbm.client.renderer.item.LargeDoorItemRenderer;
import com.hbm.client.renderer.item.MissileItemRenderer;
import com.hbm.client.renderer.item.SpaceflightItemRenderer;
import com.hbm.client.renderer.projectile.BomberRenderer;
import com.hbm.client.renderer.projectile.BombletRenderer;
import com.hbm.client.renderer.projectile.CargoRocketRenderer;
import com.hbm.client.renderer.projectile.CarrierRocketRenderer;
import com.hbm.client.renderer.projectile.ChopperMineRenderer;
import com.hbm.client.renderer.projectile.DeliveryRocketRenderer;
import com.hbm.client.renderer.projectile.FallingNukeRenderer;
import com.hbm.client.renderer.projectile.FireworkLetterRenderer;
import com.hbm.client.renderer.projectile.MeteorRenderer;
import com.hbm.client.renderer.projectile.MissileRenderer;
import com.hbm.client.renderer.blockentity.LaunchPadRenderer;
import com.hbm.client.renderer.projectile.RocketBoosterRenderer;
import com.hbm.client.renderer.projectile.SoyuzCapsuleRenderer;
import com.hbm.client.renderer.projectile.SoyuzRenderer;
import com.hbm.client.screen.ArcFurnaceScreen;
import com.hbm.client.screen.BalefireBombScreen;
import com.hbm.client.screen.BoxcarsBookScreen;
import com.hbm.client.screen.ColliderScreen;
import com.hbm.client.screen.CombinationOvenScreen;
import com.hbm.client.screen.CrateTungstenScreen;
import com.hbm.client.screen.CustomLauncherScreen;
import com.hbm.client.screen.FactoryScreen;
import com.hbm.client.screen.FusionReactorScreen;
import com.hbm.client.screen.IronFurnaceScreen;
import com.hbm.client.screen.KeyForgeScreen;
import com.hbm.client.screen.LargeReactorScreen;
import com.hbm.client.screen.LaunchPadScreen;
import com.hbm.HbmNuclearTech;
import com.hbm.client.model.CyberCrabModel;
import com.hbm.client.model.ObjModel;
import com.hbm.client.renderer.blockentity.TurretRenderer;
import com.hbm.client.renderer.item.GunRenderer;
import com.hbm.client.renderer.item.LaunchPadItemRenderer;
import com.hbm.client.renderer.item.TurretItemRenderer;
import com.hbm.client.screen.MicrowaveScreen;
import com.hbm.client.screen.MissileAssemblyScreen;
import com.hbm.client.screen.ModularBombScreen;
import com.hbm.client.screen.MultiPurposeBombScreen;
import com.hbm.client.screen.NuclearFurnaceScreen;
import com.hbm.client.screen.PlasmaHeaterScreen;
import com.hbm.client.screen.RadarScreen;
import com.hbm.client.screen.RadiationEngineScreen;
import com.hbm.client.screen.ReactorControlScreen;
import com.hbm.client.screen.SafeReactorScreen;
import com.hbm.client.screen.SatelliteDockScreen;
import com.hbm.client.screen.SatelliteLinkerScreen;
import com.hbm.client.screen.SirenScreen;
import com.hbm.client.screen.SmallReactorScreen;
import com.hbm.client.screen.SoyuzCapsuleScreen;
import com.hbm.client.screen.SoyuzLauncherScreen;
import com.hbm.client.screen.SteelFurnaceScreen;
import com.hbm.client.screen.TurbofanScreen;
import com.hbm.client.screen.TurretChipLinkerScreen;
import com.hbm.client.screen.TurretScreen;
import com.hbm.client.overlay.HbmGuiLayers;
import com.hbm.client.particle.CoolingTowerParticle;
import com.hbm.client.renderer.CyberCrabRenderer;
import com.hbm.client.renderer.GlowingOneRenderer;
import com.hbm.client.renderer.NuclearCreeperRenderer;
import com.hbm.client.renderer.TaintedCreeperRenderer;
import com.hbm.client.renderer.blockentity.ArcWelderRenderer;
import com.hbm.client.renderer.blockentity.AssemblerRenderer;
import com.hbm.client.renderer.blockentity.BreederRenderer;
import com.hbm.client.renderer.blockentity.ChemicalPlantRenderer;
import com.hbm.client.renderer.blockentity.CrucibleRenderer;
import com.hbm.client.renderer.blockentity.CrystallizerRenderer;
import com.hbm.client.renderer.blockentity.CyclotronRenderer;
import com.hbm.client.renderer.blockentity.FireboxRenderer;
import com.hbm.client.renderer.blockentity.FluidBarrelBlockEntityRenderer;
import com.hbm.client.renderer.blockentity.FluidTankRenderer;
import com.hbm.client.renderer.blockentity.FluidVesselRenderer;
import com.hbm.client.renderer.blockentity.FoundryChannelRenderer;
import com.hbm.client.renderer.blockentity.FoundryMoldRenderer;
import com.hbm.client.renderer.blockentity.FoundryOutletRenderer;
import com.hbm.client.renderer.blockentity.FrackingTowerRenderer;
import com.hbm.client.renderer.blockentity.FreeElectronLaserRenderer;
import com.hbm.client.renderer.blockentity.IsotopeCellRenderer;
import com.hbm.client.renderer.blockentity.LargeTurbineRenderer;
import com.hbm.client.renderer.blockentity.LeviathanTurbineRenderer;
import com.hbm.client.renderer.blockentity.NuclearBombRenderer;
import com.hbm.client.renderer.blockentity.PoweredCondenserRenderer;
import com.hbm.client.renderer.blockentity.PressBlockEntityRenderer;
import com.hbm.client.renderer.blockentity.PumpjackRenderer;
import com.hbm.client.renderer.blockentity.RBMKControlRodRenderer;
import com.hbm.client.renderer.blockentity.RadialEngineRenderer;
import com.hbm.client.renderer.blockentity.SolderingStationRenderer;
import com.hbm.client.renderer.blockentity.StaticMachineRenderer;
import com.hbm.client.renderer.effect.BlackHoleRenderer;
import com.hbm.client.renderer.effect.EnergySphereRenderer;
import com.hbm.client.renderer.effect.FalloutRenderer;
import com.hbm.client.renderer.effect.MushroomCloudRenderer;
import com.hbm.client.screen.AnvilScreen;
import com.hbm.client.screen.ArcWelderScreen;
import com.hbm.client.screen.AssemblerScreen;
import com.hbm.client.screen.BatteryStorageScreen;
import com.hbm.client.screen.BlastFurnaceScreen;
import com.hbm.client.screen.BoilerScreen;
import com.hbm.client.screen.BreederScreen;
import com.hbm.client.screen.BurnerPressScreen;
import com.hbm.client.screen.CentrifugeScreen;
import com.hbm.client.screen.ChemicalPlantScreen;
import com.hbm.client.screen.CokerScreen;
import com.hbm.client.screen.CombustionGeneratorScreen;
import com.hbm.client.screen.CrateDeshScreen;
import com.hbm.client.screen.CrateIronScreen;
import com.hbm.client.screen.CrateSteelScreen;
import com.hbm.client.screen.CrucibleScreen;
import com.hbm.client.screen.CrystallizerScreen;
import com.hbm.client.screen.CyclotronScreen;
import com.hbm.client.screen.DieselGeneratorScreen;
import com.hbm.client.screen.ElectricFurnaceScreen;
import com.hbm.client.screen.ElectricPressScreen;
import com.hbm.client.screen.FluidBarrelScreen;
import com.hbm.client.screen.FluidTankScreen;
import com.hbm.client.screen.FrackingTowerScreen;
import com.hbm.client.screen.FreeElectronLaserScreen;
import com.hbm.client.screen.GasCentrifugeScreen;
import com.hbm.client.screen.GasFlareScreen;
import com.hbm.client.screen.LiquidConverterScreen;
import com.hbm.client.screen.MixerScreen;
import com.hbm.client.screen.NuclearBombScreen;
import com.hbm.client.screen.OilDrillScreen;
import com.hbm.client.screen.RTGFurnaceScreen;
import com.hbm.client.screen.RTGScreen;
import com.hbm.client.screen.RadialEngineScreen;
import com.hbm.client.screen.RefineryScreen;
import com.hbm.client.screen.SafeScreen;
import com.hbm.client.screen.ShredderScreen;
import com.hbm.client.screen.SilexScreen;
import com.hbm.client.screen.SolderingStationScreen;
import com.hbm.client.screen.StorageDrumScreen;
import com.hbm.client.screen.TransmutatorScreen;
import com.hbm.client.screen.TurbineScreen;
import com.hbm.client.screen.WasteDrumScreen;
import com.hbm.client.screen.WatzScreen;
import com.hbm.client.screen.darkfusion.DarkFusionCoreScreen;
import com.hbm.client.screen.darkfusion.DarkFusionEmitterScreen;
import com.hbm.client.screen.darkfusion.DarkFusionInjectorScreen;
import com.hbm.client.screen.darkfusion.DarkFusionReceiverScreen;
import com.hbm.client.screen.darkfusion.DarkFusionStabilizerScreen;
import com.hbm.client.screen.heater.FireboxScreen;
import com.hbm.client.screen.heater.HeatExchangerScreen;
import com.hbm.client.screen.heater.OilburnerScreen;
import com.hbm.client.screen.heater.RadioThermalHeaterScreen;
import com.hbm.client.screen.rbmk.RBMKBoilerScreen;
import com.hbm.client.screen.rbmk.RBMKConsoleScreen;
import com.hbm.client.screen.rbmk.RBMKControlScreen;
import com.hbm.client.screen.rbmk.RBMKFuelRodScreen;
import com.hbm.client.screen.rbmk.RBMKOutgasserScreen;
import com.hbm.client.state.HbmClientState;
import com.hbm.client.state.SatelliteLink;
import com.hbm.entity.mob.QuackosEntity;
import com.hbm.foundry.Metal;
import com.hbm.item.HotItem;
import com.hbm.item.ScrapsItem;
import com.hbm.item.SirenTrackItem;
import com.hbm.item.rbmk.RBMKPelletItem;
import com.hbm.menu.OilDrillMenu;
import com.hbm.recipe.FoundryRecipes;
import com.hbm.client.renderer.projectile.BulletRenderer;
import com.hbm.client.renderer.projectile.FallingStructureRenderer;
import com.hbm.client.renderer.projectile.GrenadeRenderer;
import com.hbm.item.PolaroidItem;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmFluidItems;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmMenuTypes;
import com.hbm.registry.HbmParticleTypes;
import com.hbm.registry.HbmRBMKBlocks;
import com.hbm.registry.HbmRBMKItems;

import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.world.level.ItemLike;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.Level;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

public final class HbmClientEvents {
    private HbmClientEvents() {
    }

    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_GLOWING_ONE.get(), GlowingOneRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_NUCLEAR_CREEPER.get(), NuclearCreeperRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_TAINTED_CREEPER.get(), TaintedCreeperRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_CYBER_CRAB.get(), CyberCrabRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_TESLA_CRAB.get(), TeslaCrabRenderer::tesla);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_TAINT_CRAB.get(), TeslaCrabRenderer::taint);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_MASK_MAN.get(), MaskManRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_NTM_RADIATION_BLAZE.get(), RadiationBeastRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_NTM_FBI.get(), FBIAgentRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_FUCC_A_DUCC.get(), context -> new DuckRenderer(context, 1.0F));
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_ELDER_ONE.get(), context -> new DuckRenderer(context, QuackosEntity.SIZE));
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_THERMO_CAT.get(), ThermonuclearCatRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_GRENADE_GENERIC.get(), GrenadeRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.MISSILE.get(), MissileRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.POISON_CLOUD.get(), PoisonCloudRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.BOMBLET.get(), BombletRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.BOMBER.get(), BomberRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.METEOR.get(), MeteorRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.DELIVERY_ROCKET.get(), DeliveryRocketRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.VOLCANIC_BOMB.get(), context -> new ThrownItemRenderer<>(context, 1.0F, true));
        event.registerEntityRenderer(HbmEntityTypes.HEAT_WAVE.get(), NoopRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_AA_SHELL.get(), context -> new ThrownItemRenderer<>(context, 1.0F, false));
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_ROCKET.get(), context -> new ThrownItemRenderer<>(context, 1.0F, false));
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_FALLING_NUKE.get(), FallingNukeRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.FIREWORK_LETTER.get(), FireworkLetterRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.NUCLEAR_EXPLOSION.get(), NoopRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.BALEFIRE_EXPLOSION.get(), NoopRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.BURIED_FALLOUT.get(), NoopRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.FALLOUT.get(), FalloutRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.CARRIER_ROCKET.get(), CarrierRocketRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ROCKET_BOOSTER.get(), RocketBoosterRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.SOYUZ.get(), SoyuzRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.SOYUZ_CAPSULE.get(), SoyuzCapsuleRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.CARGO_ROCKET.get(), CargoRocketRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ORBITAL_STRIKE.get(), OrbitalStrikeRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.FALLING_SATELLITE.get(), FallingSatelliteRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.SATELLITE_IMPACT.get(), SatelliteImpactRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.BLACK_HOLE.get(), BlackHoleRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENERGY_SPHERE.get(), EnergySphereRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.MUSHROOM_CLOUD.get(), MushroomCloudRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.BULLET.get(), BulletRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.FALLING_STRUCTURE.get(), FallingStructureRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_CHOPPER_MINE.get(), ChopperMineRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_HUNTER_CHOPPER.get(), HunterChopperRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_NTM_UFO.get(), MartianShipRenderer::new);
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_BALLS_O_TRON.get(), context -> new BallsOTronRenderer<>(context, "head"));
        event.registerEntityRenderer(HbmEntityTypes.ENTITY_BALLS_O_TRON_SEG.get(), context -> new BallsOTronRenderer<>(context, "body"));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_PRESS.get(), PressBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_EPRESS.get(), PressBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.BARREL.get(), FluidBarrelBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_ASSEMBLER.get(), AssemblerRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_CHEMPLANT.get(), ChemicalPlantRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.TURRET.get(), TurretRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.LAUNCH_PAD.get(), LaunchPadRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_CENTRIFUGE.get(), context -> new StaticMachineRenderer<>("centrifuge", "centrifuge_new", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_GASCENT.get(), context -> new StaticMachineRenderer<>("centrifuge_gas", "centrifuge_gas", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_SOLDERING_STATION.get(), SolderingStationRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_ARC_WELDER.get(), ArcWelderRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.NUCLEAR_BOMB.get(), NuclearBombRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_FRACKING_TOWER.get(), FrackingTowerRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_MIXER.get(), context -> new FluidVesselRenderer<>("mixer", true, 1.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_SOLIDIFIER.get(), context -> new FluidVesselRenderer<>("solidifier", false, 1.25F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_LIQUEFACTOR.get(), context -> new FluidVesselRenderer<>("liquefactor", false, 1.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.FURNACE_COMBINATION.get(), context -> new StaticMachineRenderer<>("machines/combination_oven", "combination_oven", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.STRUCTURE_CORE.get(), StructureCoreRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.ITER.get(), FusionReactorRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.PLASMA_HEATER.get(), PlasmaHeaterRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.DFC_CORE.get(), DarkFusionCoreRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.DFC_EMITTER.get(), DarkFusionComponentRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.DFC_INJECTOR.get(), DarkFusionComponentRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.DFC_RECEIVER.get(), DarkFusionComponentRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.DFC_STABILIZER.get(), DarkFusionComponentRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.FWATZ_CORE.get(), SafeCoreRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.DUD.get(), DudRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.CUSTOM_LAUNCHER.get(), CustomLauncherRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_MISSILE_ASSEMBLY.get(), MissileAssemblyRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.PYLON.get(), context -> new PylonRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_SOLAR_BOILER.get(), context -> new StaticMachineRenderer<>("machines/solar_boiler", "Base", "solar_boiler", 90.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.SOLAR_MIRROR.get(), context -> new SolarMirrorRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.WATZ.get(), context -> new StaticMachineRenderer<>("machines/watz", "watz", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.WATZ_PUMP.get(), context -> new StaticMachineRenderer<>("machines/watz_pump", "watz_pump", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.LARGE_DOOR.get(), LargeDoorRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_RADAR.get(), RadarRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.SAT_DOCK.get(), SatelliteDockRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.SOYUZ_LAUNCHER.get(), SoyuzLauncherRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.SOYUZ_CAPSULE.get(), SoyuzCapsuleBlockRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_REACTOR_SMALL.get(), context -> new SmallReactorRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.FURNACE_STEEL.get(), context -> new StaticMachineRenderer<>("machines/furnace_steel", "furnace_steel", 90.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.FURNACE_IRON.get(), context -> new IronFurnaceRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_MICROWAVE.get(), context -> new MicrowaveRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_BAT9000.get(), context -> new BigTankRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_ORBUS.get(), context -> new MagneticTankRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_TURBOFAN.get(), context -> new TurbofanRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_RADGEN.get(), context -> new RadiationEngineRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.TESLA.get(), context -> new TeslaCoilRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.NUKE_CUSTOM.get(), context -> new ModularBombRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.NUKE_FSTBMB.get(), context -> new BalefireBombRenderer(context));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.BOMB_MULTI.get(), context -> new MultiPurposeBombRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.LAMP_DEMON.get(), context -> new DemonLampRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.SPINNY_LIGHT.get(), context -> new SpinnyLightRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_COKER.get(), context -> new StaticMachineRenderer<>("machines/coker", "coker", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_HYDROTREATER.get(), context -> new StaticMachineRenderer<>("machines/hydrotreater", "hydrotreater", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_CATALYTIC_REFORMER.get(), context -> new StaticMachineRenderer<>("machines/catalytic_reformer", "catalytic_reformer", 90.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_VACUUM_DISTILL.get(), context -> new StaticMachineRenderer<>("machines/vacuum_distill", "vacuum_distill", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.ISOTOPE_CELL.get(), IsotopeCellRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_SELENIUM.get(), RadialEngineRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_FLUIDTANK.get(), FluidTankRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_TOWER_LARGE.get(), context -> new StaticMachineRenderer<>("machines/tower_large", "tower_large", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_TOWER_SMALL.get(), context -> new StaticMachineRenderer<>("machines/tower_small", "tower_small", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_CONDENSER_POWERED.get(), PoweredCondenserRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_CHUNGUS.get(), LeviathanTurbineRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_LARGE_TURBINE.get(), LargeTurbineRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.HEAT_BOILER.get(), context -> new StaticMachineRenderer<>("machines/boiler", "boiler", 180.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_CYCLOTRON.get(), CyclotronRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_REACTOR.get(), context -> new BreederRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_SILEX.get(), context -> new StaticMachineRenderer<>("machines/silex", "silex", 90.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_FEL.get(), context -> new FreeElectronLaserRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_CRYSTALLIZER.get(), CrystallizerRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_PUMPJACK.get(), PumpjackRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_WELL.get(), context -> new StaticMachineRenderer<>("derrick", "derrick", 180.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_REFINERY.get(), context -> new StaticMachineRenderer<>("refinery", "refinery", 180.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_FLARE.get(), context -> new StaticMachineRenderer<>("machines/flare_stack", "flare_stack", 180.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_FRACTION_TOWER.get(), context -> new StaticMachineRenderer<>("machines/fraction_tower", "fraction_tower", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.FRACTION_SPACER.get(), context -> new StaticMachineRenderer<>("machines/fraction_spacer", "fraction_spacer", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_CATALYTIC_CRACKER.get(), context -> new StaticMachineRenderer<>("machines/cracking_tower", "cracking_tower", 90.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.HEATER_FIREBOX.get(), context -> FireboxRenderer.firebox());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.HEATER_OVEN.get(), context -> FireboxRenderer.oven());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.HEATER_ELECTRIC.get(), context -> new StaticMachineRenderer<>("machines/electric_heater", "electric_heater", 90.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.HEATER_OILBURNER.get(), context -> new StaticMachineRenderer<>("machines/oilburner", "oilburner", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.HEATER_HEATEX.get(), context -> new StaticMachineRenderer<>("machines/heatex", "heater_heatex", 90.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.HEATER_RT.get(), context -> new StaticMachineRenderer<>("machines/oilburner", "radiothermal", 0.0F));
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.MACHINE_CRUCIBLE.get(), context -> new CrucibleRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.FOUNDRY_MOLD.get(), FoundryMoldRenderer::new);
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.FOUNDRY_CHANNEL.get(), context -> new FoundryChannelRenderer());
        event.registerBlockEntityRenderer(HbmBlockEntityTypes.FOUNDRY_OUTLET.get(), context -> new FoundryOutletRenderer());
        event.registerBlockEntityRenderer(HbmRBMKBlocks.RBMK_CONTROL_BE.get(), RBMKControlRodRenderer::new);
    }

    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HunterChopperRenderer.LAYER, HunterChopperRenderer::createLayer);
        event.registerLayerDefinition(ChopperMineRenderer.LAYER, ChopperMineRenderer::createLayer);
        event.registerLayerDefinition(RadiationBeastRenderer.MASK, RadiationBeastRenderer::createMask);
        event.registerLayerDefinition(FBIAgentRenderer.LAYER, FBIAgentRenderer::createLayer);
        event.registerLayerDefinition(CyberCrabModel.LAYER_LOCATION, CyberCrabModel::createBodyLayer);
    }

    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        HbmGuiLayers.register(event);
    }

    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(HbmParticleTypes.COOLING_TOWER_SMALL.get(), sprites -> CoolingTowerParticle.provider(sprites, false));
        event.registerSpriteSet(HbmParticleTypes.COOLING_TOWER_LARGE.get(), sprites -> CoolingTowerParticle.provider(sprites, true));
        event.registerSpriteSet(HbmParticleTypes.COLLISION.get(), CollisionParticle::provider);
        event.registerSpriteSet(HbmParticleTypes.COKER_SMOKE.get(), CoolingTowerParticle::smokeProvider);
    }

    public static void addArmorLayers(EntityRenderersEvent.AddLayers event) {
        event.getSkins().forEach(skin -> addArmorLayer(event.getSkin(skin)));
        event.getEntityTypes().forEach(type -> addArmorLayer(event.getRenderer(type)));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addArmorLayer(Object renderer) {
        if (renderer instanceof LivingEntityRenderer living && living.getModel() instanceof HumanoidModel) {
            living.addLayer(new ArmorMeshLayer(living));
        }
    }

    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        HbmKeyMappings.register(event);
    }

    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(HbmMenuTypes.TURRET.get(), TurretScreen::new);
        event.register(HbmMenuTypes.LAUNCH_PAD.get(), LaunchPadScreen::new);
        event.register(HbmMenuTypes.CRATE_DESH.get(), CrateDeshScreen::new);
        event.register(HbmMenuTypes.CRATE_IRON.get(), CrateIronScreen::new);
        event.register(HbmMenuTypes.CRATE_STEEL.get(), CrateSteelScreen::new);
        event.register(HbmMenuTypes.SAFE.get(), SafeScreen::new);
        event.register(HbmMenuTypes.MACHINE_PRESS.get(), BurnerPressScreen::new);
        event.register(HbmMenuTypes.MACHINE_EPRESS.get(), ElectricPressScreen::new);
        event.register(HbmMenuTypes.MACHINE_ELECTRIC_FURNACE.get(), ElectricFurnaceScreen::new);
        event.register(HbmMenuTypes.MACHINE_BATTERY.get(), BatteryStorageScreen::new);
        event.register(HbmMenuTypes.MACHINE_SHREDDER.get(), ShredderScreen::new);
        event.register(HbmMenuTypes.MACHINE_DIFURNACE.get(), BlastFurnaceScreen::new);
        event.register(HbmMenuTypes.MACHINE_ASSEMBLER.get(), AssemblerScreen::new);
        event.register(HbmMenuTypes.MACHINE_CHEMPLANT.get(), ChemicalPlantScreen::new);
        event.register(HbmMenuTypes.MACHINE_CENTRIFUGE.get(), CentrifugeScreen::new);
        event.register(HbmMenuTypes.MACHINE_GASCENT.get(), GasCentrifugeScreen::new);
        event.register(HbmMenuTypes.MACHINE_SOLDERING_STATION.get(), SolderingStationScreen::new);
        event.register(HbmMenuTypes.MACHINE_ARC_WELDER.get(), ArcWelderScreen::new);
        event.register(HbmMenuTypes.NUCLEAR_BOMB.get(), NuclearBombScreen::new);
        event.register(HbmMenuTypes.MACHINE_FRACKING_TOWER.get(), FrackingTowerScreen::new);
        event.register(HbmMenuTypes.MACHINE_MIXER.get(), MixerScreen::new);
        event.register(HbmMenuTypes.MACHINE_SOLIDIFIER.get(), LiquidConverterScreen::new);
        event.register(HbmMenuTypes.MACHINE_LIQUEFACTOR.get(), LiquidConverterScreen::new);
        event.register(HbmMenuTypes.MACHINE_SATLINKER.get(), SatelliteLinkerScreen::new);
        event.register(HbmMenuTypes.MACHINE_RADAR.get(), RadarScreen::new);
        event.register(HbmMenuTypes.SAT_DOCK.get(), SatelliteDockScreen::new);
        event.register(HbmMenuTypes.SOYUZ_LAUNCHER.get(), SoyuzLauncherScreen::new);
        event.register(HbmMenuTypes.SOYUZ_CAPSULE.get(), SoyuzCapsuleScreen::new);
        event.register(HbmMenuTypes.MACHINE_REACTOR_SMALL.get(), SmallReactorScreen::new);
        event.register(HbmMenuTypes.REACTOR_COMPUTER.get(), LargeReactorScreen::new);
        event.register(HbmMenuTypes.MACHINE_CONTROLLER.get(), ReactorControlScreen::new);
        event.register(HbmMenuTypes.FACTORY_TITANIUM.get(), FactoryScreen::new);
        event.register(HbmMenuTypes.FACTORY_ADVANCED.get(), FactoryScreen::new);
        event.register(HbmMenuTypes.FURNACE_IRON.get(), IronFurnaceScreen::new);
        event.register(HbmMenuTypes.FURNACE_STEEL.get(), SteelFurnaceScreen::new);
        event.register(HbmMenuTypes.MACHINE_NUKE_FURNACE.get(), NuclearFurnaceScreen::new);
        event.register(HbmMenuTypes.MACHINE_ARC_FURNACE.get(), ArcFurnaceScreen::new);
        event.register(HbmMenuTypes.MACHINE_MICROWAVE.get(), MicrowaveScreen::new);
        event.register(HbmMenuTypes.MACHINE_TURBOFAN.get(), TurbofanScreen::new);
        event.register(HbmMenuTypes.MACHINE_RADGEN.get(), RadiationEngineScreen::new);
        event.register(HbmMenuTypes.MACHINE_BAT9000.get(), FluidTankScreen::new);
        event.register(HbmMenuTypes.MACHINE_ORBUS.get(), FluidTankScreen::new);
        event.register(HbmMenuTypes.NUKE_CUSTOM.get(), ModularBombScreen::new);
        event.register(HbmMenuTypes.NUKE_FSTBMB.get(), BalefireBombScreen::new);
        event.register(HbmMenuTypes.BOMB_MULTI.get(), MultiPurposeBombScreen::new);
        event.register(HbmMenuTypes.MACHINE_TELELINKER.get(), TurretChipLinkerScreen::new);
        event.register(HbmMenuTypes.MACHINE_COKER.get(), CokerScreen::new);
        event.register(HbmMenuTypes.WATZ.get(), WatzScreen::new);
        event.register(HbmMenuTypes.CUSTOM_LAUNCHER.get(), CustomLauncherScreen::new);
        event.register(HbmMenuTypes.MACHINE_MISSILE_ASSEMBLY.get(), MissileAssemblyScreen::new);
        event.register(HbmMenuTypes.MACHINE_KEYFORGE.get(), KeyForgeScreen::new);
        event.register(HbmMenuTypes.MACHINE_SIREN.get(), SirenScreen::new);
        event.register(HbmMenuTypes.BOOK_OF_BOXCARS.get(), BoxcarsBookScreen::new);
        event.register(HbmMenuTypes.FWATZ.get(), SafeReactorScreen::new);
        event.register(HbmMenuTypes.HADRON.get(), ColliderScreen::new);
        event.register(HbmMenuTypes.DFC_CORE.get(), DarkFusionCoreScreen::new);
        event.register(HbmMenuTypes.DFC_EMITTER.get(), DarkFusionEmitterScreen::new);
        event.register(HbmMenuTypes.DFC_INJECTOR.get(), DarkFusionInjectorScreen::new);
        event.register(HbmMenuTypes.DFC_RECEIVER.get(), DarkFusionReceiverScreen::new);
        event.register(HbmMenuTypes.DFC_STABILIZER.get(), DarkFusionStabilizerScreen::new);
        event.register(HbmMenuTypes.CRATE_TUNGSTEN.get(), CrateTungstenScreen::new);
        event.register(HbmMenuTypes.FURNACE_COMBINATION.get(), CombinationOvenScreen::new);
        event.register(HbmMenuTypes.ITER.get(), FusionReactorScreen::new);
        event.register(HbmMenuTypes.PLASMA_HEATER.get(), PlasmaHeaterScreen::new);
        event.register(HbmMenuTypes.MACHINE_HYDROTREATER.get(), RefineryScreen::new);
        event.register(HbmMenuTypes.MACHINE_CATALYTIC_REFORMER.get(), RefineryScreen::new);
        event.register(HbmMenuTypes.MACHINE_VACUUM_DISTILL.get(), RefineryScreen::new);
        event.register(HbmMenuTypes.MACHINE_BOILER_RTG.get(), BoilerScreen::new);
        event.register(HbmMenuTypes.MACHINE_RTG_FURNACE.get(), RTGFurnaceScreen::new);
        event.register(HbmMenuTypes.MACHINE_RTG_GREY.get(), RTGScreen::new);
        event.register(HbmMenuTypes.MACHINE_SELENIUM.get(), RadialEngineScreen::new);
        event.register(HbmMenuTypes.MACHINE_DIESEL.get(), DieselGeneratorScreen::new);
        event.register(HbmMenuTypes.MACHINE_COAL.get(), CombustionGeneratorScreen::new);
        event.register(HbmMenuTypes.MACHINE_FLUIDTANK.get(), FluidTankScreen::new);
        event.register(HbmMenuTypes.MACHINE_LARGE_TURBINE.get(), TurbineScreen::new);
        event.register(HbmMenuTypes.MACHINE_TURBINE.get(), TurbineScreen::new);
        event.register(HbmMenuTypes.MACHINE_CYCLOTRON.get(), CyclotronScreen::new);
        event.register(HbmMenuTypes.MACHINE_TRANSMUTATOR.get(), TransmutatorScreen::new);
        event.register(HbmMenuTypes.MACHINE_REACTOR.get(), BreederScreen::new);
        event.register(HbmMenuTypes.MACHINE_WASTE_DRUM.get(), WasteDrumScreen::new);
        event.register(HbmMenuTypes.MACHINE_STORAGE_DRUM.get(), StorageDrumScreen::new);
        event.register(HbmMenuTypes.MACHINE_SILEX.get(), SilexScreen::new);
        event.register(HbmMenuTypes.MACHINE_FEL.get(), FreeElectronLaserScreen::new);
        event.register(HbmMenuTypes.RBMK_OUTGASSER.get(), RBMKOutgasserScreen::new);
        event.register(HbmMenuTypes.MACHINE_CRYSTALLIZER.get(), CrystallizerScreen::new);
        event.register(HbmMenuTypes.OIL_DRILL.get(), OilDrillScreen<OilDrillMenu>::new);
        event.register(HbmMenuTypes.MACHINE_REFINERY.get(), RefineryScreen::new);
        event.register(HbmMenuTypes.MACHINE_FLARE.get(), GasFlareScreen::new);
        event.register(HbmMenuTypes.MACHINE_CRUCIBLE.get(), CrucibleScreen::new);
        event.register(HbmMenuTypes.HEATER_FIREBOX.get(), FireboxScreen::firebox);
        event.register(HbmMenuTypes.HEATER_OVEN.get(), FireboxScreen::oven);
        event.register(HbmMenuTypes.HEATER_OILBURNER.get(), OilburnerScreen::new);
        event.register(HbmMenuTypes.HEATER_HEATEX.get(), HeatExchangerScreen::new);
        event.register(HbmMenuTypes.HEATER_RT.get(), RadioThermalHeaterScreen::new);
        event.register(HbmMenuTypes.ANVIL.get(), AnvilScreen::new);
        event.register(HbmMenuTypes.MACHINE_BOILER.get(), BoilerScreen::new);
        event.register(HbmMenuTypes.MACHINE_BOILER_ELECTRIC.get(), BoilerScreen::new);
        event.register(HbmMenuTypes.BARREL.get(), FluidBarrelScreen::new);
        event.register(HbmMenuTypes.RBMK_ROD.get(), RBMKFuelRodScreen::new);
        event.register(HbmMenuTypes.RBMK_CONTROL.get(), RBMKControlScreen::new);
        event.register(HbmMenuTypes.RBMK_BOILER.get(), RBMKBoilerScreen::new);
        event.register(HbmMenuTypes.RBMK_CONSOLE.get(), RBMKConsoleScreen::new);
    }

    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) ObjModel::onResourceReload);
        event.registerReloadListener((ResourceManagerReloadListener) ModelAnimation::onResourceReload);
        event.registerReloadListener(new GunRenderer.Loader());
        event.registerReloadListener(new ArmorModels());
    }

    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(RBMKControlRodRenderer.DRIVE);
        event.register(RBMKControlRodRenderer.DRIVE_MODERATED);
    }

    public static void clientSetup(FMLClientSetupEvent event) {
        // Selects the overlay of a fuel pellet; models test for grade / 10.
        event.enqueueWork(() -> HbmRBMKItems.PELLETS.forEach(pellet -> ItemProperties.register(
            pellet.get(),
            ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "grade"),
            (stack, level, entity, seed) -> RBMKPelletItem.grade(stack) / (float) RBMKPelletItem.GRADES
        )));
        event.enqueueWork(() -> {
            ItemProperties.register(HbmItems.BRICK_JUNGLE_GLYPH.get(), ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "glyph"),
                (stack, level, entity, seed) -> GlyphBrickBlock.glyph(stack) / (float) GlyphBrickBlock.GLYPHS);
            ItemProperties.register(HbmItems.COLTASS.get(), ResourceLocation.withDefaultNamespace("angle"),
                new CompassItemPropertyFunction((level, stack, entity) -> stack.get(HbmDataComponents.COMPASS_TARGET)));
            for (ItemLike item : new ItemLike[] {HbmItems.POLAROID, HbmItems.GLITCH}) {
                ItemProperties.register(item.asItem(), ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "picture"), (stack, level, entity, seed) -> PolaroidItem.PICTURE / 18.0F);
            }
        });
    }

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        HbmFluids.registerClientExtensions(event);
        TurretItemRenderer.registerClientExtensions(event);
        MachineItemRenderer.registerClientExtensions(event);
        MissileItemRenderer.registerClientExtensions(event);
        LaunchPadItemRenderer.registerClientExtensions(event);
        SpaceflightItemRenderer.registerClientExtensions(event);
        LargeDoorItemRenderer.registerClientExtensions(event);
    }

    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(FluidColors::ductColor, HbmBlocks.FLUID_DUCT_MK2.get(), HbmBlocks.FLUID_DUCT_SOLID.get(), HbmBlocks.FLUID_DUCT_SOLID_SEALED.get());
    }

    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        if (HbmFluidItems.bucketItems().length > 0) {
            event.register(new DynamicFluidContainerModel.Colors(), HbmFluidItems.bucketItems());
        }
        event.register(new DynamicFluidContainerModel.Colors(), HbmItems.CELL, HbmItems.FLUID_TANK_FULL, HbmItems.FLUID_TANK_LEAD_FULL, HbmItems.FLUID_BARREL_FULL);
        // The second layer of the model is the glow.
        event.register(
            (stack, layer) -> layer == 1 ? FastColor.ARGB32.color(Math.round(HotItem.getHeat(stack) * 255.0F), 0xFFFFFF) : 0xFFFFFFFF,
            HbmItems.INGOT_STEEL_DUSTED, HbmItems.INGOT_CHAINSTEEL, HbmItems.INGOT_METEORITE, HbmItems.INGOT_METEORITE_FORGED, HbmItems.BLADE_METEORITE
        );
        event.register(ScrapsItem::color, HbmItems.SCRAPS);
        event.register(SirenTrackItem::color, HbmItems.SIREN_TRACK);
        event.register(FluidColors::containerColor, HbmItems.CANISTER_GENERIC, HbmItems.GAS_CANISTER);
    }

    public static void onRecipesUpdated(RecipesUpdatedEvent event) {
        FoundryRecipes.forget(event.getRecipeManager());
    }

    /** With advanced tooltips, items tell what a crucible makes of them. */
    public static void addSmeltingTooltip(ItemTooltipEvent event) {
        Level level = Minecraft.getInstance().level;
        if (!event.getFlags().isAdvanced() || level == null || event.getItemStack().getItem() instanceof ScrapsItem) {
            return;
        }
        List<Metal> metals = FoundryRecipes.smelt(level, event.getItemStack());
        if (!metals.isEmpty()) {
            event.getToolTip().add(Component.translatable("tooltip.hbm.smelts_into").withStyle(ChatFormatting.GOLD));
            for (Metal metal : metals) {
                event.getToolTip().add(Component.literal(" ")
                    .append(new Metal(metal.material(), metal.amount() * event.getItemStack().getCount()).describe(event.getFlags().hasShiftDown()))
                    .withStyle(ChatFormatting.YELLOW));
            }
        }
    }

    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        HbmClientState.clearTransientState();
        SatelliteLink.clear();
    }
}
