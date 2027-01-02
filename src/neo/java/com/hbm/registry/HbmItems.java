package com.hbm.registry;

import com.hbm.api.block.Toolable;
import com.hbm.item.BobmazonCatalogItem;
import com.hbm.item.BombCallerItem;
import com.hbm.item.BossSpawnItem;
import com.hbm.item.CrateCallerItem;
import com.hbm.item.CustomMissileItem;
import com.hbm.item.DebugWandItem;
import com.hbm.item.DoorSkinItem;
import com.hbm.item.FuelRodItem;
import com.hbm.item.GuideBookItem;
import com.hbm.item.InfiniteBarrelItem;
import com.hbm.item.JetpackItem;
import com.hbm.item.JetpackTankItem;
import com.hbm.item.KeyItem;
import com.hbm.item.KeyKitItem;
import com.hbm.item.LifeExtenderItem;
import com.hbm.item.MagneticExtractorItem;
import com.hbm.item.MeshBlockItem;
import com.hbm.item.MeteorRemoteItem;
import com.hbm.item.MirrorToolItem;
import com.hbm.item.MissilePartItem;
import com.hbm.item.PadlockItem;
import com.hbm.item.PeasItem;
import com.hbm.item.PoweredArmorItem;
import com.hbm.item.ReactorSensorItem;
import com.hbm.item.SatelliteControllerItem;
import com.hbm.item.SelfChargingBatteryItem;
import com.hbm.item.SirenTrackItem;
import com.hbm.item.StructureWandItem;
import com.hbm.item.TelelinkerItem;
import com.hbm.item.ToolingItem;
import com.hbm.item.WatzPelletItem;
import com.hbm.item.WingsItem;
import com.hbm.item.AnalyzerItem;
import com.hbm.item.BalefireAndSteelItem;
import com.hbm.item.BoltgunItem;
import com.hbm.item.BoxcarsBookItem;
import com.hbm.item.BrittleSpadeItem;
import com.hbm.item.BuildingWandItem;
import com.hbm.item.CanteenItem;
import com.hbm.item.CleavingSwordItem;
import com.hbm.item.ColtassItem;
import com.hbm.item.CrucibleItem;
import com.hbm.item.DeadmanDetonatorItem;
import com.hbm.item.DesignatorItem;
import com.hbm.item.DropReactionItem;
import com.hbm.item.EffectFoodItem;
import com.hbm.item.FusionCoreItem;
import com.hbm.item.GlitchItem;
import com.hbm.item.GunKitItem;
import com.hbm.item.InfiniteWaterItem;
import com.hbm.item.InjectionItem;
import com.hbm.item.LungDiagnosticItem;
import com.hbm.item.MatchstickItem;
import com.hbm.item.MeltdownToolItem;
import com.hbm.item.OilDetectorItem;
import com.hbm.item.PancakeItem;
import com.hbm.item.PolaroidItem;
import com.hbm.item.PotatosItem;
import com.hbm.item.PowerFistItem;
import com.hbm.item.PoweredToolItem;
import com.hbm.item.RagItem;
import com.hbm.item.RedstoneSwordItem;
import com.hbm.item.RiggedCellItem;
import com.hbm.item.RodOfDiscordItem;
import com.hbm.item.StabilizerLensItem;
import com.hbm.item.StopperItem;
import com.hbm.item.TurretControllerItem;
import com.hbm.item.TurretChipItem;
import com.hbm.gun.DartGunItem;
import com.hbm.gun.EnergyCellItem;
import com.hbm.gun.EnergyGunItem;
import com.hbm.gun.GunItem;
import com.hbm.HbmNuclearTech;
import com.hbm.armor.ArmorModSlot;
import com.hbm.armor.HbmHazardClass;
import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.item.ArmorModItem;
import com.hbm.item.BatteryArmorModItem;
import com.hbm.item.BatteryItem;
import com.hbm.item.BombPartItem;
import com.hbm.item.BottledDrinkItem;
import com.hbm.item.CharmArmorModItem;
import com.hbm.item.CladdingArmorModItem;
import com.hbm.item.CraftingRemainderItem;
import com.hbm.item.CraftingRemainderLoreItem;
import com.hbm.item.DetonatorItem;
import com.hbm.item.DigammaDiagnosticItem;
import com.hbm.item.DurableTooltipItem;
import com.hbm.item.FluidContainerItem;
import com.hbm.item.GasMaskArmorItem;
import com.hbm.item.GasMaskAttachmentItem;
import com.hbm.item.GasMaskFilterItem;
import com.hbm.item.GasSensorArmorModItem;
import com.hbm.item.GrenadeItem;
import com.hbm.item.HealthArmorModItem;
import com.hbm.item.HotItem;
import com.hbm.item.InsertArmorModItem;
import com.hbm.item.InstantMedicalItem;
import com.hbm.item.KitItem;
import com.hbm.item.LaserCrystalItem;
import com.hbm.item.LaserDetonatorItem;
import com.hbm.item.LodestoneArmorModItem;
import com.hbm.item.LoreItem;
import com.hbm.item.MedalArmorModItem;
import com.hbm.item.MedicalPillItem;
import com.hbm.item.ModularArmorItem;
import com.hbm.item.MoldItem;
import com.hbm.item.PadsArmorModItem;
import com.hbm.item.RadiationMeterItem;
import com.hbm.item.RedcoilCapacitorItem;
import com.hbm.item.ReviveArmorModItem;
import com.hbm.item.ScrapsItem;
import com.hbm.item.ServoArmorModItem;
import com.hbm.item.SurveyLensArmorModItem;
import com.hbm.item.SurveyScannerItem;
import com.hbm.item.TooltipArmorModItem;
import com.hbm.item.UnstableItem;
import com.hbm.item.WiringItem;
import com.hbm.item.machine.AssemblyTemplateItem;
import com.hbm.item.machine.ChemistryTemplateItem;
import com.hbm.item.machine.CrucibleTemplateItem;
import com.hbm.item.machine.TemplateFolderItem;
import com.hbm.machine.Wavelength;
import com.hbm.radiation.Disease;
import com.hbm.recipe.BobmazonOffer;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.ItemAbilities;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public final class HbmItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HbmNuclearTech.MODID);
    private static final List<Supplier<? extends Item>> PARTS_TAB_DYNAMIC_ITEMS = new ArrayList<>();
    private static final List<Supplier<? extends Item>> CONTROL_TAB_DYNAMIC_ITEMS = new ArrayList<>();
    private static final List<Supplier<? extends Item>> CONSUMABLE_TAB_DYNAMIC_ITEMS = new ArrayList<>();
    private static final List<Supplier<? extends Item>> WEAPON_TAB_DYNAMIC_ITEMS = new ArrayList<>();
    private static final List<Supplier<? extends Item>> NUKE_TAB_DYNAMIC_ITEMS = new ArrayList<>();
    private static final List<Supplier<? extends Item>> MISSILE_TAB_DYNAMIC_ITEMS = new ArrayList<>();
    public static final DeferredItem<Item> INGOT_ADVANCED_ALLOY = ITEMS.registerSimpleItem("ingot_advanced_alloy");
    public static final DeferredItem<Item> INGOT_ALUMINIUM = ITEMS.registerSimpleItem("ingot_aluminium");
    public static final DeferredItem<Item> INGOT_BERYLLIUM = ITEMS.registerSimpleItem("ingot_beryllium");
    public static final DeferredItem<Item> INGOT_COPPER = ITEMS.registerSimpleItem("ingot_copper");
    public static final DeferredItem<Item> INGOT_LEAD = ITEMS.registerSimpleItem("ingot_lead");
    public static final DeferredItem<Item> INGOT_RED_COPPER = ITEMS.registerSimpleItem("ingot_red_copper");
    public static final DeferredItem<Item> INGOT_STEEL = ITEMS.registerSimpleItem("ingot_steel");
    public static final DeferredItem<Item> INGOT_TITANIUM = ITEMS.registerSimpleItem("ingot_titanium");
    public static final DeferredItem<Item> INGOT_TUNGSTEN = ITEMS.registerSimpleItem("ingot_tungsten");
    public static final DeferredItem<Item> INGOT_URANIUM = ITEMS.registerSimpleItem("ingot_uranium");
    public static final DeferredItem<Item> HAZMAT_CLOTH = ITEMS.registerSimpleItem("hazmat_cloth");
    public static final DeferredItem<Item> HAZMAT_CLOTH_RED = registerSimplePartItem("hazmat_cloth_red");
    public static final DeferredItem<Item> HAZMAT_CLOTH_GREY = registerSimplePartItem("hazmat_cloth_grey");
    public static final DeferredItem<Item> UPGRADE_TEMPLATE = registerLoreItem("upgrade_template", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> DEUTERIUM_FILTER = ITEMS.registerSimpleItem("deuterium_filter");
    public static final DeferredItem<Item> CIRCUIT_VACUUM_TUBE = ITEMS.registerSimpleItem("circuit_vacuum_tube");
    public static final DeferredItem<Item> CIRCUIT_CAPACITOR = ITEMS.registerSimpleItem("circuit_capacitor");
    public static final DeferredItem<Item> CIRCUIT_CAPACITOR_TANTALIUM = ITEMS.registerSimpleItem("circuit_capacitor_tantalium");
    public static final DeferredItem<Item> CIRCUIT_ATOMIC_CLOCK = ITEMS.registerSimpleItem("circuit_atomic_clock");
    public static final DeferredItem<Item> CIRCUIT_PCB = ITEMS.registerSimpleItem("circuit_pcb");
    public static final DeferredItem<Item> CIRCUIT_CRT_TUBE = ITEMS.registerSimpleItem("circuit_crt_tube");
    public static final DeferredItem<Item> CIRCUIT_SILICON = ITEMS.registerSimpleItem("circuit_silicon");
    public static final DeferredItem<Item> CIRCUIT_CHIP = ITEMS.registerSimpleItem("circuit_chip");
    public static final DeferredItem<Item> CIRCUIT_CHIP_BISMOID = ITEMS.registerSimpleItem("circuit_chip_bismoid");
    public static final DeferredItem<Item> CIRCUIT_CHIP_QUANTUM = ITEMS.registerSimpleItem("circuit_chip_quantum");
    public static final DeferredItem<Item> CIRCUIT_ANALOG = ITEMS.registerSimpleItem("circuit_analog");
    public static final DeferredItem<Item> CIRCUIT_BASIC = ITEMS.registerSimpleItem("circuit_basic");
    public static final DeferredItem<Item> CIRCUIT_CAPACITOR_BOARD = ITEMS.registerSimpleItem("circuit_capacitor_board");
    public static final DeferredItem<Item> CIRCUIT_ADVANCED = ITEMS.registerSimpleItem("circuit_advanced");
    public static final DeferredItem<Item> CIRCUIT_BISMOID = ITEMS.registerSimpleItem("circuit_bismoid");
    public static final DeferredItem<Item> CIRCUIT_QUANTUM = ITEMS.registerSimpleItem("circuit_quantum");
    public static final DeferredItem<Item> CIRCUIT_CONTROLLER_CHASSIS = ITEMS.registerSimpleItem("circuit_controller_chassis");
    public static final DeferredItem<Item> CIRCUIT_CONTROLLER = ITEMS.registerSimpleItem("circuit_controller");
    public static final DeferredItem<Item> CIRCUIT_CONTROLLER_ADVANCED = ITEMS.registerSimpleItem("circuit_controller_advanced");
    public static final DeferredItem<Item> CIRCUIT_CONTROLLER_QUANTUM = ITEMS.registerSimpleItem("circuit_controller_quantum");
    public static final DeferredItem<Item> MECHANISM_REVOLVER_1 = ITEMS.registerSimpleItem("mechanism_revolver_1");
    public static final DeferredItem<Item> MECHANISM_REVOLVER_2 = ITEMS.registerSimpleItem("mechanism_revolver_2");
    public static final DeferredItem<Item> MECHANISM_RIFLE_1 = ITEMS.registerSimpleItem("mechanism_rifle_1");
    public static final DeferredItem<Item> MECHANISM_RIFLE_2 = ITEMS.registerSimpleItem("mechanism_rifle_2");
    public static final DeferredItem<Item> MECHANISM_LAUNCHER_1 = ITEMS.registerSimpleItem("mechanism_launcher_1");
    public static final DeferredItem<Item> MECHANISM_LAUNCHER_2 = ITEMS.registerSimpleItem("mechanism_launcher_2");
    public static final DeferredItem<Item> MECHANISM_SPECIAL = ITEMS.registerSimpleItem("mechanism_special");
    public static final DeferredItem<Item> PRIMER_357 = ITEMS.registerSimpleItem("primer_357");
    public static final DeferredItem<Item> PRIMER_44 = ITEMS.registerSimpleItem("primer_44");
    public static final DeferredItem<Item> PRIMER_9 = ITEMS.registerSimpleItem("primer_9");
    public static final DeferredItem<Item> PRIMER_50 = ITEMS.registerSimpleItem("primer_50");
    public static final DeferredItem<Item> PRIMER_BUCKSHOT = ITEMS.registerSimpleItem("primer_buckshot");
    public static final DeferredItem<Item> CASING_357 = ITEMS.registerSimpleItem("casing_357");
    public static final DeferredItem<Item> CASING_44 = ITEMS.registerSimpleItem("casing_44");
    public static final DeferredItem<Item> CASING_9 = ITEMS.registerSimpleItem("casing_9");
    public static final DeferredItem<Item> CASING_50 = ITEMS.registerSimpleItem("casing_50");
    public static final DeferredItem<Item> CASING_BUCKSHOT = ITEMS.registerSimpleItem("casing_buckshot");
    public static final DeferredItem<Item> MOLD_BASE = ITEMS.registerSimpleItem("mold_base");
    public static final DeferredItem<Item> PLATE_ADVANCED_ALLOY = ITEMS.registerSimpleItem("plate_advanced_alloy");
    public static final DeferredItem<Item> PLATE_ALUMINIUM = ITEMS.registerSimpleItem("plate_aluminium");
    public static final DeferredItem<Item> PLATE_ARMOR_AJR = ITEMS.registerSimpleItem("plate_armor_ajr");
    public static final DeferredItem<Item> PLATE_ARMOR_DNT = ITEMS.registerSimpleItem("plate_armor_dnt");
    public static final DeferredItem<Item> PLATE_ARMOR_FAU = ITEMS.registerSimpleItem("plate_armor_fau");
    public static final DeferredItem<Item> PLATE_ARMOR_HEV = ITEMS.registerSimpleItem("plate_armor_hev");
    public static final DeferredItem<Item> PLATE_ARMOR_LUNAR = ITEMS.registerSimpleItem("plate_armor_lunar");
    public static final DeferredItem<Item> PLATE_ARMOR_TITANIUM = ITEMS.registerSimpleItem("plate_armor_titanium");
    public static final DeferredItem<Item> PLATE_COMBINE_STEEL = ITEMS.registerSimpleItem("plate_combine_steel");
    public static final DeferredItem<Item> PLATE_COPPER = ITEMS.registerSimpleItem("plate_copper");
    public static final DeferredItem<Item> PLATE_DALEKANIUM = ITEMS.registerSimpleItem("plate_dalekanium");
    public static final DeferredItem<Item> PLATE_GOLD = ITEMS.registerSimpleItem("plate_gold");
    public static final DeferredItem<Item> PLATE_IRON = ITEMS.registerSimpleItem("plate_iron");
    public static final DeferredItem<Item> PLATE_LEAD = registerLoreItem("plate_lead");
    public static final DeferredItem<Item> PLATE_MIXED = ITEMS.registerSimpleItem("plate_mixed");
    public static final DeferredItem<Item> PLATE_SATURNITE = ITEMS.registerSimpleItem("plate_saturnite");
    public static final DeferredItem<Item> PLATE_STEEL = ITEMS.registerSimpleItem("plate_steel");
    public static final DeferredItem<Item> PLATE_TITANIUM = ITEMS.registerSimpleItem("plate_titanium");
    public static final DeferredItem<Item> CRYSTAL_IRON = ITEMS.registerSimpleItem("crystal_iron");
    public static final DeferredItem<Item> CRYSTAL_GOLD = ITEMS.registerSimpleItem("crystal_gold");
    public static final DeferredItem<Item> CRYSTAL_REDSTONE = ITEMS.registerSimpleItem("crystal_redstone");
    public static final DeferredItem<Item> CRYSTAL_LAPIS = ITEMS.registerSimpleItem("crystal_lapis");
    public static final DeferredItem<Item> CRYSTAL_DIAMOND = ITEMS.registerSimpleItem("crystal_diamond");
    public static final DeferredItem<Item> CRYSTAL_URANIUM = registerLoreItem("crystal_uranium");
    public static final DeferredItem<Item> CRYSTAL_THORIUM = registerLoreItem("crystal_thorium");
    public static final DeferredItem<Item> CRYSTAL_PLUTONIUM = registerLoreItem("crystal_plutonium");
    public static final DeferredItem<Item> CRYSTAL_TITANIUM = ITEMS.registerSimpleItem("crystal_titanium");
    public static final DeferredItem<Item> CRYSTAL_SULFUR = ITEMS.registerSimpleItem("crystal_sulfur");
    public static final DeferredItem<Item> CRYSTAL_NITER = ITEMS.registerSimpleItem("crystal_niter");
    public static final DeferredItem<Item> CRYSTAL_COPPER = ITEMS.registerSimpleItem("crystal_copper");
    public static final DeferredItem<Item> CRYSTAL_TUNGSTEN = ITEMS.registerSimpleItem("crystal_tungsten");
    public static final DeferredItem<Item> CRYSTAL_ALUMINIUM = ITEMS.registerSimpleItem("crystal_aluminium");
    public static final DeferredItem<Item> CRYSTAL_FLUORITE = ITEMS.registerSimpleItem("crystal_fluorite");
    public static final DeferredItem<Item> CRYSTAL_BERYLLIUM = ITEMS.registerSimpleItem("crystal_beryllium");
    public static final DeferredItem<Item> CRYSTAL_LEAD = registerLoreItem("crystal_lead");
    public static final DeferredItem<Item> CRYSTAL_ASBESTOS = registerLoreItem("crystal_asbestos");
    public static final DeferredItem<Item> CRYSTAL_RARE = ITEMS.registerSimpleItem("crystal_rare");
    public static final DeferredItem<Item> CRYSTAL_PHOSPHORUS = registerLoreItem("crystal_phosphorus");
    public static final DeferredItem<Item> CRYSTAL_LITHIUM = registerLoreItem("crystal_lithium");
    public static final DeferredItem<Item> CRYSTAL_CINNEBAR = ITEMS.registerSimpleItem("crystal_cinnebar");
    public static final DeferredItem<Item> CRYSTAL_COBALT = ITEMS.registerSimpleItem("crystal_cobalt");
    public static final DeferredItem<Item> CRYSTAL_STARMETAL = ITEMS.registerSimpleItem("crystal_starmetal");
    public static final DeferredItem<Item> CINNEBAR = registerSimplePartItem("cinnebar");
    public static final DeferredItem<Item> RARE_EARTH_CHUNK = registerSimplePartItem("rare_earth_chunk");
    public static final DeferredItem<Item> FRAGMENT_ACTINIUM = registerSimplePartItem("fragment_actinium");
    public static final DeferredItem<Item> FRAGMENT_BORON = registerSimplePartItem("fragment_boron");
    public static final DeferredItem<Item> FRAGMENT_CERIUM = registerSimplePartItem("fragment_cerium");
    public static final DeferredItem<Item> FRAGMENT_COBALT = registerSimplePartItem("fragment_cobalt");
    public static final DeferredItem<Item> FRAGMENT_COLTAN = registerSimplePartItem("fragment_coltan");
    public static final DeferredItem<Item> FRAGMENT_LANTHANIUM = registerSimplePartItem("fragment_lanthanium");
    public static final DeferredItem<Item> FRAGMENT_METEORITE = registerSimplePartItem("fragment_meteorite");
    public static final DeferredItem<Item> FRAGMENT_NEODYMIUM = registerSimplePartItem("fragment_neodymium");
    public static final DeferredItem<Item> FRAGMENT_NIOBIUM = registerSimplePartItem("fragment_niobium");
    public static final DeferredItem<Item> GEM_TANTALIUM = registerLoreItem("gem_tantalium");
    public static final DeferredItem<Item> COIL_ADVANCED_ALLOY = ITEMS.registerSimpleItem("coil_advanced_alloy");
    public static final DeferredItem<Item> COIL_ADVANCED_TORUS = ITEMS.registerSimpleItem("coil_advanced_torus");
    public static final DeferredItem<Item> COIL_COPPER = ITEMS.registerSimpleItem("coil_copper");
    public static final DeferredItem<Item> COIL_COPPER_TORUS = ITEMS.registerSimpleItem("coil_copper_torus");
    public static final DeferredItem<Item> COIL_GOLD = ITEMS.registerSimpleItem("coil_gold");
    public static final DeferredItem<Item> COIL_GOLD_TORUS = ITEMS.registerSimpleItem("coil_gold_torus");
    public static final DeferredItem<Item> COIL_MAGNETIZED_TUNGSTEN = registerLoreItem("coil_magnetized_tungsten");
    public static final DeferredItem<Item> COIL_TUNGSTEN = ITEMS.registerSimpleItem("coil_tungsten");
    public static final DeferredItem<Item> ASSEMBLY_IRON = ITEMS.registerSimpleItem("assembly_iron");
    public static final DeferredItem<Item> ASSEMBLY_STEEL = ITEMS.registerSimpleItem("assembly_steel");
    public static final DeferredItem<Item> ASSEMBLY_LEAD = registerLoreItem("assembly_lead");
    public static final DeferredItem<Item> ASSEMBLY_GOLD = ITEMS.registerSimpleItem("assembly_gold");
    public static final DeferredItem<Item> ASSEMBLY_SCHRABIDIUM = ITEMS.registerSimpleItem("assembly_schrabidium");
    public static final DeferredItem<Item> ASSEMBLY_NIGHTMARE = ITEMS.registerSimpleItem("assembly_nightmare");
    public static final DeferredItem<Item> ASSEMBLY_DESH = ITEMS.registerSimpleItem("assembly_desh");
    public static final DeferredItem<Item> ASSEMBLY_NOPIP = ITEMS.registerSimpleItem("assembly_nopip");
    public static final DeferredItem<Item> ASSEMBLY_SMG = ITEMS.registerSimpleItem("assembly_smg");
    public static final DeferredItem<Item> ASSEMBLY_556 = ITEMS.registerSimpleItem("assembly_556");
    public static final DeferredItem<Item> ASSEMBLY_UZI = ITEMS.registerSimpleItem("assembly_uzi");
    public static final DeferredItem<Item> ASSEMBLY_ACTIONEXPRESS = ITEMS.registerSimpleItem("assembly_actionexpress");
    public static final DeferredItem<Item> ASSEMBLY_CALAMITY = ITEMS.registerSimpleItem("assembly_calamity");
    public static final DeferredItem<Item> ASSEMBLY_LACUNAE = ITEMS.registerSimpleItem("assembly_lacunae");
    public static final DeferredItem<Item> ASSEMBLY_NUKE = ITEMS.registerSimpleItem("assembly_nuke");
    public static final DeferredItem<Item> ENTITY_GLOWING_ONE_SPAWN_EGG = ITEMS.register(
        "entity_glowing_one_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_GLOWING_ONE, 0x357C2E, 0x4CFF00, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_NUCLEAR_CREEPER_SPAWN_EGG = ITEMS.register(
        "entity_nuclear_creeper_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_NUCLEAR_CREEPER, 0x3D3D3D, 0xCECECE, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_TAINTED_CREEPER_SPAWN_EGG = ITEMS.register(
        "entity_tainted_creeper_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_TAINTED_CREEPER, 0x009CCA, 0x00F761, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_TESLA_CRAB_SPAWN_EGG = ITEMS.register(
        "entity_tesla_crab_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_TESLA_CRAB, 0x252324, 0xCF1718, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_TAINT_CRAB_SPAWN_EGG = ITEMS.register(
        "entity_taint_crab_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_TAINT_CRAB, 0x252324, 0x0082FF, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_MASK_MAN_SPAWN_EGG = ITEMS.register(
        "entity_mask_man_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_MASK_MAN, 0x78786F, 0x3E3E32, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_NTM_RADIATION_BLAZE_SPAWN_EGG = ITEMS.register(
        "entity_ntm_radiation_blaze_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_NTM_RADIATION_BLAZE, 0x303030, 0x27F000, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_NTM_FBI_SPAWN_EGG = ITEMS.register(
        "entity_ntm_fbi_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_NTM_FBI, 0xE79255, 0x1F3849, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_FUCC_A_DUCC_SPAWN_EGG = ITEMS.register(
        "entity_fucc_a_ducc_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_FUCC_A_DUCC, 0xD0D0D0, 0xEED900, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_ELDER_ONE_SPAWN_EGG = ITEMS.register(
        "entity_elder_one_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_ELDER_ONE, 0xFFFFFF, 0xFFBF00, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_THERMO_CAT_SPAWN_EGG = ITEMS.register(
        "entity_thermo_cat_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_THERMO_CAT, 0x2DBC14, 0xC2FF09, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_HUNTER_CHOPPER_SPAWN_EGG = ITEMS.register(
        "entity_hunter_chopper_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_HUNTER_CHOPPER, 0x000020, 0x2D2D72, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_CYBER_CRAB_SPAWN_EGG = ITEMS.register(
        "entity_cyber_crab_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_CYBER_CRAB, 0xAAAAAA, 0x444444, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_BALLS_O_TRON_SPAWN_EGG = ITEMS.register(
        "entity_balls_o_tron_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_BALLS_O_TRON, 0x434343, 0xA0A0A0, new Item.Properties())
    );
    public static final DeferredItem<Item> ENTITY_NTM_UFO_SPAWN_EGG = ITEMS.register(
        "entity_ntm_ufo_spawn_egg",
        () -> new DeferredSpawnEggItem(HbmEntityTypes.ENTITY_NTM_UFO, 0x00FFFF, 0x606060, new Item.Properties())
    );
    public static final DeferredItem<Item> MISSILE_NUCLEAR = ITEMS.registerSimpleItem("missile_nuclear");
    public static final DeferredItem<Item> AMMO_ROCKET = ITEMS.registerSimpleItem("ammo_rocket");
    public static final DeferredItem<Item> AMMO_AA_SHELL = ITEMS.registerSimpleItem("ammo_aa_shell");
    public static final DeferredItem<Item> AMMO_FALLING_NUKE = ITEMS.registerSimpleItem("ammo_falling_nuke");
    public static final DeferredItem<Item> AMMO_CHOPPER_MINE = ITEMS.registerSimpleItem("ammo_chopper_mine");
    public static final DeferredItem<Item> INGOT_ASBESTOS = registerSimplePartItem("ingot_asbestos");
    public static final DeferredItem<Item> INGOT_SILICON = registerSimplePartItem("ingot_silicon");
    public static final DeferredItem<Item> INGOT_MAGNETIZED_TUNGSTEN = registerSimplePartItem("ingot_magnetized_tungsten");
    public static final DeferredItem<Item> INGOT_STEEL_DUSTED = ITEMS.registerItem("ingot_steel_dusted", properties -> new HotItem(properties.component(HbmDataComponents.TIMES_FORGED.get(), 0), 200));
    public static final DeferredItem<Item> INGOT_CHAINSTEEL = registerHotItem("ingot_chainsteel", 100);
    public static final DeferredItem<Item> INGOT_METEORITE = registerHotItem("ingot_meteorite", 200);
    public static final DeferredItem<Item> INGOT_METEORITE_FORGED = registerHotItem("ingot_meteorite_forged", 200);
    public static final DeferredItem<Item> BLADE_METEORITE = registerHotItem("blade_meteorite", 200);
    public static final DeferredItem<Item> INGOT_COMBINE_STEEL = registerLorePartItem("ingot_combine_steel");
    public static final DeferredItem<Item> INGOT_DURA_STEEL = registerLorePartItem("ingot_dura_steel");
    public static final DeferredItem<Item> INGOT_TECHNETIUM = registerSimplePartItem("ingot_technetium");
    public static final DeferredItem<Item> INGOT_TCALLOY = registerSimplePartItem("ingot_tcalloy");
    public static final DeferredItem<Item> INGOT_CDALLOY = registerSimplePartItem("ingot_cdalloy");
    public static final DeferredItem<Item> INGOT_POLYMER = registerLorePartItem("ingot_polymer");
    public static final DeferredItem<Item> INGOT_BAKELITE = registerLorePartItem("ingot_bakelite");
    public static final DeferredItem<Item> INGOT_RUBBER = registerLorePartItem("ingot_rubber");
    public static final DeferredItem<Item> INGOT_BIORUBBER = registerLorePartItem("ingot_biorubber");
    public static final DeferredItem<Item> INGOT_PC = registerLorePartItem("ingot_pc");
    public static final DeferredItem<Item> INGOT_PVC = registerLorePartItem("ingot_pvc");
    public static final DeferredItem<Item> INGOT_DESH = registerLorePartItem("ingot_desh");
    public static final DeferredItem<Item> INGOT_SATURNITE = registerLorePartItem("ingot_saturnite");
    public static final DeferredItem<Item> INGOT_FERROURANIUM = registerSimplePartItem("ingot_ferrouranium");
    public static final DeferredItem<Item> INGOT_STARMETAL = registerLorePartItem("ingot_starmetal");
    public static final DeferredItem<Item> INGOT_BSCCO = registerLorePartItem("ingot_bscco");
    public static final DeferredItem<Item> INGOT_OSMIRIDIUM = registerLorePartItem("ingot_osmiridium");
    public static final DeferredItem<Item> INGOT_EUPHEMIUM = registerLorePartItem("ingot_euphemium");
    public static final DeferredItem<Item> INGOT_DINEUTRONIUM = registerLorePartItem("ingot_dineutronium");
    public static final DeferredItem<Item> INGOT_CADMIUM = registerSimplePartItem("ingot_cadmium");
    public static final DeferredItem<Item> INGOT_BISMUTH = registerLorePartItem("ingot_bismuth");
    public static final DeferredItem<Item> INGOT_ARSENIC = registerLorePartItem("ingot_arsenic");
    public static final DeferredItem<Item> INGOT_ZIRCONIUM = registerSimplePartItem("ingot_zirconium");
    public static final DeferredItem<Item> INGOT_CALCIUM = registerSimplePartItem("ingot_calcium");
    public static final DeferredItem<Item> INGOT_MUD = registerSimplePartItem("ingot_mud");
    public static final DeferredItem<Item> INGOT_TH232 = registerLorePartItem("ingot_th232");
    public static final DeferredItem<Item> INGOT_U233 = registerLorePartItem("ingot_u233");
    public static final DeferredItem<Item> INGOT_U235 = registerLorePartItem("ingot_u235");
    public static final DeferredItem<Item> INGOT_U238 = registerLorePartItem("ingot_u238");
    public static final DeferredItem<Item> INGOT_PLUTONIUM = registerLorePartItem("ingot_plutonium");
    public static final DeferredItem<Item> INGOT_PU238 = registerLorePartItem("ingot_pu238");
    public static final DeferredItem<Item> INGOT_PU239 = registerLorePartItem("ingot_pu239");
    public static final DeferredItem<Item> INGOT_PU240 = registerLorePartItem("ingot_pu240");
    public static final DeferredItem<Item> INGOT_PU241 = registerLorePartItem("ingot_pu241");
    public static final DeferredItem<Item> INGOT_PU_MIX = registerLorePartItem("ingot_pu_mix");
    public static final DeferredItem<Item> INGOT_AM241 = registerLorePartItem("ingot_am241");
    public static final DeferredItem<Item> INGOT_AM242 = registerLorePartItem("ingot_am242");
    public static final DeferredItem<Item> INGOT_AM_MIX = registerLorePartItem("ingot_am_mix");
    public static final DeferredItem<Item> INGOT_SCHRARANIUM = registerLorePartItem("ingot_schraranium");
    public static final DeferredItem<Item> INGOT_SCHRABIDIUM = registerLorePartItem("ingot_schrabidium");
    public static final DeferredItem<Item> INGOT_SCHRABIDATE = registerLorePartItem("ingot_schrabidate");
    public static final DeferredItem<Item> INGOT_SOLINIUM = registerLorePartItem("ingot_solinium");
    public static final DeferredItem<Item> INGOT_THORIUM_FUEL = registerLorePartItem("ingot_thorium_fuel");
    public static final DeferredItem<Item> INGOT_URANIUM_FUEL = registerLorePartItem("ingot_uranium_fuel");
    public static final DeferredItem<Item> INGOT_MOX_FUEL = registerLorePartItem("ingot_mox_fuel");
    public static final DeferredItem<Item> INGOT_PLUTONIUM_FUEL = registerLorePartItem("ingot_plutonium_fuel");
    public static final DeferredItem<Item> INGOT_NEPTUNIUM_FUEL = registerLorePartItem("ingot_neptunium_fuel");
    public static final DeferredItem<Item> INGOT_AMERICIUM_FUEL = registerLorePartItem("ingot_americium_fuel");
    public static final DeferredItem<Item> INGOT_LES = registerLorePartItem("ingot_les");
    public static final DeferredItem<Item> INGOT_SCHRABIDIUM_FUEL = registerLorePartItem("ingot_schrabidium_fuel");
    public static final DeferredItem<Item> INGOT_HES = registerLorePartItem("ingot_hes");
    public static final DeferredItem<Item> INGOT_NEPTUNIUM = registerLorePartItem("ingot_neptunium");
    public static final DeferredItem<Item> INGOT_TENNESSINE = registerLorePartItem("ingot_tennessine");
    public static final DeferredItem<Item> INGOT_POLONIUM = registerLorePartItem("ingot_polonium");
    public static final DeferredItem<Item> INGOT_PHOSPHORUS = registerLorePartItem("ingot_phosphorus");
    public static final DeferredItem<Item> INGOT_BORON = registerSimplePartItem("ingot_boron");
    public static final DeferredItem<Item> INGOT_FIBERGLASS = registerLorePartItem("ingot_fiberglass");
    public static final DeferredItem<Item> INGOT_NIOBIUM = registerLorePartItem("ingot_niobium");
    public static final DeferredItem<Item> INGOT_ACTINIUM = registerLorePartItem("ingot_actinium");
    public static final DeferredItem<Item> INGOT_NEODYMIUM = registerLorePartItem("ingot_neodymium");
    public static final DeferredItem<Item> INGOT_BROMINE = registerLorePartItem("ingot_bromine");
    public static final DeferredItem<Item> INGOT_CAESIUM = registerLorePartItem("ingot_caesium");
    public static final DeferredItem<Item> INGOT_CERIUM = registerLorePartItem("ingot_cerium");
    public static final DeferredItem<Item> INGOT_LANTHANIUM = registerLorePartItem("ingot_lanthanium");
    public static final DeferredItem<Item> INGOT_TANTALIUM = registerLorePartItem("ingot_tantalium");
    public static final DeferredItem<Item> INGOT_ASTATINE = registerLorePartItem("ingot_astatine");
    public static final DeferredItem<Item> INGOT_FIREBRICK = registerSimplePartItem("ingot_firebrick");
    public static final DeferredItem<Item> INGOT_COBALT = registerLorePartItem("ingot_cobalt");
    public static final DeferredItem<Item> INGOT_CO60 = registerLorePartItem("ingot_co60");
    public static final DeferredItem<Item> INGOT_STRONTIUM = registerLorePartItem("ingot_strontium");
    public static final DeferredItem<Item> INGOT_SR90 = registerLorePartItem("ingot_sr90");
    public static final DeferredItem<Item> INGOT_IODINE = registerLorePartItem("ingot_iodine");
    public static final DeferredItem<Item> INGOT_I131 = registerLorePartItem("ingot_i131");
    public static final DeferredItem<Item> INGOT_AU198 = registerLorePartItem("ingot_au198");
    public static final DeferredItem<Item> INGOT_PB209 = registerLorePartItem("ingot_pb209");
    public static final DeferredItem<Item> INGOT_RA226 = registerLorePartItem("ingot_ra226");
    public static final DeferredItem<Item> INGOT_AC227 = registerLorePartItem("ingot_ac227");
    public static final DeferredItem<Item> INGOT_GH336 = registerLorePartItem("ingot_gh336");
    public static final DeferredItem<Item> INGOT_RADSPICE = registerLorePartItem("ingot_radspice");
    public static final DeferredItem<Item> INGOT_REIIUM = registerLorePartItem("ingot_reiium");
    public static final DeferredItem<Item> INGOT_WEIDANIUM = registerLorePartItem("ingot_weidanium");
    public static final DeferredItem<Item> INGOT_AUSTRALIUM = registerLorePartItem("ingot_australium");
    public static final DeferredItem<Item> INGOT_VERTICIUM = registerLorePartItem("ingot_verticium");
    public static final DeferredItem<Item> INGOT_UNOBTAINIUM = registerLorePartItem("ingot_unobtainium");
    public static final DeferredItem<Item> INGOT_DAFFERGON = registerLorePartItem("ingot_daffergon");
    public static final DeferredItem<Item> BILLET_TH232 = registerLorePartItem("billet_th232");
    public static final DeferredItem<Item> BILLET_URANIUM = registerLorePartItem("billet_uranium");
    public static final DeferredItem<Item> BILLET_U233 = registerLorePartItem("billet_u233");
    public static final DeferredItem<Item> BILLET_U235 = registerLorePartItem("billet_u235");
    public static final DeferredItem<Item> BILLET_U238 = registerLorePartItem("billet_u238");
    public static final DeferredItem<Item> BILLET_PLUTONIUM = registerLorePartItem("billet_plutonium");
    public static final DeferredItem<Item> BILLET_PU238 = registerLorePartItem("billet_pu238");
    public static final DeferredItem<Item> BILLET_PU239 = registerLorePartItem("billet_pu239");
    public static final DeferredItem<Item> BILLET_PU240 = registerLorePartItem("billet_pu240");
    public static final DeferredItem<Item> BILLET_PU241 = registerLorePartItem("billet_pu241");
    public static final DeferredItem<Item> BILLET_PU_MIX = registerLorePartItem("billet_pu_mix");
    public static final DeferredItem<Item> BILLET_AM241 = registerLorePartItem("billet_am241");
    public static final DeferredItem<Item> BILLET_AM242 = registerLorePartItem("billet_am242");
    public static final DeferredItem<Item> BILLET_AM_MIX = registerLorePartItem("billet_am_mix");
    public static final DeferredItem<Item> BILLET_NEPTUNIUM = registerLorePartItem("billet_neptunium");
    public static final DeferredItem<Item> BILLET_POLONIUM = registerLorePartItem("billet_polonium");
    public static final DeferredItem<Item> BILLET_TECHNETIUM = registerLorePartItem("billet_technetium");
    public static final DeferredItem<Item> BILLET_CO60 = registerLorePartItem("billet_co60");
    public static final DeferredItem<Item> BILLET_SR90 = registerLorePartItem("billet_sr90");
    public static final DeferredItem<Item> BILLET_AU198 = registerLorePartItem("billet_au198");
    public static final DeferredItem<Item> BILLET_PB209 = registerLorePartItem("billet_pb209");
    public static final DeferredItem<Item> BILLET_RA226 = registerLorePartItem("billet_ra226");
    public static final DeferredItem<Item> BILLET_AC227 = registerLorePartItem("billet_ac227");
    public static final DeferredItem<Item> BILLET_GH336 = registerLorePartItem("billet_gh336");
    public static final DeferredItem<Item> BILLET_BERYLLIUM = registerSimplePartItem("billet_beryllium");
    public static final DeferredItem<Item> BILLET_SILICON = registerSimplePartItem("billet_silicon");
    public static final DeferredItem<Item> BILLET_BISMUTH = registerSimplePartItem("billet_bismuth");
    public static final DeferredItem<Item> BILLET_ZIRCONIUM = registerSimplePartItem("billet_zirconium");
    public static final DeferredItem<Item> BILLET_ZFB_BISMUTH = registerLorePartItem("billet_zfb_bismuth");
    public static final DeferredItem<Item> BILLET_ZFB_PU241 = registerLorePartItem("billet_zfb_pu241");
    public static final DeferredItem<Item> BILLET_ZFB_AM_MIX = registerLorePartItem("billet_zfb_am_mix");
    public static final DeferredItem<Item> BILLET_SCHRABIDIUM = registerLorePartItem("billet_schrabidium");
    public static final DeferredItem<Item> BILLET_SOLINIUM = registerLorePartItem("billet_solinium");
    public static final DeferredItem<Item> BILLET_THORIUM_FUEL = registerLorePartItem("billet_thorium_fuel");
    public static final DeferredItem<Item> BILLET_URANIUM_FUEL = registerLorePartItem("billet_uranium_fuel");
    public static final DeferredItem<Item> BILLET_MOX_FUEL = registerLorePartItem("billet_mox_fuel");
    public static final DeferredItem<Item> BILLET_PLUTONIUM_FUEL = registerLorePartItem("billet_plutonium_fuel");
    public static final DeferredItem<Item> BILLET_NEPTUNIUM_FUEL = registerLorePartItem("billet_neptunium_fuel");
    public static final DeferredItem<Item> BILLET_AMERICIUM_FUEL = registerLorePartItem("billet_americium_fuel");
    public static final DeferredItem<Item> BILLET_LES = registerLorePartItem("billet_les");
    public static final DeferredItem<Item> BILLET_SCHRABIDIUM_FUEL = registerLorePartItem("billet_schrabidium_fuel");
    public static final DeferredItem<Item> BILLET_HES = registerLorePartItem("billet_hes");
    public static final DeferredItem<RedcoilCapacitorItem> REDCOIL_CAPACITOR = registerRedcoilCapacitor();
    public static final DeferredItem<Item> EUPHEMIUM_CAPACITOR = registerLoreControlItem("euphemium_capacitor", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> FACTORY_CORE_TITANIUM = registerLoreItem("factory_core_titanium", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> FACTORY_CORE_ADVANCED = registerLoreItem("factory_core_advanced", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> FUSION_CORE_INFINITE = ITEMS.register("fusion_core_infinite", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> BILLET_PO210BE = registerLorePartItem("billet_po210be");
    public static final DeferredItem<Item> BILLET_RA226BE = registerLorePartItem("billet_ra226be");
    public static final DeferredItem<Item> BILLET_PU238BE = registerLorePartItem("billet_pu238be");
    public static final DeferredItem<Item> BILLET_AUSTRALIUM = registerLorePartItem("billet_australium");
    public static final DeferredItem<Item> BILLET_AUSTRALIUM_LESSER = registerLorePartItem("billet_australium_lesser");
    public static final DeferredItem<Item> BILLET_AUSTRALIUM_GREATER = registerLorePartItem("billet_australium_greater");
    public static final DeferredItem<Item> BILLET_UNOBTAINIUM = registerLorePartItem("billet_unobtainium");
    public static final DeferredItem<Item> BILLET_YHARONITE = registerSimplePartItem("billet_yharonite");
    public static final DeferredItem<Item> BILLET_BALEFIRE_GOLD = registerLorePartItem("billet_balefire_gold");
    public static final DeferredItem<Item> BILLET_FLASHLEAD = registerLorePartItem("billet_flashlead");
    public static final DeferredItem<Item> BILLET_NUCLEAR_WASTE = registerLorePartItem("billet_nuclear_waste");
    public static final DeferredItem<Item> NUGGET_URANIUM = registerLorePartItem("nugget_uranium");
    public static final DeferredItem<Item> NUGGET_U233 = registerLorePartItem("nugget_u233");
    public static final DeferredItem<Item> NUGGET_U235 = registerLorePartItem("nugget_u235");
    public static final DeferredItem<Item> NUGGET_U238 = registerLorePartItem("nugget_u238");
    public static final DeferredItem<Item> NUGGET_PLUTONIUM = registerLorePartItem("nugget_plutonium");
    public static final DeferredItem<Item> NUGGET_PU238 = registerLorePartItem("nugget_pu238");
    public static final DeferredItem<Item> NUGGET_PU239 = registerLorePartItem("nugget_pu239");
    public static final DeferredItem<Item> NUGGET_PU240 = registerLorePartItem("nugget_pu240");
    public static final DeferredItem<Item> NUGGET_TH232 = registerLorePartItem("nugget_th232");
    public static final DeferredItem<Item> NUGGET_PU241 = registerLorePartItem("nugget_pu241");
    public static final DeferredItem<Item> NUGGET_PU_MIX = registerLorePartItem("nugget_pu_mix");
    public static final DeferredItem<Item> NUGGET_AM241 = registerLorePartItem("nugget_am241");
    public static final DeferredItem<Item> NUGGET_AM242 = registerLorePartItem("nugget_am242");
    public static final DeferredItem<Item> NUGGET_AM_MIX = registerLorePartItem("nugget_am_mix");
    public static final DeferredItem<Item> NUGGET_TECHNETIUM = registerLorePartItem("nugget_technetium");
    public static final DeferredItem<Item> NUGGET_NEPTUNIUM = registerLorePartItem("nugget_neptunium");
    public static final DeferredItem<Item> NUGGET_POLONIUM = registerLorePartItem("nugget_polonium");
    public static final DeferredItem<Item> NUGGET_THORIUM_FUEL = registerLorePartItem("nugget_thorium_fuel");
    public static final DeferredItem<Item> NUGGET_URANIUM_FUEL = registerLorePartItem("nugget_uranium_fuel");
    public static final DeferredItem<Item> NUGGET_MOX_FUEL = registerLorePartItem("nugget_mox_fuel");
    public static final DeferredItem<Item> NUGGET_PLUTONIUM_FUEL = registerLorePartItem("nugget_plutonium_fuel");
    public static final DeferredItem<Item> NUGGET_NEPTUNIUM_FUEL = registerLorePartItem("nugget_neptunium_fuel");
    public static final DeferredItem<Item> NUGGET_AMERICIUM_FUEL = registerLorePartItem("nugget_americium_fuel");
    public static final DeferredItem<Item> NUGGET_LES = registerLorePartItem("nugget_les");
    public static final DeferredItem<Item> NUGGET_SCHRABIDIUM_FUEL = registerLorePartItem("nugget_schrabidium_fuel");
    public static final DeferredItem<Item> NUGGET_HES = registerLorePartItem("nugget_hes");
    public static final DeferredItem<Item> NUGGET_LEAD = registerLorePartItem("nugget_lead");
    public static final DeferredItem<Item> NUGGET_BERYLLIUM = registerSimplePartItem("nugget_beryllium");
    public static final DeferredItem<Item> NUGGET_SILICON = registerSimplePartItem("nugget_silicon");
    public static final DeferredItem<Item> NUGGET_CADMIUM = registerSimplePartItem("nugget_cadmium");
    public static final DeferredItem<Item> NUGGET_BISMUTH = registerSimplePartItem("nugget_bismuth");
    public static final DeferredItem<Item> NUGGET_ARSENIC = registerLorePartItem("nugget_arsenic");
    public static final DeferredItem<Item> NUGGET_ZIRCONIUM = registerLorePartItem("nugget_zirconium");
    public static final DeferredItem<Item> NUGGET_TANTALIUM = registerLorePartItem("nugget_tantalium");
    public static final DeferredItem<Item> NUGGET_DESH = registerLorePartItem("nugget_desh");
    public static final DeferredItem<Item> NUGGET_OSMIRIDIUM = registerLorePartItem("nugget_osmiridium");
    public static final DeferredItem<Item> NUGGET_SCHRABIDIUM = registerLorePartItem("nugget_schrabidium");
    public static final DeferredItem<Item> NUGGET_SOLINIUM = registerLorePartItem("nugget_solinium");
    public static final DeferredItem<Item> NUGGET_EUPHEMIUM = registerLorePartItem("nugget_euphemium");
    public static final DeferredItem<Item> NUGGET_DINEUTRONIUM = registerLorePartItem("nugget_dineutronium");
    public static final DeferredItem<Item> NUGGET_NIOBIUM = registerSimplePartItem("nugget_niobium");
    public static final DeferredItem<Item> NUGGET_ACTINIUM = registerSimplePartItem("nugget_actinium");
    public static final DeferredItem<Item> NUGGET_AC227 = registerLorePartItem("nugget_ac227");
    public static final DeferredItem<Item> NUGGET_COBALT = registerLorePartItem("nugget_cobalt");
    public static final DeferredItem<Item> NUGGET_CO60 = registerLorePartItem("nugget_co60");
    public static final DeferredItem<Item> NUGGET_STRONTIUM = registerLorePartItem("nugget_strontium");
    public static final DeferredItem<Item> NUGGET_SR90 = registerLorePartItem("nugget_sr90");
    public static final DeferredItem<Item> NUGGET_PB209 = registerLorePartItem("nugget_pb209");
    public static final DeferredItem<Item> NUGGET_GH336 = registerLorePartItem("nugget_gh336");
    public static final DeferredItem<Item> NUGGET_AU198 = registerLorePartItem("nugget_au198");
    public static final DeferredItem<Item> NUGGET_RA226 = registerLorePartItem("nugget_ra226");
    public static final DeferredItem<Item> NUGGET_RADSPICE = registerLorePartItem("nugget_radspice");
    public static final DeferredItem<Item> NUGGET_REIIUM = registerLorePartItem("nugget_reiium");
    public static final DeferredItem<Item> NUGGET_WEIDANIUM = registerLorePartItem("nugget_weidanium");
    public static final DeferredItem<Item> NUGGET_AUSTRALIUM = registerLorePartItem("nugget_australium");
    public static final DeferredItem<Item> NUGGET_AUSTRALIUM_LESSER = registerLorePartItem("nugget_australium_lesser");
    public static final DeferredItem<Item> NUGGET_AUSTRALIUM_GREATER = registerLorePartItem("nugget_australium_greater");
    public static final DeferredItem<Item> NUGGET_VERTICIUM = registerLorePartItem("nugget_verticium");
    public static final DeferredItem<Item> NUGGET_UNOBTAINIUM = registerLorePartItem("nugget_unobtainium");
    public static final DeferredItem<Item> NUGGET_UNOBTAINIUM_LESSER = registerLorePartItem("nugget_unobtainium_lesser");
    public static final DeferredItem<Item> NUGGET_UNOBTAINIUM_GREATER = registerLorePartItem("nugget_unobtainium_greater");
    public static final DeferredItem<Item> NUGGET_DAFFERGON = registerLorePartItem("nugget_daffergon");
    public static final DeferredItem<Item> NUGGET_MERCURY = registerLorePartItem("nugget_mercury");
    public static final DeferredItem<Item> BOTTLE_MERCURY = registerLorePartItem("bottle_mercury");
    public static final DeferredItem<Item> POWDER_IRON = registerSimplePartItem("powder_iron");
    public static final DeferredItem<Item> POWDER_GOLD = registerSimplePartItem("powder_gold");
    public static final DeferredItem<Item> POWDER_DIAMOND = registerSimplePartItem("powder_diamond");
    public static final DeferredItem<Item> POWDER_EMERALD = registerSimplePartItem("powder_emerald");
    public static final DeferredItem<Item> POWDER_LAPIS = registerSimplePartItem("powder_lapis");
    public static final DeferredItem<Item> POWDER_TITANIUM = registerSimplePartItem("powder_titanium");
    public static final DeferredItem<Item> POWDER_TUNGSTEN = registerSimplePartItem("powder_tungsten");
    public static final DeferredItem<Item> POWDER_COPPER = registerSimplePartItem("powder_copper");
    public static final DeferredItem<Item> POWDER_BERYLLIUM = registerSimplePartItem("powder_beryllium");
    public static final DeferredItem<Item> POWDER_ALUMINIUM = registerSimplePartItem("powder_aluminium");
    public static final DeferredItem<Item> POWDER_LEAD = registerLorePartItem("powder_lead");
    public static final DeferredItem<Item> TRITIUM_DEUTERIUM_CAKE = registerLorePartItem("tritium_deuterium_cake");
    public static final DeferredItem<Item> POWDER_ADVANCED_ALLOY = registerSimplePartItem("powder_advanced_alloy");
    public static final DeferredItem<Item> POWDER_COMBINE_STEEL = registerSimplePartItem("powder_combine_steel");
    public static final DeferredItem<Item> POWDER_TCALLOY = registerLorePartItem("powder_tcalloy");
    public static final DeferredItem<Item> POWDER_CDALLOY = registerSimplePartItem("powder_cdalloy");
    public static final DeferredItem<Item> POWDER_MAGNETIZED_TUNGSTEN = registerLorePartItem("powder_magnetized_tungsten");
    public static final DeferredItem<Item> POWDER_CHLOROPHYTE = registerSimplePartItem("powder_chlorophyte");
    public static final DeferredItem<Item> POWDER_RED_COPPER = registerSimplePartItem("powder_red_copper");
    public static final DeferredItem<Item> POWDER_STEEL = registerSimplePartItem("powder_steel");
    public static final DeferredItem<Item> POWDER_LITHIUM = registerLorePartItem("powder_lithium");
    public static final DeferredItem<Item> REDSTONE_DEPLETED = registerSimplePartItem("redstone_depleted");
    public static final DeferredItem<Item> SULFUR = registerSimplePartItem("sulfur");
    public static final DeferredItem<Item> NITER = registerSimplePartItem("niter");
    public static final DeferredItem<Item> FLUORITE = registerSimplePartItem("fluorite");
    public static final DeferredItem<Item> POWDER_CALCIUM = registerSimplePartItem("powder_calcium");
    public static final DeferredItem<Item> POWDER_QUARTZ = registerSimplePartItem("powder_quartz");
    public static final DeferredItem<Item> POWDER_BORAX = registerSimplePartItem("powder_borax");
    public static final DeferredItem<Item> POWDER_DURA_STEEL = registerLorePartItem("powder_dura_steel");
    public static final DeferredItem<Item> POWDER_POLYMER = registerLorePartItem("powder_polymer");
    public static final DeferredItem<Item> POWDER_BAKELITE = registerLorePartItem("powder_bakelite");
    public static final DeferredItem<Item> POWDER_LANTHANIUM = registerLorePartItem("powder_lanthanium");
    public static final DeferredItem<Item> POWDER_ACTINIUM = registerLorePartItem("powder_actinium");
    public static final DeferredItem<Item> POWDER_BORON = registerLorePartItem("powder_boron");
    public static final DeferredItem<Item> POWDER_SEMTEX_MIX = registerSimplePartItem("powder_semtex_mix");
    public static final DeferredItem<Item> POWDER_DESH = registerSimplePartItem("powder_desh");
    public static final DeferredItem<Item> POWDER_ZIRCONIUM = registerSimplePartItem("powder_zirconium");
    public static final DeferredItem<Item> POWDER_ASBESTOS = registerLorePartItem("powder_asbestos");
    public static final DeferredItem<Item> POWDER_CADMIUM = registerSimplePartItem("powder_cadmium");
    public static final DeferredItem<Item> POWDER_BISMUTH = registerSimplePartItem("powder_bismuth");
    public static final DeferredItem<Item> POWDER_YELLOWCAKE = registerLorePartItem("powder_yellowcake");
    public static final DeferredItem<Item> POWDER_THORIUM = registerLorePartItem("powder_thorium");
    public static final DeferredItem<Item> POWDER_URANIUM = registerLorePartItem("powder_uranium");
    public static final DeferredItem<Item> POWDER_PLUTONIUM = registerLorePartItem("powder_plutonium");
    public static final DeferredItem<Item> POWDER_NEPTUNIUM = registerLorePartItem("powder_neptunium");
    public static final DeferredItem<Item> POWDER_POLONIUM = registerLorePartItem("powder_polonium");
    public static final DeferredItem<Item> POWDER_SCHRABIDIUM = registerLorePartItem("powder_schrabidium");
    public static final DeferredItem<Item> POWDER_SCHRABIDATE = registerLorePartItem("powder_schrabidate");
    public static final DeferredItem<Item> POWDER_EUPHEMIUM = registerLorePartItem("powder_euphemium");
    public static final DeferredItem<Item> POWDER_DINEUTRONIUM = registerLorePartItem("powder_dineutronium");
    public static final DeferredItem<Item> POWDER_IODINE = registerLorePartItem("powder_iodine");
    public static final DeferredItem<Item> POWDER_ASTATINE = registerLorePartItem("powder_astatine");
    public static final DeferredItem<Item> POWDER_NEODYMIUM = registerLorePartItem("powder_neodymium");
    public static final DeferredItem<Item> POWDER_CAESIUM = registerLorePartItem("powder_caesium");
    public static final DeferredItem<Item> POWDER_REIIUM = registerLorePartItem("powder_reiium");
    public static final DeferredItem<Item> POWDER_WEIDANIUM = registerLorePartItem("powder_weidanium");
    public static final DeferredItem<Item> POWDER_AUSTRALIUM = registerLorePartItem("powder_australium");
    public static final DeferredItem<Item> POWDER_VERTICIUM = registerLorePartItem("powder_verticium");
    public static final DeferredItem<Item> POWDER_UNOBTAINIUM = registerLorePartItem("powder_unobtainium");
    public static final DeferredItem<Item> POWDER_DAFFERGON = registerLorePartItem("powder_daffergon");
    public static final DeferredItem<Item> POWDER_STRONTIUM = registerLorePartItem("powder_strontium");
    public static final DeferredItem<Item> POWDER_COBALT = registerLorePartItem("powder_cobalt");
    public static final DeferredItem<Item> POWDER_BROMINE = registerLorePartItem("powder_bromine");
    public static final DeferredItem<Item> POWDER_NIOBIUM = registerLorePartItem("powder_niobium");
    public static final DeferredItem<Item> POWDER_TANTALIUM = registerLorePartItem("powder_tantalium");
    public static final DeferredItem<Item> POWDER_TENNESSINE = registerLorePartItem("powder_tennessine");
    public static final DeferredItem<Item> POWDER_CERIUM = registerLorePartItem("powder_cerium");
    public static final DeferredItem<Item> POWDER_ICE = registerLorePartItem("powder_ice");
    public static final DeferredItem<Item> POWDER_DESH_MIX = registerSimplePartItem("powder_desh_mix");
    public static final DeferredItem<Item> POWDER_DESH_READY = registerSimplePartItem("powder_desh_ready");
    public static final DeferredItem<Item> POWDER_NITAN_MIX = registerLorePartItem("powder_nitan_mix");
    public static final DeferredItem<Item> POWDER_SPARK_MIX = registerLorePartItem("powder_spark_mix");
    public static final DeferredItem<Item> POWDER_METEORITE = registerSimplePartItem("powder_meteorite");
    public static final DeferredItem<Item> POWDER_FLUX = registerSimplePartItem("powder_flux");
    public static final DeferredItem<Item> POWDER_MAGIC = registerLorePartItem("powder_magic");
    public static final DeferredItem<Item> POWDER_CLOUD = registerLorePartItem("powder_cloud");
    public static final DeferredItem<Item> POWDER_BALEFIRE = registerLorePartItem("powder_balefire");
    public static final DeferredItem<Item> POWDER_COLTAN_ORE = registerLorePartItem("powder_coltan_ore");
    public static final DeferredItem<Item> POWDER_COLTAN = registerSimplePartItem("powder_coltan");
    public static final DeferredItem<Item> POWDER_POISON = registerLorePartItem("powder_poison");
    public static final DeferredItem<Item> POWDER_THERMITE = registerLorePartItem("powder_thermite");
    public static final DeferredItem<Item> POWDER_POWER = registerLorePartItem("powder_power");
    public static final DeferredItem<Item> POWDER_TEKTITE = registerLorePartItem("powder_tektite");
    public static final DeferredItem<Item> POWDER_PALEOGENITE = registerLorePartItem("powder_paleogenite");
    public static final DeferredItem<Item> POWDER_IMPURE_OSMIRIDIUM = registerLorePartItem("powder_impure_osmiridium");
    public static final DeferredItem<Item> POWDER_OSMIRIDIUM = registerLorePartItem("powder_osmiridium");
    public static final DeferredItem<Item> POWDER_CO60 = registerLorePartItem("powder_co60");
    public static final DeferredItem<Item> POWDER_SR90 = registerLorePartItem("powder_sr90");
    public static final DeferredItem<Item> POWDER_AT209 = registerLorePartItem("powder_at209");
    public static final DeferredItem<Item> POWDER_PB209 = registerLorePartItem("powder_pb209");
    public static final DeferredItem<Item> POWDER_I131 = registerLorePartItem("powder_i131");
    public static final DeferredItem<Item> POWDER_CS137 = registerLorePartItem("powder_cs137");
    public static final DeferredItem<Item> POWDER_XE135 = registerLorePartItem("powder_xe135");
    public static final DeferredItem<Item> POWDER_AU198 = registerLorePartItem("powder_au198");
    public static final DeferredItem<Item> POWDER_RA226 = registerLorePartItem("powder_ra226");
    public static final DeferredItem<Item> POWDER_AC227 = registerLorePartItem("powder_ac227");
    public static final DeferredItem<Item> POWDER_RADSPICE = registerLorePartItem("powder_radspice");
    public static final DeferredItem<Item> POWDER_IRON_TINY = registerSimplePartItem("powder_iron_tiny");
    public static final DeferredItem<Item> POWDER_STEEL_TINY = registerSimplePartItem("powder_steel_tiny");
    public static final DeferredItem<Item> POWDER_LITHIUM_TINY = registerLorePartItem("powder_lithium_tiny");
    public static final DeferredItem<Item> POWDER_LANTHANIUM_TINY = registerSimplePartItem("powder_lanthanium_tiny");
    public static final DeferredItem<Item> POWDER_ACTINIUM_TINY = registerSimplePartItem("powder_actinium_tiny");
    public static final DeferredItem<Item> POWDER_BORON_TINY = registerSimplePartItem("powder_boron_tiny");
    public static final DeferredItem<Item> POWDER_IODINE_TINY = registerLorePartItem("powder_iodine_tiny");
    public static final DeferredItem<Item> POWDER_NEODYMIUM_TINY = registerLorePartItem("powder_neodymium_tiny");
    public static final DeferredItem<Item> POWDER_COBALT_TINY = registerLorePartItem("powder_cobalt_tiny");
    public static final DeferredItem<Item> POWDER_NIOBIUM_TINY = registerLorePartItem("powder_niobium_tiny");
    public static final DeferredItem<Item> POWDER_CERIUM_TINY = registerLorePartItem("powder_cerium_tiny");
    public static final DeferredItem<Item> POWDER_METEORITE_TINY = registerSimplePartItem("powder_meteorite_tiny");
    public static final DeferredItem<Item> POWDER_PALEOGENITE_TINY = registerLorePartItem("powder_paleogenite_tiny");
    public static final DeferredItem<Item> POWDER_CO60_TINY = registerLorePartItem("powder_co60_tiny");
    public static final DeferredItem<Item> POWDER_SR90_TINY = registerLorePartItem("powder_sr90_tiny");
    public static final DeferredItem<Item> POWDER_AT209_TINY = registerLorePartItem("powder_at209_tiny");
    public static final DeferredItem<Item> POWDER_PB209_TINY = registerLorePartItem("powder_pb209_tiny");
    public static final DeferredItem<Item> POWDER_I131_TINY = registerLorePartItem("powder_i131_tiny");
    public static final DeferredItem<Item> POWDER_CS137_TINY = registerLorePartItem("powder_cs137_tiny");
    public static final DeferredItem<Item> POWDER_XE135_TINY = registerLorePartItem("powder_xe135_tiny");
    public static final DeferredItem<Item> POWDER_AU198_TINY = registerLorePartItem("powder_au198_tiny");
    public static final DeferredItem<Item> POWDER_AC227_TINY = registerLorePartItem("powder_ac227_tiny");
    public static final DeferredItem<Item> POWDER_RADSPICE_TINY = registerLorePartItem("powder_radspice_tiny");
    public static final DeferredItem<Item> LITHIUM = registerLorePartItem("lithium");
    public static final DeferredItem<Item> TRINITITE = registerLorePartItem("trinitite");
    public static final DeferredItem<Item> NUCLEAR_WASTE = registerLorePartItem("nuclear_waste");
    public static final DeferredItem<Item> NUCLEAR_WASTE_TINY = registerLorePartItem("nuclear_waste_tiny");

    static {
        // What was in the rod decides what comes out of the waste.
        registerWaste("nuclear_waste_long", "thorium", "uranium233", "uranium235", "neptunium", "schrabidium");
        registerWaste(
            "nuclear_waste_short",
            "uranium233", "uranium235", "neptunium", "plutonium239", "plutonium240", "plutonium241", "americium242", "schrabidium"
        );
    }

    public static final DeferredItem<Item> NUCLEAR_WASTE_VITRIFIED = registerLorePartItem("nuclear_waste_vitrified");
    public static final DeferredItem<Item> NUCLEAR_WASTE_VITRIFIED_TINY = registerLorePartItem("nuclear_waste_vitrified_tiny");
    public static final DeferredItem<Item> WASTE_URANIUM = registerLorePartItem("waste_uranium");
    public static final DeferredItem<Item> WASTE_THORIUM = registerLorePartItem("waste_thorium");
    public static final DeferredItem<Item> WASTE_PLUTONIUM = registerLorePartItem("waste_plutonium");
    public static final DeferredItem<Item> WASTE_MOX = registerLorePartItem("waste_mox");
    public static final DeferredItem<Item> WASTE_SCHRABIDIUM = registerLorePartItem("waste_schrabidium");
    public static final DeferredItem<Item> WASTE_URANIUM_HOT = registerLorePartItem("waste_uranium_hot");
    public static final DeferredItem<Item> WASTE_THORIUM_HOT = registerLorePartItem("waste_thorium_hot");
    public static final DeferredItem<Item> WASTE_PLUTONIUM_HOT = registerLorePartItem("waste_plutonium_hot");
    public static final DeferredItem<Item> WASTE_MOX_HOT = registerLorePartItem("waste_mox_hot");
    public static final DeferredItem<Item> WASTE_SCHRABIDIUM_HOT = registerLorePartItem("waste_schrabidium_hot");
    public static final DeferredItem<Item> SCRAP = registerSimplePartItem("scrap");
    public static final DeferredItem<Item> SCRAP_OIL = registerSimplePartItem("scrap_oil");
    public static final DeferredItem<Item> DUST = registerSimplePartItem("dust");
    public static final DeferredItem<Item> FALLOUT = registerLorePartItem("falloutitem");
    public static final DeferredItem<Item> ASBESTOS_CLOTH = registerSimplePartItem("asbestos_cloth");
    public static final DeferredItem<Item> RAG_DAMP = registerSimplePartItem("rag_damp");
    public static final DeferredItem<Item> CORDITE = registerLorePartItem("cordite");
    public static final DeferredItem<Item> BALLISTITE = registerLorePartItem("ballistite");
    public static final DeferredItem<Item> BALL_DYNAMITE = registerLorePartItem("ball_dynamite");
    public static final DeferredItem<Item> BALL_TNT = registerLorePartItem("ball_tnt");
    public static final DeferredItem<Item> BALL_TATB = registerSimplePartItem("ball_tatb");
    public static final DeferredItem<Item> BALL_FIRECLAY = registerSimplePartItem("ball_fireclay");
    public static final DeferredItem<Item> FLYWHEEL_BERYLLIUM = registerSimplePartItem("flywheel_beryllium");
    public static final DeferredItem<Item> COMPONENT_LIMITER = registerSimplePartItem("component_limiter");
    public static final DeferredItem<Item> COMPONENT_EMITTER = registerSimplePartItem("component_emitter");
    public static final DeferredItem<Item> PISTON_PNEUMATIC = registerSimplePartItem("piston_pneumatic");
    public static final DeferredItem<Item> PISTON_HYDRAULIC = registerSimplePartItem("piston_hydraulic");
    public static final DeferredItem<Item> PISTON_ELECTRO = registerSimplePartItem("piston_electro");
    public static final DeferredItem<Item> MOTOR_DESH = registerSimplePartItem("motor_desh");
    public static final DeferredItem<Item> ROTOR_STEEL = registerSimplePartItem("rotor_steel");
    public static final DeferredItem<Item> BLADE_TITANIUM = registerSimplePartItem("blade_titanium");
    public static final DeferredItem<Item> TURBINE_TITANIUM = registerSimplePartItem("turbine_titanium");
    public static final DeferredItem<Item> BLADE_TUNGSTEN = registerSimplePartItem("blade_tungsten");
    public static final DeferredItem<Item> TURBINE_TUNGSTEN = registerSimplePartItem("turbine_tungsten");
    public static final DeferredItem<Item> DRILL_TITANIUM = registerSimplePartItem("drill_titanium");
    public static final DeferredItem<Item> CATALYST_CLAY = registerSimplePartItem("catalyst_clay");
    public static final DeferredItem<Item> FILTER_COAL = registerSimplePartItem("filter_coal");
    public static final DeferredItem<Item> NEUTRON_REFLECTOR = registerSimplePartItem("neutron_reflector");
    public static final DeferredItem<Item> RTG_UNIT = registerSimplePartItem("rtg_unit");
    public static final DeferredItem<Item> THERMO_UNIT_EMPTY = registerSimplePartItem("thermo_unit_empty");
    public static final DeferredItem<Item> CENTRIFUGE_ELEMENT = registerSimplePartItem("centrifuge_element");
    public static final DeferredItem<Item> REACTOR_CORE = registerSimplePartItem("reactor_core");
    public static final DeferredItem<Item> LOW_DENSITY_ELEMENT = registerSimplePartItem("low_density_element");
    public static final DeferredItem<Item> HEAVY_DUTY_ELEMENT = registerSimplePartItem("heavy_duty_element");
    public static final DeferredItem<Item> HULL_BIG_ALUMINIUM = registerSimplePartItem("hull_big_aluminium");
    public static final DeferredItem<Item> HULL_BIG_TITANIUM = registerSimplePartItem("hull_big_titanium");
    public static final DeferredItem<Item> FINS_FLAT = registerSimplePartItem("fins_flat");
    public static final DeferredItem<Item> FINS_SMALL_STEEL = registerSimplePartItem("fins_small_steel");
    public static final DeferredItem<Item> FINS_BIG_STEEL = registerSimplePartItem("fins_big_steel");
    public static final DeferredItem<Item> FINS_TRI_STEEL = registerSimplePartItem("fins_tri_steel");
    public static final DeferredItem<Item> FINS_QUAD_TITANIUM = registerSimplePartItem("fins_quad_titanium");
    public static final DeferredItem<Item> SPHERE_STEEL = registerSimplePartItem("sphere_steel");
    public static final DeferredItem<Item> PEDESTAL_STEEL = registerSimplePartItem("pedestal_steel");
    public static final DeferredItem<Item> DYSFUNCTIONAL_REACTOR = registerSimplePartItem("dysfunctional_reactor");
    public static final DeferredItem<Item> GENERATOR_STEEL = registerSimplePartItem("generator_steel");
    public static final DeferredItem<Item> SAT_HEAD_MAPPER = registerSimplePartItem("sat_head_mapper");
    public static final DeferredItem<Item> SAT_HEAD_SCANNER = registerSimplePartItem("sat_head_scanner");
    public static final DeferredItem<Item> SAT_HEAD_RADAR = registerSimplePartItem("sat_head_radar");
    public static final DeferredItem<Item> SAT_HEAD_LASER = registerSimplePartItem("sat_head_laser");
    public static final DeferredItem<Item> SAT_HEAD_RESONATOR = registerSimplePartItem("sat_head_resonator");
    public static final DeferredItem<Item> SEG_10 = registerSimplePartItem("seg_10");
    public static final DeferredItem<Item> SEG_15 = registerSimplePartItem("seg_15");
    public static final DeferredItem<Item> SEG_20 = registerSimplePartItem("seg_20");
    public static final DeferredItem<Item> CAP_ALUMINIUM = registerSimplePartItem("cap_aluminium");
    public static final DeferredItem<Item> FUEL_TANK_SMALL = registerSimplePartItem("fuel_tank_small");
    public static final DeferredItem<Item> FUEL_TANK_MEDIUM = registerSimplePartItem("fuel_tank_medium");
    public static final DeferredItem<Item> FUEL_TANK_LARGE = registerSimplePartItem("fuel_tank_large");
    public static final DeferredItem<Item> TANK_STEEL = registerSimplePartItem("tank_steel");
    public static final DeferredItem<Item> COMBINE_SCRAP = registerSimplePartItem("combine_scrap");
    public static final DeferredItem<Item> ROD_EMPTY = registerSimpleControlItem("rod_empty");
    public static final DeferredItem<Item> ROD_DUAL_EMPTY = registerSimpleControlItem("rod_dual_empty");
    public static final DeferredItem<Item> ROD_QUAD_EMPTY = registerSimpleControlItem("rod_quad_empty");
    public static final DeferredItem<Item> ROD_TH232 = registerRemainderLoreControlItem("rod_th232", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_TH232 = registerRemainderLoreControlItem("rod_dual_th232", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_TH232 = registerRemainderLoreControlItem("rod_quad_th232", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_URANIUM = registerRemainderLoreControlItem("rod_uranium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_URANIUM = registerRemainderLoreControlItem("rod_dual_uranium", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_URANIUM = registerRemainderLoreControlItem("rod_quad_uranium", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_U233 = registerRemainderLoreControlItem("rod_u233", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_U233 = registerRemainderLoreControlItem("rod_dual_u233", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_U233 = registerRemainderLoreControlItem("rod_quad_u233", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_U235 = registerRemainderLoreControlItem("rod_u235", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_U235 = registerRemainderLoreControlItem("rod_dual_u235", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_U235 = registerRemainderLoreControlItem("rod_quad_u235", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_U238 = registerRemainderLoreControlItem("rod_u238", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_U238 = registerRemainderLoreControlItem("rod_dual_u238", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_U238 = registerRemainderLoreControlItem("rod_quad_u238", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_PLUTONIUM = registerRemainderLoreControlItem("rod_plutonium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_PLUTONIUM = registerRemainderLoreControlItem("rod_dual_plutonium", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_PLUTONIUM = registerRemainderLoreControlItem("rod_quad_plutonium", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_PU238 = registerRemainderLoreControlItem("rod_pu238", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_PU238 = registerRemainderLoreControlItem("rod_dual_pu238", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_PU238 = registerRemainderLoreControlItem("rod_quad_pu238", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_PU239 = registerRemainderLoreControlItem("rod_pu239", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_PU239 = registerRemainderLoreControlItem("rod_dual_pu239", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_PU239 = registerRemainderLoreControlItem("rod_quad_pu239", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_PU240 = registerRemainderLoreControlItem("rod_pu240", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_PU240 = registerRemainderLoreControlItem("rod_dual_pu240", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_PU240 = registerRemainderLoreControlItem("rod_quad_pu240", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_RGP = registerRemainderLoreControlItem("rod_rgp", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_RGP = registerRemainderLoreControlItem("rod_dual_rgp", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_RGP = registerRemainderLoreControlItem("rod_quad_rgp", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_NEPTUNIUM = registerRemainderLoreControlItem("rod_neptunium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_NEPTUNIUM = registerRemainderLoreControlItem("rod_dual_neptunium", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_NEPTUNIUM = registerRemainderLoreControlItem("rod_quad_neptunium", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_POLONIUM = registerRemainderLoreControlItem("rod_polonium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_POLONIUM = registerRemainderLoreControlItem("rod_dual_polonium", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_POLONIUM = registerRemainderLoreControlItem("rod_quad_polonium", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_LEAD = registerRemainderControlItem("rod_lead", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_LEAD = registerRemainderControlItem("rod_dual_lead", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> GADGET_WIREING = registerBombPart("gadget_wireing", 1, HbmBlocks.NUKE_GADGET);
    public static final DeferredItem<Item> GADGET_CORE = registerBombPart("gadget_core", 1, HbmBlocks.NUKE_GADGET);
    public static final DeferredItem<Item> GADGET_EXPLOSIVE8 = registerBombPart("gadget_explosive8", 1, HbmBlocks.NUKE_GADGET, HbmBlocks.NUKE_MAN);
    public static final DeferredItem<Item> BOY_SHIELDING = registerBombPart("boy_shielding", 1, HbmBlocks.NUKE_BOY);
    public static final DeferredItem<Item> BOY_TARGET = registerBombPart("boy_target", 1, HbmBlocks.NUKE_BOY);
    public static final DeferredItem<Item> BOY_BULLET = registerBombPart("boy_bullet", 1, HbmBlocks.NUKE_BOY);
    public static final DeferredItem<Item> BOY_PROPELLANT = registerBombPart("boy_propellant", 1, HbmBlocks.NUKE_BOY);
    public static final DeferredItem<Item> BOY_IGNITER = registerBombPart("boy_igniter", 1, HbmBlocks.NUKE_BOY);
    public static final DeferredItem<Item> MAN_IGNITER = registerBombPart("man_igniter", 1, HbmBlocks.NUKE_MAN);
    public static final DeferredItem<Item> MAN_CORE = registerBombPart("man_core", 1, HbmBlocks.NUKE_MAN, HbmBlocks.NUKE_MIKE, HbmBlocks.NUKE_TSAR);
    public static final DeferredItem<Item> MAN_EXPLOSIVE8 = registerBombPart("man_explosive8", 1, HbmBlocks.NUKE_MIKE, HbmBlocks.NUKE_TSAR);
    public static final DeferredItem<Item> MIKE_CORE = registerBombPart("mike_core", 1, HbmBlocks.NUKE_MIKE, HbmBlocks.NUKE_TSAR);
    public static final DeferredItem<Item> MIKE_COOLING_UNIT = registerBombPart("mike_cooling_unit", 1, HbmBlocks.NUKE_MIKE);
    public static final DeferredItem<Item> FLEIJA_IGNITER = registerBombPart("fleija_igniter", 1, HbmBlocks.NUKE_FLEIJA);
    public static final DeferredItem<Item> FLEIJA_PROPELLANT = registerBombPart("fleija_propellant", 1, HbmBlocks.NUKE_FLEIJA);
    public static final DeferredItem<Item> FLEIJA_CORE = registerBombPart("fleija_core", 1, HbmBlocks.NUKE_FLEIJA);
    public static final DeferredItem<Item> SOLINIUM_IGNITER = registerBombPart("solinium_igniter", 1, HbmBlocks.NUKE_SOLINIUM);
    public static final DeferredItem<Item> SOLINIUM_PROPELLANT = registerBombPart("solinium_propellant", 1, HbmBlocks.NUKE_SOLINIUM);
    public static final DeferredItem<Item> SOLINIUM_CORE = registerBombPart("solinium_core", 1, HbmBlocks.NUKE_SOLINIUM);
    public static final DeferredItem<Item> N2_CHARGE = registerBombPart("n2_charge", 12, HbmBlocks.NUKE_N2);
    public static final DeferredItem<Item> MIKE_DEUT = registerNukeItem(
        "mike_deut",
        () -> new BombPartItem(new Item.Properties().stacksTo(1).craftRemainder(TANK_STEEL.get()), HbmBlocks.NUKE_MIKE, HbmBlocks.NUKE_TSAR)
    );
    public static final DeferredItem<Item> DETONATOR = registerNukeItem("detonator", () -> new DetonatorItem(new Item.Properties().stacksTo(1), false));
    public static final DeferredItem<Item> DETONATOR_MULTI = registerNukeItem("detonator_multi", () -> new DetonatorItem(new Item.Properties().stacksTo(1), true));
    public static final DeferredItem<Item> DETONATOR_LASER = registerNukeItem("detonator_laser", () -> new LaserDetonatorItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> DOSIMETER = registerMeter("dosimeter", properties -> new RadiationMeterItem(properties, false));
    public static final DeferredItem<Item> GEIGER_COUNTER = registerMeter("geiger_counter", properties -> new RadiationMeterItem(properties, true));
    public static final DeferredItem<Item> DIGAMMA_DIAGNOSTIC = registerMeter("digamma_diagnostic", DigammaDiagnosticItem::new);
    public static final DeferredItem<Item> SURVEY_SCANNER = registerMeter("survey_scanner", SurveyScannerItem::new);
    public static final DeferredItem<BlockItem> TAINT = ITEMS.registerSimpleBlockItem("taint", HbmBlocks.TAINT);
    public static final DeferredItem<BlockItem> VOLCANO_CORE = ITEMS.registerSimpleBlockItem("volcano_core", HbmBlocks.VOLCANO_CORE);
    public static final DeferredItem<BlockItem> NUKE_GADGET = ITEMS.registerSimpleBlockItem("nuke_gadget", HbmBlocks.NUKE_GADGET);
    public static final DeferredItem<BlockItem> NUKE_BOY = ITEMS.registerSimpleBlockItem("nuke_boy", HbmBlocks.NUKE_BOY);
    public static final DeferredItem<BlockItem> NUKE_MAN = ITEMS.registerSimpleBlockItem("nuke_man", HbmBlocks.NUKE_MAN);
    public static final DeferredItem<BlockItem> NUKE_MIKE = ITEMS.registerSimpleBlockItem("nuke_mike", HbmBlocks.NUKE_MIKE);
    public static final DeferredItem<BlockItem> NUKE_TSAR = ITEMS.registerSimpleBlockItem("nuke_tsar", HbmBlocks.NUKE_TSAR);
    public static final DeferredItem<BlockItem> NUKE_FLEIJA = ITEMS.registerSimpleBlockItem("nuke_fleija", HbmBlocks.NUKE_FLEIJA);
    public static final DeferredItem<BlockItem> NUKE_PROTOTYPE = ITEMS.registerSimpleBlockItem("nuke_prototype", HbmBlocks.NUKE_PROTOTYPE);
    public static final DeferredItem<BlockItem> NUKE_SOLINIUM = ITEMS.registerSimpleBlockItem("nuke_solinium", HbmBlocks.NUKE_SOLINIUM);
    public static final DeferredItem<BlockItem> NUKE_N2 = ITEMS.registerSimpleBlockItem("nuke_n2", HbmBlocks.NUKE_N2);
    public static final DeferredItem<BlockItem> DET_CORD = ITEMS.registerSimpleBlockItem("det_cord", HbmBlocks.DET_CORD);
    public static final DeferredItem<BlockItem> DET_CHARGE = ITEMS.registerSimpleBlockItem("det_charge", HbmBlocks.DET_CHARGE);
    public static final DeferredItem<BlockItem> DET_N2 = ITEMS.registerSimpleBlockItem("det_n2", HbmBlocks.DET_N2);
    public static final DeferredItem<BlockItem> DET_NUKE = ITEMS.registerSimpleBlockItem("det_nuke", HbmBlocks.DET_NUKE);
    public static final DeferredItem<BlockItem> GEIGER = ITEMS.registerSimpleBlockItem("geiger", HbmBlocks.GEIGER);
    public static final DeferredItem<BlockItem> WASTE_EARTH = ITEMS.registerSimpleBlockItem("waste_earth", HbmBlocks.WASTE_EARTH);
    public static final DeferredItem<BlockItem> WASTE_DIRT = ITEMS.registerSimpleBlockItem("waste_dirt", HbmBlocks.WASTE_DIRT);
    public static final DeferredItem<BlockItem> WASTE_MYCELIUM = ITEMS.registerSimpleBlockItem("waste_mycelium", HbmBlocks.WASTE_MYCELIUM);
    public static final DeferredItem<BlockItem> WASTE_GRAVEL = ITEMS.registerSimpleBlockItem("waste_gravel", HbmBlocks.WASTE_GRAVEL);
    public static final DeferredItem<BlockItem> WASTE_SAND = ITEMS.registerSimpleBlockItem("waste_sand", HbmBlocks.WASTE_SAND);
    public static final DeferredItem<BlockItem> WASTE_SAND_RED = ITEMS.registerSimpleBlockItem("waste_sand_red", HbmBlocks.WASTE_SAND_RED);
    public static final DeferredItem<BlockItem> WASTE_TRINITITE = ITEMS.registerSimpleBlockItem("waste_trinitite", HbmBlocks.WASTE_TRINITITE);
    public static final DeferredItem<BlockItem> WASTE_TRINITITE_RED = ITEMS.registerSimpleBlockItem("waste_trinitite_red", HbmBlocks.WASTE_TRINITITE_RED);
    public static final DeferredItem<BlockItem> WASTE_SANDSTONE = ITEMS.registerSimpleBlockItem("waste_sandstone", HbmBlocks.WASTE_SANDSTONE);
    public static final DeferredItem<BlockItem> WASTE_SANDSTONE_RED = ITEMS.registerSimpleBlockItem("waste_sandstone_red", HbmBlocks.WASTE_SANDSTONE_RED);
    public static final DeferredItem<BlockItem> WASTE_TERRACOTTA = ITEMS.registerSimpleBlockItem("waste_terracotta", HbmBlocks.WASTE_TERRACOTTA);
    public static final DeferredItem<BlockItem> WASTE_SNOW_BLOCK = ITEMS.registerSimpleBlockItem("waste_snow_block", HbmBlocks.WASTE_SNOW_BLOCK);
    public static final DeferredItem<BlockItem> WASTE_ICE = ITEMS.registerSimpleBlockItem("waste_ice", HbmBlocks.WASTE_ICE);
    public static final DeferredItem<BlockItem> WASTE_LOG = ITEMS.registerSimpleBlockItem("waste_log", HbmBlocks.WASTE_LOG);
    public static final DeferredItem<BlockItem> WASTE_LEAVES = ITEMS.registerSimpleBlockItem("waste_leaves", HbmBlocks.WASTE_LEAVES);
    public static final DeferredItem<BlockItem> WASTE_GRASS_TALL = ITEMS.registerSimpleBlockItem("waste_grass_tall", HbmBlocks.WASTE_GRASS_TALL);
    public static final DeferredItem<BlockItem> FALLOUT_LAYER = ITEMS.registerSimpleBlockItem("fallout", HbmBlocks.FALLOUT);
    public static final DeferredItem<BlockItem> WASTE_SNOW = ITEMS.registerSimpleBlockItem("waste_snow", HbmBlocks.WASTE_SNOW);
    public static final DeferredItem<BlockItem> FROZEN_GRASS = ITEMS.registerSimpleBlockItem("frozen_grass", HbmBlocks.FROZEN_GRASS);
    public static final DeferredItem<BlockItem> FROZEN_LOG = ITEMS.registerSimpleBlockItem("frozen_log", HbmBlocks.FROZEN_LOG);
    public static final DeferredItem<BlockItem> MUSH = ITEMS.registerSimpleBlockItem("mush", HbmBlocks.MUSH);
    public static final DeferredItem<BlockItem> MUSH_BLOCK = ITEMS.registerSimpleBlockItem("mush_block", HbmBlocks.MUSH_BLOCK);
    public static final DeferredItem<BlockItem> MUSH_BLOCK_STEM = ITEMS.registerSimpleBlockItem("mush_block_stem", HbmBlocks.MUSH_BLOCK_STEM);
    public static final DeferredItem<BlockItem> SELLAFIELD_SLAKED = ITEMS.registerSimpleBlockItem("sellafield_slaked", HbmBlocks.SELLAFIELD_SLAKED);
    public static final DeferredItem<BlockItem> SELLAFIELD_0 = ITEMS.registerSimpleBlockItem("sellafield_0", HbmBlocks.SELLAFIELD_0);
    public static final DeferredItem<BlockItem> SELLAFIELD_1 = ITEMS.registerSimpleBlockItem("sellafield_1", HbmBlocks.SELLAFIELD_1);
    public static final DeferredItem<BlockItem> SELLAFIELD_2 = ITEMS.registerSimpleBlockItem("sellafield_2", HbmBlocks.SELLAFIELD_2);
    public static final DeferredItem<BlockItem> SELLAFIELD_3 = ITEMS.registerSimpleBlockItem("sellafield_3", HbmBlocks.SELLAFIELD_3);
    public static final DeferredItem<BlockItem> SELLAFIELD_4 = ITEMS.registerSimpleBlockItem("sellafield_4", HbmBlocks.SELLAFIELD_4);
    public static final DeferredItem<BlockItem> SELLAFIELD_CORE = ITEMS.registerSimpleBlockItem("sellafield_core", HbmBlocks.SELLAFIELD_CORE);
    public static final DeferredItem<Item> ROD_QUAD_LEAD = registerRemainderControlItem("rod_quad_lead", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_SCHRABIDIUM = registerRemainderLoreControlItem("rod_schrabidium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_SCHRABIDIUM = registerRemainderLoreControlItem("rod_dual_schrabidium", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_SCHRABIDIUM = registerRemainderLoreControlItem("rod_quad_schrabidium", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_SOLINIUM = registerRemainderLoreControlItem("rod_solinium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_SOLINIUM = registerRemainderLoreControlItem("rod_dual_solinium", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_SOLINIUM = registerRemainderLoreControlItem("rod_quad_solinium", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_BALEFIRE = registerRemainderLoreControlItem("rod_balefire", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_BALEFIRE = registerRemainderLoreControlItem("rod_dual_balefire", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_BALEFIRE = registerRemainderLoreControlItem("rod_quad_balefire", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_BALEFIRE_BLAZING = registerRemainderLoreControlItem("rod_balefire_blazing", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_BALEFIRE_BLAZING = registerRemainderLoreControlItem("rod_dual_balefire_blazing", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_BALEFIRE_BLAZING = registerRemainderLoreControlItem("rod_quad_balefire_blazing", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_THORIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_thorium_fuel_depleted", ROD_EMPTY);
    public static final DeferredItem<Item> ROD_DUAL_THORIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_dual_thorium_fuel_depleted", ROD_DUAL_EMPTY);
    public static final DeferredItem<Item> ROD_QUAD_THORIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_quad_thorium_fuel_depleted", ROD_QUAD_EMPTY);
    public static final DeferredItem<Item> ROD_URANIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_uranium_fuel_depleted", ROD_EMPTY);
    public static final DeferredItem<Item> ROD_DUAL_URANIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_dual_uranium_fuel_depleted", ROD_DUAL_EMPTY);
    public static final DeferredItem<Item> ROD_QUAD_URANIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_quad_uranium_fuel_depleted", ROD_QUAD_EMPTY);
    public static final DeferredItem<Item> ROD_PLUTONIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_plutonium_fuel_depleted", ROD_EMPTY);
    public static final DeferredItem<Item> ROD_DUAL_PLUTONIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_dual_plutonium_fuel_depleted", ROD_DUAL_EMPTY);
    public static final DeferredItem<Item> ROD_QUAD_PLUTONIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_quad_plutonium_fuel_depleted", ROD_QUAD_EMPTY);
    public static final DeferredItem<Item> ROD_MOX_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_mox_fuel_depleted", ROD_EMPTY);
    public static final DeferredItem<Item> ROD_DUAL_MOX_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_dual_mox_fuel_depleted", ROD_DUAL_EMPTY);
    public static final DeferredItem<Item> ROD_QUAD_MOX_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_quad_mox_fuel_depleted", ROD_QUAD_EMPTY);
    public static final DeferredItem<Item> ROD_SCHRABIDIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_schrabidium_fuel_depleted", ROD_EMPTY);
    public static final DeferredItem<Item> ROD_DUAL_SCHRABIDIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_dual_schrabidium_fuel_depleted", ROD_DUAL_EMPTY);
    public static final DeferredItem<Item> ROD_QUAD_SCHRABIDIUM_FUEL_DEPLETED = registerRemainderLoreControlItem("rod_quad_schrabidium_fuel_depleted", ROD_QUAD_EMPTY);
    public static final DeferredItem<Item> ROD_WASTE = registerRemainderLoreControlItem("rod_waste", ROD_EMPTY);
    public static final DeferredItem<Item> ROD_DUAL_WASTE = registerRemainderLoreControlItem("rod_dual_waste", ROD_DUAL_EMPTY);
    public static final DeferredItem<Item> ROD_QUAD_WASTE = registerRemainderLoreControlItem("rod_quad_waste", ROD_QUAD_EMPTY);
    public static final DeferredItem<Item> ROD_WATER = registerRemainderLoreControlItem("rod_water", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_WATER = registerRemainderLoreControlItem("rod_dual_water", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_WATER = registerRemainderLoreControlItem("rod_quad_water", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_COOLANT = registerRemainderLoreControlItem("rod_coolant", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_COOLANT = registerRemainderLoreControlItem("rod_dual_coolant", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_COOLANT = registerRemainderLoreControlItem("rod_quad_coolant", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_LITHIUM = registerRemainderLoreControlItem("rod_lithium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_LITHIUM = registerRemainderLoreControlItem("rod_dual_lithium", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_LITHIUM = registerRemainderLoreControlItem("rod_quad_lithium", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_TRITIUM = registerRemainderLoreControlItem("rod_tritium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_TRITIUM = registerRemainderLoreControlItem("rod_dual_tritium", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_TRITIUM = registerRemainderLoreControlItem("rod_quad_tritium", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_AC227 = registerRemainderLoreControlItem("rod_ac227", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_AC227 = registerRemainderLoreControlItem("rod_dual_ac227", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_AC227 = registerRemainderLoreControlItem("rod_quad_ac227", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_COBALT = registerRemainderControlItem("rod_cobalt", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_COBALT = registerRemainderControlItem("rod_dual_cobalt", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_COBALT = registerRemainderControlItem("rod_quad_cobalt", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_CO60 = registerRemainderLoreControlItem("rod_co60", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_CO60 = registerRemainderLoreControlItem("rod_dual_co60", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_CO60 = registerRemainderLoreControlItem("rod_quad_co60", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_RA226 = registerRemainderLoreControlItem("rod_ra226", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DUAL_RA226 = registerRemainderLoreControlItem("rod_dual_ra226", ROD_DUAL_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_RA226 = registerRemainderLoreControlItem("rod_quad_ra226", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_QUAD_EUPHEMIUM = registerRemainderLoreControlItem("rod_quad_euphemium", ROD_QUAD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_EUPHEMIUM = registerRemainderLoreControlItem("rod_euphemium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_REIIUM = registerRemainderLoreControlItem("rod_reiium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_WEIDANIUM = registerRemainderLoreControlItem("rod_weidanium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_AUSTRALIUM = registerRemainderLoreControlItem("rod_australium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_VERTICIUM = registerRemainderLoreControlItem("rod_verticium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_UNOBTAINIUM = registerRemainderLoreControlItem("rod_unobtainium", ROD_EMPTY, 1);
    public static final DeferredItem<Item> ROD_DAFFERGON = registerRemainderLoreControlItem("rod_daffergon", ROD_EMPTY, 1);
    public static final DeferredItem<Item> SYRINGE_EMPTY = registerSimpleConsumableItem("syringe_empty");
    public static final DeferredItem<Item> SYRINGE_METAL_EMPTY = registerSimpleConsumableItem("syringe_metal_empty");
    public static final DeferredItem<Item> BOTTLE_EMPTY = registerSimpleConsumableItem("bottle_empty");
    public static final DeferredItem<Item> BOTTLE2_EMPTY = registerSimpleConsumableItem("bottle2_empty");
    public static final DeferredItem<Item> CAN_KEY = registerSimpleConsumableItem("can_key");
    public static final DeferredItem<Item> CAN_EMPTY = registerSimpleConsumableItem("can_empty");
    public static final DeferredItem<Item> CAP_NUKA = registerSimpleConsumableItem("cap_nuka");
    public static final DeferredItem<Item> CAP_QUANTUM = registerSimpleConsumableItem("cap_quantum");
    public static final DeferredItem<Item> CAP_SPARKLE = registerSimpleConsumableItem("cap_sparkle");
    public static final DeferredItem<Item> CAP_RAD = registerSimpleConsumableItem("cap_rad");
    public static final DeferredItem<Item> CAP_KORL = registerSimpleConsumableItem("cap_korl");
    public static final DeferredItem<Item> CAP_FRITZ = registerSimpleConsumableItem("cap_fritz");
    public static final DeferredItem<Item> CAP_SUNSET = registerSimpleConsumableItem("cap_sunset");
    public static final DeferredItem<Item> CAP_STAR = registerSimpleConsumableItem("cap_star");
    public static final DeferredItem<Item> COIN_CREEPER = registerSimpleConsumableItem("coin_creeper");
    public static final DeferredItem<Item> MED_BAG = registerInstantConsumableItem(
        "med_bag",
        properties -> properties.stacksTo(1),
        (level, livingEntity) -> {
            livingEntity.setHealth(livingEntity.getMaxHealth());
            HbmEffectUtil.clearLegacyNegativeEffects(livingEntity);
        },
        SoundEvents.HONEY_DRINK,
        List.of(
            InstantMedicalItem.greenTooltip("Full heal, regardless of max health"),
            InstantMedicalItem.grayTooltip("Removes negative effects")
        )
    );
    public static final DeferredItem<LoreItem> GLOWING_STEW = registerGlowingStew();
    public static final DeferredItem<Item> RADAWAY = registerInstantConsumableItem(
        "radaway",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> livingEntity.addEffect(new MobEffectInstance(HbmMobEffects.RADAWAY, 200, 24), livingEntity),
        SoundEvents.HONEY_DRINK
    );
    public static final DeferredItem<Item> RADAWAY_STRONG = registerInstantConsumableItem(
        "radaway_strong",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> livingEntity.addEffect(new MobEffectInstance(HbmMobEffects.RADAWAY, 100, 99), livingEntity),
        SoundEvents.HONEY_DRINK
    );
    public static final DeferredItem<Item> RADAWAY_FLUSH = registerInstantConsumableItem(
        "radaway_flush",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> livingEntity.addEffect(new MobEffectInstance(HbmMobEffects.RADAWAY, 50, 399), livingEntity),
        SoundEvents.HONEY_DRINK
    );
    public static final DeferredItem<Item> RADX = registerMedicalPillItem(
        "radx",
        (level, livingEntity) -> {
            HbmEffectUtil.applyPotionSickness(livingEntity, 5);
            livingEntity.addEffect(new MobEffectInstance(HbmMobEffects.RADX, 3 * 60 * 20, 3), livingEntity);
        },
        List.of(InstantMedicalItem.grayTooltip("Increases radiation resistance by 0.4 for 3 minutes"))
    );
    public static final DeferredItem<Item> SIOX = registerMedicalPillItem(
        "siox",
        (level, livingEntity) -> {
            HbmEffectUtil.applyPotionSickness(livingEntity, 5);
            HbmEffectUtil.reduceLungDamage(livingEntity);
        },
        List.of(InstantMedicalItem.grayTooltip("Reverses mesothelioma with the power of Asbestos!"))
    );
    public static final DeferredItem<Item> PILL_HERBAL = registerMedicalPillItem(
        "pill_herbal",
        (level, livingEntity) -> {
            HbmEffectUtil.reduceLungDamage(livingEntity);
            HbmAttachmentAccess.living(livingEntity).decreaseRads(100.0F);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 10 * 20, 0), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 10 * 60 * 20, 2), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 10 * 60 * 20, 2), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.POISON, 5 * 20, 2), livingEntity);
            HbmEffectUtil.applyPotionSickness(livingEntity, 10 * 60);
        },
        List.of(
            InstantMedicalItem.grayTooltip("Effective treatment against lung disease and mild radiation poisoning"),
            InstantMedicalItem.grayTooltip("Comes with side effects")
        )
    );
    public static final DeferredItem<Item> XANAX = registerMedicalPillItem(
        "xanax",
        (level, livingEntity) -> {
            HbmEffectUtil.applyPotionSickness(livingEntity, 5);
            HbmAttachmentAccess.living(livingEntity).decreaseDigamma(0.5F);
        },
        List.of(InstantMedicalItem.grayTooltip("Removes 500mDRX"))
    );
    public static final DeferredItem<Item> FMN = registerMedicalPillItem(
        "fmn",
        (level, livingEntity) -> {
            HbmEffectUtil.applyPotionSickness(livingEntity, 5);
            HbmAttachmentAccess.living(livingEntity).setDigamma(Math.min(HbmAttachmentAccess.living(livingEntity).getDigamma(), 2.0F));
            livingEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), livingEntity);
        },
        List.of(InstantMedicalItem.grayTooltip("Removes all DRX above 2,000mDRX"))
    );
    public static final DeferredItem<Item> FIVE_HTP = registerMedicalPillItem(
        "five_htp",
        (level, livingEntity) -> {
            HbmEffectUtil.applyPotionSickness(livingEntity, 5);
            HbmAttachmentAccess.living(livingEntity).setDigamma(0.0F);
            livingEntity.addEffect(new MobEffectInstance(HbmMobEffects.STABILITY, 10 * 60 * 20, 0), livingEntity);
        },
        List.of(InstantMedicalItem.grayTooltip("Removes all DRX, Stability for 10 minutes"))
    );
    public static final DeferredItem<Item> PILL_IODINE = registerMedicalPillItem(
        "pill_iodine",
        (level, livingEntity) -> {
            HbmEffectUtil.applyPotionSickness(livingEntity, 5);
            HbmEffectUtil.clearLegacyNegativeEffects(livingEntity);
        },
        List.of(InstantMedicalItem.grayTooltip("Removes negative effects"))
    );
    public static final DeferredItem<Item> PLAN_C = registerMedicalPillItem(
        "plan_c",
        (level, livingEntity) -> {
            HbmEffectUtil.applyPotionSickness(livingEntity, 5);
            for (int i = 0; i < 10 && livingEntity.isAlive(); i++) {
                livingEntity.hurt(level.damageSources().magic(), 1000.0F);
            }
        },
        List.of(InstantMedicalItem.grayTooltip("Deadly"))
    );
    public static final DeferredItem<Item> GAS_MASK_FILTER_RAG = registerGasMaskFilterItem(
        "gas_mask_filter_rag",
        4000,
        List.of(HbmHazardClass.PARTICLE_COARSE)
    );
    public static final DeferredItem<Item> GAS_MASK_FILTER_PISS = registerGasMaskFilterItem(
        "gas_mask_filter_piss",
        4000,
        List.of(HbmHazardClass.PARTICLE_COARSE, HbmHazardClass.GAS_CHLORINE)
    );
    public static final DeferredItem<Item> GAS_MASK_FILTER_MONO = registerGasMaskFilterItem(
        "gas_mask_filter_mono",
        12000,
        List.of(HbmHazardClass.PARTICLE_COARSE, HbmHazardClass.GAS_MONOXIDE)
    );
    public static final DeferredItem<Item> GAS_MASK_FILTER = registerGasMaskFilterItem(
        "gas_mask_filter",
        18000,
        List.of(
            HbmHazardClass.PARTICLE_COARSE,
            HbmHazardClass.PARTICLE_FINE,
            HbmHazardClass.GAS_CHLORINE,
            HbmHazardClass.BACTERIA,
            HbmHazardClass.NERVE_AGENT
        )
    );
    public static final DeferredItem<Item> GAS_MASK_FILTER_COMBO = registerGasMaskFilterItem(
        "gas_mask_filter_combo",
        24000,
        List.of(
            HbmHazardClass.PARTICLE_COARSE,
            HbmHazardClass.PARTICLE_FINE,
            HbmHazardClass.GAS_CHLORINE,
            HbmHazardClass.BACTERIA,
            HbmHazardClass.GAS_MONOXIDE,
            HbmHazardClass.NERVE_AGENT
        )
    );
    public static final DeferredItem<Item> GAS_MASK_FILTER_RADON = registerGasMaskFilterItem(
        "gas_mask_filter_radon",
        32000,
        List.of(
            HbmHazardClass.RAD_GAS,
            HbmHazardClass.PARTICLE_COARSE,
            HbmHazardClass.PARTICLE_FINE,
            HbmHazardClass.GAS_CHLORINE,
            HbmHazardClass.BACTERIA,
            HbmHazardClass.GAS_MONOXIDE,
            HbmHazardClass.NERVE_AGENT
        )
    );
    public static final DeferredItem<Item> ATTACHMENT_MASK = registerGasMaskAttachmentItem(
        "attachment_mask",
        List.of(HbmHazardClass.GAS_CORROSIVE),
        true
    );
    public static final DeferredItem<Item> ATTACHMENT_MASK_MONO = registerGasMaskAttachmentItem(
        "attachment_mask_mono",
        List.of(HbmHazardClass.GAS_CHLORINE, HbmHazardClass.GAS_CORROSIVE, HbmHazardClass.BACTERIA),
        false
    );
    public static final DeferredItem<Item> SERVO_SET =
        registerServoArmorModItem("servo_set", 0.5D, 0.25D, 0, 1);
    public static final DeferredItem<Item> SERVO_SET_DESH =
        registerServoArmorModItem("servo_set_desh", 1.5D, 0.5D, 2, 2);
    public static final DeferredItem<Item> ARMOR_BATTERY =
        registerBatteryArmorModItem("armor_battery", 1.25D);
    public static final DeferredItem<Item> ARMOR_BATTERY_MK2 =
        registerBatteryArmorModItem("armor_battery_mk2", 1.5D);
    public static final DeferredItem<Item> ARMOR_BATTERY_MK3 =
        registerBatteryArmorModItem("armor_battery_mk3", 2.0D);
    public static final DeferredItem<Item> ARMOR_BATTERY_MK4 =
        registerBatteryArmorModItem("armor_battery_mk4", 10.0D);
    public static final DeferredItem<Item> GAS_SENSOR =
        registerGasSensorArmorModItem("gas_sensor");
    public static final DeferredItem<Item> PROTECTION_CHARM = registerCharmArmorModItem(
        "protection_charm",
        0.5F,
        List.of(
            "Diverts meteors away from the player.",
            "Meteors no longer destroy blocks.",
            "Halves broadcaster damage."
        )
    );
    public static final DeferredItem<Item> METEOR_CHARM = registerCharmArmorModItem(
        "meteor_charm",
        0.0F,
        List.of(
            "Disables meteorite spawning.",
            "Negates broadcaster damage."
        )
    );
    public static final DeferredItem<Item> NEUTRINO_LENS =
        registerSurveyLensArmorModItem("neutrino_lens");
    public static final DeferredItem<Item> GAS_MASK = registerGasMaskArmorItem(
        "gas_mask",
        ArmorMaterials.IRON,
        armorTexture("gasmask.png"),
        armorTexture("gasmask.png"),
        miscTexture("overlay_gasmask.png"),
        0.07F,
        List.of(HbmHazardClass.GAS_CORROSIVE)
    );
    public static final DeferredItem<Item> GAS_MASK_M65 = registerGasMaskArmorItem(
        "gas_mask_m65",
        ArmorMaterials.IRON,
        armorTexture("modelm65.png"),
        armorTexture("modelm65.png"),
        miscTexture("overlay_goggles.png"),
        0.095F,
        List.of(HbmHazardClass.GAS_CORROSIVE)
    );
    public static final DeferredItem<Item> GAS_MASK_MONO = registerGasMaskArmorItem(
        "gas_mask_mono",
        ArmorMaterials.IRON,
        armorTexture("modelm65mono.png"),
        armorTexture("modelm65mono.png"),
        miscTexture("overlay_goggles.png"),
        0.0F,
        List.of(HbmHazardClass.GAS_CHLORINE, HbmHazardClass.GAS_CORROSIVE, HbmHazardClass.BACTERIA)
    );
    public static final DeferredItem<Item> HAZMAT_HELMET = registerGasMaskArmorItem(
        "hazmat_helmet",
        HbmArmorMaterials.HAZMAT,
        armorTexture("hazmat_1.png"),
        armorTexture("hazmat_1.png"),
        miscTexture("overlay_hazmat.png"),
        0.12F,
        List.of()
    );
    public static final DeferredItem<Item> HAZMAT_PLATE = registerArmorItem(
        "hazmat_plate",
        HbmArmorMaterials.HAZMAT,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("hazmat_1.png"),
        armorTexture("hazmat_2.png"),
        0.24F
    );
    public static final DeferredItem<Item> HAZMAT_LEGS = registerArmorItem(
        "hazmat_legs",
        HbmArmorMaterials.HAZMAT,
        ArmorItem.Type.LEGGINGS,
        armorTexture("hazmat_1.png"),
        armorTexture("hazmat_2.png"),
        0.18F
    );
    public static final DeferredItem<Item> HAZMAT_BOOTS = registerArmorItem(
        "hazmat_boots",
        HbmArmorMaterials.HAZMAT,
        ArmorItem.Type.BOOTS,
        armorTexture("hazmat_1.png"),
        armorTexture("hazmat_2.png"),
        0.06F
    );
    public static final DeferredItem<Item> HAZMAT_HELMET_RED = registerGasMaskArmorItem(
        "hazmat_helmet_red",
        HbmArmorMaterials.HAZMAT_RED,
        armorTexture("modelhazred.png"),
        armorTexture("modelhazred.png"),
        miscTexture("overlay_goggles.png"),
        0.2F,
        List.of()
    );
    public static final DeferredItem<Item> HAZMAT_PLATE_RED = registerArmorItem(
        "hazmat_plate_red",
        HbmArmorMaterials.HAZMAT_RED,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("hazmat_1_red.png"),
        armorTexture("hazmat_2_red.png"),
        0.4F
    );
    public static final DeferredItem<Item> HAZMAT_LEGS_RED = registerArmorItem(
        "hazmat_legs_red",
        HbmArmorMaterials.HAZMAT_RED,
        ArmorItem.Type.LEGGINGS,
        armorTexture("hazmat_1_red.png"),
        armorTexture("hazmat_2_red.png"),
        0.3F
    );
    public static final DeferredItem<Item> HAZMAT_BOOTS_RED = registerArmorItem(
        "hazmat_boots_red",
        HbmArmorMaterials.HAZMAT_RED,
        ArmorItem.Type.BOOTS,
        armorTexture("hazmat_1_red.png"),
        armorTexture("hazmat_2_red.png"),
        0.1F
    );
    public static final DeferredItem<Item> HAZMAT_HELMET_GREY = registerGasMaskArmorItem(
        "hazmat_helmet_grey",
        HbmArmorMaterials.HAZMAT_GREY,
        armorTexture("modelhazgrey.png"),
        armorTexture("modelhazgrey.png"),
        miscTexture("overlay_goggles.png"),
        0.4F,
        List.of()
    );
    public static final DeferredItem<Item> HAZMAT_PLATE_GREY = registerArmorItem(
        "hazmat_plate_grey",
        HbmArmorMaterials.HAZMAT_GREY,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("hazmat_1_grey.png"),
        armorTexture("hazmat_2_grey.png"),
        0.8F
    );
    public static final DeferredItem<Item> HAZMAT_LEGS_GREY = registerArmorItem(
        "hazmat_legs_grey",
        HbmArmorMaterials.HAZMAT_GREY,
        ArmorItem.Type.LEGGINGS,
        armorTexture("hazmat_1_grey.png"),
        armorTexture("hazmat_2_grey.png"),
        0.6F
    );
    public static final DeferredItem<Item> HAZMAT_BOOTS_GREY = registerArmorItem(
        "hazmat_boots_grey",
        HbmArmorMaterials.HAZMAT_GREY,
        ArmorItem.Type.BOOTS,
        armorTexture("hazmat_1_grey.png"),
        armorTexture("hazmat_2_grey.png"),
        0.2F
    );
    public static final DeferredItem<Item> HAZMAT_PAA_HELMET = registerGasMaskArmorItem(
        "hazmat_paa_helmet",
        HbmArmorMaterials.HAZMAT_PAA,
        armorTexture("modelhazpaa.png"),
        armorTexture("modelhazpaa.png"),
        miscTexture("overlay_hazmat.png"),
        0.6F,
        List.of()
    );
    public static final DeferredItem<Item> HAZMAT_PAA_PLATE = registerArmorItem(
        "hazmat_paa_plate",
        HbmArmorMaterials.HAZMAT_PAA,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("hazmat_paa_1.png"),
        armorTexture("hazmat_paa_2.png"),
        1.2F
    );
    public static final DeferredItem<Item> HAZMAT_PAA_LEGS = registerArmorItem(
        "hazmat_paa_legs",
        HbmArmorMaterials.HAZMAT_PAA,
        ArmorItem.Type.LEGGINGS,
        armorTexture("hazmat_paa_1.png"),
        armorTexture("hazmat_paa_2.png"),
        0.9F
    );
    public static final DeferredItem<Item> HAZMAT_PAA_BOOTS = registerArmorItem(
        "hazmat_paa_boots",
        HbmArmorMaterials.HAZMAT_PAA,
        ArmorItem.Type.BOOTS,
        armorTexture("hazmat_paa_1.png"),
        armorTexture("hazmat_paa_2.png"),
        0.3F
    );
    public static final DeferredItem<Item> BACK_TESLA = registerTooltipArmorModItem(
        "back_tesla",
        ArmorModSlot.CHEST_ONLY,
        false,
        true,
        false,
        false,
        List.of(tooltip(ChatFormatting.YELLOW, "Zaps nearby entities (requires full electric set)"))
    );
    public static final DeferredItem<Item> PADS_RUBBER = registerPadsArmorModItem("pads_rubber", 0.5F, false);
    public static final DeferredItem<Item> PADS_SLIME = registerPadsArmorModItem("pads_slime", 0.25F, false);
    public static final DeferredItem<Item> PADS_STATIC = registerPadsArmorModItem("pads_static", 0.75F, true);
    public static final DeferredItem<Item> CLADDING_PAINT = registerCladdingArmorModItem("cladding_paint", 0.025F, 0.0D, List.of());
    public static final DeferredItem<Item> CLADDING_RUBBER = registerCladdingArmorModItem("cladding_rubber", 0.05F, 0.0D, List.of());
    public static final DeferredItem<Item> CLADDING_LEAD = registerCladdingArmorModItem("cladding_lead", 0.1F, 0.0D, List.of());
    public static final DeferredItem<Item> CLADDING_DESH = registerCladdingArmorModItem("cladding_desh", 0.2F, 0.0D, List.of());
    public static final DeferredItem<Item> CLADDING_PAA = registerCladdingArmorModItem("cladding_paa", 0.3F, 0.0D, List.of());
    public static final DeferredItem<Item> CLADDING_GHIORSIUM = registerCladdingArmorModItem("cladding_ghiorsium", 0.5F, 0.0D, List.of());
    public static final DeferredItem<Item> CLADDING_EUPHEMIUM = registerCladdingArmorModItem("cladding_euphemium", 0.8F, 0.0D, List.of());
    public static final DeferredItem<Item> CLADDING_DI = registerCladdingArmorModItem("cladding_di", 1.2F, 0.0D, List.of());
    public static final DeferredItem<Item> CLADDING_ELECTRONIUM = registerCladdingArmorModItem("cladding_electronium", 2.0F, 0.0D, List.of());
    public static final DeferredItem<Item> CLADDING_IRON = registerCladdingArmorModItem("cladding_iron", 0.0F, 0.5D, List.of());
    public static final DeferredItem<Item> CLADDING_OBSIDIAN = registerTooltipArmorModItem(
        "cladding_obsidian",
        ArmorModSlot.CLADDING,
        true,
        true,
        true,
        true,
        List.of(tooltip(ChatFormatting.DARK_PURPLE, "Makes dropped armor indestructible"))
    );
    public static final DeferredItem<Item> INSERT_KEVLAR = registerInsertArmorModItem("insert_kevlar", 1500, 1.0F, 0.9F, 1.0F, 1.0F);
    public static final DeferredItem<Item> INSERT_SAPI = registerInsertArmorModItem("insert_sapi", 1750, 1.0F, 0.85F, 1.0F, 1.0F);
    public static final DeferredItem<Item> INSERT_ESAPI = registerInsertArmorModItem("insert_esapi", 2000, 0.95F, 0.8F, 1.0F, 1.0F);
    public static final DeferredItem<Item> INSERT_XSAPI = registerInsertArmorModItem("insert_xsapi", 2500, 0.9F, 0.75F, 1.0F, 1.0F);
    public static final DeferredItem<Item> INSERT_STEEL = registerInsertArmorModItem("insert_steel", 1000, 1.0F, 0.95F, 0.75F, 0.95F);
    public static final DeferredItem<Item> INSERT_DU = registerInsertArmorModItem("insert_du", 1500, 0.9F, 0.85F, 0.5F, 0.9F);
    public static final DeferredItem<Item> INSERT_FERROURANIUM = registerInsertArmorModItem("insert_ferrouranium", 2000, 1.0F, 0.9F, 0.9F, 1.0F);
    public static final DeferredItem<Item> INSERT_POLONIUM = registerInsertArmorModItem("insert_polonium", 500, 0.9F, 1.0F, 0.25F, 0.9F);
    public static final DeferredItem<Item> INSERT_GHIORSIUM = registerInsertArmorModItem("insert_ghiorsium", 2000, 0.8F, 0.75F, 0.35F, 0.9F);
    public static final DeferredItem<Item> INSERT_ERA = registerInsertArmorModItem("insert_era", 25, 0.5F, 1.0F, 0.25F, 1.0F);
    public static final DeferredItem<Item> INSERT_DI = registerInsertArmorModItem("insert_di", 4000, 1.0F, 0.01F, 0.01F, 0.01F);
    public static final DeferredItem<Item> INSERT_YHARONITE = registerInsertArmorModItem("insert_yharonite", 9999, 0.01F, 1.0F, 1.0F, 1.0F);
    public static final DeferredItem<Item> INSERT_DOXIUM = registerInsertArmorModItem("insert_doxium", 9999, 5.0F, 1.0F, 1.0F, 1.0F);
    public static final DeferredItem<Item> ARMOR_POLISH = registerTooltipArmorModItem(
        "armor_polish",
        ArmorModSlot.EXTRA,
        true,
        true,
        true,
        true,
        List.of(tooltip(ChatFormatting.BLUE, "5% chance to nullify damage"))
    );
    public static final DeferredItem<Item> BANDAID = registerTooltipArmorModItem(
        "bandaid",
        ArmorModSlot.EXTRA,
        true,
        true,
        true,
        true,
        List.of(tooltip(ChatFormatting.RED, "3% chance for full heal when damaged"))
    );
    public static final DeferredItem<Item> SERUM = registerTooltipArmorModItem(
        "serum",
        ArmorModSlot.EXTRA,
        true,
        true,
        true,
        true,
        List.of(tooltip(ChatFormatting.GREEN, "Cures poison and gives strength"))
    );
    public static final DeferredItem<Item> QUARTZ_PLUTONIUM = registerTooltipArmorModItem(
        "quartz_plutonium",
        ArmorModSlot.EXTRA,
        true,
        true,
        true,
        true,
        List.of(tooltip(ChatFormatting.DARK_GRAY, "Taking damage removes 10 RAD"))
    );
    public static final DeferredItem<Item> MORNING_GLORY = registerTooltipArmorModItem(
        "morning_glory",
        ArmorModSlot.EXTRA,
        true,
        true,
        true,
        true,
        List.of(tooltip(ChatFormatting.LIGHT_PURPLE, "5% chance to apply resistance when hit, wither immunity"))
    );
    public static final DeferredItem<Item> LODESTONE = registerLodestoneArmorModItem("lodestone", 5);
    public static final DeferredItem<Item> HORSESHOE_MAGNET = registerLodestoneArmorModItem("horseshoe_magnet", 8);
    public static final DeferredItem<Item> INDUSTRIAL_MAGNET = registerLodestoneArmorModItem("industrial_magnet", 12);
    public static final DeferredItem<Item> BATHWATER = registerTooltipArmorModItem(
        "bathwater",
        ArmorModSlot.EXTRA,
        true,
        true,
        true,
        true,
        List.of(tooltip(ChatFormatting.LIGHT_PURPLE, "Inflicts Poison II on the attacker"))
    );
    public static final DeferredItem<Item> BATHWATER_MK2 = registerTooltipArmorModItem(
        "bathwater_mk2",
        ArmorModSlot.EXTRA,
        true,
        true,
        true,
        true,
        List.of(tooltip(ChatFormatting.YELLOW, "Inflicts Wither IV on the attacker"))
    );
    public static final DeferredItem<Item> BATHWATER_MK3 = registerTooltipArmorModItem(
        "bathwater_mk3",
        ArmorModSlot.EXTRA,
        true,
        true,
        true,
        true,
        List.of(tooltip(ChatFormatting.DARK_RED, "Inflicts Radiation on the attacker"))
    );
    public static final DeferredItem<Item> SPIDER_MILK = registerTooltipArmorModItem(
        "spider_milk",
        ArmorModSlot.EXTRA,
        true,
        true,
        true,
        true,
        List.of(tooltip(ChatFormatting.WHITE, "Removes bad potion effects"))
    );
    public static final DeferredItem<Item> INK = registerTooltipArmorModItem(
        "ink",
        ArmorModSlot.EXTRA,
        true,
        true,
        true,
        true,
        List.of(
            tooltip(ChatFormatting.LIGHT_PURPLE, "10% chance to nullify damage"),
            tooltip(ChatFormatting.LIGHT_PURPLE, "Flowers!")
        )
    );
    public static final DeferredItem<Item> HEART_PIECE = registerHealthArmorModItem(
        "heart_piece",
        false,
        true,
        false,
        false,
        10.0D,
        List.of()
    );
    public static final DeferredItem<Item> HEART_CONTAINER = registerHealthArmorModItem(
        "heart_container",
        false,
        true,
        false,
        false,
        40.0D,
        List.of()
    );
    public static final DeferredItem<Item> HEART_BOOSTER = registerHealthArmorModItem(
        "heart_booster",
        false,
        true,
        false,
        false,
        80.0D,
        List.of()
    );
    public static final DeferredItem<Item> HEART_FAB = registerHealthArmorModItem(
        "heart_fab",
        false,
        true,
        false,
        false,
        120.0D,
        List.of()
    );
    public static final DeferredItem<Item> BLACK_DIAMOND = registerHealthArmorModItem(
        "black_diamond",
        false,
        true,
        false,
        false,
        80.0D,
        List.of(tooltip(ChatFormatting.DARK_GRAY, "Nostalgia"))
    );
    public static final DeferredItem<Item> WD40 = registerHealthArmorModItem(
        "wd40",
        true,
        true,
        true,
        true,
        4.0D,
        List.of(tooltip(ChatFormatting.BLUE, "Highly reduces damage taken by armor"))
    );
    public static final DeferredItem<Item> SCRUMPY = registerReviveArmorModItem(
        "scrumpy",
        1,
        List.of(
            tooltip(ChatFormatting.GOLD, "But how did you survive?"),
            tooltip(ChatFormatting.RED, "I was drunk.")
        )
    );
    public static final DeferredItem<Item> WILD_P = registerReviveArmorModItem(
        "wild_p",
        3,
        List.of(tooltip(ChatFormatting.DARK_GRAY, "Explosive Reactive Plot Armor"))
    );
    public static final DeferredItem<Item> FABSOLS_VODKA = registerReviveArmorModItem(
        "fabsols_vodka",
        9999,
        List.of(tooltip(ChatFormatting.RED, "Man literally too angry to die."))
    );
    public static final DeferredItem<Item> SHACKLES = registerTooltipArmorModItem(
        "shackles",
        ArmorModSlot.EXTRA,
        false,
        false,
        true,
        false,
        List.of(
            tooltip(ChatFormatting.RED, "You will speak when I ask you to."),
            tooltip(ChatFormatting.RED, "You will eat when I tell you to."),
            tooltip(ChatFormatting.GOLD, "Infinite revives while radiation stays below 1000 RAD")
        )
    );
    public static final DeferredItem<Item> INJECTOR_5HTP = registerTooltipArmorModItem(
        "injector_5htp",
        ArmorModSlot.EXTRA,
        false,
        true,
        false,
        false,
        List.of(tooltip(ChatFormatting.BLUE, "Automatically stabilizes severe DRX exposure"))
    );
    public static final DeferredItem<Item> INJECTOR_KNIFE = registerTooltipArmorModItem(
        "injector_knife",
        ArmorModSlot.EXTRA,
        false,
        true,
        false,
        false,
        List.of(
            tooltip(ChatFormatting.RED, "Automatically injects blood-fuel stimulants."),
            tooltip(ChatFormatting.RED, "Further knife-injector behavior is still pending.")
        )
    );
    public static final DeferredItem<Item> DECONTAMINATION_MODULE = registerMedalArmorModItem("decontamination_module", 0.05F);
    public static final DeferredItem<Item> MEDAL_LIQUIDATOR = registerMedalArmorModItem("medal_liquidator", 0.5F);
    public static final DeferredItem<Item> MEDAL_GHOUL = registerMedalArmorModItem("medal_ghoul", 2.5F);
    public static final DeferredItem<Item> V1 = registerTooltipArmorModItem(
        "v1",
        ArmorModSlot.EXTRA,
        false,
        true,
        false,
        false,
        List.of(tooltip(ChatFormatting.RED, "BLOOD IS FUEL"))
    );
    public static final DeferredItem<Item> POCKET_PTSD = registerTooltipArmorModItem(
        "pocket_ptsd",
        ArmorModSlot.EXTRA,
        true,
        false,
        false,
        false,
        List.of(
            tooltip(ChatFormatting.YELLOW, "Alerts when incoming missiles are detected"),
            tooltip(ChatFormatting.YELLOW, "Range: 1000m")
        )
    );
    public static final DeferredItem<Item> FUSE = registerLoreControlItem("fuse", properties -> properties.stacksTo(16));
    public static final DeferredItem<Item> OVERFUSE = registerLoreControlItem("overfuse", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> ARC_ELECTRODE =
        registerLoreControlItem("arc_electrode", properties -> properties.durability(250));
    public static final DeferredItem<Item> ARC_ELECTRODE_DESH =
        registerLoreControlItem("arc_electrode_desh", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> ARC_ELECTRODE_BURNT = registerSimpleControlItem("arc_electrode_burnt", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> FUSION_SHIELD_TUNGSTEN = registerSimpleControlItem("fusion_shield_tungsten", properties -> properties.durability(20 * 60 * 60 * 6).setNoRepair());
    public static final DeferredItem<Item> FUSION_SHIELD_DESH = registerSimpleControlItem("fusion_shield_desh", properties -> properties.durability(20 * 60 * 60 * 12).setNoRepair());
    public static final DeferredItem<Item> FUSION_SHIELD_CHLOROPHYTE = registerSimpleControlItem("fusion_shield_chlorophyte", properties -> properties.durability(20 * 60 * 60 * 24).setNoRepair());
    public static final DeferredItem<Item> FUSION_SHIELD_VAPORWAVE = registerSimpleControlItem("fusion_shield_vaporwave", properties -> properties.durability(20 * 60 * 60 * 24 * 7).setNoRepair());
    public static final DeferredItem<Item> AMS_CORE_SING = registerSimpleControlItem("ams_core_sing", properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> AMS_CORE_WORMHOLE = registerSimpleControlItem("ams_core_wormhole", properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> AMS_CORE_EYEOFHARMONY = registerSimpleControlItem("ams_core_eyeofharmony", properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> AMS_CORE_THINGY = registerSimpleControlItem("ams_core_thingy", properties -> properties.stacksTo(1).rarity(Rarity.EPIC));
    public static final DeferredItem<Item> AMS_FOCUS_BLANK = registerStabilizerLens("ams_focus_blank");
    public static final DeferredItem<Item> AMS_LENS = registerStabilizerLens("ams_lens");
    public static final DeferredItem<Item> AMS_FOCUS_LIMITER = registerStabilizerLens("ams_focus_limiter");
    public static final DeferredItem<Item> AMS_FOCUS_BOOSTER = registerStabilizerLens("ams_focus_booster");
    public static final DeferredItem<Item> AMS_FOCUS_OMEGA = registerStabilizerLens("ams_focus_omega");
    public static final DeferredItem<Item> CRYSTAL_XEN = registerSingleStackControlItem("crystal_xen");
    public static final List<DeferredItem<InfiniteWaterItem>> INFINITE_WATER_TANKS = List.of(
        registerInfiniteWater("inf_water", 50),
        registerInfiniteWater("inf_water_mk2", 500),
        registerInfiniteWater("inf_water_mk3", 5_000),
        registerInfiniteWater("inf_water_mk4", 50_000)
    );
    public static final DeferredItem<Item> PARTICLE_DIGAMMA = registerSimpleControlItem("particle_digamma");
    public static final DeferredItem<Item> CAPSULE_XEN = registerSimpleControlItem("capsule_xen");
    public static final DeferredItem<Item> PISTON_SELENIUM = registerSimpleControlItem("piston_selenium", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> THERMO_ELEMENT = registerSimpleControlItem("thermo_element", properties -> properties.stacksTo(16));
    public static final DeferredItem<Item> CATALYTIC_CONVERTER = registerSimpleControlItem("catalytic_converter", properties -> properties.stacksTo(1));
    public static final DeferredItem<InfiniteBarrelItem> FLUID_BARREL_INFINITE = registerInfiniteBarrel();
    public static final DeferredItem<Item> ANTIKNOCK = registerSimpleControlItem("antiknock");
    public static final DeferredItem<Item> PART_LITHIUM = registerSimpleControlItem("part_lithium");
    public static final DeferredItem<Item> PART_BERYLLIUM = registerSimpleControlItem("part_beryllium");
    public static final DeferredItem<Item> PART_CARBON = registerSimpleControlItem("part_carbon");
    public static final DeferredItem<Item> PART_COPPER = registerSimpleControlItem("part_copper");
    public static final DeferredItem<Item> PART_PLUTONIUM = registerSimpleControlItem("part_plutonium");
    public static final DeferredItem<Item> CAPSULE_EMPTY = registerSimpleControlItem("capsule_empty");
    public static final DeferredItem<Item> AMS_CATALYST_BLANK = registerSingleStackControlItem("ams_catalyst_blank");
    public static final DeferredItem<Item> STAMP_STONE_FLAT = registerDurableControlItem("stamp_stone_flat", 16, false);
    public static final DeferredItem<Item> STAMP_STONE_PLATE = registerDurableControlItem("stamp_stone_plate", 16, true);
    public static final DeferredItem<Item> STAMP_STONE_WIRE = registerDurableControlItem("stamp_stone_wire", 16, true);
    public static final DeferredItem<Item> STAMP_STONE_CIRCUIT = registerDurableControlItem("stamp_stone_circuit", 16, true);
    public static final DeferredItem<Item> STAMP_IRON_FLAT = registerDurableControlItem("stamp_iron_flat", 64, false);
    public static final DeferredItem<Item> STAMP_IRON_PLATE = registerDurableControlItem("stamp_iron_plate", 64, true);
    public static final DeferredItem<Item> STAMP_IRON_WIRE = registerDurableControlItem("stamp_iron_wire", 64, true);
    public static final DeferredItem<Item> STAMP_IRON_CIRCUIT = registerDurableControlItem("stamp_iron_circuit", 128, true);
    public static final DeferredItem<Item> STAMP_TITANIUM_FLAT = registerDurableControlItem("stamp_titanium_flat", 96, false);
    public static final DeferredItem<Item> STAMP_TITANIUM_PLATE = registerDurableControlItem("stamp_titanium_plate", 96, true);
    public static final DeferredItem<Item> STAMP_TITANIUM_WIRE = registerDurableControlItem("stamp_titanium_wire", 96, true);
    public static final DeferredItem<Item> STAMP_TITANIUM_CIRCUIT = registerDurableControlItem("stamp_titanium_circuit", 96, true);
    public static final DeferredItem<Item> STAMP_OBSIDIAN_FLAT = registerDurableControlItem("stamp_obsidian_flat", 128, false);
    public static final DeferredItem<Item> STAMP_OBSIDIAN_PLATE = registerDurableControlItem("stamp_obsidian_plate", 128, true);
    public static final DeferredItem<Item> STAMP_OBSIDIAN_WIRE = registerDurableControlItem("stamp_obsidian_wire", 128, true);
    public static final DeferredItem<Item> STAMP_OBSIDIAN_CIRCUIT = registerDurableControlItem("stamp_obsidian_circuit", 128, true);
    public static final DeferredItem<Item> STAMP_STEEL_FLAT = registerDurableControlItem("stamp_steel_flat", 256, false);
    public static final DeferredItem<Item> STAMP_STEEL_PLATE = registerDurableControlItem("stamp_steel_plate", 256, true);
    public static final DeferredItem<Item> STAMP_STEEL_WIRE = registerDurableControlItem("stamp_steel_wire", 256, true);
    public static final DeferredItem<Item> STAMP_STEEL_CIRCUIT = registerDurableControlItem("stamp_steel_circuit", 128, true);
    public static final DeferredItem<Item> STAMP_SCHRABIDIUM_FLAT = registerDurableControlItem("stamp_schrabidium_flat", 4096, false);
    public static final DeferredItem<Item> STAMP_SCHRABIDIUM_PLATE = registerDurableControlItem("stamp_schrabidium_plate", 4096, true);
    public static final DeferredItem<Item> STAMP_SCHRABIDIUM_WIRE = registerDurableControlItem("stamp_schrabidium_wire", 4096, true);
    public static final DeferredItem<Item> STAMP_SCHRABIDIUM_CIRCUIT = registerDurableControlItem("stamp_schrabidium_circuit", 4096, true);
    public static final DeferredItem<Item> STAMP_DESH_FLAT = registerDurableControlItem("stamp_desh_flat", 0, false);
    public static final DeferredItem<Item> STAMP_DESH_PLATE = registerDurableControlItem("stamp_desh_plate", 0, true);
    public static final DeferredItem<Item> STAMP_DESH_WIRE = registerDurableControlItem("stamp_desh_wire", 0, true);
    public static final DeferredItem<Item> STAMP_DESH_CIRCUIT = registerDurableControlItem("stamp_desh_circuit", 0, true);
    public static final DeferredItem<Item> STAMP_DESH_357 = registerDurableControlItem("stamp_desh_357", 0, false);
    public static final DeferredItem<Item> STAMP_DESH_44 = registerDurableControlItem("stamp_desh_44", 0, false);
    public static final DeferredItem<Item> STAMP_DESH_9 = registerDurableControlItem("stamp_desh_9", 0, false);
    public static final DeferredItem<Item> STAMP_DESH_50 = registerDurableControlItem("stamp_desh_50", 0, false);
    public static final DeferredItem<Item> STAMP_357 = registerDurableControlItem("stamp_357", 512, false);
    public static final DeferredItem<Item> STAMP_44 = registerDurableControlItem("stamp_44", 512, false);
    public static final DeferredItem<Item> STAMP_9 = registerDurableControlItem("stamp_9", 512, false);
    public static final DeferredItem<Item> STAMP_50 = registerDurableControlItem("stamp_50", 512, false);
    public static final DeferredItem<Item> BLADES_ALUMINUM = registerDurableControlItem("blades_aluminum", 24, false);
    public static final DeferredItem<Item> BLADES_GOLD = registerDurableControlItem("blades_gold", 32, false);
    public static final DeferredItem<Item> BLADES_IRON = registerDurableControlItem("blades_iron", 64, false);
    public static final DeferredItem<Item> BLADES_STEEL = registerDurableControlItem("blades_steel", 128, false);
    public static final DeferredItem<Item> BLADES_TITANIUM = registerDurableControlItem("blades_titanium", 96, false);
    public static final DeferredItem<Item> BLADES_ADVANCED_ALLOY = registerDurableControlItem("blades_advanced_alloy", 256, false);
    public static final DeferredItem<Item> BLADES_COMBINE_STEEL = registerDurableControlItem("blades_combine_steel", 1024, false);
    public static final DeferredItem<Item> BLADES_SCHRABIDIUM = registerDurableControlItem("blades_schrabidium", 4096, false);
    public static final DeferredItem<Item> BLADES_DESH = registerDurableControlItem("blades_desh", 0, false);
    public static final DeferredItem<Item> BATTERY_GENERIC = registerBatteryItem("battery_generic", 5_000, 100, 100);
    public static final DeferredItem<Item> BATTERY_RED_CELL = registerBatteryItem("battery_red_cell", 15_000, 100, 100);
    public static final DeferredItem<Item> BATTERY_RED_CELL_6 = registerBatteryItem("battery_red_cell_6", 90_000, 600, 600);
    public static final DeferredItem<Item> BATTERY_RED_CELL_24 = registerBatteryItem("battery_red_cell_24", 360_000, 2_400, 2_400);
    public static final DeferredItem<Item> BATTERY_ADVANCED = registerBatteryItem("battery_advanced", 20_000, 500, 500);
    public static final DeferredItem<Item> BATTERY_ADVANCED_CELL = registerBatteryItem("battery_advanced_cell", 60_000, 500, 500);
    public static final DeferredItem<Item> BATTERY_ADVANCED_CELL_4 = registerBatteryItem("battery_advanced_cell_4", 240_000, 2_000, 2_000);
    public static final DeferredItem<Item> BATTERY_ADVANCED_CELL_12 = registerBatteryItem("battery_advanced_cell_12", 720_000, 6_000, 6_000);
    public static final DeferredItem<Item> BATTERY_LITHIUM = registerBatteryItem("battery_lithium", 250_000, 2_000, 2_000);
    public static final DeferredItem<Item> BATTERY_LITHIUM_CELL = registerBatteryItem("battery_lithium_cell", 750_000, 2_000, 2_000);
    public static final DeferredItem<Item> BATTERY_LITHIUM_CELL_3 = registerBatteryItem("battery_lithium_cell_3", 2_250_000, 6_000, 6_000);
    public static final DeferredItem<Item> BATTERY_LITHIUM_CELL_6 = registerBatteryItem("battery_lithium_cell_6", 4_500_000, 12_000, 12_000);
    public static final DeferredItem<BlockItem> ASPHALT = ITEMS.registerSimpleBlockItem("asphalt", HbmBlocks.ASPHALT);
    public static final DeferredItem<BlockItem> BLOCK_SLAG = ITEMS.registerSimpleBlockItem("block_slag", HbmBlocks.BLOCK_SLAG);
    public static final DeferredItem<BlockItem> STONE_GNEISS = ITEMS.registerSimpleBlockItem("stone_gneiss", HbmBlocks.STONE_GNEISS);
    public static final DeferredItem<BlockItem> STONE_CRACKED = ITEMS.registerSimpleBlockItem("stone_cracked", HbmBlocks.STONE_CRACKED);
    public static final DeferredItem<BlockItem> BASALT = ITEMS.registerSimpleBlockItem("basalt", HbmBlocks.BASALT);
    public static final DeferredItem<BlockItem> BASALT_SMOOTH = ITEMS.registerSimpleBlockItem("basalt_smooth", HbmBlocks.BASALT_SMOOTH);
    public static final DeferredItem<BlockItem> BASALT_BRICK = ITEMS.registerSimpleBlockItem("basalt_brick", HbmBlocks.BASALT_BRICK);
    public static final DeferredItem<BlockItem> BASALT_POLISHED = ITEMS.registerSimpleBlockItem("basalt_polished", HbmBlocks.BASALT_POLISHED);
    public static final DeferredItem<BlockItem> BASALT_TILES = ITEMS.registerSimpleBlockItem("basalt_tiles", HbmBlocks.BASALT_TILES);
    public static final DeferredItem<BlockItem> METEOR_POLISHED = ITEMS.registerSimpleBlockItem("meteor_polished", HbmBlocks.METEOR_POLISHED);
    public static final DeferredItem<BlockItem> METEOR_BRICK = ITEMS.registerSimpleBlockItem("meteor_brick", HbmBlocks.METEOR_BRICK);
    public static final DeferredItem<BlockItem> METEOR_BRICK_MOSSY = ITEMS.registerSimpleBlockItem("meteor_brick_mossy", HbmBlocks.METEOR_BRICK_MOSSY);
    public static final DeferredItem<BlockItem> METEOR_BRICK_CRACKED = ITEMS.registerSimpleBlockItem("meteor_brick_cracked", HbmBlocks.METEOR_BRICK_CRACKED);
    public static final DeferredItem<BlockItem> METEOR_BRICK_CHISELED = ITEMS.registerSimpleBlockItem("meteor_brick_chiseled", HbmBlocks.METEOR_BRICK_CHISELED);
    public static final DeferredItem<BlockItem> BRICK_DUNGEON = ITEMS.registerSimpleBlockItem("brick_dungeon", HbmBlocks.BRICK_DUNGEON);
    public static final DeferredItem<BlockItem> BRICK_DUNGEON_FLAT = ITEMS.registerSimpleBlockItem("brick_dungeon_flat", HbmBlocks.BRICK_DUNGEON_FLAT);
    public static final DeferredItem<BlockItem> BRICK_DUNGEON_TILE = ITEMS.registerSimpleBlockItem("brick_dungeon_tile", HbmBlocks.BRICK_DUNGEON_TILE);
    public static final DeferredItem<BlockItem> BRICK_DUNGEON_CIRCLE = ITEMS.registerSimpleBlockItem("brick_dungeon_circle", HbmBlocks.BRICK_DUNGEON_CIRCLE);
    public static final DeferredItem<BlockItem> MUFFLER = ITEMS.registerSimpleBlockItem("muffler", HbmBlocks.MUFFLER);
    public static final DeferredItem<BlockItem> REINFORCED_GLASS = ITEMS.registerSimpleBlockItem("reinforced_glass", HbmBlocks.REINFORCED_GLASS);
    public static final DeferredItem<BlockItem> CRATE_IRON = ITEMS.registerSimpleBlockItem("crate_iron", HbmBlocks.CRATE_IRON);
    public static final DeferredItem<BlockItem> CRATE_STEEL = ITEMS.registerSimpleBlockItem("crate_steel", HbmBlocks.CRATE_STEEL);
    public static final DeferredItem<BlockItem> CRATE_DESH = ITEMS.registerSimpleBlockItem("crate_desh", HbmBlocks.CRATE_DESH);
    public static final DeferredItem<BlockItem> SAFE = ITEMS.registerSimpleBlockItem("safe", HbmBlocks.SAFE);
    public static final DeferredItem<BlockItem> MACHINE_PRESS = ITEMS.registerSimpleBlockItem("machine_press", HbmBlocks.MACHINE_PRESS);
    public static final DeferredItem<BlockItem> MACHINE_EPRESS = ITEMS.registerSimpleBlockItem("machine_epress", HbmBlocks.MACHINE_EPRESS);
    public static final DeferredItem<BlockItem> MACHINE_ELECTRIC_FURNACE = ITEMS.registerSimpleBlockItem("machine_electric_furnace_off", HbmBlocks.MACHINE_ELECTRIC_FURNACE);
    public static final DeferredItem<BlockItem> MACHINE_TRANSFORMER = ITEMS.registerSimpleBlockItem("machine_transformer", HbmBlocks.MACHINE_TRANSFORMER);
    public static final DeferredItem<BlockItem> MACHINE_TRANSFORMER_20 = ITEMS.registerSimpleBlockItem("machine_transformer_20", HbmBlocks.MACHINE_TRANSFORMER_20);
    public static final DeferredItem<BlockItem> MACHINE_TRANSFORMER_DNT = ITEMS.registerSimpleBlockItem("machine_transformer_dnt", HbmBlocks.MACHINE_TRANSFORMER_DNT);
    public static final DeferredItem<BlockItem> MACHINE_TRANSFORMER_DNT_20 = ITEMS.registerSimpleBlockItem("machine_transformer_dnt_20", HbmBlocks.MACHINE_TRANSFORMER_DNT_20);
    public static final DeferredItem<BlockItem> MACHINE_BATTERY_POTATO = ITEMS.registerSimpleBlockItem("machine_battery_potato", HbmBlocks.MACHINE_BATTERY_POTATO);
    public static final DeferredItem<BlockItem> MACHINE_BATTERY = ITEMS.registerSimpleBlockItem("machine_battery", HbmBlocks.MACHINE_BATTERY);
    public static final DeferredItem<BlockItem> MACHINE_LITHIUM_BATTERY = ITEMS.registerSimpleBlockItem("machine_lithium_battery", HbmBlocks.MACHINE_LITHIUM_BATTERY);
    public static final DeferredItem<BlockItem> MACHINE_DESH_BATTERY = ITEMS.registerSimpleBlockItem("machine_desh_battery", HbmBlocks.MACHINE_DESH_BATTERY);
    public static final DeferredItem<BlockItem> MACHINE_SATURNITE_BATTERY = ITEMS.registerSimpleBlockItem("machine_saturnite_battery", HbmBlocks.MACHINE_SATURNITE_BATTERY);
    public static final DeferredItem<BlockItem> MACHINE_SCHRABIDIUM_BATTERY = ITEMS.registerSimpleBlockItem("machine_schrabidium_battery", HbmBlocks.MACHINE_SCHRABIDIUM_BATTERY);
    public static final DeferredItem<BlockItem> MACHINE_EUPHEMIUM_BATTERY = ITEMS.registerSimpleBlockItem("machine_euphemium_battery", HbmBlocks.MACHINE_EUPHEMIUM_BATTERY);
    public static final DeferredItem<BlockItem> MACHINE_RADSPICE_BATTERY = ITEMS.registerSimpleBlockItem("machine_radspice_battery", HbmBlocks.MACHINE_RADSPICE_BATTERY);
    public static final DeferredItem<BlockItem> MACHINE_DINEUTRONIUM_BATTERY = ITEMS.registerSimpleBlockItem("machine_dineutronium_battery", HbmBlocks.MACHINE_DINEUTRONIUM_BATTERY);
    public static final DeferredItem<BlockItem> MACHINE_ELECTRONIUM_BATTERY = ITEMS.registerSimpleBlockItem("machine_electronium_battery", HbmBlocks.MACHINE_ELECTRONIUM_BATTERY);
    public static final DeferredItem<BlockItem> RED_WIRE_COATED = ITEMS.registerSimpleBlockItem("red_wire_coated", HbmBlocks.RED_WIRE_COATED);
    public static final DeferredItem<BlockItem> RED_WIRE_SEALED = ITEMS.registerSimpleBlockItem("red_wire_sealed", HbmBlocks.RED_WIRE_SEALED);
    public static final DeferredItem<BlockItem> RED_CABLE = ITEMS.registerSimpleBlockItem("red_cable", HbmBlocks.RED_CABLE);
    public static final DeferredItem<BlockItem> CABLE_SWITCH = ITEMS.registerSimpleBlockItem("cable_switch", HbmBlocks.CABLE_SWITCH);
    public static final DeferredItem<BlockItem> CABLE_DETECTOR = ITEMS.registerSimpleBlockItem("cable_detector", HbmBlocks.CABLE_DETECTOR);
    public static final DeferredItem<BlockItem> CABLE_DIODE = ITEMS.registerSimpleBlockItem("cable_diode", HbmBlocks.CABLE_DIODE);
    public static final DeferredItem<BlockItem> RED_CABLE_GAUGE = ITEMS.registerSimpleBlockItem("red_cable_gauge", HbmBlocks.RED_CABLE_GAUGE);
    public static final DeferredItem<BlockItem> RED_CONNECTOR = ITEMS.registerSimpleBlockItem("red_connector", HbmBlocks.RED_CONNECTOR);
    public static final DeferredItem<BlockItem> FLUID_DUCT_MK2 = ITEMS.registerSimpleBlockItem("fluid_duct_mk2", HbmBlocks.FLUID_DUCT_MK2);
    public static final DeferredItem<BlockItem> FLUID_DUCT_SOLID = ITEMS.registerSimpleBlockItem("fluid_duct_solid", HbmBlocks.FLUID_DUCT_SOLID);
    public static final DeferredItem<BlockItem> FLUID_DUCT_SOLID_SEALED = ITEMS.registerSimpleBlockItem("fluid_duct_solid_sealed", HbmBlocks.FLUID_DUCT_SOLID_SEALED);
    public static final DeferredItem<BlockItem> ANVIL_IRON = ITEMS.registerSimpleBlockItem("anvil_iron", HbmBlocks.ANVIL_IRON);
    public static final DeferredItem<BlockItem> ANVIL_LEAD = ITEMS.registerSimpleBlockItem("anvil_lead", HbmBlocks.ANVIL_LEAD);
    public static final DeferredItem<BlockItem> ANVIL_STEEL = ITEMS.registerSimpleBlockItem("anvil_steel", HbmBlocks.ANVIL_STEEL);
    public static final DeferredItem<BlockItem> ANVIL_METEORITE = ITEMS.registerSimpleBlockItem("anvil_meteorite", HbmBlocks.ANVIL_METEORITE);
    public static final DeferredItem<BlockItem> ANVIL_STARMETAL = ITEMS.registerSimpleBlockItem("anvil_starmetal", HbmBlocks.ANVIL_STARMETAL);
    public static final DeferredItem<BlockItem> ANVIL_FERROURANIUM = ITEMS.registerSimpleBlockItem("anvil_ferrouranium", HbmBlocks.ANVIL_FERROURANIUM);
    public static final DeferredItem<BlockItem> ANVIL_BISMUTH = ITEMS.registerSimpleBlockItem("anvil_bismuth", HbmBlocks.ANVIL_BISMUTH);
    public static final DeferredItem<BlockItem> ANVIL_SCHRABIDATE = ITEMS.registerSimpleBlockItem("anvil_schrabidate", HbmBlocks.ANVIL_SCHRABIDATE);
    public static final DeferredItem<BlockItem> ANVIL_DNT = ITEMS.registerSimpleBlockItem("anvil_dnt", HbmBlocks.ANVIL_DNT);
    public static final DeferredItem<BlockItem> ANVIL_OSMIRIDIUM = ITEMS.registerSimpleBlockItem("anvil_osmiridium", HbmBlocks.ANVIL_OSMIRIDIUM);
    public static final DeferredItem<BlockItem> ANVIL_MURKY = ITEMS.registerSimpleBlockItem("anvil_murky", HbmBlocks.ANVIL_MURKY);
    public static final DeferredItem<BlockItem> MACHINE_DIFURNACE = ITEMS.registerSimpleBlockItem("machine_difurnace_off", HbmBlocks.MACHINE_DIFURNACE);
    public static final DeferredItem<BlockItem> MACHINE_DIFURNACE_EXT = ITEMS.registerSimpleBlockItem("machine_difurnace_ext", HbmBlocks.MACHINE_DIFURNACE_EXT);
    public static final DeferredItem<BlockItem> STEEL_GRATE = ITEMS.registerSimpleBlockItem("steel_grate", HbmBlocks.STEEL_GRATE);
    public static final DeferredItem<BlockItem> STEEL_BEAM = ITEMS.registerSimpleBlockItem("steel_beam", HbmBlocks.STEEL_BEAM);
    public static final DeferredItem<BlockItem> STEEL_SCAFFOLD = ITEMS.registerSimpleBlockItem("steel_scaffold", HbmBlocks.STEEL_SCAFFOLD);
    public static final DeferredItem<BlockItem> MACHINE_ASSEMBLER = ITEMS.registerSimpleBlockItem("machine_assembler", HbmBlocks.MACHINE_ASSEMBLER);
    public static final DeferredItem<AssemblyTemplateItem> ASSEMBLY_TEMPLATE = ITEMS.register("assembly_template", () -> new AssemblyTemplateItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> MACHINE_CHEMPLANT = ITEMS.registerSimpleBlockItem("machine_chemplant", HbmBlocks.MACHINE_CHEMPLANT);
    public static final DeferredItem<BlockItem> MACHINE_CENTRIFUGE = ITEMS.registerSimpleBlockItem("machine_centrifuge", HbmBlocks.MACHINE_CENTRIFUGE);
    public static final DeferredItem<BlockItem> MACHINE_GASCENT = ITEMS.registerSimpleBlockItem("machine_gascent", HbmBlocks.MACHINE_GASCENT);
    public static final DeferredItem<BlockItem> MACHINE_SOLDERING_STATION = ITEMS.registerSimpleBlockItem("machine_soldering_station", HbmBlocks.MACHINE_SOLDERING_STATION);
    public static final DeferredItem<BlockItem> MACHINE_CRYSTALLIZER = ITEMS.registerSimpleBlockItem("machine_crystallizer", HbmBlocks.MACHINE_CRYSTALLIZER);
    public static final DeferredItem<BlockItem> MACHINE_CYCLOTRON = ITEMS.registerSimpleBlockItem("machine_cyclotron", HbmBlocks.MACHINE_CYCLOTRON);
    public static final DeferredItem<BlockItem> MACHINE_TRANSMUTATOR = ITEMS.registerSimpleBlockItem("machine_schrabidium_transmutator", HbmBlocks.MACHINE_TRANSMUTATOR);
    public static final DeferredItem<BlockItem> MACHINE_REACTOR = ITEMS.registerSimpleBlockItem("machine_reactor", HbmBlocks.MACHINE_REACTOR);
    public static final DeferredItem<BlockItem> MACHINE_WASTE_DRUM = ITEMS.registerSimpleBlockItem("machine_waste_drum", HbmBlocks.MACHINE_WASTE_DRUM);
    public static final DeferredItem<BlockItem> MACHINE_STORAGE_DRUM = ITEMS.registerSimpleBlockItem("machine_storage_drum", HbmBlocks.MACHINE_STORAGE_DRUM);
    public static final DeferredItem<BlockItem> MACHINE_SILEX = ITEMS.registerSimpleBlockItem("machine_silex", HbmBlocks.MACHINE_SILEX);
    public static final DeferredItem<BlockItem> MACHINE_FEL = ITEMS.registerSimpleBlockItem("machine_fel", HbmBlocks.MACHINE_FEL);
    public static final DeferredItem<BlockItem> HEAT_BOILER = ITEMS.registerSimpleBlockItem("heat_boiler", HbmBlocks.HEAT_BOILER);
    public static final DeferredItem<BlockItem> MACHINE_TURBINE = ITEMS.registerSimpleBlockItem("machine_turbine", HbmBlocks.MACHINE_TURBINE);
    public static final DeferredItem<BlockItem> MACHINE_LARGE_TURBINE = ITEMS.registerSimpleBlockItem("machine_large_turbine", HbmBlocks.MACHINE_LARGE_TURBINE);
    public static final DeferredItem<BlockItem> MACHINE_CHUNGUS = ITEMS.registerSimpleBlockItem("machine_chungus", HbmBlocks.MACHINE_CHUNGUS);
    public static final DeferredItem<BlockItem> MACHINE_CONDENSER = ITEMS.registerSimpleBlockItem("machine_condenser", HbmBlocks.MACHINE_CONDENSER);
    public static final DeferredItem<BlockItem> MACHINE_CONDENSER_POWERED = ITEMS.registerSimpleBlockItem("machine_condenser_powered", HbmBlocks.MACHINE_CONDENSER_POWERED);
    public static final DeferredItem<BlockItem> MACHINE_TOWER_SMALL = ITEMS.registerSimpleBlockItem("machine_tower_small", HbmBlocks.MACHINE_TOWER_SMALL);
    public static final DeferredItem<BlockItem> MACHINE_TOWER_LARGE = ITEMS.registerSimpleBlockItem("machine_tower_large", HbmBlocks.MACHINE_TOWER_LARGE);
    public static final DeferredItem<BlockItem> MACHINE_FLUIDTANK = ITEMS.registerSimpleBlockItem("machine_fluidtank", HbmBlocks.MACHINE_FLUIDTANK);
    public static final DeferredItem<BlockItem> MACHINE_COAL = ITEMS.registerSimpleBlockItem("machine_coal_off", HbmBlocks.MACHINE_COAL);
    public static final DeferredItem<BlockItem> MACHINE_DIESEL = ITEMS.registerSimpleBlockItem("machine_diesel", HbmBlocks.MACHINE_DIESEL);
    public static final DeferredItem<BlockItem> MACHINE_SELENIUM = ITEMS.registerSimpleBlockItem("machine_selenium", HbmBlocks.MACHINE_SELENIUM);
    public static final DeferredItem<BlockItem> MACHINE_RTG_GREY = ITEMS.registerSimpleBlockItem("machine_rtg_grey", HbmBlocks.MACHINE_RTG_GREY);
    public static final DeferredItem<BlockItem> MACHINE_RTG_FURNACE = ITEMS.registerSimpleBlockItem("machine_rtg_furnace_off", HbmBlocks.MACHINE_RTG_FURNACE);
    public static final DeferredItem<BlockItem> MACHINE_BOILER_RTG = ITEMS.registerSimpleBlockItem("machine_boiler_rtg_off", HbmBlocks.MACHINE_BOILER_RTG);
    public static final DeferredItem<BlockItem> MACHINE_AMGEN = ITEMS.registerSimpleBlockItem("machine_amgen", HbmBlocks.MACHINE_AMGEN);
    public static final DeferredItem<BlockItem> MACHINE_GEO = ITEMS.registerSimpleBlockItem("machine_geo", HbmBlocks.MACHINE_GEO);
    public static final DeferredItem<BlockItem> MACHINE_MINIRTG = ITEMS.registerSimpleBlockItem("machine_minirtg", HbmBlocks.MACHINE_MINIRTG);
    public static final DeferredItem<BlockItem> MACHINE_RTG = ITEMS.registerSimpleBlockItem("machine_rtg", HbmBlocks.MACHINE_RTG);
    public static final DeferredItem<BlockItem> RTG_POLONIUM = ITEMS.registerSimpleBlockItem("rtg_polonium", HbmBlocks.RTG_POLONIUM);
    public static final DeferredItem<BlockItem> MACHINE_VACUUM_DISTILL = ITEMS.registerSimpleBlockItem("machine_vacuum_distill", HbmBlocks.MACHINE_VACUUM_DISTILL);
    public static final DeferredItem<BlockItem> MACHINE_CATALYTIC_REFORMER = ITEMS.registerSimpleBlockItem("machine_catalytic_reformer", HbmBlocks.MACHINE_CATALYTIC_REFORMER);
    public static final DeferredItem<BlockItem> MACHINE_HYDROTREATER = ITEMS.registerSimpleBlockItem("machine_hydrotreater", HbmBlocks.MACHINE_HYDROTREATER);
    public static final DeferredItem<BlockItem> MACHINE_COKER = ITEMS.registerSimpleBlockItem("machine_coker", HbmBlocks.MACHINE_COKER);
    public static final DeferredItem<BlockItem> FURNACE_COMBINATION = ITEMS.registerSimpleBlockItem("furnace_combination", HbmBlocks.FURNACE_COMBINATION);
    public static final DeferredItem<BlockItem> STRUCT_ITER_CORE = ITEMS.registerSimpleBlockItem("struct_iter_core", HbmBlocks.STRUCT_ITER_CORE);
    public static final DeferredItem<BlockItem> STRUCT_PLASMA_CORE = ITEMS.registerSimpleBlockItem("struct_plasma_core", HbmBlocks.STRUCT_PLASMA_CORE);
    public static final DeferredItem<BlockItem> FUSION_CONDUCTOR = ITEMS.registerSimpleBlockItem("fusion_conductor", HbmBlocks.FUSION_CONDUCTOR);
    public static final DeferredItem<BlockItem> FUSION_CENTER = ITEMS.registerSimpleBlockItem("fusion_center", HbmBlocks.FUSION_CENTER);
    public static final DeferredItem<BlockItem> FUSION_MOTOR = ITEMS.registerSimpleBlockItem("fusion_motor", HbmBlocks.FUSION_MOTOR);
    public static final DeferredItem<BlockItem> FUSION_HEATER = ITEMS.registerSimpleBlockItem("fusion_heater", HbmBlocks.FUSION_HEATER);
    public static final DeferredItem<BlockItem> ITER = ITEMS.registerSimpleBlockItem("iter", HbmBlocks.ITER);
    public static final DeferredItem<BlockItem> PLASMA_HEATER = ITEMS.registerSimpleBlockItem("plasma_heater", HbmBlocks.PLASMA_HEATER);
    public static final List<DeferredItem<BlockItem>> DECO_PIPES = HbmBlocks.DECO_PIPES.stream().map(ITEMS::registerSimpleBlockItem).toList();
    public static final DeferredItem<BlockItem> DFC_CORE = ITEMS.registerSimpleBlockItem("dfc_core", HbmBlocks.DFC_CORE);
    public static final DeferredItem<BlockItem> DFC_EMITTER = ITEMS.registerSimpleBlockItem("dfc_emitter", HbmBlocks.DFC_EMITTER);
    public static final DeferredItem<BlockItem> DFC_INJECTOR = ITEMS.registerSimpleBlockItem("dfc_injector", HbmBlocks.DFC_INJECTOR);
    public static final DeferredItem<BlockItem> DFC_RECEIVER = ITEMS.registerSimpleBlockItem("dfc_receiver", HbmBlocks.DFC_RECEIVER);
    public static final DeferredItem<BlockItem> DFC_STABILIZER = ITEMS.registerSimpleBlockItem("dfc_stabilizer", HbmBlocks.DFC_STABILIZER);
    public static final DeferredItem<BlockItem> CRATE_TUNGSTEN = ITEMS.registerSimpleBlockItem("crate_tungsten", HbmBlocks.CRATE_TUNGSTEN);
    public static final DeferredItem<BlockItem> HADRON_CORE = ITEMS.registerSimpleBlockItem("hadron_core", HbmBlocks.HADRON_CORE);
    public static final DeferredItem<BlockItem> HADRON_POWER = ITEMS.registerSimpleBlockItem("hadron_power", HbmBlocks.HADRON_POWER);
    public static final DeferredItem<BlockItem> HADRON_DIODE = ITEMS.registerSimpleBlockItem("hadron_diode", HbmBlocks.HADRON_DIODE);
    public static final DeferredItem<BlockItem> HADRON_ACCESS = ITEMS.registerSimpleBlockItem("hadron_access", HbmBlocks.HADRON_ACCESS);
    public static final DeferredItem<BlockItem> FWATZ_CORE = ITEMS.registerSimpleBlockItem("fwatz_core", HbmBlocks.FWATZ_CORE);
    public static final DeferredItem<BlockItem> FWATZ_HATCH = ITEMS.registerSimpleBlockItem("fwatz_hatch", HbmBlocks.FWATZ_HATCH);
    public static final DeferredItem<BlockItem> FWATZ_COOLER = ITEMS.registerSimpleBlockItem("fwatz_cooler", HbmBlocks.FWATZ_COOLER);
    public static final DeferredItem<BlockItem> FWATZ_CONDUCTOR = ITEMS.registerSimpleBlockItem("fwatz_conductor", HbmBlocks.FWATZ_CONDUCTOR);
    public static final DeferredItem<BlockItem> FWATZ_PLASMA = ITEMS.registerSimpleBlockItem("fwatz_plasma", HbmBlocks.FWATZ_PLASMA);
    public static final DeferredItem<BlockItem> NTM_DIRT = ITEMS.registerSimpleBlockItem("ntm_dirt", HbmBlocks.NTM_DIRT);
    public static final DeferredItem<BlockItem> MACHINE_TELEPORTER = ITEMS.registerSimpleBlockItem("machine_teleporter", HbmBlocks.MACHINE_TELEPORTER);
    public static final DeferredItem<Item> RED_PYLON = ITEMS.register("red_pylon", () -> new MeshBlockItem(HbmBlocks.RED_PYLON.get(), new Item.Properties()));
    public static final DeferredItem<Item> RED_PYLON_LARGE = ITEMS.register("red_pylon_large", () -> new MeshBlockItem(HbmBlocks.RED_PYLON_LARGE.get(), new Item.Properties()));
    public static final DeferredItem<Item> SUBSTATION = ITEMS.register("substation", () -> new MeshBlockItem(HbmBlocks.SUBSTATION.get(), new Item.Properties()));
    public static final DeferredItem<Item> MACHINE_SOLAR_BOILER = ITEMS.register("machine_solar_boiler", () -> new MeshBlockItem(HbmBlocks.MACHINE_SOLAR_BOILER.get(), new Item.Properties()));
    public static final DeferredItem<Item> SOLAR_MIRROR = ITEMS.register("solar_mirror", () -> new MeshBlockItem(HbmBlocks.SOLAR_MIRROR.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> STRUCT_WATZ_CORE = ITEMS.registerSimpleBlockItem("struct_watz_core", HbmBlocks.STRUCT_WATZ_CORE);
    public static final DeferredItem<BlockItem> WATZ_CASING = ITEMS.registerSimpleBlockItem("watz_casing", HbmBlocks.WATZ_CASING);
    public static final DeferredItem<BlockItem> WATZ_CASING_TOOLED = ITEMS.registerSimpleBlockItem("watz_casing_tooled", HbmBlocks.WATZ_CASING_TOOLED);
    public static final DeferredItem<Item> WATZ = ITEMS.register("watz", () -> new MeshBlockItem(HbmBlocks.WATZ.get(), new Item.Properties()));
    public static final DeferredItem<Item> WATZ_PUMP = ITEMS.register("watz_pump", () -> new MeshBlockItem(HbmBlocks.WATZ_PUMP.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> CLUSTER_IRON = ITEMS.registerSimpleBlockItem("cluster_iron", HbmBlocks.CLUSTER_IRON);
    public static final DeferredItem<BlockItem> CLUSTER_TITANIUM = ITEMS.registerSimpleBlockItem("cluster_titanium", HbmBlocks.CLUSTER_TITANIUM);
    public static final DeferredItem<BlockItem> CLUSTER_ALUMINIUM = ITEMS.registerSimpleBlockItem("cluster_aluminium", HbmBlocks.CLUSTER_ALUMINIUM);
    public static final DeferredItem<BlockItem> CLUSTER_COPPER = ITEMS.registerSimpleBlockItem("cluster_copper", HbmBlocks.CLUSTER_COPPER);
    public static final DeferredItem<BlockItem> CLUSTER_DEPTH_IRON = ITEMS.registerSimpleBlockItem("cluster_depth_iron", HbmBlocks.CLUSTER_DEPTH_IRON);
    public static final DeferredItem<BlockItem> CLUSTER_DEPTH_TITANIUM = ITEMS.registerSimpleBlockItem("cluster_depth_titanium", HbmBlocks.CLUSTER_DEPTH_TITANIUM);
    public static final DeferredItem<BlockItem> CLUSTER_DEPTH_TUNGSTEN = ITEMS.registerSimpleBlockItem("cluster_depth_tungsten", HbmBlocks.CLUSTER_DEPTH_TUNGSTEN);
    public static final DeferredItem<BlockItem> ORE_DEPTH_CINNEBAR = ITEMS.registerSimpleBlockItem("ore_depth_cinnebar", HbmBlocks.ORE_DEPTH_CINNEBAR);
    public static final DeferredItem<BlockItem> ORE_DEPTH_ZIRCONIUM = ITEMS.registerSimpleBlockItem("ore_depth_zirconium", HbmBlocks.ORE_DEPTH_ZIRCONIUM);
    public static final DeferredItem<BlockItem> ORE_DEPTH_BORAX = ITEMS.registerSimpleBlockItem("ore_depth_borax", HbmBlocks.ORE_DEPTH_BORAX);
    public static final DeferredItem<BlockItem> ORE_DEPTH_NETHER_NEODYMIUM = ITEMS.registerSimpleBlockItem("ore_depth_nether_neodymium", HbmBlocks.ORE_DEPTH_NETHER_NEODYMIUM);
    public static final DeferredItem<BlockItem> ORE_DEPTH_NETHER_NITAN = ITEMS.registerSimpleBlockItem("ore_depth_nether_nitan", HbmBlocks.ORE_DEPTH_NETHER_NITAN);
    public static final DeferredItem<BlockItem> ORE_NETHER_COAL = ITEMS.registerSimpleBlockItem("ore_nether_coal", HbmBlocks.ORE_NETHER_COAL);
    public static final DeferredItem<BlockItem> ORE_NETHER_SMOLDERING = ITEMS.registerSimpleBlockItem("ore_nether_smoldering", HbmBlocks.ORE_NETHER_SMOLDERING);
    public static final DeferredItem<BlockItem> STONE_POROUS = ITEMS.registerSimpleBlockItem("stone_porous", HbmBlocks.STONE_POROUS);
    public static final DeferredItem<BlockItem> BLOCK_LITHIUM = ITEMS.registerSimpleBlockItem("block_lithium", HbmBlocks.BLOCK_LITHIUM);
    public static final DeferredItem<BlockItem> BLOCK_COLTAN = ITEMS.registerSimpleBlockItem("block_coltan", HbmBlocks.BLOCK_COLTAN);
    public static final DeferredItem<BlockItem> BLOCK_WASTE = ITEMS.registerSimpleBlockItem("block_waste", HbmBlocks.BLOCK_WASTE);
    public static final DeferredItem<BlockItem> BLOCK_WASTE_PAINTED = ITEMS.registerSimpleBlockItem("block_waste_painted", HbmBlocks.BLOCK_WASTE_PAINTED);
    public static final DeferredItem<BlockItem> BLOCK_WASTE_VITRIFIED = ITEMS.registerSimpleBlockItem("block_waste_vitrified", HbmBlocks.BLOCK_WASTE_VITRIFIED);
    public static final DeferredItem<BlockItem> RED_BARREL = ITEMS.registerSimpleBlockItem("red_barrel", HbmBlocks.RED_BARREL);
    public static final DeferredItem<BlockItem> PINK_BARREL = ITEMS.registerSimpleBlockItem("pink_barrel", HbmBlocks.PINK_BARREL);
    public static final DeferredItem<BlockItem> LOX_BARREL = ITEMS.registerSimpleBlockItem("lox_barrel", HbmBlocks.LOX_BARREL);
    public static final DeferredItem<BlockItem> TAINT_BARREL = ITEMS.registerSimpleBlockItem("taint_barrel", HbmBlocks.TAINT_BARREL);
    public static final DeferredItem<BlockItem> YELLOW_BARREL = ITEMS.registerSimpleBlockItem("yellow_barrel", HbmBlocks.YELLOW_BARREL);
    public static final DeferredItem<BlockItem> VITRIFIED_BARREL = ITEMS.registerSimpleBlockItem("vitrified_barrel", HbmBlocks.VITRIFIED_BARREL);
    public static final DeferredItem<BlockItem> GAS_RADON = ITEMS.registerSimpleBlockItem("gas_radon", HbmBlocks.GAS_RADON);
    public static final DeferredItem<BlockItem> GAS_RADON_DENSE = ITEMS.registerSimpleBlockItem("gas_radon_dense", HbmBlocks.GAS_RADON_DENSE);
    public static final DeferredItem<BlockItem> GAS_RADON_TOMB = ITEMS.registerSimpleBlockItem("gas_radon_tomb", HbmBlocks.GAS_RADON_TOMB);
    public static final DeferredItem<BlockItem> GAS_MONOXIDE = ITEMS.registerSimpleBlockItem("gas_monoxide", HbmBlocks.GAS_MONOXIDE);
    public static final DeferredItem<BlockItem> GAS_ASBESTOS = ITEMS.registerSimpleBlockItem("gas_asbestos", HbmBlocks.GAS_ASBESTOS);
    public static final DeferredItem<BlockItem> GAS_COAL = ITEMS.registerSimpleBlockItem("gas_coal", HbmBlocks.GAS_COAL);
    public static final DeferredItem<BlockItem> GAS_FLAMMABLE = ITEMS.registerSimpleBlockItem("gas_flammable", HbmBlocks.GAS_FLAMMABLE);
    public static final DeferredItem<BlockItem> GAS_EXPLOSIVE = ITEMS.registerSimpleBlockItem("gas_explosive", HbmBlocks.GAS_EXPLOSIVE);
    public static final DeferredItem<BlockItem> CHLORINE_GAS = ITEMS.registerSimpleBlockItem("chlorine_gas", HbmBlocks.CHLORINE_GAS);
    public static final DeferredItem<BlockItem> VENT_CHLORINE = ITEMS.registerSimpleBlockItem("vent_chlorine", HbmBlocks.VENT_CHLORINE);
    public static final DeferredItem<BlockItem> VENT_CLOUD = ITEMS.registerSimpleBlockItem("vent_cloud", HbmBlocks.VENT_CLOUD);
    public static final DeferredItem<BlockItem> VENT_PINK_CLOUD = ITEMS.registerSimpleBlockItem("vent_pink_cloud", HbmBlocks.VENT_PINK_CLOUD);
    public static final DeferredItem<BlockItem> VENT_CHLORINE_SEAL = ITEMS.registerSimpleBlockItem("vent_chlorine_seal", HbmBlocks.VENT_CHLORINE_SEAL);
    public static final DeferredItem<BlockItem> RESIDUE = ITEMS.registerSimpleBlockItem("residue", HbmBlocks.RESIDUE);
    public static final DeferredItem<BlockItem> GEYSIR_WATER = ITEMS.registerSimpleBlockItem("geysir_water", HbmBlocks.GEYSIR_WATER);
    public static final DeferredItem<BlockItem> GEYSIR_CHLORINE = ITEMS.registerSimpleBlockItem("geysir_chlorine", HbmBlocks.GEYSIR_CHLORINE);
    public static final DeferredItem<BlockItem> GEYSIR_VAPOR = ITEMS.registerSimpleBlockItem("geysir_vapor", HbmBlocks.GEYSIR_VAPOR);
    public static final DeferredItem<BlockItem> GEYSIR_NETHER = ITEMS.registerSimpleBlockItem("geysir_nether", HbmBlocks.GEYSIR_NETHER);
    public static final DeferredItem<BlockItem> ORE_COAL_OIL = ITEMS.registerSimpleBlockItem("ore_coal_oil", HbmBlocks.ORE_COAL_OIL);
    public static final DeferredItem<BlockItem> ORE_COAL_OIL_BURNING = ITEMS.registerSimpleBlockItem("ore_coal_oil_burning", HbmBlocks.ORE_COAL_OIL_BURNING);
    public static final DeferredItem<BlockItem> MINE_AP = ITEMS.registerSimpleBlockItem("mine_ap", HbmBlocks.MINE_AP);
    public static final DeferredItem<BlockItem> MINE_HE = ITEMS.registerSimpleBlockItem("mine_he", HbmBlocks.MINE_HE);
    public static final DeferredItem<BlockItem> MINE_SHRAP = ITEMS.registerSimpleBlockItem("mine_shrap", HbmBlocks.MINE_SHRAP);
    public static final DeferredItem<BlockItem> MINE_FAT = ITEMS.registerSimpleBlockItem("mine_fat", HbmBlocks.MINE_FAT);
    public static final DeferredItem<BlockItem> BARBED_WIRE = ITEMS.registerSimpleBlockItem("barbed_wire", HbmBlocks.BARBED_WIRE);
    public static final DeferredItem<BlockItem> BARBED_WIRE_FIRE = ITEMS.registerSimpleBlockItem("barbed_wire_fire", HbmBlocks.BARBED_WIRE_FIRE);
    public static final DeferredItem<BlockItem> BARBED_WIRE_POISON = ITEMS.registerSimpleBlockItem("barbed_wire_poison", HbmBlocks.BARBED_WIRE_POISON);
    public static final DeferredItem<BlockItem> BARBED_WIRE_ACID = ITEMS.registerSimpleBlockItem("barbed_wire_acid", HbmBlocks.BARBED_WIRE_ACID);
    public static final DeferredItem<BlockItem> BARBED_WIRE_WITHER = ITEMS.registerSimpleBlockItem("barbed_wire_wither", HbmBlocks.BARBED_WIRE_WITHER);
    public static final DeferredItem<BlockItem> BARBED_WIRE_ULTRADEATH = ITEMS.registerSimpleBlockItem("barbed_wire_ultradeath", HbmBlocks.BARBED_WIRE_ULTRADEATH);
    public static final DeferredItem<BlockItem> SPIKES = ITEMS.registerSimpleBlockItem("spikes", HbmBlocks.SPIKES);
    public static final DeferredItem<BlockItem> ABSORBER = ITEMS.registerSimpleBlockItem("absorber", HbmBlocks.ABSORBER);
    public static final DeferredItem<BlockItem> ABSORBER_RED = ITEMS.registerSimpleBlockItem("absorber_red", HbmBlocks.ABSORBER_RED);
    public static final DeferredItem<BlockItem> ABSORBER_GREEN = ITEMS.registerSimpleBlockItem("absorber_green", HbmBlocks.ABSORBER_GREEN);
    public static final DeferredItem<BlockItem> ABSORBER_PINK = ITEMS.registerSimpleBlockItem("absorber_pink", HbmBlocks.ABSORBER_PINK);
    public static final DeferredItem<BlockItem> DECON = ITEMS.registerSimpleBlockItem("decon", HbmBlocks.DECON);
    public static final DeferredItem<BlockItem> DECON_DIGAMMA = ITEMS.registerSimpleBlockItem("decon_digamma", HbmBlocks.DECON_DIGAMMA);
    public static final DeferredItem<BlockItem> RADSENSOR = ITEMS.registerSimpleBlockItem("radsensor", HbmBlocks.RADSENSOR);
    public static final DeferredItem<BlockItem> DET_MINER = ITEMS.registerSimpleBlockItem("det_miner", HbmBlocks.DET_MINER);
    public static final DeferredItem<BlockItem> DET_BALE = ITEMS.registerSimpleBlockItem("det_bale", HbmBlocks.DET_BALE);
    public static final DeferredItem<BlockItem> BLOCK_SEMTEX = ITEMS.registerSimpleBlockItem("block_semtex", HbmBlocks.BLOCK_SEMTEX);
    public static final DeferredItem<BlockItem> THERM_ENDO = ITEMS.registerSimpleBlockItem("therm_endo", HbmBlocks.THERM_ENDO);
    public static final DeferredItem<BlockItem> THERM_EXO = ITEMS.registerSimpleBlockItem("therm_exo", HbmBlocks.THERM_EXO);
    public static final DeferredItem<BlockItem> EMP_BOMB = ITEMS.registerSimpleBlockItem("emp_bomb", HbmBlocks.EMP_BOMB);
    public static final DeferredItem<BlockItem> FLOAT_BOMB = ITEMS.registerSimpleBlockItem("float_bomb", HbmBlocks.FLOAT_BOMB);
    public static final DeferredItem<BlockItem> FLAME_WAR = ITEMS.registerSimpleBlockItem("flame_war", HbmBlocks.FLAME_WAR);
    public static final DeferredItem<BlockItem> BRICK_ASBESTOS_STAIRS = ITEMS.registerSimpleBlockItem("brick_asbestos_stairs", HbmBlocks.BRICK_ASBESTOS_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_ASBESTOS_SLAB = ITEMS.registerSimpleBlockItem("brick_asbestos_slab", HbmBlocks.BRICK_ASBESTOS_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_ASBESTOS_STAIRS = ITEMS.registerSimpleBlockItem("concrete_asbestos_stairs", HbmBlocks.CONCRETE_ASBESTOS_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_ASBESTOS_SLAB = ITEMS.registerSimpleBlockItem("concrete_asbestos_slab", HbmBlocks.CONCRETE_ASBESTOS_SLAB);
    public static final DeferredItem<BlockItem> PINK_LOG = ITEMS.registerSimpleBlockItem("pink_log", HbmBlocks.PINK_LOG);
    public static final DeferredItem<BlockItem> PINK_STAIRS = ITEMS.registerSimpleBlockItem("pink_stairs", HbmBlocks.PINK_STAIRS);
    public static final DeferredItem<BlockItem> PINK_SLAB = ITEMS.registerSimpleBlockItem("pink_slab", HbmBlocks.PINK_SLAB);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_MARKED = ITEMS.registerSimpleBlockItem("brick_concrete_marked", HbmBlocks.BRICK_CONCRETE_MARKED);
    public static final DeferredItem<BlockItem> BARRICADE = ITEMS.registerSimpleBlockItem("barricade", HbmBlocks.BARRICADE);
    public static final DeferredItem<BlockItem> FENCE_METAL = ITEMS.registerSimpleBlockItem("fence_metal", HbmBlocks.FENCE_METAL);
    public static final DeferredItem<BlockItem> DUNGEON_CHAIN = ITEMS.registerSimpleBlockItem("dungeon_chain", HbmBlocks.DUNGEON_CHAIN);
    public static final DeferredItem<BlockItem> LADDER_RED = ITEMS.registerSimpleBlockItem("ladder_red", HbmBlocks.LADDER_RED);
    public static final DeferredItem<BlockItem> LADDER_RED_TOP = ITEMS.registerSimpleBlockItem("ladder_red_top", HbmBlocks.LADDER_RED_TOP);
    public static final DeferredItem<BlockItem> RAILING_NORMAL = ITEMS.registerSimpleBlockItem("railing_normal", HbmBlocks.RAILING_NORMAL);
    public static final DeferredItem<BlockItem> RAILING_BEND = ITEMS.registerSimpleBlockItem("railing_bend", HbmBlocks.RAILING_BEND);
    public static final DeferredItem<BlockItem> RAILING_END_FLOOR = ITEMS.registerSimpleBlockItem("railing_end_floor", HbmBlocks.RAILING_END_FLOOR);
    public static final DeferredItem<BlockItem> RAILING_END_SELF = ITEMS.registerSimpleBlockItem("railing_end_self", HbmBlocks.RAILING_END_SELF);
    public static final DeferredItem<BlockItem> RAILING_END_FLIPPED_FLOOR = ITEMS.registerSimpleBlockItem("railing_end_flipped_floor", HbmBlocks.RAILING_END_FLIPPED_FLOOR);
    public static final DeferredItem<BlockItem> RAILING_END_FLIPPED_SELF = ITEMS.registerSimpleBlockItem("railing_end_flipped_self", HbmBlocks.RAILING_END_FLIPPED_SELF);
    public static final DeferredItem<BlockItem> STEEL_POLES = ITEMS.registerSimpleBlockItem("steel_poles", HbmBlocks.STEEL_POLES);
    public static final DeferredItem<BlockItem> TAPE_RECORDER = ITEMS.registerSimpleBlockItem("tape_recorder", HbmBlocks.TAPE_RECORDER);
    public static final DeferredItem<BlockItem> POLE_SATELLITE_RECEIVER = ITEMS.registerSimpleBlockItem("pole_satellite_receiver", HbmBlocks.POLE_SATELLITE_RECEIVER);
    public static final DeferredItem<BlockItem> POLE_TOP = ITEMS.registerSimpleBlockItem("pole_top", HbmBlocks.POLE_TOP);
    public static final DeferredItem<BlockItem> REINFORCED_LAMP_OFF = ITEMS.registerSimpleBlockItem("reinforced_lamp_off", HbmBlocks.REINFORCED_LAMP_OFF);
    public static final DeferredItem<BlockItem> SMALL_HATCH = ITEMS.registerSimpleBlockItem("small_hatch", HbmBlocks.SMALL_HATCH);
    public static final DeferredItem<BlockItem> SLIDING_SEAL_DOOR = ITEMS.registerSimpleBlockItem("sliding_seal_door", HbmBlocks.SLIDING_SEAL_DOOR);
    public static final DeferredItem<BlockItem> SLIDING_GATE_DOOR = ITEMS.registerSimpleBlockItem("sliding_gate_door", HbmBlocks.SLIDING_GATE_DOOR);
    public static final DeferredItem<BlockItem> QE_CONTAINMENT = ITEMS.registerSimpleBlockItem("qe_containment", HbmBlocks.QE_CONTAINMENT);
    public static final DeferredItem<BlockItem> QE_SLIDING = ITEMS.registerSimpleBlockItem("qe_sliding", HbmBlocks.QE_SLIDING);
    public static final DeferredItem<BlockItem> FIRE_DOOR = ITEMS.registerSimpleBlockItem("fire_door", HbmBlocks.FIRE_DOOR);
    public static final DeferredItem<BlockItem> WATER_DOOR = ITEMS.registerSimpleBlockItem("water_door", HbmBlocks.WATER_DOOR);
    public static final DeferredItem<BlockItem> SECURE_ACCESS_DOOR = ITEMS.registerSimpleBlockItem("secure_access_door", HbmBlocks.SECURE_ACCESS_DOOR);
    public static final DeferredItem<BlockItem> ROUND_AIRLOCK_DOOR = ITEMS.registerSimpleBlockItem("round_airlock_door", HbmBlocks.ROUND_AIRLOCK_DOOR);
    public static final DeferredItem<BlockItem> LARGE_VEHICLE_DOOR = ITEMS.registerSimpleBlockItem("large_vehicle_door", HbmBlocks.LARGE_VEHICLE_DOOR);
    public static final DeferredItem<BlockItem> TRANSITION_SEAL = ITEMS.registerSimpleBlockItem("transition_seal", HbmBlocks.TRANSITION_SEAL);
    public static final DeferredItem<BlockItem> SLIDING_BLAST_DOOR = ITEMS.registerSimpleBlockItem("sliding_blast_door", HbmBlocks.SLIDING_BLAST_DOOR);
    public static final DeferredItem<BlockItem> SLIDING_BLAST_DOOR_2 = ITEMS.registerSimpleBlockItem("sliding_blast_door_2", HbmBlocks.SLIDING_BLAST_DOOR_2);
    public static final DeferredItem<BlockItem> VAULT_DOOR = ITEMS.registerSimpleBlockItem("vault_door", HbmBlocks.VAULT_DOOR);
    public static final DeferredItem<BlockItem> BLAST_DOOR = ITEMS.registerSimpleBlockItem("blast_door", HbmBlocks.BLAST_DOOR);
    public static final DeferredItem<BlockItem> SILO_HATCH = ITEMS.registerSimpleBlockItem("silo_hatch", HbmBlocks.SILO_HATCH);
    public static final DeferredItem<BlockItem> SEAL_CONTROLLER = ITEMS.registerSimpleBlockItem("seal_controller", HbmBlocks.SEAL_CONTROLLER);
    public static final DeferredItem<DoorSkinItem> SLIDING_BLAST_DOOR_SKIN0 = ITEMS.registerItem("sliding_blast_door_skin0", properties -> new DoorSkinItem(properties, 0));
    public static final DeferredItem<DoorSkinItem> SLIDING_BLAST_DOOR_SKIN1 = ITEMS.registerItem("sliding_blast_door_skin1", properties -> new DoorSkinItem(properties, 1));
    public static final DeferredItem<DoorSkinItem> SLIDING_BLAST_DOOR_SKIN2 = ITEMS.registerItem("sliding_blast_door_skin2", properties -> new DoorSkinItem(properties, 2));
    public static final DeferredItem<BlockItem> MACHINE_SATLINKER = ITEMS.registerSimpleBlockItem("machine_satlinker", HbmBlocks.MACHINE_SATLINKER);
    public static final DeferredItem<BlockItem> MACHINE_RADAR = ITEMS.registerSimpleBlockItem("machine_radar", HbmBlocks.MACHINE_RADAR);
    public static final DeferredItem<BlockItem> SAT_DOCK = ITEMS.registerSimpleBlockItem("sat_dock", HbmBlocks.SAT_DOCK);
    public static final DeferredItem<BlockItem> SOYUZ_LAUNCHER = ITEMS.registerSimpleBlockItem("soyuz_launcher", HbmBlocks.SOYUZ_LAUNCHER);
    public static final DeferredItem<BlockItem> STRUCT_SOYUZ_CORE = ITEMS.registerSimpleBlockItem("struct_soyuz_core", HbmBlocks.STRUCT_SOYUZ_CORE);
    public static final DeferredItem<BlockItem> SOYUZ_CAPSULE = ITEMS.registerSimpleBlockItem("soyuz_capsule", HbmBlocks.SOYUZ_CAPSULE);
    public static final DeferredItem<Item> SAT_INTERFACE = registerSatelliteController("sat_interface", SatelliteControllerItem.Kind.MAP);
    public static final DeferredItem<Item> SAT_COORD = registerSatelliteController("sat_coord", SatelliteControllerItem.Kind.COORDINATES);
    public static final DeferredItem<Item> MISSILE_SOYUZ0 = registerSimpleControlItem("missile_soyuz0", properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> MISSILE_SOYUZ1 = registerSimpleControlItem("missile_soyuz1", properties -> properties.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> MISSILE_SOYUZ2 = registerSimpleControlItem("missile_soyuz2", properties -> properties.stacksTo(1).rarity(Rarity.EPIC));
    public static final DeferredItem<BlockItem> MACHINE_REACTOR_SMALL = ITEMS.registerSimpleBlockItem("machine_reactor_small", HbmBlocks.MACHINE_REACTOR_SMALL);
    public static final DeferredItem<BlockItem> REACTOR_ELEMENT = ITEMS.registerSimpleBlockItem("reactor_element", HbmBlocks.REACTOR_ELEMENT);
    public static final DeferredItem<BlockItem> REACTOR_CONTROL = ITEMS.registerSimpleBlockItem("reactor_control", HbmBlocks.REACTOR_CONTROL);
    public static final DeferredItem<BlockItem> REACTOR_CONDUCTOR = ITEMS.registerSimpleBlockItem("reactor_conductor", HbmBlocks.REACTOR_CONDUCTOR);
    public static final DeferredItem<BlockItem> REACTOR_COMPUTER = ITEMS.registerSimpleBlockItem("reactor_computer", HbmBlocks.REACTOR_COMPUTER);
    public static final DeferredItem<BlockItem> REACTOR_HATCH = ITEMS.registerSimpleBlockItem("reactor_hatch", HbmBlocks.REACTOR_HATCH);
    public static final DeferredItem<BlockItem> REACTOR_EJECTOR = ITEMS.registerSimpleBlockItem("reactor_ejector", HbmBlocks.REACTOR_EJECTOR);
    public static final DeferredItem<BlockItem> REACTOR_INSERTER = ITEMS.registerSimpleBlockItem("reactor_inserter", HbmBlocks.REACTOR_INSERTER);
    public static final DeferredItem<BlockItem> MACHINE_CONTROLLER = ITEMS.registerSimpleBlockItem("machine_controller", HbmBlocks.MACHINE_CONTROLLER);
    public static final DeferredItem<BlockItem> FACTORY_TITANIUM_FURNACE = ITEMS.registerSimpleBlockItem("factory_titanium_furnace", HbmBlocks.FACTORY_TITANIUM_FURNACE);
    public static final DeferredItem<BlockItem> FACTORY_TITANIUM_CONDUCTOR = ITEMS.registerSimpleBlockItem("factory_titanium_conductor", HbmBlocks.FACTORY_TITANIUM_CONDUCTOR);
    public static final DeferredItem<BlockItem> FACTORY_TITANIUM_CORE = ITEMS.registerSimpleBlockItem("factory_titanium_core", HbmBlocks.FACTORY_TITANIUM_CORE);
    public static final DeferredItem<BlockItem> FACTORY_ADVANCED_FURNACE = ITEMS.registerSimpleBlockItem("factory_advanced_furnace", HbmBlocks.FACTORY_ADVANCED_FURNACE);
    public static final DeferredItem<BlockItem> FACTORY_ADVANCED_CONDUCTOR = ITEMS.registerSimpleBlockItem("factory_advanced_conductor", HbmBlocks.FACTORY_ADVANCED_CONDUCTOR);
    public static final DeferredItem<BlockItem> FACTORY_ADVANCED_CORE = ITEMS.registerSimpleBlockItem("factory_advanced_core", HbmBlocks.FACTORY_ADVANCED_CORE);
    public static final DeferredItem<BlockItem> METEOR_SPAWNER = ITEMS.registerSimpleBlockItem("meteor_spawner", HbmBlocks.METEOR_SPAWNER);
    public static final DeferredItem<BlockItem> GLOW_SPAWNER = ITEMS.registerSimpleBlockItem("glow_spawner", HbmBlocks.GLOW_SPAWNER);
    public static final DeferredItem<BlockItem> FURNACE_IRON = ITEMS.registerSimpleBlockItem("furnace_iron", HbmBlocks.FURNACE_IRON);
    public static final DeferredItem<BlockItem> FURNACE_STEEL = ITEMS.registerSimpleBlockItem("furnace_steel", HbmBlocks.FURNACE_STEEL);
    public static final DeferredItem<BlockItem> MACHINE_NUKE_FURNACE = ITEMS.registerSimpleBlockItem("machine_nuke_furnace_off", HbmBlocks.MACHINE_NUKE_FURNACE);
    public static final DeferredItem<BlockItem> MACHINE_ARC_FURNACE = ITEMS.registerSimpleBlockItem("machine_arc_furnace_off", HbmBlocks.MACHINE_ARC_FURNACE);
    public static final DeferredItem<BlockItem> MACHINE_MICROWAVE = ITEMS.registerSimpleBlockItem("machine_microwave", HbmBlocks.MACHINE_MICROWAVE);
    public static final DeferredItem<BlockItem> MACHINE_BAT9000 = ITEMS.registerSimpleBlockItem("machine_bat9000", HbmBlocks.MACHINE_BAT9000);
    public static final DeferredItem<BlockItem> MACHINE_ORBUS = ITEMS.registerSimpleBlockItem("machine_orbus", HbmBlocks.MACHINE_ORBUS);
    public static final DeferredItem<BlockItem> MACHINE_TURBOFAN = ITEMS.registerSimpleBlockItem("machine_turbofan", HbmBlocks.MACHINE_TURBOFAN);
    public static final DeferredItem<BlockItem> MACHINE_RADGEN = ITEMS.registerSimpleBlockItem("machine_radgen", HbmBlocks.MACHINE_RADGEN);
    public static final DeferredItem<BlockItem> TESLA = ITEMS.registerSimpleBlockItem("tesla", HbmBlocks.TESLA);
    public static final DeferredItem<BlockItem> NUKE_CUSTOM = ITEMS.registerSimpleBlockItem("nuke_custom", HbmBlocks.NUKE_CUSTOM);
    public static final DeferredItem<BlockItem> NUKE_FSTBMB = ITEMS.registerSimpleBlockItem("nuke_fstbmb", HbmBlocks.NUKE_FSTBMB);
    public static final DeferredItem<BlockItem> BOMB_MULTI = ITEMS.registerSimpleBlockItem("bomb_multi", HbmBlocks.BOMB_MULTI);
    public static final DeferredItem<BlockItem> FIREWORKS = ITEMS.registerSimpleBlockItem("fireworks", HbmBlocks.FIREWORKS);
    public static final DeferredItem<BlockItem> LAMP_DEMON = ITEMS.registerSimpleBlockItem("lamp_demon", HbmBlocks.LAMP_DEMON);
    public static final DeferredItem<BlockItem> SPINNY_LIGHT = ITEMS.registerSimpleBlockItem("spinny_light", HbmBlocks.SPINNY_LIGHT);
    public static final DeferredItem<BlockItem> MACHINE_TELELINKER = ITEMS.registerSimpleBlockItem("machine_telelinker", HbmBlocks.MACHINE_TELELINKER);
    public static final DeferredItem<BlockItem> BRICK_JUNGLE_GLYPH = ITEMS.registerSimpleBlockItem("brick_jungle_glyph", HbmBlocks.BRICK_JUNGLE_GLYPH);
    public static final DeferredItem<BlockItem> BRICK_JUNGLE_TRAP = ITEMS.registerSimpleBlockItem("brick_jungle_trap", HbmBlocks.BRICK_JUNGLE_TRAP);
    public static final DeferredItem<BlockItem> MACHINE_LIQUEFACTOR = ITEMS.registerSimpleBlockItem("machine_liquefactor", HbmBlocks.MACHINE_LIQUEFACTOR);
    public static final DeferredItem<BlockItem> MACHINE_SOLIDIFIER = ITEMS.registerSimpleBlockItem("machine_solidifier", HbmBlocks.MACHINE_SOLIDIFIER);
    public static final DeferredItem<BlockItem> MACHINE_MIXER = ITEMS.registerSimpleBlockItem("machine_mixer", HbmBlocks.MACHINE_MIXER);
    public static final DeferredItem<BlockItem> MACHINE_FRACKING_TOWER = ITEMS.registerSimpleBlockItem("machine_fracking_tower", HbmBlocks.MACHINE_FRACKING_TOWER);
    public static final DeferredItem<BlockItem> MACHINE_ARC_WELDER = ITEMS.registerSimpleBlockItem("machine_arc_welder", HbmBlocks.MACHINE_ARC_WELDER);
    public static final DeferredItem<BlockItem> MACHINE_WELL = ITEMS.registerSimpleBlockItem("machine_well", HbmBlocks.MACHINE_WELL);
    public static final DeferredItem<BlockItem> MACHINE_PUMPJACK = ITEMS.registerSimpleBlockItem("machine_pumpjack", HbmBlocks.MACHINE_PUMPJACK);
    public static final DeferredItem<BlockItem> MACHINE_REFINERY = ITEMS.registerSimpleBlockItem("machine_refinery", HbmBlocks.MACHINE_REFINERY);
    public static final DeferredItem<BlockItem> MACHINE_FRACTION_TOWER = ITEMS.registerSimpleBlockItem("machine_fraction_tower", HbmBlocks.MACHINE_FRACTION_TOWER);
    public static final DeferredItem<BlockItem> FRACTION_SPACER = ITEMS.registerSimpleBlockItem("fraction_spacer", HbmBlocks.FRACTION_SPACER);
    public static final DeferredItem<BlockItem> MACHINE_CATALYTIC_CRACKER = ITEMS.registerSimpleBlockItem("machine_catalytic_cracker", HbmBlocks.MACHINE_CATALYTIC_CRACKER);
    public static final DeferredItem<BlockItem> MACHINE_FLARE = ITEMS.registerSimpleBlockItem("machine_flare", HbmBlocks.MACHINE_FLARE);
    public static final DeferredItem<BlockItem> HEATER_FIREBOX = ITEMS.registerSimpleBlockItem("heater_firebox", HbmBlocks.HEATER_FIREBOX);
    public static final DeferredItem<BlockItem> HEATER_OVEN = ITEMS.registerSimpleBlockItem("heater_oven", HbmBlocks.HEATER_OVEN);
    public static final DeferredItem<BlockItem> HEATER_ELECTRIC = ITEMS.registerSimpleBlockItem("heater_electric", HbmBlocks.HEATER_ELECTRIC);
    public static final DeferredItem<BlockItem> HEATER_OILBURNER = ITEMS.registerSimpleBlockItem("heater_oilburner", HbmBlocks.HEATER_OILBURNER);
    public static final DeferredItem<BlockItem> HEATER_HEATEX = ITEMS.registerSimpleBlockItem("heater_heatex", HbmBlocks.HEATER_HEATEX);
    public static final DeferredItem<BlockItem> HEATER_RT = ITEMS.registerSimpleBlockItem("heater_rt", HbmBlocks.HEATER_RT);
    public static final DeferredItem<BlockItem> MACHINE_CRUCIBLE = ITEMS.registerSimpleBlockItem("machine_crucible", HbmBlocks.MACHINE_CRUCIBLE);
    public static final DeferredItem<BlockItem> FOUNDRY_MOLD = ITEMS.registerSimpleBlockItem("foundry_mold", HbmBlocks.FOUNDRY_MOLD);
    public static final DeferredItem<BlockItem> FOUNDRY_BASIN = ITEMS.registerSimpleBlockItem("foundry_basin", HbmBlocks.FOUNDRY_BASIN);
    public static final DeferredItem<BlockItem> FOUNDRY_CHANNEL = ITEMS.registerSimpleBlockItem("foundry_channel", HbmBlocks.FOUNDRY_CHANNEL);
    public static final DeferredItem<BlockItem> FOUNDRY_OUTLET = ITEMS.registerSimpleBlockItem("foundry_outlet", HbmBlocks.FOUNDRY_OUTLET);
    public static final DeferredItem<CrucibleTemplateItem> CRUCIBLE_TEMPLATE = ITEMS.registerItem("crucible_template", CrucibleTemplateItem::new, new Item.Properties().stacksTo(1));
    /** The creative tab lists it with every material. */
    public static final DeferredItem<ScrapsItem> SCRAPS = ITEMS.registerItem("scraps", ScrapsItem::new);
    public static final DeferredItem<Item> CHEMICAL_DYE_BLACK = registerSimplePartItem("chemical_dye_black");
    public static final DeferredItem<Item> CHEMICAL_DYE_RED = registerSimplePartItem("chemical_dye_red");
    public static final DeferredItem<Item> CHEMICAL_DYE_GREEN = registerSimplePartItem("chemical_dye_green");
    public static final DeferredItem<Item> CHEMICAL_DYE_BROWN = registerSimplePartItem("chemical_dye_brown");
    public static final DeferredItem<Item> CHEMICAL_DYE_BLUE = registerSimplePartItem("chemical_dye_blue");
    public static final DeferredItem<Item> CHEMICAL_DYE_PURPLE = registerSimplePartItem("chemical_dye_purple");
    public static final DeferredItem<Item> CHEMICAL_DYE_CYAN = registerSimplePartItem("chemical_dye_cyan");
    public static final DeferredItem<Item> CHEMICAL_DYE_SILVER = registerSimplePartItem("chemical_dye_silver");
    public static final DeferredItem<Item> CHEMICAL_DYE_GRAY = registerSimplePartItem("chemical_dye_gray");
    public static final DeferredItem<Item> CHEMICAL_DYE_PINK = registerSimplePartItem("chemical_dye_pink");
    public static final DeferredItem<Item> CHEMICAL_DYE_LIME = registerSimplePartItem("chemical_dye_lime");
    public static final DeferredItem<Item> CHEMICAL_DYE_YELLOW = registerSimplePartItem("chemical_dye_yellow");
    public static final DeferredItem<Item> CHEMICAL_DYE_LIGHTBLUE = registerSimplePartItem("chemical_dye_lightblue");
    public static final DeferredItem<Item> CHEMICAL_DYE_MAGENTA = registerSimplePartItem("chemical_dye_magenta");
    public static final DeferredItem<Item> CHEMICAL_DYE_ORANGE = registerSimplePartItem("chemical_dye_orange");
    public static final DeferredItem<Item> CHEMICAL_DYE_WHITE = registerSimplePartItem("chemical_dye_white");
    public static final DeferredItem<BlockItem> MACHINE_BOILER = ITEMS.registerSimpleBlockItem("machine_boiler_off", HbmBlocks.MACHINE_BOILER);
    public static final DeferredItem<BlockItem> MACHINE_BOILER_ELECTRIC = ITEMS.registerSimpleBlockItem("machine_boiler_electric_off", HbmBlocks.MACHINE_BOILER_ELECTRIC);
    public static final DeferredItem<BlockItem> OIL_PIPE = ITEMS.registerSimpleBlockItem("oil_pipe", HbmBlocks.OIL_PIPE);
    public static final DeferredItem<ChemistryTemplateItem> CHEMISTRY_TEMPLATE = ITEMS.register("chemistry_template", () -> new ChemistryTemplateItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<TemplateFolderItem> TEMPLATE_FOLDER = ITEMS.register("template_folder", () -> new TemplateFolderItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<BlockItem> MACHINE_SHREDDER = ITEMS.registerSimpleBlockItem("machine_shredder", HbmBlocks.MACHINE_SHREDDER);
    public static final DeferredItem<BlockItem> PRESS_PREHEATER = ITEMS.registerSimpleBlockItem("press_preheater", HbmBlocks.PRESS_PREHEATER);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE = ITEMS.registerSimpleBlockItem("brick_concrete", HbmBlocks.BRICK_CONCRETE);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_STAIRS = ITEMS.registerSimpleBlockItem("brick_concrete_stairs", HbmBlocks.BRICK_CONCRETE_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_SLAB = ITEMS.registerSimpleBlockItem("brick_concrete_slab", HbmBlocks.BRICK_CONCRETE_SLAB);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_MOSSY = ITEMS.registerSimpleBlockItem("brick_concrete_mossy", HbmBlocks.BRICK_CONCRETE_MOSSY);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_MOSSY_STAIRS = ITEMS.registerSimpleBlockItem("brick_concrete_mossy_stairs", HbmBlocks.BRICK_CONCRETE_MOSSY_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_MOSSY_SLAB = ITEMS.registerSimpleBlockItem("brick_concrete_mossy_slab", HbmBlocks.BRICK_CONCRETE_MOSSY_SLAB);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_CRACKED = ITEMS.registerSimpleBlockItem("brick_concrete_cracked", HbmBlocks.BRICK_CONCRETE_CRACKED);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_CRACKED_STAIRS = ITEMS.registerSimpleBlockItem("brick_concrete_cracked_stairs", HbmBlocks.BRICK_CONCRETE_CRACKED_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_CRACKED_SLAB = ITEMS.registerSimpleBlockItem("brick_concrete_cracked_slab", HbmBlocks.BRICK_CONCRETE_CRACKED_SLAB);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_BROKEN = ITEMS.registerSimpleBlockItem("brick_concrete_broken", HbmBlocks.BRICK_CONCRETE_BROKEN);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_BROKEN_STAIRS = ITEMS.registerSimpleBlockItem("brick_concrete_broken_stairs", HbmBlocks.BRICK_CONCRETE_BROKEN_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_CONCRETE_BROKEN_SLAB = ITEMS.registerSimpleBlockItem("brick_concrete_broken_slab", HbmBlocks.BRICK_CONCRETE_BROKEN_SLAB);
    public static final DeferredItem<BlockItem> REINFORCED_BRICK = ITEMS.registerSimpleBlockItem("reinforced_brick", HbmBlocks.REINFORCED_BRICK);
    public static final DeferredItem<BlockItem> REINFORCED_BRICK_STAIRS = ITEMS.registerSimpleBlockItem("reinforced_brick_stairs", HbmBlocks.REINFORCED_BRICK_STAIRS);
    public static final DeferredItem<BlockItem> REINFORCED_BRICK_SLAB = ITEMS.registerSimpleBlockItem("reinforced_brick_slab", HbmBlocks.REINFORCED_BRICK_SLAB);
    public static final DeferredItem<BlockItem> BRICK_COMPOUND = ITEMS.registerSimpleBlockItem("brick_compound", HbmBlocks.BRICK_COMPOUND);
    public static final DeferredItem<BlockItem> BRICK_COMPOUND_STAIRS = ITEMS.registerSimpleBlockItem("brick_compound_stairs", HbmBlocks.BRICK_COMPOUND_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_COMPOUND_SLAB = ITEMS.registerSimpleBlockItem("brick_compound_slab", HbmBlocks.BRICK_COMPOUND_SLAB);
    public static final DeferredItem<BlockItem> BRICK_FIRE = ITEMS.registerSimpleBlockItem("brick_fire", HbmBlocks.BRICK_FIRE);
    public static final DeferredItem<BlockItem> BRICK_FIRE_STAIRS = ITEMS.registerSimpleBlockItem("brick_fire_stairs", HbmBlocks.BRICK_FIRE_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_FIRE_SLAB = ITEMS.registerSimpleBlockItem("brick_fire_slab", HbmBlocks.BRICK_FIRE_SLAB);
    public static final DeferredItem<BlockItem> BRICK_LIGHT = ITEMS.registerSimpleBlockItem("brick_light", HbmBlocks.BRICK_LIGHT);
    public static final DeferredItem<BlockItem> BRICK_LIGHT_STAIRS = ITEMS.registerSimpleBlockItem("brick_light_stairs", HbmBlocks.BRICK_LIGHT_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_LIGHT_SLAB = ITEMS.registerSimpleBlockItem("brick_light_slab", HbmBlocks.BRICK_LIGHT_SLAB);
    public static final DeferredItem<BlockItem> REINFORCED_SAND = ITEMS.registerSimpleBlockItem("reinforced_sand", HbmBlocks.REINFORCED_SAND);
    public static final DeferredItem<BlockItem> REINFORCED_SAND_STAIRS = ITEMS.registerSimpleBlockItem("reinforced_sand_stairs", HbmBlocks.REINFORCED_SAND_STAIRS);
    public static final DeferredItem<BlockItem> REINFORCED_SAND_SLAB = ITEMS.registerSimpleBlockItem("reinforced_sand_slab", HbmBlocks.REINFORCED_SAND_SLAB);
    public static final DeferredItem<BlockItem> BRICK_OBSIDIAN = ITEMS.registerSimpleBlockItem("brick_obsidian", HbmBlocks.BRICK_OBSIDIAN);
    public static final DeferredItem<BlockItem> BRICK_OBSIDIAN_STAIRS = ITEMS.registerSimpleBlockItem("brick_obsidian_stairs", HbmBlocks.BRICK_OBSIDIAN_STAIRS);
    public static final DeferredItem<BlockItem> BRICK_OBSIDIAN_SLAB = ITEMS.registerSimpleBlockItem("brick_obsidian_slab", HbmBlocks.BRICK_OBSIDIAN_SLAB);
    public static final DeferredItem<BlockItem> CMB_BRICK = ITEMS.registerSimpleBlockItem("cmb_brick", HbmBlocks.CMB_BRICK);
    public static final DeferredItem<BlockItem> CMB_BRICK_REINFORCED = ITEMS.registerSimpleBlockItem("cmb_brick_reinforced", HbmBlocks.CMB_BRICK_REINFORCED);
    public static final DeferredItem<BlockItem> CMB_BRICK_REINFORCED_STAIRS = ITEMS.registerSimpleBlockItem("cmb_brick_reinforced_stairs", HbmBlocks.CMB_BRICK_REINFORCED_STAIRS);
    public static final DeferredItem<BlockItem> CMB_BRICK_REINFORCED_SLAB = ITEMS.registerSimpleBlockItem("cmb_brick_reinforced_slab", HbmBlocks.CMB_BRICK_REINFORCED_SLAB);
    public static final DeferredItem<BlockItem> DUCRETE_SMOOTH = ITEMS.registerSimpleBlockItem("ducrete_smooth", HbmBlocks.DUCRETE_SMOOTH);
    public static final DeferredItem<BlockItem> DUCRETE_SMOOTH_STAIRS = ITEMS.registerSimpleBlockItem("ducrete_smooth_stairs", HbmBlocks.DUCRETE_SMOOTH_STAIRS);
    public static final DeferredItem<BlockItem> DUCRETE_SMOOTH_SLAB = ITEMS.registerSimpleBlockItem("ducrete_smooth_slab", HbmBlocks.DUCRETE_SMOOTH_SLAB);
    public static final DeferredItem<BlockItem> DUCRETE = ITEMS.registerSimpleBlockItem("ducrete", HbmBlocks.DUCRETE);
    public static final DeferredItem<BlockItem> DUCRETE_STAIRS = ITEMS.registerSimpleBlockItem("ducrete_stairs", HbmBlocks.DUCRETE_STAIRS);
    public static final DeferredItem<BlockItem> DUCRETE_SLAB = ITEMS.registerSimpleBlockItem("ducrete_slab", HbmBlocks.DUCRETE_SLAB);
    public static final DeferredItem<BlockItem> DUCRETE_BRICK = ITEMS.registerSimpleBlockItem("ducrete_brick", HbmBlocks.DUCRETE_BRICK);
    public static final DeferredItem<BlockItem> DUCRETE_BRICK_STAIRS = ITEMS.registerSimpleBlockItem("ducrete_brick_stairs", HbmBlocks.DUCRETE_BRICK_STAIRS);
    public static final DeferredItem<BlockItem> DUCRETE_BRICK_SLAB = ITEMS.registerSimpleBlockItem("ducrete_brick_slab", HbmBlocks.DUCRETE_BRICK_SLAB);
    public static final DeferredItem<BlockItem> DUCRETE_REINFORCED = ITEMS.registerSimpleBlockItem("ducrete_reinforced", HbmBlocks.DUCRETE_REINFORCED);
    public static final DeferredItem<BlockItem> DUCRETE_REINFORCED_STAIRS = ITEMS.registerSimpleBlockItem("ducrete_reinforced_stairs", HbmBlocks.DUCRETE_REINFORCED_STAIRS);
    public static final DeferredItem<BlockItem> DUCRETE_REINFORCED_SLAB = ITEMS.registerSimpleBlockItem("ducrete_reinforced_slab", HbmBlocks.DUCRETE_REINFORCED_SLAB);
    public static final DeferredItem<BlockItem> TILE_LAB = ITEMS.registerSimpleBlockItem("tile_lab", HbmBlocks.TILE_LAB);
    public static final DeferredItem<BlockItem> TILE_LAB_STAIRS = ITEMS.registerSimpleBlockItem("tile_lab_stairs", HbmBlocks.TILE_LAB_STAIRS);
    public static final DeferredItem<BlockItem> TILE_LAB_SLAB = ITEMS.registerSimpleBlockItem("tile_lab_slab", HbmBlocks.TILE_LAB_SLAB);
    public static final DeferredItem<BlockItem> TILE_LAB_CRACKED = ITEMS.registerSimpleBlockItem("tile_lab_cracked", HbmBlocks.TILE_LAB_CRACKED);
    public static final DeferredItem<BlockItem> TILE_LAB_CRACKED_STAIRS = ITEMS.registerSimpleBlockItem("tile_lab_cracked_stairs", HbmBlocks.TILE_LAB_CRACKED_STAIRS);
    public static final DeferredItem<BlockItem> TILE_LAB_CRACKED_SLAB = ITEMS.registerSimpleBlockItem("tile_lab_cracked_slab", HbmBlocks.TILE_LAB_CRACKED_SLAB);
    public static final DeferredItem<BlockItem> TILE_LAB_BROKEN = ITEMS.registerSimpleBlockItem("tile_lab_broken", HbmBlocks.TILE_LAB_BROKEN);
    public static final DeferredItem<BlockItem> TILE_LAB_BROKEN_STAIRS = ITEMS.registerSimpleBlockItem("tile_lab_broken_stairs", HbmBlocks.TILE_LAB_BROKEN_STAIRS);
    public static final DeferredItem<BlockItem> TILE_LAB_BROKEN_SLAB = ITEMS.registerSimpleBlockItem("tile_lab_broken_slab", HbmBlocks.TILE_LAB_BROKEN_SLAB);
    public static final DeferredItem<BlockItem> BLOCK_ADVANCED_ALLOY = ITEMS.registerSimpleBlockItem("block_advanced_alloy", HbmBlocks.BLOCK_ADVANCED_ALLOY);
    public static final DeferredItem<BlockItem> BLOCK_ALUMINIUM = ITEMS.registerSimpleBlockItem("block_aluminium", HbmBlocks.BLOCK_ALUMINIUM);
    public static final DeferredItem<BlockItem> BLOCK_BERYLLIUM = ITEMS.registerSimpleBlockItem("block_beryllium", HbmBlocks.BLOCK_BERYLLIUM);
    public static final DeferredItem<BlockItem> BLOCK_BISMUTH = ITEMS.registerSimpleBlockItem("block_bismuth", HbmBlocks.BLOCK_BISMUTH);
    public static final DeferredItem<BlockItem> BLOCK_BORON = ITEMS.registerSimpleBlockItem("block_boron", HbmBlocks.BLOCK_BORON);
    public static final DeferredItem<BlockItem> BLOCK_GRAPHITE = ITEMS.registerSimpleBlockItem("block_graphite", HbmBlocks.BLOCK_GRAPHITE);
    public static final DeferredItem<BlockItem> DECO_RBMK = ITEMS.registerSimpleBlockItem("deco_rbmk", HbmBlocks.DECO_RBMK);
    public static final DeferredItem<BlockItem> DECO_RBMK_SMOOTH = ITEMS.registerSimpleBlockItem("deco_rbmk_smooth", HbmBlocks.DECO_RBMK_SMOOTH);
    public static final DeferredItem<BlockItem> BLOCK_CADMIUM = ITEMS.registerSimpleBlockItem("block_cadmium", HbmBlocks.BLOCK_CADMIUM);
    public static final DeferredItem<BlockItem> BLOCK_COBALT = ITEMS.registerSimpleBlockItem("block_cobalt", HbmBlocks.BLOCK_COBALT);
    public static final DeferredItem<BlockItem> BLOCK_COMBINE_STEEL = ITEMS.registerSimpleBlockItem("block_combine_steel", HbmBlocks.BLOCK_COMBINE_STEEL);
    public static final DeferredItem<BlockItem> BLOCK_COPPER = ITEMS.registerSimpleBlockItem("block_copper", HbmBlocks.BLOCK_COPPER);
    public static final DeferredItem<BlockItem> BLOCK_DESH = ITEMS.registerSimpleBlockItem("block_desh", HbmBlocks.BLOCK_DESH);
    public static final DeferredItem<BlockItem> BLOCK_DINEUTRONIUM = ITEMS.registerSimpleBlockItem("block_dineutronium", HbmBlocks.BLOCK_DINEUTRONIUM);
    public static final DeferredItem<BlockItem> BLOCK_DURA_STEEL = ITEMS.registerSimpleBlockItem("block_dura_steel", HbmBlocks.BLOCK_DURA_STEEL);
    public static final DeferredItem<BlockItem> BLOCK_EUPHEMIUM = ITEMS.registerSimpleBlockItem("block_euphemium", HbmBlocks.BLOCK_EUPHEMIUM);
    public static final DeferredItem<BlockItem> BLOCK_FLUORITE = ITEMS.registerSimpleBlockItem("block_fluorite", HbmBlocks.BLOCK_FLUORITE);
    public static final DeferredItem<BlockItem> BLOCK_LANTHANIUM = ITEMS.registerSimpleBlockItem("block_lanthanium", HbmBlocks.BLOCK_LANTHANIUM);
    public static final DeferredItem<BlockItem> BLOCK_LEAD = ITEMS.registerSimpleBlockItem("block_lead", HbmBlocks.BLOCK_LEAD);
    public static final DeferredItem<BlockItem> BLOCK_NIOBIUM = ITEMS.registerSimpleBlockItem("block_niobium", HbmBlocks.BLOCK_NIOBIUM);
    public static final DeferredItem<BlockItem> BLOCK_RED_COPPER = ITEMS.registerSimpleBlockItem("block_red_copper", HbmBlocks.BLOCK_RED_COPPER);
    public static final DeferredItem<BlockItem> BLOCK_SATURNITE = ITEMS.registerSimpleBlockItem("block_saturnite", HbmBlocks.BLOCK_SATURNITE);
    public static final DeferredItem<BlockItem> BLOCK_STARMETAL = ITEMS.registerSimpleBlockItem("block_starmetal", HbmBlocks.BLOCK_STARMETAL);
    public static final DeferredItem<BlockItem> BLOCK_STEEL = ITEMS.registerSimpleBlockItem("block_steel", HbmBlocks.BLOCK_STEEL);
    public static final DeferredItem<BlockItem> BLOCK_TANTALIUM = ITEMS.registerSimpleBlockItem("block_tantalium", HbmBlocks.BLOCK_TANTALIUM);
    public static final DeferredItem<BlockItem> BLOCK_ACTINIUM = ITEMS.registerSimpleBlockItem("block_actinium", HbmBlocks.BLOCK_ACTINIUM);
    public static final DeferredItem<BlockItem> BLOCK_AUSTRALIUM = ITEMS.registerSimpleBlockItem("block_australium", HbmBlocks.BLOCK_AUSTRALIUM);
    public static final DeferredItem<BlockItem> BLOCK_BAKELITE = ITEMS.registerSimpleBlockItem("block_bakelite", HbmBlocks.BLOCK_BAKELITE);
    public static final DeferredItem<BlockItem> BLOCK_DAFFERGON = ITEMS.registerSimpleBlockItem("block_daffergon", HbmBlocks.BLOCK_DAFFERGON);
    public static final DeferredItem<BlockItem> BLOCK_POLYMER = ITEMS.registerSimpleBlockItem("block_polymer", HbmBlocks.BLOCK_POLYMER);
    public static final DeferredItem<BlockItem> BLOCK_REIIUM = ITEMS.registerSimpleBlockItem("block_reiium", HbmBlocks.BLOCK_REIIUM);
    public static final DeferredItem<BlockItem> BLOCK_RUBBER = ITEMS.registerSimpleBlockItem("block_rubber", HbmBlocks.BLOCK_RUBBER);
    public static final DeferredItem<BlockItem> BLOCK_UNOBTAINIUM = ITEMS.registerSimpleBlockItem("block_unobtainium", HbmBlocks.BLOCK_UNOBTAINIUM);
    public static final DeferredItem<BlockItem> BLOCK_VERTICIUM = ITEMS.registerSimpleBlockItem("block_verticium", HbmBlocks.BLOCK_VERTICIUM);
    public static final DeferredItem<BlockItem> BLOCK_WEIDANIUM = ITEMS.registerSimpleBlockItem("block_weidanium", HbmBlocks.BLOCK_WEIDANIUM);
    public static final DeferredItem<BlockItem> BLOCK_CAP_NUKA = ITEMS.registerSimpleBlockItem("block_cap_nuka", HbmBlocks.BLOCK_CAP_NUKA);
    public static final DeferredItem<BlockItem> BLOCK_CAP_QUANTUM = ITEMS.registerSimpleBlockItem("block_cap_quantum", HbmBlocks.BLOCK_CAP_QUANTUM);
    public static final DeferredItem<BlockItem> BLOCK_CAP_RAD = ITEMS.registerSimpleBlockItem("block_cap_rad", HbmBlocks.BLOCK_CAP_RAD);
    public static final DeferredItem<BlockItem> BLOCK_CAP_SPARKLE = ITEMS.registerSimpleBlockItem("block_cap_sparkle", HbmBlocks.BLOCK_CAP_SPARKLE);
    public static final DeferredItem<BlockItem> BLOCK_CAP_KORL = ITEMS.registerSimpleBlockItem("block_cap_korl", HbmBlocks.BLOCK_CAP_KORL);
    public static final DeferredItem<BlockItem> BLOCK_CAP_FRITZ = ITEMS.registerSimpleBlockItem("block_cap_fritz", HbmBlocks.BLOCK_CAP_FRITZ);
    public static final DeferredItem<BlockItem> BLOCK_CAP_SUNSET = ITEMS.registerSimpleBlockItem("block_cap_sunset", HbmBlocks.BLOCK_CAP_SUNSET);
    public static final DeferredItem<BlockItem> BLOCK_CAP_STAR = ITEMS.registerSimpleBlockItem("block_cap_star", HbmBlocks.BLOCK_CAP_STAR);
    // --- Block items for bulk-ported pillar blocks ---
    public static final DeferredItem<BlockItem> CONCRETE_PILLAR = ITEMS.registerSimpleBlockItem("concrete_pillar", HbmBlocks.CONCRETE_PILLAR);
    public static final DeferredItem<BlockItem> METEOR_PILLAR = ITEMS.registerSimpleBlockItem("meteor_pillar", HbmBlocks.METEOR_PILLAR);
    public static final DeferredItem<BlockItem> BLOCK_SCHRABIDIUM_CLUSTER = ITEMS.registerSimpleBlockItem("block_schrabidium_cluster", HbmBlocks.BLOCK_SCHRABIDIUM_CLUSTER);
    public static final DeferredItem<BlockItem> BLOCK_EUPHEMIUM_CLUSTER = ITEMS.registerSimpleBlockItem("block_euphemium_cluster", HbmBlocks.BLOCK_EUPHEMIUM_CLUSTER);
    public static final DeferredItem<BlockItem> BLOCK_TRITIUM = ITEMS.registerSimpleBlockItem("block_tritium", HbmBlocks.BLOCK_TRITIUM);
    public static final DeferredItem<BlockItem> BLOCK_INSULATOR = ITEMS.registerSimpleBlockItem("block_insulator", HbmBlocks.BLOCK_INSULATOR);
    public static final DeferredItem<BlockItem> BLOCK_FIBERGLASS = ITEMS.registerSimpleBlockItem("block_fiberglass", HbmBlocks.BLOCK_FIBERGLASS);
    public static final DeferredItem<BlockItem> REINFORCED_STONE = ITEMS.registerSimpleBlockItem("reinforced_stone", HbmBlocks.REINFORCED_STONE);
    public static final DeferredItem<BlockItem> REINFORCED_STONE_STAIRS = ITEMS.registerSimpleBlockItem("reinforced_stone_stairs", HbmBlocks.REINFORCED_STONE_STAIRS);
    public static final DeferredItem<BlockItem> REINFORCED_STONE_SLAB = ITEMS.registerSimpleBlockItem("reinforced_stone_slab", HbmBlocks.REINFORCED_STONE_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE = ITEMS.registerSimpleBlockItem("concrete", HbmBlocks.CONCRETE);
    public static final DeferredItem<BlockItem> CONCRETE_STAIRS = ITEMS.registerSimpleBlockItem("concrete_stairs", HbmBlocks.CONCRETE_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_SLAB = ITEMS.registerSimpleBlockItem("concrete_slab", HbmBlocks.CONCRETE_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_SMOOTH = ITEMS.registerSimpleBlockItem("concrete_smooth", HbmBlocks.CONCRETE_SMOOTH);
    public static final DeferredItem<BlockItem> CONCRETE_SMOOTH_STAIRS = ITEMS.registerSimpleBlockItem("concrete_smooth_stairs", HbmBlocks.CONCRETE_SMOOTH_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_SMOOTH_SLAB = ITEMS.registerSimpleBlockItem("concrete_smooth_slab", HbmBlocks.CONCRETE_SMOOTH_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_WHITE = ITEMS.registerSimpleBlockItem("concrete_white", HbmBlocks.CONCRETE_WHITE);
    public static final DeferredItem<BlockItem> CONCRETE_WHITE_STAIRS = ITEMS.registerSimpleBlockItem("concrete_white_stairs", HbmBlocks.CONCRETE_WHITE_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_WHITE_SLAB = ITEMS.registerSimpleBlockItem("concrete_white_slab", HbmBlocks.CONCRETE_WHITE_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_ORANGE = ITEMS.registerSimpleBlockItem("concrete_orange", HbmBlocks.CONCRETE_ORANGE);
    public static final DeferredItem<BlockItem> CONCRETE_ORANGE_STAIRS = ITEMS.registerSimpleBlockItem("concrete_orange_stairs", HbmBlocks.CONCRETE_ORANGE_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_ORANGE_SLAB = ITEMS.registerSimpleBlockItem("concrete_orange_slab", HbmBlocks.CONCRETE_ORANGE_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_MAGENTA = ITEMS.registerSimpleBlockItem("concrete_magenta", HbmBlocks.CONCRETE_MAGENTA);
    public static final DeferredItem<BlockItem> CONCRETE_MAGENTA_STAIRS = ITEMS.registerSimpleBlockItem("concrete_magenta_stairs", HbmBlocks.CONCRETE_MAGENTA_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_MAGENTA_SLAB = ITEMS.registerSimpleBlockItem("concrete_magenta_slab", HbmBlocks.CONCRETE_MAGENTA_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_LIGHT_BLUE = ITEMS.registerSimpleBlockItem("concrete_light_blue", HbmBlocks.CONCRETE_LIGHT_BLUE);
    public static final DeferredItem<BlockItem> CONCRETE_LIGHT_BLUE_STAIRS = ITEMS.registerSimpleBlockItem("concrete_light_blue_stairs", HbmBlocks.CONCRETE_LIGHT_BLUE_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_LIGHT_BLUE_SLAB = ITEMS.registerSimpleBlockItem("concrete_light_blue_slab", HbmBlocks.CONCRETE_LIGHT_BLUE_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_YELLOW = ITEMS.registerSimpleBlockItem("concrete_yellow", HbmBlocks.CONCRETE_YELLOW);
    public static final DeferredItem<BlockItem> CONCRETE_YELLOW_STAIRS = ITEMS.registerSimpleBlockItem("concrete_yellow_stairs", HbmBlocks.CONCRETE_YELLOW_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_YELLOW_SLAB = ITEMS.registerSimpleBlockItem("concrete_yellow_slab", HbmBlocks.CONCRETE_YELLOW_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_LIME = ITEMS.registerSimpleBlockItem("concrete_lime", HbmBlocks.CONCRETE_LIME);
    public static final DeferredItem<BlockItem> CONCRETE_LIME_STAIRS = ITEMS.registerSimpleBlockItem("concrete_lime_stairs", HbmBlocks.CONCRETE_LIME_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_LIME_SLAB = ITEMS.registerSimpleBlockItem("concrete_lime_slab", HbmBlocks.CONCRETE_LIME_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_PINK = ITEMS.registerSimpleBlockItem("concrete_pink", HbmBlocks.CONCRETE_PINK);
    public static final DeferredItem<BlockItem> CONCRETE_PINK_STAIRS = ITEMS.registerSimpleBlockItem("concrete_pink_stairs", HbmBlocks.CONCRETE_PINK_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_PINK_SLAB = ITEMS.registerSimpleBlockItem("concrete_pink_slab", HbmBlocks.CONCRETE_PINK_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_GRAY = ITEMS.registerSimpleBlockItem("concrete_gray", HbmBlocks.CONCRETE_GRAY);
    public static final DeferredItem<BlockItem> CONCRETE_GRAY_STAIRS = ITEMS.registerSimpleBlockItem("concrete_gray_stairs", HbmBlocks.CONCRETE_GRAY_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_GRAY_SLAB = ITEMS.registerSimpleBlockItem("concrete_gray_slab", HbmBlocks.CONCRETE_GRAY_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_SILVER = ITEMS.registerSimpleBlockItem("concrete_silver", HbmBlocks.CONCRETE_SILVER);
    public static final DeferredItem<BlockItem> CONCRETE_SILVER_STAIRS = ITEMS.registerSimpleBlockItem("concrete_silver_stairs", HbmBlocks.CONCRETE_SILVER_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_SILVER_SLAB = ITEMS.registerSimpleBlockItem("concrete_silver_slab", HbmBlocks.CONCRETE_SILVER_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_CYAN = ITEMS.registerSimpleBlockItem("concrete_cyan", HbmBlocks.CONCRETE_CYAN);
    public static final DeferredItem<BlockItem> CONCRETE_CYAN_STAIRS = ITEMS.registerSimpleBlockItem("concrete_cyan_stairs", HbmBlocks.CONCRETE_CYAN_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_CYAN_SLAB = ITEMS.registerSimpleBlockItem("concrete_cyan_slab", HbmBlocks.CONCRETE_CYAN_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_PURPLE = ITEMS.registerSimpleBlockItem("concrete_purple", HbmBlocks.CONCRETE_PURPLE);
    public static final DeferredItem<BlockItem> CONCRETE_PURPLE_STAIRS = ITEMS.registerSimpleBlockItem("concrete_purple_stairs", HbmBlocks.CONCRETE_PURPLE_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_PURPLE_SLAB = ITEMS.registerSimpleBlockItem("concrete_purple_slab", HbmBlocks.CONCRETE_PURPLE_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_BLUE = ITEMS.registerSimpleBlockItem("concrete_blue", HbmBlocks.CONCRETE_BLUE);
    public static final DeferredItem<BlockItem> CONCRETE_BLUE_STAIRS = ITEMS.registerSimpleBlockItem("concrete_blue_stairs", HbmBlocks.CONCRETE_BLUE_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_BLUE_SLAB = ITEMS.registerSimpleBlockItem("concrete_blue_slab", HbmBlocks.CONCRETE_BLUE_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_BROWN = ITEMS.registerSimpleBlockItem("concrete_brown", HbmBlocks.CONCRETE_BROWN);
    public static final DeferredItem<BlockItem> CONCRETE_BROWN_STAIRS = ITEMS.registerSimpleBlockItem("concrete_brown_stairs", HbmBlocks.CONCRETE_BROWN_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_BROWN_SLAB = ITEMS.registerSimpleBlockItem("concrete_brown_slab", HbmBlocks.CONCRETE_BROWN_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_GREEN = ITEMS.registerSimpleBlockItem("concrete_green", HbmBlocks.CONCRETE_GREEN);
    public static final DeferredItem<BlockItem> CONCRETE_GREEN_STAIRS = ITEMS.registerSimpleBlockItem("concrete_green_stairs", HbmBlocks.CONCRETE_GREEN_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_GREEN_SLAB = ITEMS.registerSimpleBlockItem("concrete_green_slab", HbmBlocks.CONCRETE_GREEN_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_RED = ITEMS.registerSimpleBlockItem("concrete_red", HbmBlocks.CONCRETE_RED);
    public static final DeferredItem<BlockItem> CONCRETE_RED_STAIRS = ITEMS.registerSimpleBlockItem("concrete_red_stairs", HbmBlocks.CONCRETE_RED_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_RED_SLAB = ITEMS.registerSimpleBlockItem("concrete_red_slab", HbmBlocks.CONCRETE_RED_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_BLACK = ITEMS.registerSimpleBlockItem("concrete_black", HbmBlocks.CONCRETE_BLACK);
    public static final DeferredItem<BlockItem> CONCRETE_BLACK_STAIRS = ITEMS.registerSimpleBlockItem("concrete_black_stairs", HbmBlocks.CONCRETE_BLACK_STAIRS);
    public static final DeferredItem<BlockItem> CONCRETE_BLACK_SLAB = ITEMS.registerSimpleBlockItem("concrete_black_slab", HbmBlocks.CONCRETE_BLACK_SLAB);
    public static final DeferredItem<BlockItem> CONCRETE_HAZARD = ITEMS.registerSimpleBlockItem("concrete_hazard", HbmBlocks.CONCRETE_HAZARD);
    public static final DeferredItem<BlockItem> BLOCK_TITANIUM = ITEMS.registerSimpleBlockItem("block_titanium", HbmBlocks.BLOCK_TITANIUM);
    public static final DeferredItem<BlockItem> BLOCK_TUNGSTEN = ITEMS.registerSimpleBlockItem("block_tungsten", HbmBlocks.BLOCK_TUNGSTEN);
    public static final DeferredItem<BlockItem> ORE_ALUMINIUM = ITEMS.registerSimpleBlockItem("ore_aluminium", HbmBlocks.ORE_ALUMINIUM);
    public static final DeferredItem<BlockItem> ORE_BERYLLIUM = ITEMS.registerSimpleBlockItem("ore_beryllium", HbmBlocks.ORE_BERYLLIUM);
    public static final DeferredItem<BlockItem> ORE_CINNEBAR = ITEMS.registerSimpleBlockItem("ore_cinnebar", HbmBlocks.ORE_CINNEBAR);
    public static final DeferredItem<BlockItem> ORE_COBALT = ITEMS.registerSimpleBlockItem("ore_cobalt", HbmBlocks.ORE_COBALT);
    public static final DeferredItem<BlockItem> ORE_COPPER = ITEMS.registerSimpleBlockItem("ore_copper", HbmBlocks.ORE_COPPER);
    public static final DeferredItem<BlockItem> ORE_FLUORITE = ITEMS.registerSimpleBlockItem("ore_fluorite", HbmBlocks.ORE_FLUORITE);
    public static final DeferredItem<BlockItem> ORE_TITANIUM = ITEMS.registerSimpleBlockItem("ore_titanium", HbmBlocks.ORE_TITANIUM);
    public static final DeferredItem<BlockItem> ORE_TUNGSTEN = ITEMS.registerSimpleBlockItem("ore_tungsten", HbmBlocks.ORE_TUNGSTEN);
    public static final DeferredItem<BlockItem> ORE_LEAD = ITEMS.registerSimpleBlockItem("ore_lead", HbmBlocks.ORE_LEAD);
    public static final DeferredItem<BlockItem> ORE_NITER = ITEMS.registerSimpleBlockItem("ore_niter", HbmBlocks.ORE_NITER);
    public static final DeferredItem<BlockItem> ORE_SULFUR = ITEMS.registerSimpleBlockItem("ore_sulfur", HbmBlocks.ORE_SULFUR);
    public static final DeferredItem<BlockItem> CRYSTAL_HARDENED = ITEMS.registerSimpleBlockItem("crystal_hardened", HbmBlocks.CRYSTAL_HARDENED);
    public static final DeferredItem<BlockItem> ORE_BEDROCK_OIL = ITEMS.registerSimpleBlockItem("ore_bedrock_oil", HbmBlocks.ORE_BEDROCK_OIL);
    public static final DeferredItem<BlockItem> ORE_OIL_EMPTY = ITEMS.registerSimpleBlockItem("ore_oil_empty", HbmBlocks.ORE_OIL_EMPTY);
    public static final DeferredItem<BlockItem> METEOR_BATTERY = ITEMS.registerSimpleBlockItem("meteor_battery", HbmBlocks.METEOR_BATTERY);
    public static final DeferredItem<BlockItem> BRICK_JUNGLE = ITEMS.registerSimpleBlockItem("brick_jungle", HbmBlocks.BRICK_JUNGLE);
    public static final DeferredItem<BlockItem> BRICK_JUNGLE_CRACKED = ITEMS.registerSimpleBlockItem("brick_jungle_cracked", HbmBlocks.BRICK_JUNGLE_CRACKED);
    public static final DeferredItem<BlockItem> BLOCK_NITER = ITEMS.registerSimpleBlockItem("block_niter", HbmBlocks.BLOCK_NITER);
    public static final DeferredItem<BlockItem> BLOCK_SULFUR = ITEMS.registerSimpleBlockItem("block_sulfur", HbmBlocks.BLOCK_SULFUR);
    public static final DeferredItem<BlockItem> TEKTITE = ITEMS.registerSimpleBlockItem("tektite", HbmBlocks.TEKTITE);
    public static final DeferredItem<BlockItem> ORE_TEKTITE_OSMIRIDIUM = ITEMS.registerSimpleBlockItem("ore_tektite_osmiridium", HbmBlocks.ORE_TEKTITE_OSMIRIDIUM);
    public static final DeferredItem<BlockItem> DECO_TITANIUM = ITEMS.registerSimpleBlockItem("deco_titanium", HbmBlocks.DECO_TITANIUM);
    public static final DeferredItem<BlockItem> DECO_RED_COPPER = ITEMS.registerSimpleBlockItem("deco_red_copper", HbmBlocks.DECO_RED_COPPER);
    public static final DeferredItem<BlockItem> DECO_TUNGSTEN = ITEMS.registerSimpleBlockItem("deco_tungsten", HbmBlocks.DECO_TUNGSTEN);
    public static final DeferredItem<BlockItem> DECO_ALUMINIUM = ITEMS.registerSimpleBlockItem("deco_aluminium", HbmBlocks.DECO_ALUMINIUM);
    public static final DeferredItem<BlockItem> DECO_STEEL = ITEMS.registerSimpleBlockItem("deco_steel", HbmBlocks.DECO_STEEL);
    public static final DeferredItem<BlockItem> DECO_LEAD = ITEMS.registerSimpleBlockItem("deco_lead", HbmBlocks.DECO_LEAD);
    public static final DeferredItem<BlockItem> DECO_BERYLLIUM = ITEMS.registerSimpleBlockItem("deco_beryllium", HbmBlocks.DECO_BERYLLIUM);
    public static final DeferredItem<BlockItem> BLOCK_SMORE = ITEMS.registerSimpleBlockItem("block_smore", HbmBlocks.BLOCK_SMORE);
    public static final DeferredItem<BlockItem> BLOCK_FOAM = ITEMS.registerSimpleBlockItem("block_foam", HbmBlocks.BLOCK_FOAM);
    public static final DeferredItem<BlockItem> SEAL_FRAME = ITEMS.registerSimpleBlockItem("seal_frame", HbmBlocks.SEAL_FRAME);
    public static final DeferredItem<BlockItem> STRUCT_LAUNCHER = ITEMS.registerSimpleBlockItem("struct_launcher", HbmBlocks.STRUCT_LAUNCHER);
    public static final DeferredItem<BlockItem> STRUCT_SCAFFOLD = ITEMS.registerSimpleBlockItem("struct_scaffold", HbmBlocks.STRUCT_SCAFFOLD);
    public static final DeferredItem<BlockItem> FACTORY_TITANIUM_HULL = ITEMS.registerSimpleBlockItem("factory_titanium_hull", HbmBlocks.FACTORY_TITANIUM_HULL);
    public static final DeferredItem<BlockItem> FACTORY_ADVANCED_HULL = ITEMS.registerSimpleBlockItem("factory_advanced_hull", HbmBlocks.FACTORY_ADVANCED_HULL);
    public static final DeferredItem<BlockItem> FUSION_HATCH = ITEMS.registerSimpleBlockItem("fusion_hatch", HbmBlocks.FUSION_HATCH);
    public static final DeferredItem<BlockItem> FUSION_CORE_BLOCK = ITEMS.registerSimpleBlockItem("fusion_core_block", HbmBlocks.FUSION_CORE_BLOCK);
    public static final DeferredItem<BlockItem> WATZ_ELEMENT = ITEMS.registerSimpleBlockItem("watz_element", HbmBlocks.WATZ_ELEMENT);
    public static final DeferredItem<BlockItem> WATZ_COOLER = ITEMS.registerSimpleBlockItem("watz_cooler", HbmBlocks.WATZ_COOLER);
    public static final DeferredItem<BlockItem> FWATZ_SCAFFOLD = ITEMS.registerSimpleBlockItem("fwatz_scaffold", HbmBlocks.FWATZ_SCAFFOLD);
    public static final DeferredItem<BlockItem> FWATZ_COMPUTER = ITEMS.registerSimpleBlockItem("fwatz_computer", HbmBlocks.FWATZ_COMPUTER);
    public static final DeferredItem<BlockItem> PINK_PLANKS = ITEMS.registerSimpleBlockItem("pink_planks", HbmBlocks.PINK_PLANKS);
    // --- Bulk-ported food items (ItemLemon equivalents) ---
    public static final DeferredItem<Item> BIO_WAFER = registerFoodPartItem("bio_wafer", 8, 8F);
    public static final DeferredItem<Item> INGOT_SEMTEX = registerFoodPartItem("ingot_semtex", 4, 5F);
    public static final DeferredItem<Item> LEMON = registerFoodConsumableItem("lemon", 3, 5F);
    public static final DeferredItem<Item> DEFINITELYFOOD = registerFoodConsumableItem("definitelyfood", 2, 5F);
    public static final DeferredItem<Item> MED_IPECAC = registerFoodConsumableItem("med_ipecac", 0, 0F);
    public static final DeferredItem<Item> MED_PTSD = registerFoodConsumableItem("med_ptsd", 0, 0F);
    public static final DeferredItem<Item> MED_SCHIZOPHRENIA = registerFoodItemNoTab("med_schizophrenia", 0, 0F);
    public static final DeferredItem<Item> LOOPS = registerFoodConsumableItem("loops", 4, 5F);
    public static final DeferredItem<Item> LOOP_STEW = registerFoodConsumableItem("loop_stew", 10, 10F);
    public static final DeferredItem<Item> FOODITEM = registerFoodItemNoTab("fooditem", 2, 5F);
    public static final DeferredItem<Item> TWINKIE = registerFoodConsumableItem("twinkie", 3, 5F);
    public static final DeferredItem<Item> STATIC_SANDWICH = registerFoodConsumableItem("static_sandwich", 6, 5F);
    public static final DeferredItem<Item> NUGGET = registerFoodConsumableItem("nugget", 200, 200F);
    public static final DeferredItem<Item> MARSHMALLOW = registerFoodConsumableItem("marshmallow", 2, 2F);
    public static final DeferredItem<Item> MARSHMALLOW_ROASTED = registerFoodConsumableItem("marshmallow_roasted", 6, 6F);
    public static final DeferredItem<Item> SPONGEBOB_MACARONI = registerFoodConsumableItem("spongebob_macaroni", 5, 5F);
    public static final DeferredItem<Item> CANNED_BEEF = registerFoodConsumableItem("canned_beef", 8, 5F);
    public static final DeferredItem<Item> CANNED_TUNA = registerFoodConsumableItem("canned_tuna", 4, 5F);
    public static final DeferredItem<Item> CANNED_MYSTERY = registerFoodConsumableItem("canned_mystery", 6, 5F);
    public static final DeferredItem<Item> CANNED_PASHTET = registerFoodConsumableItem("canned_pashtet", 4, 5F);
    public static final DeferredItem<Item> CANNED_CHEESE = registerFoodConsumableItem("canned_cheese", 3, 5F);
    public static final DeferredItem<Item> CANNED_JIZZ = registerFoodConsumableItem("canned_jizz", 15, 5F);
    public static final DeferredItem<Item> CANNED_MILK = registerFoodConsumableItem("canned_milk", 5, 5F);
    public static final DeferredItem<Item> CANNED_ASS = registerFoodConsumableItem("canned_ass", 6, 5F);
    public static final DeferredItem<Item> CANNED_PIZZA = registerFoodConsumableItem("canned_pizza", 8, 5F);
    public static final DeferredItem<Item> CANNED_TUBE = registerFoodConsumableItem("canned_tube", 2, 5F);
    public static final DeferredItem<Item> CANNED_TOMATO = registerFoodConsumableItem("canned_tomato", 4, 5F);
    public static final DeferredItem<Item> CANNED_ASBESTOS = registerFoodConsumableItem("canned_asbestos", 7, 5F);
    public static final DeferredItem<Item> CANNED_BHOLE = registerFoodConsumableItem("canned_bhole", 10, 5F);
    public static final DeferredItem<Item> CANNED_HOTDOGS = registerFoodConsumableItem("canned_hotdogs", 5, 5F);
    public static final DeferredItem<Item> CANNED_LEFTOVERS = registerFoodConsumableItem("canned_leftovers", 1, 5F);
    public static final DeferredItem<Item> CANNED_YOGURT = registerFoodConsumableItem("canned_yogurt", 3, 5F);
    public static final DeferredItem<Item> CANNED_STEW = registerFoodConsumableItem("canned_stew", 5, 5F);
    public static final DeferredItem<Item> CANNED_CHINESE = registerFoodConsumableItem("canned_chinese", 6, 5F);
    public static final DeferredItem<Item> CANNED_OIL = registerFoodConsumableItem("canned_oil", 3, 5F);
    public static final DeferredItem<Item> CANNED_FIST = registerFoodConsumableItem("canned_fist", 6, 5F);
    public static final DeferredItem<Item> CANNED_SPAM = registerFoodConsumableItem("canned_spam", 8, 5F);
    public static final DeferredItem<Item> CANNED_FRIED = registerFoodConsumableItem("canned_fried", 10, 5F);
    public static final DeferredItem<Item> CANNED_NAPALM = registerFoodConsumableItem("canned_napalm", 6, 5F);
    public static final DeferredItem<Item> CANNED_DIESEL = registerFoodConsumableItem("canned_diesel", 6, 5F);
    public static final DeferredItem<Item> CANNED_KEROSENE = registerFoodConsumableItem("canned_kerosene", 6, 5F);
    public static final DeferredItem<Item> CANNED_RECURSION = registerFoodConsumableItem("canned_recursion", 1, 5F);
    public static final DeferredItem<Item> CANNED_BARK = registerFoodConsumableItem("canned_bark", 2, 5F);
    public static final DeferredItem<Item> PUDDING = registerFoodConsumableItem("pudding", 6, 15F);


    // --- Block items for bulk-ported BlockHazard-equivalent blocks ---
    // --- Block items for bulk-ported BlockRadResistant-equivalent blocks ---
    public static final DeferredItem<BlockItem> REINFORCED_LIGHT = ITEMS.registerSimpleBlockItem("reinforced_light", HbmBlocks.REINFORCED_LIGHT);
    public static final DeferredItem<BlockItem> BLOCK_NITER_REINFORCED = ITEMS.registerSimpleBlockItem("block_niter_reinforced", HbmBlocks.BLOCK_NITER_REINFORCED);
    public static final DeferredItem<BlockItem> HAZMAT = ITEMS.registerSimpleBlockItem("hazmat", HbmBlocks.HAZMAT);
    public static final DeferredItem<BlockItem> BLOCK_METEOR_MOLTEN = ITEMS.registerSimpleBlockItem("block_meteor_molten", HbmBlocks.BLOCK_METEOR_MOLTEN);
    public static final DeferredItem<BlockItem> BRICK_JUNGLE_LAVA = ITEMS.registerSimpleBlockItem("brick_jungle_lava", HbmBlocks.BRICK_JUNGLE_LAVA);
    public static final DeferredItem<BlockItem> BRICK_JUNGLE_OOZE = ITEMS.registerSimpleBlockItem("brick_jungle_ooze", HbmBlocks.BRICK_JUNGLE_OOZE);
    public static final DeferredItem<BlockItem> BRICK_JUNGLE_CIRCLE = ITEMS.registerSimpleBlockItem("brick_jungle_circle", HbmBlocks.BRICK_JUNGLE_CIRCLE);
    public static final DeferredItem<BlockItem> BRICK_JUNGLE_MYSTIC = ITEMS.registerSimpleBlockItem("brick_jungle_mystic", HbmBlocks.BRICK_JUNGLE_MYSTIC);
    public static final DeferredItem<BlockItem> BLOCK_THORIUM = ITEMS.registerSimpleBlockItem("block_thorium", HbmBlocks.BLOCK_THORIUM);
    public static final DeferredItem<BlockItem> BLOCK_THORIUM_FUEL = ITEMS.registerSimpleBlockItem("block_thorium_fuel", HbmBlocks.BLOCK_THORIUM_FUEL);
    public static final DeferredItem<BlockItem> BLOCK_NEPTUNIUM = ITEMS.registerSimpleBlockItem("block_neptunium", HbmBlocks.BLOCK_NEPTUNIUM);
    public static final DeferredItem<BlockItem> BLOCK_POLONIUM = ITEMS.registerSimpleBlockItem("block_polonium", HbmBlocks.BLOCK_POLONIUM);
    public static final DeferredItem<BlockItem> BLOCK_MOX_FUEL = ITEMS.registerSimpleBlockItem("block_mox_fuel", HbmBlocks.BLOCK_MOX_FUEL);
    public static final DeferredItem<BlockItem> BLOCK_PLUTONIUM = ITEMS.registerSimpleBlockItem("block_plutonium", HbmBlocks.BLOCK_PLUTONIUM);
    public static final DeferredItem<BlockItem> BLOCK_PU238 = ITEMS.registerSimpleBlockItem("block_pu238", HbmBlocks.BLOCK_PU238);
    public static final DeferredItem<BlockItem> BLOCK_PU239 = ITEMS.registerSimpleBlockItem("block_pu239", HbmBlocks.BLOCK_PU239);
    public static final DeferredItem<BlockItem> BLOCK_PU240 = ITEMS.registerSimpleBlockItem("block_pu240", HbmBlocks.BLOCK_PU240);
    public static final DeferredItem<BlockItem> BLOCK_PU_MIX = ITEMS.registerSimpleBlockItem("block_pu_mix", HbmBlocks.BLOCK_PU_MIX);
    public static final DeferredItem<BlockItem> BLOCK_PLUTONIUM_FUEL = ITEMS.registerSimpleBlockItem("block_plutonium_fuel", HbmBlocks.BLOCK_PLUTONIUM_FUEL);
    public static final DeferredItem<BlockItem> BLOCK_URANIUM = ITEMS.registerSimpleBlockItem("block_uranium", HbmBlocks.BLOCK_URANIUM);
    public static final DeferredItem<BlockItem> BLOCK_U233 = ITEMS.registerSimpleBlockItem("block_u233", HbmBlocks.BLOCK_U233);
    public static final DeferredItem<BlockItem> BLOCK_U235 = ITEMS.registerSimpleBlockItem("block_u235", HbmBlocks.BLOCK_U235);
    public static final DeferredItem<BlockItem> BLOCK_U238 = ITEMS.registerSimpleBlockItem("block_u238", HbmBlocks.BLOCK_U238);
    public static final DeferredItem<BlockItem> BLOCK_URANIUM_FUEL = ITEMS.registerSimpleBlockItem("block_uranium_fuel", HbmBlocks.BLOCK_URANIUM_FUEL);
    public static final DeferredItem<BlockItem> BLOCK_TRINITITE = ITEMS.registerSimpleBlockItem("block_trinitite", HbmBlocks.BLOCK_TRINITITE);
    public static final DeferredItem<BlockItem> BLOCK_SCHRARANIUM = ITEMS.registerSimpleBlockItem("block_schraranium", HbmBlocks.BLOCK_SCHRARANIUM);
    public static final DeferredItem<BlockItem> BLOCK_SCHRABIDIUM = ITEMS.registerSimpleBlockItem("block_schrabidium", HbmBlocks.BLOCK_SCHRABIDIUM);
    public static final DeferredItem<BlockItem> BLOCK_SCHRABIDATE = ITEMS.registerSimpleBlockItem("block_schrabidate", HbmBlocks.BLOCK_SCHRABIDATE);
    public static final DeferredItem<BlockItem> BLOCK_SOLINIUM = ITEMS.registerSimpleBlockItem("block_solinium", HbmBlocks.BLOCK_SOLINIUM);
    public static final DeferredItem<BlockItem> BLOCK_SCHRABIDIUM_FUEL = ITEMS.registerSimpleBlockItem("block_schrabidium_fuel", HbmBlocks.BLOCK_SCHRABIDIUM_FUEL);
    public static final DeferredItem<BlockItem> BLOCK_AU198 = ITEMS.registerSimpleBlockItem("block_au198", HbmBlocks.BLOCK_AU198);
    public static final DeferredItem<BlockItem> BLOCK_MAGNETIZED_TUNGSTEN = ITEMS.registerSimpleBlockItem("block_magnetized_tungsten", HbmBlocks.BLOCK_MAGNETIZED_TUNGSTEN);
    public static final DeferredItem<BlockItem> FROZEN_PLANKS = ITEMS.registerSimpleBlockItem("frozen_planks", HbmBlocks.FROZEN_PLANKS);
    public static final DeferredItem<BlockItem> FROZEN_DIRT = ITEMS.registerSimpleBlockItem("frozen_dirt", HbmBlocks.FROZEN_DIRT);
    public static final DeferredItem<BlockItem> BLOCK_RA226 = ITEMS.registerSimpleBlockItem("block_ra226", HbmBlocks.BLOCK_RA226);
    public static final DeferredItem<BlockItem> BLOCK_RADSPICE = ITEMS.registerSimpleBlockItem("block_radspice", HbmBlocks.BLOCK_RADSPICE);
    public static final DeferredItem<BlockItem> BALEONITITE_SLAKED = ITEMS.registerSimpleBlockItem("baleonitite_slaked", HbmBlocks.BALEONITITE_SLAKED);
    public static final DeferredItem<BlockItem> BALEONITITE_0 = ITEMS.registerSimpleBlockItem("baleonitite_0", HbmBlocks.BALEONITITE_0);
    public static final DeferredItem<BlockItem> BALEONITITE_1 = ITEMS.registerSimpleBlockItem("baleonitite_1", HbmBlocks.BALEONITITE_1);
    public static final DeferredItem<BlockItem> BALEONITITE_2 = ITEMS.registerSimpleBlockItem("baleonitite_2", HbmBlocks.BALEONITITE_2);
    public static final DeferredItem<BlockItem> BALEONITITE_3 = ITEMS.registerSimpleBlockItem("baleonitite_3", HbmBlocks.BALEONITITE_3);
    public static final DeferredItem<BlockItem> BALEONITITE_4 = ITEMS.registerSimpleBlockItem("baleonitite_4", HbmBlocks.BALEONITITE_4);
    public static final DeferredItem<BlockItem> BALEONITITE_CORE = ITEMS.registerSimpleBlockItem("baleonitite_core", HbmBlocks.BALEONITITE_CORE);
    public static final DeferredItem<BlockItem> BLOCK_WHITE_PHOSPHORUS = ITEMS.registerSimpleBlockItem("block_white_phosphorus", HbmBlocks.BLOCK_WHITE_PHOSPHORUS);
    public static final DeferredItem<BlockItem> BLOCK_CORIUM = ITEMS.registerSimpleBlockItem("block_corium", HbmBlocks.BLOCK_CORIUM);

    // --- Bulk-ported simple items (ItemBase/ItemCustomLore equivalents) ---
    /** The containers for fluids; {@link #fluidContainers()} has all of them. */
    public static final DeferredItem<FluidContainerItem> CANISTER_GENERIC = registerFluidContainer("canister_fuel", 1_000, "containers/canister", false);
    public static final DeferredItem<FluidContainerItem> GAS_CANISTER = registerFluidContainer("gas_empty", 4_000, "containers/gas_canister", false);
    public static final DeferredItem<FluidContainerItem> CELL = registerFluidContainer("cell", 1_000, "containers/cell", true);
    public static final DeferredItem<FluidContainerItem> FLUID_TANK_FULL = registerFluidContainer("fluid_tank_full", 1_000, null, false);
    public static final DeferredItem<FluidContainerItem> FLUID_TANK_LEAD_FULL = registerFluidContainer("fluid_tank_lead_full", 1_000, null, false);
    public static final DeferredItem<FluidContainerItem> FLUID_BARREL_FULL = registerFluidContainer("fluid_barrel_full", 16_000, null, false);
    public static final DeferredItem<Item> CANISTER_NAPALM = registerSimpleControlItem("canister_napalm");
    public static final DeferredItem<Item> IGNITER = registerSimpleNukeItem("igniter");
    public static final DeferredItem<Item> GUN_SUPER_SHOTGUN = registerSimpleWeaponItem("gun_super_shotgun");
    public static final DeferredItem<Item> PELLET_RTG_DEPLETED_BISMUTH = registerSimpleControlItem("pellet_rtg_depleted_bismuth");
    public static final DeferredItem<Item> PELLET_RTG_DEPLETED_LEAD = registerSimpleControlItem("pellet_rtg_depleted_lead");
    public static final DeferredItem<Item> PELLET_RTG_DEPLETED_MERCURY = registerSimpleControlItem("pellet_rtg_depleted_mercury");
    public static final DeferredItem<Item> PELLET_RTG_DEPLETED_NEPTUNIUM = registerSimpleControlItem("pellet_rtg_depleted_neptunium");
    public static final DeferredItem<Item> PELLET_RTG_DEPLETED_ZIRCONIUM = registerSimpleControlItem("pellet_rtg_depleted_zirconium");
    public static final DeferredItem<Item> CHLORINE_PINWHEEL = registerSimplePartItem("chlorine_pinwheel");
    public static final DeferredItem<Item> RING_STARMETAL = registerSimplePartItem("ring_starmetal");
    public static final DeferredItem<Item> THERMO_UNIT_ENDO = registerSimplePartItem("thermo_unit_endo");
    public static final DeferredItem<Item> THERMO_UNIT_EXO = registerSimplePartItem("thermo_unit_exo");
    public static final DeferredItem<Item> LEVITATION_UNIT = registerSimplePartItem("levitation_unit");
    public static final DeferredItem<Item> MAGNETRON = registerSimplePartItem("magnetron");
    public static final DeferredItem<Item> PELLET_BUCKSHOT = registerSimplePartItem("pellet_buckshot");
    public static final DeferredItem<Item> PELLET_FLECHETTE = registerSimplePartItem("pellet_flechette");
    public static final DeferredItem<Item> PELLET_CHLOROPHYTE = registerSimplePartItem("pellet_chlorophyte");
    public static final DeferredItem<Item> PELLET_MERCURY = registerSimplePartItem("pellet_mercury");
    public static final DeferredItem<Item> PELLET_METEORITE = registerSimplePartItem("pellet_meteorite");
    public static final DeferredItem<Item> PELLET_CANISTER = registerSimplePartItem("pellet_canister");
    public static final DeferredItem<Item> PELLET_CLAWS = registerSimplePartItem("pellet_claws");
    public static final DeferredItem<Item> PELLET_CHARGED = registerSimplePartItem("pellet_charged");
    public static final DeferredItem<Item> PELLET_CLUSTER = registerSimplePartItem("pellet_cluster");
    public static final DeferredItem<Item> PELLET_GAS = registerSimplePartItem("pellet_gas");
    public static final DeferredItem<Item> TOOTHPICKS = registerSimplePartItem("toothpicks");
    public static final DeferredItem<Item> DUCTTAPE = registerSimplePartItem("ducttape");
    public static final DeferredItem<Item> MOTOR = registerSimplePartItem("motor");
    public static final DeferredItem<Item> PHOTO_PANEL = registerSimplePartItem("photo_panel");
    public static final DeferredItem<Item> SAT_BASE = registerSimplePartItem("sat_base");
    public static final DeferredItem<Item> THRUSTER_NUCLEAR = registerSimplePartItem("thruster_nuclear");
    public static final DeferredItem<Item> PIPES_STEEL = registerSimplePartItem("pipes_steel");
    public static final DeferredItem<Item> RAG_PISS = registerSimplePartItem("rag_piss");
    public static final DeferredItem<Item> RING_PULL = registerSimpleConsumableItem("ring_pull");
    public static final DeferredItem<Item> COIN_MASKMAN = registerSimpleConsumableItem("coin_maskman");
    public static final DeferredItem<Item> BOOK_OF_BOXCARS = registerControlItem("book_of_", BoxcarsBookItem::new, properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> ROD_OF_DISCORD = registerControlItem("rod_of_discord", RodOfDiscordItem::new, properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BALEFIRE_AND_STEEL = registerControlItem("balefire_and_steel", BalefireAndSteelItem::new, properties -> properties.durability(256));
    public static final DeferredItem<Item> MYSTERYSHOVEL = registerControlItem("mysteryshovel", BrittleSpadeItem::new, properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> INGOT_U238M2 = registerControlItem("ingot_u238m2", UnstableItem::new, UnaryOperator.identity());
    public static final DeferredItem<Item> INGOT_ELECTRONIUM = registerControlItem("ingot_electronium", UnstableItem::new, UnaryOperator.identity());
    public static final DeferredItem<Item> NUGGET_U238M2 = registerSimplePartItem("nugget_u238m2");
    public static final DeferredItem<Item> HS_ELEMENTS = registerSimplePartItem("hs_elements");
    public static final DeferredItem<Item> HS_ARSENIC = registerSimplePartItem("hs_arsenic");
    public static final DeferredItem<Item> HS_VAULT = registerSimplePartItem("hs_vault");
    public static final DeferredItem<Item> COIN_RADIATION = registerSimpleConsumableItem("coin_radiation");
    public static final DeferredItem<Item> COIN_WORM = registerSimpleConsumableItem("coin_worm");
    public static final DeferredItem<Item> SPAWN_CHOPPER = registerConsumableItem("spawn_chopper",
        properties -> new BossSpawnItem<>(HbmEntityTypes.ENTITY_HUNTER_CHOPPER, 0, chopper -> {
        }, properties.stacksTo(1)));
    public static final DeferredItem<Item> SPAWN_WORM = registerConsumableItem("spawn_worm",
        properties -> new BossSpawnItem<>(HbmEntityTypes.ENTITY_BALLS_O_TRON, 0, worm -> {
        }, properties.stacksTo(1)));
    public static final DeferredItem<Item> SPAWN_UFO = registerConsumableItem("spawn_ufo",
        properties -> new BossSpawnItem<>(HbmEntityTypes.ENTITY_NTM_UFO, 35, ship -> ship.delay(100), properties.stacksTo(1)));
    public static final DeferredItem<Item> COIN_UFO = registerSimpleConsumableItem("coin_ufo");
    public static final DeferredItem<Item> PLATE_PAA = registerSimplePartItem("plate_paa");
    public static final DeferredItem<Item> PLATE_SCHRABIDIUM = registerSimplePartItem("plate_schrabidium");
    public static final DeferredItem<Item> PLATE_KEVLAR = registerSimplePartItem("plate_kevlar");
    public static final DeferredItem<Item> PLATE_POLYMER = registerSimplePartItem("plate_polymer");
    public static final DeferredItem<Item> PLATE_DESH = registerSimplePartItem("plate_desh");
    public static final DeferredItem<Item> PLATE_EUPHEMIUM = registerSimplePartItem("plate_euphemium");
    public static final DeferredItem<Item> PLATE_DINEUTRONIUM = registerSimplePartItem("plate_dineutronium");
    public static final DeferredItem<Item> CRYSTAL_SCHRARANIUM = registerSimplePartItem("crystal_schraranium");
    public static final DeferredItem<Item> CRYSTAL_SCHRABIDIUM = registerSimplePartItem("crystal_schrabidium");
    public static final DeferredItem<Item> CRYSTAL_TRIXITE = registerSimplePartItem("crystal_trixite");
    public static final DeferredItem<Item> CRYSTAL_OSMIRIDIUM = registerSimplePartItem("crystal_osmiridium");
    public static final DeferredItem<Item> GEM_VOLCANIC = registerSimplePartItem("gem_volcanic");
    public static final DeferredItem<Item> GUN_REVOLVER_IRON_AMMO = registerSimpleWeaponItem("gun_revolver_iron_ammo");
    public static final DeferredItem<Item> GUN_REVOLVER_AMMO = registerSimpleWeaponItem("gun_revolver_ammo");
    public static final DeferredItem<Item> GUN_REVOLVER_LEAD_AMMO = registerSimpleWeaponItem("gun_revolver_lead_ammo");
    public static final DeferredItem<Item> GUN_REVOLVER_GOLD_AMMO = registerSimpleWeaponItem("gun_revolver_gold_ammo");
    public static final DeferredItem<Item> GUN_REVOLVER_SCHRABIDIUM_AMMO = registerSimpleWeaponItem("gun_revolver_schrabidium_ammo");
    public static final DeferredItem<Item> GUN_REVOLVER_NIGHTMARE_AMMO = registerSimpleWeaponItem("gun_revolver_nightmare_ammo");
    public static final DeferredItem<Item> GUN_REVOLVER_NIGHTMARE2_AMMO = registerSimpleWeaponItem("gun_revolver_nightmare2_ammo");
    public static final DeferredItem<Item> GUN_REVOLVER_CURSED_AMMO = registerSimpleWeaponItem("gun_revolver_cursed_ammo");
    public static final DeferredItem<Item> GUN_MP_AMMO = registerSimpleWeaponItem("gun_mp_ammo");
    public static final DeferredItem<Item> GUN_SPARK_AMMO = registerSimpleWeaponItem("gun_spark_ammo");
    public static final DeferredItem<Item> GUN_EUTHANASIA_AMMO = registerSimpleWeaponItem("gun_euthanasia_ammo");
    public static final DeferredItem<Item> GUN_BF_AMMO = registerSimpleWeaponItem("gun_bf_ammo");
    public static final DeferredItem<Item> GUN_STINGER_AMMO = registerSimpleWeaponItem("gun_stinger_ammo");
    public static final DeferredItem<Item> GUN_XVL1456_AMMO = registerSimpleWeaponItem("gun_xvl1456_ammo");
    public static final DeferredItem<Item> GUN_HP_AMMO = registerSimpleWeaponItem("gun_hp_ammo");
    public static final DeferredItem<Item> GUN_DASH_AMMO = registerSimpleControlItem("gun_dash_ammo");
    public static final DeferredItem<Item> GUN_DEFABRICATOR_AMMO = registerSimpleWeaponItem("gun_defabricator_ammo");
    public static final DeferredItem<Item> GUN_CRYOLATOR_AMMO = registerSimpleWeaponItem("gun_cryolator_ammo");
    public static final DeferredItem<Item> GUN_JACK_AMMO = registerSimpleWeaponItem("gun_jack_ammo");
    public static final DeferredItem<Item> GUN_IMMOLATOR_AMMO = registerSimpleWeaponItem("gun_immolator_ammo");
    public static final DeferredItem<Item> GUN_OSIPR_AMMO = registerSimpleWeaponItem("gun_osipr_ammo");
    public static final DeferredItem<Item> GUN_OSIPR_AMMO2 = registerSimpleWeaponItem("gun_osipr_ammo2");
    public static final DeferredItem<Item> GUN_EMP_AMMO = registerSimpleWeaponItem("gun_emp_ammo");
    public static final DeferredItem<Item> FOLLY_SHELL = registerSimplePartItem("folly_shell");
    public static final DeferredItem<Item> FOLLY_BULLET = registerSimplePartItem("folly_bullet");
    public static final DeferredItem<Item> FOLLY_BULLET_NUCLEAR = registerSimplePartItem("folly_bullet_nuclear");
    public static final DeferredItem<Item> FOLLY_BULLET_DU = registerSimplePartItem("folly_bullet_du");
    public static final DeferredItem<Item> ENERGY_BALL = registerSimpleControlItem("energy_ball");
    public static final DeferredItem<Item> CHARGE_RAILGUN = registerSimpleWeaponItem("charge_railgun");
    public static final DeferredItem<Item> RUNE_BLANK = registerSimplePartItem("rune_blank");
    public static final DeferredItem<Item> RUNE_ISA = registerSimplePartItem("rune_isa");
    public static final DeferredItem<Item> RUNE_DAGAZ = registerSimplePartItem("rune_dagaz");
    public static final DeferredItem<Item> RUNE_HAGALAZ = registerSimplePartItem("rune_hagalaz");
    public static final DeferredItem<Item> RUNE_JERA = registerSimplePartItem("rune_jera");
    public static final DeferredItem<Item> RUNE_THURISAZ = registerSimplePartItem("rune_thurisaz");
    public static final DeferredItem<Item> DEBRIS_GRAPHITE = registerSimpleControlItem("debris_graphite");
    public static final DeferredItem<Item> DEBRIS_METAL = registerSimpleControlItem("debris_metal");
    public static final DeferredItem<Item> DEBRIS_FUEL = registerSimpleControlItem("debris_fuel");
    public static final DeferredItem<Item> RBMK_FUEL_EMPTY = registerSimpleControlItem("rbmk_fuel_empty");
    public static final DeferredItem<Item> PARTICLE_EMPTY = registerSimpleControlItem("particle_empty");
    public static final DeferredItem<Item> PARTICLE_HYDROGEN = registerSimpleControlItem("particle_hydrogen");
    public static final DeferredItem<Item> PARTICLE_COPPER = registerSimpleControlItem("particle_copper");
    public static final DeferredItem<Item> PARTICLE_LEAD = registerSimpleControlItem("particle_lead");
    public static final DeferredItem<Item> PARTICLE_APROTON = registerSimpleControlItem("particle_aproton");
    public static final DeferredItem<Item> PARTICLE_AELECTRON = registerSimpleControlItem("particle_aelectron");
    public static final DeferredItem<Item> PARTICLE_MUON = registerSimpleControlItem("particle_muon");
    public static final DeferredItem<Item> PARTICLE_AMAT = registerSimpleControlItem("particle_amat");
    public static final DeferredItem<Item> PARTICLE_ASCHRAB = registerSimpleControlItem("particle_aschrab");
    public static final DeferredItem<Item> PARTICLE_HIGGS = registerSimpleControlItem("particle_higgs");
    public static final DeferredItem<Item> PARTICLE_TACHYON = registerSimpleControlItem("particle_tachyon");
    public static final DeferredItem<Item> PARTICLE_DARK = registerSimpleControlItem("particle_dark");
    public static final DeferredItem<Item> PARTICLE_STRANGE = registerSimpleControlItem("particle_strange");
    public static final DeferredItem<Item> PARTICLE_SPARKTICLE = registerSimpleControlItem("particle_sparkticle");
    public static final DeferredItem<Item> KEY_RED = registerSimpleConsumableItem("key_red");
    public static final DeferredItem<Item> PIN = registerSimpleConsumableItem("pin");
    public static final DeferredItem<Item> MECH_KEY = registerSimpleConsumableItem("mech_key");
    public static final DeferredItem<Item> AMS_MUZZLE = registerSimpleControlItem("ams_muzzle");
    public static final DeferredItem<Item> GADGET_EXPLOSIVE = registerSimpleNukeItem("gadget_explosive");
    public static final DeferredItem<Item> MAN_EXPLOSIVE = registerSimpleNukeItem("man_explosive");
    public static final DeferredItem<Item> EGG_BALEFIRE_SHARD = registerSimpleNukeItem("egg_balefire_shard");
    public static final DeferredItem<Item> EGG_BALEFIRE = registerSimpleNukeItem("egg_balefire");
    public static final DeferredItem<Item> DEMON_CORE_CLOSED = registerSimpleNukeItem("demon_core_closed");
    public static final DeferredItem<Item> CUSTOM_TNT = registerSimpleNukeItem("custom_tnt");
    public static final DeferredItem<Item> CUSTOM_NUKE = registerSimpleNukeItem("custom_nuke");
    public static final DeferredItem<Item> CUSTOM_HYDRO = registerSimpleNukeItem("custom_hydro");
    public static final DeferredItem<Item> CUSTOM_AMAT = registerSimpleNukeItem("custom_amat");
    public static final DeferredItem<Item> CUSTOM_DIRTY = registerSimpleNukeItem("custom_dirty");
    public static final DeferredItem<Item> CUSTOM_SCHRAB = registerSimpleNukeItem("custom_schrab");
    public static final DeferredItem<Item> CUSTOM_SOL = registerSimpleNukeItem("custom_sol");
    public static final DeferredItem<Item> CUSTOM_EUPH = registerSimpleNukeItem("custom_euph");
    public static final DeferredItem<Item> CUSTOM_FALL = registerSimpleNukeItem("custom_fall");
    public static final DeferredItem<Item> MISSILE_ASSEMBLY = registerSimplePartItem("missile_assembly");
    public static final DeferredItem<Item> MISSILE_SOYUZ_LANDER = registerSimpleControlItem("missile_soyuz_lander");
    public static final DeferredItem<Item> WARHEAD_GENERIC_SMALL = registerSimplePartItem("warhead_generic_small");
    public static final DeferredItem<Item> WARHEAD_INCENDIARY_SMALL = registerSimplePartItem("warhead_incendiary_small");
    public static final DeferredItem<Item> WARHEAD_CLUSTER_SMALL = registerSimplePartItem("warhead_cluster_small");
    public static final DeferredItem<Item> WARHEAD_BUSTER_SMALL = registerSimplePartItem("warhead_buster_small");
    public static final DeferredItem<Item> WARHEAD_GENERIC_MEDIUM = registerSimplePartItem("warhead_generic_medium");
    public static final DeferredItem<Item> WARHEAD_INCENDIARY_MEDIUM = registerSimplePartItem("warhead_incendiary_medium");
    public static final DeferredItem<Item> WARHEAD_CLUSTER_MEDIUM = registerSimplePartItem("warhead_cluster_medium");
    public static final DeferredItem<Item> WARHEAD_BUSTER_MEDIUM = registerSimplePartItem("warhead_buster_medium");
    public static final DeferredItem<Item> WARHEAD_GENERIC_LARGE = registerSimplePartItem("warhead_generic_large");
    public static final DeferredItem<Item> WARHEAD_INCENDIARY_LARGE = registerSimplePartItem("warhead_incendiary_large");
    public static final DeferredItem<Item> WARHEAD_CLUSTER_LARGE = registerSimplePartItem("warhead_cluster_large");
    public static final DeferredItem<Item> WARHEAD_BUSTER_LARGE = registerSimplePartItem("warhead_buster_large");
    public static final DeferredItem<Item> WARHEAD_N2 = registerSimplePartItem("warhead_n2");
    public static final DeferredItem<Item> WARHEAD_NUCLEAR = registerSimplePartItem("warhead_nuclear");
    public static final DeferredItem<Item> WARHEAD_MIRVLET = registerSimplePartItem("warhead_mirvlet");
    public static final DeferredItem<Item> WARHEAD_MIRV = registerSimplePartItem("warhead_mirv");
    public static final DeferredItem<Item> WARHEAD_VOLCANO = registerSimplePartItem("warhead_volcano");
    public static final DeferredItem<Item> WARHEAD_THERMO_ENDO = registerSimplePartItem("warhead_thermo_endo");
    public static final DeferredItem<Item> WARHEAD_THERMO_EXO = registerSimplePartItem("warhead_thermo_exo");
    public static final DeferredItem<Item> THRUSTER_SMALL = registerSimplePartItem("thruster_small");
    public static final DeferredItem<Item> THRUSTER_MEDIUM = registerSimplePartItem("thruster_medium");
    public static final DeferredItem<Item> THRUSTER_LARGE = registerSimplePartItem("thruster_large");
    public static final DeferredItem<Item> HULL_SMALL_STEEL = registerSimplePartItem("hull_small_steel");
    public static final DeferredItem<Item> HULL_SMALL_ALUMINIUM = registerSimplePartItem("hull_small_aluminium");
    public static final DeferredItem<Item> HULL_BIG_STEEL = registerSimplePartItem("hull_big_steel");
    public static final DeferredItem<Item> MISSILE_SKIN_CAMO = registerSimpleControlItem("missile_skin_camo");
    public static final DeferredItem<Item> MISSILE_SKIN_DESERT = registerSimpleControlItem("missile_skin_desert");
    public static final DeferredItem<Item> MISSILE_SKIN_FLAMES = registerSimpleControlItem("missile_skin_flames");
    public static final DeferredItem<Item> MISSILE_SKIN_MANLY_PINK = registerSimpleControlItem("missile_skin_manly_pink");
    public static final DeferredItem<Item> MISSILE_SKIN_ORANGE_INSULATION = registerSimpleControlItem("missile_skin_orange_insulation");
    public static final DeferredItem<Item> MISSILE_SKIN_SLEEK = registerSimpleControlItem("missile_skin_sleek");
    public static final DeferredItem<Item> MISSILE_SKIN_SOVIET_GLORY = registerSimpleControlItem("missile_skin_soviet_glory");
    public static final DeferredItem<Item> MISSILE_SKIN_SOVIET_STANK = registerSimpleControlItem("missile_skin_soviet_stank");
    public static final DeferredItem<Item> MISSILE_SKIN_METAL = registerSimpleControlItem("missile_skin_metal");
    public static final DeferredItem<Item> FLAME_PONY = registerSimplePartItem("flame_pony");
    public static final DeferredItem<Item> FLAME_CONSPIRACY = registerSimplePartItem("flame_conspiracy");
    public static final DeferredItem<Item> FLAME_POLITICS = registerSimplePartItem("flame_politics");
    public static final DeferredItem<Item> FLAME_OPINION = registerSimplePartItem("flame_opinion");
    public static final DeferredItem<Item> BURNT_BARK = registerSimpleConsumableItem("burnt_bark");
    public static final DeferredItem<Item> BOOK_SECRET = registerSimpleConsumableItem("book_secret");
    public static final DeferredItem<Item> CRYSTAL_HORN = registerSimplePartItem("crystal_horn");
    public static final DeferredItem<Item> CRYSTAL_CHARRED = registerSimplePartItem("crystal_charred");
    public static final DeferredItem<Item> WATCH = registerSimpleConsumableItem("watch");
    public static final DeferredItem<Item> CHOPPER_HEAD = registerSimplePartItem("chopper_head");
    public static final DeferredItem<Item> CHOPPER_GUN = registerSimplePartItem("chopper_gun");
    public static final DeferredItem<Item> CHOPPER_TORSO = registerSimplePartItem("chopper_torso");
    public static final DeferredItem<Item> CHOPPER_TAIL = registerSimplePartItem("chopper_tail");
    public static final DeferredItem<Item> CHOPPER_WING = registerSimplePartItem("chopper_wing");
    public static final DeferredItem<Item> CHOPPER_BLADES = registerSimplePartItem("chopper_blades");
    public static final DeferredItem<Item> SHIMMER_HEAD = registerSimplePartItem("shimmer_head");
    public static final DeferredItem<Item> SHIMMER_AXE_HEAD = registerSimplePartItem("shimmer_axe_head");
    public static final DeferredItem<Item> SHIMMER_HANDLE = registerSimplePartItem("shimmer_handle");
    public static final DeferredItem<Item> TELEPAD = registerSimplePartItem("telepad");
    public static final DeferredItem<Item> ENTANGLEMENT_KIT = registerSimplePartItem("entanglement_kit");
    public static final DeferredItem<Item> BOB_METALWORKS = registerSimpleControlItem("bob_metalworks");
    public static final DeferredItem<Item> BOB_ASSEMBLY = registerSimpleControlItem("bob_assembly");
    public static final DeferredItem<Item> BOB_CHEMISTRY = registerSimpleControlItem("bob_chemistry");
    public static final DeferredItem<Item> BOB_OIL = registerSimpleControlItem("bob_oil");
    public static final DeferredItem<Item> BOB_NUCLEAR = registerSimpleControlItem("bob_nuclear");
    public static final DeferredItem<Item> DIGAMMA_SEE = registerSimpleControlItem("digamma_see");
    public static final DeferredItem<Item> DIGAMMA_FEEL = registerSimpleControlItem("digamma_feel");
    public static final DeferredItem<Item> DIGAMMA_KNOW = registerSimpleControlItem("digamma_know");
    public static final DeferredItem<Item> DIGAMMA_KAUAI_MOHO = registerSimpleControlItem("digamma_kauai_moho");
    public static final DeferredItem<Item> DIGAMMA_UP_ON_TOP = registerSimpleControlItem("digamma_up_on_top");
    public static final DeferredItem<Item> SMOKE1 = registerSimpleControlItem("smoke1");
    public static final DeferredItem<Item> SMOKE2 = registerSimpleControlItem("smoke2");
    public static final DeferredItem<Item> SMOKE3 = registerSimpleControlItem("smoke3");
    public static final DeferredItem<Item> SMOKE4 = registerSimpleControlItem("smoke4");
    public static final DeferredItem<Item> SMOKE5 = registerSimpleControlItem("smoke5");
    public static final DeferredItem<Item> SMOKE6 = registerSimpleControlItem("smoke6");
    public static final DeferredItem<Item> SMOKE7 = registerSimpleControlItem("smoke7");
    public static final DeferredItem<Item> SMOKE8 = registerSimpleControlItem("smoke8");
    public static final DeferredItem<Item> B_SMOKE1 = registerSimpleControlItem("b_smoke1");
    public static final DeferredItem<Item> B_SMOKE2 = registerSimpleControlItem("b_smoke2");
    public static final DeferredItem<Item> B_SMOKE3 = registerSimpleControlItem("b_smoke3");
    public static final DeferredItem<Item> B_SMOKE4 = registerSimpleControlItem("b_smoke4");
    public static final DeferredItem<Item> B_SMOKE5 = registerSimpleControlItem("b_smoke5");
    public static final DeferredItem<Item> B_SMOKE6 = registerSimpleControlItem("b_smoke6");
    public static final DeferredItem<Item> B_SMOKE7 = registerSimpleControlItem("b_smoke7");
    public static final DeferredItem<Item> B_SMOKE8 = registerSimpleControlItem("b_smoke8");
    public static final DeferredItem<Item> D_SMOKE1 = registerSimpleControlItem("d_smoke1");
    public static final DeferredItem<Item> D_SMOKE2 = registerSimpleControlItem("d_smoke2");
    public static final DeferredItem<Item> D_SMOKE3 = registerSimpleControlItem("d_smoke3");
    public static final DeferredItem<Item> D_SMOKE4 = registerSimpleControlItem("d_smoke4");
    public static final DeferredItem<Item> D_SMOKE5 = registerSimpleControlItem("d_smoke5");
    public static final DeferredItem<Item> D_SMOKE6 = registerSimpleControlItem("d_smoke6");
    public static final DeferredItem<Item> D_SMOKE7 = registerSimpleControlItem("d_smoke7");
    public static final DeferredItem<Item> D_SMOKE8 = registerSimpleControlItem("d_smoke8");
    public static final DeferredItem<Item> CLOUD1 = registerSimpleControlItem("cloud1");
    public static final DeferredItem<Item> CLOUD2 = registerSimpleControlItem("cloud2");
    public static final DeferredItem<Item> CLOUD3 = registerSimpleControlItem("cloud3");
    public static final DeferredItem<Item> CLOUD4 = registerSimpleControlItem("cloud4");
    public static final DeferredItem<Item> CLOUD5 = registerSimpleControlItem("cloud5");
    public static final DeferredItem<Item> CLOUD6 = registerSimpleControlItem("cloud6");
    public static final DeferredItem<Item> CLOUD7 = registerSimpleControlItem("cloud7");
    public static final DeferredItem<Item> CLOUD8 = registerSimpleControlItem("cloud8");
    public static final DeferredItem<Item> GASFLAME1 = registerSimpleControlItem("gasflame1");
    public static final DeferredItem<Item> GASFLAME2 = registerSimpleControlItem("gasflame2");
    public static final DeferredItem<Item> GASFLAME3 = registerSimpleControlItem("gasflame3");
    public static final DeferredItem<Item> GASFLAME4 = registerSimpleControlItem("gasflame4");
    public static final DeferredItem<Item> GASFLAME5 = registerSimpleControlItem("gasflame5");
    public static final DeferredItem<Item> GASFLAME6 = registerSimpleControlItem("gasflame6");
    public static final DeferredItem<Item> GASFLAME7 = registerSimpleControlItem("gasflame7");
    public static final DeferredItem<Item> GASFLAME8 = registerSimpleControlItem("gasflame8");
    public static final DeferredItem<Item> FLAME_1 = registerSimpleControlItem("flame_1");
    public static final DeferredItem<Item> FLAME_2 = registerSimpleControlItem("flame_2");
    public static final DeferredItem<Item> FLAME_3 = registerSimpleControlItem("flame_3");
    public static final DeferredItem<Item> FLAME_4 = registerSimpleControlItem("flame_4");
    public static final DeferredItem<Item> FLAME_5 = registerSimpleControlItem("flame_5");
    public static final DeferredItem<Item> FLAME_6 = registerSimpleControlItem("flame_6");
    public static final DeferredItem<Item> FLAME_7 = registerSimpleControlItem("flame_7");
    public static final DeferredItem<Item> FLAME_8 = registerSimpleControlItem("flame_8");
    public static final DeferredItem<Item> FLAME_9 = registerSimpleControlItem("flame_9");
    public static final DeferredItem<Item> FLAME_10 = registerSimpleControlItem("flame_10");
    public static final DeferredItem<Item> ORANGE1 = registerSimpleControlItem("orange1");
    public static final DeferredItem<Item> ORANGE2 = registerSimpleControlItem("orange2");
    public static final DeferredItem<Item> ORANGE3 = registerSimpleControlItem("orange3");
    public static final DeferredItem<Item> ORANGE4 = registerSimpleControlItem("orange4");
    public static final DeferredItem<Item> ORANGE5 = registerSimpleControlItem("orange5");
    public static final DeferredItem<Item> ORANGE6 = registerSimpleControlItem("orange6");
    public static final DeferredItem<Item> ORANGE7 = registerSimpleControlItem("orange7");
    public static final DeferredItem<Item> ORANGE8 = registerSimpleControlItem("orange8");
    public static final DeferredItem<Item> PC1 = registerSimpleControlItem("pc1");
    public static final DeferredItem<Item> PC2 = registerSimpleControlItem("pc2");
    public static final DeferredItem<Item> PC3 = registerSimpleControlItem("pc3");
    public static final DeferredItem<Item> PC4 = registerSimpleControlItem("pc4");
    public static final DeferredItem<Item> PC5 = registerSimpleControlItem("pc5");
    public static final DeferredItem<Item> PC6 = registerSimpleControlItem("pc6");
    public static final DeferredItem<Item> PC7 = registerSimpleControlItem("pc7");
    public static final DeferredItem<Item> PC8 = registerSimpleControlItem("pc8");
    public static final DeferredItem<Item> CHLORINE1 = registerSimpleControlItem("chlorine1");
    public static final DeferredItem<Item> CHLORINE2 = registerSimpleControlItem("chlorine2");
    public static final DeferredItem<Item> CHLORINE3 = registerSimpleControlItem("chlorine3");
    public static final DeferredItem<Item> CHLORINE4 = registerSimpleControlItem("chlorine4");
    public static final DeferredItem<Item> CHLORINE5 = registerSimpleControlItem("chlorine5");
    public static final DeferredItem<Item> CHLORINE6 = registerSimpleControlItem("chlorine6");
    public static final DeferredItem<Item> CHLORINE7 = registerSimpleControlItem("chlorine7");
    public static final DeferredItem<Item> CHLORINE8 = registerSimpleControlItem("chlorine8");
    public static final DeferredItem<Item> LN2_1 = registerSimpleControlItem("ln2_1");
    public static final DeferredItem<Item> LN2_2 = registerSimpleControlItem("ln2_2");
    public static final DeferredItem<Item> LN2_3 = registerSimpleControlItem("ln2_3");
    public static final DeferredItem<Item> LN2_4 = registerSimpleControlItem("ln2_4");
    public static final DeferredItem<Item> LN2_5 = registerSimpleControlItem("ln2_5");
    public static final DeferredItem<Item> LN2_6 = registerSimpleControlItem("ln2_6");
    public static final DeferredItem<Item> LN2_7 = registerSimpleControlItem("ln2_7");
    public static final DeferredItem<Item> LN2_8 = registerSimpleControlItem("ln2_8");
    public static final DeferredItem<Item> LN2_9 = registerSimpleControlItem("ln2_9");
    public static final DeferredItem<Item> LN2_10 = registerSimpleControlItem("ln2_10");
    public static final DeferredItem<Item> GAS1 = registerSimpleControlItem("gas1");
    public static final DeferredItem<Item> GAS2 = registerSimpleControlItem("gas2");
    public static final DeferredItem<Item> GAS3 = registerSimpleControlItem("gas3");
    public static final DeferredItem<Item> GAS4 = registerSimpleControlItem("gas4");
    public static final DeferredItem<Item> GAS5 = registerSimpleControlItem("gas5");
    public static final DeferredItem<Item> GAS6 = registerSimpleControlItem("gas6");
    public static final DeferredItem<Item> GAS7 = registerSimpleControlItem("gas7");
    public static final DeferredItem<Item> GAS8 = registerSimpleControlItem("gas8");
    public static final DeferredItem<Item> SPILL1 = registerSimpleControlItem("spill1");
    public static final DeferredItem<Item> SPILL2 = registerSimpleControlItem("spill2");
    public static final DeferredItem<Item> SPILL3 = registerSimpleControlItem("spill3");
    public static final DeferredItem<Item> SPILL4 = registerSimpleControlItem("spill4");
    public static final DeferredItem<Item> SPILL5 = registerSimpleControlItem("spill5");
    public static final DeferredItem<Item> SPILL6 = registerSimpleControlItem("spill6");
    public static final DeferredItem<Item> SPILL7 = registerSimpleControlItem("spill7");
    public static final DeferredItem<Item> SPILL8 = registerSimpleControlItem("spill8");
    public static final DeferredItem<Item> NOTHING = registerSimpleControlItem("nothing");
    public static final DeferredItem<Item> DUCC = registerSimpleControlItem("ducc");
    public static final DeferredItem<Item> DISCHARGE = registerSimpleControlItem("discharge");
    public static final DeferredItem<Item> UNDEFINED = registerSimplePartItem("undefined");

    // --- Bulk-ported food items (ItemFoodBase equivalents) ---
    public static final DeferredItem<Item> INGOT_SMORE = registerFoodPartItem("ingot_smore", 10, 20.0F);
    public static final DeferredItem<Item> BOMB_WAFFLE = registerFoodConsumableItem("bomb_waffle", 20, 0.0F);
    public static final DeferredItem<Item> SCHNITZEL_VEGAN = registerFoodConsumableItem("schnitzel_vegan", 3, 6.0F);
    public static final DeferredItem<Item> COTTON_CANDY = registerFoodConsumableItem("cotton_candy", 5, 0.0F);
    public static final DeferredItem<Item> APPLE_LEAD = registerFoodConsumableItem("apple_lead", 3, 0.0F);
    public static final DeferredItem<Item> APPLE_LEAD1 = registerFoodConsumableItem("apple_lead1", 5, 0.0F);
    public static final DeferredItem<Item> APPLE_LEAD2 = registerFoodConsumableItem("apple_lead2", 10, 0.0F);
    public static final DeferredItem<Item> APPLE_SCHRABIDIUM = registerFoodConsumableItem("apple_schrabidium", 5, 25.0F);
    public static final DeferredItem<Item> APPLE_SCHRABIDIUM1 = registerFoodConsumableItem("apple_schrabidium1", 10, 50.0F);
    public static final DeferredItem<Item> APPLE_SCHRABIDIUM2 = registerFoodConsumableItem("apple_schrabidium2", 20, 100.0F);

    // --- Bulk-ported IV/syringe consumables (ItemSimpleConsumable stragglers) ---
    public static final DeferredItem<Item> IV_EMPTY = registerInstantConsumableItem(
        "iv_empty",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> {
            livingEntity.hurt(level.damageSources().magic(), 5.0F);
            if (livingEntity instanceof Player player) {
                player.getInventory().add(new ItemStack(HbmItems.IV_BLOOD.get()));
            }
        },
        SoundEvents.PLAYER_HURT
    );
    public static final DeferredItem<Item> IV_BLOOD = registerInstantConsumableItem(
        "iv_blood",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> {
            livingEntity.heal(3.0F);
            if (livingEntity instanceof Player player) {
                player.getInventory().add(new ItemStack(HbmItems.IV_EMPTY.get()));
            }
        },
        SoundEvents.HONEY_DRINK
    );
    public static final DeferredItem<Item> IV_XP_EMPTY = registerInstantConsumableItem(
        "iv_xp_empty",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> {
            if (livingEntity instanceof Player player) {
                player.giveExperiencePoints(-100);
                player.getInventory().add(new ItemStack(HbmItems.IV_XP.get()));
            }
        },
        SoundEvents.HONEY_DRINK
    );
    public static final DeferredItem<Item> IV_XP = registerInstantConsumableItem(
        "iv_xp",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> {
            if (livingEntity instanceof Player player) {
                player.giveExperiencePoints(100);
                player.getInventory().add(new ItemStack(HbmItems.IV_XP_EMPTY.get()));
            }
        },
        SoundEvents.EXPERIENCE_ORB_PICKUP
    );

    // --- Bulk-ported ItemBattery stragglers (int-safe capacities only; spark_cell_25/100/1000/2500/10000/power and memory
    //     exceed Integer.MAX_VALUE and need a long-backed energy storage before they can be ported) ---
    public static final DeferredItem<Item> BATTERY_SCHRABIDIUM = registerBatteryItem("battery_schrabidium", 1000000, 5000, 5000);
    public static final DeferredItem<Item> BATTERY_SCHRABIDIUM_CELL = registerBatteryItem("battery_schrabidium_cell", 3000000, 15000, 15000);
    public static final DeferredItem<Item> BATTERY_SCHRABIDIUM_CELL_2 = registerBatteryItem("battery_schrabidium_cell_2", 6000000, 30000, 30000);
    public static final DeferredItem<Item> BATTERY_SCHRABIDIUM_CELL_4 = registerBatteryItem("battery_schrabidium_cell_4", 12000000, 60000, 60000);
    public static final DeferredItem<Item> BATTERY_TRIXITE = registerBatteryItem("battery_trixite", 5000000, 40000, 200000);
    public static final DeferredItem<Item> BATTERY_SPARK = registerBatteryItem("battery_spark", 100000000, 2000000, 2000000);
    public static final DeferredItem<Item> BATTERY_SPARK_CELL_6 = registerBatteryItem("battery_spark_cell_6", 600000000, 2000000, 2000000);
    public static final DeferredItem<Item> BATTERY_POTATO = registerBatteryItem("battery_potato", 100, 0, 100);
    public static final DeferredItem<Item> BATTERY_SU = registerBatteryItem("battery_su", 1500, 0, 100);
    public static final DeferredItem<Item> BATTERY_SU_L = registerBatteryItem("battery_su_l", 3500, 0, 100);
    public static final DeferredItem<Item> BATTERY_STEAM = registerBatteryItem("battery_steam", 60000, 3, 6000);
    public static final DeferredItem<Item> BATTERY_STEAM_LARGE = registerBatteryItem("battery_steam_large", 100000, 5, 10000);
    public static final DeferredItem<Item> ENERGY_CORE = registerBatteryItem("energy_core", 10000000, 0, 1000);

    // --- Bulk-ported ammo items (ItemAmmo; no gun/reload system exists yet, so these are inert crafting materials for now) ---
    public static final DeferredItem<Item> AMMO_357_DESH = registerSimpleWeaponItem("ammo_357_desh");
    public static final DeferredItem<Item> AMMO_4GAUGE_CANISTER = registerSimpleWeaponItem("ammo_4gauge_canister");
    public static final DeferredItem<Item> AMMO_4GAUGE_CLAW = registerSimpleWeaponItem("ammo_4gauge_claw");
    public static final DeferredItem<Item> AMMO_4GAUGE_VAMPIRE = registerSimpleWeaponItem("ammo_4gauge_vampire");
    public static final DeferredItem<Item> AMMO_4GAUGE_VOID = registerSimpleWeaponItem("ammo_4gauge_void");
    public static final DeferredItem<Item> AMMO_5MM_CHLOROPHYTE = registerSimpleWeaponItem("ammo_5mm_chlorophyte");
    public static final DeferredItem<Item> AMMO_9MM_CHLOROPHYTE = registerSimpleWeaponItem("ammo_9mm_chlorophyte");
    public static final DeferredItem<Item> AMMO_556_CHLOROPHYTE = registerSimpleWeaponItem("ammo_556_chlorophyte");
    public static final DeferredItem<Item> AMMO_556_FLECHETTE_CHLOROPHYTE = registerSimpleWeaponItem("ammo_556_flechette_chlorophyte");
    public static final DeferredItem<Item> AMMO_50AE_CHLOROPHYTE = registerSimpleWeaponItem("ammo_50ae_chlorophyte");
    public static final DeferredItem<Item> AMMO_50BMG_CHLOROPHYTE = registerSimpleWeaponItem("ammo_50bmg_chlorophyte");
    public static final DeferredItem<Item> AMMO_50BMG_FLECHETTE = registerSimpleWeaponItem("ammo_50bmg_flechette");
    public static final DeferredItem<Item> AMMO_50BMG_FLECHETTE_AM = registerSimpleWeaponItem("ammo_50bmg_flechette_am");
    public static final DeferredItem<Item> AMMO_50BMG_FLECHETTE_PO = registerSimpleWeaponItem("ammo_50bmg_flechette_po");
    public static final DeferredItem<Item> AMMO_44_CHLOROPHYTE = registerSimpleWeaponItem("ammo_44_chlorophyte");
    public static final DeferredItem<Item> AMMO_22LR_CHLOROPHYTE = registerSimpleWeaponItem("ammo_22lr_chlorophyte");
    public static final DeferredItem<Item> AMMO_ROCKET_CANISTER = registerSimpleWeaponItem("ammo_rocket_canister");
    public static final DeferredItem<Item> AMMO_20GAUGE = registerSimpleWeaponItem("ammo_20gauge");
    public static final DeferredItem<Item> AMMO_20GAUGE_SLUG = registerSimpleWeaponItem("ammo_20gauge_slug");
    public static final DeferredItem<Item> AMMO_20GAUGE_FLECHETTE = registerSimpleWeaponItem("ammo_20gauge_flechette");
    public static final DeferredItem<Item> AMMO_20GAUGE_INCENDIARY = registerSimpleWeaponItem("ammo_20gauge_incendiary");
    public static final DeferredItem<Item> AMMO_20GAUGE_EXPLOSIVE = registerSimpleWeaponItem("ammo_20gauge_explosive");
    public static final DeferredItem<Item> AMMO_20GAUGE_CAUSTIC = registerSimpleWeaponItem("ammo_20gauge_caustic");
    public static final DeferredItem<Item> AMMO_20GAUGE_SHOCK = registerSimpleWeaponItem("ammo_20gauge_shock");
    public static final DeferredItem<Item> AMMO_20GAUGE_WITHER = registerSimpleWeaponItem("ammo_20gauge_wither");
    public static final DeferredItem<Item> AMMO_20GAUGE_SLEEK = registerSimpleWeaponItem("ammo_20gauge_sleek");
    public static final DeferredItem<Item> AMMO_20GAUGE_SHRAPNEL = registerSimpleWeaponItem("ammo_20gauge_shrapnel");
    public static final DeferredItem<Item> AMMO_4GAUGE = registerSimpleWeaponItem("ammo_4gauge");
    public static final DeferredItem<Item> AMMO_4GAUGE_SLUG = registerSimpleWeaponItem("ammo_4gauge_slug");
    public static final DeferredItem<Item> AMMO_4GAUGE_FLECHETTE = registerSimpleWeaponItem("ammo_4gauge_flechette");
    public static final DeferredItem<Item> AMMO_4GAUGE_FLECHETTE_PHOSPHORUS = registerSimpleWeaponItem("ammo_4gauge_flechette_phosphorus");
    public static final DeferredItem<Item> AMMO_4GAUGE_EXPLOSIVE = registerSimpleWeaponItem("ammo_4gauge_explosive");
    public static final DeferredItem<Item> AMMO_4GAUGE_SEMTEX = registerSimpleWeaponItem("ammo_4gauge_semtex");
    public static final DeferredItem<Item> AMMO_4GAUGE_BALEFIRE = registerSimpleWeaponItem("ammo_4gauge_balefire");
    public static final DeferredItem<Item> AMMO_4GAUGE_KAMPF = registerSimpleWeaponItem("ammo_4gauge_kampf");
    public static final DeferredItem<Item> AMMO_4GAUGE_SLEEK = registerSimpleWeaponItem("ammo_4gauge_sleek");
    public static final DeferredItem<Item> AMMO_ROCKET_HE = registerSimpleWeaponItem("ammo_rocket_he");
    public static final DeferredItem<Item> AMMO_ROCKET_INCENDIARY = registerSimpleWeaponItem("ammo_rocket_incendiary");
    public static final DeferredItem<Item> AMMO_ROCKET_PHOSPHORUS = registerSimpleWeaponItem("ammo_rocket_phosphorus");
    public static final DeferredItem<Item> AMMO_ROCKET_SHRAPNEL = registerSimpleWeaponItem("ammo_rocket_shrapnel");
    public static final DeferredItem<Item> AMMO_ROCKET_EMP = registerSimpleWeaponItem("ammo_rocket_emp");
    public static final DeferredItem<Item> AMMO_ROCKET_GLARE = registerSimpleWeaponItem("ammo_rocket_glare");
    public static final DeferredItem<Item> AMMO_ROCKET_TOXIC = registerSimpleWeaponItem("ammo_rocket_toxic");
    public static final DeferredItem<Item> AMMO_ROCKET_SLEEK = registerSimpleWeaponItem("ammo_rocket_sleek");
    public static final DeferredItem<Item> AMMO_ROCKET_NUCLEAR = registerSimpleWeaponItem("ammo_rocket_nuclear");
    public static final DeferredItem<Item> AMMO_ROCKET_RPC = registerSimpleWeaponItem("ammo_rocket_rpc");
    public static final DeferredItem<Item> AMMO_GRENADE = registerSimpleWeaponItem("ammo_grenade");
    public static final DeferredItem<Item> AMMO_GRENADE_HE = registerSimpleWeaponItem("ammo_grenade_he");
    public static final DeferredItem<Item> AMMO_GRENADE_INCENDIARY = registerSimpleWeaponItem("ammo_grenade_incendiary");
    public static final DeferredItem<Item> AMMO_GRENADE_PHOSPHORUS = registerSimpleWeaponItem("ammo_grenade_phosphorus");
    public static final DeferredItem<Item> AMMO_GRENADE_TOXIC = registerSimpleWeaponItem("ammo_grenade_toxic");
    public static final DeferredItem<Item> AMMO_GRENADE_CONCUSSION = registerSimpleWeaponItem("ammo_grenade_concussion");
    public static final DeferredItem<Item> AMMO_GRENADE_FINNED = registerSimpleWeaponItem("ammo_grenade_finned");
    public static final DeferredItem<Item> AMMO_GRENADE_SLEEK = registerSimpleWeaponItem("ammo_grenade_sleek");
    public static final DeferredItem<Item> AMMO_GRENADE_NUCLEAR = registerSimpleWeaponItem("ammo_grenade_nuclear");
    public static final DeferredItem<Item> AMMO_GRENADE_TRACER = registerSimpleWeaponItem("ammo_grenade_tracer");
    public static final DeferredItem<Item> AMMO_GRENADE_KAMPF = registerSimpleWeaponItem("ammo_grenade_kampf");
    public static final DeferredItem<Item> AMMO_SHELL = registerSimpleWeaponItem("ammo_shell");
    public static final DeferredItem<Item> AMMO_SHELL_EXPLOSIVE = registerSimpleWeaponItem("ammo_shell_explosive");
    public static final DeferredItem<Item> AMMO_SHELL_APFSDS_T = registerSimpleWeaponItem("ammo_shell_apfsds_t");
    public static final DeferredItem<Item> AMMO_SHELL_APFSDS_DU = registerSimpleWeaponItem("ammo_shell_apfsds_du");
    public static final DeferredItem<Item> AMMO_SHELL_W9 = registerSimpleWeaponItem("ammo_shell_w9");
    public static final DeferredItem<Item> AMMO_DGK = registerSimpleWeaponItem("ammo_dgk");
    public static final DeferredItem<Item> AMMO_NUKE_LOW = registerSimpleWeaponItem("ammo_nuke_low");
    public static final DeferredItem<Item> AMMO_NUKE = registerSimpleWeaponItem("ammo_nuke");
    public static final DeferredItem<Item> AMMO_NUKE_HIGH = registerSimpleWeaponItem("ammo_nuke_high");
    public static final DeferredItem<Item> AMMO_NUKE_TOTS = registerSimpleWeaponItem("ammo_nuke_tots");
    public static final DeferredItem<Item> AMMO_NUKE_SAFE = registerSimpleWeaponItem("ammo_nuke_safe");
    public static final DeferredItem<Item> AMMO_NUKE_PUMPKIN = registerSimpleWeaponItem("ammo_nuke_pumpkin");
    public static final DeferredItem<Item> AMMO_MIRV = registerSimpleWeaponItem("ammo_mirv");
    public static final DeferredItem<Item> AMMO_MIRV_LOW = registerSimpleWeaponItem("ammo_mirv_low");
    public static final DeferredItem<Item> AMMO_MIRV_HIGH = registerSimpleWeaponItem("ammo_mirv_high");
    public static final DeferredItem<Item> AMMO_MIRV_SAFE = registerSimpleWeaponItem("ammo_mirv_safe");
    public static final DeferredItem<Item> AMMO_MIRV_SPECIAL = registerSimpleWeaponItem("ammo_mirv_special");
    public static final DeferredItem<Item> AMMO_FUEL = registerSimpleWeaponItem("ammo_fuel");
    public static final DeferredItem<Item> AMMO_FUEL_NAPALM = registerSimpleWeaponItem("ammo_fuel_napalm");
    public static final DeferredItem<Item> AMMO_FUEL_PHOSPHORUS = registerSimpleWeaponItem("ammo_fuel_phosphorus");
    public static final DeferredItem<Item> AMMO_FUEL_VAPORIZER = registerSimpleWeaponItem("ammo_fuel_vaporizer");
    public static final DeferredItem<Item> AMMO_FUEL_GAS = registerSimpleWeaponItem("ammo_fuel_gas");
    public static final DeferredItem<Item> AMMO_DART = registerSimpleWeaponItem("ammo_dart");
    public static final DeferredItem<Item> AMMO_12GAUGE = registerSimpleWeaponItem("ammo_12gauge");
    public static final DeferredItem<Item> AMMO_12GAUGE_INCENDIARY = registerSimpleWeaponItem("ammo_12gauge_incendiary");
    public static final DeferredItem<Item> AMMO_12GAUGE_SHRAPNEL = registerSimpleWeaponItem("ammo_12gauge_shrapnel");
    public static final DeferredItem<Item> AMMO_12GAUGE_DU = registerSimpleWeaponItem("ammo_12gauge_du");
    public static final DeferredItem<Item> AMMO_12GAUGE_SLEEK = registerSimpleWeaponItem("ammo_12gauge_sleek");
    public static final DeferredItem<Item> AMMO_12GAUGE_MARAUDER = registerSimpleWeaponItem("ammo_12gauge_marauder");
    public static final DeferredItem<Item> AMMO_22LR = registerSimpleWeaponItem("ammo_22lr");
    public static final DeferredItem<Item> AMMO_22LR_AP = registerSimpleWeaponItem("ammo_22lr_ap");
    public static final DeferredItem<Item> AMMO_44 = registerSimpleWeaponItem("ammo_44");
    public static final DeferredItem<Item> AMMO_44_AP = registerSimpleWeaponItem("ammo_44_ap");
    public static final DeferredItem<Item> AMMO_44_DU = registerSimpleWeaponItem("ammo_44_du");
    public static final DeferredItem<Item> AMMO_44_PHOSPHORUS = registerSimpleWeaponItem("ammo_44_phosphorus");
    public static final DeferredItem<Item> AMMO_44_PIP = registerSimpleWeaponItem("ammo_44_pip");
    public static final DeferredItem<Item> AMMO_44_BJ = registerSimpleWeaponItem("ammo_44_bj");
    public static final DeferredItem<Item> AMMO_44_SILVER = registerSimpleWeaponItem("ammo_44_silver");
    public static final DeferredItem<Item> AMMO_44_ROCKET = registerSimpleWeaponItem("ammo_44_rocket");
    public static final DeferredItem<Item> AMMO_44_STAR = registerSimpleWeaponItem("ammo_44_star");
    public static final DeferredItem<Item> AMMO_9MM = registerSimpleWeaponItem("ammo_9mm");
    public static final DeferredItem<Item> AMMO_9MM_AP = registerSimpleWeaponItem("ammo_9mm_ap");
    public static final DeferredItem<Item> AMMO_9MM_DU = registerSimpleWeaponItem("ammo_9mm_du");
    public static final DeferredItem<Item> AMMO_9MM_ROCKET = registerSimpleWeaponItem("ammo_9mm_rocket");
    public static final DeferredItem<Item> AMMO_556 = registerSimpleWeaponItem("ammo_556");
    public static final DeferredItem<Item> AMMO_556_PHOSPHORUS = registerSimpleWeaponItem("ammo_556_phosphorus");
    public static final DeferredItem<Item> AMMO_556_AP = registerSimpleWeaponItem("ammo_556_ap");
    public static final DeferredItem<Item> AMMO_556_DU = registerSimpleWeaponItem("ammo_556_du");
    public static final DeferredItem<Item> AMMO_556_STAR = registerSimpleWeaponItem("ammo_556_star");
    public static final DeferredItem<Item> AMMO_556_SLEEK = registerSimpleWeaponItem("ammo_556_sleek");
    public static final DeferredItem<Item> AMMO_556_TRACER = registerSimpleWeaponItem("ammo_556_tracer");
    public static final DeferredItem<Item> AMMO_556_FLECHETTE = registerSimpleWeaponItem("ammo_556_flechette");
    public static final DeferredItem<Item> AMMO_556_FLECHETTE_INCENDIARY = registerSimpleWeaponItem("ammo_556_flechette_incendiary");
    public static final DeferredItem<Item> AMMO_556_FLECHETTE_PHOSPHORUS = registerSimpleWeaponItem("ammo_556_flechette_phosphorus");
    public static final DeferredItem<Item> AMMO_556_FLECHETTE_DU = registerSimpleWeaponItem("ammo_556_flechette_du");
    public static final DeferredItem<Item> AMMO_556_FLECHETTE_SLEEK = registerSimpleWeaponItem("ammo_556_flechette_sleek");
    public static final DeferredItem<Item> AMMO_556_K = registerSimpleWeaponItem("ammo_556_k");
    public static final DeferredItem<Item> AMMO_50BMG = registerSimpleWeaponItem("ammo_50bmg");
    public static final DeferredItem<Item> AMMO_50BMG_INCENDIARY = registerSimpleWeaponItem("ammo_50bmg_incendiary");
    public static final DeferredItem<Item> AMMO_50BMG_PHOSPHORUS = registerSimpleWeaponItem("ammo_50bmg_phosphorus");
    public static final DeferredItem<Item> AMMO_50BMG_EXPLOSIVE = registerSimpleWeaponItem("ammo_50bmg_explosive");
    public static final DeferredItem<Item> AMMO_50BMG_DU = registerSimpleWeaponItem("ammo_50bmg_du");
    public static final DeferredItem<Item> AMMO_50BMG_STAR = registerSimpleWeaponItem("ammo_50bmg_star");
    public static final DeferredItem<Item> AMMO_50BMG_SLEEK = registerSimpleWeaponItem("ammo_50bmg_sleek");
    public static final DeferredItem<Item> AMMO_75BOLT = registerSimpleWeaponItem("ammo_75bolt");
    public static final DeferredItem<Item> AMMO_75BOLT_INCENDIARY = registerSimpleWeaponItem("ammo_75bolt_incendiary");
    public static final DeferredItem<Item> AMMO_75BOLT_HE = registerSimpleWeaponItem("ammo_75bolt_he");
    public static final DeferredItem<Item> AMMO_50BMG_AP = registerSimpleWeaponItem("ammo_50bmg_ap");
    public static final DeferredItem<Item> AMMO_5MM = registerSimpleWeaponItem("ammo_5mm");
    public static final DeferredItem<Item> AMMO_5MM_EXPLOSIVE = registerSimpleWeaponItem("ammo_5mm_explosive");
    public static final DeferredItem<Item> AMMO_5MM_DU = registerSimpleWeaponItem("ammo_5mm_du");
    public static final DeferredItem<Item> AMMO_5MM_STAR = registerSimpleWeaponItem("ammo_5mm_star");
    public static final DeferredItem<Item> AMMO_50AE = registerSimpleWeaponItem("ammo_50ae");
    public static final DeferredItem<Item> AMMO_50AE_AP = registerSimpleWeaponItem("ammo_50ae_ap");
    public static final DeferredItem<Item> AMMO_50AE_DU = registerSimpleWeaponItem("ammo_50ae_du");
    public static final DeferredItem<Item> AMMO_50AE_STAR = registerSimpleWeaponItem("ammo_50ae_star");
    public static final DeferredItem<Item> AMMO_FOLLY = registerSimpleWeaponItem("ammo_folly");
    public static final DeferredItem<Item> AMMO_FOLLY_NUCLEAR = registerSimpleWeaponItem("ammo_folly_nuclear");
    public static final DeferredItem<Item> AMMO_FOLLY_DU = registerSimpleWeaponItem("ammo_folly_du");

    // --- Grenades; what they do is in the grenades data map ---
    public static final DeferredItem<Item> GRENADE_GENERIC = registerGrenade("grenade_generic", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_STRONG = registerGrenade("grenade_strong", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_FRAG = registerGrenade("grenade_frag", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_FIRE = registerGrenade("grenade_fire", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_SHRAPNEL = registerGrenade("grenade_shrapnel", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_CLUSTER = registerGrenade("grenade_cluster", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_FLARE = registerGrenade("grenade_flare", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_ELECTRIC = registerGrenade("grenade_electric", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_POISON = registerGrenade("grenade_poison", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_GAS = registerGrenade("grenade_gas", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_CLOUD = registerGrenade("grenade_cloud", Rarity.RARE);
    public static final DeferredItem<Item> GRENADE_PINK_CLOUD = registerGrenade("grenade_pink_cloud", Rarity.EPIC);
    public static final DeferredItem<Item> GRENADE_SMART = registerGrenade("grenade_smart", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_MIRV = registerGrenade("grenade_mirv", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_BREACH = registerGrenade("grenade_breach", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_BURST = registerGrenade("grenade_burst", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_PULSE = registerGrenade("grenade_pulse", Rarity.UNCOMMON);
    public static final DeferredItem<Item> GRENADE_PLASMA = registerGrenade("grenade_plasma", Rarity.EPIC);
    public static final DeferredItem<Item> GRENADE_TAU = registerGrenade("grenade_tau", Rarity.UNCOMMON);
    public static final DeferredItem<Item> GRENADE_SCHRABIDIUM = registerGrenade("grenade_schrabidium", Rarity.RARE);
    public static final DeferredItem<Item> GRENADE_NUKE = registerGrenade("grenade_nuke", Rarity.UNCOMMON);
    public static final DeferredItem<Item> GRENADE_LEMON = registerGrenade("grenade_lemon", Rarity.UNCOMMON);
    public static final DeferredItem<Item> GRENADE_GASCAN = registerGrenade("grenade_gascan", Rarity.UNCOMMON);
    public static final DeferredItem<Item> GRENADE_MK2 = registerGrenade("grenade_mk2", Rarity.UNCOMMON);
    public static final DeferredItem<Item> GRENADE_ASCHRAB = registerGrenade("grenade_aschrab", Rarity.RARE);
    public static final DeferredItem<Item> GRENADE_NUCLEAR = registerGrenade("grenade_nuclear", Rarity.UNCOMMON);
    public static final DeferredItem<Item> GRENADE_ZOMG = registerGrenade("grenade_zomg", Rarity.EPIC);
    public static final DeferredItem<Item> GRENADE_SOLINIUM = registerGrenade("grenade_solinium", Rarity.EPIC);
    public static final DeferredItem<Item> GRENADE_BLACK_HOLE = registerGrenade("grenade_black_hole", Rarity.EPIC);
    public static final DeferredItem<Item> GRENADE_IF_GENERIC = registerGrenade("grenade_if_generic", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_HE = registerGrenade("grenade_if_he", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_BOUNCY = registerGrenade("grenade_if_bouncy", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_STICKY = registerGrenade("grenade_if_sticky", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_IMPACT = registerGrenade("grenade_if_impact", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_INCENDIARY = registerGrenade("grenade_if_incendiary", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_TOXIC = registerGrenade("grenade_if_toxic", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_CONCUSSION = registerGrenade("grenade_if_concussion", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_BRIMSTONE = registerGrenade("grenade_if_brimstone", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_MYSTERY = registerGrenade("grenade_if_mystery", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_HOPWIRE = registerGrenade("grenade_if_hopwire", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_SPARK = registerGrenade("grenade_if_spark", Rarity.COMMON);
    public static final DeferredItem<Item> GRENADE_IF_NULL = registerGrenade("grenade_if_null", Rarity.COMMON);

    // --- Bulk-ported gun items (ItemGunBase; no firing/ammo-compatibility system yet, durability preserved where the legacy declaration set one) ---
    public static final DeferredItem<Item> GUN_SUPERSHOTGUN = registerGunItem("gun_supershotgun", 3000);
    public static final DeferredItem<Item> GUN_JSHOTGUN = registerGunItem("gun_jshotgun", 3000);
    public static final DeferredItem<Item> GUN_MINIGUN = registerGunItem("gun_minigun", 10000);
    public static final DeferredItem<Item> GUN_AVENGER = registerGunItem("gun_avenger", 15000);
    public static final DeferredItem<Item> GUN_LACUNAE = registerGunItem("gun_lacunae", 25000);
    public static final DeferredItem<Item> GUN_OSIPR = registerGunItem("gun_osipr", 10000);
    public static final DeferredItem<Item> GUN_B92 = registerGunItem("gun_b92", () -> new EnergyGunItem(new Item.Properties().stacksTo(1), false));
    public static final DeferredItem<Item> GUN_B93 = registerGunItem("gun_b93", () -> new EnergyGunItem(new Item.Properties().stacksTo(1), true));
    public static final DeferredItem<Item> GUN_B92_AMMO = registerGunItem("gun_b92_ammo", () -> new EnergyCellItem(new Item.Properties()));
    public static final DeferredItem<Item> GUN_XVL1456 = registerGunItem("gun_xvl1456", 6000);
    public static final DeferredItem<Item> GUN_EGON = registerGunItem("gun_egon", 10000);
    public static final DeferredItem<Item> GUN_VORTEX = registerGunItem("gun_vortex", 10000);
    public static final DeferredItem<Item> CC_PLASMA_GUN = registerGunItem("cc_plasma_gun", 10000);
    public static final DeferredItem<Item> GUN_SPARK = registerGunItem("gun_spark");
    public static final DeferredItem<Item> GUN_HP = registerGunItem("gun_hp");
    public static final DeferredItem<Item> GUN_DEFABRICATOR = registerGunItem("gun_defabricator");
    public static final DeferredItem<Item> GUN_EUTHANASIA = registerGunItem("gun_euthanasia");
    public static final DeferredItem<Item> GUN_STINGER = registerGunItem("gun_stinger", 500);
    public static final DeferredItem<Item> GUN_SKYSTINGER = registerGunItem("gun_skystinger", 1000);
    public static final DeferredItem<Item> GUN_BRIMSTONE = registerGunItem("gun_brimstone");
    public static final DeferredItem<Item> GUN_CRYOLATOR = registerGunItem("gun_cryolator");
    public static final DeferredItem<Item> GUN_JACK = registerGunItem("gun_jack");
    public static final DeferredItem<Item> GUN_IMMOLATOR = registerGunItem("gun_immolator");
    public static final DeferredItem<Item> GUN_REVOLVER_INVERTED = registerGunItem("gun_revolver_inverted", 500);
    public static final DeferredItem<Item> GUN_LEVER_ACTION_SONATA = registerGunItem("gun_lever_action_sonata", 500);
    public static final DeferredItem<Item> GUN_BOLT_ACTION_SATURNITE = registerGunItem("gun_bolt_action_saturnite", 2500);
    public static final DeferredItem<Item> GUN_FOLLY = registerGunItem("gun_folly");
    public static final DeferredItem<Item> GUN_DAMPFMASCHINE = registerGunItem("gun_dampfmaschine");
    public static final DeferredItem<Item> GUN_DARTER = registerGunItem("gun_darter", () -> new DartGunItem(new Item.Properties().durability(1000)));
    public static final DeferredItem<Item> GUN_REVOLVER_IRON = registerGunItem("gun_revolver_iron", 2000);
    public static final DeferredItem<Item> GUN_REVOLVER = registerGunItem("gun_revolver", 3500);
    public static final DeferredItem<Item> GUN_REVOLVER_SATURNITE = registerGunItem("gun_revolver_saturnite", 3500);
    public static final DeferredItem<Item> GUN_REVOLVER_GOLD = registerGunItem("gun_revolver_gold", 2500);
    public static final DeferredItem<Item> GUN_REVOLVER_LEAD = registerGunItem("gun_revolver_lead", 2000);
    public static final DeferredItem<Item> GUN_REVOLVER_SCHRABIDIUM = registerGunItem("gun_revolver_schrabidium", 7500);
    public static final DeferredItem<Item> GUN_REVOLVER_CURSED = registerGunItem("gun_revolver_cursed", 5000);
    public static final DeferredItem<Item> GUN_REVOLVER_NIGHTMARE = registerGunItem("gun_revolver_nightmare", 4000);
    public static final DeferredItem<Item> GUN_REVOLVER_NIGHTMARE2 = registerGunItem("gun_revolver_nightmare2", 4000);
    public static final DeferredItem<Item> GUN_REVOLVER_PIP = registerGunItem("gun_revolver_pip", 4000);
    public static final DeferredItem<Item> GUN_REVOLVER_NOPIP = registerGunItem("gun_revolver_nopip", 2500);
    public static final DeferredItem<Item> GUN_REVOLVER_BLACKJACK = registerGunItem("gun_revolver_blackjack", 4000);
    public static final DeferredItem<Item> GUN_REVOLVER_SILVER = registerGunItem("gun_revolver_silver", 4000);
    public static final DeferredItem<Item> GUN_REVOLVER_RED = registerGunItem("gun_revolver_red", 4000);
    public static final DeferredItem<Item> GUN_DEAGLE = registerGunItem("gun_deagle", 2500);
    public static final DeferredItem<Item> GUN_FLECHETTE = registerGunItem("gun_flechette", 7000);
    public static final DeferredItem<Item> GUN_AR15 = registerGunItem("gun_ar15", 100000);
    public static final DeferredItem<Item> GUN_UBOINIK = registerGunItem("gun_uboinik", 1500);
    public static final DeferredItem<Item> GUN_KS23 = registerGunItem("gun_ks23", 3000);
    public static final DeferredItem<Item> GUN_SAUER = registerGunItem("gun_sauer", 3000);
    public static final DeferredItem<Item> GUN_CALAMITY = registerGunItem("gun_calamity", 2000);
    public static final DeferredItem<Item> GUN_CALAMITY_DUAL = registerGunItem("gun_calamity_dual", 3500);
    public static final DeferredItem<Item> GUN_BOLT_ACTION = registerGunItem("gun_bolt_action", 3000);
    public static final DeferredItem<Item> GUN_BOLT_ACTION_GREEN = registerGunItem("gun_bolt_action_green", 2500);
    public static final DeferredItem<Item> GUN_UZI = registerGunItem("gun_uzi", 3000);
    public static final DeferredItem<Item> GUN_UZI_SILENCER = registerGunItem("gun_uzi_silencer", 3000);
    public static final DeferredItem<Item> GUN_UZI_SATURNITE = registerGunItem("gun_uzi_saturnite", 4500);
    public static final DeferredItem<Item> GUN_UZI_SATURNITE_SILENCER = registerGunItem("gun_uzi_saturnite_silencer", 4500);
    public static final DeferredItem<Item> GUN_MP40 = registerGunItem("gun_mp40", 2500);
    public static final DeferredItem<Item> GUN_THOMPSON = registerGunItem("gun_thompson", 2500);
    public static final DeferredItem<Item> GUN_RPG = registerGunItem("gun_rpg", 140);
    public static final DeferredItem<Item> GUN_KARL = registerGunItem("gun_karl", 500);
    public static final DeferredItem<Item> GUN_PANZERSCHRECK = registerGunItem("gun_panzerschreck", 260);
    public static final DeferredItem<Item> GUN_QUADRO = registerGunItem("gun_quadro", 500);
    public static final DeferredItem<Item> GUN_LEVER_ACTION = registerGunItem("gun_lever_action", 2000);
    public static final DeferredItem<Item> GUN_LEVER_ACTION_DARK = registerGunItem("gun_lever_action_dark", 2500);
    public static final DeferredItem<Item> GUN_HK69 = registerGunItem("gun_hk69", 300);
    public static final DeferredItem<Item> GUN_FATMAN = registerGunItem("gun_fatman", 1000);
    public static final DeferredItem<Item> GUN_PROTO = registerGunItem("gun_proto", 1000);
    public static final DeferredItem<Item> GUN_MIRV = registerGunItem("gun_mirv", 1000);
    public static final DeferredItem<Item> GUN_BF = registerGunItem("gun_bf", 1000);
    public static final DeferredItem<Item> GUN_ZOMG = registerGunItem("gun_zomg", 100000);
    public static final DeferredItem<Item> GUN_MP = registerGunItem("gun_mp", 10000);
    public static final DeferredItem<Item> GUN_BOLTER = registerGunItem("gun_bolter", 10000);
    public static final DeferredItem<Item> GUN_FLAMER = registerGunItem("gun_flamer", 1000);
    public static final DeferredItem<Item> GUN_EMP = registerGunItem("gun_emp", 1500);

    // --- Parts of custom missiles; what they do is in the missile_parts data map ---
    public static final DeferredItem<Item> MISSILE_CUSTOM = ITEMS.registerItem("missile_custom", properties -> new CustomMissileItem(properties.stacksTo(1)));

    static {
        for (String part : new String[] {
            "mp_thruster_10_kerosene",
            "mp_thruster_10_solid",
            "mp_thruster_10_xenon",
            "mp_thruster_15_kerosene",
            "mp_thruster_15_kerosene_dual",
            "mp_thruster_15_kerosene_triple",
            "mp_thruster_15_solid",
            "mp_thruster_15_solid_hexdecuple",
            "mp_thruster_15_hydrogen",
            "mp_thruster_15_hydrogen_dual",
            "mp_thruster_15_balefire_short",
            "mp_thruster_15_balefire",
            "mp_thruster_15_balefire_large",
            "mp_thruster_15_balefire_large_rad",
            "mp_thruster_20_kerosene",
            "mp_thruster_20_kerosene_dual",
            "mp_thruster_20_kerosene_triple",
            "mp_thruster_20_solid",
            "mp_thruster_20_solid_multi",
            "mp_thruster_20_solid_multier",
            "mp_stability_10_flat",
            "mp_stability_10_cruise",
            "mp_stability_10_space",
            "mp_stability_15_flat",
            "mp_stability_15_thin",
            "mp_stability_15_soyuz",
            "mp_fuselage_10_kerosene",
            "mp_fuselage_10_kerosene_camo",
            "mp_fuselage_10_kerosene_desert",
            "mp_fuselage_10_kerosene_sky",
            "mp_fuselage_10_kerosene_flames",
            "mp_fuselage_10_kerosene_insulation",
            "mp_fuselage_10_kerosene_sleek",
            "mp_fuselage_10_kerosene_metal",
            "mp_fuselage_10_kerosene_taint",
            "mp_fuselage_10_solid",
            "mp_fuselage_10_solid_flames",
            "mp_fuselage_10_solid_insulation",
            "mp_fuselage_10_solid_sleek",
            "mp_fuselage_10_solid_soviet_glory",
            "mp_fuselage_10_solid_cathedral",
            "mp_fuselage_10_solid_moonlit",
            "mp_fuselage_10_solid_battery",
            "mp_fuselage_10_solid_duracell",
            "mp_fuselage_10_xenon",
            "mp_fuselage_10_xenon_bhole",
            "mp_fuselage_10_long_kerosene",
            "mp_fuselage_10_long_kerosene_camo",
            "mp_fuselage_10_long_kerosene_desert",
            "mp_fuselage_10_long_kerosene_sky",
            "mp_fuselage_10_long_kerosene_flames",
            "mp_fuselage_10_long_kerosene_insulation",
            "mp_fuselage_10_long_kerosene_sleek",
            "mp_fuselage_10_long_kerosene_metal",
            "mp_fuselage_10_long_kerosene_dash",
            "mp_fuselage_10_long_kerosene_taint",
            "mp_fuselage_10_long_kerosene_vap",
            "mp_fuselage_10_long_solid",
            "mp_fuselage_10_long_solid_flames",
            "mp_fuselage_10_long_solid_insulation",
            "mp_fuselage_10_long_solid_sleek",
            "mp_fuselage_10_long_solid_soviet_glory",
            "mp_fuselage_10_long_solid_bullet",
            "mp_fuselage_10_long_solid_silvermoonlight",
            "mp_fuselage_10_15_kerosene",
            "mp_fuselage_10_15_solid",
            "mp_fuselage_10_15_hydrogen",
            "mp_fuselage_10_15_balefire",
            "mp_fuselage_15_kerosene",
            "mp_fuselage_15_kerosene_camo",
            "mp_fuselage_15_kerosene_desert",
            "mp_fuselage_15_kerosene_sky",
            "mp_fuselage_15_kerosene_insulation",
            "mp_fuselage_15_kerosene_metal",
            "mp_fuselage_15_kerosene_decorated",
            "mp_fuselage_15_kerosene_steampunk",
            "mp_fuselage_15_kerosene_polite",
            "mp_fuselage_15_kerosene_blackjack",
            "mp_fuselage_15_kerosene_lambda",
            "mp_fuselage_15_kerosene_minuteman",
            "mp_fuselage_15_kerosene_pip",
            "mp_fuselage_15_kerosene_taint",
            "mp_fuselage_15_kerosene_yuck",
            "mp_fuselage_15_solid",
            "mp_fuselage_15_solid_insulation",
            "mp_fuselage_15_solid_desh",
            "mp_fuselage_15_solid_soviet_glory",
            "mp_fuselage_15_solid_soviet_stank",
            "mp_fuselage_15_solid_faust",
            "mp_fuselage_15_solid_silvermoonlight",
            "mp_fuselage_15_solid_snowy",
            "mp_fuselage_15_solid_panorama",
            "mp_fuselage_15_solid_roses",
            "mp_fuselage_15_hydrogen",
            "mp_fuselage_15_hydrogen_cathedral",
            "mp_fuselage_15_balefire",
            "mp_fuselage_15_20_kerosene",
            "mp_fuselage_15_20_kerosene_magnusson",
            "mp_fuselage_15_20_solid",
            "mp_warhead_10_he",
            "mp_warhead_10_incendiary",
            "mp_warhead_10_buster",
            "mp_warhead_10_nuclear",
            "mp_warhead_10_nuclear_large",
            "mp_warhead_10_taint",
            "mp_warhead_10_cloud",
            "mp_warhead_15_he",
            "mp_warhead_15_incendiary",
            "mp_warhead_15_nuclear",
            "mp_warhead_15_nuclear_shark",
            "mp_warhead_15_thermo",
            "mp_warhead_15_mirv",
            "mp_warhead_15_boxcar",
            "mp_warhead_15_n2",
            "mp_warhead_15_balefire",
            "mp_warhead_15_volcano",
            "mp_c_1",
            "mp_c_2",
            "mp_c_3",
            "mp_c_4",
            "mp_c_5",
        }) {
            MISSILE_TAB_DYNAMIC_ITEMS.add(ITEMS.registerItem(part, properties -> new MissilePartItem(properties.stacksTo(1))));
        }
    }

    public static final DeferredItem<Item> LOOT_10 = registerKit("loot_10", MISSILE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> LOOT_15 = registerKit("loot_15", MISSILE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> LOOT_MISC = registerKit("loot_misc", MISSILE_TAB_DYNAMIC_ITEMS);

    // --- Bulk-ported standard missile items (ItemMissileStandard) ---
    public static final DeferredItem<Item> MISSILE_GENERIC = registerSimpleMissileItem("missile_generic");
    public static final DeferredItem<Item> MISSILE_STRONG = registerSimpleMissileItem("missile_strong");
    public static final DeferredItem<Item> MISSILE_BURST = registerSimpleMissileItem("missile_burst");
    public static final DeferredItem<Item> MISSILE_INCENDIARY = registerSimpleMissileItem("missile_incendiary");
    public static final DeferredItem<Item> MISSILE_INCENDIARY_STRONG = registerSimpleMissileItem("missile_incendiary_strong");
    public static final DeferredItem<Item> MISSILE_INFERNO = registerSimpleMissileItem("missile_inferno");
    public static final DeferredItem<Item> MISSILE_CLUSTER = registerSimpleMissileItem("missile_cluster");
    public static final DeferredItem<Item> MISSILE_CLUSTER_STRONG = registerSimpleMissileItem("missile_cluster_strong");
    public static final DeferredItem<Item> MISSILE_RAIN = registerSimpleMissileItem("missile_rain");
    public static final DeferredItem<Item> MISSILE_BUSTER = registerSimpleMissileItem("missile_buster");
    public static final DeferredItem<Item> MISSILE_BUSTER_STRONG = registerSimpleMissileItem("missile_buster_strong");
    public static final DeferredItem<Item> MISSILE_DRILL = registerSimpleMissileItem("missile_drill");
    public static final DeferredItem<Item> MISSILE_N2 = registerSimpleMissileItem("missile_n2");
    public static final DeferredItem<Item> MISSILE_NUCLEAR_CLUSTER = registerSimpleMissileItem("missile_nuclear_cluster");
    public static final DeferredItem<Item> MISSILE_VOLCANO = registerSimpleMissileItem("missile_volcano");
    public static final DeferredItem<Item> MISSILE_ENDO = registerSimpleMissileItem("missile_endo");
    public static final DeferredItem<Item> MISSILE_EXO = registerSimpleMissileItem("missile_exo");
    public static final DeferredItem<Item> MISSILE_DOOMSDAY = registerSimpleMissileItem("missile_doomsday");
    public static final DeferredItem<Item> MISSILE_TAINT = registerSimpleMissileItem("missile_taint");
    public static final DeferredItem<Item> MISSILE_MICRO = registerSimpleMissileItem("missile_micro");
    public static final DeferredItem<Item> MISSILE_BHOLE = registerSimpleMissileItem("missile_bhole");
    public static final DeferredItem<Item> MISSILE_SCHRABIDIUM = registerSimpleMissileItem("missile_schrabidium");
    public static final DeferredItem<Item> MISSILE_EMP = registerSimpleMissileItem("missile_emp");
    public static final DeferredItem<Item> MISSILE_EMP_STRONG = registerSimpleMissileItem("missile_emp_strong");
    public static final DeferredItem<Item> MISSILE_ANTI_BALLISTIC = registerSimpleMissileItem("missile_anti_ballistic");
    public static final DeferredItem<Item> MISSILE_CARRIER = registerSimpleMissileItem("missile_carrier");

    // --- Bulk-ported starter kit items (ItemStarterKit; 'give kit contents' behavior not carried over) ---
    public static final DeferredItem<Item> STEALTH_BOY = registerSimpleConsumableItem("stealth_boy", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> EUPHEMIUM_KIT = ITEMS.register("euphemium_kit", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> GRENADE_KIT = registerKit("grenade_kit", WEAPON_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> GADGET_KIT = registerKit("gadget_kit", NUKE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> BOY_KIT = registerKit("boy_kit", NUKE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> MAN_KIT = registerKit("man_kit", NUKE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> MIKE_KIT = registerKit("mike_kit", NUKE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> TSAR_KIT = registerKit("tsar_kit", NUKE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> PROTOTYPE_KIT = registerKit("prototype_kit", NUKE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> FLEIJA_KIT = registerKit("fleija_kit", NUKE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> SOLINIUM_KIT = registerKit("solinium_kit", NUKE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> BALEFIRE_KIT = registerSimpleNukeItem("balefire_kit");
    public static final DeferredItem<Item> MULTI_KIT = registerSimpleNukeItem("multi_kit");
    public static final DeferredItem<Item> CUSTOM_KIT = registerSimpleNukeItem("custom_kit");
    public static final DeferredItem<BlockItem> STRUCT_LAUNCHER_CORE = registerMissileTabItem(ITEMS.registerSimpleBlockItem("struct_launcher_core", HbmBlocks.STRUCT_LAUNCHER_CORE));
    public static final DeferredItem<BlockItem> STRUCT_LAUNCHER_CORE_LARGE = registerMissileTabItem(ITEMS.registerSimpleBlockItem("struct_launcher_core_large", HbmBlocks.STRUCT_LAUNCHER_CORE_LARGE));
    public static final DeferredItem<BlockItem> COMPACT_LAUNCHER = registerMissileTabItem(ITEMS.registerSimpleBlockItem("compact_launcher", HbmBlocks.COMPACT_LAUNCHER));
    public static final DeferredItem<BlockItem> LAUNCH_TABLE = registerMissileTabItem(ITEMS.registerSimpleBlockItem("launch_table", HbmBlocks.LAUNCH_TABLE));
    public static final DeferredItem<BlockItem> MACHINE_MISSILE_ASSEMBLY = registerMissileTabItem(ITEMS.registerSimpleBlockItem("machine_missile_assembly", HbmBlocks.MACHINE_MISSILE_ASSEMBLY));
    public static final DeferredItem<BlockItem> LAUNCH_PAD = registerMissileTabItem(ITEMS.registerSimpleBlockItem("launch_pad", HbmBlocks.LAUNCH_PAD));
    public static final DeferredItem<DesignatorItem> DESIGNATOR = registerDesignator("designator", DesignatorItem.Kind.SHORT_RANGE);
    public static final DeferredItem<DesignatorItem> DESIGNATOR_RANGE = registerDesignator("designator_range", DesignatorItem.Kind.LONG_RANGE);
    public static final DeferredItem<DesignatorItem> DESIGNATOR_MANUAL = registerDesignator("designator_manual", DesignatorItem.Kind.MANUAL);
    public static final DeferredItem<Item> MISSILE_KIT = registerSimpleMissileItem("missile_kit");
    public static final DeferredItem<Item> T45_KIT = registerSimpleConsumableItem("t45_kit", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> HAZMAT_KIT = registerKit("hazmat_kit", CONSUMABLE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> HAZMAT_RED_KIT = registerKit("hazmat_red_kit", CONSUMABLE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> HAZMAT_GREY_KIT = registerKit("hazmat_grey_kit", CONSUMABLE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> NUKE_STARTER_KIT = registerKit("nuke_starter_kit", CONSUMABLE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> NUKE_ADVANCED_KIT = registerKit("nuke_advanced_kit", CONSUMABLE_TAB_DYNAMIC_ITEMS);
    public static final DeferredItem<Item> LETTER = registerSimpleConsumableItem("letter", properties -> properties.stacksTo(1));

    // --- Electric tools: no durability, but every use takes energy. ---
    private static final int ELEC_CAPACITY = 500_000;
    public static final DeferredItem<Item> ELEC_SWORD = registerToolItem("elec_sword",
        properties -> new PoweredToolItem(HbmToolTiers.ELEC, null, ItemAbilities.DEFAULT_SWORD_ACTIONS, ELEC_CAPACITY, 1000, 100, properties), () -> weaponProperties(15.0D, -2.4D, 0.0D));
    public static final DeferredItem<Item> ELEC_PICKAXE = registerToolItem("elec_pickaxe",
        properties -> new PoweredToolItem(HbmToolTiers.ELEC, BlockTags.MINEABLE_WITH_PICKAXE, ItemAbilities.DEFAULT_PICKAXE_ACTIONS, ELEC_CAPACITY, 1000, 100, properties), () -> weaponProperties(10.0D, -2.8D, 0.0D));
    public static final DeferredItem<Item> ELEC_AXE = registerToolItem("elec_axe",
        properties -> new PoweredToolItem(HbmToolTiers.ELEC, BlockTags.MINEABLE_WITH_AXE, ItemAbilities.DEFAULT_AXE_ACTIONS, ELEC_CAPACITY, 1000, 100, properties), () -> weaponProperties(12.5D, -2.8D, 0.0D));
    public static final DeferredItem<Item> ELEC_SHOVEL = registerToolItem("elec_shovel",
        properties -> new PoweredToolItem(HbmToolTiers.ELEC, BlockTags.MINEABLE_WITH_SHOVEL, ItemAbilities.DEFAULT_SHOVEL_ACTIONS, ELEC_CAPACITY, 1000, 100, properties), () -> weaponProperties(7.5D, -2.8D, 0.0D));
    public static final DeferredItem<Item> DRAX = registerDrax("drax", 15.0D, 500_000_000, 100_000, 5_000);
    public static final DeferredItem<Item> DRAX_MK2 = registerDrax("drax_mk2", 20.0D, 1_000_000_000, 250_000, 7_500);
    public static final DeferredItem<Item> DRAX_MK3 = registerDrax("drax_mk3", 20.0D, Integer.MAX_VALUE, 500_000, 10_000);

    private static DeferredItem<Item> registerDrax(String name, double attackDamage, int capacity, int chargeRate, int consumption) {
        return registerToolItem(name, properties -> new PoweredToolItem(HbmToolTiers.ELECTERRA, HbmTags.modBlock("mineable/miner"),
            ItemAbilities.DEFAULT_PICKAXE_ACTIONS, capacity, chargeRate, consumption, properties), () -> weaponProperties(attackDamage, -2.8D, -0.05D));
    }

    // --- Weapons and tools with behaviour of their own ---
    public static final DeferredItem<Item> REDSTONE_SWORD = registerToolItem("redstone_sword", properties -> new RedstoneSwordItem(Tiers.STONE, properties), () -> weaponProperties(4.0D, -2.4D, 0.0D));
    public static final DeferredItem<Item> BIG_SWORD = registerSwordItem("big_sword", Tiers.DIAMOND);
    public static final DeferredItem<Item> SCHRABIDIUM_HOE = registerHoeItem("schrabidium_hoe", HbmToolTiers.SCHRABIDIUM);
    public static final DeferredItem<Item> MATCHSTICK = registerControlItem("matchstick", MatchstickItem::new, UnaryOperator.identity());
    public static final DeferredItem<Item> CRUCIBLE = registerToolItem("crucible", properties -> new CrucibleItem(HbmToolTiers.CRUCIBLE, properties), () -> new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> HS_SWORD = registerToolItem("hs_sword", properties -> new CleavingSwordItem(HbmToolTiers.CRUCIBLE, properties), () -> weaponProperties(10.0D, -2.4D, 1.0D));
    public static final DeferredItem<Item> HF_SWORD = registerToolItem("hf_sword", properties -> new CleavingSwordItem(HbmToolTiers.CRUCIBLE, properties), () -> weaponProperties(15.0D, -2.4D, 1.0D));
    public static final DeferredItem<Item> BOLTGUN = registerControlItem("boltgun", BoltgunItem::new, properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> REACTOR_SENSOR = registerConsumable("reactor_sensor", properties -> new ReactorSensorItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> LINKER = registerConsumable("linker", properties -> new TelelinkerItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> WIRING_RED_COPPER = registerConsumable("wiring_red_copper", WiringItem::new);
    public static final DeferredItem<Item> MIRROR_TOOL = registerConsumable("mirror_tool", properties -> new MirrorToolItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> GUN_KIT_1 = registerConsumable("gun_kit_1", properties -> new GunKitItem(properties.stacksTo(16), 0.1F, HbmSoundEvents.ITEM_SPRAY));
    public static final DeferredItem<Item> GUN_KIT_2 = registerConsumable("gun_kit_2", properties -> new GunKitItem(properties.stacksTo(16), 0.5F, HbmSoundEvents.ITEM_REPAIR));
    public static final DeferredItem<Item> WEAPONIZED_STARBLASTER_CELL = registerWeaponItem("weaponized_starblaster_cell", properties -> new RiggedCellItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> GUN_MOIST_NUGGET = registerConsumable("gun_moist_nugget", properties -> new LoreItem(properties.food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).build())));

    // --- Diagnostics and other tools ---
    public static final DeferredItem<Item> OIL_DETECTOR = registerConsumable("oil_detector", properties -> new OilDetectorItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> COLTASS = registerConsumable("coltass", properties -> new ColtassItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> LUNG_DIAGNOSTIC = registerConsumable("lung_diagnostic", properties -> new LungDiagnosticItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> ANALYZER = registerConsumable("analyzer", properties -> new AnalyzerItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> MELTDOWN_TOOL = registerConsumable("meltdown_tool", properties -> new MeltdownToolItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> REACHER = registerConsumable("reacher", properties -> new LoreItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> BOBMAZON_MATERIALS = registerConsumable("bobmazon_materials", properties -> new BobmazonCatalogItem(BobmazonOffer.Catalog.MATERIALS, properties.stacksTo(1)));
    public static final DeferredItem<Item> BOBMAZON_MACHINES = registerConsumable("bobmazon_machines", properties -> new BobmazonCatalogItem(BobmazonOffer.Catalog.MACHINES, properties.stacksTo(1)));
    public static final DeferredItem<Item> BOBMAZON_WEAPONS = registerConsumable("bobmazon_weapons", properties -> new BobmazonCatalogItem(BobmazonOffer.Catalog.WEAPONS, properties.stacksTo(1)));
    public static final DeferredItem<Item> BOBMAZON_TOOLS = registerConsumable("bobmazon_tools", properties -> new BobmazonCatalogItem(BobmazonOffer.Catalog.TOOLS, properties.stacksTo(1)));
    public static final DeferredItem<Item> BOBMAZON_HIDDEN = registerConsumable("bobmazon_hidden", properties -> new BobmazonCatalogItem(BobmazonOffer.Catalog.HIDDEN, properties.stacksTo(1)));
    /** In the creative tabs once for each {@link com.hbm.guide.GuideBook}. */
    public static final DeferredItem<Item> BOOK_GUIDE_BOOK = ITEMS.registerItem("book_guide_book", properties -> new GuideBookItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> WAND_D = registerConsumable("wand_d", properties -> new DebugWandItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> WAND_S = registerConsumable("wand_s", properties -> new StructureWandItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> WAND_K = registerConsumable("wand_k", properties -> new BuildingWandItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> DETONATOR_DEADMAN = registerNukeItem("detonator_deadman", () -> new DeadmanDetonatorItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> DETONATOR_DE = registerNukeItem("detonator_de", () -> new LoreItem(new Item.Properties().stacksTo(1)));

    // --- Things to drink, eat and inject ---
    private static DeferredItem<Item> registerConsumable(String name, Function<Item.Properties, Item> factory) {
        DeferredItem<Item> item = ITEMS.registerItem(name, factory);
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerMeal(String name, int nutrition, float saturation, java.util.function.Consumer<LivingEntity> effect, UnaryOperator<Item.Properties> propertiesFactory) {
        return registerConsumable(name, properties -> new EffectFoodItem(
            propertiesFactory.apply(properties).food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible().build()), effect));
    }


    // --- Locks ---
    public static final DeferredItem<Item> KEY = registerConsumable("key", properties -> new KeyItem(properties.stacksTo(1), false));
    public static final DeferredItem<Item> KEY_FAKE = registerConsumable("key_fake", properties -> new KeyItem(properties.stacksTo(1), true));
    public static final DeferredItem<Item> KEY_KIT = registerConsumable("key_kit", properties -> new KeyKitItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> PADLOCK_RUSTY = registerConsumable("padlock_rusty", properties -> new PadlockItem(properties.stacksTo(1).component(HbmDataComponents.PICK_CHANCE.get(), 1.0F)));
    public static final DeferredItem<Item> PADLOCK = registerConsumable("padlock", properties -> new PadlockItem(properties.stacksTo(1).component(HbmDataComponents.PICK_CHANCE.get(), 0.1F)));
    public static final DeferredItem<Item> PADLOCK_REINFORCED = registerConsumable("padlock_reinforced", properties -> new PadlockItem(properties.stacksTo(1).component(HbmDataComponents.PICK_CHANCE.get(), 0.02F)));
    public static final DeferredItem<Item> PADLOCK_UNBREAKABLE = registerConsumable("padlock_unbreakable", properties -> new PadlockItem(properties.stacksTo(1).component(HbmDataComponents.PICK_CHANCE.get(), 0.0F)));
    public static final DeferredItem<Item> SIREN_TRACK = ITEMS.registerItem("siren_track", properties -> new SirenTrackItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> RECORD_LC = registerConsumable("record_lc", properties -> new Item(properties.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "lc")))));
    public static final DeferredItem<Item> RECORD_SS = registerConsumable("record_ss", properties -> new Item(properties.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "ss")))));
    public static final DeferredItem<Item> RECORD_VC = registerConsumable("record_vc", properties -> new Item(properties.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "vc")))));
    public static final DeferredItem<Item> RECORD_GLASS = registerConsumable("record_glass", properties -> new Item(properties.stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "glass")))));

    // --- Things that come from above ---
    public static final DeferredItem<Item> BOMB_CALLER = ITEMS.registerItem("bomb_caller", properties -> new BombCallerItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> CRATE_CALLER = registerConsumable("crate_caller", properties -> new CrateCallerItem(properties.durability(4)));
    public static final DeferredItem<Item> METEOR_REMOTE = registerConsumable("meteor_remote", properties -> new MeteorRemoteItem(properties.durability(2)));
    public static final DeferredItem<Item> BISMUTH_TOOL = registerConsumable("bismuth_tool", properties -> new MagneticExtractorItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> CONTAINMENT_BOX = ITEMS.registerSimpleItem("containment_box", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> DEFUSER = registerNukeItem("defuser", () -> new ToolingItem(new Item.Properties().durability(100), Toolable.Tool.DEFUSER));
    public static final DeferredItem<Item> DEFUSER_DESH = registerNukeItem("defuser_desh", () -> new ToolingItem(new Item.Properties().stacksTo(1), Toolable.Tool.DEFUSER));

    public static final DeferredItem<BlockItem> CRATE = ITEMS.registerSimpleBlockItem("crate", HbmBlocks.CRATE);
    public static final DeferredItem<BlockItem> CRATE_WEAPON = ITEMS.registerSimpleBlockItem("crate_weapon", HbmBlocks.CRATE_WEAPON);
    public static final DeferredItem<BlockItem> CRATE_LEAD = ITEMS.registerSimpleBlockItem("crate_lead", HbmBlocks.CRATE_LEAD);
    public static final DeferredItem<BlockItem> CRATE_METAL = ITEMS.registerSimpleBlockItem("crate_metal", HbmBlocks.CRATE_METAL);
    public static final DeferredItem<BlockItem> CRATE_RED = ITEMS.registerSimpleBlockItem("crate_red", HbmBlocks.CRATE_RED);
    public static final DeferredItem<BlockItem> CRATE_CAN = ITEMS.registerSimpleBlockItem("crate_can", HbmBlocks.CRATE_CAN);
    public static final DeferredItem<BlockItem> CRATE_JUNGLE = ITEMS.registerSimpleBlockItem("crate_jungle", HbmBlocks.CRATE_JUNGLE);
    public static final DeferredItem<BlockItem> CRATE_AMMO = ITEMS.registerSimpleBlockItem("crate_ammo", HbmBlocks.CRATE_AMMO);
    public static final DeferredItem<BlockItem> MACHINE_KEYFORGE = ITEMS.registerSimpleBlockItem("machine_keyforge", HbmBlocks.MACHINE_KEYFORGE);
    public static final DeferredItem<BlockItem> MACHINE_SIREN = ITEMS.registerSimpleBlockItem("machine_siren", HbmBlocks.MACHINE_SIREN);
    public static final DeferredItem<Item> CRASHED_BOMB_BALEFIRE = registerNukeItem("crashed_bomb_balefire", () -> new MeshBlockItem(HbmBlocks.CRASHED_BOMB_BALEFIRE.get(), new Item.Properties()));
    public static final DeferredItem<Item> CRASHED_BOMB_CONVENTIONAL = registerNukeItem("crashed_bomb_conventional", () -> new MeshBlockItem(HbmBlocks.CRASHED_BOMB_CONVENTIONAL.get(), new Item.Properties()));
    public static final DeferredItem<Item> CRASHED_BOMB_NUKE = registerNukeItem("crashed_bomb_nuke", () -> new MeshBlockItem(HbmBlocks.CRASHED_BOMB_NUKE.get(), new Item.Properties()));
    public static final DeferredItem<Item> CRASHED_BOMB_SALTED = registerNukeItem("crashed_bomb_salted", () -> new MeshBlockItem(HbmBlocks.CRASHED_BOMB_SALTED.get(), new Item.Properties()));
    public static final DeferredItem<Item> DOOR_METAL = registerConsumable("door_metal", properties -> new DoubleHighBlockItem(HbmBlocks.DOOR_METAL.get(), properties));
    public static final DeferredItem<Item> DOOR_OFFICE = registerConsumable("door_office", properties -> new DoubleHighBlockItem(HbmBlocks.DOOR_OFFICE.get(), properties));
    public static final DeferredItem<Item> DOOR_BUNKER = registerConsumable("door_bunker", properties -> new DoubleHighBlockItem(HbmBlocks.DOOR_BUNKER.get(), properties));

    public static final DeferredItem<Item> CANTEEN_13 = registerConsumable("canteen_13", properties -> new CanteenItem(properties.durability(60), 5.0F, List.of()));
    public static final DeferredItem<Item> CANTEEN_VODKA = registerConsumable("canteen_vodka", properties -> new CanteenItem(properties.durability(180), 0.0F, List.of(
        () -> new MobEffectInstance(MobEffects.CONFUSION, 200, 0),
        () -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 2)
    )));
    public static final DeferredItem<Item> CANTEEN_FAB = registerConsumable("canteen_fab", properties -> new CanteenItem(properties.durability(120), 10.0F, List.of(
        () -> new MobEffectInstance(MobEffects.CONFUSION, 300, 0),
        () -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 2),
        () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 2),
        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1)
    )));
    public static final DeferredItem<Item> SYRINGE_TAINT = registerConsumable("syringe_taint", properties -> new InjectionItem(properties, HbmSoundEvents.ITEM_SYRINGE, living -> {
        living.addEffect(new MobEffectInstance(HbmMobEffects.TAINT, 1200, 0));
        living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
    }, List.of(() -> new ItemStack(HbmItems.SYRINGE_METAL_EMPTY.get()), () -> new ItemStack(HbmItems.BOTTLE2_EMPTY.get()))));
    public static final DeferredItem<Item> SYRINGE_MKUNICORN = registerConsumable("syringe_mkunicorn",
        properties -> new InjectionItem(properties.stacksTo(1), HbmSoundEvents.ITEM_SYRINGE, Disease::infect, List.of()));
    public static final DeferredItem<Item> EUPHEMIUM_STOPPER = registerConsumable("euphemium_stopper", properties -> new StopperItem(properties.stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<Item> CBT_DEVICE = registerInstantConsumableItem("cbt_device", properties -> properties.stacksTo(1),
        (level, living) -> living.addEffect(new MobEffectInstance(HbmMobEffects.BANG, 30, 0)), HbmSoundEvents.ITEM_VICE);
    public static final DeferredItem<Item> CHOCOLATE_MILK = registerInstantConsumableItem("chocolate_milk", UnaryOperator.identity(),
        (level, living) -> level.explode(living, living.getX(), living.getY(), living.getZ(), 50.0F, true, net.minecraft.world.level.Level.ExplosionInteraction.TNT), net.minecraft.sounds.SoundEvents.GENERIC_DRINK);
    public static final DeferredItem<Item> PEAS = registerConsumable("peas", PeasItem::new);
    public static final DeferredItem<Item> PANCAKE = registerConsumable("pancake",
        properties -> new PancakeItem(properties.food(new FoodProperties.Builder().nutrition(20).saturationModifier(20.0F).alwaysEdible().build())));
    public static final DeferredItem<Item> APPLE_EUPHEMIUM = registerMeal("apple_euphemium", 20, 100.0F, living -> {
        living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 127));
        living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0));
        living.addEffect(new MobEffectInstance(MobEffects.SATURATION, MobEffectInstance.INFINITE_DURATION, 0));
    }, properties -> properties.stacksTo(1).rarity(Rarity.EPIC).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true));
    public static final DeferredItem<Item> BALEFIRE_SCRAMBLED = registerMeal("balefire_scrambled", 30, 0.6F, living -> eatBalefire(living, 15, 4, 25), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BALEFIRE_AND_HAM = registerMeal("balefire_and_ham", 60, 0.6F, living -> eatBalefire(living, 60, 16, 50), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> TEM_FLAKES = registerMeal("tem_flakes", 0, 0.0F, living -> living.heal(2.0F), UnaryOperator.identity());
    public static final DeferredItem<Item> TEM_FLAKES1 = registerMeal("tem_flakes1", 0, 0.0F, living -> living.heal(2.0F), UnaryOperator.identity());
    public static final DeferredItem<Item> TEM_FLAKES2 = registerMeal("tem_flakes2", 0, 0.0F, living -> living.heal(living.getMaxHealth()), UnaryOperator.identity());

    /** Whoever eats it is the only one who can survive that. */
    private static void eatBalefire(LivingEntity living, int minutes, int radaway, int radius) {
        living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
        living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, minutes * 60 * 20, 10));
        living.addEffect(new MobEffectInstance(HbmMobEffects.RADAWAY, minutes * 60 * 20, radaway));
        if (living.level() instanceof net.minecraft.server.level.ServerLevel level) {
            com.hbm.entity.effect.BalefireExplosionEntity.detonate(level, living.position(), radius);
        }
    }

    // --- Batteries whose capacity does not fit Forge Energy are as large as it allows ---
    public static final DeferredItem<Item> BATTERY_SPARK_CELL_25 = registerBatteryItem("battery_spark_cell_25", Integer.MAX_VALUE, 2_000_000, 2_000_000);
    public static final DeferredItem<Item> BATTERY_SPARK_CELL_100 = registerBatteryItem("battery_spark_cell_100", Integer.MAX_VALUE, 5_000_000, 5_000_000);
    public static final DeferredItem<Item> BATTERY_SPARK_CELL_1000 = registerBatteryItem("battery_spark_cell_1000", Integer.MAX_VALUE, 50_000_000, 50_000_000);
    public static final DeferredItem<Item> BATTERY_SPARK_CELL_2500 = registerBatteryItem("battery_spark_cell_2500", Integer.MAX_VALUE, 500_000_000, 500_000_000);
    public static final DeferredItem<Item> BATTERY_SPARK_CELL_10000 = registerBatteryItem("battery_spark_cell_10000", Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);
    public static final DeferredItem<Item> BATTERY_SPARK_CELL_POWER = registerBatteryItem("battery_spark_cell_power", Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);
    /** Only given by commands, like it always was. */
    public static final DeferredItem<Item> MEMORY = ITEMS.registerItem("memory", properties -> new BatteryItem(properties.stacksTo(1), Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE));
    public static final DeferredItem<Item> BATTERY_POTATOS = registerControlItem("battery_potatos", properties -> new PotatosItem(properties, 5_000, 0, 100), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> HEV_BATTERY = registerControlItem("hev_battery", properties -> new FusionCoreItem(properties, 150_000), properties -> properties.stacksTo(4));
    public static final DeferredItem<Item> FUSION_CORE = registerControlItem("fusion_core", properties -> new FusionCoreItem(properties, 2_500_000), properties -> properties.stacksTo(1));

    // --- Chicago Pile rods, pellets for the Watz reactor ---
    public static final DeferredItem<Item> PILE_ROD_URANIUM = registerLoreControlItem("pile_rod_uranium", UnaryOperator.identity());
    public static final DeferredItem<Item> PILE_ROD_PLUTONIUM = registerLoreControlItem("pile_rod_plutonium", UnaryOperator.identity());
    public static final DeferredItem<Item> PILE_ROD_SOURCE = registerLoreControlItem("pile_rod_source", UnaryOperator.identity());
    public static final DeferredItem<Item> PILE_ROD_BORON = registerLoreControlItem("pile_rod_boron", UnaryOperator.identity());

    static {
        for (String fuel : new String[] {"schrabidium", "hes", "mes", "les", "hen", "meu", "mep", "lead", "boron", "du", "pu241", "amf", "amrg"}) {
            registerControlItem("watz_pellet_" + fuel, WatzPelletItem::new, properties -> properties.stacksTo(16));
            registerLoreControlItem("watz_pellet_depleted_" + fuel, properties -> properties.stacksTo(16));
        }
    }

    // --- Odds and ends ---
    public static final DeferredItem<Item> DEMON_CORE_OPEN = registerNukeItem("demon_core_open", () -> new DropReactionItem(new Item.Properties(), item -> {
        if (!item.level().isClientSide() && item.onGround()) {
            item.setItem(new ItemStack(HbmItems.DEMON_CORE_CLOSED.get(), item.getItem().getCount()));
            item.spawnAtLocation(HbmRBMKItems.SCREWDRIVER.get());
        }
    }));
    public static final DeferredItem<Item> BETA = ITEMS.registerItem("beta", properties -> new DropReactionItem(properties.stacksTo(1), net.minecraft.world.entity.Entity::discard));
    public static final DeferredItem<Item> POLAROID = ITEMS.registerItem("polaroid", properties -> new PolaroidItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> GLITCH = ITEMS.registerItem("glitch", properties -> new GlitchItem(properties.stacksTo(1)));
    public static final DeferredItem<Item> RAG = ITEMS.registerItem("rag", properties -> new RagItem(properties, () -> HbmItems.RAG_DAMP.get(), () -> HbmItems.RAG_PISS.get()));

    static {
        PARTS_TAB_DYNAMIC_ITEMS.add(RAG);
        CONSUMABLE_TAB_DYNAMIC_ITEMS.addAll(List.of(POLAROID, GLITCH));
        for (String tier : new String[] {"clay", "stone", "iron", "silver", "gold", "desh", "schrab", "buff", "dnt"}) {
            registerLoreConsumableItem("coin_siege_" + tier, UnaryOperator.identity());
        }
    }

    // --- Suits ---
    private static final PoweredArmorItem.Power T45_POWER = new PoweredArmorItem.Power(1_000_000, 10_000, 1_000, 5);
    public static final DeferredItem<Item> T45_HELMET = registerPoweredArmorItem("t45_helmet", HbmArmorMaterials.T45, ArmorItem.Type.HELMET, 0.2F, T45_POWER);
    public static final DeferredItem<Item> T45_PLATE = registerPoweredArmorItem("t45_plate", HbmArmorMaterials.T45, ArmorItem.Type.CHESTPLATE, 0.4F, T45_POWER);
    public static final DeferredItem<Item> T45_LEGS = registerPoweredArmorItem("t45_legs", HbmArmorMaterials.T45, ArmorItem.Type.LEGGINGS, 0.3F, T45_POWER);
    public static final DeferredItem<Item> T45_BOOTS = registerPoweredArmorItem("t45_boots", HbmArmorMaterials.T45, ArmorItem.Type.BOOTS, 0.1F, T45_POWER);
    private static final PoweredArmorItem.Power AJR_POWER = new PoweredArmorItem.Power(2_500_000, 10_000, 2_000, 25);
    public static final DeferredItem<Item> AJR_HELMET = registerPoweredArmorItem("ajr_helmet", HbmArmorMaterials.AJR, ArmorItem.Type.HELMET, 0.26F, AJR_POWER);
    public static final DeferredItem<Item> AJR_PLATE = registerPoweredArmorItem("ajr_plate", HbmArmorMaterials.AJR, ArmorItem.Type.CHESTPLATE, 0.52F, AJR_POWER);
    public static final DeferredItem<Item> AJR_LEGS = registerPoweredArmorItem("ajr_legs", HbmArmorMaterials.AJR, ArmorItem.Type.LEGGINGS, 0.39F, AJR_POWER);
    public static final DeferredItem<Item> AJR_BOOTS = registerPoweredArmorItem("ajr_boots", HbmArmorMaterials.AJR, ArmorItem.Type.BOOTS, 0.13F, AJR_POWER);
    private static final PoweredArmorItem.Power AJRO_POWER = new PoweredArmorItem.Power(2_500_000, 10_000, 2_000, 25);
    public static final DeferredItem<Item> AJRO_HELMET = registerPoweredArmorItem("ajro_helmet", HbmArmorMaterials.AJRO, ArmorItem.Type.HELMET, 0.26F, AJRO_POWER);
    public static final DeferredItem<Item> AJRO_PLATE = registerPoweredArmorItem("ajro_plate", HbmArmorMaterials.AJRO, ArmorItem.Type.CHESTPLATE, 0.52F, AJRO_POWER);
    public static final DeferredItem<Item> AJRO_LEGS = registerPoweredArmorItem("ajro_legs", HbmArmorMaterials.AJRO, ArmorItem.Type.LEGGINGS, 0.39F, AJRO_POWER);
    public static final DeferredItem<Item> AJRO_BOOTS = registerPoweredArmorItem("ajro_boots", HbmArmorMaterials.AJRO, ArmorItem.Type.BOOTS, 0.13F, AJRO_POWER);
    private static final PoweredArmorItem.Power HEV_POWER = new PoweredArmorItem.Power(5_000_000, 10_000, 2_500, 100);
    public static final DeferredItem<Item> HEV_HELMET = registerPoweredArmorItem("hev_helmet", HbmArmorMaterials.HEV, ArmorItem.Type.HELMET, 0.32F, HEV_POWER);
    public static final DeferredItem<Item> HEV_PLATE = registerPoweredArmorItem("hev_plate", HbmArmorMaterials.HEV, ArmorItem.Type.CHESTPLATE, 0.64F, HEV_POWER);
    public static final DeferredItem<Item> HEV_LEGS = registerPoweredArmorItem("hev_legs", HbmArmorMaterials.HEV, ArmorItem.Type.LEGGINGS, 0.48F, HEV_POWER);
    public static final DeferredItem<Item> HEV_BOOTS = registerPoweredArmorItem("hev_boots", HbmArmorMaterials.HEV, ArmorItem.Type.BOOTS, 0.16F, HEV_POWER);
    private static final PoweredArmorItem.Power BJ_POWER = new PoweredArmorItem.Power(10_000_000, 10_000, 1_000, 100);
    public static final DeferredItem<Item> BJ_HELMET = registerPoweredArmorItem("bj_helmet", HbmArmorMaterials.BJ, ArmorItem.Type.HELMET, 0.2F, BJ_POWER);
    public static final DeferredItem<Item> BJ_PLATE = registerPoweredArmorItem("bj_plate", HbmArmorMaterials.BJ, ArmorItem.Type.CHESTPLATE, 0.4F, BJ_POWER);
    public static final DeferredItem<Item> BJ_PLATE_JETPACK = registerPoweredArmorItem("bj_plate_jetpack", HbmArmorMaterials.BJ, ArmorItem.Type.CHESTPLATE, 0.4F, BJ_POWER);
    public static final DeferredItem<Item> BJ_LEGS = registerPoweredArmorItem("bj_legs", HbmArmorMaterials.BJ, ArmorItem.Type.LEGGINGS, 0.3F, BJ_POWER);
    public static final DeferredItem<Item> BJ_BOOTS = registerPoweredArmorItem("bj_boots", HbmArmorMaterials.BJ, ArmorItem.Type.BOOTS, 0.1F, BJ_POWER);
    private static final PoweredArmorItem.Power RPA_POWER = new PoweredArmorItem.Power(50_000_000, 100_000, 20_000, 500);
    public static final DeferredItem<Item> RPA_HELMET = registerPoweredArmorItem("rpa_helmet", HbmArmorMaterials.RPA, ArmorItem.Type.HELMET, 0.4F, RPA_POWER);
    public static final DeferredItem<Item> RPA_PLATE = registerPoweredArmorItem("rpa_plate", HbmArmorMaterials.RPA, ArmorItem.Type.CHESTPLATE, 0.8F, RPA_POWER);
    public static final DeferredItem<Item> RPA_LEGS = registerPoweredArmorItem("rpa_legs", HbmArmorMaterials.RPA, ArmorItem.Type.LEGGINGS, 0.6F, RPA_POWER);
    public static final DeferredItem<Item> RPA_BOOTS = registerPoweredArmorItem("rpa_boots", HbmArmorMaterials.RPA, ArmorItem.Type.BOOTS, 0.2F, RPA_POWER);
    private static final PoweredArmorItem.Power FAU_POWER = new PoweredArmorItem.Power(100_000_000, 100_000, 25_000, 1_000);
    public static final DeferredItem<Item> FAU_HELMET = registerPoweredArmorItem("fau_helmet", HbmArmorMaterials.FAU, ArmorItem.Type.HELMET, 0.8F, FAU_POWER);
    public static final DeferredItem<Item> FAU_PLATE = registerPoweredArmorItem("fau_plate", HbmArmorMaterials.FAU, ArmorItem.Type.CHESTPLATE, 1.6F, FAU_POWER);
    public static final DeferredItem<Item> FAU_LEGS = registerPoweredArmorItem("fau_legs", HbmArmorMaterials.FAU, ArmorItem.Type.LEGGINGS, 1.2F, FAU_POWER);
    public static final DeferredItem<Item> FAU_BOOTS = registerPoweredArmorItem("fau_boots", HbmArmorMaterials.FAU, ArmorItem.Type.BOOTS, 0.4F, FAU_POWER);
    private static final PoweredArmorItem.Power DNS_POWER = new PoweredArmorItem.Power(1_000_000_000, 1_000_000, 100_000, 10_000);
    public static final DeferredItem<Item> DNS_HELMET = registerPoweredArmorItem("dns_helmet", HbmArmorMaterials.DNS, ArmorItem.Type.HELMET, 1.2F, DNS_POWER);
    public static final DeferredItem<Item> DNS_PLATE = registerPoweredArmorItem("dns_plate", HbmArmorMaterials.DNS, ArmorItem.Type.CHESTPLATE, 2.4F, DNS_POWER);
    public static final DeferredItem<Item> DNS_LEGS = registerPoweredArmorItem("dns_legs", HbmArmorMaterials.DNS, ArmorItem.Type.LEGGINGS, 1.8F, DNS_POWER);
    public static final DeferredItem<Item> DNS_BOOTS = registerPoweredArmorItem("dns_boots", HbmArmorMaterials.DNS, ArmorItem.Type.BOOTS, 0.6F, DNS_POWER);
    public static final DeferredItem<Item> LIQUIDATOR_HELMET = registerConsumable("liquidator_helmet", properties -> new GasMaskArmorItem(HbmArmorMaterials.LIQUIDATOR, ArmorItem.Type.HELMET, liquidatorProperties(ArmorItem.Type.HELMET),
        armorTexture("liquidator_helmet.png"), armorTexture("liquidator_helmet.png"), miscTexture("overlay_dark.png"), 0.48F, List.of()));
    public static final DeferredItem<Item> LIQUIDATOR_PLATE = registerConsumable("liquidator_plate", properties -> new ModularArmorItem(HbmArmorMaterials.LIQUIDATOR, ArmorItem.Type.CHESTPLATE, liquidatorProperties(ArmorItem.Type.CHESTPLATE),
        armorTexture("liquidator_1.png"), armorTexture("liquidator_1.png"), null, 0.96F));
    public static final DeferredItem<Item> LIQUIDATOR_LEGS = registerConsumable("liquidator_legs", properties -> new ModularArmorItem(HbmArmorMaterials.LIQUIDATOR, ArmorItem.Type.LEGGINGS, liquidatorProperties(ArmorItem.Type.LEGGINGS),
        armorTexture("liquidator_2.png"), armorTexture("liquidator_2.png"), null, 0.72F));
    public static final DeferredItem<Item> LIQUIDATOR_BOOTS = registerConsumable("liquidator_boots", properties -> new ModularArmorItem(HbmArmorMaterials.LIQUIDATOR, ArmorItem.Type.BOOTS, liquidatorProperties(ArmorItem.Type.BOOTS),
        armorTexture("liquidator_1.png"), armorTexture("liquidator_1.png"), null, 0.24F));
    public static final DeferredItem<Item> EUPHEMIUM_HELMET = registerConsumable("euphemium_helmet", properties -> new ModularArmorItem(HbmArmorMaterials.EUPHEMIUM, ArmorItem.Type.HELMET, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
        armorTexture("euphemium_1.png"), armorTexture("euphemium_1.png"), null, 2.0F));
    public static final DeferredItem<Item> EUPHEMIUM_PLATE = registerConsumable("euphemium_plate", properties -> new ModularArmorItem(HbmArmorMaterials.EUPHEMIUM, ArmorItem.Type.CHESTPLATE, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
        armorTexture("euphemium_1.png"), armorTexture("euphemium_1.png"), null, 4.0F));
    public static final DeferredItem<Item> EUPHEMIUM_LEGS = registerConsumable("euphemium_legs", properties -> new ModularArmorItem(HbmArmorMaterials.EUPHEMIUM, ArmorItem.Type.LEGGINGS, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
        armorTexture("euphemium_2.png"), armorTexture("euphemium_2.png"), null, 3.0F));
    public static final DeferredItem<Item> EUPHEMIUM_BOOTS = registerConsumable("euphemium_boots", properties -> new ModularArmorItem(HbmArmorMaterials.EUPHEMIUM, ArmorItem.Type.BOOTS, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC),
        armorTexture("euphemium_1.png"), armorTexture("euphemium_1.png"), null, 1.0F));

    // --- Masks, capes and jackets ---
    public static final DeferredItem<Item> GOGGLES = registerMask("goggles", "goggles.png", "overlay_goggles_0.png");
    public static final DeferredItem<Item> ASHGLASSES = registerMask("ashglasses", "goggles.png", "overlay_goggles_0.png");
    public static final DeferredItem<Item> MASK_DAMP = registerMask("mask_damp", "rag_damp.png", null);
    public static final DeferredItem<Item> MASK_PISS = registerMask("mask_piss", "rag_piss.png", null);
    public static final DeferredItem<Item> MASK_RAG = registerConsumable("mask_rag", properties -> new RagItem(new Item.Properties().stacksTo(1), MASK_DAMP, MASK_PISS));
    public static final DeferredItem<Item> MASK_OF_INFAMY = registerMask("mask_of_infamy", "maskofinfamy.png", null);
    /** Too fabulous to lie around. */
    public static final DeferredItem<Item> NOSSY_HAT = registerConsumable("nossy_hat", properties -> new ModularArmorItem(ArmorMaterials.IRON, ArmorItem.Type.HELMET, HbmArmorMaterials.properties(ArmorMaterials.IRON, ArmorItem.Type.HELMET),
        armorTexture("hat.png"), armorTexture("hat.png"), null, 0.0F) {
        @Override
        public boolean onEntityItemUpdate(ItemStack stack, net.minecraft.world.entity.item.ItemEntity entity) {
            entity.discard();
            return true;
        }
    });
    public static final DeferredItem<Item> CAPE_RADIATION = registerArmorItem("cape_radiation", ArmorMaterials.CHAIN, ArmorItem.Type.CHESTPLATE, armorTexture("jackt.png"), armorTexture("jackt.png"), 0.0F);
    public static final DeferredItem<Item> CAPE_GASMASK = registerArmorItem("cape_gasmask", ArmorMaterials.CHAIN, ArmorItem.Type.CHESTPLATE, armorTexture("jackt.png"), armorTexture("jackt.png"), 0.0F);
    public static final DeferredItem<Item> CAPE_SCHRABIDIUM = registerArmorItem("cape_schrabidium", HbmArmorMaterials.SCHRABIDIUM, ArmorItem.Type.CHESTPLATE, armorTexture("jackt.png"), armorTexture("jackt.png"), 0.0F);
    public static final DeferredItem<Item> JACKT = registerArmorItem("jackt", HbmArmorMaterials.ARMOR_STEEL, ArmorItem.Type.CHESTPLATE, armorTexture("jackt.png"), armorTexture("jackt.png"), 0.1F);
    public static final DeferredItem<Item> JACKT2 = registerArmorItem("jackt2", HbmArmorMaterials.ARMOR_STEEL, ArmorItem.Type.CHESTPLATE, armorTexture("jackt2.png"), armorTexture("jackt2.png"), 0.1F);
    public static final DeferredItem<Item> AUSTRALIUM_III = registerConsumable("australium_iii", properties -> new LifeExtenderItem(HbmArmorMaterials.AUSTRALIUM, HbmArmorMaterials.properties(HbmArmorMaterials.AUSTRALIUM, ArmorItem.Type.CHESTPLATE), armorTexture("australium_iii.png")));

    // --- Flight ---
    public static final DeferredItem<Item> JETPACK_FLY = registerConsumable("jetpack_fly", properties -> new JetpackItem(new Item.Properties().stacksTo(1), JetpackItem.Kind.FLY));
    public static final DeferredItem<Item> JETPACK_BREAK = registerConsumable("jetpack_break", properties -> new JetpackItem(new Item.Properties().stacksTo(1), JetpackItem.Kind.BREAK));
    public static final DeferredItem<Item> JETPACK_VECTOR = registerConsumable("jetpack_vector", properties -> new JetpackItem(new Item.Properties().stacksTo(1), JetpackItem.Kind.VECTOR));
    public static final DeferredItem<Item> JETPACK_BOOST = registerConsumable("jetpack_boost", properties -> new JetpackItem(new Item.Properties().stacksTo(1), JetpackItem.Kind.BOOST));
    public static final DeferredItem<Item> JETPACK_GLIDER = registerConsumable("jetpack_glider", properties -> new JetpackItem(new Item.Properties().stacksTo(1), JetpackItem.Kind.GLIDER));
    public static final DeferredItem<Item> JETPACK_TANK = registerConsumable("jetpack_tank", properties -> new JetpackTankItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> WINGS_LIMP = registerConsumable("wings_limp", properties -> new WingsItem(HbmArmorMaterials.COBALT, HbmArmorMaterials.properties(HbmArmorMaterials.COBALT, ArmorItem.Type.CHESTPLATE), armorTexture("wings_murk.png"), false));
    public static final DeferredItem<Item> WINGS_MURK = registerConsumable("wings_murk", properties -> new WingsItem(HbmArmorMaterials.COBALT, HbmArmorMaterials.properties(HbmArmorMaterials.COBALT, ArmorItem.Type.CHESTPLATE), armorTexture("wings_murk.png"), true));

    // --- Power fist: every function is an item, only the first is in the creative menu ---
    public static final DeferredItem<Item> MULTITOOL_DIG = registerPowerFist("multitool_dig", PowerFistItem.Mode.DIG);
    public static final DeferredItem<Item> MULTITOOL_SILK = registerPowerFist("multitool_silk", PowerFistItem.Mode.SILK);
    public static final DeferredItem<Item> MULTITOOL_EXT = registerPowerFist("multitool_ext", PowerFistItem.Mode.EXT);
    public static final DeferredItem<Item> MULTITOOL_MINER = registerPowerFist("multitool_miner", PowerFistItem.Mode.MINER);
    public static final DeferredItem<Item> MULTITOOL_HIT = registerPowerFist("multitool_hit", PowerFistItem.Mode.HIT);
    public static final DeferredItem<Item> MULTITOOL_BEAM = registerPowerFist("multitool_beam", PowerFistItem.Mode.BEAM);
    public static final DeferredItem<Item> MULTITOOL_SKY = registerPowerFist("multitool_sky", PowerFistItem.Mode.SKY);
    public static final DeferredItem<Item> MULTITOOL_MEGA = registerPowerFist("multitool_mega", PowerFistItem.Mode.MEGA);
    public static final DeferredItem<Item> MULTITOOL_JOULE = registerPowerFist("multitool_joule", PowerFistItem.Mode.JOULE);
    public static final DeferredItem<Item> MULTITOOL_DECON = registerPowerFist("multitool_decon", PowerFistItem.Mode.DECON);

    private static DeferredItem<Item> registerPowerFist(String name, PowerFistItem.Mode mode) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new PowerFistItem(weaponProperties(mode.damage(), -2.4D, 0.0D).durability(5000), mode));
        if (mode == PowerFistItem.Mode.DIG) {
            WEAPON_TAB_DYNAMIC_ITEMS.add(item);
        }
        return item;
    }

    // --- Bulk-ported swords/hoes using HbmToolTiers (ModSword/ModHoe) ---
    public static final DeferredItem<Item> CROWBAR = registerSwordItem("crowbar", HbmToolTiers.STEEL);
    public static final DeferredItem<Item> WEAPON_SAW = registerSwordItem("weapon_saw", HbmToolTiers.SAW);
    public static final DeferredItem<Item> WEAPON_BAT = registerSwordItem("weapon_bat", HbmToolTiers.BAT);
    public static final DeferredItem<Item> WEAPON_BAT_NAIL = registerSwordItem("weapon_bat_nail", HbmToolTiers.BAT_NAIL);
    public static final DeferredItem<Item> WEAPON_GOLF_CLUB = registerSwordItem("weapon_golf_club", HbmToolTiers.GOLF_CLUB);
    public static final DeferredItem<Item> WEAPON_PIPE_RUSTY = registerSwordItem("weapon_pipe_rusty", HbmToolTiers.PIPE_RUSTY);
    public static final DeferredItem<Item> WEAPON_PIPE_LEAD = registerSwordItem("weapon_pipe_lead", HbmToolTiers.PIPE_LEAD);
    public static final DeferredItem<Item> REER_GRAAR = registerSwordItem("reer_graar", HbmToolTiers.TITANIUM);
    public static final DeferredItem<Item> TITANIUM_HOE = registerHoeItem("titanium_hoe", HbmToolTiers.TITANIUM);
    public static final DeferredItem<Item> STEEL_HOE = registerHoeItem("steel_hoe", HbmToolTiers.STEEL);
    public static final DeferredItem<Item> ALLOY_HOE = registerHoeItem("alloy_hoe", HbmToolTiers.ALLOY);
    public static final DeferredItem<Item> DESH_HOE = registerHoeItem("desh_hoe", HbmToolTiers.DESH);
    public static final DeferredItem<Item> COBALT_HOE = registerHoeItem("cobalt_hoe", HbmToolTiers.COBALT);
    public static final DeferredItem<Item> COBALT_DECORATED_HOE = registerHoeItem("cobalt_decorated_hoe", HbmToolTiers.COBALT_DECORATED);
    public static final DeferredItem<Item> STARMETAL_HOE = registerHoeItem("starmetal_hoe", HbmToolTiers.STARMETAL);
    public static final DeferredItem<Item> CMB_HOE = registerHoeItem("cmb_hoe", HbmToolTiers.CMB);

    // --- Bulk-ported ArmorFSB armor sets using new HbmArmorMaterials entries (flashlight/VATS/thermal/resistance-map behavior not carried over) ---
    public static final DeferredItem<Item> PAA_HELMET = registerArmorItem(
        "paa_helmet",
        HbmArmorMaterials.PAA,
        ArmorItem.Type.HELMET,
        armorTexture("paa_1.png"),
        armorTexture("paa_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> PAA_PLATE = registerArmorItem(
        "paa_plate",
        HbmArmorMaterials.PAA,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("paa_1.png"),
        armorTexture("paa_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> PAA_LEGS = registerArmorItem(
        "paa_legs",
        HbmArmorMaterials.PAA,
        ArmorItem.Type.LEGGINGS,
        armorTexture("paa_1.png"),
        armorTexture("paa_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> PAA_BOOTS = registerArmorItem(
        "paa_boots",
        HbmArmorMaterials.PAA,
        ArmorItem.Type.BOOTS,
        armorTexture("paa_1.png"),
        armorTexture("paa_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> ASBESTOS_HELMET = registerArmorItem(
        "asbestos_helmet",
        HbmArmorMaterials.ASBESTOS,
        ArmorItem.Type.HELMET,
        armorTexture("asbestos_1.png"),
        armorTexture("asbestos_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> ASBESTOS_PLATE = registerArmorItem(
        "asbestos_plate",
        HbmArmorMaterials.ASBESTOS,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("asbestos_1.png"),
        armorTexture("asbestos_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> ASBESTOS_LEGS = registerArmorItem(
        "asbestos_legs",
        HbmArmorMaterials.ASBESTOS,
        ArmorItem.Type.LEGGINGS,
        armorTexture("asbestos_1.png"),
        armorTexture("asbestos_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> ASBESTOS_BOOTS = registerArmorItem(
        "asbestos_boots",
        HbmArmorMaterials.ASBESTOS,
        ArmorItem.Type.BOOTS,
        armorTexture("asbestos_1.png"),
        armorTexture("asbestos_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> STEEL_HELMET = registerArmorItem(
        "steel_helmet",
        HbmArmorMaterials.ARMOR_STEEL,
        ArmorItem.Type.HELMET,
        armorTexture("steel_1.png"),
        armorTexture("steel_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> STEEL_PLATE = registerArmorItem(
        "steel_plate",
        HbmArmorMaterials.ARMOR_STEEL,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("steel_1.png"),
        armorTexture("steel_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> STEEL_LEGS = registerArmorItem(
        "steel_legs",
        HbmArmorMaterials.ARMOR_STEEL,
        ArmorItem.Type.LEGGINGS,
        armorTexture("steel_1.png"),
        armorTexture("steel_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> STEEL_BOOTS = registerArmorItem(
        "steel_boots",
        HbmArmorMaterials.ARMOR_STEEL,
        ArmorItem.Type.BOOTS,
        armorTexture("steel_1.png"),
        armorTexture("steel_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> TITANIUM_HELMET = registerArmorItem(
        "titanium_helmet",
        HbmArmorMaterials.ARMOR_TITANIUM,
        ArmorItem.Type.HELMET,
        armorTexture("titanium_1.png"),
        armorTexture("titanium_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> TITANIUM_PLATE = registerArmorItem(
        "titanium_plate",
        HbmArmorMaterials.ARMOR_TITANIUM,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("titanium_1.png"),
        armorTexture("titanium_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> TITANIUM_LEGS = registerArmorItem(
        "titanium_legs",
        HbmArmorMaterials.ARMOR_TITANIUM,
        ArmorItem.Type.LEGGINGS,
        armorTexture("titanium_1.png"),
        armorTexture("titanium_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> TITANIUM_BOOTS = registerArmorItem(
        "titanium_boots",
        HbmArmorMaterials.ARMOR_TITANIUM,
        ArmorItem.Type.BOOTS,
        armorTexture("titanium_1.png"),
        armorTexture("titanium_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> ALLOY_HELMET = registerArmorItem(
        "alloy_helmet",
        HbmArmorMaterials.ARMOR_ALLOY,
        ArmorItem.Type.HELMET,
        armorTexture("alloy_1.png"),
        armorTexture("alloy_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> ALLOY_PLATE = registerArmorItem(
        "alloy_plate",
        HbmArmorMaterials.ARMOR_ALLOY,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("alloy_1.png"),
        armorTexture("alloy_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> ALLOY_LEGS = registerArmorItem(
        "alloy_legs",
        HbmArmorMaterials.ARMOR_ALLOY,
        ArmorItem.Type.LEGGINGS,
        armorTexture("alloy_1.png"),
        armorTexture("alloy_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> ALLOY_BOOTS = registerArmorItem(
        "alloy_boots",
        HbmArmorMaterials.ARMOR_ALLOY,
        ArmorItem.Type.BOOTS,
        armorTexture("alloy_1.png"),
        armorTexture("alloy_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> COBALT_HELMET = registerArmorItem(
        "cobalt_helmet",
        HbmArmorMaterials.COBALT,
        ArmorItem.Type.HELMET,
        armorTexture("cobalt_1.png"),
        armorTexture("cobalt_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> COBALT_PLATE = registerArmorItem(
        "cobalt_plate",
        HbmArmorMaterials.COBALT,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("cobalt_1.png"),
        armorTexture("cobalt_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> COBALT_LEGS = registerArmorItem(
        "cobalt_legs",
        HbmArmorMaterials.COBALT,
        ArmorItem.Type.LEGGINGS,
        armorTexture("cobalt_1.png"),
        armorTexture("cobalt_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> COBALT_BOOTS = registerArmorItem(
        "cobalt_boots",
        HbmArmorMaterials.COBALT,
        ArmorItem.Type.BOOTS,
        armorTexture("cobalt_1.png"),
        armorTexture("cobalt_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> SECURITY_HELMET = registerArmorItem(
        "security_helmet",
        HbmArmorMaterials.SECURITY,
        ArmorItem.Type.HELMET,
        armorTexture("security_1.png"),
        armorTexture("security_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> SECURITY_PLATE = registerArmorItem(
        "security_plate",
        HbmArmorMaterials.SECURITY,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("security_1.png"),
        armorTexture("security_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> SECURITY_LEGS = registerArmorItem(
        "security_legs",
        HbmArmorMaterials.SECURITY,
        ArmorItem.Type.LEGGINGS,
        armorTexture("security_1.png"),
        armorTexture("security_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> SECURITY_BOOTS = registerArmorItem(
        "security_boots",
        HbmArmorMaterials.SECURITY,
        ArmorItem.Type.BOOTS,
        armorTexture("security_1.png"),
        armorTexture("security_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> STARMETAL_HELMET = registerArmorItem(
        "starmetal_helmet",
        HbmArmorMaterials.STARMETAL,
        ArmorItem.Type.HELMET,
        armorTexture("starmetal_1.png"),
        armorTexture("starmetal_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> STARMETAL_PLATE = registerArmorItem(
        "starmetal_plate",
        HbmArmorMaterials.STARMETAL,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("starmetal_1.png"),
        armorTexture("starmetal_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> STARMETAL_LEGS = registerArmorItem(
        "starmetal_legs",
        HbmArmorMaterials.STARMETAL,
        ArmorItem.Type.LEGGINGS,
        armorTexture("starmetal_1.png"),
        armorTexture("starmetal_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> STARMETAL_BOOTS = registerArmorItem(
        "starmetal_boots",
        HbmArmorMaterials.STARMETAL,
        ArmorItem.Type.BOOTS,
        armorTexture("starmetal_1.png"),
        armorTexture("starmetal_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> CMB_HELMET = registerArmorItem(
        "cmb_helmet",
        HbmArmorMaterials.CMB,
        ArmorItem.Type.HELMET,
        armorTexture("cmb_1.png"),
        armorTexture("cmb_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> CMB_PLATE = registerArmorItem(
        "cmb_plate",
        HbmArmorMaterials.CMB,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("cmb_1.png"),
        armorTexture("cmb_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> CMB_LEGS = registerArmorItem(
        "cmb_legs",
        HbmArmorMaterials.CMB,
        ArmorItem.Type.LEGGINGS,
        armorTexture("cmb_1.png"),
        armorTexture("cmb_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> CMB_BOOTS = registerArmorItem(
        "cmb_boots",
        HbmArmorMaterials.CMB,
        ArmorItem.Type.BOOTS,
        armorTexture("cmb_1.png"),
        armorTexture("cmb_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> SCHRABIDIUM_HELMET = registerArmorItem(
        "schrabidium_helmet",
        HbmArmorMaterials.SCHRABIDIUM,
        ArmorItem.Type.HELMET,
        armorTexture("schrabidium_1.png"),
        armorTexture("schrabidium_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> SCHRABIDIUM_PLATE = registerArmorItem(
        "schrabidium_plate",
        HbmArmorMaterials.SCHRABIDIUM,
        ArmorItem.Type.CHESTPLATE,
        armorTexture("schrabidium_1.png"),
        armorTexture("schrabidium_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> SCHRABIDIUM_LEGS = registerArmorItem(
        "schrabidium_legs",
        HbmArmorMaterials.SCHRABIDIUM,
        ArmorItem.Type.LEGGINGS,
        armorTexture("schrabidium_1.png"),
        armorTexture("schrabidium_2.png"),
        0.0F
    );
    public static final DeferredItem<Item> SCHRABIDIUM_BOOTS = registerArmorItem(
        "schrabidium_boots",
        HbmArmorMaterials.SCHRABIDIUM,
        ArmorItem.Type.BOOTS,
        armorTexture("schrabidium_1.png"),
        armorTexture("schrabidium_2.png"),
        0.0F
    );

    // --- Small item prerequisites for ore block drops (ItemFuel; burn-time not carried over) ---
    public static final DeferredItem<Item> POWDER_FIRE = registerSimplePartItem("powder_fire");
    public static final DeferredItem<Item> LIGNITE = registerSimplePartItem("lignite");

    // --- Block items for bulk-ported ore blocks ---
    public static final DeferredItem<BlockItem> BASALT_FLUORITE = ITEMS.registerSimpleBlockItem("basalt_fluorite", HbmBlocks.BASALT_FLUORITE);
    public static final DeferredItem<BlockItem> BASALT_SULFUR = ITEMS.registerSimpleBlockItem("basalt_sulfur", HbmBlocks.BASALT_SULFUR);
    public static final DeferredItem<BlockItem> BLOCK_METEOR = ITEMS.registerSimpleBlockItem("block_meteor", HbmBlocks.BLOCK_METEOR);
    public static final DeferredItem<BlockItem> BLOCK_METEOR_BROKEN = ITEMS.registerSimpleBlockItem("block_meteor_broken", HbmBlocks.BLOCK_METEOR_BROKEN);
    public static final DeferredItem<BlockItem> BLOCK_METEOR_COBBLE = ITEMS.registerSimpleBlockItem("block_meteor_cobble", HbmBlocks.BLOCK_METEOR_COBBLE);
    public static final DeferredItem<BlockItem> BLOCK_METEOR_TREASURE = ITEMS.registerSimpleBlockItem("block_meteor_treasure", HbmBlocks.BLOCK_METEOR_TREASURE);
    public static final DeferredItem<BlockItem> ORE_ASBESTOS = ITEMS.registerSimpleBlockItem("ore_asbestos", HbmBlocks.ORE_ASBESTOS);
    public static final DeferredItem<BlockItem> ORE_AUSTRALIUM = ITEMS.registerSimpleBlockItem("ore_australium", HbmBlocks.ORE_AUSTRALIUM);
    public static final DeferredItem<BlockItem> ORE_COLTAN = ITEMS.registerSimpleBlockItem("ore_coltan", HbmBlocks.ORE_COLTAN);
    public static final DeferredItem<BlockItem> ORE_DAFFERGON = ITEMS.registerSimpleBlockItem("ore_daffergon", HbmBlocks.ORE_DAFFERGON);
    public static final DeferredItem<BlockItem> ORE_GNEISS_ASBESTOS = ITEMS.registerSimpleBlockItem("ore_gneiss_asbestos", HbmBlocks.ORE_GNEISS_ASBESTOS);
    public static final DeferredItem<BlockItem> ORE_GNEISS_COPPER = ITEMS.registerSimpleBlockItem("ore_gneiss_copper", HbmBlocks.ORE_GNEISS_COPPER);
    public static final DeferredItem<BlockItem> ORE_GNEISS_GAS = ITEMS.registerSimpleBlockItem("ore_gneiss_gas", HbmBlocks.ORE_GNEISS_GAS);
    public static final DeferredItem<BlockItem> ORE_GNEISS_GOLD = ITEMS.registerSimpleBlockItem("ore_gneiss_gold", HbmBlocks.ORE_GNEISS_GOLD);
    public static final DeferredItem<BlockItem> ORE_GNEISS_IRON = ITEMS.registerSimpleBlockItem("ore_gneiss_iron", HbmBlocks.ORE_GNEISS_IRON);
    public static final DeferredItem<BlockItem> ORE_GNEISS_LITHIUM = ITEMS.registerSimpleBlockItem("ore_gneiss_lithium", HbmBlocks.ORE_GNEISS_LITHIUM);
    public static final DeferredItem<BlockItem> ORE_GNEISS_RARE = ITEMS.registerSimpleBlockItem("ore_gneiss_rare", HbmBlocks.ORE_GNEISS_RARE);
    public static final DeferredItem<BlockItem> ORE_GNEISS_SCHRABIDIUM = ITEMS.registerSimpleBlockItem("ore_gneiss_schrabidium", HbmBlocks.ORE_GNEISS_SCHRABIDIUM);
    public static final DeferredItem<BlockItem> ORE_HEMATITE = ITEMS.registerSimpleBlockItem("ore_hematite", HbmBlocks.ORE_HEMATITE);
    public static final DeferredItem<BlockItem> ORE_LIGNITE = ITEMS.registerSimpleBlockItem("ore_lignite", HbmBlocks.ORE_LIGNITE);
    public static final DeferredItem<BlockItem> ORE_MALACHITE = ITEMS.registerSimpleBlockItem("ore_malachite", HbmBlocks.ORE_MALACHITE);
    public static final DeferredItem<BlockItem> ORE_METEOR_ALUMINIUM = ITEMS.registerSimpleBlockItem("ore_meteor_aluminium", HbmBlocks.ORE_METEOR_ALUMINIUM);
    public static final DeferredItem<BlockItem> ORE_METEOR_COPPER = ITEMS.registerSimpleBlockItem("ore_meteor_copper", HbmBlocks.ORE_METEOR_COPPER);
    public static final DeferredItem<BlockItem> ORE_METEOR_LEAD = ITEMS.registerSimpleBlockItem("ore_meteor_lead", HbmBlocks.ORE_METEOR_LEAD);
    public static final DeferredItem<BlockItem> ORE_METEOR_LITHIUM = ITEMS.registerSimpleBlockItem("ore_meteor_lithium", HbmBlocks.ORE_METEOR_LITHIUM);
    public static final DeferredItem<BlockItem> ORE_METEOR_STARMETAL = ITEMS.registerSimpleBlockItem("ore_meteor_starmetal", HbmBlocks.ORE_METEOR_STARMETAL);
    public static final DeferredItem<BlockItem> ORE_METEOR_SULFUR = ITEMS.registerSimpleBlockItem("ore_meteor_sulfur", HbmBlocks.ORE_METEOR_SULFUR);
    public static final DeferredItem<BlockItem> ORE_METEOR_THORIUM = ITEMS.registerSimpleBlockItem("ore_meteor_thorium", HbmBlocks.ORE_METEOR_THORIUM);
    public static final DeferredItem<BlockItem> ORE_METEOR_TITANIUM = ITEMS.registerSimpleBlockItem("ore_meteor_titanium", HbmBlocks.ORE_METEOR_TITANIUM);
    public static final DeferredItem<BlockItem> ORE_METEOR_TUNGSTEN = ITEMS.registerSimpleBlockItem("ore_meteor_tungsten", HbmBlocks.ORE_METEOR_TUNGSTEN);
    public static final DeferredItem<BlockItem> ORE_METEOR_URANIUM = ITEMS.registerSimpleBlockItem("ore_meteor_uranium", HbmBlocks.ORE_METEOR_URANIUM);
    public static final DeferredItem<BlockItem> ORE_NETHER_COBALT = ITEMS.registerSimpleBlockItem("ore_nether_cobalt", HbmBlocks.ORE_NETHER_COBALT);
    public static final DeferredItem<BlockItem> ORE_NETHER_FIRE = ITEMS.registerSimpleBlockItem("ore_nether_fire", HbmBlocks.ORE_NETHER_FIRE);
    public static final DeferredItem<BlockItem> ORE_NETHER_PLUTONIUM = ITEMS.registerSimpleBlockItem("ore_nether_plutonium", HbmBlocks.ORE_NETHER_PLUTONIUM);
    public static final DeferredItem<BlockItem> ORE_NETHER_SCHRABIDIUM = ITEMS.registerSimpleBlockItem("ore_nether_schrabidium", HbmBlocks.ORE_NETHER_SCHRABIDIUM);
    public static final DeferredItem<BlockItem> ORE_NETHER_SULFUR = ITEMS.registerSimpleBlockItem("ore_nether_sulfur", HbmBlocks.ORE_NETHER_SULFUR);
    public static final DeferredItem<BlockItem> ORE_NETHER_TUNGSTEN = ITEMS.registerSimpleBlockItem("ore_nether_tungsten", HbmBlocks.ORE_NETHER_TUNGSTEN);
    public static final DeferredItem<BlockItem> ORE_OIL = ITEMS.registerSimpleBlockItem("ore_oil", HbmBlocks.ORE_OIL);
    public static final DeferredItem<BlockItem> ORE_RARE = ITEMS.registerSimpleBlockItem("ore_rare", HbmBlocks.ORE_RARE);
    public static final DeferredItem<BlockItem> ORE_REIIUM = ITEMS.registerSimpleBlockItem("ore_reiium", HbmBlocks.ORE_REIIUM);
    public static final DeferredItem<BlockItem> ORE_SCHRABIDIUM = ITEMS.registerSimpleBlockItem("ore_schrabidium", HbmBlocks.ORE_SCHRABIDIUM);
    public static final DeferredItem<BlockItem> ORE_THORIUM = ITEMS.registerSimpleBlockItem("ore_thorium", HbmBlocks.ORE_THORIUM);
    public static final DeferredItem<BlockItem> ORE_TIKITE = ITEMS.registerSimpleBlockItem("ore_tikite", HbmBlocks.ORE_TIKITE);
    public static final DeferredItem<BlockItem> ORE_UNOBTAINIUM = ITEMS.registerSimpleBlockItem("ore_unobtainium", HbmBlocks.ORE_UNOBTAINIUM);
    public static final DeferredItem<BlockItem> ORE_VERTICIUM = ITEMS.registerSimpleBlockItem("ore_verticium", HbmBlocks.ORE_VERTICIUM);
    public static final DeferredItem<BlockItem> ORE_WEIDANIUM = ITEMS.registerSimpleBlockItem("ore_weidanium", HbmBlocks.ORE_WEIDANIUM);

    // --- Block items for bulk-ported ladder blocks ---
    public static final DeferredItem<BlockItem> LADDER_STURDY = ITEMS.registerSimpleBlockItem("ladder_sturdy", HbmBlocks.LADDER_STURDY);
    public static final DeferredItem<BlockItem> LADDER_IRON = ITEMS.registerSimpleBlockItem("ladder_iron", HbmBlocks.LADDER_IRON);
    public static final DeferredItem<BlockItem> LADDER_GOLD = ITEMS.registerSimpleBlockItem("ladder_gold", HbmBlocks.LADDER_GOLD);
    public static final DeferredItem<BlockItem> LADDER_ALUMINIUM = ITEMS.registerSimpleBlockItem("ladder_aluminium", HbmBlocks.LADDER_ALUMINIUM);
    public static final DeferredItem<BlockItem> LADDER_COPPER = ITEMS.registerSimpleBlockItem("ladder_copper", HbmBlocks.LADDER_COPPER);
    public static final DeferredItem<BlockItem> LADDER_TITANIUM = ITEMS.registerSimpleBlockItem("ladder_titanium", HbmBlocks.LADDER_TITANIUM);
    public static final DeferredItem<BlockItem> LADDER_LEAD = ITEMS.registerSimpleBlockItem("ladder_lead", HbmBlocks.LADDER_LEAD);
    public static final DeferredItem<BlockItem> LADDER_COBALT = ITEMS.registerSimpleBlockItem("ladder_cobalt", HbmBlocks.LADDER_COBALT);
    public static final DeferredItem<BlockItem> LADDER_STEEL = ITEMS.registerSimpleBlockItem("ladder_steel", HbmBlocks.LADDER_STEEL);
    public static final DeferredItem<BlockItem> LADDER_TUNGSTEN = ITEMS.registerSimpleBlockItem("ladder_tungsten", HbmBlocks.LADDER_TUNGSTEN);

    // --- Block items for bulk-ported BlockOutgas blocks ---
    public static final DeferredItem<BlockItem> BRICK_ASBESTOS = ITEMS.registerSimpleBlockItem("brick_asbestos", HbmBlocks.BRICK_ASBESTOS);
    public static final DeferredItem<BlockItem> CONCRETE_ASBESTOS = ITEMS.registerSimpleBlockItem("concrete_asbestos", HbmBlocks.CONCRETE_ASBESTOS);
    public static final DeferredItem<BlockItem> ORE_URANIUM = ITEMS.registerSimpleBlockItem("ore_uranium", HbmBlocks.ORE_URANIUM);
    public static final DeferredItem<BlockItem> ORE_URANIUM_SCORCHED = ITEMS.registerSimpleBlockItem("ore_uranium_scorched", HbmBlocks.ORE_URANIUM_SCORCHED);
    public static final DeferredItem<BlockItem> ORE_GNEISS_URANIUM = ITEMS.registerSimpleBlockItem("ore_gneiss_uranium", HbmBlocks.ORE_GNEISS_URANIUM);
    public static final DeferredItem<BlockItem> ORE_GNEISS_URANIUM_SCORCHED = ITEMS.registerSimpleBlockItem("ore_gneiss_uranium_scorched", HbmBlocks.ORE_GNEISS_URANIUM_SCORCHED);
    public static final DeferredItem<BlockItem> ORE_NETHER_URANIUM = ITEMS.registerSimpleBlockItem("ore_nether_uranium", HbmBlocks.ORE_NETHER_URANIUM);
    public static final DeferredItem<BlockItem> ORE_NETHER_URANIUM_SCORCHED = ITEMS.registerSimpleBlockItem("ore_nether_uranium_scorched", HbmBlocks.ORE_NETHER_URANIUM_SCORCHED);
    public static final DeferredItem<BlockItem> DECO_ASBESTOS = ITEMS.registerSimpleBlockItem("deco_asbestos", HbmBlocks.DECO_ASBESTOS);
    public static final DeferredItem<BlockItem> BLOCK_ASBESTOS = ITEMS.registerSimpleBlockItem("block_asbestos", HbmBlocks.BLOCK_ASBESTOS);
    public static final DeferredItem<BlockItem> BASALT_GEM = ITEMS.registerSimpleBlockItem("basalt_gem", HbmBlocks.BASALT_GEM);
    public static final DeferredItem<BlockItem> BASALT_ASBESTOS = ITEMS.registerSimpleBlockItem("basalt_asbestos", HbmBlocks.BASALT_ASBESTOS);
    public static final DeferredItem<BlockItem> BLOCK_CORIUM_COBBLE = ITEMS.registerSimpleBlockItem("block_corium_cobble", HbmBlocks.BLOCK_CORIUM_COBBLE);
    public static final DeferredItem<BlockItem> ANCIENT_SCRAP = ITEMS.registerSimpleBlockItem("ancient_scrap", HbmBlocks.ANCIENT_SCRAP);

    // --- Bulk-ported drillbits, laser crystals, turret ammo, satellite chips, and self-charging batteries ---
    public static final DeferredItem<Item> DRILLBIT_STEEL = registerSimpleControlItem("drillbit_steel");
    public static final DeferredItem<Item> DRILLBIT_STEEL_DIAMOND = registerSimpleControlItem("drillbit_steel_diamond");
    public static final DeferredItem<Item> DRILLBIT_HSS = registerSimpleControlItem("drillbit_hss");
    public static final DeferredItem<Item> DRILLBIT_HSS_DIAMOND = registerSimpleControlItem("drillbit_hss_diamond");
    public static final DeferredItem<Item> DRILLBIT_DESH = registerSimpleControlItem("drillbit_desh");
    public static final DeferredItem<Item> DRILLBIT_DESH_DIAMOND = registerSimpleControlItem("drillbit_desh_diamond");
    public static final DeferredItem<Item> DRILLBIT_TCALLOY = registerSimpleControlItem("drillbit_tcalloy");
    public static final DeferredItem<Item> DRILLBIT_TCALLOY_DIAMOND = registerSimpleControlItem("drillbit_tcalloy_diamond");
    public static final DeferredItem<Item> DRILLBIT_FERRO = registerSimpleControlItem("drillbit_ferro");
    public static final DeferredItem<Item> DRILLBIT_FERRO_DIAMOND = registerSimpleControlItem("drillbit_ferro_diamond");
    public static final DeferredItem<Item> DRILLBIT_DNT = registerSimpleControlItem("drillbit_dnt");
    public static final DeferredItem<Item> DRILLBIT_DNT_DIAMOND = registerSimpleControlItem("drillbit_dnt_diamond");
    public static final DeferredItem<Item> LASER_CRYSTAL_NANO = registerLaserCrystal("laser_crystal_nano", Wavelength.RADIO);
    public static final DeferredItem<Item> LASER_CRYSTAL_PENTACENE = registerLaserCrystal("laser_crystal_pentacene", Wavelength.MICRO);
    public static final DeferredItem<Item> LASER_CRYSTAL_CO2 = registerLaserCrystal("laser_crystal_co2", Wavelength.INFRARED);
    public static final DeferredItem<Item> LASER_CRYSTAL_BISMUTH = registerLaserCrystal("laser_crystal_bismuth", Wavelength.VISIBLE);
    public static final DeferredItem<Item> LASER_CRYSTAL_CMB = registerLaserCrystal("laser_crystal_cmb", Wavelength.ULTRAVIOLET);
    public static final DeferredItem<Item> LASER_CRYSTAL_DEM = registerLaserCrystal("laser_crystal_dem", Wavelength.XRAY);
    public static final DeferredItem<Item> LASER_CRYSTAL_BALE = registerLaserCrystal("laser_crystal_bale", Wavelength.GAMMA);
    public static final DeferredItem<Item> LASER_CRYSTAL_DIGAMMA = registerLaserCrystal("laser_crystal_digamma", Wavelength.DIGAMMA);
    public static final DeferredItem<BlockItem> TURRET_CHEKHOV = registerTurret("turret_chekhov", HbmBlocks.TURRET_CHEKHOV);
    public static final DeferredItem<BlockItem> TURRET_FRIENDLY = registerTurret("turret_friendly", HbmBlocks.TURRET_FRIENDLY);
    public static final DeferredItem<BlockItem> TURRET_JEREMY = registerTurret("turret_jeremy", HbmBlocks.TURRET_JEREMY);
    public static final DeferredItem<BlockItem> TURRET_TAUON = registerTurret("turret_tauon", HbmBlocks.TURRET_TAUON);
    public static final DeferredItem<BlockItem> TURRET_RICHARD = registerTurret("turret_richard", HbmBlocks.TURRET_RICHARD);
    public static final DeferredItem<BlockItem> TURRET_HOWARD = registerTurret("turret_howard", HbmBlocks.TURRET_HOWARD);
    public static final DeferredItem<BlockItem> TURRET_HOWARD_DAMAGED = registerTurret("turret_howard_damaged", HbmBlocks.TURRET_HOWARD_DAMAGED);
    public static final DeferredItem<BlockItem> TURRET_MAXWELL = registerTurret("turret_maxwell", HbmBlocks.TURRET_MAXWELL);
    public static final DeferredItem<BlockItem> TURRET_FRITZ = registerTurret("turret_fritz", HbmBlocks.TURRET_FRITZ);
    public static final DeferredItem<BlockItem> TURRET_BRANDON = registerTurret("turret_brandon", HbmBlocks.TURRET_BRANDON);
    public static final DeferredItem<BlockItem> TURRET_LIGHT = registerTurret("turret_light", HbmBlocks.TURRET_LIGHT);
    public static final DeferredItem<BlockItem> TURRET_HEAVY = registerTurret("turret_heavy", HbmBlocks.TURRET_HEAVY);
    public static final DeferredItem<BlockItem> TURRET_ROCKET = registerTurret("turret_rocket", HbmBlocks.TURRET_ROCKET);
    public static final DeferredItem<BlockItem> TURRET_FLAMER = registerTurret("turret_flamer", HbmBlocks.TURRET_FLAMER);
    public static final DeferredItem<BlockItem> TURRET_TAU = registerTurret("turret_tau", HbmBlocks.TURRET_TAU);
    public static final DeferredItem<BlockItem> TURRET_SPITFIRE = registerTurret("turret_spitfire", HbmBlocks.TURRET_SPITFIRE);
    public static final DeferredItem<BlockItem> TURRET_CWIS = registerTurret("turret_cwis", HbmBlocks.TURRET_CWIS);
    public static final DeferredItem<BlockItem> TURRET_CHEAPO = registerTurret("turret_cheapo", HbmBlocks.TURRET_CHEAPO);
    public static final DeferredItem<Item> TURRET_CHIP = registerWeaponItem("turret_chip", TurretChipItem::new);
    public static final DeferredItem<Item> TURRET_BIOMETRY = registerWeaponItem("turret_biometry", TurretChipItem::new);
    public static final DeferredItem<Item> TURRET_CONTROL = registerWeaponItem("turret_control", TurretControllerItem::new);
    public static final DeferredItem<Item> TURRET_LIGHT_AMMO = registerSimpleWeaponItem("turret_light_ammo");
    public static final DeferredItem<Item> TURRET_HEAVY_AMMO = registerSimpleWeaponItem("turret_heavy_ammo");
    public static final DeferredItem<Item> TURRET_ROCKET_AMMO = registerSimpleWeaponItem("turret_rocket_ammo");
    public static final DeferredItem<Item> TURRET_FLAMER_AMMO = registerSimpleWeaponItem("turret_flamer_ammo");
    public static final DeferredItem<Item> TURRET_TAU_AMMO = registerSimpleWeaponItem("turret_tau_ammo");
    public static final DeferredItem<Item> TURRET_SPITFIRE_AMMO = registerSimpleWeaponItem("turret_spitfire_ammo");
    public static final DeferredItem<Item> TURRET_CWIS_AMMO = registerSimpleWeaponItem("turret_cwis_ammo");
    public static final DeferredItem<Item> TURRET_CHEAPO_AMMO = registerSimpleWeaponItem("turret_cheapo_ammo");
    public static final DeferredItem<Item> SAT_MAPPER = registerLoreControlItem("sat_mapper", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> SAT_SCANNER = registerLoreControlItem("sat_scanner", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> SAT_RADAR = registerLoreControlItem("sat_radar", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> SAT_LASER = registerLoreControlItem("sat_laser", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> SAT_FOEQ = registerLoreControlItem("sat_foeq", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> SAT_RESONATOR = registerLoreControlItem("sat_resonator", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> SAT_MINER = registerLoreControlItem("sat_miner", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> SAT_GERALD = registerLoreControlItem("sat_gerald", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> SAT_CHIP = registerSimpleControlItem("sat_chip", properties -> properties.stacksTo(1).component(HbmDataComponents.SATELLITE_FREQUENCY, 0));
    public static final DeferredItem<Item> BATTERY_SC_URANIUM = registerControlItem("battery_sc_uranium", properties -> new SelfChargingBatteryItem(properties, 5), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BATTERY_SC_TECHNETIUM = registerControlItem("battery_sc_technetium", properties -> new SelfChargingBatteryItem(properties, 25), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BATTERY_SC_PLUTONIUM = registerControlItem("battery_sc_plutonium", properties -> new SelfChargingBatteryItem(properties, 100), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BATTERY_SC_POLONIUM = registerControlItem("battery_sc_polonium", properties -> new SelfChargingBatteryItem(properties, 500), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BATTERY_SC_GOLD = registerControlItem("battery_sc_gold", properties -> new SelfChargingBatteryItem(properties, 2500), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BATTERY_SC_LEAD = registerControlItem("battery_sc_lead", properties -> new SelfChargingBatteryItem(properties, 5000), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BATTERY_SC_AMERICIUM = registerControlItem("battery_sc_americium", properties -> new SelfChargingBatteryItem(properties, 10000), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BATTERY_SC_BALEFIRE = registerControlItem("battery_sc_balefire", properties -> new SelfChargingBatteryItem(properties, 25000), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BATTERY_SC_SCHRABIDIUM = registerControlItem("battery_sc_schrabidium", properties -> new SelfChargingBatteryItem(properties, 50000), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BATTERY_SC_YHARONITE = registerControlItem("battery_sc_yharonite", properties -> new SelfChargingBatteryItem(properties, 500000), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BATTERY_SC_ELECTRONIUM = registerControlItem("battery_sc_electronium", properties -> new SelfChargingBatteryItem(properties, Integer.MAX_VALUE), properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> BATTERY_CREATIVE = registerControlItem("battery_creative", properties -> new SelfChargingBatteryItem(properties, Integer.MAX_VALUE), properties -> properties.stacksTo(1));

    // --- Bulk-ported shields (ModShield) using HbmToolTiers durability values ---
    public static final DeferredItem<Item> TITANIUM_SHIELD = registerShieldItem("titanium_shield", HbmToolTiers.TITANIUM.getUses());
    public static final DeferredItem<Item> STEEL_SHIELD = registerShieldItem("steel_shield", HbmToolTiers.STEEL.getUses());
    public static final DeferredItem<Item> ALLOY_SHIELD = registerShieldItem("alloy_shield", HbmToolTiers.ALLOY.getUses());
    public static final DeferredItem<Item> ELEC_SHIELD = registerShieldItem("elec_shield", 450);
    public static final DeferredItem<Item> DESH_SHIELD = registerShieldItem("desh_shield", HbmToolTiers.DESH.getUses());
    public static final DeferredItem<Item> COBALT_SHIELD = registerShieldItem("cobalt_shield", HbmToolTiers.COBALT.getUses());
    public static final DeferredItem<Item> STARMETAL_SHIELD = registerShieldItem("starmetal_shield", HbmToolTiers.STARMETAL.getUses());
    public static final DeferredItem<Item> CMB_SHIELD = registerShieldItem("cmb_shield", HbmToolTiers.CMB.getUses());
    public static final DeferredItem<Item> SCHRABIDIUM_SHIELD = registerShieldItem("schrabidium_shield", HbmToolTiers.SCHRABIDIUM.getUses());

    // --- Bulk-ported WeaponSpecial items (melee tools/joke weapons using swords) ---
    public static final DeferredItem<Item> ULLAPOOL_CABER = registerSwordItem("ullapool_caber", HbmToolTiers.STEEL);
    public static final DeferredItem<Item> BOTTLE_OPENER = registerSwordItem("bottle_opener", HbmToolTiers.BOTTLE_OPENER);
    public static final DeferredItem<Item> SCHRABIDIUM_HAMMER = registerSwordItem("schrabidium_hammer", HbmToolTiers.HAMMER);
    public static final DeferredItem<Item> WRENCH = registerSwordItem("wrench", HbmToolTiers.STEEL);
    public static final DeferredItem<Item> WRENCH_FLIPPED = registerSwordItem("wrench_flipped", HbmToolTiers.ELEC);
    public static final DeferredItem<Item> MEMESPOON = registerSwordItem("memespoon", HbmToolTiers.STEEL);
    public static final DeferredItem<Item> WOOD_GAVEL = registerSwordItem("wood_gavel", Tiers.WOOD);
    public static final DeferredItem<Item> LEAD_GAVEL = registerSwordItem("lead_gavel", HbmToolTiers.STEEL);
    public static final DeferredItem<Item> DIAMOND_GAVEL = registerSwordItem("diamond_gavel", Tiers.DIAMOND);
    public static final DeferredItem<Item> SHIMMER_SLEDGE = registerSwordItem("shimmer_sledge", HbmToolTiers.SLEDGE);
    public static final DeferredItem<Item> SHIMMER_AXE = registerSwordItem("shimmer_axe", HbmToolTiers.SLEDGE);
    public static final DeferredItem<Item> STOPSIGN = registerSwordItem("stopsign", HbmToolTiers.ALLOY);
    public static final DeferredItem<Item> SOPSIGN = registerSwordItem("sopsign", HbmToolTiers.ALLOY);
    public static final DeferredItem<Item> CHERNOBYLSIGN = registerSwordItem("chernobylsign", HbmToolTiers.ALLOY);

    // --- Swords and gavels; what they do beyond damage is in the tool_abilities data map ---
    public static final DeferredItem<Item> TITANIUM_SWORD = registerSwordItem("titanium_sword", HbmToolTiers.TITANIUM, 6.5D, 0.0D);
    public static final DeferredItem<Item> STEEL_SWORD = registerSwordItem("steel_sword", HbmToolTiers.STEEL, 6.0D, 0.0D);
    public static final DeferredItem<Item> ALLOY_SWORD = registerSwordItem("alloy_sword", HbmToolTiers.ALLOY, 9.0D, 0.0D);
    public static final DeferredItem<Item> DESH_SWORD = registerSwordItem("desh_sword", HbmToolTiers.DESH, 15.0D, 0.0D);
    public static final DeferredItem<Item> COBALT_SWORD = registerSwordItem("cobalt_sword", HbmToolTiers.COBALT, 12.0D, 0.0D);
    public static final DeferredItem<Item> COBALT_DECORATED_SWORD = registerSwordItem("cobalt_decorated_sword", HbmToolTiers.COBALT_DECORATED, 15.0D, 0.0D);
    public static final DeferredItem<Item> STARMETAL_SWORD = registerSwordItem("starmetal_sword", HbmToolTiers.STARMETAL, 25.0D, 0.0D);
    public static final DeferredItem<Item> CMB_SWORD = registerSwordItem("cmb_sword", HbmToolTiers.CMB, 50.0D, 0.0D);
    public static final DeferredItem<Item> SCHRABIDIUM_SWORD = registerSwordItem("schrabidium_sword", HbmToolTiers.SCHRABIDIUM, 150.0D, 0.0D);
    public static final DeferredItem<Item> MESE_GAVEL = registerSwordItem("mese_gavel", HbmToolTiers.MESE_GAVEL, 250.0D, 1.5D);

    // --- Pickaxes, axes and shovels ---
    public static final DeferredItem<Item> TITANIUM_PICKAXE = registerPickaxeItem("titanium_pickaxe", HbmToolTiers.TITANIUM, 4.5D, 0.0D);
    public static final DeferredItem<Item> TITANIUM_AXE = registerAxeItem("titanium_axe", HbmToolTiers.TITANIUM, 5.5D, 0.0D);
    public static final DeferredItem<Item> TITANIUM_SHOVEL = registerShovelItem("titanium_shovel", HbmToolTiers.TITANIUM, 3.5D, 0.0D);
    public static final DeferredItem<Item> STEEL_PICKAXE = registerPickaxeItem("steel_pickaxe", HbmToolTiers.STEEL, 4.0D, 0.0D);
    public static final DeferredItem<Item> STEEL_AXE = registerAxeItem("steel_axe", HbmToolTiers.STEEL, 5.0D, 0.0D);
    public static final DeferredItem<Item> STEEL_SHOVEL = registerShovelItem("steel_shovel", HbmToolTiers.STEEL, 3.0D, 0.0D);
    public static final DeferredItem<Item> ALLOY_PICKAXE = registerPickaxeItem("alloy_pickaxe", HbmToolTiers.ALLOY, 6.0D, 0.0D);
    public static final DeferredItem<Item> ALLOY_AXE = registerAxeItem("alloy_axe", HbmToolTiers.ALLOY, 7.0D, 0.0D);
    public static final DeferredItem<Item> ALLOY_SHOVEL = registerShovelItem("alloy_shovel", HbmToolTiers.ALLOY, 5.0D, 0.0D);
    public static final DeferredItem<Item> DESH_PICKAXE = registerPickaxeItem("desh_pickaxe", HbmToolTiers.DESH, 5.0D, -0.05D);
    public static final DeferredItem<Item> DESH_AXE = registerAxeItem("desh_axe", HbmToolTiers.DESH, 6.5D, -0.05D);
    public static final DeferredItem<Item> DESH_SHOVEL = registerShovelItem("desh_shovel", HbmToolTiers.DESH, 4.0D, -0.05D);
    public static final DeferredItem<Item> COBALT_PICKAXE = registerPickaxeItem("cobalt_pickaxe", HbmToolTiers.COBALT, 4.0D, 0.0D);
    public static final DeferredItem<Item> COBALT_AXE = registerAxeItem("cobalt_axe", HbmToolTiers.COBALT, 6.0D, 0.0D);
    public static final DeferredItem<Item> COBALT_SHOVEL = registerShovelItem("cobalt_shovel", HbmToolTiers.COBALT, 3.5D, 0.0D);
    public static final DeferredItem<Item> COBALT_DECORATED_PICKAXE = registerPickaxeItem("cobalt_decorated_pickaxe", HbmToolTiers.COBALT_DECORATED, 6.0D, 0.0D);
    public static final DeferredItem<Item> COBALT_DECORATED_AXE = registerAxeItem("cobalt_decorated_axe", HbmToolTiers.COBALT_DECORATED, 8.0D, 0.0D);
    public static final DeferredItem<Item> COBALT_DECORATED_SHOVEL = registerShovelItem("cobalt_decorated_shovel", HbmToolTiers.COBALT_DECORATED, 5.0D, 0.0D);
    public static final DeferredItem<Item> STARMETAL_PICKAXE = registerPickaxeItem("starmetal_pickaxe", HbmToolTiers.STARMETAL, 8.0D, 0.0D);
    public static final DeferredItem<Item> STARMETAL_AXE = registerAxeItem("starmetal_axe", HbmToolTiers.STARMETAL, 12.0D, 0.0D);
    public static final DeferredItem<Item> STARMETAL_SHOVEL = registerShovelItem("starmetal_shovel", HbmToolTiers.STARMETAL, 7.0D, 0.0D);
    public static final DeferredItem<Item> CMB_PICKAXE = registerPickaxeItem("cmb_pickaxe", HbmToolTiers.CMB, 10.0D, 0.0D);
    public static final DeferredItem<Item> CMB_AXE = registerAxeItem("cmb_axe", HbmToolTiers.CMB, 12.5D, 0.0D);
    public static final DeferredItem<Item> CMB_SHOVEL = registerShovelItem("cmb_shovel", HbmToolTiers.CMB, 8.0D, 0.0D);
    public static final DeferredItem<Item> SCHRABIDIUM_PICKAXE = registerPickaxeItem("schrabidium_pickaxe", HbmToolTiers.SCHRABIDIUM, 20.0D, 0.0D);
    public static final DeferredItem<Item> SCHRABIDIUM_AXE = registerAxeItem("schrabidium_axe", HbmToolTiers.SCHRABIDIUM, 25.0D, 0.0D);
    public static final DeferredItem<Item> SCHRABIDIUM_SHOVEL = registerShovelItem("schrabidium_shovel", HbmToolTiers.SCHRABIDIUM, 15.0D, 0.0D);

    // --- Bulk-ported ItemRTGPellet/ItemCatalyst/ItemFWatzCore/ItemBedrockOre as inert items
    //     (decay, catalyst stats, reactor core and bedrock-ore processing logic not ported) ---
    public static final DeferredItem<Item> PELLET_RTG_RADIUM = registerPellet("pellet_rtg_radium", 3, PELLET_RTG_DEPLETED_LEAD, 14016000000L, 1);
    public static final DeferredItem<Item> PELLET_RTG_WEAK = registerPellet("pellet_rtg_weak", 5, PELLET_RTG_DEPLETED_LEAD, 876000000L, 2);
    public static final DeferredItem<Item> PELLET_RTG = registerPellet("pellet_rtg", 10, PELLET_RTG_DEPLETED_LEAD, 768252000L, 2);
    public static final DeferredItem<Item> PELLET_RTG_STRONTIUM = registerPellet("pellet_rtg_strontium", 12, PELLET_RTG_DEPLETED_ZIRCONIUM, 252200400L, 2);
    public static final DeferredItem<Item> PELLET_RTG_COBALT = registerPellet("pellet_rtg_cobalt", 16, PELLET_RTG_DEPLETED_ZIRCONIUM, 46176588L, 2);
    public static final DeferredItem<Item> PELLET_RTG_ACTINIUM = registerPellet("pellet_rtg_actinium", 20, PELLET_RTG_DEPLETED_LEAD, 190705200L, 2);
    public static final DeferredItem<Item> PELLET_RTG_AMERICIUM = registerPellet("pellet_rtg_americium", 25, PELLET_RTG_DEPLETED_NEPTUNIUM, 3786072000L, 2);
    public static final DeferredItem<Item> PELLET_RTG_POLONIUM = registerPellet("pellet_rtg_polonium", 50, PELLET_RTG_DEPLETED_LEAD, 3321024L, 3);
    public static final DeferredItem<Item> PELLET_RTG_GOLD = registerPellet("pellet_rtg_gold", 200, PELLET_RTG_DEPLETED_MERCURY, 64728L, 4);
    public static final DeferredItem<Item> PELLET_RTG_LEAD = registerPellet("pellet_rtg_lead", 600, PELLET_RTG_DEPLETED_BISMUTH, 3253L, 6);
    public static final DeferredItem<Item> PELLET_RTG_BALEFIRE = registerPellet("pellet_rtg_balefire", 6000, PELLET_RTG_DEPLETED_NEPTUNIUM, 1000L, 12);
    public static final DeferredItem<Item> AMS_CATALYST_IRON = registerSingleStackControlItem("ams_catalyst_iron");
    public static final DeferredItem<Item> AMS_CATALYST_COPPER = registerSingleStackControlItem("ams_catalyst_copper");
    public static final DeferredItem<Item> AMS_CATALYST_ALUMINIUM = registerSingleStackControlItem("ams_catalyst_aluminium");
    public static final DeferredItem<Item> AMS_CATALYST_LITHIUM = registerSingleStackControlItem("ams_catalyst_lithium");
    public static final DeferredItem<Item> AMS_CATALYST_BERYLLIUM = registerSingleStackControlItem("ams_catalyst_beryllium");
    public static final DeferredItem<Item> AMS_CATALYST_TUNGSTEN = registerSingleStackControlItem("ams_catalyst_tungsten");
    public static final DeferredItem<Item> AMS_CATALYST_COBALT = registerSingleStackControlItem("ams_catalyst_cobalt");
    public static final DeferredItem<Item> AMS_CATALYST_NIOBIUM = registerSingleStackControlItem("ams_catalyst_niobium");
    public static final DeferredItem<Item> AMS_CATALYST_CERIUM = registerSingleStackControlItem("ams_catalyst_cerium");
    public static final DeferredItem<Item> AMS_CATALYST_THORIUM = registerSingleStackControlItem("ams_catalyst_thorium");
    public static final DeferredItem<Item> AMS_CATALYST_STRONTIUM = registerSingleStackControlItem("ams_catalyst_strontium");
    public static final DeferredItem<Item> AMS_CATALYST_CAESIUM = registerSingleStackControlItem("ams_catalyst_caesium");
    public static final DeferredItem<Item> AMS_CATALYST_SCHRABIDIUM = registerSingleStackControlItem("ams_catalyst_schrabidium");
    public static final DeferredItem<Item> AMS_CATALYST_EUPHEMIUM = registerSingleStackControlItem("ams_catalyst_euphemium");
    public static final DeferredItem<Item> AMS_CATALYST_DINEUTRONIUM = registerSingleStackControlItem("ams_catalyst_dineutronium");
    public static final DeferredItem<Item> CAPSULE_SING_TINY = registerSingleStackControlItem("capsule_sing_tiny");
    public static final DeferredItem<Item> CAPSULE_SING_COUNTER_TINY = registerSingleStackControlItem("capsule_sing_counter_tiny");
    public static final DeferredItem<Item> CAPSULE_SING_SUPER_TINY = registerSingleStackControlItem("capsule_sing_super_tiny");
    public static final DeferredItem<Item> CAPSULE_HOLE_TINY = registerSingleStackControlItem("capsule_hole_tiny");
    public static final DeferredItem<Item> CAPSULE_SING_SPARK_TINY = registerSingleStackControlItem("capsule_sing_spark_tiny");
    public static final DeferredItem<Item> PELLET_ANTIMATTER = registerSimpleControlItem("pellet_antimatter");
    public static final DeferredItem<Item> SINGULARITY = registerSingleStackControlItem("singularity");
    public static final DeferredItem<Item> SINGULARITY_COUNTER_RESONANT = registerSingleStackControlItem("singularity_counter_resonant");
    public static final DeferredItem<Item> SINGULARITY_SUPER_HEATED = registerSingleStackControlItem("singularity_super_heated");
    public static final DeferredItem<Item> BLACK_HOLE = registerSingleStackControlItem("black_hole");
    public static final DeferredItem<Item> SINGULARITY_SPARK = registerSingleStackControlItem("singularity_spark");
    public static final DeferredItem<Item> ORE_BEDROCK = registerSimplePartItem("ore_bedrock");
    public static final DeferredItem<Item> ORE_BEDROCK_CENTRIFUGED = registerSimplePartItem("ore_bedrock_centrifuged");
    public static final DeferredItem<Item> ORE_BEDROCK_CLEANED = registerSimplePartItem("ore_bedrock_cleaned");
    public static final DeferredItem<Item> ORE_BEDROCK_SEPARATED = registerSimplePartItem("ore_bedrock_separated");
    public static final DeferredItem<Item> ORE_BEDROCK_DEEPCLEANED = registerSimplePartItem("ore_bedrock_deepcleaned");
    public static final DeferredItem<Item> ORE_BEDROCK_PURIFIED = registerSimplePartItem("ore_bedrock_purified");
    public static final DeferredItem<Item> ORE_BEDROCK_NITRATED = registerSimplePartItem("ore_bedrock_nitrated");
    public static final DeferredItem<Item> ORE_BEDROCK_NITROCRYSTALLINE = registerSimplePartItem("ore_bedrock_nitrocrystalline");
    public static final DeferredItem<Item> ORE_BEDROCK_SEARED = registerSimplePartItem("ore_bedrock_seared");
    public static final DeferredItem<Item> ORE_BEDROCK_EXQUISITE = registerSimplePartItem("ore_bedrock_exquisite");
    public static final DeferredItem<Item> ORE_BEDROCK_PERFECT = registerSimplePartItem("ore_bedrock_perfect");
    public static final DeferredItem<Item> ORE_BEDROCK_ENRICHED = registerSimplePartItem("ore_bedrock_enriched");

    // --- Bulk-ported ItemMachineUpgrade / ItemClip as inert items (upgrade effects and
    //     ammo/reload behavior not ported) ---
    public static final DeferredItem<Item> UPGRADE_SPEED_1 = registerSimpleControlItem("upgrade_speed_1", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_SPEED_2 = registerSimpleControlItem("upgrade_speed_2", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_SPEED_3 = registerSimpleControlItem("upgrade_speed_3", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_EFFECT_1 = registerSimpleControlItem("upgrade_effect_1", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_EFFECT_2 = registerSimpleControlItem("upgrade_effect_2", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_EFFECT_3 = registerSimpleControlItem("upgrade_effect_3", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_POWER_1 = registerSimpleControlItem("upgrade_power_1", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_POWER_2 = registerSimpleControlItem("upgrade_power_2", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_POWER_3 = registerSimpleControlItem("upgrade_power_3", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_FORTUNE_1 = registerSimpleControlItem("upgrade_fortune_1", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_FORTUNE_2 = registerSimpleControlItem("upgrade_fortune_2", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_FORTUNE_3 = registerSimpleControlItem("upgrade_fortune_3", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_AFTERBURN_1 = registerSimpleControlItem("upgrade_afterburn_1", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_AFTERBURN_2 = registerSimpleControlItem("upgrade_afterburn_2", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_AFTERBURN_3 = registerSimpleControlItem("upgrade_afterburn_3", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_RADIUS = registerSimpleControlItem("upgrade_radius", properties -> properties.stacksTo(16));
    public static final DeferredItem<Item> UPGRADE_HEALTH = registerSimpleControlItem("upgrade_health", properties -> properties.stacksTo(16));
    public static final DeferredItem<Item> UPGRADE_OVERDRIVE_1 = registerSimpleControlItem("upgrade_overdrive_1", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_OVERDRIVE_2 = registerSimpleControlItem("upgrade_overdrive_2", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_OVERDRIVE_3 = registerSimpleControlItem("upgrade_overdrive_3", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_SMELTER = registerSimpleControlItem("upgrade_smelter", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_SHREDDER = registerSimpleControlItem("upgrade_shredder", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_CENTRIFUGE = registerSimpleControlItem("upgrade_centrifuge", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_CRYSTALLIZER = registerSimpleControlItem("upgrade_crystallizer", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_NULLIFIER = registerSimpleControlItem("upgrade_nullifier", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_GC_SPEED = registerSimpleControlItem("upgrade_gc_speed", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_SCREM = registerSimpleControlItem("upgrade_screm", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_EJECTOR_1 = registerSimpleControlItem("upgrade_ejector_1", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_EJECTOR_2 = registerSimpleControlItem("upgrade_ejector_2", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_EJECTOR_3 = registerSimpleControlItem("upgrade_ejector_3", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_STACK_1 = registerSimpleControlItem("upgrade_stack_1", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_STACK_2 = registerSimpleControlItem("upgrade_stack_2", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> UPGRADE_STACK_3 = registerSimpleControlItem("upgrade_stack_3", properties -> properties.stacksTo(1));
    public static final DeferredItem<Item> CLIP_REVOLVER_IRON = registerClipItem("clip_revolver_iron");
    public static final DeferredItem<Item> CLIP_REVOLVER = registerClipItem("clip_revolver");
    public static final DeferredItem<Item> CLIP_REVOLVER_GOLD = registerClipItem("clip_revolver_gold");
    public static final DeferredItem<Item> CLIP_REVOLVER_LEAD = registerClipItem("clip_revolver_lead");
    public static final DeferredItem<Item> CLIP_REVOLVER_SCHRABIDIUM = registerClipItem("clip_revolver_schrabidium");
    public static final DeferredItem<Item> CLIP_REVOLVER_CURSED = registerClipItem("clip_revolver_cursed");
    public static final DeferredItem<Item> CLIP_REVOLVER_NIGHTMARE = registerClipItem("clip_revolver_nightmare");
    public static final DeferredItem<Item> CLIP_REVOLVER_NIGHTMARE2 = registerClipItem("clip_revolver_nightmare2");
    public static final DeferredItem<Item> CLIP_REVOLVER_PIP = registerClipItem("clip_revolver_pip");
    public static final DeferredItem<Item> CLIP_REVOLVER_NOPIP = registerClipItem("clip_revolver_nopip");
    public static final DeferredItem<Item> CLIP_RPG = registerClipItem("clip_rpg");
    public static final DeferredItem<Item> CLIP_STINGER = registerClipItem("clip_stinger");
    public static final DeferredItem<Item> CLIP_FATMAN = registerClipItem("clip_fatman");
    public static final DeferredItem<Item> CLIP_MIRV = registerClipItem("clip_mirv");
    public static final DeferredItem<Item> CLIP_BF = registerClipItem("clip_bf");
    public static final DeferredItem<Item> CLIP_MP40 = registerClipItem("clip_mp40");
    public static final DeferredItem<Item> CLIP_UZI = registerClipItem("clip_uzi");
    public static final DeferredItem<Item> CLIP_UBOINIK = registerClipItem("clip_uboinik");
    public static final DeferredItem<Item> CLIP_LEVER_ACTION = registerClipItem("clip_lever_action");
    public static final DeferredItem<Item> CLIP_BOLT_ACTION = registerClipItem("clip_bolt_action");
    public static final DeferredItem<Item> CLIP_OSIPR = registerClipItem("clip_osipr");
    public static final DeferredItem<Item> CLIP_IMMOLATOR = registerClipItem("clip_immolator");
    public static final DeferredItem<Item> CLIP_CRYOLATOR = registerClipItem("clip_cryolator");
    public static final DeferredItem<Item> CLIP_MP = registerClipItem("clip_mp");
    public static final DeferredItem<Item> CLIP_XVL1456 = registerClipItem("clip_xvl1456");
    public static final DeferredItem<Item> CLIP_EMP = registerClipItem("clip_emp");
    public static final DeferredItem<Item> CLIP_JACK = registerClipItem("clip_jack");
    public static final DeferredItem<Item> CLIP_SPARK = registerClipItem("clip_spark");
    public static final DeferredItem<Item> CLIP_HP = registerClipItem("clip_hp");
    public static final DeferredItem<Item> CLIP_EUTHANASIA = registerClipItem("clip_euthanasia");
    public static final DeferredItem<Item> CLIP_DEFABRICATOR = registerClipItem("clip_defabricator");
    public static final DeferredItem<Item> AMMO_CONTAINER = registerClipItem("ammo_container");

    // --- Bulk-ported ItemFuel (burn time kept), ItemFuelRod (inert), ItemSwordMeteorite
    //     (attack damage kept; fuel-rod depletion and sword ability logic not ported) ---
    public static final DeferredItem<Item> INGOT_GRAPHITE = registerFuelItem("ingot_graphite", 1600);
    public static final DeferredItem<Item> POWDER_LIGNITE = registerFuelItem("powder_lignite", 1200);
    public static final DeferredItem<Item> POWDER_COAL = registerFuelItem("powder_coal", 1600);
    public static final DeferredItem<Item> POWDER_COAL_TINY = registerFuelItem("powder_coal_tiny", 160);
    public static final DeferredItem<Item> INGOT_C4 = registerFuelItem("ingot_c4", 1600);
    public static final DeferredItem<Item> PELLET_COAL = registerFuelItem("pellet_coal", 320);
    public static final DeferredItem<Item> BIOMASS = registerFuelItem("biomass", 20);
    public static final DeferredItem<Item> BIOMASS_COMPRESSED = registerFuelItem("biomass_compressed", 800);
    public static final DeferredItem<Item> BALL_RESIN = registerFuelItem("ball_resin", 80);
    public static final DeferredItem<Item> COAL_INFERNAL = registerFuelItem("coal_infernal", 4800);
    public static final DeferredItem<Item> SOLID_FUEL = registerFuelItem("solid_fuel", 3200);
    public static final DeferredItem<Item> SOLID_FUEL_PRESTO = registerFuelItem("solid_fuel_presto", 6400);
    public static final DeferredItem<Item> SOLID_FUEL_PRESTO_TRIPLET = registerFuelItem("solid_fuel_presto_triplet", 19200);
    public static final DeferredItem<Item> ROCKET_FUEL = registerFuelItem("rocket_fuel", 6400);
    public static final DeferredItem<Item> SOLID_FUEL_BF = registerFuelItem("solid_fuel_bf", 32000);
    public static final DeferredItem<Item> SOLID_FUEL_PRESTO_BF = registerFuelItem("solid_fuel_presto_bf", 64000);
    public static final DeferredItem<Item> SOLID_FUEL_PRESTO_TRIPLET_BF = registerFuelItem("solid_fuel_presto_triplet_bf", 192000);
    public static final DeferredItem<Item> OIL_TAR_CRUDE = registerFuelItem("oil_tar_crude", 800);
    public static final DeferredItem<Item> OIL_TAR_CRACK = registerFuelItem("oil_tar_crack", 1200);
    public static final DeferredItem<Item> OIL_TAR_COAL = registerFuelItem("oil_tar_coal", 1000);
    public static final DeferredItem<Item> OIL_TAR_WOOD = registerFuelItem("oil_tar_wood", 500);
    public static final DeferredItem<Item> OIL_TAR_WAX = registerFuelItem("oil_tar_wax", 1000);
    public static final DeferredItem<Item> OIL_TAR_PARAFFIN = registerFuelItem("oil_tar_paraffin", 2000);
    public static final DeferredItem<Item> COKE_COAL = registerFuelItem("coke_coal", 3200);
    public static final DeferredItem<Item> COKE_LIGNITE = registerFuelItem("coke_lignite", 3200);
    public static final DeferredItem<Item> COKE_PETROLEUM = registerFuelItem("coke_petroleum", 3200);
    public static final DeferredItem<Item> BRIQUETTE_LIGNITE = registerFuelItem("briquette_lignite", 1600);
    public static final DeferredItem<Item> CRYSTAL_COAL = registerFuelItem("crystal_coal", 6400);
    public static final DeferredItem<Item> ROD_THORIUM_FUEL = registerReactorRod("rod_thorium_fuel", ROD_EMPTY);
    public static final DeferredItem<Item> ROD_DUAL_THORIUM_FUEL = registerReactorRod("rod_dual_thorium_fuel", ROD_DUAL_EMPTY);
    public static final DeferredItem<Item> ROD_QUAD_THORIUM_FUEL = registerReactorRod("rod_quad_thorium_fuel", ROD_QUAD_EMPTY);
    public static final DeferredItem<Item> ROD_URANIUM_FUEL = registerReactorRod("rod_uranium_fuel", ROD_EMPTY);
    public static final DeferredItem<Item> ROD_DUAL_URANIUM_FUEL = registerReactorRod("rod_dual_uranium_fuel", ROD_DUAL_EMPTY);
    public static final DeferredItem<Item> ROD_QUAD_URANIUM_FUEL = registerReactorRod("rod_quad_uranium_fuel", ROD_QUAD_EMPTY);
    public static final DeferredItem<Item> ROD_PLUTONIUM_FUEL = registerReactorRod("rod_plutonium_fuel", ROD_EMPTY);
    public static final DeferredItem<Item> ROD_DUAL_PLUTONIUM_FUEL = registerReactorRod("rod_dual_plutonium_fuel", ROD_DUAL_EMPTY);
    public static final DeferredItem<Item> ROD_QUAD_PLUTONIUM_FUEL = registerReactorRod("rod_quad_plutonium_fuel", ROD_QUAD_EMPTY);
    public static final DeferredItem<Item> ROD_MOX_FUEL = registerReactorRod("rod_mox_fuel", ROD_EMPTY);
    public static final DeferredItem<Item> ROD_DUAL_MOX_FUEL = registerReactorRod("rod_dual_mox_fuel", ROD_DUAL_EMPTY);
    public static final DeferredItem<Item> ROD_QUAD_MOX_FUEL = registerReactorRod("rod_quad_mox_fuel", ROD_QUAD_EMPTY);
    public static final DeferredItem<Item> ROD_SCHRABIDIUM_FUEL = registerReactorRod("rod_schrabidium_fuel", ROD_EMPTY);
    public static final DeferredItem<Item> ROD_DUAL_SCHRABIDIUM_FUEL = registerReactorRod("rod_dual_schrabidium_fuel", ROD_DUAL_EMPTY);
    public static final DeferredItem<Item> ROD_QUAD_SCHRABIDIUM_FUEL = registerReactorRod("rod_quad_schrabidium_fuel", ROD_QUAD_EMPTY);
    public static final DeferredItem<Item> METEORITE_SWORD = registerSwordItem("meteorite_sword", HbmToolTiers.METEORITE, 9.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_SEARED = registerSwordItem("meteorite_sword_seared", HbmToolTiers.METEORITE, 14.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_REFORGED = registerSwordItem("meteorite_sword_reforged", HbmToolTiers.METEORITE, 24.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_HARDENED = registerSwordItem("meteorite_sword_hardened", HbmToolTiers.METEORITE, 34.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_ALLOYED = registerSwordItem("meteorite_sword_alloyed", HbmToolTiers.METEORITE, 49.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_MACHINED = registerSwordItem("meteorite_sword_machined", HbmToolTiers.METEORITE, 64.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_TREATED = registerSwordItem("meteorite_sword_treated", HbmToolTiers.METEORITE, 79.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_ETCHED = registerSwordItem("meteorite_sword_etched", HbmToolTiers.METEORITE, 99.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_BRED = registerSwordItem("meteorite_sword_bred", HbmToolTiers.METEORITE, 124.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_IRRADIATED = registerSwordItem("meteorite_sword_irradiated", HbmToolTiers.METEORITE, 174.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_FUSED = registerSwordItem("meteorite_sword_fused", HbmToolTiers.METEORITE, 249.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_BALEFUL = registerSwordItem("meteorite_sword_baleful", HbmToolTiers.METEORITE, 499.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_WARPED = registerSwordItem("meteorite_sword_warped", HbmToolTiers.METEORITE, 2999.0D, 0.0D);
    public static final DeferredItem<Item> METEORITE_SWORD_DEMONIC = registerSwordItem("meteorite_sword_demonic", HbmToolTiers.METEORITE, 13665.0D, 0.0D);

    public static final DeferredItem<BlockItem> STONE_DEPTH = ITEMS.registerSimpleBlockItem("stone_depth", HbmBlocks.STONE_DEPTH);
    public static final DeferredItem<BlockItem> STONE_DEPTH_NETHER = ITEMS.registerSimpleBlockItem("stone_depth_nether", HbmBlocks.STONE_DEPTH_NETHER);
    public static final DeferredItem<BlockItem> STEEL_WALL = ITEMS.registerSimpleBlockItem("steel_wall", HbmBlocks.STEEL_WALL);
    public static final DeferredItem<BlockItem> STEEL_CORNER = ITEMS.registerSimpleBlockItem("steel_corner", HbmBlocks.STEEL_CORNER);
    public static final DeferredItem<BlockItem> STEEL_ROOF = ITEMS.registerSimpleBlockItem("steel_roof", HbmBlocks.STEEL_ROOF);
    public static final DeferredItem<BlockItem> DEPTH_BRICK = ITEMS.registerSimpleBlockItem("depth_brick", HbmBlocks.DEPTH_BRICK);
    public static final DeferredItem<BlockItem> DEPTH_TILES = ITEMS.registerSimpleBlockItem("depth_tiles", HbmBlocks.DEPTH_TILES);
    public static final DeferredItem<BlockItem> DEPTH_NETHER_BRICK = ITEMS.registerSimpleBlockItem("depth_nether_brick", HbmBlocks.DEPTH_NETHER_BRICK);
    public static final DeferredItem<BlockItem> DEPTH_NETHER_TILES = ITEMS.registerSimpleBlockItem("depth_nether_tiles", HbmBlocks.DEPTH_NETHER_TILES);
    public static final DeferredItem<BlockItem> DEPTH_DNT = ITEMS.registerSimpleBlockItem("depth_dnt", HbmBlocks.DEPTH_DNT);
    public static final DeferredItem<BlockItem> HADRON_PLATING = ITEMS.registerSimpleBlockItem("hadron_plating", HbmBlocks.HADRON_PLATING);
    public static final DeferredItem<BlockItem> HADRON_PLATING_BLUE = ITEMS.registerSimpleBlockItem("hadron_plating_blue", HbmBlocks.HADRON_PLATING_BLUE);
    public static final DeferredItem<BlockItem> HADRON_PLATING_BLACK = ITEMS.registerSimpleBlockItem("hadron_plating_black", HbmBlocks.HADRON_PLATING_BLACK);
    public static final DeferredItem<BlockItem> HADRON_PLATING_YELLOW = ITEMS.registerSimpleBlockItem("hadron_plating_yellow", HbmBlocks.HADRON_PLATING_YELLOW);
    public static final DeferredItem<BlockItem> HADRON_PLATING_STRIPED = ITEMS.registerSimpleBlockItem("hadron_plating_striped", HbmBlocks.HADRON_PLATING_STRIPED);
    public static final DeferredItem<BlockItem> HADRON_PLATING_VOLTZ = ITEMS.registerSimpleBlockItem("hadron_plating_voltz", HbmBlocks.HADRON_PLATING_VOLTZ);
    public static final DeferredItem<BlockItem> HADRON_COIL_ALLOY = ITEMS.registerSimpleBlockItem("hadron_coil_alloy", HbmBlocks.HADRON_COIL_ALLOY);
    public static final DeferredItem<BlockItem> HADRON_COIL_GOLD = ITEMS.registerSimpleBlockItem("hadron_coil_gold", HbmBlocks.HADRON_COIL_GOLD);
    public static final DeferredItem<BlockItem> HADRON_COIL_NEODYMIUM = ITEMS.registerSimpleBlockItem("hadron_coil_neodymium", HbmBlocks.HADRON_COIL_NEODYMIUM);
    public static final DeferredItem<BlockItem> HADRON_COIL_MAGTUNG = ITEMS.registerSimpleBlockItem("hadron_coil_magtung", HbmBlocks.HADRON_COIL_MAGTUNG);
    public static final DeferredItem<BlockItem> HADRON_COIL_SCHRABIDIUM = ITEMS.registerSimpleBlockItem("hadron_coil_schrabidium", HbmBlocks.HADRON_COIL_SCHRABIDIUM);
    public static final DeferredItem<BlockItem> HADRON_COIL_SCHRABIDATE = ITEMS.registerSimpleBlockItem("hadron_coil_schrabidate", HbmBlocks.HADRON_COIL_SCHRABIDATE);
    public static final DeferredItem<BlockItem> HADRON_COIL_STARMETAL = ITEMS.registerSimpleBlockItem("hadron_coil_starmetal", HbmBlocks.HADRON_COIL_STARMETAL);
    public static final DeferredItem<BlockItem> HADRON_COIL_CHLOROPHYTE = ITEMS.registerSimpleBlockItem("hadron_coil_chlorophyte", HbmBlocks.HADRON_COIL_CHLOROPHYTE);
    public static final DeferredItem<BlockItem> HADRON_COIL_MESE = ITEMS.registerSimpleBlockItem("hadron_coil_mese", HbmBlocks.HADRON_COIL_MESE);
    public static final DeferredItem<BlockItem> HADRON_ANALYSIS = ITEMS.registerSimpleBlockItem("hadron_analysis", HbmBlocks.HADRON_ANALYSIS);
    public static final DeferredItem<BlockItem> DECO_SAT_MAPPER = ITEMS.registerSimpleBlockItem("deco_sat_mapper", HbmBlocks.DECO_SAT_MAPPER);
    public static final DeferredItem<BlockItem> DECO_SAT_RADAR = ITEMS.registerSimpleBlockItem("deco_sat_radar", HbmBlocks.DECO_SAT_RADAR);
    public static final DeferredItem<BlockItem> DECO_SAT_SCANNER = ITEMS.registerSimpleBlockItem("deco_sat_scanner", HbmBlocks.DECO_SAT_SCANNER);
    public static final DeferredItem<BlockItem> DECO_SAT_LASER = ITEMS.registerSimpleBlockItem("deco_sat_laser", HbmBlocks.DECO_SAT_LASER);
    public static final DeferredItem<BlockItem> DECO_SAT_FOEQ = ITEMS.registerSimpleBlockItem("deco_sat_foeq", HbmBlocks.DECO_SAT_FOEQ);
    public static final DeferredItem<BlockItem> DECO_SAT_RESONATOR = ITEMS.registerSimpleBlockItem("deco_sat_resonator", HbmBlocks.DECO_SAT_RESONATOR);
    public static final DeferredItem<BlockItem> BOXCAR = ITEMS.registerSimpleBlockItem("boxcar", HbmBlocks.BOXCAR);
    public static final DeferredItem<BlockItem> BOAT = ITEMS.registerSimpleBlockItem("boat", HbmBlocks.BOAT);

    public static final DeferredItem<BlockItem> WASTE_PLANKS = ITEMS.register("waste_planks", () -> new com.hbm.item.FuelBlockItem(HbmBlocks.WASTE_PLANKS.get(), new Item.Properties(), 1600));
    public static final DeferredItem<BlockItem> BLOCK_LIGNITE = ITEMS.register("block_lignite", () -> new com.hbm.item.FuelBlockItem(HbmBlocks.BLOCK_LIGNITE.get(), new Item.Properties(), 12000));
    public static final DeferredItem<BlockItem> BLOCK_COKE = ITEMS.register("block_coke", () -> new com.hbm.item.FuelBlockItem(HbmBlocks.BLOCK_COKE.get(), new Item.Properties(), 32000));
    public static final DeferredItem<BlockItem> BLOCK_COAL_INFERNAL = ITEMS.register("block_coal_infernal", () -> new com.hbm.item.FuelBlockItem(HbmBlocks.BLOCK_COAL_INFERNAL.get(), new Item.Properties(), 84000));
    public static final DeferredItem<BlockItem> BLOCK_SOLID_FUEL = ITEMS.register("block_solid_fuel", () -> new com.hbm.item.FuelBlockItem(HbmBlocks.BLOCK_SOLID_FUEL.get(), new Item.Properties(), 32000));
    public static final DeferredItem<BlockItem> BLOCK_SOLID_FUEL_PRESTO = ITEMS.register("block_solid_fuel_presto", () -> new com.hbm.item.FuelBlockItem(HbmBlocks.BLOCK_SOLID_FUEL_PRESTO.get(), new Item.Properties(), 64000));
    public static final DeferredItem<BlockItem> BLOCK_SOLID_FUEL_PRESTO_TRIPLET = ITEMS.register("block_solid_fuel_presto_triplet", () -> new com.hbm.item.FuelBlockItem(HbmBlocks.BLOCK_SOLID_FUEL_PRESTO_TRIPLET.get(), new Item.Properties(), 192000));
    public static final DeferredItem<BlockItem> BLOCK_SOLID_FUEL_BF = ITEMS.register("block_solid_fuel_bf", () -> new com.hbm.item.FuelBlockItem(HbmBlocks.BLOCK_SOLID_FUEL_BF.get(), new Item.Properties(), 320000));
    public static final DeferredItem<BlockItem> BLOCK_SOLID_FUEL_PRESTO_BF = ITEMS.register("block_solid_fuel_presto_bf", () -> new com.hbm.item.FuelBlockItem(HbmBlocks.BLOCK_SOLID_FUEL_PRESTO_BF.get(), new Item.Properties(), 640000));
    public static final DeferredItem<BlockItem> BLOCK_SOLID_FUEL_PRESTO_TRIPLET_BF = ITEMS.register("block_solid_fuel_presto_triplet_bf", () -> new com.hbm.item.FuelBlockItem(HbmBlocks.BLOCK_SOLID_FUEL_PRESTO_TRIPLET_BF.get(), new Item.Properties(), 1920000));
    public static final DeferredItem<BlockItem> GLASS_URANIUM = ITEMS.registerSimpleBlockItem("glass_uranium", HbmBlocks.GLASS_URANIUM);
    public static final DeferredItem<BlockItem> GLASS_TRINITITE = ITEMS.registerSimpleBlockItem("glass_trinitite", HbmBlocks.GLASS_TRINITITE);
    public static final DeferredItem<BlockItem> GLASS_POLONIUM = ITEMS.registerSimpleBlockItem("glass_polonium", HbmBlocks.GLASS_POLONIUM);
    public static final DeferredItem<BlockItem> GLASS_BORON = ITEMS.registerSimpleBlockItem("glass_boron", HbmBlocks.GLASS_BORON);
    public static final DeferredItem<BlockItem> GLASS_LEAD = ITEMS.registerSimpleBlockItem("glass_lead", HbmBlocks.GLASS_LEAD);
    public static final DeferredItem<BlockItem> GLASS_ASH = ITEMS.registerSimpleBlockItem("glass_ash", HbmBlocks.GLASS_ASH);
    public static final DeferredItem<BlockItem> GLASS_QUARTZ = ITEMS.registerSimpleBlockItem("glass_quartz", HbmBlocks.GLASS_QUARTZ);
    public static final DeferredItem<BlockItem> FWATZ_TANK = ITEMS.registerSimpleBlockItem("fwatz_tank", HbmBlocks.FWATZ_TANK);
    public static final DeferredItem<BlockItem> HADRON_PLATING_GLASS = ITEMS.registerSimpleBlockItem("hadron_plating_glass", HbmBlocks.HADRON_PLATING_GLASS);
    public static final DeferredItem<BlockItem> HADRON_ANALYSIS_GLASS = ITEMS.registerSimpleBlockItem("hadron_analysis_glass", HbmBlocks.HADRON_ANALYSIS_GLASS);

    // --- Bulk-ported ItemEnergy cans and ItemSyringe injectors (potion effects, healing and empty-syringe
    //     return kept; potion-sickness, radiation contamination and use animation not ported) ---
    public static final DeferredItem<Item> CAN_SMART = registerInstantConsumableItem(
        "can_smart",
        properties -> properties,
        (level, livingEntity) -> {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 2), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 0), livingEntity);
            giveItemBack(livingEntity, CAN_EMPTY);
            giveItemBack(livingEntity, RING_PULL);
        },
        SoundEvents.GENERIC_DRINK
    );
    public static final DeferredItem<Item> CAN_CREATURE = registerInstantConsumableItem(
        "can_creature",
        properties -> properties,
        (level, livingEntity) -> {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 2), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 1), livingEntity);
            giveItemBack(livingEntity, CAN_EMPTY);
            giveItemBack(livingEntity, RING_PULL);
        },
        SoundEvents.GENERIC_DRINK
    );
    public static final DeferredItem<Item> CAN_REDBOMB = registerInstantConsumableItem(
        "can_redbomb",
        properties -> properties,
        (level, livingEntity) -> {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 2), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.JUMP, 600, 1), livingEntity);
            giveItemBack(livingEntity, CAN_EMPTY);
            giveItemBack(livingEntity, RING_PULL);
        },
        SoundEvents.GENERIC_DRINK
    );
    public static final DeferredItem<Item> CAN_MRSUGAR = registerInstantConsumableItem(
        "can_mrsugar",
        properties -> properties,
        (level, livingEntity) -> {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 600, 1), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.JUMP, 600, 2), livingEntity);
            giveItemBack(livingEntity, CAN_EMPTY);
            giveItemBack(livingEntity, RING_PULL);
        },
        SoundEvents.GENERIC_DRINK
    );
    public static final DeferredItem<Item> CAN_OVERCHARGE = registerInstantConsumableItem(
        "can_overcharge",
        properties -> properties,
        (level, livingEntity) -> {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 2), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 0), livingEntity);
            giveItemBack(livingEntity, CAN_EMPTY);
            giveItemBack(livingEntity, RING_PULL);
        },
        SoundEvents.GENERIC_DRINK
    );
    public static final DeferredItem<Item> CAN_LUNA = registerInstantConsumableItem(
        "can_luna",
        properties -> properties,
        (level, livingEntity) -> {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 2), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 1), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 2), livingEntity);
            giveItemBack(livingEntity, CAN_EMPTY);
            giveItemBack(livingEntity, RING_PULL);
        },
        SoundEvents.GENERIC_DRINK
    );
    public static final DeferredItem<Item> CAN_BEPIS = registerInstantConsumableItem(
        "can_bepis",
        properties -> properties,
        (level, livingEntity) -> {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 3), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 3), livingEntity);
            giveItemBack(livingEntity, CAN_EMPTY);
            giveItemBack(livingEntity, RING_PULL);
        },
        SoundEvents.GENERIC_DRINK
    );
    public static final DeferredItem<Item> CAN_BREEN = registerInstantConsumableItem(
        "can_breen",
        properties -> properties,
        (level, livingEntity) -> {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 600, 0), livingEntity);
            giveItemBack(livingEntity, CAN_EMPTY);
            giveItemBack(livingEntity, RING_PULL);
        },
        SoundEvents.GENERIC_DRINK
    );
    public static final DeferredItem<Item> SYRINGE_AWESOME = registerInstantConsumableItem(
        "syringe_awesome",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1000, 9), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1000, 9), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1000, 0), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1000, 24), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 1000, 9), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1000, 6), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.JUMP, 1000, 9), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, 1000, 9), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1000, 4), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 4), livingEntity);
            giveItemBack(livingEntity, SYRINGE_EMPTY);
        },
        HbmSoundEvents.ITEM_SYRINGE
    );
    public static final DeferredItem<Item> SYRINGE_METAL_MEDX = registerInstantConsumableItem(
        "syringe_metal_medx",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 4800, 2), livingEntity);
            giveItemBack(livingEntity, SYRINGE_METAL_EMPTY);
        },
        HbmSoundEvents.ITEM_SYRINGE
    );
    public static final DeferredItem<Item> SYRINGE_METAL_PSYCHO = registerInstantConsumableItem(
        "syringe_metal_psycho",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 0), livingEntity);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400, 0), livingEntity);
            giveItemBack(livingEntity, SYRINGE_METAL_EMPTY);
        },
        HbmSoundEvents.ITEM_SYRINGE
    );
    public static final DeferredItem<Item> SYRINGE_METAL_STIMPAK = registerInstantConsumableItem(
        "syringe_metal_stimpak",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> {
            livingEntity.heal(5F);

            giveItemBack(livingEntity, SYRINGE_METAL_EMPTY);
        },
        HbmSoundEvents.ITEM_SYRINGE
    );
    public static final DeferredItem<Item> SYRINGE_METAL_SUPER = registerInstantConsumableItem(
        "syringe_metal_super",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> {
            livingEntity.heal(25F);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 0), livingEntity);
            giveItemBack(livingEntity, SYRINGE_METAL_EMPTY);
        },
        HbmSoundEvents.ITEM_SYRINGE
    );

    // --- Remaining ItemToolAbility tools. "Miner" tools dig everything a pickaxe or shovel can. ---
    public static final DeferredItem<Item> CHAINSAW = registerAxeItem("chainsaw", HbmToolTiers.CHAINSAW, 25.0D, -0.05D);
    public static final DeferredItem<Item> CENTRI_STICK = registerMinerItem("centri_stick", HbmToolTiers.ELEC, 3.0D, 0.0D);
    public static final DeferredItem<Item> SMASHING_HAMMER = registerMinerItem("smashing_hammer", HbmToolTiers.STEEL, 12.0D, -0.1D);
    public static final DeferredItem<Item> BISMUTH_PICKAXE = registerMinerItem("bismuth_pickaxe", HbmToolTiers.BISMUTH, 15.0D, 0.0D);
    public static final DeferredItem<Item> VOLCANIC_PICKAXE = registerMinerItem("volcanic_pickaxe", HbmToolTiers.BISMUTH, 15.0D, 0.0D);
    public static final DeferredItem<Item> CHLOROPHYTE_PICKAXE = registerMinerItem("chlorophyte_pickaxe", HbmToolTiers.CHLOROPHYTE, 20.0D, 0.0D);
    public static final DeferredItem<Item> MESE_PICKAXE = registerMinerItem("mese_pickaxe", HbmToolTiers.MESE_GAVEL, 35.0D, 0.0D);

    public static final DeferredItem<BlockItem> BLOCK_ZIRCONIUM = ITEMS.registerSimpleBlockItem("block_zirconium", HbmBlocks.BLOCK_ZIRCONIUM);

    public static final DeferredItem<BlockItem> BLOCK_SCRAP = ITEMS.registerSimpleBlockItem("block_scrap", HbmBlocks.BLOCK_SCRAP);
    public static final DeferredItem<BlockItem> PLASMA = ITEMS.registerSimpleBlockItem("plasma", HbmBlocks.PLASMA);
    public static final DeferredItem<BlockItem> BLOCK_ELECTRICAL_SCRAP = ITEMS.registerSimpleBlockItem("block_electrical_scrap", HbmBlocks.BLOCK_ELECTRICAL_SCRAP);
    public static final DeferredItem<BlockItem> ORE_OIL_SAND = ITEMS.registerSimpleBlockItem("ore_oil_sand", HbmBlocks.ORE_OIL_SAND);
    public static final DeferredItem<BlockItem> GRAVEL_OBSIDIAN = ITEMS.registerSimpleBlockItem("gravel_obsidian", HbmBlocks.GRAVEL_OBSIDIAN);
    public static final DeferredItem<BlockItem> GRAVEL_DIAMOND = ITEMS.registerSimpleBlockItem("gravel_diamond", HbmBlocks.GRAVEL_DIAMOND);
    public static final DeferredItem<BlockItem> DIRT_DEAD = ITEMS.registerSimpleBlockItem("dirt_dead", HbmBlocks.DIRT_DEAD);
    public static final DeferredItem<BlockItem> PLANT_DEAD_GENERIC = ITEMS.registerSimpleBlockItem("plant_dead_generic", HbmBlocks.PLANT_DEAD_GENERIC);
    public static final DeferredItem<BlockItem> PLANT_DEAD_GRASS = ITEMS.registerSimpleBlockItem("plant_dead_grass", HbmBlocks.PLANT_DEAD_GRASS);
    public static final DeferredItem<BlockItem> PLANT_DEAD_FLOWER = ITEMS.registerSimpleBlockItem("plant_dead_flower", HbmBlocks.PLANT_DEAD_FLOWER);
    public static final DeferredItem<BlockItem> PLANT_DEAD_BIG_FLOWER = ITEMS.registerSimpleBlockItem("plant_dead_big_flower", HbmBlocks.PLANT_DEAD_BIG_FLOWER);
    public static final DeferredItem<BlockItem> PLANT_DEAD_FERN = ITEMS.registerSimpleBlockItem("plant_dead_fern", HbmBlocks.PLANT_DEAD_FERN);
    public static final DeferredItem<BlockItem> DIRT_OILY = ITEMS.registerSimpleBlockItem("dirt_oily", HbmBlocks.DIRT_OILY);
    public static final DeferredItem<BlockItem> SAND_DIRTY = ITEMS.registerSimpleBlockItem("sand_dirty", HbmBlocks.SAND_DIRTY);
    public static final DeferredItem<BlockItem> SAND_DIRTY_RED = ITEMS.registerSimpleBlockItem("sand_dirty_red", HbmBlocks.SAND_DIRTY_RED);
    public static final DeferredItem<BlockItem> BLOCK_FALLOUT = ITEMS.registerSimpleBlockItem("block_fallout", HbmBlocks.BLOCK_FALLOUT);
    public static final DeferredItem<BlockItem> BLOCK_YELLOWCAKE = ITEMS.registerSimpleBlockItem("block_yellowcake", HbmBlocks.BLOCK_YELLOWCAKE);
    public static final DeferredItem<BlockItem> BLOCK_RED_PHOSPHORUS = ITEMS.registerSimpleBlockItem("block_red_phosphorus", HbmBlocks.BLOCK_RED_PHOSPHORUS);
    public static final DeferredItem<BlockItem> ASH_DIGAMMA = ITEMS.registerSimpleBlockItem("ash_digamma", HbmBlocks.ASH_DIGAMMA);
    public static final DeferredItem<BlockItem> SAND_BORON = ITEMS.registerSimpleBlockItem("sand_boron", HbmBlocks.SAND_BORON);
    public static final DeferredItem<BlockItem> SAND_LEAD = ITEMS.registerSimpleBlockItem("sand_lead", HbmBlocks.SAND_LEAD);
    public static final DeferredItem<BlockItem> SAND_URANIUM = ITEMS.registerSimpleBlockItem("sand_uranium", HbmBlocks.SAND_URANIUM);
    public static final DeferredItem<BlockItem> SAND_POLONIUM = ITEMS.registerSimpleBlockItem("sand_polonium", HbmBlocks.SAND_POLONIUM);
    public static final DeferredItem<BlockItem> SAND_QUARTZ = ITEMS.registerSimpleBlockItem("sand_quartz", HbmBlocks.SAND_QUARTZ);
    public static final DeferredItem<BlockItem> SAND_GOLD = ITEMS.registerSimpleBlockItem("sand_gold", HbmBlocks.SAND_GOLD);
    public static final DeferredItem<BlockItem> SAND_GOLD198 = ITEMS.registerSimpleBlockItem("sand_gold198", HbmBlocks.SAND_GOLD198);
    public static final DeferredItem<BlockItem> BARREL_PLASTIC = ITEMS.registerSimpleBlockItem("barrel_plastic", HbmBlocks.BARREL_PLASTIC);
    public static final DeferredItem<BlockItem> BARREL_CORRODED = ITEMS.registerSimpleBlockItem("barrel_corroded", HbmBlocks.BARREL_CORRODED);
    public static final DeferredItem<BlockItem> BARREL_IRON = ITEMS.registerSimpleBlockItem("barrel_iron", HbmBlocks.BARREL_IRON);
    public static final DeferredItem<BlockItem> BARREL_STEEL = ITEMS.registerSimpleBlockItem("barrel_steel", HbmBlocks.BARREL_STEEL);
    public static final DeferredItem<BlockItem> BARREL_TCALLOY = ITEMS.registerSimpleBlockItem("barrel_tcalloy", HbmBlocks.BARREL_TCALLOY);
    public static final DeferredItem<BlockItem> BARREL_ANTIMATTER = ITEMS.registerSimpleBlockItem("barrel_antimatter", HbmBlocks.BARREL_ANTIMATTER);

    // --- ItemEnergy bottles ---
    public static final DeferredItem<Item> BOTTLE_NUKA = registerBottledDrinkItem(
        "bottle_nuka", 4.0F, 5.0F, BOTTLE_EMPTY, CAP_NUKA,
        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1),
        () -> new MobEffectInstance(MobEffects.DIG_SPEED, 600, 1)
    );
    public static final DeferredItem<Item> BOTTLE_CHERRY = registerBottledDrinkItem(
        "bottle_cherry", 6.0F, 5.0F, BOTTLE_EMPTY, CAP_NUKA,
        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0),
        () -> new MobEffectInstance(MobEffects.JUMP, 600, 2)
    );
    public static final DeferredItem<Item> BOTTLE_QUANTUM = registerBottledDrinkItem(
        "bottle_quantum", 10.0F, 15.0F, BOTTLE_EMPTY, CAP_QUANTUM,
        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1),
        () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 2),
        () -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 1)
    );
    public static final DeferredItem<Item> BOTTLE_SPARKLE = registerBottledDrinkItem(
        "bottle_sparkle", 10.0F, 5.0F, BOTTLE_EMPTY, CAP_SPARKLE,
        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1),
        () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 2),
        () -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400, 2),
        () -> new MobEffectInstance(MobEffects.DIG_SPEED, 2400, 1)
    );
    public static final DeferredItem<Item> BOTTLE_RAD = registerBottledDrinkItem(
        "bottle_rad", 10.0F, 15.0F, BOTTLE_EMPTY, CAP_RAD,
        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1),
        () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 2),
        () -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 2400, 0),
        () -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400, 4),
        () -> new MobEffectInstance(MobEffects.DIG_SPEED, 2400, 1)
    );
    public static final DeferredItem<Item> BOTTLE2_KORL = registerBottledDrinkItem(
        "bottle2_korl", 6.0F, 0.0F, BOTTLE2_EMPTY, CAP_KORL,
        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1),
        () -> new MobEffectInstance(MobEffects.DIG_SPEED, 600, 2),
        () -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 2)
    );
    public static final DeferredItem<Item> BOTTLE2_FRITZ = registerBottledDrinkItem(
        "bottle2_fritz", 6.0F, 0.0F, BOTTLE2_EMPTY, CAP_FRITZ,
        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 1),
        () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 2),
        () -> new MobEffectInstance(MobEffects.JUMP, 600, 2)
    );
    public static final DeferredItem<Item> BOTTLE2_KORL_SPECIAL = registerBottledDrinkItem(
        "bottle2_korl_special", 16.0F, 0.0F, BOTTLE2_EMPTY, CAP_KORL,
        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1),
        () -> new MobEffectInstance(MobEffects.DIG_SPEED, 2400, 2),
        () -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400, 2)
    );
    public static final DeferredItem<Item> BOTTLE2_FRITZ_SPECIAL = registerBottledDrinkItem(
        "bottle2_fritz_special", 16.0F, 0.0F, BOTTLE2_EMPTY, CAP_FRITZ,
        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1),
        () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 2),
        () -> new MobEffectInstance(MobEffects.JUMP, 2400, 2)
    );
    public static final DeferredItem<Item> BOTTLE2_SUNSET = registerBottledDrinkItem(
        "bottle2_sunset", 6.0F, 0.0F, BOTTLE2_EMPTY, () -> ThreadLocalRandom.current().nextInt(10) == 0 ? CAP_STAR.get() : CAP_SUNSET.get(),
        () -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1),
        () -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 2),
        () -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 2),
        () -> new MobEffectInstance(MobEffects.DIG_SPEED, 1200, 2)
    );
    public static final DeferredItem<Item> SYRINGE_ANTIDOTE = registerInstantConsumableItem(
        "syringe_antidote",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> {
            livingEntity.removeAllEffects();
            HbmEffectUtil.applyPotionSickness(livingEntity, 5);
            giveItemBack(livingEntity, SYRINGE_EMPTY);
        },
        HbmSoundEvents.ITEM_SYRINGE
    );
    public static final DeferredItem<Item> SYRINGE_POISON = registerInstantConsumableItem(
        "syringe_poison",
        properties -> properties.stacksTo(16),
        (level, livingEntity) -> {
            giveItemBack(livingEntity, SYRINGE_EMPTY);
            // Legacy "euthanized" damage bypassed armor; generic damage does as well.
            livingEntity.hurt(level.damageSources().generic(), 30.0F);
        },
        HbmSoundEvents.ITEM_SYRINGE
    );

    static {
        registerMaterialParts();
    }

    private HbmItems() {
    }

    public static void addDynamicPartsTabItems(CreativeModeTab.Output output) {
        for (Supplier<? extends Item> item : PARTS_TAB_DYNAMIC_ITEMS) {
            output.accept(item.get());
        }
    }

    public static void addDynamicControlTabItems(CreativeModeTab.Output output) {
        for (Supplier<? extends Item> item : CONTROL_TAB_DYNAMIC_ITEMS) {
            output.accept(item.get());
        }
    }

    public static void addDynamicConsumableTabItems(CreativeModeTab.Output output) {
        for (Supplier<? extends Item> item : CONSUMABLE_TAB_DYNAMIC_ITEMS) {
            output.accept(item.get());
        }
    }

    public static void addDynamicWeaponTabItems(CreativeModeTab.Output output) {
        for (Supplier<? extends Item> item : WEAPON_TAB_DYNAMIC_ITEMS) {
            output.accept(item.get());
        }
    }

    public static void addDynamicNukeTabItems(CreativeModeTab.Output output) {
        for (Supplier<? extends Item> item : NUKE_TAB_DYNAMIC_ITEMS) {
            output.accept(item.get());
        }
    }

    public static void addDynamicMissileTabItems(CreativeModeTab.Output output) {
        for (Supplier<? extends Item> item : MISSILE_TAB_DYNAMIC_ITEMS) {
            output.accept(item.get());
        }
    }

    public static Iterable<Supplier<? extends Item>> getDynamicPartsTabItems() {
        return Collections.unmodifiableList(PARTS_TAB_DYNAMIC_ITEMS);
    }

    /** Parts cast, drawn or welded from one material; the suffix is the material's legacy name. */
    private static void registerMaterialParts() {
        for (String name : new String[] {
            "bolt_durasteel",
            "bolt_steel",
            "bolt_tungsten",
            "heavy_component_advancedalloy",
            "heavy_component_aluminum",
            "heavy_component_cdalloy",
            "heavy_component_copper",
            "heavy_component_lead",
            "heavy_component_steel",
            "heavy_component_tcalloy",
            "heavy_component_titanium",
            "heavy_component_tungsten",
            "heavy_component_workersalloy",
            "pipe_aluminum",
            "pipe_copper",
            "pipe_durasteel",
            "pipe_iron",
            "pipe_lead",
            "pipe_steel",
            "plate_cast_advancedalloy",
            "plate_cast_aluminum",
            "plate_cast_cdalloy",
            "plate_cast_cmbsteel",
            "plate_cast_copper",
            "plate_cast_gold",
            "plate_cast_iron",
            "plate_cast_lead",
            "plate_cast_osmiridium",
            "plate_cast_saturnite",
            "plate_cast_schrabidium",
            "plate_cast_steel",
            "plate_cast_tcalloy",
            "plate_cast_titanium",
            "plate_cast_tungsten",
            "plate_cast_workersalloy",
            "plate_cast_zirconium",
            "plate_welded_aluminum",
            "plate_welded_cdalloy",
            "plate_welded_cmbsteel",
            "plate_welded_copper",
            "plate_welded_iron",
            "plate_welded_osmiridium",
            "plate_welded_steel",
            "plate_welded_tcalloy",
            "plate_welded_titanium",
            "plate_welded_tungsten",
            "plate_welded_zirconium",
            "shell_aluminum",
            "shell_copper",
            "shell_steel",
            "shell_titanium",
            "wire_advancedalloy",
            "wire_aluminum",
            "wire_carbon",
            "wire_copper",
            "wire_dense_advancedalloy",
            "wire_dense_bscco",
            "wire_dense_dineutronium",
            "wire_dense_gold",
            "wire_dense_magnetizedtungsten",
            "wire_dense_neodymium",
            "wire_dense_schrabidate",
            "wire_dense_schrabidium",
            "wire_dense_starmetal",
            "wire_dense_tungsten",
            "wire_gold",
            "wire_lead",
            "wire_magnetizedtungsten",
            "wire_mingrade",
            "wire_schrabidium",
            "wire_steel",
            "wire_tungsten"
        }) {
            registerSimplePartItem(name);
        }
    }

    /** In the order the creative tab shows them. Their capacities are in the data map. */
    static {
        registerMold("mold_nugget", "shape.nugget", 1);
        registerMold("mold_billet", "shape.billet", 1);
        registerMold("mold_ingot", "shape.ingot", 1);
        registerMold("mold_plate", "shape.plate", 1);
        registerMold("mold_wire", "shape.wire", 1);
        registerMold("mold_plate_cast", "shape.plateTriple", 1);
        registerMold("mold_wire_dense", "shape.wireDense", 1);
        registerMold("mold_blade", "shape.blade", 1);
        registerMold("mold_blades", "shape.blades", 1);
        registerMold("mold_stamp", "shape.stamp", 1);
        registerMold("mold_shell", "shape.shell", 1);
        registerMold("mold_pipe", "shape.ntmpipe", 1);
        registerMold("mold_bolt", "shape.bolt", 1);
        registerMold("mold_ingots", "shape.ingot", 9);
        registerMold("mold_plates", "shape.plate", 9);
        registerMold("mold_wires", "shape.wire", 16);
        registerMold("mold_wires_dense", "shape.wireDense", 9);
        registerMold("mold_block", "shape.block", 1);
        registerMold("mold_pipes", "item.hbm.pipes_steel", 1);
        registerMold("mold_c357", "item.hbm.casing_357", 1);
        registerMold("mold_c44", "item.hbm.casing_44", 1);
        registerMold("mold_c9", "item.hbm.casing_9", 1);
        registerMold("mold_c50", "item.hbm.casing_50", 1);
        registerMold("mold_cbuckshot", "item.hbm.casing_buckshot", 1);
    }

    private static void registerWaste(String name, String... fuels) {
        for (String form : new String[] {"", "_tiny", "_depleted", "_depleted_tiny"}) {
            for (String fuel : fuels) {
                registerLorePartItem(name + form + "_" + fuel);
            }
        }
    }

    private static void registerMold(String name, String shape, int count) {
        CONTROL_TAB_DYNAMIC_ITEMS.add(ITEMS.registerItem(name, properties -> new MoldItem(properties, shape, count), new Item.Properties().stacksTo(1)));
    }

    private static DeferredItem<Item> registerKit(String name, List<Supplier<? extends Item>> tab) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new KitItem(new Item.Properties().stacksTo(1)));
        tab.add(item);
        return item;
    }

    private static DeferredItem<Item> registerNukeItem(String name, Supplier<Item> factory) {
        DeferredItem<Item> item = ITEMS.register(name, factory);
        NUKE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    @SafeVarargs
    private static DeferredItem<Item> registerBombPart(String name, int stackSize, Supplier<? extends Block>... bombs) {
        return registerNukeItem(name, () -> new BombPartItem(new Item.Properties().stacksTo(stackSize), bombs));
    }

    private static DeferredItem<Item> registerMeter(String name, Function<Item.Properties, Item> factory) {
        DeferredItem<Item> item = ITEMS.register(name, () -> factory.apply(new Item.Properties().stacksTo(1)));
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerHotItem(String name, int heat) {
        DeferredItem<Item> item = ITEMS.registerItem(name, properties -> new HotItem(properties, heat));
        PARTS_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerSimplePartItem(String name) {
        DeferredItem<Item> item = ITEMS.registerSimpleItem(name);
        PARTS_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerSatelliteController(String name, SatelliteControllerItem.Kind kind) {
        return registerControlItem(name, properties -> new SatelliteControllerItem(kind, properties), properties -> properties.stacksTo(1).component(HbmDataComponents.SATELLITE_FREQUENCY, 0));
    }

    private static DeferredItem<Item> registerSimpleControlItem(String name) {
        return registerSimpleControlItem(name, UnaryOperator.identity());
    }

    private static DeferredItem<RedcoilCapacitorItem> registerRedcoilCapacitor() {
        DeferredItem<RedcoilCapacitorItem> item = ITEMS.registerItem("redcoil_capacitor", RedcoilCapacitorItem::new);
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerLaserCrystal(String name, Wavelength wavelength) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new LaserCrystalItem(new Item.Properties().stacksTo(1), wavelength));
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerPellet(String name, int heat, DeferredItem<Item> decayed, long halfLife, int halfLives) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new com.hbm.item.RTGPelletItem(new Item.Properties(), heat, decayed, halfLife, halfLives));
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<InfiniteBarrelItem> registerInfiniteBarrel() {
        DeferredItem<InfiniteBarrelItem> item = ITEMS.register("fluid_barrel_infinite", () -> new InfiniteBarrelItem(new Item.Properties().stacksTo(1)));
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<InfiniteWaterItem> registerInfiniteWater(String name, int flow) {
        DeferredItem<InfiniteWaterItem> item = ITEMS.register(name, () -> new InfiniteWaterItem(new Item.Properties().stacksTo(1), flow));
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerStabilizerLens(String name) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new StabilizerLensItem(new Item.Properties().stacksTo(1)));
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerSingleStackControlItem(String name) {
        return registerSimpleControlItem(name, properties -> properties.stacksTo(1));
    }

    private static DeferredItem<Item> registerSimpleControlItem(String name, UnaryOperator<Item.Properties> propertiesFactory) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new Item(propertiesFactory.apply(new Item.Properties())));
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerRemainderControlItem(
        String name,
        Supplier<? extends Item> remainder,
        int stackSize
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new CraftingRemainderItem(new Item.Properties().stacksTo(stackSize), remainder)
        );
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<LoreItem> registerGlowingStew() {
        DeferredItem<LoreItem> item = ITEMS.register("glowing_stew", () -> new LoreItem(new Item.Properties().stacksTo(1).food(
            new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).usingConvertsTo(Items.BOWL)
                .effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 40), 1.0F)
                .effect(() -> new MobEffectInstance(HbmMobEffects.RADAWAY, 80), 1.0F)
                .build()
        )));
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerConsumableItem(String name, Function<Item.Properties, Item> factory) {
        DeferredItem<Item> item = ITEMS.registerItem(name, factory);
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerSimpleConsumableItem(String name) {
        return registerSimpleConsumableItem(name, UnaryOperator.identity());
    }

    private static DeferredItem<Item> registerSimpleConsumableItem(String name, UnaryOperator<Item.Properties> propertiesFactory) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new Item(propertiesFactory.apply(new Item.Properties())));
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static Item.Properties foodProperties(int nutrition, float saturationModifier) {
        return new Item.Properties().food(
            new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturationModifier).build()
        );
    }

    private static DeferredItem<Item> registerFoodConsumableItem(String name, int nutrition, float saturationModifier) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new Item(foodProperties(nutrition, saturationModifier)));
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerFoodPartItem(String name, int nutrition, float saturationModifier) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new Item(foodProperties(nutrition, saturationModifier)));
        PARTS_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerFoodItemNoTab(String name, int nutrition, float saturationModifier) {
        return ITEMS.register(name, () -> new Item(foodProperties(nutrition, saturationModifier)));
    }

    private static DeferredItem<BlockItem> registerTurret(String name, DeferredBlock<? extends Block> block) {
        DeferredItem<BlockItem> item = ITEMS.registerSimpleBlockItem(name, block);
        WEAPON_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerWeaponItem(String name, Function<Item.Properties, ? extends Item> factory) {
        DeferredItem<Item> item = ITEMS.registerItem(name, factory, new Item.Properties().stacksTo(1));
        WEAPON_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerSimpleWeaponItem(String name) {
        DeferredItem<Item> item = ITEMS.registerSimpleItem(name);
        WEAPON_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerGrenade(String name, Rarity rarity) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new GrenadeItem(new Item.Properties().rarity(rarity)));
        WEAPON_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerClipItem(String name) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(32)));
        WEAPON_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerFuelItem(String name, int burnTime) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new com.hbm.item.FuelItem(new Item.Properties(), burnTime));
        PARTS_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static Item.Properties weaponProperties(double attackDamage, double attackSpeed, double movementSpeed) {
        ItemAttributeModifiers.Builder modifiers = ItemAttributeModifiers.builder()
            .add(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamage, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND
            )
            .add(
                Attributes.ATTACK_SPEED,
                new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND
            );
        if (movementSpeed != 0.0D) {
            modifiers.add(
                Attributes.MOVEMENT_SPEED,
                new AttributeModifier(
                    ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "tool_movement_speed"),
                    movementSpeed,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                ),
                EquipmentSlotGroup.MAINHAND
            );
        }
        return new Item.Properties().attributes(modifiers.build());
    }

    private static DeferredItem<Item> registerToolItem(String name, Function<Item.Properties, Item> factory, Supplier<Item.Properties> properties) {
        DeferredItem<Item> item = ITEMS.register(name, () -> factory.apply(properties.get()));
        WEAPON_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerSwordItem(String name, Tier tier) {
        return registerSwordItem(name, tier, 3.0D + tier.getAttackDamageBonus(), 0.0D);
    }

    private static DeferredItem<Item> registerSwordItem(String name, Tier tier, double attackDamage, double movementSpeed) {
        return registerToolItem(name, properties -> new SwordItem(tier, properties), () -> weaponProperties(attackDamage, -2.4D, movementSpeed));
    }

    private static DeferredItem<Item> registerPickaxeItem(String name, Tier tier, double attackDamage, double movementSpeed) {
        return registerToolItem(name, properties -> new PickaxeItem(tier, properties), () -> weaponProperties(attackDamage, -2.8D, movementSpeed));
    }

    private static DeferredItem<Item> registerAxeItem(String name, Tier tier, double attackDamage, double movementSpeed) {
        return registerToolItem(name, properties -> new AxeItem(tier, properties), () -> weaponProperties(attackDamage, -2.8D, movementSpeed));
    }

    private static DeferredItem<Item> registerShovelItem(String name, Tier tier, double attackDamage, double movementSpeed) {
        return registerToolItem(name, properties -> new ShovelItem(tier, properties), () -> weaponProperties(attackDamage, -2.8D, movementSpeed));
    }

    private static DeferredItem<Item> registerMinerItem(String name, Tier tier, double attackDamage, double movementSpeed) {
        return registerToolItem(
            name,
            properties -> new DiggerItem(tier, HbmTags.modBlock("mineable/miner"), properties),
            () -> weaponProperties(attackDamage, -2.8D, movementSpeed)
        );
    }

    private static DeferredItem<Item> registerHoeItem(String name, Tier tier) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new HoeItem(tier, weaponProperties(0.0D, tier.getAttackDamageBonus() - 3.0D, 0.0D))
        );
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerShieldItem(String name, int durability) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new net.minecraft.world.item.ShieldItem(new Item.Properties().durability(durability))
        );
        WEAPON_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerDurableWeaponItem(String name, int durability) {
        DeferredItem<Item> item = ITEMS.register(name, () -> {
            Item.Properties properties = new Item.Properties().stacksTo(1);
            if (durability > 0) {
                properties.durability(durability);
            }
            return new Item(properties);
        });
        WEAPON_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerGunItem(String name, int durability) {
        return registerGunItem(name, () -> new GunItem(new Item.Properties().durability(durability)));
    }

    /** A gun that never wears out. */
    private static DeferredItem<Item> registerGunItem(String name) {
        return registerGunItem(name, () -> new GunItem(new Item.Properties().stacksTo(1)));
    }

    private static DeferredItem<Item> registerGunItem(String name, Supplier<Item> factory) {
        DeferredItem<Item> item = ITEMS.register(name, factory);
        WEAPON_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerSimpleNukeItem(String name) {
        DeferredItem<Item> item = ITEMS.registerSimpleItem(name);
        NUKE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<DesignatorItem> registerDesignator(String name, DesignatorItem.Kind kind) {
        return registerMissileTabItem(ITEMS.registerItem(name, properties -> new DesignatorItem(kind, properties), new Item.Properties().stacksTo(1)));
    }

    private static <T extends Item> DeferredItem<T> registerMissileTabItem(DeferredItem<T> item) {
        MISSILE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerSimpleMissileItem(String name) {
        DeferredItem<Item> item = ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(1)));
        MISSILE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    @SafeVarargs
    private static DeferredItem<Item> registerBottledDrinkItem(
        String name,
        float heal,
        float rads,
        Supplier<? extends Item> emptyBottle,
        Supplier<? extends Item> cap,
        Supplier<MobEffectInstance>... effects
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new BottledDrinkItem(new Item.Properties(), heal, rads, emptyBottle, cap, List.of(effects))
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static void giveItemBack(net.minecraft.world.entity.LivingEntity entity, Supplier<? extends Item> item) {
        if (entity instanceof net.minecraft.world.entity.player.Player player && !player.hasInfiniteMaterials()) {
            ItemStack returned = new ItemStack(item.get());
            if (!player.getInventory().add(returned)) {
                player.drop(returned, false);
            }
        }
    }

    private static DeferredItem<Item> registerInstantConsumableItem(
        String name,
        UnaryOperator<Item.Properties> propertiesFactory,
        java.util.function.BiConsumer<net.minecraft.world.level.Level, net.minecraft.world.entity.LivingEntity> consumeAction,
        net.minecraft.sounds.SoundEvent useSound
    ) {
        return registerInstantConsumableItem(name, propertiesFactory, consumeAction, useSound, List.of());
    }

    private static DeferredItem<Item> registerInstantConsumableItem(
        String name,
        UnaryOperator<Item.Properties> propertiesFactory,
        java.util.function.BiConsumer<net.minecraft.world.level.Level, net.minecraft.world.entity.LivingEntity> consumeAction,
        net.minecraft.sounds.SoundEvent useSound,
        List<Component> tooltipLines
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new InstantMedicalItem(propertiesFactory.apply(new Item.Properties()), useSound, consumeAction, tooltipLines)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerMedicalPillItem(
        String name,
        java.util.function.BiConsumer<net.minecraft.world.level.Level, net.minecraft.world.entity.LivingEntity> consumeAction,
        List<Component> tooltipLines
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new MedicalPillItem(new Item.Properties(), SoundEvents.GENERIC_EAT, consumeAction, tooltipLines)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerLorePartItem(String name) {
        DeferredItem<Item> item = registerLoreItem(name);
        PARTS_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<FluidContainerItem> registerFluidContainer(String name, int capacity, String fluidTag, boolean returnedByCrafting) {
        return ITEMS.registerItem(name, properties -> new FluidContainerItem(properties, capacity, fluidTag, returnedByCrafting));
    }

    public static List<FluidContainerItem> fluidContainers() {
        return List.of(CANISTER_GENERIC.get(), GAS_CANISTER.get(), CELL.get(), FLUID_TANK_FULL.get(), FLUID_TANK_LEAD_FULL.get(), FLUID_BARREL_FULL.get());
    }

    private static DeferredItem<Item> registerControlItem(String name, Function<Item.Properties, Item> factory, UnaryOperator<Item.Properties> propertiesFactory) {
        DeferredItem<Item> item = ITEMS.register(name, () -> factory.apply(propertiesFactory.apply(new Item.Properties())));
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerLoreControlItem(String name, UnaryOperator<Item.Properties> propertiesFactory) {
        DeferredItem<Item> item = registerLoreItem(name, propertiesFactory);
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerReactorRod(String name, Supplier<? extends Item> empty) {
        return registerControlItem(name, properties -> new FuelRodItem(properties, empty), properties -> properties.stacksTo(1));
    }

    private static DeferredItem<Item> registerRemainderLoreControlItem(String name, Supplier<? extends Item> remainder) {
        return registerRemainderLoreControlItem(name, remainder, 64);
    }

    private static DeferredItem<Item> registerRemainderLoreControlItem(
        String name,
        Supplier<? extends Item> remainder,
        int stackSize
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new CraftingRemainderLoreItem(new Item.Properties().stacksTo(stackSize), remainder)
        );
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerLoreConsumableItem(String name, UnaryOperator<Item.Properties> propertiesFactory) {
        DeferredItem<Item> item = registerLoreItem(name, propertiesFactory);
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerDurableControlItem(String name, int durability, boolean templateFolderHint) {
        DeferredItem<Item> item = ITEMS.register(name, () -> {
            Item.Properties properties = new Item.Properties();
            if (durability > 0) {
                properties.durability(durability);
            } else {
                properties.stacksTo(1);
            }
            return new DurableTooltipItem(properties, templateFolderHint);
        });
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerBatteryItem(String name, int capacity, int chargeRate, int dischargeRate) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new BatteryItem(new Item.Properties().stacksTo(1), capacity, chargeRate, dischargeRate)
        );
        CONTROL_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerGasMaskFilterItem(String name, int durability, List<HbmHazardClass> protectedHazards) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new GasMaskFilterItem(new Item.Properties().stacksTo(8), durability, protectedHazards)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerGasMaskAttachmentItem(String name, List<HbmHazardClass> hazardBlacklist, boolean gasProtectionTooltip) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new GasMaskAttachmentItem(new Item.Properties().stacksTo(1), hazardBlacklist, gasProtectionTooltip)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerServoArmorModItem(
        String name,
        double attackBonus,
        double speedBonus,
        int hasteAmplifier,
        int jumpAmplifier
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new ServoArmorModItem(new Item.Properties().stacksTo(1), attackBonus, speedBonus, hasteAmplifier, jumpAmplifier)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerBatteryArmorModItem(String name, double multiplier) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new BatteryArmorModItem(new Item.Properties().stacksTo(1), multiplier)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerGasSensorArmorModItem(String name) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new GasSensorArmorModItem(new Item.Properties().stacksTo(1))
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerCharmArmorModItem(String name, float broadcastDamageMultiplier, List<String> tooltipLines) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new CharmArmorModItem(new Item.Properties().stacksTo(1), broadcastDamageMultiplier, tooltipLines)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerSurveyLensArmorModItem(String name) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new SurveyLensArmorModItem(new Item.Properties().stacksTo(1))
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerTooltipArmorModItem(
        String name,
        ArmorModSlot slot,
        boolean helmet,
        boolean chestplate,
        boolean leggings,
        boolean boots,
        List<Component> tooltipLines
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new TooltipArmorModItem(new Item.Properties().stacksTo(1), slot, helmet, chestplate, leggings, boots, tooltipLines)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerCladdingArmorModItem(
        String name,
        float radiationResistance,
        double knockbackResistance,
        List<Component> tooltipLines
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new CladdingArmorModItem(new Item.Properties().stacksTo(1), radiationResistance, knockbackResistance, tooltipLines)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerPadsArmorModItem(String name, float fallDamageMultiplier, boolean staticCharge) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new PadsArmorModItem(new Item.Properties().stacksTo(1), fallDamageMultiplier, staticCharge)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerInsertArmorModItem(
        String name,
        int durability,
        float damageMultiplier,
        float projectileMultiplier,
        float explosionMultiplier,
        float speedMultiplier
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new InsertArmorModItem(
                new Item.Properties().durability(durability).stacksTo(1),
                damageMultiplier,
                projectileMultiplier,
                explosionMultiplier,
                speedMultiplier
            )
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerHealthArmorModItem(
        String name,
        boolean helmet,
        boolean chestplate,
        boolean leggings,
        boolean boots,
        double healthBonus,
        List<Component> tooltipLines
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new HealthArmorModItem(new Item.Properties().stacksTo(1), helmet, chestplate, leggings, boots, healthBonus, tooltipLines)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerLodestoneArmorModItem(String name, int range) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new LodestoneArmorModItem(new Item.Properties().stacksTo(1), range)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerMedalArmorModItem(String name, float radiationReductionPerTick) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new MedalArmorModItem(new Item.Properties().stacksTo(1), radiationReductionPerTick)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerReviveArmorModItem(String name, int durability, List<Component> tooltipLines) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new ReviveArmorModItem(new Item.Properties().durability(durability).stacksTo(1), tooltipLines)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerArmorItem(
        String name,
        Holder<net.minecraft.world.item.ArmorMaterial> material,
        ArmorItem.Type type,
        ResourceLocation outerTexture,
        ResourceLocation innerTexture,
        float radiationResistance
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new ModularArmorItem(material, type, HbmArmorMaterials.properties(material, type), outerTexture, innerTexture, null, radiationResistance)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static DeferredItem<Item> registerPoweredArmorItem(String name, Holder<net.minecraft.world.item.ArmorMaterial> material, ArmorItem.Type type, float radiationResistance, PoweredArmorItem.Power power) {
        return registerConsumable(name, properties -> new PoweredArmorItem(material, type, new Item.Properties(), armorTexture("starmetal_1.png"), radiationResistance, power));
    }

    private static DeferredItem<Item> registerMask(String name, String texture, @org.jetbrains.annotations.Nullable String overlay) {
        return registerConsumable(name, properties -> new ModularArmorItem(ArmorMaterials.IRON, ArmorItem.Type.HELMET, HbmArmorMaterials.properties(ArmorMaterials.IRON, ArmorItem.Type.HELMET),
            armorTexture(texture), armorTexture(texture), overlay == null ? null : miscTexture(overlay), 0.0F));
    }

    /** So heavy that nothing moves it, the wearer included. */
    private static Item.Properties liquidatorProperties(ArmorItem.Type type) {
        net.minecraft.world.entity.EquipmentSlotGroup slot = net.minecraft.world.entity.EquipmentSlotGroup.bySlot(type.getSlot());
        ResourceLocation id = ResourceLocation.withDefaultNamespace("armor." + type.getName());
        net.minecraft.world.item.ArmorMaterial material = HbmArmorMaterials.LIQUIDATOR.get();
        return HbmArmorMaterials.properties(HbmArmorMaterials.LIQUIDATOR, type).attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder()
            .add(Attributes.ARMOR, new AttributeModifier(id, material.getDefense(type), AttributeModifier.Operation.ADD_VALUE), slot)
            .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, material.toughness(), AttributeModifier.Operation.ADD_VALUE), slot)
            .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, material.knockbackResistance(), AttributeModifier.Operation.ADD_VALUE), slot)
            .add(Attributes.MOVEMENT_SPEED, new AttributeModifier(id, -0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), slot)
            .build());
    }

    private static DeferredItem<Item> registerGasMaskArmorItem(
        String name,
        Holder<net.minecraft.world.item.ArmorMaterial> material,
        ResourceLocation outerTexture,
        ResourceLocation innerTexture,
        ResourceLocation overlayTexture,
        float radiationResistance,
        List<HbmHazardClass> hazardBlacklist
    ) {
        DeferredItem<Item> item = ITEMS.register(
            name,
            () -> new GasMaskArmorItem(material, ArmorItem.Type.HELMET, HbmArmorMaterials.properties(material, ArmorItem.Type.HELMET), outerTexture, innerTexture, overlayTexture, radiationResistance, hazardBlacklist)
        );
        CONSUMABLE_TAB_DYNAMIC_ITEMS.add(item);
        return item;
    }

    private static ResourceLocation armorTexture(String fileName) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/armor/" + fileName);
    }

    private static ResourceLocation miscTexture(String fileName) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/misc/" + fileName);
    }

    private static Component tooltip(ChatFormatting color, String text) {
        return Component.literal(text).withStyle(color);
    }

    private static DeferredItem<Item> registerLoreItem(String name) {
        return registerLoreItem(name, UnaryOperator.identity());
    }

    private static DeferredItem<Item> registerLoreItem(String name, UnaryOperator<Item.Properties> propertiesFactory) {
        return ITEMS.register(name, () -> new LoreItem(propertiesFactory.apply(new Item.Properties())));
    }
}
