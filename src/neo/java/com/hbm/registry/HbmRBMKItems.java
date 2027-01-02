package com.hbm.registry;

import com.hbm.HbmNuclearTech;
import com.hbm.item.rbmk.RBMKFuelRodItem;
import com.hbm.item.rbmk.RBMKLidItem;
import com.hbm.item.rbmk.RBMKPelletItem;
import com.hbm.item.rbmk.RBMKLinkToolItem;
import com.hbm.api.block.Toolable;
import com.hbm.item.ToolingItem;
import com.hbm.block.rbmk.RBMKLid;
import com.hbm.rbmk.NeutronType;
import com.hbm.rbmk.RBMKFuel;
import com.hbm.rbmk.RBMKFuel.BurnFunction;
import com.hbm.rbmk.RBMKFuel.DepletionFunction;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

/**
 * Registry for RBMK-related items. Block items are added here by {@link HbmRBMKBlocks}.
 */
public class HbmRBMKItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HbmNuclearTech.MODID);

    public static final List<DeferredItem<RBMKFuelRodItem>> FUEL_RODS = new ArrayList<>();
    public static final List<DeferredItem<RBMKPelletItem>> PELLETS = new ArrayList<>();

    public static final DeferredItem<RBMKLidItem> RBMK_LID = ITEMS.registerItem("rbmk_lid", properties -> new RBMKLidItem(properties, RBMKLid.CONCRETE));
    public static final DeferredItem<RBMKLidItem> RBMK_LID_GLASS = ITEMS.registerItem("rbmk_lid_glass", properties -> new RBMKLidItem(properties, RBMKLid.GLASS));
    public static final DeferredItem<RBMKLinkToolItem> RBMK_TOOL = ITEMS.registerItem("rbmk_tool", RBMKLinkToolItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<ToolingItem> SCREWDRIVER = ITEMS.registerItem("screwdriver", properties -> new ToolingItem(properties, Toolable.Tool.SCREWDRIVER), new Item.Properties().durability(100));
    public static final DeferredItem<ToolingItem> SCREWDRIVER_DESH = ITEMS.registerItem("screwdriver_desh", properties -> new ToolingItem(properties, Toolable.Tool.SCREWDRIVER), new Item.Properties().stacksTo(1));
    public static final DeferredItem<ToolingItem> HAND_DRILL = ITEMS.registerItem("hand_drill", properties -> new ToolingItem(properties, Toolable.Tool.HAND_DRILL), new Item.Properties().durability(100));
    public static final DeferredItem<ToolingItem> HAND_DRILL_DESH = ITEMS.registerItem("hand_drill_desh", properties -> new ToolingItem(properties, Toolable.Tool.HAND_DRILL), new Item.Properties().stacksTo(1));

    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_UEU = fuel(
        "rbmk_fuel_ueu", "rbmk_pellet_ueu", "Unenriched Uranium",
        new RBMKFuel().yield(100000000.0D).stats(7.5D).function(BurnFunction.LOG_TEN).depletion(DepletionFunction.RAISING_SLOPE).heat(0.65D).meltingPoint(2865.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_MEU = fuel(
        "rbmk_fuel_meu", "rbmk_pellet_meu", "Medium Enriched Uranium-235",
        new RBMKFuel().yield(100000000.0D).stats(10.0D).function(BurnFunction.LOG_TEN).depletion(DepletionFunction.RAISING_SLOPE).heat(0.65D).meltingPoint(2865.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_HEU233 = fuel(
        "rbmk_fuel_heu233", "rbmk_pellet_heu233", "Highly Enriched Uranium-233",
        new RBMKFuel().yield(100000000.0D).stats(0.275D).function(BurnFunction.LINEAR).heat(1.25D).meltingPoint(2865.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_HEU235 = fuel(
        "rbmk_fuel_heu235", "rbmk_pellet_heu235", "Highly Enriched Uranium-235",
        new RBMKFuel().yield(100000000.0D).stats(5.0D).function(BurnFunction.SQUARE_ROOT).meltingPoint(2865.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_THMEU = fuel(
        "rbmk_fuel_thmeu", "rbmk_pellet_thmeu", "Thorium with MEU Driver Fuel",
        new RBMKFuel().yield(100000000.0D).stats(20.0D).function(BurnFunction.PLATEU).depletion(DepletionFunction.BOOSTED_SLOPE).heat(0.65D).meltingPoint(3350.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_LEP = fuel(
        "rbmk_fuel_lep", "rbmk_pellet_lep", "Low Enriched Plutonium-239",
        new RBMKFuel().yield(100000000.0D).stats(17.5D).function(BurnFunction.LOG_TEN).depletion(DepletionFunction.RAISING_SLOPE).heat(0.75D).meltingPoint(2744.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_MEP = fuel(
        "rbmk_fuel_mep", "rbmk_pellet_mep", "Medium Enriched Plutonium-239",
        new RBMKFuel().yield(100000000.0D).stats(3.5D, 20.0D).function(BurnFunction.SQUARE_ROOT).meltingPoint(2744.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_HEP239 = fuel(
        "rbmk_fuel_hep", "rbmk_pellet_hep239", "Highly Enriched Plutonium-239",
        new RBMKFuel().yield(100000000.0D).stats(0.3D).function(BurnFunction.LINEAR).heat(1.25D).meltingPoint(2744.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_HEP241 = fuel(
        "rbmk_fuel_hep241", "rbmk_pellet_hep241", "Highly Enriched Plutonium-241",
        new RBMKFuel().yield(100000000.0D).stats(0.4D).function(BurnFunction.LINEAR).heat(1.75D).meltingPoint(2744.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_LEA = fuel(
        "rbmk_fuel_lea", "rbmk_pellet_lea", "Low Enriched Americium-242",
        new RBMKFuel().yield(100000000.0D).stats(6.0D, 10.0D).function(BurnFunction.SQUARE_ROOT).depletion(DepletionFunction.RAISING_SLOPE).heat(1.5D).meltingPoint(3986.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_MEA = fuel(
        "rbmk_fuel_mea", "rbmk_pellet_mea", "Medium Enriched Americium-242",
        new RBMKFuel().yield(100000000.0D).stats(0.9D, 20.0D, 600.0D).function(BurnFunction.ARCH).xenon(0.02D, 50.0D).heat(1.6D).meltingPoint(3986.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_HEA241 = fuel(
        "rbmk_fuel_hea241", "rbmk_pellet_hea241", "Highly Enriched Americium-241",
        new RBMKFuel().yield(100000000.0D).stats(6.5D, 15.0D).function(BurnFunction.SQUARE_ROOT).heat(1.85D).meltingPoint(3986.0D).neutrons(NeutronType.FAST, NeutronType.FAST)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_HEA242 = fuel(
        "rbmk_fuel_hea242", "rbmk_pellet_hea242", "Highly Enriched Americium-242",
        new RBMKFuel().yield(100000000.0D).stats(0.45D).function(BurnFunction.LINEAR).heat(2.0D).meltingPoint(3386.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_MEN = fuel(
        "rbmk_fuel_men", "rbmk_pellet_men", "Medium Enriched Neptunium-237",
        new RBMKFuel().yield(100000000.0D).stats(3.0D).function(BurnFunction.SQUARE_ROOT).depletion(DepletionFunction.RAISING_SLOPE).heat(0.75D).meltingPoint(2800.0D).neutrons(NeutronType.ANY, NeutronType.FAST)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_HEN = fuel(
        "rbmk_fuel_hen", "rbmk_pellet_hen", "Highly Enriched Neptunium-237",
        new RBMKFuel().yield(100000000.0D).stats(4.0D).function(BurnFunction.SQUARE_ROOT).meltingPoint(2800.0D).neutrons(NeutronType.FAST, NeutronType.FAST)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_MOX = fuel(
        "rbmk_fuel_mox", "rbmk_pellet_mox", "Mixed LEU & LEP Oxide",
        new RBMKFuel().yield(100000000.0D).stats(10.0D).function(BurnFunction.LOG_TEN).depletion(DepletionFunction.RAISING_SLOPE).meltingPoint(2815.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_LES = fuel(
        "rbmk_fuel_les", "rbmk_pellet_les", "Low Enriched Schrabidium-326",
        new RBMKFuel().yield(100000000.0D).stats(5.0D).function(BurnFunction.SQUARE_ROOT).heat(1.25D).meltingPoint(2500.0D).neutrons(NeutronType.SLOW, NeutronType.SLOW)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_MES = fuel(
        "rbmk_fuel_mes", "rbmk_pellet_mes", "Medium Enriched Schrabidium-326",
        new RBMKFuel().yield(100000000.0D).stats(0.75D, 0.0D, 750.0D).function(BurnFunction.ARCH).heat(1.5D).meltingPoint(2750.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_HES = fuel(
        "rbmk_fuel_hes", "rbmk_pellet_hes", "Highly Enriched Schrabidium-326",
        new RBMKFuel().yield(100000000.0D).stats(0.9D).function(BurnFunction.LINEAR).depletion(DepletionFunction.LINEAR).heat(1.75D).meltingPoint(3000.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_LEAUS = fuel(
        "rbmk_fuel_leaus", "rbmk_pellet_leaus", "Low Enriched Australium (Tasmanite)",
        new RBMKFuel().yield(100000000.0D).stats(0.3D).function(BurnFunction.SIGMOID).depletion(DepletionFunction.LINEAR).xenon(0.05D, 50.0D).heat(1.5D).meltingPoint(7029.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_HEAUS = fuel(
        "rbmk_fuel_heaus", "rbmk_pellet_heaus", "Highly Enriched Australium (Ayerite)",
        new RBMKFuel().yield(100000000.0D).stats(3.5D).function(BurnFunction.SQUARE_ROOT).xenon(0.05D, 50.0D).heat(2.0D).meltingPoint(5211.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_UNOBTAINIUM = fuel(
        "rbmk_fuel_unobtainium", "rbmk_pellet_unobtainium", "The Strongest Manmade Neutron Emitter",
        new RBMKFuel().yield(250000000.0D).stats(40.0D, 1.0D).function(BurnFunction.SQUARE_ROOT).depletion(DepletionFunction.BOOSTED_SLOPE).heat(0.01D).diffusion(0.2D).meltingPoint(6000.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_RA226BE = fuel(
        "rbmk_fuel_ra226be", "rbmk_pellet_ra226be", "Radium-226 & Beryllium Neutron Source",
        new RBMKFuel().yield(100000000.0D).stats(0.0D, 20.0D).function(BurnFunction.PASSIVE).depletion(DepletionFunction.LINEAR).xenon(0.0D, 50.0D).heat(0.035D).diffusion(0.5D).meltingPoint(700.0D).neutrons(NeutronType.SLOW, NeutronType.SLOW)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_PO210BE = fuel(
        "rbmk_fuel_po210be", "rbmk_pellet_po210be", "Polonium-210 & Beryllium Neutron Source",
        new RBMKFuel().yield(25000000.0D).stats(0.0D, 50.0D).function(BurnFunction.PASSIVE).depletion(DepletionFunction.LINEAR).xenon(0.0D, 50.0D).heat(0.1D).diffusion(0.05D).meltingPoint(1287.0D).neutrons(NeutronType.SLOW, NeutronType.SLOW)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_PU238BE = fuel(
        "rbmk_fuel_pu238be", "rbmk_pellet_pu238be", "Plutonium-238 & Beryllium Neutron Source",
        new RBMKFuel().yield(50000000.0D).stats(4.0D, 40.0D).function(BurnFunction.SQUARE_ROOT).heat(0.1D).diffusion(0.05D).meltingPoint(1287.0D).neutrons(NeutronType.SLOW, NeutronType.SLOW)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_BALEFIRE_GOLD = fuel(
        "rbmk_fuel_balefire_gold", "rbmk_pellet_balefire_gold", "Antihydrogen in a Magnetized Gold-198 Lattice",
        new RBMKFuel().yield(100000000.0D).stats(0.8D, 10.0D).function(BurnFunction.ARCH).depletion(DepletionFunction.LINEAR).xenon(0.0D, 50.0D).meltingPoint(5000.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_FLASHLEAD = fuel(
        "rbmk_fuel_flashlead", "rbmk_pellet_flashlead", "Antihydrogen confined by a Magnetized Gold-198 & Lead-209 Lattice",
        new RBMKFuel().yield(250000000.0D).stats(1.0D, 50.0D, 1500.0D).function(BurnFunction.ARCH).depletion(DepletionFunction.LINEAR).xenon(0.0D, 50.0D).meltingPoint(5050.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_ZFB_BISMUTH = fuel(
        "rbmk_fuel_zfb_bismuth", "rbmk_pellet_zfb_bismuth", "Zirconium Fast Breeder - LEU/HEP-241 -> Bi",
        new RBMKFuel().yield(50000000.0D).stats(2.0D).function(BurnFunction.SQUARE_ROOT).heat(1.75D).meltingPoint(2744.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_ZFB_PU241 = fuel(
        "rbmk_fuel_zfb_pu241", "rbmk_pellet_zfb_pu241", "Zirconium Fast Breeder - HEU-235/HEP-240 -> Pu241",
        new RBMKFuel().yield(50000000.0D).stats(2.0D).function(BurnFunction.SQUARE_ROOT).meltingPoint(2865.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_ZFB_AM_MIX = fuel(
        "rbmk_fuel_zfb_am_mix", "rbmk_pellet_zfb_am_mix", "Zirconium Fast Breeder - HEP-241 -> HEA",
        new RBMKFuel().yield(50000000.0D).stats(0.2D).function(BurnFunction.LINEAR).heat(1.75D).meltingPoint(3744.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_BALEFIRE = fuel(
        "rbmk_fuel_balefire", "rbmk_pellet_balefire", "Draconic Flames",
        new RBMKFuel().yield(100000000.0D).stats(1.0D, 35.0D).function(BurnFunction.LINEAR).xenon(0.0D, 50.0D).heat(3.0D).meltingPoint(8652.0D)
    );
    public static final DeferredItem<RBMKFuelRodItem> RBMK_FUEL_DRX = fuel(
        "rbmk_fuel_drx", "rbmk_pellet_drx", "\u00a7kcan't you hear, can't you hear the thunder?",
        new RBMKFuel().yield(100000000.0D).stats(0.1D, 10.0D).function(BurnFunction.QUADRATIC).heat(0.1D).meltingPoint(100000.0D)
    );

    private static DeferredItem<RBMKFuelRodItem> fuel(String id, String pelletId, String fullName, RBMKFuel fuel) {
        DeferredItem<RBMKPelletItem> pellet = ITEMS.registerItem(pelletId, properties -> new RBMKPelletItem(properties.component(HbmDataComponents.RBMK_PELLET_GRADE, 0), fullName));
        DeferredItem<RBMKFuelRodItem> rod = ITEMS.register(id, () -> new RBMKFuelRodItem(
            new Item.Properties().stacksTo(1).craftRemainder(HbmItems.RBMK_FUEL_EMPTY.get()), fullName, fuel, pellet
        ));
        PELLETS.add(pellet);
        FUEL_RODS.add(rod);
        return rod;
    }

    public static void addBlockItems(CreativeModeTab.Output output) {
        ITEMS.getEntries().forEach(holder -> {
            if (holder.get() instanceof BlockItem) {
                output.accept(holder.get());
            }
        });
    }

    public static void addControlTabItems(CreativeModeTab.Output output) {
        output.accept(SCREWDRIVER);
        output.accept(SCREWDRIVER_DESH);
        output.accept(HAND_DRILL);
        output.accept(HAND_DRILL_DESH);
        output.accept(RBMK_TOOL);
        output.accept(RBMK_LID);
        output.accept(RBMK_LID_GLASS);
        FUEL_RODS.forEach(output::accept);
        for (DeferredItem<RBMKPelletItem> pellet : PELLETS) {
            for (int grade = 0; grade < RBMKPelletItem.GRADES; grade++) {
                output.accept(RBMKPelletItem.withGrade(pellet.get(), 1, grade));
            }
        }
    }
}
