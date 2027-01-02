package com.hbm.registry;

import com.hbm.block.AmbientRadiationGeneratorBlock;
import com.hbm.block.BalefireBombBlock;
import com.hbm.block.BigTankBlock;
import com.hbm.block.ColliderAccessBlock;
import com.hbm.block.ColliderCoreBlock;
import com.hbm.block.ColliderDiodeBlock;
import com.hbm.block.ColliderPlugBlock;
import com.hbm.block.CombinationOvenBlock;
import com.hbm.block.CompactLauncherBlock;
import com.hbm.block.CompactLauncherCoreBlock;
import com.hbm.block.CreatureAssemblerBlock;
import com.hbm.block.DarkFusionComponentBlock;
import com.hbm.block.DarkFusionCoreBlock;
import com.hbm.block.DecontaminatorBlock;
import com.hbm.block.DemonLampBlock;
import com.hbm.block.DudBlock;
import com.hbm.block.DungeonChainBlock;
import com.hbm.block.FactoryCoreBlock;
import com.hbm.block.FireworkBatteryBlock;
import com.hbm.block.FusionReactorBlock;
import com.hbm.block.FusionReactorCoreBlock;
import com.hbm.block.GlyphBrickBlock;
import com.hbm.block.HydroreactiveBlock;
import com.hbm.block.KeyForgeBlock;
import com.hbm.block.LadderTopBlock;
import com.hbm.block.LargePylonBlock;
import com.hbm.block.LaunchTableBlock;
import com.hbm.block.LaunchTableCoreBlock;
import com.hbm.block.MagneticTankBlock;
import com.hbm.block.MechanistCircleBlock;
import com.hbm.block.MetalFenceBlock;
import com.hbm.block.MissileAssemblyBlock;
import com.hbm.block.ModularBombBlock;
import com.hbm.block.MultiPurposeBombBlock;
import com.hbm.block.PlasmaHeaterBlock;
import com.hbm.block.PlasmaHeaterCoreBlock;
import com.hbm.block.PlasticExplosiveBlock;
import com.hbm.block.PorousStoneBlock;
import com.hbm.block.PylonBlock;
import com.hbm.block.RadarBlock;
import com.hbm.block.RadiationAbsorberBlock;
import com.hbm.block.RadiationEngineBlock;
import com.hbm.block.RadiationSensorBlock;
import com.hbm.block.RailingBlock;
import com.hbm.block.SafeCoreBlock;
import com.hbm.block.SafeHatchBlock;
import com.hbm.block.SatelliteDockBlock;
import com.hbm.block.SatelliteLinkerBlock;
import com.hbm.block.SirenBlock;
import com.hbm.block.SmashableCrateBlock;
import com.hbm.block.SmolderingOreBlock;
import com.hbm.block.SolarBoilerBlock;
import com.hbm.block.SolarMirrorBlock;
import com.hbm.block.SoyuzCapsuleBlock;
import com.hbm.block.SoyuzCoreBlock;
import com.hbm.block.SoyuzLauncherBlock;
import com.hbm.block.SpinnyLightBlock;
import com.hbm.block.SubstationBlock;
import com.hbm.block.SupplyCrateBlock;
import com.hbm.block.TeleporterBlock;
import com.hbm.block.TeslaCoilBlock;
import com.hbm.block.TrapBrickBlock;
import com.hbm.block.TungstenCrateBlock;
import com.hbm.block.TurbofanBlock;
import com.hbm.block.TurretChipLinkerBlock;
import com.hbm.block.VolcanoCoreBlock;
import com.hbm.block.TaintBlock;
import com.hbm.block.LaunchPadBlock;
import com.hbm.block.BalefireBlock;
import com.hbm.HbmNuclearTech;
import com.hbm.block.AnvilBlock;
import com.hbm.block.ArcWelderBlock;
import com.hbm.block.AssemblerBlock;
import com.hbm.block.BatteryStorageBlock;
import com.hbm.block.BlastFurnaceBlock;
import com.hbm.block.BlastFurnaceExtensionBlock;
import com.hbm.block.BoilerBlock;
import com.hbm.block.BreederBlock;
import com.hbm.block.BurnerPressBlock;
import com.hbm.block.CatalyticCrackerBlock;
import com.hbm.block.CatalyticReformerBlock;
import com.hbm.block.CentrifugeBlock;
import com.hbm.block.ChemicalPlantBlock;
import com.hbm.block.CokerBlock;
import com.hbm.block.CombustionGeneratorBlock;
import com.hbm.block.CondenserBlock;
import com.hbm.block.ConnectedCableBlock;
import com.hbm.block.ConnectedDuctBlock;
import com.hbm.block.CoolingTowerBlock;
import com.hbm.block.CrystallizerBlock;
import com.hbm.block.CyclotronBlock;
import com.hbm.block.DeadPlantBlock;
import com.hbm.block.DeshCrateBlock;
import com.hbm.block.DieselGeneratorBlock;
import com.hbm.block.ElectricFurnaceBlock;
import com.hbm.block.ElectricPressBlock;
import com.hbm.block.EnergyCableBlock;
import com.hbm.block.EnergyCableDetectorBlock;
import com.hbm.block.EnergyCableDiodeBlock;
import com.hbm.block.EnergyCableGaugeBlock;
import com.hbm.block.EnergyCableSwitchBlock;
import com.hbm.block.ExplosiveBlock;
import com.hbm.block.FluidBarrelBlock;
import com.hbm.block.FluidDuctBlock;
import com.hbm.block.FluidTankBlock;
import com.hbm.block.FrackingTowerBlock;
import com.hbm.block.FractionSpacerBlock;
import com.hbm.block.FractionTowerBlock;
import com.hbm.block.FreeElectronLaserBlock;
import com.hbm.block.GasCentrifugeBlock;
import com.hbm.block.GasFlareBlock;
import com.hbm.block.GeigerCounterBlock;
import com.hbm.block.GeothermalGeneratorBlock;
import com.hbm.block.GrateBlock;
import com.hbm.block.HeatBoilerBlock;
import com.hbm.block.HorizontalDecoBlock;
import com.hbm.block.HydrotreaterBlock;
import com.hbm.block.IronCrateBlock;
import com.hbm.block.IsotopeCellBlock;
import com.hbm.block.LargeCoolingTowerBlock;
import com.hbm.block.LargeTurbineBlock;
import com.hbm.block.LeviathanTurbineBlock;
import com.hbm.block.LiquefactorBlock;
import com.hbm.block.MixerBlock;
import com.hbm.block.NuclearBombBlock;
import com.hbm.block.OilDerrickBlock;
import com.hbm.block.PlasmaBlock;
import com.hbm.block.SmallTurretBlock;
import com.hbm.block.TurretBlock;
import com.hbm.block.PoweredCondenserBlock;
import com.hbm.block.PumpjackBlock;
import com.hbm.block.RTGBlock;
import com.hbm.block.RTGBoilerBlock;
import com.hbm.block.RTGFurnaceBlock;
import com.hbm.block.RadialEngineBlock;
import com.hbm.block.RefineryBlock;
import com.hbm.block.SafeBlock;
import com.hbm.block.ShredderBlock;
import com.hbm.block.SilexBlock;
import com.hbm.block.SolderingStationBlock;
import com.hbm.block.SolidifierBlock;
import com.hbm.block.SteelCrateBlock;
import com.hbm.block.StorageDrumBlock;
import com.hbm.block.TransformerChargerBlock;
import com.hbm.block.TransmutatorBlock;
import com.hbm.block.TurbineBlock;
import com.hbm.block.VacuumDistilleryBlock;
import com.hbm.block.WarningMessageBlock;
import com.hbm.block.WasteDrumBlock;
import com.hbm.block.WatzBlock;
import com.hbm.block.WatzCoreBlock;
import com.hbm.block.WatzPumpBlock;
import com.hbm.block.door.LargeDoorBlock;
import com.hbm.block.door.SealControllerBlock;
import com.hbm.block.door.SealHatchBlock;
import com.hbm.block.foundry.CrucibleBlock;
import com.hbm.block.foundry.FoundryChannelBlock;
import com.hbm.block.foundry.FoundryMoldBlock;
import com.hbm.block.foundry.FoundryOutletBlock;
import com.hbm.block.furnace.ArcFurnaceBlock;
import com.hbm.block.furnace.IronFurnaceBlock;
import com.hbm.block.furnace.MicrowaveBlock;
import com.hbm.block.furnace.NuclearFurnaceBlock;
import com.hbm.block.furnace.SteelFurnaceBlock;
import com.hbm.block.gas.ChlorineGasBlock;
import com.hbm.block.gas.CloudResidueBlock;
import com.hbm.block.gas.GasBlock;
import com.hbm.block.gas.GeyserBlock;
import com.hbm.block.gas.OilyCoalBlock;
import com.hbm.block.gas.OutgassingBlock;
import com.hbm.block.gas.VentBlock;
import com.hbm.block.hazard.BarbedWireBlock;
import com.hbm.block.hazard.LandmineBlock;
import com.hbm.block.hazard.SpikesBlock;
import com.hbm.block.hazard.VolatileBarrelBlock;
import com.hbm.block.hazard.WasteBarrelBlock;
import com.hbm.block.heater.ElectricHeaterBlock;
import com.hbm.block.heater.FireboxBlock;
import com.hbm.block.heater.HeatExchangerBlock;
import com.hbm.block.heater.HeatingOvenBlock;
import com.hbm.block.heater.OilburnerBlock;
import com.hbm.block.heater.RadioThermalHeaterBlock;
import com.hbm.block.reactor.CoreHatchBlock;
import com.hbm.block.reactor.LargeReactorCoreBlock;
import com.hbm.block.reactor.ReactorControlBlock;
import com.hbm.block.reactor.ReactorElementBlock;
import com.hbm.block.reactor.SmallReactorBlock;
import com.hbm.block.waste.AshLayerBlock;
import com.hbm.block.waste.Exposure;
import com.hbm.block.waste.FrozenGrassBlock;
import com.hbm.block.waste.GlowingMushroomBlock;
import com.hbm.block.waste.RadioactiveBlock;
import com.hbm.block.waste.SellafiteBlock;
import com.hbm.block.waste.WasteBlock;
import com.hbm.block.waste.WasteGrassBlock;
import com.hbm.block.waste.WasteLeavesBlock;
import com.hbm.block.waste.WasteSandBlock;
import com.hbm.block.waste.WasteSoilBlock;
import com.hbm.blockentity.reactor.LargeReactorBlockEntity;
import com.hbm.bomb.NuclearBomb;
import com.hbm.door.LargeDoor;
import com.hbm.entity.effect.PoisonCloudEntity;
import com.hbm.entity.mob.CyberCrabEntity;
import com.hbm.entity.mob.GlowingOneEntity;
import com.hbm.factory.FactoryTier;

import net.minecraft.core.Direction;
import net.minecraft.util.ColorRGBA;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.List;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

public final class HbmBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(HbmNuclearTech.MODID);
    public static final DeferredBlock<Block> ASPHALT = registerStoneBlock("asphalt", MapColor.COLOR_BLACK, 15.0F, 100.0F);
    public static final DeferredBlock<Block> BLOCK_SLAG = registerStoneBlock("block_slag", MapColor.COLOR_BLACK, 2.0F, 5.0F);
    public static final DeferredBlock<Block> STONE_GNEISS = registerStoneBlock("stone_gneiss", MapColor.STONE, 1.5F, 10.0F);
    public static final DeferredBlock<Block> STONE_CRACKED = registerStoneBlock("stone_cracked", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> BASALT = registerStoneBlock("basalt", MapColor.COLOR_BLACK, 5.0F, 10.0F);
    public static final DeferredBlock<Block> BASALT_SMOOTH = registerStoneBlock("basalt_smooth", MapColor.COLOR_BLACK, 5.0F, 10.0F);
    public static final DeferredBlock<Block> BASALT_BRICK = registerStoneBlock("basalt_brick", MapColor.COLOR_BLACK, 5.0F, 10.0F);
    public static final DeferredBlock<Block> BASALT_POLISHED = registerStoneBlock("basalt_polished", MapColor.COLOR_BLACK, 5.0F, 10.0F);
    public static final DeferredBlock<Block> BASALT_TILES = registerStoneBlock("basalt_tiles", MapColor.COLOR_BLACK, 5.0F, 10.0F);
    public static final DeferredBlock<Block> METEOR_POLISHED = registerStoneBlock("meteor_polished", MapColor.COLOR_BLACK, 15.0F, 900.0F);
    public static final DeferredBlock<Block> METEOR_BRICK = registerStoneBlock("meteor_brick", MapColor.COLOR_BLACK, 15.0F, 900.0F);
    public static final DeferredBlock<Block> METEOR_BRICK_MOSSY = registerStoneBlock("meteor_brick_mossy", MapColor.COLOR_BLACK, 15.0F, 900.0F);
    public static final DeferredBlock<Block> METEOR_BRICK_CRACKED = registerStoneBlock("meteor_brick_cracked", MapColor.COLOR_BLACK, 15.0F, 900.0F);
    public static final DeferredBlock<Block> METEOR_BRICK_CHISELED = registerStoneBlock("meteor_brick_chiseled", MapColor.COLOR_BLACK, 15.0F, 900.0F);
    public static final DeferredBlock<Block> BRICK_DUNGEON = registerStoneBlock("brick_dungeon", MapColor.COLOR_GRAY, 15.0F, 900.0F);
    public static final DeferredBlock<Block> BRICK_DUNGEON_FLAT = registerStoneBlock("brick_dungeon_flat", MapColor.COLOR_GRAY, 15.0F, 900.0F);
    public static final DeferredBlock<Block> BRICK_DUNGEON_TILE = registerStoneBlock("brick_dungeon_tile", MapColor.COLOR_GRAY, 15.0F, 900.0F);
    public static final DeferredBlock<Block> BRICK_DUNGEON_CIRCLE = registerStoneBlock("brick_dungeon_circle", MapColor.COLOR_GRAY, 15.0F, 900.0F);
    public static final DeferredBlock<Block> MUFFLER = BLOCKS.registerSimpleBlock(
        "muffler",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_LIGHT_GRAY)
            .strength(0.8F)
            .sound(SoundType.WOOL)
    );
    public static final DeferredBlock<Block> REINFORCED_GLASS = BLOCKS.register(
        "reinforced_glass",
        () -> new Block(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.NONE)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 15.0F)
                .sound(SoundType.GLASS)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<Block> REINFORCED_STONE = registerStoneBlock("reinforced_stone", MapColor.STONE, 15.0F, 3000.0F);
    public static final DeferredBlock<StairBlock> REINFORCED_STONE_STAIRS = registerStairsBlock("reinforced_stone_stairs", REINFORCED_STONE);
    public static final DeferredBlock<SlabBlock> REINFORCED_STONE_SLAB = registerSlabBlock("reinforced_stone_slab", REINFORCED_STONE);
    public static final DeferredBlock<Block> BRICK_CONCRETE = registerStoneBlock("brick_concrete", MapColor.STONE, 15.0F, 6000.0F);
    public static final DeferredBlock<StairBlock> BRICK_CONCRETE_STAIRS = registerStairsBlock("brick_concrete_stairs", BRICK_CONCRETE);
    public static final DeferredBlock<SlabBlock> BRICK_CONCRETE_SLAB = registerSlabBlock("brick_concrete_slab", BRICK_CONCRETE);
    public static final DeferredBlock<Block> BRICK_CONCRETE_MOSSY = registerStoneBlock("brick_concrete_mossy", MapColor.COLOR_GREEN, 15.0F, 6000.0F);
    public static final DeferredBlock<StairBlock> BRICK_CONCRETE_MOSSY_STAIRS = registerStairsBlock("brick_concrete_mossy_stairs", BRICK_CONCRETE_MOSSY);
    public static final DeferredBlock<SlabBlock> BRICK_CONCRETE_MOSSY_SLAB = registerSlabBlock("brick_concrete_mossy_slab", BRICK_CONCRETE_MOSSY);
    public static final DeferredBlock<Block> BRICK_CONCRETE_CRACKED = registerStoneBlock("brick_concrete_cracked", MapColor.STONE, 15.0F, 2000.0F);
    public static final DeferredBlock<StairBlock> BRICK_CONCRETE_CRACKED_STAIRS = registerStairsBlock("brick_concrete_cracked_stairs", BRICK_CONCRETE_CRACKED);
    public static final DeferredBlock<SlabBlock> BRICK_CONCRETE_CRACKED_SLAB = registerSlabBlock("brick_concrete_cracked_slab", BRICK_CONCRETE_CRACKED);
    public static final DeferredBlock<Block> BRICK_CONCRETE_BROKEN = registerStoneBlock("brick_concrete_broken", MapColor.STONE, 15.0F, 1500.0F);
    public static final DeferredBlock<StairBlock> BRICK_CONCRETE_BROKEN_STAIRS = registerStairsBlock("brick_concrete_broken_stairs", BRICK_CONCRETE_BROKEN);
    public static final DeferredBlock<SlabBlock> BRICK_CONCRETE_BROKEN_SLAB = registerSlabBlock("brick_concrete_broken_slab", BRICK_CONCRETE_BROKEN);
    public static final DeferredBlock<Block> REINFORCED_BRICK = registerStoneBlock("reinforced_brick", MapColor.STONE, 15.0F, 8000.0F);
    public static final DeferredBlock<StairBlock> REINFORCED_BRICK_STAIRS = registerStairsBlock("reinforced_brick_stairs", REINFORCED_BRICK);
    public static final DeferredBlock<SlabBlock> REINFORCED_BRICK_SLAB = registerSlabBlock("reinforced_brick_slab", REINFORCED_BRICK);
    public static final DeferredBlock<Block> BRICK_COMPOUND = registerStoneBlock("brick_compound", MapColor.STONE, 15.0F, 10000.0F);
    public static final DeferredBlock<StairBlock> BRICK_COMPOUND_STAIRS = registerStairsBlock("brick_compound_stairs", BRICK_COMPOUND);
    public static final DeferredBlock<SlabBlock> BRICK_COMPOUND_SLAB = registerSlabBlock("brick_compound_slab", BRICK_COMPOUND);
    public static final DeferredBlock<Block> BRICK_FIRE = registerStoneBlock("brick_fire", MapColor.COLOR_RED, 10.0F, 100.0F);
    public static final DeferredBlock<StairBlock> BRICK_FIRE_STAIRS = registerStairsBlock("brick_fire_stairs", BRICK_FIRE);
    public static final DeferredBlock<SlabBlock> BRICK_FIRE_SLAB = registerSlabBlock("brick_fire_slab", BRICK_FIRE);
    public static final DeferredBlock<Block> BRICK_LIGHT = registerStoneBlock("brick_light", MapColor.COLOR_YELLOW, 15.0F, 1000.0F);
    public static final DeferredBlock<StairBlock> BRICK_LIGHT_STAIRS = registerStairsBlock("brick_light_stairs", BRICK_LIGHT);
    public static final DeferredBlock<SlabBlock> BRICK_LIGHT_SLAB = registerSlabBlock("brick_light_slab", BRICK_LIGHT);
    public static final DeferredBlock<Block> REINFORCED_SAND = registerStoneBlock("reinforced_sand", MapColor.SAND, 15.0F, 400.0F);
    public static final DeferredBlock<StairBlock> REINFORCED_SAND_STAIRS = registerStairsBlock("reinforced_sand_stairs", REINFORCED_SAND);
    public static final DeferredBlock<SlabBlock> REINFORCED_SAND_SLAB = registerSlabBlock("reinforced_sand_slab", REINFORCED_SAND);
    public static final DeferredBlock<Block> BRICK_OBSIDIAN = registerStoneBlock("brick_obsidian", MapColor.COLOR_BLACK, 15.0F, 8000.0F);
    public static final DeferredBlock<StairBlock> BRICK_OBSIDIAN_STAIRS = registerStairsBlock("brick_obsidian_stairs", BRICK_OBSIDIAN);
    public static final DeferredBlock<SlabBlock> BRICK_OBSIDIAN_SLAB = registerSlabBlock("brick_obsidian_slab", BRICK_OBSIDIAN);
    public static final DeferredBlock<Block> CMB_BRICK = registerStoneBlock("cmb_brick", MapColor.COLOR_GRAY, 25.0F, 6000.0F);
    public static final DeferredBlock<Block> CMB_BRICK_REINFORCED = registerStoneBlock("cmb_brick_reinforced", MapColor.COLOR_GRAY, 25.0F, 60000.0F);
    public static final DeferredBlock<StairBlock> CMB_BRICK_REINFORCED_STAIRS = registerStairsBlock("cmb_brick_reinforced_stairs", CMB_BRICK_REINFORCED);
    public static final DeferredBlock<SlabBlock> CMB_BRICK_REINFORCED_SLAB = registerSlabBlock("cmb_brick_reinforced_slab", CMB_BRICK_REINFORCED);
    public static final DeferredBlock<Block> DUCRETE_SMOOTH = registerStoneBlock("ducrete_smooth", MapColor.STONE, 20.0F, 8000.0F);
    public static final DeferredBlock<StairBlock> DUCRETE_SMOOTH_STAIRS = registerStairsBlock("ducrete_smooth_stairs", DUCRETE_SMOOTH);
    public static final DeferredBlock<SlabBlock> DUCRETE_SMOOTH_SLAB = registerSlabBlock("ducrete_smooth_slab", DUCRETE_SMOOTH);
    public static final DeferredBlock<Block> DUCRETE = registerStoneBlock("ducrete", MapColor.STONE, 20.0F, 8000.0F);
    public static final DeferredBlock<StairBlock> DUCRETE_STAIRS = registerStairsBlock("ducrete_stairs", DUCRETE);
    public static final DeferredBlock<SlabBlock> DUCRETE_SLAB = registerSlabBlock("ducrete_slab", DUCRETE);
    public static final DeferredBlock<Block> DUCRETE_BRICK = registerStoneBlock("ducrete_brick", MapColor.STONE, 15.0F, 12000.0F);
    public static final DeferredBlock<StairBlock> DUCRETE_BRICK_STAIRS = registerStairsBlock("ducrete_brick_stairs", DUCRETE_BRICK);
    public static final DeferredBlock<SlabBlock> DUCRETE_BRICK_SLAB = registerSlabBlock("ducrete_brick_slab", DUCRETE_BRICK);
    public static final DeferredBlock<Block> DUCRETE_REINFORCED = registerStoneBlock("ducrete_reinforced", MapColor.STONE, 20.0F, 24000.0F);
    public static final DeferredBlock<StairBlock> DUCRETE_REINFORCED_STAIRS = registerStairsBlock("ducrete_reinforced_stairs", DUCRETE_REINFORCED);
    public static final DeferredBlock<SlabBlock> DUCRETE_REINFORCED_SLAB = registerSlabBlock("ducrete_reinforced_slab", DUCRETE_REINFORCED);
    public static final DeferredBlock<Block> TILE_LAB = registerStoneBlock("tile_lab", MapColor.SNOW, 1.0F, 20.0F, SoundType.GLASS);
    public static final DeferredBlock<StairBlock> TILE_LAB_STAIRS = registerStairsBlock("tile_lab_stairs", TILE_LAB);
    public static final DeferredBlock<SlabBlock> TILE_LAB_SLAB = registerSlabBlock("tile_lab_slab", TILE_LAB);
    public static final DeferredBlock<Block> TILE_LAB_CRACKED = registerStoneBlock("tile_lab_cracked", MapColor.SNOW, 1.0F, 20.0F, SoundType.GLASS);
    public static final DeferredBlock<StairBlock> TILE_LAB_CRACKED_STAIRS = registerStairsBlock("tile_lab_cracked_stairs", TILE_LAB_CRACKED);
    public static final DeferredBlock<SlabBlock> TILE_LAB_CRACKED_SLAB = registerSlabBlock("tile_lab_cracked_slab", TILE_LAB_CRACKED);
    public static final DeferredBlock<Block> TILE_LAB_BROKEN = registerOutgassingBlock("tile_lab_broken", 0, 1.0F, 20.0F, SoundType.GLASS);
    public static final DeferredBlock<StairBlock> TILE_LAB_BROKEN_STAIRS = registerStairsBlock("tile_lab_broken_stairs", TILE_LAB_BROKEN);
    public static final DeferredBlock<SlabBlock> TILE_LAB_BROKEN_SLAB = registerSlabBlock("tile_lab_broken_slab", TILE_LAB_BROKEN);
    public static final DeferredBlock<Block> CONCRETE = registerStoneBlock("concrete", MapColor.STONE, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_STAIRS = registerStairsBlock("concrete_stairs", CONCRETE);
    public static final DeferredBlock<SlabBlock> CONCRETE_SLAB = registerSlabBlock("concrete_slab", CONCRETE);
    public static final DeferredBlock<Block> CONCRETE_SMOOTH = registerStoneBlock("concrete_smooth", MapColor.STONE, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_SMOOTH_STAIRS = registerStairsBlock("concrete_smooth_stairs", CONCRETE_SMOOTH);
    public static final DeferredBlock<SlabBlock> CONCRETE_SMOOTH_SLAB = registerSlabBlock("concrete_smooth_slab", CONCRETE_SMOOTH);
    public static final DeferredBlock<Block> CONCRETE_WHITE = registerStoneBlock("concrete_white", MapColor.SNOW, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_WHITE_STAIRS = registerStairsBlock("concrete_white_stairs", CONCRETE_WHITE);
    public static final DeferredBlock<SlabBlock> CONCRETE_WHITE_SLAB = registerSlabBlock("concrete_white_slab", CONCRETE_WHITE);
    public static final DeferredBlock<Block> CONCRETE_ORANGE = registerStoneBlock("concrete_orange", MapColor.COLOR_ORANGE, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_ORANGE_STAIRS = registerStairsBlock("concrete_orange_stairs", CONCRETE_ORANGE);
    public static final DeferredBlock<SlabBlock> CONCRETE_ORANGE_SLAB = registerSlabBlock("concrete_orange_slab", CONCRETE_ORANGE);
    public static final DeferredBlock<Block> CONCRETE_MAGENTA = registerStoneBlock("concrete_magenta", MapColor.COLOR_MAGENTA, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_MAGENTA_STAIRS = registerStairsBlock("concrete_magenta_stairs", CONCRETE_MAGENTA);
    public static final DeferredBlock<SlabBlock> CONCRETE_MAGENTA_SLAB = registerSlabBlock("concrete_magenta_slab", CONCRETE_MAGENTA);
    public static final DeferredBlock<Block> CONCRETE_LIGHT_BLUE = registerStoneBlock("concrete_light_blue", MapColor.COLOR_LIGHT_BLUE, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_LIGHT_BLUE_STAIRS = registerStairsBlock("concrete_light_blue_stairs", CONCRETE_LIGHT_BLUE);
    public static final DeferredBlock<SlabBlock> CONCRETE_LIGHT_BLUE_SLAB = registerSlabBlock("concrete_light_blue_slab", CONCRETE_LIGHT_BLUE);
    public static final DeferredBlock<Block> CONCRETE_YELLOW = registerStoneBlock("concrete_yellow", MapColor.COLOR_YELLOW, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_YELLOW_STAIRS = registerStairsBlock("concrete_yellow_stairs", CONCRETE_YELLOW);
    public static final DeferredBlock<SlabBlock> CONCRETE_YELLOW_SLAB = registerSlabBlock("concrete_yellow_slab", CONCRETE_YELLOW);
    public static final DeferredBlock<Block> CONCRETE_LIME = registerStoneBlock("concrete_lime", MapColor.COLOR_LIGHT_GREEN, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_LIME_STAIRS = registerStairsBlock("concrete_lime_stairs", CONCRETE_LIME);
    public static final DeferredBlock<SlabBlock> CONCRETE_LIME_SLAB = registerSlabBlock("concrete_lime_slab", CONCRETE_LIME);
    public static final DeferredBlock<Block> CONCRETE_PINK = registerStoneBlock("concrete_pink", MapColor.COLOR_PINK, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_PINK_STAIRS = registerStairsBlock("concrete_pink_stairs", CONCRETE_PINK);
    public static final DeferredBlock<SlabBlock> CONCRETE_PINK_SLAB = registerSlabBlock("concrete_pink_slab", CONCRETE_PINK);
    public static final DeferredBlock<Block> CONCRETE_GRAY = registerStoneBlock("concrete_gray", MapColor.COLOR_GRAY, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_GRAY_STAIRS = registerStairsBlock("concrete_gray_stairs", CONCRETE_GRAY);
    public static final DeferredBlock<SlabBlock> CONCRETE_GRAY_SLAB = registerSlabBlock("concrete_gray_slab", CONCRETE_GRAY);
    public static final DeferredBlock<Block> CONCRETE_SILVER = registerStoneBlock("concrete_silver", MapColor.COLOR_LIGHT_GRAY, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_SILVER_STAIRS = registerStairsBlock("concrete_silver_stairs", CONCRETE_SILVER);
    public static final DeferredBlock<SlabBlock> CONCRETE_SILVER_SLAB = registerSlabBlock("concrete_silver_slab", CONCRETE_SILVER);
    public static final DeferredBlock<Block> CONCRETE_CYAN = registerStoneBlock("concrete_cyan", MapColor.COLOR_CYAN, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_CYAN_STAIRS = registerStairsBlock("concrete_cyan_stairs", CONCRETE_CYAN);
    public static final DeferredBlock<SlabBlock> CONCRETE_CYAN_SLAB = registerSlabBlock("concrete_cyan_slab", CONCRETE_CYAN);
    public static final DeferredBlock<Block> CONCRETE_PURPLE = registerStoneBlock("concrete_purple", MapColor.COLOR_PURPLE, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_PURPLE_STAIRS = registerStairsBlock("concrete_purple_stairs", CONCRETE_PURPLE);
    public static final DeferredBlock<SlabBlock> CONCRETE_PURPLE_SLAB = registerSlabBlock("concrete_purple_slab", CONCRETE_PURPLE);
    public static final DeferredBlock<Block> CONCRETE_BLUE = registerStoneBlock("concrete_blue", MapColor.COLOR_BLUE, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_BLUE_STAIRS = registerStairsBlock("concrete_blue_stairs", CONCRETE_BLUE);
    public static final DeferredBlock<SlabBlock> CONCRETE_BLUE_SLAB = registerSlabBlock("concrete_blue_slab", CONCRETE_BLUE);
    public static final DeferredBlock<Block> CONCRETE_BROWN = registerStoneBlock("concrete_brown", MapColor.COLOR_BROWN, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_BROWN_STAIRS = registerStairsBlock("concrete_brown_stairs", CONCRETE_BROWN);
    public static final DeferredBlock<SlabBlock> CONCRETE_BROWN_SLAB = registerSlabBlock("concrete_brown_slab", CONCRETE_BROWN);
    public static final DeferredBlock<Block> CONCRETE_GREEN = registerStoneBlock("concrete_green", MapColor.COLOR_GREEN, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_GREEN_STAIRS = registerStairsBlock("concrete_green_stairs", CONCRETE_GREEN);
    public static final DeferredBlock<SlabBlock> CONCRETE_GREEN_SLAB = registerSlabBlock("concrete_green_slab", CONCRETE_GREEN);
    public static final DeferredBlock<Block> CONCRETE_RED = registerStoneBlock("concrete_red", MapColor.COLOR_RED, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_RED_STAIRS = registerStairsBlock("concrete_red_stairs", CONCRETE_RED);
    public static final DeferredBlock<SlabBlock> CONCRETE_RED_SLAB = registerSlabBlock("concrete_red_slab", CONCRETE_RED);
    public static final DeferredBlock<Block> CONCRETE_BLACK = registerStoneBlock("concrete_black", MapColor.COLOR_BLACK, 15.0F, 4000.0F);
    public static final DeferredBlock<StairBlock> CONCRETE_BLACK_STAIRS = registerStairsBlock("concrete_black_stairs", CONCRETE_BLACK);
    public static final DeferredBlock<SlabBlock> CONCRETE_BLACK_SLAB = registerSlabBlock("concrete_black_slab", CONCRETE_BLACK);
    public static final DeferredBlock<Block> CONCRETE_HAZARD = registerStoneBlock("concrete_hazard", MapColor.COLOR_YELLOW, 15.0F, 4000.0F);
    public static final DeferredBlock<IronCrateBlock> CRATE_IRON = BLOCKS.register(
        "crate_iron",
        () -> new IronCrateBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(3.5F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SteelCrateBlock> CRATE_STEEL = BLOCKS.register(
        "crate_steel",
        () -> new SteelCrateBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 20.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<DeshCrateBlock> CRATE_DESH = BLOCKS.register(
        "crate_desh",
        () -> new DeshCrateBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(15.0F, 6000.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SafeBlock> SAFE = BLOCKS.register(
        "safe",
        () -> new SafeBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(7.5F, 10000.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<BurnerPressBlock> MACHINE_PRESS = BLOCKS.register(
        "machine_press",
        () -> new BurnerPressBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(4.0F, 20.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<ElectricPressBlock> MACHINE_EPRESS = BLOCKS.register(
        "machine_epress",
        () -> new ElectricPressBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(4.0F, 20.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<ElectricFurnaceBlock> MACHINE_ELECTRIC_FURNACE = BLOCKS.register(
        "machine_electric_furnace_off",
        () -> new ElectricFurnaceBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> state.getValue(ElectricFurnaceBlock.LIT) ? 15 : 0)
        )
    );
    public static final DeferredBlock<TransformerChargerBlock> MACHINE_TRANSFORMER = BLOCKS.register(
        "machine_transformer",
        () -> new TransformerChargerBlock(
            50_000,
            1_000_000,
            true,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<TransformerChargerBlock> MACHINE_TRANSFORMER_20 = BLOCKS.register(
        "machine_transformer_20",
        () -> new TransformerChargerBlock(
            50_000,
            1_000_000,
            false,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<TransformerChargerBlock> MACHINE_TRANSFORMER_DNT = BLOCKS.register(
        "machine_transformer_dnt",
        () -> new TransformerChargerBlock(
            Integer.MAX_VALUE,
            Integer.MAX_VALUE,
            true,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<TransformerChargerBlock> MACHINE_TRANSFORMER_DNT_20 = BLOCKS.register(
        "machine_transformer_dnt_20",
        () -> new TransformerChargerBlock(
            Integer.MAX_VALUE,
            Integer.MAX_VALUE,
            false,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<BatteryStorageBlock> MACHINE_BATTERY_POTATO = registerBattery("machine_battery_potato", 100_000L);
    public static final DeferredBlock<BatteryStorageBlock> MACHINE_BATTERY = registerBattery("machine_battery", 10_000_000L);
    public static final DeferredBlock<BatteryStorageBlock> MACHINE_LITHIUM_BATTERY = registerBattery("machine_lithium_battery", 100_000_000L);
    public static final DeferredBlock<BatteryStorageBlock> MACHINE_DESH_BATTERY = registerBattery("machine_desh_battery", 1_000_000_000L);
    public static final DeferredBlock<BatteryStorageBlock> MACHINE_SATURNITE_BATTERY = registerBattery("machine_saturnite_battery", 10_000_000_000L);
    public static final DeferredBlock<BatteryStorageBlock> MACHINE_SCHRABIDIUM_BATTERY = registerBattery("machine_schrabidium_battery", 100_000_000_000L);
    public static final DeferredBlock<BatteryStorageBlock> MACHINE_EUPHEMIUM_BATTERY = registerBattery("machine_euphemium_battery", 1_000_000_000_000L);
    public static final DeferredBlock<BatteryStorageBlock> MACHINE_RADSPICE_BATTERY = registerBattery("machine_radspice_battery", 10_000_000_000_000L);
    public static final DeferredBlock<BatteryStorageBlock> MACHINE_DINEUTRONIUM_BATTERY = registerBattery("machine_dineutronium_battery", 100_000_000_000_000L);
    public static final DeferredBlock<BatteryStorageBlock> MACHINE_ELECTRONIUM_BATTERY = registerBattery("machine_electronium_battery", 1_000_000_000_000_000L);
    public static final DeferredBlock<EnergyCableBlock> RED_CABLE = BLOCKS.register(
        "red_cable",
        () -> new ConnectedCableBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<EnergyCableBlock> RED_WIRE_COATED = BLOCKS.register(
        "red_wire_coated",
        () -> new EnergyCableBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<EnergyCableBlock> RED_WIRE_SEALED = BLOCKS.register(
        "red_wire_sealed",
        () -> new EnergyCableBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(15.0F, 10000.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<EnergyCableSwitchBlock> CABLE_SWITCH = BLOCKS.register(
        "cable_switch",
        () -> new EnergyCableSwitchBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<EnergyCableDetectorBlock> CABLE_DETECTOR = BLOCKS.register(
        "cable_detector",
        () -> new EnergyCableDetectorBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<EnergyCableDiodeBlock> CABLE_DIODE = BLOCKS.register(
        "cable_diode",
        () -> new EnergyCableDiodeBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<EnergyCableGaugeBlock> RED_CABLE_GAUGE = BLOCKS.register(
        "red_cable_gauge",
        () -> new EnergyCableGaugeBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<EnergyCableBlock> RED_CONNECTOR = BLOCKS.register(
        "red_connector",
        () -> new EnergyCableBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<FluidDuctBlock> FLUID_DUCT_MK2 = BLOCKS.register(
        "fluid_duct_mk2",
        () -> new ConnectedDuctBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<FluidDuctBlock> FLUID_DUCT_SOLID = BLOCKS.register(
        "fluid_duct_solid",
        () -> new FluidDuctBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<FluidDuctBlock> FLUID_DUCT_SOLID_SEALED = BLOCKS.register(
        "fluid_duct_solid_sealed",
        () -> new FluidDuctBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(15.0F, 10000.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<AnvilBlock> ANVIL_IRON = registerAnvil("anvil_iron", 1);
    public static final DeferredBlock<AnvilBlock> ANVIL_LEAD = registerAnvil("anvil_lead", 1);
    public static final DeferredBlock<AnvilBlock> ANVIL_STEEL = registerAnvil("anvil_steel", 2);
    public static final DeferredBlock<AnvilBlock> ANVIL_METEORITE = registerAnvil("anvil_meteorite", 3);
    public static final DeferredBlock<AnvilBlock> ANVIL_STARMETAL = registerAnvil("anvil_starmetal", 3);
    public static final DeferredBlock<AnvilBlock> ANVIL_FERROURANIUM = registerAnvil("anvil_ferrouranium", 4);
    public static final DeferredBlock<AnvilBlock> ANVIL_BISMUTH = registerAnvil("anvil_bismuth", 5);
    public static final DeferredBlock<AnvilBlock> ANVIL_SCHRABIDATE = registerAnvil("anvil_schrabidate", 6);
    public static final DeferredBlock<AnvilBlock> ANVIL_DNT = registerAnvil("anvil_dnt", 7);
    public static final DeferredBlock<AnvilBlock> ANVIL_OSMIRIDIUM = registerAnvil("anvil_osmiridium", 8);
    public static final DeferredBlock<AnvilBlock> ANVIL_MURKY = registerAnvil("anvil_murky", 1916169);
    public static final DeferredBlock<BlastFurnaceBlock> MACHINE_DIFURNACE = BLOCKS.register(
        "machine_difurnace_off",
        () -> new BlastFurnaceBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.STONE)
                .lightLevel(state -> state.getValue(BlastFurnaceBlock.LIT) ? 15 : 0)
        )
    );
    public static final DeferredBlock<BlastFurnaceExtensionBlock> MACHINE_DIFURNACE_EXT = BLOCKS.register(
        "machine_difurnace_ext",
        () -> new BlastFurnaceExtensionBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.STONE)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<GrateBlock> STEEL_GRATE = BLOCKS.register(
        "steel_grate",
        () -> new GrateBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 5.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<AssemblerBlock> MACHINE_ASSEMBLER = BLOCKS.register(
        "machine_assembler",
        () -> new AssemblerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 100.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<ChemicalPlantBlock> MACHINE_CHEMPLANT = BLOCKS.register(
        "machine_chemplant",
        () -> new ChemicalPlantBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 100.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CentrifugeBlock> MACHINE_CENTRIFUGE = BLOCKS.register(
        "machine_centrifuge",
        () -> new CentrifugeBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<GasCentrifugeBlock> MACHINE_GASCENT = BLOCKS.register(
        "machine_gascent",
        () -> new GasCentrifugeBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SolderingStationBlock> MACHINE_SOLDERING_STATION = BLOCKS.register(
        "machine_soldering_station",
        () -> new SolderingStationBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CyclotronBlock> MACHINE_CYCLOTRON = BLOCKS.register(
        "machine_cyclotron",
        () -> new CyclotronBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL))
    );
    public static final DeferredBlock<TransmutatorBlock> MACHINE_TRANSMUTATOR = BLOCKS.register(
        "machine_schrabidium_transmutator",
        () -> new TransmutatorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 60.0F).sound(SoundType.METAL))
    );
    public static final DeferredBlock<BreederBlock> MACHINE_REACTOR = BLOCKS.register(
        "machine_reactor",
        () -> new BreederBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL))
    );
    public static final DeferredBlock<WasteDrumBlock> MACHINE_WASTE_DRUM = BLOCKS.register(
        "machine_waste_drum",
        () -> new WasteDrumBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL))
    );
    public static final DeferredBlock<StorageDrumBlock> MACHINE_STORAGE_DRUM = BLOCKS.register(
        "machine_storage_drum",
        () -> new StorageDrumBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL).noOcclusion())
    );
    public static final DeferredBlock<SilexBlock> MACHINE_SILEX = BLOCKS.register(
        "machine_silex",
        () -> new SilexBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL))
    );
    public static final DeferredBlock<FreeElectronLaserBlock> MACHINE_FEL = BLOCKS.register(
        "machine_fel",
        () -> new FreeElectronLaserBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL))
    );
    public static final DeferredBlock<CrystallizerBlock> MACHINE_CRYSTALLIZER = BLOCKS.register(
        "machine_crystallizer",
        () -> new CrystallizerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<HeatBoilerBlock> HEAT_BOILER = BLOCKS.register(
        "heat_boiler",
        () -> new HeatBoilerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<TurbineBlock> MACHINE_TURBINE = BLOCKS.register(
        "machine_turbine",
        () -> new TurbineBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<LargeTurbineBlock> MACHINE_LARGE_TURBINE = BLOCKS.register(
        "machine_large_turbine",
        () -> new LargeTurbineBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<LeviathanTurbineBlock> MACHINE_CHUNGUS = BLOCKS.register(
        "machine_chungus",
        () -> new LeviathanTurbineBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CondenserBlock> MACHINE_CONDENSER = BLOCKS.register(
        "machine_condenser",
        () -> new CondenserBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<PoweredCondenserBlock> MACHINE_CONDENSER_POWERED = BLOCKS.register(
        "machine_condenser_powered",
        () -> new PoweredCondenserBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CoolingTowerBlock> MACHINE_TOWER_SMALL = BLOCKS.register(
        "machine_tower_small",
        () -> new CoolingTowerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<LargeCoolingTowerBlock> MACHINE_TOWER_LARGE = BLOCKS.register(
        "machine_tower_large",
        () -> new LargeCoolingTowerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<FluidTankBlock> MACHINE_FLUIDTANK = BLOCKS.register(
        "machine_fluidtank",
        () -> new FluidTankBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CombustionGeneratorBlock> MACHINE_COAL = BLOCKS.register(
        "machine_coal_off",
        () -> new CombustionGeneratorBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> state.getValue(CombustionGeneratorBlock.LIT) ? 15 : 0)
        )
    );
    public static final DeferredBlock<DieselGeneratorBlock> MACHINE_DIESEL = BLOCKS.register(
        "machine_diesel",
        () -> new DieselGeneratorBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<RadialEngineBlock> MACHINE_SELENIUM = BLOCKS.register(
        "machine_selenium",
        () -> new RadialEngineBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<RTGBlock> MACHINE_RTG_GREY = BLOCKS.register(
        "machine_rtg_grey",
        () -> new RTGBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<RTGFurnaceBlock> MACHINE_RTG_FURNACE = BLOCKS.register(
        "machine_rtg_furnace_off",
        () -> new RTGFurnaceBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> state.getValue(RTGFurnaceBlock.LIT) ? 15 : 0)
        )
    );
    public static final DeferredBlock<RTGBoilerBlock> MACHINE_BOILER_RTG = BLOCKS.register(
        "machine_boiler_rtg_off",
        () -> new RTGBoilerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> state.getValue(RTGBoilerBlock.LIT) ? 15 : 0)
        )
    );
    public static final DeferredBlock<GeothermalGeneratorBlock> MACHINE_GEO = BLOCKS.register(
        "machine_geo",
        () -> new GeothermalGeneratorBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<AmbientRadiationGeneratorBlock> MACHINE_AMGEN = BLOCKS.register(
        "machine_amgen",
        () -> new AmbientRadiationGeneratorBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<IsotopeCellBlock> MACHINE_MINIRTG = BLOCKS.register(
        "machine_minirtg",
        () -> new IsotopeCellBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion(),
            100,
            5_000
        )
    );
    public static final DeferredBlock<IsotopeCellBlock> MACHINE_RTG = BLOCKS.register(
        "machine_rtg",
        () -> new IsotopeCellBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion(),
            500,
            10_000
        )
    );
    public static final DeferredBlock<IsotopeCellBlock> RTG_POLONIUM = BLOCKS.register(
        "rtg_polonium",
        () -> new IsotopeCellBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion(),
            2_500,
            50_000
        )
    );
    public static final DeferredBlock<VacuumDistilleryBlock> MACHINE_VACUUM_DISTILL = BLOCKS.register(
        "machine_vacuum_distill",
        () -> new VacuumDistilleryBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 20.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CatalyticReformerBlock> MACHINE_CATALYTIC_REFORMER = BLOCKS.register(
        "machine_catalytic_reformer",
        () -> new CatalyticReformerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<HydrotreaterBlock> MACHINE_HYDROTREATER = BLOCKS.register(
        "machine_hydrotreater",
        () -> new HydrotreaterBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CokerBlock> MACHINE_COKER = BLOCKS.register(
        "machine_coker",
        () -> new CokerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CombinationOvenBlock> FURNACE_COMBINATION = BLOCKS.register(
        "furnace_combination",
        () -> new CombinationOvenBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<FusionReactorCoreBlock> STRUCT_ITER_CORE = BLOCKS.register(
        "struct_iter_core",
        () -> new FusionReactorCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> 15)
        )
    );
    public static final DeferredBlock<PlasmaHeaterCoreBlock> STRUCT_PLASMA_CORE = BLOCKS.register(
        "struct_plasma_core",
        () -> new PlasmaHeaterCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> 15)
        )
    );
    public static final DeferredBlock<Block> FUSION_CONDUCTOR = registerMetalBlock("fusion_conductor", 5.0F, 10.0F);
    public static final DeferredBlock<Block> FUSION_CENTER = registerMetalBlock("fusion_center", 5.0F, 10.0F);
    public static final DeferredBlock<Block> FUSION_MOTOR = registerMetalBlock("fusion_motor", 5.0F, 10.0F);
    public static final DeferredBlock<Block> FUSION_HEATER = registerMetalBlock("fusion_heater", 5.0F, 10.0F);
    public static final DeferredBlock<FusionReactorBlock> ITER = BLOCKS.register(
        "iter",
        () -> new FusionReactorBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 6000.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<PlasmaHeaterBlock> PLASMA_HEATER = BLOCKS.register(
        "plasma_heater",
        () -> new PlasmaHeaterBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 6000.0F)
                .sound(SoundType.METAL)
        )
    );
    /** Pipes that only look like something flows in them. */
    public static final List<DeferredBlock<RotatedPillarBlock>> DECO_PIPES = Stream.of("", "_rim", "_framed", "_quad")
        .flatMap(shape -> Stream.of("", "_rusted", "_green", "_green_rusted", "_red", "_marked").map(look -> "deco_pipe" + shape + look))
        .map(name -> BLOCKS.register(name, () -> new RotatedPillarBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(2.0F, 5.0F).sound(SoundType.METAL).noOcclusion()
        )))
        .toList();
    public static final DeferredBlock<DarkFusionCoreBlock> DFC_CORE = BLOCKS.register(
        "dfc_core",
        () -> new DarkFusionCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> 15)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<DarkFusionComponentBlock> DFC_EMITTER = registerDarkFusionComponent(DarkFusionComponentBlock.Kind.EMITTER);
    public static final DeferredBlock<DarkFusionComponentBlock> DFC_INJECTOR = registerDarkFusionComponent(DarkFusionComponentBlock.Kind.INJECTOR);
    public static final DeferredBlock<DarkFusionComponentBlock> DFC_RECEIVER = registerDarkFusionComponent(DarkFusionComponentBlock.Kind.RECEIVER);
    public static final DeferredBlock<DarkFusionComponentBlock> DFC_STABILIZER = registerDarkFusionComponent(DarkFusionComponentBlock.Kind.STABILIZER);
    public static final DeferredBlock<TungstenCrateBlock> CRATE_TUNGSTEN = BLOCKS.register(
        "crate_tungsten",
        () -> new TungstenCrateBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(7.5F, 300.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<ColliderCoreBlock> HADRON_CORE = BLOCKS.register(
        "hadron_core",
        () -> new ColliderCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<ColliderPlugBlock> HADRON_POWER = BLOCKS.register(
        "hadron_power",
        () -> new ColliderPlugBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<ColliderDiodeBlock> HADRON_DIODE = BLOCKS.register(
        "hadron_diode",
        () -> new ColliderDiodeBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<ColliderAccessBlock> HADRON_ACCESS = BLOCKS.register(
        "hadron_access",
        () -> new ColliderAccessBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SafeCoreBlock> FWATZ_CORE = BLOCKS.register(
        "fwatz_core",
        () -> new SafeCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> 15)
        )
    );
    public static final DeferredBlock<SafeHatchBlock> FWATZ_HATCH = BLOCKS.register(
        "fwatz_hatch",
        () -> new SafeHatchBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<Block> FWATZ_COOLER = registerMetalBlock("fwatz_cooler", 5.0F, 10.0F);
    public static final DeferredBlock<Block> FWATZ_CONDUCTOR = registerMetalBlock("fwatz_conductor", 5.0F, 10.0F);
    public static final DeferredBlock<PlasmaBlock> FWATZ_PLASMA = BLOCKS.register(
        "fwatz_plasma",
        () -> new PlasmaBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.FIRE)
                .strength(5.0F, 6000.0F)
                .sound(SoundType.GLASS)
                .lightLevel(state -> 15)
                .noCollission()
                .noOcclusion()
                .noLootTable()
                .randomTicks()
        )
    );
    public static final DeferredBlock<Block> NTM_DIRT = BLOCKS.registerSimpleBlock("ntm_dirt", BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.DIRT));
    public static final DeferredBlock<SupplyCrateBlock> CRATE = BLOCKS.register(
        "crate",
        () -> new SupplyCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(5.0F, 10.0F).sound(SoundType.WOOD).noLootTable())
    );
    public static final DeferredBlock<SupplyCrateBlock> CRATE_WEAPON = BLOCKS.register(
        "crate_weapon",
        () -> new SupplyCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(5.0F, 10.0F).sound(SoundType.WOOD).noLootTable())
    );
    public static final DeferredBlock<SupplyCrateBlock> CRATE_LEAD = BLOCKS.register(
        "crate_lead",
        () -> new SupplyCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).sound(SoundType.METAL).noLootTable())
    );
    public static final DeferredBlock<SupplyCrateBlock> CRATE_METAL = BLOCKS.register(
        "crate_metal",
        () -> new SupplyCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).sound(SoundType.METAL).noLootTable())
    );
    public static final DeferredBlock<SupplyCrateBlock> CRATE_RED = BLOCKS.register(
        "crate_red",
        () -> new SupplyCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).sound(SoundType.METAL).noLootTable())
    );
    public static final DeferredBlock<SmashableCrateBlock> CRATE_CAN = BLOCKS.register(
        "crate_can",
        () -> new SmashableCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F, 2.5F).sound(SoundType.WOOD).noOcclusion())
    );
    public static final DeferredBlock<Block> CRATE_JUNGLE = BLOCKS.register(
        "crate_jungle",
        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.0F, 2.5F).sound(SoundType.STONE))
    );
    public static final DeferredBlock<Block> CRATE_AMMO = BLOCKS.register(
        "crate_ammo",
        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F, 2.5F).sound(SoundType.METAL))
    );
    public static final DeferredBlock<DudBlock> CRASHED_BOMB_BALEFIRE = BLOCKS.register(
        "crashed_bomb_balefire",
        () -> new DudBlock(DudBlock.Type.BALEFIRE, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(55.0F, 100.0F).sound(SoundType.METAL).noOcclusion().noLootTable())
    );
    public static final DeferredBlock<DudBlock> CRASHED_BOMB_CONVENTIONAL = BLOCKS.register(
        "crashed_bomb_conventional",
        () -> new DudBlock(DudBlock.Type.CONVENTIONAL, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(55.0F, 100.0F).sound(SoundType.METAL).noOcclusion().noLootTable())
    );
    public static final DeferredBlock<DudBlock> CRASHED_BOMB_NUKE = BLOCKS.register(
        "crashed_bomb_nuke",
        () -> new DudBlock(DudBlock.Type.NUKE, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(55.0F, 100.0F).sound(SoundType.METAL).noOcclusion().noLootTable())
    );
    public static final DeferredBlock<DudBlock> CRASHED_BOMB_SALTED = BLOCKS.register(
        "crashed_bomb_salted",
        () -> new DudBlock(DudBlock.Type.SALTED, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(55.0F, 100.0F).sound(SoundType.METAL).noOcclusion().noLootTable())
    );
    public static final DeferredBlock<DoorBlock> DOOR_METAL = registerDoor("door_metal", 5.0F, 5.0F);
    public static final DeferredBlock<DoorBlock> DOOR_OFFICE = registerDoor("door_office", 10.0F, 10.0F);
    public static final DeferredBlock<DoorBlock> DOOR_BUNKER = registerDoor("door_bunker", 10.0F, 100.0F);
    public static final DeferredBlock<KeyForgeBlock> MACHINE_KEYFORGE = BLOCKS.register(
        "machine_keyforge",
        () -> new KeyForgeBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SirenBlock> MACHINE_SIREN = BLOCKS.register(
        "machine_siren",
        () -> new SirenBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );

    /** Made of metal, yet they open by hand. */
    private static DeferredBlock<DoorBlock> registerDoor(String name, float hardness, float resistance) {
        return BLOCKS.register(name, () -> new DoorBlock(
            new BlockSetType(
                HbmNuclearTech.MODID + ":" + name, true, true, false, BlockSetType.PressurePlateSensitivity.EVERYTHING, SoundType.METAL,
                HbmSoundEvents.BLOCK_CLOSE_DOOR, HbmSoundEvents.BLOCK_OPEN_DOOR, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON),
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(hardness, resistance).sound(SoundType.METAL)
                .noOcclusion().pushReaction(PushReaction.DESTROY)
        ));
    }

    public static final DeferredBlock<CompactLauncherCoreBlock> STRUCT_LAUNCHER_CORE = BLOCKS.register(
        "struct_launcher_core",
        () -> new CompactLauncherCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<LaunchTableCoreBlock> STRUCT_LAUNCHER_CORE_LARGE = BLOCKS.register(
        "struct_launcher_core_large",
        () -> new LaunchTableCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CompactLauncherBlock> COMPACT_LAUNCHER = BLOCKS.register(
        "compact_launcher",
        () -> new CompactLauncherBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<LaunchTableBlock> LAUNCH_TABLE = BLOCKS.register(
        "launch_table",
        () -> new LaunchTableBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<MissileAssemblyBlock> MACHINE_MISSILE_ASSEMBLY = BLOCKS.register(
        "machine_missile_assembly",
        () -> new MissileAssemblyBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<TeleporterBlock> MACHINE_TELEPORTER = BLOCKS.register(
        "machine_teleporter",
        () -> new TeleporterBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<PylonBlock> RED_PYLON = BLOCKS.register(
        "red_pylon",
        () -> new PylonBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<LargePylonBlock> RED_PYLON_LARGE = BLOCKS.register(
        "red_pylon_large",
        () -> new LargePylonBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SubstationBlock> SUBSTATION = BLOCKS.register(
        "substation",
        () -> new SubstationBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SolarBoilerBlock> MACHINE_SOLAR_BOILER = BLOCKS.register(
        "machine_solar_boiler",
        () -> new SolarBoilerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SolarMirrorBlock> SOLAR_MIRROR = BLOCKS.register(
        "solar_mirror",
        () -> new SolarMirrorBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<WatzCoreBlock> STRUCT_WATZ_CORE = BLOCKS.register(
        "struct_watz_core",
        () -> new WatzCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> 15)
        )
    );
    public static final DeferredBlock<WatzBlock> WATZ = BLOCKS.register(
        "watz",
        () -> new WatzBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<WatzPumpBlock> WATZ_PUMP = BLOCKS.register(
        "watz_pump",
        () -> new WatzPumpBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<Block> WATZ_CASING = registerMetalBlock("watz_casing", 5.0F, 10.0F);
    public static final DeferredBlock<Block> WATZ_CASING_TOOLED = registerMetalBlock("watz_casing_tooled", 5.0F, 10.0F);
    public static final DeferredBlock<Block> CLUSTER_IRON = registerOreBlock("cluster_iron", 0, 35.0F);
    public static final DeferredBlock<Block> CLUSTER_TITANIUM = registerOreBlock("cluster_titanium", 0, 35.0F);
    public static final DeferredBlock<Block> CLUSTER_ALUMINIUM = registerOreBlock("cluster_aluminium", 0, 35.0F);
    public static final DeferredBlock<Block> CLUSTER_COPPER = registerOreBlock("cluster_copper", 0, 35.0F);
    public static final DeferredBlock<Block> CLUSTER_DEPTH_IRON = registerStoneBlock("cluster_depth_iron", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> CLUSTER_DEPTH_TITANIUM = registerStoneBlock("cluster_depth_titanium", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> CLUSTER_DEPTH_TUNGSTEN = registerStoneBlock("cluster_depth_tungsten", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> ORE_DEPTH_CINNEBAR = registerStoneBlock("ore_depth_cinnebar", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> ORE_DEPTH_ZIRCONIUM = registerStoneBlock("ore_depth_zirconium", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> ORE_DEPTH_BORAX = registerStoneBlock("ore_depth_borax", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> ORE_DEPTH_NETHER_NEODYMIUM = registerStoneBlock("ore_depth_nether_neodymium", MapColor.NETHER, 5.0F, 10.0F);
    public static final DeferredBlock<Block> ORE_DEPTH_NETHER_NITAN = registerStoneBlock("ore_depth_nether_nitan", MapColor.NETHER, 5.0F, 10.0F);
    public static final DeferredBlock<SmolderingOreBlock> ORE_NETHER_COAL = BLOCKS.register("ore_nether_coal",
        () -> new SmolderingOreBlock(SmolderingOreBlock.Kind.COAL, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).requiresCorrectToolForDrops().strength(0.4F, 10.0F).sound(SoundType.NETHERRACK).lightLevel(state -> 10)));
    public static final DeferredBlock<SmolderingOreBlock> ORE_NETHER_SMOLDERING = BLOCKS.register("ore_nether_smoldering",
        () -> new SmolderingOreBlock(SmolderingOreBlock.Kind.PHOSPHORUS, BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).requiresCorrectToolForDrops().strength(0.4F, 10.0F).sound(SoundType.NETHERRACK).lightLevel(state -> 15)));
    public static final DeferredBlock<PorousStoneBlock> STONE_POROUS = BLOCKS.register("stone_porous",
        () -> new PorousStoneBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(1.5F, 30.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<HydroreactiveBlock> BLOCK_LITHIUM = BLOCKS.register("block_lithium",
        () -> new HydroreactiveBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<Block> BLOCK_COLTAN = registerMetalBlock("block_coltan", 5.0F, 30.0F);
    public static final DeferredBlock<Block> BLOCK_WASTE = registerRadioactiveBlock("block_waste", MapColor.METAL, 5.0F, 10.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_WASTE_PAINTED = registerRadioactiveBlock("block_waste_painted", MapColor.COLOR_YELLOW, 5.0F, 10.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_WASTE_VITRIFIED = registerRadioactiveBlock("block_waste_vitrified", MapColor.METAL, 5.0F, 10.0F, SoundType.METAL);
    public static final DeferredBlock<GasBlock> GAS_RADON = registerGas("gas_radon", GasBlock.Kind.RADON);
    public static final DeferredBlock<GasBlock> GAS_RADON_DENSE = registerGas("gas_radon_dense", GasBlock.Kind.RADON_DENSE);
    public static final DeferredBlock<GasBlock> GAS_RADON_TOMB = registerGas("gas_radon_tomb", GasBlock.Kind.RADON_TOMB);
    public static final DeferredBlock<GasBlock> GAS_MONOXIDE = registerGas("gas_monoxide", GasBlock.Kind.MONOXIDE);
    public static final DeferredBlock<GasBlock> GAS_ASBESTOS = registerGas("gas_asbestos", GasBlock.Kind.ASBESTOS);
    public static final DeferredBlock<GasBlock> GAS_COAL = registerGas("gas_coal", GasBlock.Kind.COAL);
    public static final DeferredBlock<GasBlock> GAS_FLAMMABLE = registerGas("gas_flammable", GasBlock.Kind.FLAMMABLE);
    public static final DeferredBlock<GasBlock> GAS_EXPLOSIVE = registerGas("gas_explosive", GasBlock.Kind.EXPLOSIVE);
    public static final DeferredBlock<ChlorineGasBlock> CHLORINE_GAS = BLOCKS.register("chlorine_gas", () -> new ChlorineGasBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).sound(SoundType.WOOL)));
    public static final DeferredBlock<VentBlock> VENT_CHLORINE = registerVent("vent_chlorine", PoisonCloudEntity.Kind.CHLORINE, 1.5D);
    public static final DeferredBlock<VentBlock> VENT_CLOUD = registerVent("vent_cloud", PoisonCloudEntity.Kind.CORROSIVE, 1.75D);
    public static final DeferredBlock<VentBlock> VENT_PINK_CLOUD = registerVent("vent_pink_cloud", PoisonCloudEntity.Kind.PINK, 2.0D);
    public static final DeferredBlock<VentBlock> VENT_CHLORINE_SEAL = registerVent("vent_chlorine_seal", null, 0.0D);
    public static final DeferredBlock<CloudResidueBlock> RESIDUE = BLOCKS.register("residue",
        () -> new CloudResidueBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F, 0.5F).noCollission().noOcclusion()));
    public static final DeferredBlock<GeyserBlock> GEYSIR_WATER = registerGeyser("geysir_water", GeyserBlock.Kind.WATER, MapColor.STONE, 5.0F);
    public static final DeferredBlock<GeyserBlock> GEYSIR_CHLORINE = registerGeyser("geysir_chlorine", GeyserBlock.Kind.CHLORINE, MapColor.STONE, 5.0F);
    public static final DeferredBlock<GeyserBlock> GEYSIR_VAPOR = registerGeyser("geysir_vapor", GeyserBlock.Kind.VAPOR, MapColor.STONE, 5.0F);
    public static final DeferredBlock<GeyserBlock> GEYSIR_NETHER = registerGeyser("geysir_nether", GeyserBlock.Kind.NETHER, MapColor.NETHER, 2.0F);
    public static final DeferredBlock<OilyCoalBlock> ORE_COAL_OIL = BLOCKS.register("ore_coal_oil",
        () -> new OilyCoalBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(5.0F, 15.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<SmolderingOreBlock> ORE_COAL_OIL_BURNING = BLOCKS.register("ore_coal_oil_burning",
        () -> new SmolderingOreBlock(SmolderingOreBlock.Kind.OILY_COAL, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().noLootTable().strength(5.0F, 15.0F).sound(SoundType.STONE).lightLevel(state -> 10)));
    public static final DeferredBlock<VolatileBarrelBlock> RED_BARREL = BLOCKS.register("red_barrel",
        () -> new VolatileBarrelBlock(VolatileBarrelBlock.Contents.FUEL, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F, 2.5F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<VolatileBarrelBlock> PINK_BARREL = BLOCKS.register("pink_barrel",
        () -> new VolatileBarrelBlock(VolatileBarrelBlock.Contents.FUEL, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.5F, 2.5F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<VolatileBarrelBlock> LOX_BARREL = BLOCKS.register("lox_barrel",
        () -> new VolatileBarrelBlock(VolatileBarrelBlock.Contents.OXYGEN, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.5F, 2.5F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<VolatileBarrelBlock> TAINT_BARREL = BLOCKS.register("taint_barrel",
        () -> new VolatileBarrelBlock(VolatileBarrelBlock.Contents.TAINT, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(0.5F, 2.5F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<WasteBarrelBlock> YELLOW_BARREL = BLOCKS.register("yellow_barrel",
        () -> new WasteBarrelBlock(5.0F, 75.0F, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.5F, 2.5F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<WasteBarrelBlock> VITRIFIED_BARREL = BLOCKS.register("vitrified_barrel",
        () -> new WasteBarrelBlock(0.5F, 5.0F, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.5F, 2.5F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<LandmineBlock> MINE_AP = BLOCKS.register("mine_ap",
        () -> new LandmineBlock(LandmineBlock.Type.ANTI_PERSONNEL, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F, 1.0F).sound(SoundType.METAL).noOcclusion().noLootTable()));
    public static final DeferredBlock<LandmineBlock> MINE_HE = BLOCKS.register("mine_he",
        () -> new LandmineBlock(LandmineBlock.Type.ANTI_TANK, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F, 1.0F).sound(SoundType.METAL).noOcclusion().noLootTable()));
    public static final DeferredBlock<LandmineBlock> MINE_SHRAP = BLOCKS.register("mine_shrap",
        () -> new LandmineBlock(LandmineBlock.Type.SHRAPNEL, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F, 1.0F).sound(SoundType.METAL).noOcclusion().noLootTable()));
    public static final DeferredBlock<LandmineBlock> MINE_FAT = BLOCKS.register("mine_fat",
        () -> new LandmineBlock(LandmineBlock.Type.NUCLEAR, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F, 1.0F).sound(SoundType.METAL).noOcclusion().noLootTable()));
    public static final DeferredBlock<BarbedWireBlock> BARBED_WIRE = BLOCKS.register("barbed_wire",
        () -> new BarbedWireBlock(BarbedWireBlock.Coating.NONE, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL).noCollission().noOcclusion()));
    public static final DeferredBlock<BarbedWireBlock> BARBED_WIRE_FIRE = BLOCKS.register("barbed_wire_fire",
        () -> new BarbedWireBlock(BarbedWireBlock.Coating.FIRE, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL).noCollission().noOcclusion()));
    public static final DeferredBlock<BarbedWireBlock> BARBED_WIRE_POISON = BLOCKS.register("barbed_wire_poison",
        () -> new BarbedWireBlock(BarbedWireBlock.Coating.POISON, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL).noCollission().noOcclusion()));
    public static final DeferredBlock<BarbedWireBlock> BARBED_WIRE_ACID = BLOCKS.register("barbed_wire_acid",
        () -> new BarbedWireBlock(BarbedWireBlock.Coating.ACID, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL).noCollission().noOcclusion()));
    public static final DeferredBlock<BarbedWireBlock> BARBED_WIRE_WITHER = BLOCKS.register("barbed_wire_wither",
        () -> new BarbedWireBlock(BarbedWireBlock.Coating.WITHER, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL).noCollission().noOcclusion()));
    public static final DeferredBlock<BarbedWireBlock> BARBED_WIRE_ULTRADEATH = BLOCKS.register("barbed_wire_ultradeath",
        () -> new BarbedWireBlock(BarbedWireBlock.Coating.PINK_CLOUD, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL).noCollission().noOcclusion()));
    public static final DeferredBlock<SpikesBlock> SPIKES = BLOCKS.register("spikes",
        () -> new SpikesBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(2.5F, 5.0F).sound(SoundType.METAL).noCollission().noOcclusion()));
    public static final DeferredBlock<RadiationAbsorberBlock> ABSORBER = BLOCKS.register("absorber",
        () -> new RadiationAbsorberBlock(2.5F, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<RadiationAbsorberBlock> ABSORBER_RED = BLOCKS.register("absorber_red",
        () -> new RadiationAbsorberBlock(10.0F, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<RadiationAbsorberBlock> ABSORBER_GREEN = BLOCKS.register("absorber_green",
        () -> new RadiationAbsorberBlock(100.0F, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<RadiationAbsorberBlock> ABSORBER_PINK = BLOCKS.register("absorber_pink",
        () -> new RadiationAbsorberBlock(10000.0F, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<DecontaminatorBlock> DECON = BLOCKS.register("decon",
        () -> new DecontaminatorBlock(0.5F, 0.0F, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<DecontaminatorBlock> DECON_DIGAMMA = BLOCKS.register("decon_digamma",
        () -> new DecontaminatorBlock(0.0F, 0.001F, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<RadiationSensorBlock> RADSENSOR = BLOCKS.register("radsensor",
        () -> new RadiationSensorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<ExplosiveBlock> DET_MINER = BLOCKS.register("det_miner",
        () -> new ExplosiveBlock(ExplosiveBlock.Charge.MINING, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.1F, 0.0F).sound(SoundType.METAL).noLootTable()));
    public static final DeferredBlock<ExplosiveBlock> DET_BALE = registerExplosive("det_bale", ExplosiveBlock.Charge.BALEFIRE);
    public static final DeferredBlock<PlasticExplosiveBlock> BLOCK_SEMTEX = BLOCKS.register("block_semtex",
        () -> new PlasticExplosiveBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0F, 2.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<ExplosiveBlock> THERM_ENDO = BLOCKS.register("therm_endo",
        () -> new ExplosiveBlock(ExplosiveBlock.Charge.ENDOTHERMIC, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6000.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<ExplosiveBlock> THERM_EXO = BLOCKS.register("therm_exo",
        () -> new ExplosiveBlock(ExplosiveBlock.Charge.EXOTHERMIC, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6000.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<ExplosiveBlock> EMP_BOMB = BLOCKS.register("emp_bomb",
        () -> new ExplosiveBlock(ExplosiveBlock.Charge.EMP, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6000.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<ExplosiveBlock> FLOAT_BOMB = BLOCKS.register("float_bomb",
        () -> new ExplosiveBlock(ExplosiveBlock.Charge.LEVITATION, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6000.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<ExplosiveBlock> FLAME_WAR = BLOCKS.register("flame_war",
        () -> new ExplosiveBlock(ExplosiveBlock.Charge.FLAME_WAR, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 6000.0F).sound(SoundType.METAL)));
    public static final DeferredBlock<RotatedPillarBlock> PINK_LOG = BLOCKS.register("pink_log",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.5F, 2.5F).sound(SoundType.WOOD)));
    public static final DeferredBlock<WarningMessageBlock> BRICK_CONCRETE_MARKED = BLOCKS.register("brick_concrete_marked",
        () -> new WarningMessageBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(15.0F, 1500.0F).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> BARRICADE = BLOCKS.register("barricade",
        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.0F, 2.5F).sound(SoundType.SAND).noLootTable()));
    public static final DeferredBlock<MetalFenceBlock> FENCE_METAL = BLOCKS.register("fence_metal",
        () -> new MetalFenceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops().strength(15.0F, 0.25F).sound(SoundType.METAL)));
    public static final DeferredBlock<DungeonChainBlock> DUNGEON_CHAIN = BLOCKS.register("dungeon_chain",
        () -> new DungeonChainBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.25F, 2.0F).sound(SoundType.CHAIN).noCollission().noOcclusion()));
    public static final DeferredBlock<LadderBlock> LADDER_RED = BLOCKS.register("ladder_red",
        () -> new LadderBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.25F, 2.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<LadderTopBlock> LADDER_RED_TOP = BLOCKS.register("ladder_red_top",
        () -> new LadderTopBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.25F, 2.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<RailingBlock> RAILING_NORMAL = BLOCKS.register("railing_normal",
        () -> new RailingBlock(false, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.25F, 2.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<RailingBlock> RAILING_BEND = BLOCKS.register("railing_bend",
        () -> new RailingBlock(true, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.25F, 2.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<RailingBlock> RAILING_END_FLOOR = BLOCKS.register("railing_end_floor",
        () -> new RailingBlock(false, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.25F, 2.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<RailingBlock> RAILING_END_SELF = BLOCKS.register("railing_end_self",
        () -> new RailingBlock(false, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.25F, 2.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<RailingBlock> RAILING_END_FLIPPED_FLOOR = BLOCKS.register("railing_end_flipped_floor",
        () -> new RailingBlock(false, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.25F, 2.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<RailingBlock> RAILING_END_FLIPPED_SELF = BLOCKS.register("railing_end_flipped_self",
        () -> new RailingBlock(false, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.25F, 2.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<Block> STEEL_POLES = registerHorizontalDecoBlock("steel_poles", 5.0F, 15.0F, direction -> Shapes.block());
    public static final DeferredBlock<Block> TAPE_RECORDER = registerHorizontalDecoBlock("tape_recorder", 5.0F, 15.0F, direction -> Shapes.block());
    public static final DeferredBlock<Block> POLE_SATELLITE_RECEIVER = registerHorizontalDecoBlock("pole_satellite_receiver", 5.0F, 15.0F, direction -> Shapes.block());
    public static final DeferredBlock<Block> POLE_TOP = BLOCKS.register("pole_top",
        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 15.0F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<RedstoneLampBlock> REINFORCED_LAMP_OFF = BLOCKS.register("reinforced_lamp_off",
        () -> new RedstoneLampBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(15.0F, 300.0F).sound(SoundType.STONE).lightLevel(state -> state.getValue(RedstoneLampBlock.LIT) ? 15 : 0)));
    public static final DeferredBlock<LargeDoorBlock> SMALL_HATCH = registerLargeDoor(LargeDoor.SMALL_HATCH, 100.0F, 1000.0F);
    public static final DeferredBlock<LargeDoorBlock> SLIDING_SEAL_DOOR = registerLargeDoor(LargeDoor.SLIDING_SEAL_DOOR, 10.0F, 1000.0F);
    public static final DeferredBlock<LargeDoorBlock> SLIDING_GATE_DOOR = registerLargeDoor(LargeDoor.SLIDING_GATE_DOOR, 100.0F, 10000.0F);
    public static final DeferredBlock<LargeDoorBlock> QE_CONTAINMENT = registerLargeDoor(LargeDoor.QE_CONTAINMENT, 100.0F, 10000.0F);
    public static final DeferredBlock<LargeDoorBlock> QE_SLIDING = registerLargeDoor(LargeDoor.QE_SLIDING, 100.0F, 1000.0F);
    public static final DeferredBlock<LargeDoorBlock> FIRE_DOOR = registerLargeDoor(LargeDoor.FIRE_DOOR, 100.0F, 10000.0F);
    public static final DeferredBlock<LargeDoorBlock> WATER_DOOR = registerLargeDoor(LargeDoor.WATER_DOOR, 50.0F, 500.0F);
    public static final DeferredBlock<LargeDoorBlock> SECURE_ACCESS_DOOR = registerLargeDoor(LargeDoor.SECURE_ACCESS_DOOR, 200.0F, 20000.0F);
    public static final DeferredBlock<LargeDoorBlock> ROUND_AIRLOCK_DOOR = registerLargeDoor(LargeDoor.ROUND_AIRLOCK_DOOR, 100.0F, 10000.0F);
    public static final DeferredBlock<LargeDoorBlock> LARGE_VEHICLE_DOOR = registerLargeDoor(LargeDoor.LARGE_VEHICLE_DOOR, 100.0F, 10000.0F);
    public static final DeferredBlock<LargeDoorBlock> TRANSITION_SEAL = registerLargeDoor(LargeDoor.TRANSITION_SEAL, 1000.0F, 1000000.0F);
    public static final DeferredBlock<LargeDoorBlock> SLIDING_BLAST_DOOR = registerLargeDoor(LargeDoor.SLIDING_BLAST_DOOR, 150.0F, 7500.0F);
    public static final DeferredBlock<LargeDoorBlock> SLIDING_BLAST_DOOR_2 = registerLargeDoor(LargeDoor.SLIDING_BLAST_DOOR_2, 150.0F, 7500.0F);
    public static final DeferredBlock<LargeDoorBlock> VAULT_DOOR = registerLargeDoor(LargeDoor.VAULT_DOOR, 500.0F, 36000.0F);
    public static final DeferredBlock<LargeDoorBlock> BLAST_DOOR = registerLargeDoor(LargeDoor.BLAST_DOOR, 250.0F, 18000.0F);
    public static final DeferredBlock<LargeDoorBlock> SILO_HATCH = registerLargeDoor(LargeDoor.SILO_HATCH, 10.0F, 5000.0F);
    public static final DeferredBlock<SealControllerBlock> SEAL_CONTROLLER = BLOCKS.register(
        "seal_controller",
        () -> new SealControllerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(10.0F, 100.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SealHatchBlock> SEAL_HATCH = BLOCKS.register(
        "seal_hatch",
        () -> new SealHatchBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(-1.0F, 3600000.0F)
                .noLootTable()
                .pushReaction(PushReaction.BLOCK)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SatelliteLinkerBlock> MACHINE_SATLINKER = BLOCKS.register(
        "machine_satlinker",
        () -> new SatelliteLinkerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<RadarBlock> MACHINE_RADAR = BLOCKS.register(
        "machine_radar",
        () -> new RadarBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SatelliteDockBlock> SAT_DOCK = BLOCKS.register(
        "sat_dock",
        () -> new SatelliteDockBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SoyuzLauncherBlock> SOYUZ_LAUNCHER = BLOCKS.register(
        "soyuz_launcher",
        () -> new SoyuzLauncherBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SoyuzCoreBlock> STRUCT_SOYUZ_CORE = BLOCKS.register(
        "struct_soyuz_core",
        () -> new SoyuzCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SoyuzCapsuleBlock> SOYUZ_CAPSULE = BLOCKS.register(
        "soyuz_capsule",
        () -> new SoyuzCapsuleBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SmallReactorBlock> MACHINE_REACTOR_SMALL = BLOCKS.register(
        "machine_reactor_small",
        () -> new SmallReactorBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<ReactorElementBlock> REACTOR_ELEMENT = BLOCKS.register(
        "reactor_element",
        () -> new ReactorElementBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<Block> REACTOR_CONTROL = registerMetalBlock("reactor_control", 5.0F, 10.0F);
    public static final DeferredBlock<Block> REACTOR_CONDUCTOR = registerMetalBlock("reactor_conductor", 5.0F, 10.0F);
    public static final DeferredBlock<LargeReactorCoreBlock> REACTOR_COMPUTER = BLOCKS.register(
        "reactor_computer",
        () -> new LargeReactorCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CoreHatchBlock> REACTOR_HATCH = BLOCKS.register(
        "reactor_hatch",
        () -> new CoreHatchBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 1000.0F)
                .sound(SoundType.METAL),
            LargeReactorBlockEntity.HATCH_DISTANCE, "chat.bigreactor"
        )
    );
    public static final DeferredBlock<CoreHatchBlock> REACTOR_EJECTOR = BLOCKS.register(
        "reactor_ejector",
        () -> new CoreHatchBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 1000.0F)
                .sound(SoundType.METAL),
            LargeReactorBlockEntity.HATCH_DISTANCE, "chat.bigreactor"
        )
    );
    public static final DeferredBlock<CoreHatchBlock> REACTOR_INSERTER = BLOCKS.register(
        "reactor_inserter",
        () -> new CoreHatchBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 1000.0F)
                .sound(SoundType.METAL),
            LargeReactorBlockEntity.HATCH_DISTANCE, "chat.bigreactor"
        )
    );
    public static final DeferredBlock<ReactorControlBlock> MACHINE_CONTROLLER = BLOCKS.register(
        "machine_controller",
        () -> new ReactorControlBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CoreHatchBlock> FACTORY_TITANIUM_FURNACE = BLOCKS.register(
        "factory_titanium_furnace",
        () -> new CoreHatchBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL),
            1, "chat.factory"
        )
    );
    public static final DeferredBlock<Block> FACTORY_TITANIUM_CONDUCTOR = registerMetalBlock("factory_titanium_conductor", 5.0F, 10.0F);
    public static final DeferredBlock<FactoryCoreBlock> FACTORY_TITANIUM_CORE = BLOCKS.register(
        "factory_titanium_core",
        () -> new FactoryCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL),
            FactoryTier.TITANIUM
        )
    );
    public static final DeferredBlock<CoreHatchBlock> FACTORY_ADVANCED_FURNACE = BLOCKS.register(
        "factory_advanced_furnace",
        () -> new CoreHatchBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL),
            1, "chat.factoryadvanced"
        )
    );
    public static final DeferredBlock<Block> FACTORY_ADVANCED_CONDUCTOR = registerMetalBlock("factory_advanced_conductor", 5.0F, 10.0F);
    public static final DeferredBlock<FactoryCoreBlock> FACTORY_ADVANCED_CORE = BLOCKS.register(
        "factory_advanced_core",
        () -> new FactoryCoreBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL),
            FactoryTier.ADVANCED
        )
    );
    public static final DeferredBlock<CreatureAssemblerBlock> METEOR_SPAWNER = BLOCKS.register(
        "meteor_spawner",
        () -> new CreatureAssemblerBlock(
            random -> random.nextInt(5) == 0 ? HbmEntityTypes.ENTITY_TESLA_CRAB.get() : HbmEntityTypes.ENTITY_CYBER_CRAB.get(), CyberCrabEntity.class, 7, 5.0D,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .requiresCorrectToolForDrops()
                .strength(15.0F, 900.0F)
                .noLootTable()
        )
    );
    public static final DeferredBlock<CreatureAssemblerBlock> GLOW_SPAWNER = BLOCKS.register(
        "glow_spawner",
        () -> new CreatureAssemblerBlock(
            random -> HbmEntityTypes.ENTITY_GLOWING_ONE.get(), GlowingOneEntity.class, 4, 10.0D,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GREEN)
                .requiresCorrectToolForDrops()
                .strength(15.0F, 900.0F)
                .noLootTable()
        )
    );
    public static final DeferredBlock<IronFurnaceBlock> FURNACE_IRON = BLOCKS.register(
        "furnace_iron",
        () -> new IronFurnaceBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SteelFurnaceBlock> FURNACE_STEEL = BLOCKS.register(
        "furnace_steel",
        () -> new SteelFurnaceBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<NuclearFurnaceBlock> MACHINE_NUKE_FURNACE = BLOCKS.register(
        "machine_nuke_furnace_off",
        () -> new NuclearFurnaceBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> state.getValue(NuclearFurnaceBlock.LIT) ? 13 : 0)
        )
    );
    public static final DeferredBlock<ArcFurnaceBlock> MACHINE_ARC_FURNACE = BLOCKS.register(
        "machine_arc_furnace_off",
        () -> new ArcFurnaceBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> state.getValue(ArcFurnaceBlock.LIT) ? 13 : 0)
        )
    );
    public static final DeferredBlock<MicrowaveBlock> MACHINE_MICROWAVE = BLOCKS.register(
        "machine_microwave",
        () -> new MicrowaveBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<BigTankBlock> MACHINE_BAT9000 = BLOCKS.register(
        "machine_bat9000",
        () -> new BigTankBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<MagneticTankBlock> MACHINE_ORBUS = BLOCKS.register(
        "machine_orbus",
        () -> new MagneticTankBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<TurbofanBlock> MACHINE_TURBOFAN = BLOCKS.register(
        "machine_turbofan",
        () -> new TurbofanBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<RadiationEngineBlock> MACHINE_RADGEN = BLOCKS.register(
        "machine_radgen",
        () -> new RadiationEngineBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<TeslaCoilBlock> TESLA = BLOCKS.register(
        "tesla",
        () -> new TeslaCoilBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<ModularBombBlock> NUKE_CUSTOM = BLOCKS.register(
        "nuke_custom",
        () -> new ModularBombBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 6000.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<BalefireBombBlock> NUKE_FSTBMB = BLOCKS.register(
        "nuke_fstbmb",
        () -> new BalefireBombBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5.0F, 6000.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<MultiPurposeBombBlock> BOMB_MULTI = BLOCKS.register(
        "bomb_multi",
        () -> new MultiPurposeBombBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(0.5F, 6000.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        )
    );
    public static final DeferredBlock<FireworkBatteryBlock> FIREWORKS = BLOCKS.register(
        "fireworks",
        () -> new FireworkBatteryBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(0.5F, 5.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<DemonLampBlock> LAMP_DEMON = BLOCKS.register(
        "lamp_demon",
        () -> new DemonLampBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(3.0F, 3.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .lightLevel(state -> 15)
        )
    );
    public static final DeferredBlock<SpinnyLightBlock> SPINNY_LIGHT = BLOCKS.register(
        "spinny_light",
        () -> new SpinnyLightBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(0.5F, 5.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
                .noCollission()
                .lightLevel(state -> state.getValue(SpinnyLightBlock.POWERED) ? 5 : 0)
        )
    );
    public static final DeferredBlock<TurretChipLinkerBlock> MACHINE_TELELINKER = BLOCKS.register(
        "machine_telelinker",
        () -> new TurretChipLinkerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<GlyphBrickBlock> BRICK_JUNGLE_GLYPH = BLOCKS.register(
        "brick_jungle_glyph",
        () -> new GlyphBrickBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GREEN)
                .requiresCorrectToolForDrops()
                .strength(15.0F, 900.0F)
                .sound(SoundType.STONE)
        )
    );
    public static final DeferredBlock<TrapBrickBlock> BRICK_JUNGLE_TRAP = BLOCKS.register(
        "brick_jungle_trap",
        () -> new TrapBrickBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GREEN)
                .requiresCorrectToolForDrops()
                .strength(15.0F, 900.0F)
                .sound(SoundType.STONE)
        )
    );
    public static final DeferredBlock<LiquefactorBlock> MACHINE_LIQUEFACTOR = BLOCKS.register(
        "machine_liquefactor",
        () -> new LiquefactorBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(10.0F, 20.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<SolidifierBlock> MACHINE_SOLIDIFIER = BLOCKS.register(
        "machine_solidifier",
        () -> new SolidifierBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(10.0F, 20.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<MixerBlock> MACHINE_MIXER = BLOCKS.register(
        "machine_mixer",
        () -> new MixerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<FrackingTowerBlock> MACHINE_FRACKING_TOWER = BLOCKS.register(
        "machine_fracking_tower",
        () -> new FrackingTowerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 100.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<ArcWelderBlock> MACHINE_ARC_WELDER = BLOCKS.register(
        "machine_arc_welder",
        () -> new ArcWelderBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 30.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<OilDerrickBlock> MACHINE_WELL = BLOCKS.register(
        "machine_well",
        () -> new OilDerrickBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<PumpjackBlock> MACHINE_PUMPJACK = BLOCKS.register(
        "machine_pumpjack",
        () -> new PumpjackBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<RefineryBlock> MACHINE_REFINERY = BLOCKS.register(
        "machine_refinery",
        () -> new RefineryBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<FractionTowerBlock> MACHINE_FRACTION_TOWER = BLOCKS.register(
        "machine_fraction_tower",
        () -> new FractionTowerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<FractionSpacerBlock> FRACTION_SPACER = BLOCKS.register(
        "fraction_spacer",
        () -> new FractionSpacerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<CatalyticCrackerBlock> MACHINE_CATALYTIC_CRACKER = BLOCKS.register(
        "machine_catalytic_cracker",
        () -> new CatalyticCrackerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<GasFlareBlock> MACHINE_FLARE = BLOCKS.register(
        "machine_flare",
        () -> new GasFlareBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<FireboxBlock> HEATER_FIREBOX = registerHeater("heater_firebox", FireboxBlock::new);
    public static final DeferredBlock<HeatingOvenBlock> HEATER_OVEN = registerHeater("heater_oven", HeatingOvenBlock::new);
    public static final DeferredBlock<ElectricHeaterBlock> HEATER_ELECTRIC = registerHeater("heater_electric", ElectricHeaterBlock::new);
    public static final DeferredBlock<OilburnerBlock> HEATER_OILBURNER = registerHeater("heater_oilburner", OilburnerBlock::new);
    public static final DeferredBlock<HeatExchangerBlock> HEATER_HEATEX = registerHeater("heater_heatex", HeatExchangerBlock::new);
    public static final DeferredBlock<RadioThermalHeaterBlock> HEATER_RT = registerHeater("heater_rt", RadioThermalHeaterBlock::new);
    public static final DeferredBlock<CrucibleBlock> MACHINE_CRUCIBLE = registerHeater("machine_crucible", CrucibleBlock::new);
    public static final DeferredBlock<FoundryMoldBlock> FOUNDRY_MOLD = registerFoundry("foundry_mold", properties -> new FoundryMoldBlock(properties, false));
    public static final DeferredBlock<FoundryMoldBlock> FOUNDRY_BASIN = registerFoundry("foundry_basin", properties -> new FoundryMoldBlock(properties, true));
    public static final DeferredBlock<FoundryChannelBlock> FOUNDRY_CHANNEL = registerFoundry("foundry_channel", FoundryChannelBlock::new);
    public static final DeferredBlock<FoundryOutletBlock> FOUNDRY_OUTLET = registerFoundry("foundry_outlet", FoundryOutletBlock::new);
    public static final DeferredBlock<BoilerBlock> MACHINE_BOILER = BLOCKS.register(
        "machine_boiler_off",
        () -> new BoilerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> state.getValue(BoilerBlock.LIT) ? 15 : 0),
            false
        )
    );
    public static final DeferredBlock<BoilerBlock> MACHINE_BOILER_ELECTRIC = BLOCKS.register(
        "machine_boiler_electric_off",
        () -> new BoilerBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .lightLevel(state -> state.getValue(BoilerBlock.LIT) ? 15 : 0),
            true
        )
    );
    /** What the oil drills leave behind. */
    public static final DeferredBlock<Block> OIL_PIPE = BLOCKS.register(
        "oil_pipe",
        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 10.0F).sound(SoundType.METAL).noLootTable())
    );
    public static final DeferredBlock<ShredderBlock> MACHINE_SHREDDER = BLOCKS.register(
        "machine_shredder",
        () -> new ShredderBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(4.0F, 20.0F)
                .sound(SoundType.METAL)
        )
    );
    public static final DeferredBlock<Block> BARREL_PLASTIC = registerBarrel("barrel_plastic", 12000, MapColor.COLOR_GRAY, SoundType.STONE);
    public static final DeferredBlock<Block> BARREL_CORRODED = registerBarrel("barrel_corroded", 6000, MapColor.COLOR_RED, SoundType.METAL);
    public static final DeferredBlock<Block> BARREL_IRON = registerBarrel("barrel_iron", 8000, MapColor.METAL, SoundType.METAL);
    public static final DeferredBlock<Block> BARREL_STEEL = registerBarrel("barrel_steel", 16000, MapColor.METAL, SoundType.METAL);
    public static final DeferredBlock<Block> BARREL_TCALLOY = registerBarrel("barrel_tcalloy", 24000, MapColor.METAL, SoundType.METAL);
    public static final DeferredBlock<Block> BARREL_ANTIMATTER = registerBarrel("barrel_antimatter", 16000, MapColor.COLOR_PURPLE, SoundType.METAL);

    public static final DeferredBlock<Block> PRESS_PREHEATER = registerMetalBlock("press_preheater", 4.0F, 20.0F);
    public static final DeferredBlock<Block> BLOCK_ADVANCED_ALLOY = registerMetalBlock("block_advanced_alloy", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_ALUMINIUM = registerMetalBlock("block_aluminium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_BERYLLIUM = registerMetalBlock("block_beryllium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_BISMUTH = registerMetalBlock("block_bismuth", 5.0F, 30.0F);
    public static final DeferredBlock<Block> BLOCK_BORON = registerMetalBlock("block_boron", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_GRAPHITE = registerMetalBlock("block_graphite", 5.0F, 10.0F);
    public static final DeferredBlock<Block> DECO_RBMK = registerMetalBlock("deco_rbmk", 5.0F, 10.0F);
    public static final DeferredBlock<Block> DECO_RBMK_SMOOTH = registerMetalBlock("deco_rbmk_smooth", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_CADMIUM = registerMetalBlock("block_cadmium", 5.0F, 30.0F);
    public static final DeferredBlock<Block> BLOCK_COBALT = registerMetalBlock("block_cobalt", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_COMBINE_STEEL = registerMetalBlock("block_combine_steel", 5.0F, 600.0F);
    public static final DeferredBlock<Block> BLOCK_COPPER = registerMetalBlock("block_copper", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_DESH = registerMetalBlock("block_desh", 5.0F, 600.0F);
    public static final DeferredBlock<Block> BLOCK_DINEUTRONIUM = registerMetalBlock("block_dineutronium", 5.0F, 120000.0F);
    public static final DeferredBlock<Block> BLOCK_DURA_STEEL = registerMetalBlock("block_dura_steel", 5.0F, 600.0F);
    public static final DeferredBlock<Block> BLOCK_EUPHEMIUM = registerMetalBlock("block_euphemium", 5.0F, 60000.0F);
    public static final DeferredBlock<Block> BLOCK_FLUORITE = registerMetalBlock("block_fluorite", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_LANTHANIUM = registerMetalBlock("block_lanthanium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_LEAD = registerMetalBlock("block_lead", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_NIOBIUM = registerMetalBlock("block_niobium", 5.0F, 30.0F);
    public static final DeferredBlock<Block> BLOCK_RED_COPPER = registerMetalBlock("block_red_copper", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_SATURNITE = registerMetalBlock("block_saturnite", 6.0F, 800.0F);
    public static final DeferredBlock<Block> BLOCK_STARMETAL = registerMetalBlock("block_starmetal", 5.0F, 600.0F);
    public static final DeferredBlock<Block> BLOCK_STEEL = registerMetalBlock("block_steel", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_TANTALIUM = registerMetalBlock("block_tantalium", 5.0F, 30.0F);
    public static final DeferredBlock<Block> BLOCK_TITANIUM = registerMetalBlock("block_titanium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_TUNGSTEN = registerMetalBlock("block_tungsten", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_ZIRCONIUM = registerMetalBlock("block_zirconium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_ACTINIUM = registerMetalBlock("block_actinium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_AUSTRALIUM = registerMetalBlock("block_australium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_BAKELITE = registerStoneBlock("block_bakelite", MapColor.STONE, 3.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_DAFFERGON = registerMetalBlock("block_daffergon", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_POLYMER = registerSimpleBlock(
        "block_polymer",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .requiresCorrectToolForDrops()
            .strength(3.0F, 10.0F)
            .sound(SoundType.METAL)
    );
    public static final DeferredBlock<Block> BLOCK_REIIUM = registerMetalBlock("block_reiium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_RUBBER = registerStoneBlock("block_rubber", MapColor.STONE, 3.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_UNOBTAINIUM = registerMetalBlock("block_unobtainium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_VERTICIUM = registerMetalBlock("block_verticium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_WEIDANIUM = registerMetalBlock("block_weidanium", 5.0F, 10.0F);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_CAP_NUKA = registerMetalPillarBlock("block_cap_nuka", 5.0F, 10.0F);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_CAP_QUANTUM = registerMetalPillarBlock("block_cap_quantum", 5.0F, 10.0F);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_CAP_RAD = registerMetalPillarBlock("block_cap_rad", 5.0F, 10.0F);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_CAP_SPARKLE = registerMetalPillarBlock("block_cap_sparkle", 5.0F, 10.0F);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_CAP_KORL = registerMetalPillarBlock("block_cap_korl", 5.0F, 10.0F);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_CAP_FRITZ = registerMetalPillarBlock("block_cap_fritz", 5.0F, 10.0F);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_CAP_SUNSET = registerMetalPillarBlock("block_cap_sunset", 5.0F, 10.0F);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_CAP_STAR = registerMetalPillarBlock("block_cap_star", 5.0F, 10.0F);
    // --- Bulk-ported simple pillar blocks (BlockRotatablePillar equivalents) ---
    public static final DeferredBlock<RotatedPillarBlock> CONCRETE_PILLAR = registerPillarBlock("concrete_pillar", MapColor.STONE, 15.0F, 4000.0F, SoundType.STONE);
    public static final DeferredBlock<RotatedPillarBlock> METEOR_PILLAR = registerPillarBlock("meteor_pillar", MapColor.STONE, 15.0F, 900.0F, SoundType.STONE);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_SCHRABIDIUM_CLUSTER = registerPillarBlock("block_schrabidium_cluster", MapColor.STONE, 5.0F, 60000.0F, SoundType.STONE);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_EUPHEMIUM_CLUSTER = registerPillarBlock("block_euphemium_cluster", MapColor.STONE, 5.0F, 60000.0F, SoundType.STONE);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_TRITIUM = registerPillarBlock("block_tritium", MapColor.NONE, 3.0F, 2.0F, SoundType.GLASS);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_INSULATOR = registerPillarBlock("block_insulator", MapColor.COLOR_LIGHT_GRAY, 5.0F, 10.0F, SoundType.WOOL);
    public static final DeferredBlock<RotatedPillarBlock> BLOCK_FIBERGLASS = registerPillarBlock("block_fiberglass", MapColor.COLOR_LIGHT_GRAY, 5.0F, 10.0F, SoundType.WOOL);
    public static final DeferredBlock<Block> ORE_ALUMINIUM = registerOreBlock("ore_aluminium", 1);
    public static final DeferredBlock<Block> ORE_BERYLLIUM = registerOreBlock("ore_beryllium", 2, 15.0F);
    public static final DeferredBlock<Block> ORE_CINNEBAR = registerOreBlock("ore_cinnebar", 1);
    public static final DeferredBlock<Block> ORE_COBALT = registerOreBlock("ore_cobalt", 15, 15.0F);
    public static final DeferredBlock<Block> ORE_COPPER = registerOreBlock("ore_copper", 2);
    public static final DeferredBlock<Block> ORE_FLUORITE = registerOreBlock("ore_fluorite", 1);
    public static final DeferredBlock<Block> ORE_TITANIUM = registerOreBlock("ore_titanium", 2);
    public static final DeferredBlock<Block> ORE_TUNGSTEN = registerOreBlock("ore_tungsten", 2);
    public static final DeferredBlock<Block> ORE_LEAD = registerOreBlock("ore_lead", 2);
    public static final DeferredBlock<Block> ORE_NITER = registerOreBlock("ore_niter", 1);
    public static final DeferredBlock<Block> ORE_SULFUR = registerOreBlock("ore_sulfur", 1);
    public static final DeferredBlock<Block> CRYSTAL_HARDENED = registerSimpleBlock(
        "crystal_hardened",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .requiresCorrectToolForDrops()
            .strength(15.0F, 3_600_000.0F)
            .sound(SoundType.METAL)
    );
    public static final DeferredBlock<Block> ORE_BEDROCK_OIL = registerSimpleBlock(
        "ore_bedrock_oil",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .requiresCorrectToolForDrops()
            .strength(-1.0F, 6_000_000.0F)
            .sound(SoundType.STONE)
    );
    public static final DeferredBlock<Block> ORE_OIL_EMPTY = registerStoneBlock("ore_oil_empty", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> METEOR_BATTERY = registerStoneBlock("meteor_battery", MapColor.COLOR_BLACK, 15.0F, 900.0F);
    public static final DeferredBlock<Block> BRICK_JUNGLE = registerStoneBlock("brick_jungle", MapColor.COLOR_GREEN, 15.0F, 900.0F);
    public static final DeferredBlock<Block> BRICK_JUNGLE_CRACKED = registerStoneBlock("brick_jungle_cracked", MapColor.COLOR_GREEN, 15.0F, 900.0F);
    public static final DeferredBlock<Block> BLOCK_NITER = registerMetalBlock("block_niter", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_SULFUR = registerMetalBlock("block_sulfur", 5.0F, 10.0F);
    public static final DeferredBlock<Block> TEKTITE = registerStoneBlock("tektite", MapColor.COLOR_BLACK, 1.5F, 10.0F);
    public static final DeferredBlock<Block> ORE_TEKTITE_OSMIRIDIUM = registerStoneBlock("ore_tektite_osmiridium", MapColor.COLOR_BLACK, 2.5F, 20.0F);
    public static final DeferredBlock<Block> DECO_TITANIUM = registerMetalBlock("deco_titanium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> DECO_RED_COPPER = registerMetalBlock("deco_red_copper", 5.0F, 10.0F);
    public static final DeferredBlock<Block> DECO_TUNGSTEN = registerMetalBlock("deco_tungsten", 5.0F, 10.0F);
    public static final DeferredBlock<Block> DECO_ALUMINIUM = registerMetalBlock("deco_aluminium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> DECO_STEEL = registerMetalBlock("deco_steel", 5.0F, 10.0F);
    public static final DeferredBlock<Block> DECO_LEAD = registerMetalBlock("deco_lead", 5.0F, 10.0F);
    public static final DeferredBlock<Block> DECO_BERYLLIUM = registerMetalBlock("deco_beryllium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_SMORE = registerStoneBlock("block_smore", MapColor.COLOR_BROWN, 15.0F, 900.0F);
    public static final DeferredBlock<Block> BLOCK_FOAM = registerSimpleBlock(
        "block_foam",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.SNOW)
            .strength(0.5F, 0.0F)
            .sound(SoundType.SNOW)
    );
    public static final DeferredBlock<Block> SEAL_FRAME = registerMetalBlock("seal_frame", 10.0F, 100.0F);
    public static final DeferredBlock<Block> STRUCT_LAUNCHER = registerMetalBlock("struct_launcher", 5.0F, 10.0F);
    public static final DeferredBlock<Block> STRUCT_SCAFFOLD = registerMetalBlock("struct_scaffold", 5.0F, 10.0F);
    public static final DeferredBlock<Block> FACTORY_TITANIUM_HULL = registerMetalBlock("factory_titanium_hull", 5.0F, 10.0F);
    public static final DeferredBlock<Block> FACTORY_ADVANCED_HULL = registerMetalBlock("factory_advanced_hull", 5.0F, 10.0F);
    public static final DeferredBlock<Block> FUSION_HATCH = registerMetalBlock("fusion_hatch", 5.0F, 10.0F);
    public static final DeferredBlock<Block> FUSION_CORE_BLOCK = registerMetalBlock("fusion_core_block", 5.0F, 10.0F);
    public static final DeferredBlock<Block> WATZ_ELEMENT = registerMetalBlock("watz_element", 5.0F, 10.0F);
    public static final DeferredBlock<Block> WATZ_COOLER = registerMetalBlock("watz_cooler", 5.0F, 10.0F);
    public static final DeferredBlock<Block> FWATZ_SCAFFOLD = registerMetalBlock("fwatz_scaffold", 5.0F, 10.0F);
    public static final DeferredBlock<Block> FWATZ_COMPUTER = registerMetalBlock("fwatz_computer", 5.0F, 10.0F);
    public static final DeferredBlock<Block> PINK_PLANKS = registerSimpleBlock(
        "pink_planks",
        BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_PINK)
            .strength(2.0F, 3.0F)
            .sound(SoundType.WOOD)
    );

    // --- Bulk-ported simple blocks (BlockHazard equivalents; radiation behavior TODO once the radiation system exists) ---

    // --- Bulk-ported simple blocks (BlockRadResistant equivalents; radiation shielding TODO once the radiation system exists) ---
    public static final DeferredBlock<Block> REINFORCED_LIGHT = registerStoneBlock("reinforced_light", MapColor.STONE, 15.0F, 300.0F, SoundType.STONE);
    public static final DeferredBlock<Block> BLOCK_NITER_REINFORCED = registerStoneBlock("block_niter_reinforced", MapColor.METAL, 15.0F, 6000.0F, SoundType.METAL);
    public static final DeferredBlock<Block> HAZMAT = registerStoneBlock("hazmat", MapColor.COLOR_LIGHT_GRAY, 15.0F, 100.0F, SoundType.WOOL);
    public static final DeferredBlock<Block> BLOCK_METEOR_MOLTEN = registerRadioactiveBlock("block_meteor_molten", MapColor.STONE, 15.0F, 15.0F, SoundType.STONE);
    public static final DeferredBlock<Block> BRICK_JUNGLE_LAVA = registerRadioactiveBlock("brick_jungle_lava", MapColor.STONE, 15.0F, 900.0F, SoundType.STONE);
    public static final DeferredBlock<Block> BRICK_JUNGLE_OOZE = registerRadioactiveBlock("brick_jungle_ooze", MapColor.STONE, 15.0F, 900.0F, SoundType.STONE);
    public static final DeferredBlock<MechanistCircleBlock> BRICK_JUNGLE_CIRCLE = BLOCKS.registerBlock("brick_jungle_circle", MechanistCircleBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).requiresCorrectToolForDrops().strength(15.0F, 900.0F));
    public static final DeferredBlock<Block> BRICK_JUNGLE_MYSTIC = registerRadioactiveBlock("brick_jungle_mystic", MapColor.STONE, 15.0F, 900.0F, SoundType.STONE);
    public static final DeferredBlock<Block> BLOCK_THORIUM = registerRadioactiveBlock("block_thorium", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_THORIUM_FUEL = registerRadioactiveBlock("block_thorium_fuel", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_NEPTUNIUM = registerRadioactiveBlock("block_neptunium", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_POLONIUM = registerRadioactiveBlock("block_polonium", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_MOX_FUEL = registerRadioactiveBlock("block_mox_fuel", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_PLUTONIUM = registerRadioactiveBlock("block_plutonium", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_PU238 = registerRadioactiveBlock("block_pu238", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_PU239 = registerRadioactiveBlock("block_pu239", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_PU240 = registerRadioactiveBlock("block_pu240", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_PU_MIX = registerRadioactiveBlock("block_pu_mix", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_PLUTONIUM_FUEL = registerRadioactiveBlock("block_plutonium_fuel", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_URANIUM = registerRadioactiveBlock("block_uranium", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_U233 = registerRadioactiveBlock("block_u233", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_U235 = registerRadioactiveBlock("block_u235", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_U238 = registerRadioactiveBlock("block_u238", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_URANIUM_FUEL = registerRadioactiveBlock("block_uranium_fuel", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_TRINITITE = registerRadioactiveBlock("block_trinitite", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_SCHRARANIUM = registerRadioactiveBlock("block_schraranium", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_SCHRABIDIUM = registerRadioactiveBlock("block_schrabidium", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_SCHRABIDATE = registerRadioactiveBlock("block_schrabidate", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_SOLINIUM = registerRadioactiveBlock("block_solinium", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_SCHRABIDIUM_FUEL = registerRadioactiveBlock("block_schrabidium_fuel", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_AU198 = registerRadioactiveBlock("block_au198", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_MAGNETIZED_TUNGSTEN = registerRadioactiveBlock("block_magnetized_tungsten", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> FROZEN_PLANKS = registerRadioactiveBlock("frozen_planks", MapColor.WOOD, 0.5F, 0.5F, SoundType.WOOD);
    public static final DeferredBlock<Block> FROZEN_DIRT = registerRadioactiveBlock("frozen_dirt", MapColor.DIRT, 0.5F, 0.5F, SoundType.GRAVEL);
    public static final DeferredBlock<Block> BLOCK_RA226 = registerRadioactiveBlock("block_ra226", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BLOCK_RADSPICE = registerRadioactiveBlock("block_radspice", MapColor.METAL, 5.0F, 5.0F, SoundType.METAL);
    public static final DeferredBlock<Block> BALEONITITE_SLAKED = registerRadioactiveBlock("baleonitite_slaked", MapColor.STONE, 5.0F, 6F, SoundType.STONE);
    public static final DeferredBlock<Block> BALEONITITE_0 = registerRadioactiveBlock("baleonitite_0", MapColor.STONE, 5.0F, 6F, SoundType.STONE);
    public static final DeferredBlock<Block> BALEONITITE_1 = registerRadioactiveBlock("baleonitite_1", MapColor.STONE, 5.0F, 6F, SoundType.STONE);
    public static final DeferredBlock<Block> BALEONITITE_2 = registerRadioactiveBlock("baleonitite_2", MapColor.STONE, 5.0F, 6F, SoundType.STONE);
    public static final DeferredBlock<Block> BALEONITITE_3 = registerRadioactiveBlock("baleonitite_3", MapColor.STONE, 5.0F, 7F, SoundType.STONE);
    public static final DeferredBlock<Block> BALEONITITE_4 = registerRadioactiveBlock("baleonitite_4", MapColor.STONE, 5.0F, 8F, SoundType.STONE);
    public static final DeferredBlock<Block> BALEONITITE_CORE = registerRadioactiveBlock("baleonitite_core", MapColor.STONE, 10.0F, 9F, SoundType.STONE);
    public static final DeferredBlock<Block> BLOCK_WHITE_PHOSPHORUS = registerRadioactiveBlock("block_white_phosphorus", MapColor.STONE, 5.0F, 5.0F, SoundType.STONE);
    public static final DeferredBlock<Block> BLOCK_CORIUM = registerRadioactiveBlock("block_corium", MapColor.METAL, 100.0F, 100.0F, SoundType.METAL);

    // --- Bulk-ported ore blocks (BlockNTMOre; world generation not wired up yet - see migration notes) ---
    public static final DeferredBlock<Block> BASALT_FLUORITE = registerOreBlock("basalt_fluorite", 2);
    public static final DeferredBlock<Block> BASALT_SULFUR = registerOreBlock("basalt_sulfur", 2);
    public static final DeferredBlock<Block> BLOCK_METEOR = registerOreBlock("block_meteor", 2, 15.0F, 900.0F);
    public static final DeferredBlock<Block> BLOCK_METEOR_BROKEN = registerOreBlock("block_meteor_broken", 0, 15.0F, 900.0F);
    public static final DeferredBlock<Block> BLOCK_METEOR_COBBLE = registerOreBlock("block_meteor_cobble", 0, 15.0F, 900.0F);
    public static final DeferredBlock<Block> BLOCK_METEOR_TREASURE = registerOreBlock("block_meteor_treasure", 2, 15.0F, 900.0F);
    public static final DeferredBlock<Block> ORE_ASBESTOS = registerOreBlock("ore_asbestos", 6, 5.0F, 15.0F);
    public static final DeferredBlock<Block> ORE_AUSTRALIUM = registerOreBlock("ore_australium", 10000);
    public static final DeferredBlock<Block> ORE_COLTAN = registerOreBlock("ore_coltan", 20, 15.0F, 10.0F);
    public static final DeferredBlock<Block> ORE_DAFFERGON = registerOreBlock("ore_daffergon", 10000000);
    public static final DeferredBlock<Block> ORE_GNEISS_ASBESTOS = registerOreBlock("ore_gneiss_asbestos", 2, 1.5F, 10.0F);
    public static final DeferredBlock<Block> ORE_GNEISS_COPPER = registerOreBlock("ore_gneiss_copper", 2, 1.5F, 10.0F);
    public static final DeferredBlock<Block> ORE_GNEISS_GAS = registerOreBlock("ore_gneiss_gas", 2, 1.5F, 10.0F);
    public static final DeferredBlock<Block> ORE_GNEISS_GOLD = registerOreBlock("ore_gneiss_gold", 2, 1.5F, 10.0F);
    public static final DeferredBlock<Block> ORE_GNEISS_IRON = registerOreBlock("ore_gneiss_iron", 2, 1.5F, 10.0F);
    public static final DeferredBlock<Block> ORE_GNEISS_LITHIUM = registerOreBlock("ore_gneiss_lithium", 2, 1.5F, 10.0F);
    public static final DeferredBlock<Block> ORE_GNEISS_RARE = registerOreBlock("ore_gneiss_rare", 2, 1.5F, 10.0F);
    public static final DeferredBlock<Block> ORE_GNEISS_SCHRABIDIUM = registerOreBlock("ore_gneiss_schrabidium", 2, 1.5F, 10.0F);
    public static final DeferredBlock<Block> ORE_HEMATITE = registerOreBlock("ore_hematite", 2, 7.0F, 20.0F);
    public static final DeferredBlock<Block> ORE_LIGNITE = registerOreBlock("ore_lignite", 2, 5.0F, 15.0F);
    public static final DeferredBlock<Block> ORE_MALACHITE = registerOreBlock("ore_malachite", 2, 7.0F, 20.0F);
    public static final DeferredBlock<Block> ORE_METEOR_ALUMINIUM = registerOreBlock("ore_meteor_aluminium", 30);
    public static final DeferredBlock<Block> ORE_METEOR_COPPER = registerOreBlock("ore_meteor_copper", 30);
    public static final DeferredBlock<Block> ORE_METEOR_LEAD = registerOreBlock("ore_meteor_lead", 30);
    public static final DeferredBlock<Block> ORE_METEOR_LITHIUM = registerOreBlock("ore_meteor_lithium", 30);
    public static final DeferredBlock<Block> ORE_METEOR_STARMETAL = registerOreBlock("ore_meteor_starmetal", 60, 10.0F, 100.0F);
    public static final DeferredBlock<Block> ORE_METEOR_SULFUR = registerOreBlock("ore_meteor_sulfur", 30);
    public static final DeferredBlock<Block> ORE_METEOR_THORIUM = registerOreBlock("ore_meteor_thorium", 30);
    public static final DeferredBlock<Block> ORE_METEOR_TITANIUM = registerOreBlock("ore_meteor_titanium", 30);
    public static final DeferredBlock<Block> ORE_METEOR_TUNGSTEN = registerOreBlock("ore_meteor_tungsten", 30);
    public static final DeferredBlock<Block> ORE_METEOR_URANIUM = registerOreBlock("ore_meteor_uranium", 30);
    public static final DeferredBlock<Block> ORE_NETHER_COBALT = registerOreBlock("ore_nether_cobalt", 2, 0.4F, 10.0F);
    public static final DeferredBlock<Block> ORE_NETHER_FIRE = registerOreBlock("ore_nether_fire", 2, 0.4F, 10.0F);
    public static final DeferredBlock<Block> ORE_NETHER_PLUTONIUM = registerOreBlock("ore_nether_plutonium", 2, 0.4F, 10.0F);
    public static final DeferredBlock<Block> ORE_NETHER_SCHRABIDIUM = registerOreBlock("ore_nether_schrabidium", 2, 15.0F, 600.0F);
    public static final DeferredBlock<Block> ORE_NETHER_SULFUR = registerOreBlock("ore_nether_sulfur", 2, 0.4F, 10.0F);
    public static final DeferredBlock<Block> ORE_NETHER_TUNGSTEN = registerOreBlock("ore_nether_tungsten", 2, 0.4F, 10.0F);
    public static final DeferredBlock<Block> ORE_OIL = registerOreBlock("ore_oil", 2);
    public static final DeferredBlock<Block> ORE_RARE = registerOreBlock("ore_rare", 12);
    public static final DeferredBlock<Block> ORE_REIIUM = registerOreBlock("ore_reiium", 100);
    public static final DeferredBlock<Block> ORE_SCHRABIDIUM = registerOreBlock("ore_schrabidium", 300, 15.0F, 600.0F);
    public static final DeferredBlock<Block> ORE_THORIUM = registerOreBlock("ore_thorium", 2);
    public static final DeferredBlock<Block> ORE_TIKITE = registerOreBlock("ore_tikite", 2);
    public static final DeferredBlock<Block> ORE_UNOBTAINIUM = registerOreBlock("ore_unobtainium", 1000000);
    public static final DeferredBlock<Block> ORE_VERTICIUM = registerOreBlock("ore_verticium", 100000);
    public static final DeferredBlock<Block> ORE_WEIDANIUM = registerOreBlock("ore_weidanium", 1000);

    // --- Bulk-ported ladder blocks (BlockNTMLadder equivalents; vanilla LadderBlock) ---
    public static final DeferredBlock<LadderBlock> LADDER_STURDY = registerLadderBlock("ladder_sturdy");
    public static final DeferredBlock<LadderBlock> LADDER_IRON = registerLadderBlock("ladder_iron");
    public static final DeferredBlock<LadderBlock> LADDER_GOLD = registerLadderBlock("ladder_gold");
    public static final DeferredBlock<LadderBlock> LADDER_ALUMINIUM = registerLadderBlock("ladder_aluminium");
    public static final DeferredBlock<LadderBlock> LADDER_COPPER = registerLadderBlock("ladder_copper");
    public static final DeferredBlock<LadderBlock> LADDER_TITANIUM = registerLadderBlock("ladder_titanium");
    public static final DeferredBlock<LadderBlock> LADDER_LEAD = registerLadderBlock("ladder_lead");
    public static final DeferredBlock<LadderBlock> LADDER_COBALT = registerLadderBlock("ladder_cobalt");
    public static final DeferredBlock<LadderBlock> LADDER_STEEL = registerLadderBlock("ladder_steel");
    public static final DeferredBlock<LadderBlock> LADDER_TUNGSTEN = registerLadderBlock("ladder_tungsten");

    // --- Bulk-ported BlockOutgas-equivalent blocks ---
    public static final DeferredBlock<Block> BRICK_ASBESTOS = registerOutgassingBlock("brick_asbestos", 0, 15.0F, 1000.0F);
    public static final DeferredBlock<Block> CONCRETE_ASBESTOS = registerStoneBlock("concrete_asbestos", MapColor.STONE, 15.0F, 4000.0F);
    public static final DeferredBlock<Block> ORE_URANIUM = registerOutgassingBlock("ore_uranium", 2, 5.0F, 10.0F);
    public static final DeferredBlock<Block> ORE_URANIUM_SCORCHED = registerOutgassingBlock("ore_uranium_scorched", 2, 5.0F, 10.0F);
    public static final DeferredBlock<Block> ORE_GNEISS_URANIUM = registerOutgassingBlock("ore_gneiss_uranium", 2, 1.5F, 10.0F);
    public static final DeferredBlock<Block> ORE_GNEISS_URANIUM_SCORCHED = registerOutgassingBlock("ore_gneiss_uranium_scorched", 2, 1.5F, 10.0F);
    public static final DeferredBlock<Block> ORE_NETHER_URANIUM = registerOutgassingBlock("ore_nether_uranium", 2, 0.4F, 10.0F);
    public static final DeferredBlock<Block> ORE_NETHER_URANIUM_SCORCHED = registerOutgassingBlock("ore_nether_uranium_scorched", 2, 0.4F, 10.0F);
    public static final DeferredBlock<Block> DECO_ASBESTOS = registerOutgassingBlock("deco_asbestos", 0, 5.0F, 10.0F);
    public static final DeferredBlock<StairBlock> BRICK_ASBESTOS_STAIRS = registerStairsBlock("brick_asbestos_stairs", BRICK_ASBESTOS);
    public static final DeferredBlock<SlabBlock> BRICK_ASBESTOS_SLAB = registerSlabBlock("brick_asbestos_slab", BRICK_ASBESTOS);
    public static final DeferredBlock<StairBlock> CONCRETE_ASBESTOS_STAIRS = registerStairsBlock("concrete_asbestos_stairs", CONCRETE_ASBESTOS);
    public static final DeferredBlock<SlabBlock> CONCRETE_ASBESTOS_SLAB = registerSlabBlock("concrete_asbestos_slab", CONCRETE_ASBESTOS);
    public static final DeferredBlock<StairBlock> PINK_STAIRS = registerStairsBlock("pink_stairs", PINK_PLANKS);
    public static final DeferredBlock<SlabBlock> PINK_SLAB = registerSlabBlock("pink_slab", PINK_PLANKS);
    public static final DeferredBlock<Block> BLOCK_ASBESTOS = registerOutgassingBlock("block_asbestos", 0, 10.0F, 10.0F);
    public static final DeferredBlock<Block> BASALT_GEM = registerOreBlock("basalt_gem", 2);
    public static final DeferredBlock<Block> BASALT_ASBESTOS = registerOutgassingBlock("basalt_asbestos", 2, 5.0F, 10.0F);
    public static final DeferredBlock<Block> BLOCK_CORIUM_COBBLE = registerOutgassingBlock("block_corium_cobble", 2, 100.0F, 6000.0F);
    public static final DeferredBlock<Block> ANCIENT_SCRAP = registerOutgassingBlock("ancient_scrap", 2, 100.0F, 6000.0F);

    // --- Bulk-ported DecoBlock / BlockHadronPlating / BlockHadronCoil / BlockDepth blocks as plain
    //     blocks (hadron coil strength, depth-block pickaxe gating not ported) ---
    public static final DeferredBlock<Block> STONE_DEPTH = registerStoneBlock("stone_depth", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> STONE_DEPTH_NETHER = registerStoneBlock("stone_depth_nether", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> STEEL_WALL = registerHorizontalDecoBlock("steel_wall", 5.0F, 15.0F, HorizontalDecoBlock::wallShape);
    public static final DeferredBlock<Block> STEEL_CORNER = registerHorizontalDecoBlock("steel_corner", 15.0F, 15.0F, direction -> Shapes.block());
    public static final DeferredBlock<Block> STEEL_BEAM = registerHorizontalDecoBlock("steel_beam", 5.0F, 15.0F, HorizontalDecoBlock::beamShape);
    public static final DeferredBlock<Block> STEEL_SCAFFOLD = registerHorizontalDecoBlock("steel_scaffold", 5.0F, 15.0F, HorizontalDecoBlock::scaffoldShape);
    public static final DeferredBlock<Block> STEEL_ROOF = registerHorizontalDecoBlock("steel_roof", 5.0F, 15.0F, HorizontalDecoBlock::roofShape);
    public static final DeferredBlock<Block> DEPTH_BRICK = registerStoneBlock("depth_brick", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> DEPTH_TILES = registerStoneBlock("depth_tiles", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> DEPTH_NETHER_BRICK = registerStoneBlock("depth_nether_brick", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> DEPTH_NETHER_TILES = registerStoneBlock("depth_nether_tiles", MapColor.STONE, 5.0F, 10.0F);
    public static final DeferredBlock<Block> DEPTH_DNT = registerStoneBlock("depth_dnt", MapColor.STONE, 5.0F, 60000.0F);
    public static final DeferredBlock<Block> HADRON_PLATING = registerMetalBlock("hadron_plating", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_PLATING_BLUE = registerMetalBlock("hadron_plating_blue", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_PLATING_BLACK = registerMetalBlock("hadron_plating_black", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_PLATING_YELLOW = registerMetalBlock("hadron_plating_yellow", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_PLATING_STRIPED = registerMetalBlock("hadron_plating_striped", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_PLATING_VOLTZ = registerMetalBlock("hadron_plating_voltz", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_COIL_ALLOY = registerMetalBlock("hadron_coil_alloy", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_COIL_GOLD = registerMetalBlock("hadron_coil_gold", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_COIL_NEODYMIUM = registerMetalBlock("hadron_coil_neodymium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_COIL_MAGTUNG = registerMetalBlock("hadron_coil_magtung", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_COIL_SCHRABIDIUM = registerMetalBlock("hadron_coil_schrabidium", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_COIL_SCHRABIDATE = registerMetalBlock("hadron_coil_schrabidate", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_COIL_STARMETAL = registerMetalBlock("hadron_coil_starmetal", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_COIL_CHLOROPHYTE = registerMetalBlock("hadron_coil_chlorophyte", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_COIL_MESE = registerMetalBlock("hadron_coil_mese", 5.0F, 10.0F);
    public static final DeferredBlock<Block> HADRON_ANALYSIS = registerMetalBlock("hadron_analysis", 5.0F, 10.0F);
    public static final DeferredBlock<Block> DECO_SAT_MAPPER = registerHorizontalDecoBlock("deco_sat_mapper", 5.0F, 10.0F, direction -> Shapes.block());
    public static final DeferredBlock<Block> DECO_SAT_RADAR = registerHorizontalDecoBlock("deco_sat_radar", 5.0F, 10.0F, direction -> Shapes.block());
    public static final DeferredBlock<Block> DECO_SAT_SCANNER = registerHorizontalDecoBlock("deco_sat_scanner", 5.0F, 10.0F, direction -> Shapes.block());
    public static final DeferredBlock<Block> DECO_SAT_LASER = registerHorizontalDecoBlock("deco_sat_laser", 5.0F, 10.0F, direction -> Shapes.block());
    public static final DeferredBlock<Block> DECO_SAT_FOEQ = registerHorizontalDecoBlock("deco_sat_foeq", 5.0F, 10.0F, direction -> Shapes.block());
    public static final DeferredBlock<Block> DECO_SAT_RESONATOR = registerHorizontalDecoBlock("deco_sat_resonator", 5.0F, 10.0F, direction -> Shapes.block());
    public static final DeferredBlock<Block> BOXCAR = registerHorizontalDecoBlock("boxcar", 10.0F, 10.0F, direction -> Shapes.block());
    public static final DeferredBlock<Block> BOAT = registerHorizontalDecoBlock("boat", 10.0F, 10.0F, direction -> Shapes.block());

    // --- Bulk-ported BlockFuel (burn time via FuelBlockItem; flammability not ported) and
    //     BlockNTMGlass (as plain glass; render-layer/connected-texture logic not ported) ---
    public static final DeferredBlock<Block> WASTE_PLANKS = registerFuelBlock("waste_planks", 0.5F, 2.5F, true);
    public static final DeferredBlock<Block> BLOCK_LIGNITE = registerFuelBlock("block_lignite", 5.0F, 10.0F, false);
    public static final DeferredBlock<Block> BLOCK_COKE = registerFuelBlock("block_coke", 5.0F, 10.0F, false);
    public static final DeferredBlock<Block> BLOCK_COAL_INFERNAL = registerFuelBlock("block_coal_infernal", 5.0F, 10.0F, false);
    public static final DeferredBlock<Block> BLOCK_SOLID_FUEL = registerFuelBlock("block_solid_fuel", 5.0F, 10.0F, false);
    public static final DeferredBlock<Block> BLOCK_SOLID_FUEL_PRESTO = registerFuelBlock("block_solid_fuel_presto", 5.0F, 10.0F, false);
    public static final DeferredBlock<Block> BLOCK_SOLID_FUEL_PRESTO_TRIPLET = registerFuelBlock("block_solid_fuel_presto_triplet", 5.0F, 10.0F, false);
    public static final DeferredBlock<Block> BLOCK_SOLID_FUEL_BF = registerFuelBlock("block_solid_fuel_bf", 5.0F, 10.0F, false);
    public static final DeferredBlock<Block> BLOCK_SOLID_FUEL_PRESTO_BF = registerFuelBlock("block_solid_fuel_presto_bf", 5.0F, 10.0F, false);
    public static final DeferredBlock<Block> BLOCK_SOLID_FUEL_PRESTO_TRIPLET_BF = registerFuelBlock("block_solid_fuel_presto_triplet_bf", 5.0F, 10.0F, false);
    public static final DeferredBlock<Block> GLASS_URANIUM = registerGlassBlock("glass_uranium", 0.3F, 1.5F, 5, false);
    public static final DeferredBlock<Block> GLASS_TRINITITE = registerGlassBlock("glass_trinitite", 0.3F, 1.5F, 5, false);
    public static final DeferredBlock<Block> GLASS_POLONIUM = registerGlassBlock("glass_polonium", 0.3F, 1.5F, 5, false);
    public static final DeferredBlock<Block> GLASS_BORON = registerGlassBlock("glass_boron", 0.3F, 1.5F, 0, false);
    public static final DeferredBlock<Block> GLASS_LEAD = registerGlassBlock("glass_lead", 0.3F, 1.5F, 0, false);
    public static final DeferredBlock<Block> GLASS_ASH = registerGlassBlock("glass_ash", 3.0F, 20000.0F, 0, false);
    public static final DeferredBlock<Block> GLASS_QUARTZ = registerGlassBlock("glass_quartz", 1.0F, 40.0F, 0, false);
    public static final DeferredBlock<Block> FWATZ_TANK = registerGlassBlock("fwatz_tank", 5.0F, 2000.0F, 0, true);
    public static final DeferredBlock<Block> HADRON_PLATING_GLASS = registerGlassBlock("hadron_plating_glass", 5.0F, 1000.0F, 0, true);
    public static final DeferredBlock<Block> HADRON_ANALYSIS_GLASS = registerGlassBlock("hadron_analysis_glass", 5.0F, 1000.0F, 0, true);

    // --- BlockFallingBase / BlockHazardFalling. The hazard variants do not emit radiation yet. ---
    public static final DeferredBlock<Block> BLOCK_SCRAP = registerFallingBlock("block_scrap", MapColor.DIRT, 2.5F, 5.0F, SoundType.GRAVEL, false);
    public static final DeferredBlock<Block> BLOCK_ELECTRICAL_SCRAP = registerFallingBlock("block_electrical_scrap", MapColor.METAL, 2.5F, 5.0F, SoundType.METAL, true);
    public static final DeferredBlock<LaunchPadBlock> LAUNCH_PAD = BLOCKS.registerBlock(
        "launch_pad",
        LaunchPadBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL).noOcclusion()
    );
    public static final DeferredBlock<TaintBlock> TAINT = BLOCKS.registerBlock(
        "taint",
        TaintBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).requiresCorrectToolForDrops().strength(15.0F, 10.0F).sound(SoundType.SLIME_BLOCK).randomTicks().noCollission()
    );
    public static final DeferredBlock<VolcanoCoreBlock> VOLCANO_CORE = BLOCKS.registerBlock(
        "volcano_core",
        VolcanoCoreBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).strength(-1.0F, 10000.0F).noLootTable()
    );
    public static final DeferredBlock<TurretBlock> TURRET_CHEKHOV = registerTurret("turret_chekhov", 600.0F);
    public static final DeferredBlock<TurretBlock> TURRET_FRIENDLY = registerTurret("turret_friendly", 10.0F);
    public static final DeferredBlock<TurretBlock> TURRET_JEREMY = registerTurret("turret_jeremy", 600.0F);
    public static final DeferredBlock<TurretBlock> TURRET_TAUON = registerTurret("turret_tauon", 600.0F);
    public static final DeferredBlock<TurretBlock> TURRET_RICHARD = registerTurret("turret_richard", 600.0F);
    public static final DeferredBlock<TurretBlock> TURRET_HOWARD = registerTurret("turret_howard", 600.0F);
    public static final DeferredBlock<TurretBlock> TURRET_HOWARD_DAMAGED = registerTurret("turret_howard_damaged", 600.0F);
    public static final DeferredBlock<TurretBlock> TURRET_MAXWELL = registerTurret("turret_maxwell", 600.0F);
    public static final DeferredBlock<TurretBlock> TURRET_FRITZ = registerTurret("turret_fritz", 600.0F);
    public static final DeferredBlock<TurretBlock> TURRET_BRANDON = registerTurret("turret_brandon", 600.0F);
    public static final DeferredBlock<SmallTurretBlock> TURRET_LIGHT = registerSmallTurret("turret_light");
    public static final DeferredBlock<SmallTurretBlock> TURRET_HEAVY = registerSmallTurret("turret_heavy");
    public static final DeferredBlock<SmallTurretBlock> TURRET_ROCKET = registerSmallTurret("turret_rocket");
    public static final DeferredBlock<SmallTurretBlock> TURRET_FLAMER = registerSmallTurret("turret_flamer");
    public static final DeferredBlock<SmallTurretBlock> TURRET_TAU = registerSmallTurret("turret_tau");
    public static final DeferredBlock<SmallTurretBlock> TURRET_SPITFIRE = registerSmallTurret("turret_spitfire");
    public static final DeferredBlock<SmallTurretBlock> TURRET_CWIS = registerSmallTurret("turret_cwis");
    public static final DeferredBlock<SmallTurretBlock> TURRET_CHEAPO = registerSmallTurret("turret_cheapo");
    public static final DeferredBlock<PlasmaBlock> PLASMA = BLOCKS.registerBlock(
        "plasma",
        PlasmaBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).noCollission().noOcclusion().strength(5.0F, 6000.0F).lightLevel(state -> 15)
            .randomTicks().sound(SoundType.METAL).pushReaction(PushReaction.DESTROY).noLootTable()
    );
    public static final DeferredBlock<BalefireBlock> BALEFIRE = BLOCKS.registerBlock(
        "balefire",
        BalefireBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).replaceable().noCollission().instabreak().lightLevel(state -> 15)
            .sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY).noLootTable()
    );
    public static final DeferredBlock<Block> ORE_OIL_SAND = registerFallingBlock("ore_oil_sand", MapColor.SAND, 0.5F, 1.0F, SoundType.SAND, false);
    public static final DeferredBlock<Block> GRAVEL_OBSIDIAN = registerFallingBlock("gravel_obsidian", MapColor.METAL, 5.0F, 600.0F, SoundType.GRAVEL, true);
    public static final DeferredBlock<Block> GRAVEL_DIAMOND = registerFallingBlock("gravel_diamond", MapColor.DIRT, 0.6F, 0.6F, SoundType.GRAVEL, false);
    public static final DeferredBlock<DeadPlantBlock> PLANT_DEAD_GENERIC = registerDeadPlant("plant_dead_generic");
    public static final DeferredBlock<DeadPlantBlock> PLANT_DEAD_GRASS = registerDeadPlant("plant_dead_grass");
    public static final DeferredBlock<DeadPlantBlock> PLANT_DEAD_FLOWER = registerDeadPlant("plant_dead_flower");
    public static final DeferredBlock<DeadPlantBlock> PLANT_DEAD_BIG_FLOWER = registerDeadPlant("plant_dead_big_flower");
    public static final DeferredBlock<DeadPlantBlock> PLANT_DEAD_FERN = registerDeadPlant("plant_dead_fern");
    public static final DeferredBlock<Block> DIRT_DEAD = registerFallingBlock("dirt_dead", MapColor.DIRT, 0.5F, 0.5F, SoundType.GRAVEL, false);
    public static final DeferredBlock<Block> DIRT_OILY = registerFallingBlock("dirt_oily", MapColor.DIRT, 0.5F, 0.5F, SoundType.GRAVEL, false);
    public static final DeferredBlock<Block> SAND_DIRTY = registerFallingBlock("sand_dirty", MapColor.SAND, 0.5F, 0.5F, SoundType.SAND, false);
    public static final DeferredBlock<Block> SAND_DIRTY_RED = registerFallingBlock("sand_dirty_red", MapColor.SAND, 0.5F, 0.5F, SoundType.SAND, false);
    public static final DeferredBlock<Block> BLOCK_FALLOUT = registerFallingBlock("block_fallout", MapColor.SAND, 0.2F, 0.2F, SoundType.GRAVEL, false);
    public static final DeferredBlock<NuclearBombBlock> NUKE_GADGET = registerBomb("nuke_gadget", () -> NuclearBomb.GADGET);
    public static final DeferredBlock<NuclearBombBlock> NUKE_BOY = registerBomb("nuke_boy", () -> NuclearBomb.LITTLE_BOY);
    public static final DeferredBlock<NuclearBombBlock> NUKE_MAN = registerBomb("nuke_man", () -> NuclearBomb.FAT_MAN);
    public static final DeferredBlock<NuclearBombBlock> NUKE_MIKE = registerBomb("nuke_mike", () -> NuclearBomb.IVY_MIKE);
    public static final DeferredBlock<NuclearBombBlock> NUKE_TSAR = registerBomb("nuke_tsar", () -> NuclearBomb.TSAR_BOMBA);
    public static final DeferredBlock<NuclearBombBlock> NUKE_FLEIJA = registerBomb("nuke_fleija", () -> NuclearBomb.FLEIJA);
    public static final DeferredBlock<NuclearBombBlock> NUKE_PROTOTYPE = registerBomb("nuke_prototype", () -> NuclearBomb.PROTOTYPE);
    public static final DeferredBlock<NuclearBombBlock> NUKE_SOLINIUM = registerBomb("nuke_solinium", () -> NuclearBomb.BLUE_RINSE);
    public static final DeferredBlock<NuclearBombBlock> NUKE_N2 = registerBomb("nuke_n2", () -> NuclearBomb.N2_MINE);
    public static final DeferredBlock<ExplosiveBlock> DET_CORD = registerExplosive("det_cord", ExplosiveBlock.Charge.CORD);
    public static final DeferredBlock<ExplosiveBlock> DET_CHARGE = registerExplosive("det_charge", ExplosiveBlock.Charge.LARGE);
    public static final DeferredBlock<ExplosiveBlock> DET_N2 = registerExplosive("det_n2", ExplosiveBlock.Charge.N2);
    public static final DeferredBlock<ExplosiveBlock> DET_NUKE = registerExplosive("det_nuke", ExplosiveBlock.Charge.NUCLEAR);
    public static final DeferredBlock<GeigerCounterBlock> GEIGER = BLOCKS.register(
        "geiger",
        () -> new GeigerCounterBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(15.0F, 0.25F).sound(SoundType.METAL).noOcclusion())
    );
    public static final DeferredBlock<Block> WASTE_EARTH = registerWasteSoil("waste_earth", MapColor.COLOR_BROWN, 0, new Exposure(15, 5), false);
    public static final DeferredBlock<Block> WASTE_DIRT = registerWasteSoil("waste_dirt", MapColor.DIRT, 0, new Exposure(20, 10), false);
    public static final DeferredBlock<Block> WASTE_MYCELIUM = registerWasteSoil("waste_mycelium", MapColor.COLOR_GREEN, 4, new Exposure(30, 30), true);
    public static final DeferredBlock<Block> WASTE_GRAVEL = registerWasteSand("waste_gravel", MapColor.STONE, 1.0F, SoundType.GRAVEL, new Exposure(120, 3));
    public static final DeferredBlock<Block> WASTE_SAND = registerWasteSand("waste_sand", MapColor.SAND, 1.0F, SoundType.SAND, new Exposure(15, 5));
    public static final DeferredBlock<Block> WASTE_SAND_RED = registerWasteSand("waste_sand_red", MapColor.COLOR_ORANGE, 1.0F, SoundType.SAND, new Exposure(20, 4));
    public static final DeferredBlock<Block> WASTE_TRINITITE = registerWasteSand("waste_trinitite", MapColor.COLOR_GREEN, 2.5F, SoundType.SAND, new Exposure(1, 50));
    public static final DeferredBlock<Block> WASTE_TRINITITE_RED = registerWasteSand("waste_trinitite_red", MapColor.COLOR_GREEN, 2.5F, SoundType.SAND, new Exposure(1, 50));
    public static final DeferredBlock<Block> WASTE_SANDSTONE = registerWasteRock("waste_sandstone", MapColor.SAND, 3.0F, 6.0F, SoundType.STONE);
    public static final DeferredBlock<Block> WASTE_SANDSTONE_RED = registerWasteRock("waste_sandstone_red", MapColor.COLOR_ORANGE, 3.0F, 6.0F, SoundType.STONE);
    public static final DeferredBlock<Block> WASTE_TERRACOTTA = registerWasteRock("waste_terracotta", MapColor.TERRACOTTA_BROWN, 4.0F, 8.0F, SoundType.STONE);
    public static final DeferredBlock<Block> WASTE_SNOW_BLOCK = registerWasteRock("waste_snow_block", MapColor.SNOW, 0.2F, 0.2F, SoundType.SNOW);
    public static final DeferredBlock<Block> WASTE_ICE = BLOCKS.register(
        "waste_ice",
        () -> new RadioactiveBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.2F).friction(0.98F).sound(SoundType.GLASS).noOcclusion().isValidSpawn(WasteBlock.spawnRule())
        )
    );
    public static final DeferredBlock<RotatedPillarBlock> WASTE_LOG = BLOCKS.register(
        "waste_log",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(5.0F, 2.5F).sound(SoundType.WOOD))
    );
    public static final DeferredBlock<Block> WASTE_LEAVES = BLOCKS.register(
        "waste_leaves",
        () -> new WasteLeavesBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.3F).sound(SoundType.GRASS).noOcclusion().ignitedByLava()
                .isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false).pushReaction(PushReaction.DESTROY)
        )
    );
    public static final DeferredBlock<WasteGrassBlock> WASTE_GRASS_TALL = BLOCKS.register(
        "waste_grass_tall",
        () -> new WasteGrassBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noCollission().instabreak().sound(SoundType.GRASS).replaceable()
                .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)
        )
    );
    public static final DeferredBlock<AshLayerBlock> FALLOUT = registerAshLayer("fallout", MapColor.COLOR_GRAY);
    public static final DeferredBlock<AshLayerBlock> WASTE_SNOW = registerAshLayer("waste_snow", MapColor.SNOW);
    public static final DeferredBlock<FrozenGrassBlock> FROZEN_GRASS = BLOCKS.register(
        "frozen_grass",
        () -> new FrozenGrassBlock(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.5F, 2.5F).sound(SoundType.GLASS))
    );
    public static final DeferredBlock<RotatedPillarBlock> FROZEN_LOG = BLOCKS.register(
        "frozen_log",
        () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.5F, 2.5F).sound(SoundType.GLASS))
    );
    public static final DeferredBlock<GlowingMushroomBlock> MUSH = BLOCKS.register(
        "mush",
        () -> new GlowingMushroomBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).noCollission().instabreak().randomTicks().sound(SoundType.GRASS)
                .lightLevel(state -> 7).pushReaction(PushReaction.DESTROY)
        )
    );
    public static final DeferredBlock<Block> MUSH_BLOCK = BLOCKS.registerSimpleBlock(
        "mush_block",
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.2F).sound(SoundType.GRASS).lightLevel(state -> 15)
    );
    public static final DeferredBlock<Block> MUSH_BLOCK_STEM = BLOCKS.registerSimpleBlock(
        "mush_block_stem",
        BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.3F).sound(SoundType.GRASS).lightLevel(state -> 3)
    );
    public static final DeferredBlock<SellafiteBlock> SELLAFIELD_SLAKED = registerSellafite("sellafield_slaked", MapColor.COLOR_GRAY, 5.0F, 6.0F);
    public static final DeferredBlock<SellafiteBlock> SELLAFIELD_0 = registerSellafite("sellafield_0", MapColor.COLOR_GREEN, 5.0F, 6.0F);
    public static final DeferredBlock<SellafiteBlock> SELLAFIELD_1 = registerSellafite("sellafield_1", MapColor.COLOR_GREEN, 5.0F, 6.0F);
    public static final DeferredBlock<SellafiteBlock> SELLAFIELD_2 = registerSellafite("sellafield_2", MapColor.COLOR_GREEN, 5.0F, 6.0F);
    public static final DeferredBlock<SellafiteBlock> SELLAFIELD_3 = registerSellafite("sellafield_3", MapColor.COLOR_LIGHT_GREEN, 5.0F, 7.0F);
    public static final DeferredBlock<SellafiteBlock> SELLAFIELD_4 = registerSellafite("sellafield_4", MapColor.COLOR_LIGHT_GREEN, 5.0F, 8.0F);
    public static final DeferredBlock<SellafiteBlock> SELLAFIELD_CORE = registerSellafite("sellafield_core", MapColor.COLOR_LIGHT_GREEN, 10.0F, 9.0F);
    public static final DeferredBlock<Block> BLOCK_YELLOWCAKE = registerFallingBlock("block_yellowcake", MapColor.SAND, 5.0F, 600.0F, SoundType.SAND, false);
    public static final DeferredBlock<Block> BLOCK_RED_PHOSPHORUS = registerFallingBlock("block_red_phosphorus", MapColor.SAND, 5.0F, 10.0F, SoundType.SAND, false);
    public static final DeferredBlock<Block> ASH_DIGAMMA = registerFallingBlock("ash_digamma", MapColor.SAND, 0.5F, 150.0F, SoundType.SAND, false);
    public static final DeferredBlock<Block> SAND_BORON = registerFallingBlock("sand_boron", MapColor.SAND, 0.5F, 0.5F, SoundType.SAND, false);
    public static final DeferredBlock<Block> SAND_LEAD = registerFallingBlock("sand_lead", MapColor.SAND, 0.5F, 0.5F, SoundType.SAND, false);
    public static final DeferredBlock<Block> SAND_URANIUM = registerFallingBlock("sand_uranium", MapColor.SAND, 0.5F, 0.5F, SoundType.SAND, false);
    public static final DeferredBlock<Block> SAND_POLONIUM = registerFallingBlock("sand_polonium", MapColor.SAND, 0.5F, 0.5F, SoundType.SAND, false);
    public static final DeferredBlock<Block> SAND_QUARTZ = registerFallingBlock("sand_quartz", MapColor.SAND, 0.5F, 0.5F, SoundType.SAND, false);
    public static final DeferredBlock<Block> SAND_GOLD = registerFallingBlock("sand_gold", MapColor.SAND, 0.5F, 0.5F, SoundType.SAND, false);
    public static final DeferredBlock<Block> SAND_GOLD198 = registerFallingBlock("sand_gold198", MapColor.SAND, 0.5F, 0.5F, SoundType.SAND, false);

    private static DeferredBlock<DarkFusionComponentBlock> registerDarkFusionComponent(DarkFusionComponentBlock.Kind kind) {
        return BLOCKS.register("dfc_" + kind.getSerializedName(), () -> new DarkFusionComponentBlock(
            kind,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 10.0F)
                .sound(SoundType.METAL)
                .noOcclusion()
        ));
    }

    private static DeferredBlock<DeadPlantBlock> registerDeadPlant(String name) {
        return BLOCKS.register(name, () -> new DeadPlantBlock(
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .replaceable()
                .noCollission()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
        ));
    }

    private static <T extends Block> DeferredBlock<T> registerFoundry(String name, java.util.function.Function<BlockBehaviour.Properties, T> factory) {
        return BLOCKS.registerBlock(name, factory, BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .requiresCorrectToolForDrops()
            .strength(5.0F, 10.0F)
            .sound(SoundType.STONE)
            .noOcclusion());
    }

    private static <T extends Block> DeferredBlock<T> registerHeater(String name, java.util.function.Function<BlockBehaviour.Properties, T> factory) {
        return BLOCKS.registerBlock(name, factory, BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .requiresCorrectToolForDrops()
            .strength(5.0F, 10.0F)
            .sound(SoundType.METAL));
    }

    private HbmBlocks() {
    }

    private static DeferredBlock<Block> registerFuelBlock(String name, float destroyTime, float explosionResistance, boolean wood) {
        return BLOCKS.registerSimpleBlock(
            name,
            BlockBehaviour.Properties.of()
                .mapColor(wood ? MapColor.WOOD : MapColor.COLOR_BLACK)
                .strength(destroyTime, explosionResistance)
                .sound(wood ? SoundType.WOOD : SoundType.STONE)
        );
    }

    private static DeferredBlock<ExplosiveBlock> registerExplosive(String name, ExplosiveBlock.Charge charge) {
        return BLOCKS.register(name, () -> new ExplosiveBlock(charge, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.1F, 0.0F).sound(SoundType.METAL)));
    }

    /** The bombs refer to items, which do not exist before the blocks do. */
    private static DeferredBlock<NuclearBombBlock> registerBomb(String name, Supplier<NuclearBomb> bomb) {
        return BLOCKS.register(
            name,
            () -> new NuclearBombBlock(bomb.get(), BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5.0F, 6000.0F).sound(SoundType.METAL).noOcclusion())
        );
    }

    private static DeferredBlock<Block> registerWasteSoil(String name, MapColor mapColor, int light, Exposure exposure, boolean mycelium) {
        return BLOCKS.register(
            name,
            () -> new WasteSoilBlock(
                BlockBehaviour.Properties.of().mapColor(mapColor).strength(0.5F, 1.0F).sound(SoundType.GRAVEL).lightLevel(state -> light).isValidSpawn(WasteBlock.spawnRule()),
                exposure,
                mycelium
            )
        );
    }

    private static DeferredBlock<Block> registerWasteSand(String name, MapColor mapColor, float explosionResistance, SoundType soundType, Exposure exposure) {
        return BLOCKS.register(
            name,
            () -> new WasteSandBlock(
                BlockBehaviour.Properties.of().mapColor(mapColor).strength(0.5F, explosionResistance).sound(soundType).isValidSpawn(WasteBlock.spawnRule()),
                exposure
            )
        );
    }

    private static DeferredBlock<Block> registerWasteRock(String name, MapColor mapColor, float destroyTime, float explosionResistance, SoundType soundType) {
        return BLOCKS.register(
            name,
            () -> new WasteBlock(
                BlockBehaviour.Properties.of().mapColor(mapColor).requiresCorrectToolForDrops().strength(destroyTime, explosionResistance).sound(soundType),
                Exposure.NONE,
                true
            )
        );
    }

    private static DeferredBlock<AshLayerBlock> registerAshLayer(String name, MapColor mapColor) {
        return BLOCKS.register(
            name,
            () -> new AshLayerBlock(
                BlockBehaviour.Properties.of().mapColor(mapColor).strength(0.1F).sound(SoundType.SNOW).replaceable().isValidSpawn(WasteBlock.spawnRule())
                    .pushReaction(PushReaction.DESTROY)
            )
        );
    }

    private static DeferredBlock<SellafiteBlock> registerSellafite(String name, MapColor mapColor, float destroyTime, float explosionResistance) {
        return BLOCKS.register(
            name,
            () -> new SellafiteBlock(
                BlockBehaviour.Properties.of().mapColor(mapColor).requiresCorrectToolForDrops().strength(destroyTime, explosionResistance).sound(SoundType.STONE)
            )
        );
    }

    /** Like {@link #registerStoneBlock}, but the block contaminates its surroundings. */
    private static DeferredBlock<Block> registerRadioactiveBlock(
        String name,
        MapColor mapColor,
        float destroyTime,
        float explosionResistance,
        SoundType soundType
    ) {
        return BLOCKS.register(
            name,
            () -> new RadioactiveBlock(
                BlockBehaviour.Properties.of().mapColor(mapColor).requiresCorrectToolForDrops().strength(destroyTime, explosionResistance).sound(soundType)
            )
        );
    }

    private static DeferredBlock<Block> registerHorizontalDecoBlock(
        String name,
        float destroyTime,
        float explosionResistance,
        Function<Direction, VoxelShape> shape
    ) {
        return BLOCKS.register(
            name,
            () -> new HorizontalDecoBlock(
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(destroyTime, explosionResistance)
                    .sound(SoundType.METAL)
                    .noOcclusion(),
                shape
            )
        );
    }

    private static DeferredBlock<AnvilBlock> registerAnvil(String name, int tier) {
        return BLOCKS.register(
            name,
            () -> new AnvilBlock(
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 100.0F)
                    .sound(SoundType.ANVIL)
                    .noOcclusion(),
                tier
            )
        );
    }

    private static DeferredBlock<TurretBlock> registerTurret(String name, float resistance) {
        return BLOCKS.registerBlock(
            name,
            TurretBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, resistance).sound(SoundType.METAL)
        );
    }

    private static DeferredBlock<SmallTurretBlock> registerSmallTurret(String name) {
        return BLOCKS.registerBlock(
            name,
            SmallTurretBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL).noOcclusion()
        );
    }

    private static DeferredBlock<Block> registerFallingBlock(
        String name,
        MapColor mapColor,
        float destroyTime,
        float explosionResistance,
        SoundType soundType,
        boolean requiresTool
    ) {
        return BLOCKS.register(name, () -> {
            BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                .mapColor(mapColor)
                .strength(destroyTime, explosionResistance)
                .sound(soundType);
            return new ColoredFallingBlock(
                new ColorRGBA(mapColor.col | 0xFF000000),
                requiresTool ? properties.requiresCorrectToolForDrops() : properties
            );
        });
    }

    private static DeferredBlock<Block> registerGlassBlock(String name, float destroyTime, float explosionResistance, int light, boolean metal) {
        return BLOCKS.register(
            name,
            () -> new net.minecraft.world.level.block.TransparentBlock(
                BlockBehaviour.Properties.of()
                    .mapColor(metal ? MapColor.METAL : MapColor.NONE)
                    .strength(destroyTime, explosionResistance)
                    .sound(metal ? SoundType.METAL : SoundType.GLASS)
                    .noOcclusion()
                    .lightLevel(state -> light)
            )
        );
    }

    private static DeferredBlock<Block> registerSimpleBlock(String name, BlockBehaviour.Properties properties) {
        return BLOCKS.registerSimpleBlock(name, properties);
    }

    private static DeferredBlock<Block> registerStoneBlock(String name, MapColor mapColor, float destroyTime, float explosionResistance) {
        return registerStoneBlock(name, mapColor, destroyTime, explosionResistance, SoundType.STONE);
    }

    private static DeferredBlock<Block> registerStoneBlock(
        String name,
        MapColor mapColor,
        float destroyTime,
        float explosionResistance,
        SoundType soundType
    ) {
        return BLOCKS.registerSimpleBlock(
            name,
            BlockBehaviour.Properties.of()
                .mapColor(mapColor)
                .requiresCorrectToolForDrops()
                .strength(destroyTime, explosionResistance)
                .sound(soundType)
        );
    }

    private static DeferredBlock<LargeDoorBlock> registerLargeDoor(LargeDoor door, float destroyTime, float explosionResistance) {
        return BLOCKS.register(door.getSerializedName(), () -> LargeDoorBlock.create(
            door,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(destroyTime, explosionResistance)
                .sound(SoundType.METAL)
        ));
    }

    private static DeferredBlock<Block> registerMetalBlock(String name, float destroyTime, float explosionResistance) {
        return BLOCKS.registerSimpleBlock(
            name,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(destroyTime, explosionResistance)
                .sound(SoundType.METAL)
        );
    }

    private static DeferredBlock<RotatedPillarBlock> registerMetalPillarBlock(String name, float destroyTime, float explosionResistance) {
        return registerPillarBlock(name, MapColor.METAL, destroyTime, explosionResistance, SoundType.METAL);
    }

    private static DeferredBlock<RotatedPillarBlock> registerPillarBlock(
        String name,
        MapColor mapColor,
        float destroyTime,
        float explosionResistance,
        SoundType soundType
    ) {
        return BLOCKS.register(
            name,
            () -> new RotatedPillarBlock(
                BlockBehaviour.Properties.of()
                    .mapColor(mapColor)
                    .requiresCorrectToolForDrops()
                    .strength(destroyTime, explosionResistance)
                    .sound(soundType)
            )
        );
    }

    private static DeferredBlock<LadderBlock> registerLadderBlock(String name) {
        return BLOCKS.register(
            name,
            () -> new LadderBlock(
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 3.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
            )
        );
    }

    private static DeferredBlock<Block> registerOreBlock(String name, int xp) {
        return registerOreBlock(name, xp, 10.0F);
    }

    private static DeferredBlock<Block> registerOreBlock(String name, int xp, float explosionResistance) {
        return registerOreBlock(name, xp, 5.0F, explosionResistance);
    }

    private static DeferredBlock<Block> registerOreBlock(String name, int xp, float destroyTime, float explosionResistance) {
        return BLOCKS.register(name, () -> new DropExperienceBlock(
            ConstantInt.of(xp),
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(destroyTime, explosionResistance)
                .sound(SoundType.STONE)
        ));
    }

    /** Ore and building blocks with gas inside. */
    private static DeferredBlock<Block> registerOutgassingBlock(String name, int xp, float destroyTime, float explosionResistance) {
        return registerOutgassingBlock(name, xp, destroyTime, explosionResistance, SoundType.STONE);
    }

    private static DeferredBlock<Block> registerOutgassingBlock(String name, int xp, float destroyTime, float explosionResistance, SoundType sound) {
        return BLOCKS.register(name, () -> new OutgassingBlock(
            xp, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(destroyTime, explosionResistance).sound(sound)));
    }

    static {
        // The placeholder that it used to have
        BLOCKS.addAlias(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "gas_chlorine"), ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "chlorine_gas"));
    }

    private static DeferredBlock<GasBlock> registerGas(String name, GasBlock.Kind kind) {
        return BLOCKS.register(name, () -> new GasBlock(kind, BlockBehaviour.Properties.of().mapColor(MapColor.NONE)));
    }

    private static DeferredBlock<VentBlock> registerVent(String name, PoisonCloudEntity.@Nullable Kind cloud, double spread) {
        return BLOCKS.register(name, () -> new VentBlock(
            cloud, spread, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(5.0F, 10.0F).sound(SoundType.METAL)));
    }

    private static DeferredBlock<GeyserBlock> registerGeyser(String name, GeyserBlock.Kind kind, MapColor color, float destroyTime) {
        return BLOCKS.register(name, () -> new GeyserBlock(
            kind, BlockBehaviour.Properties.of().mapColor(color).requiresCorrectToolForDrops().strength(destroyTime, destroyTime).sound(SoundType.STONE)
                .lightLevel(state -> kind == GeyserBlock.Kind.NETHER ? 15 : 0)));
    }

    private static DeferredBlock<StairBlock> registerStairsBlock(String name, DeferredBlock<? extends Block> baseBlock) {
        return BLOCKS.register(name, () -> new StairBlock(
            baseBlock.get().defaultBlockState(),
            BlockBehaviour.Properties.ofFullCopy(baseBlock.get())
        ));
    }

    private static DeferredBlock<SlabBlock> registerSlabBlock(String name, DeferredBlock<? extends Block> baseBlock) {
        return BLOCKS.register(name, () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(baseBlock.get())));
    }

    private static DeferredBlock<Block> registerBarrel(String name, int capacity, MapColor mapColor, SoundType soundType) {
        return BLOCKS.register(
            name,
            () -> new FluidBarrelBlock(
                capacity,
                BlockBehaviour.Properties.of()
                    .mapColor(mapColor)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 5.0F)
                    .sound(soundType)
                    .noOcclusion()
            )
        );
    }

    private static DeferredBlock<BatteryStorageBlock> registerBattery(String name, long capacity) {
        return BLOCKS.register(
            name,
            () -> new BatteryStorageBlock(
                capacity,
                BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 10.0F)
                    .sound(SoundType.METAL)
            )
        );
    }
}
