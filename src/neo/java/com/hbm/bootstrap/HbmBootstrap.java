package com.hbm.bootstrap;

import com.hbm.airstrike.Airstrike;
import com.hbm.armor.Flight;
import com.hbm.client.SatelliteTooltip;
import com.hbm.client.armor.ArmorSetTooltip;
import com.hbm.client.armor.ArmorVision;
import com.hbm.entity.mob.Boss;
import com.hbm.event.HbmArmorSetEvents;
import com.hbm.HbmNuclearTech;
import com.hbm.client.HbmClientEvents;
import com.hbm.client.GunClient;
import com.hbm.client.MissileTooltip;
import com.hbm.client.sound.EntityLoopSound;
import com.hbm.client.renderer.item.GunRenderer;
import com.hbm.client.HbmClientInput;
import com.hbm.collider.CoilTooltip;
import com.hbm.darkfusion.DarkFusionTooltip;
import com.hbm.fusion.FusionShield;
import com.hbm.guide.GuideBook;
import com.hbm.gun.Ammunition;
import com.hbm.gun.GunHandler;
import com.hbm.entity.HbmEntityEvents;
import com.hbm.event.HbmArmorEvents;
import com.hbm.event.HbmCapabilityEvents;
import com.hbm.foundry.FoundryMaterial;
import com.hbm.lock.BlockLock;
import com.hbm.machine.InstantStructure;
import com.hbm.network.HbmNetwork;
import com.hbm.network.HbmNetworkEvents;
import com.hbm.reactor.ReactorFuelType;
import com.hbm.reactor.SideBlock;
import com.hbm.registry.HbmCreativeTabs;
import com.hbm.registry.HbmDataMaps;
import com.hbm.safe.SafeCore;
import com.hbm.siren.SirenTrack;
import com.hbm.tool.ToolAbilities;
import com.hbm.world.MeteorShower;
import com.hbm.world.Visitors;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

public final class HbmBootstrap {
    private HbmBootstrap() {
    }

    public static void register(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(HbmBootstrap::commonSetup);
        modEventBus.addListener(HbmCapabilityEvents::registerCapabilities);
        modEventBus.addListener(HbmEntityEvents::registerAttributes);
        modEventBus.addListener(HbmEntityEvents::registerSpawnPlacements);
        modEventBus.addListener(HbmNetwork::register);
        modEventBus.addListener(HbmDataMaps::register);
        modEventBus.addListener(FoundryMaterial::register);
        modEventBus.addListener(SirenTrack::register);
        modEventBus.addListener(ReactorFuelType::register);
        modEventBus.addListener(Ammunition::registerProjectiles);
        modEventBus.addListener(InstantStructure::register);
        modEventBus.addListener(GuideBook::register);
        modEventBus.addListener(Airstrike::register);
        modEventBus.addListener(HbmCreativeTabs::addVariants);
        NeoForge.EVENT_BUS.addListener(HbmNetworkEvents::onPlayerLoggedIn);
        NeoForge.EVENT_BUS.addListener(HbmNetworkEvents::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(HbmNetworkEvents::onStartTracking);
        NeoForge.EVENT_BUS.addListener(HbmArmorEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(HbmArmorSetEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(HbmArmorSetEvents::onDamage);
        NeoForge.EVENT_BUS.addListener(HbmArmorSetEvents::onJump);
        NeoForge.EVENT_BUS.addListener(HbmArmorSetEvents::onFall);
        NeoForge.EVENT_BUS.addListener(Flight::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(HbmArmorEvents::onLivingIncomingDamage);
        NeoForge.EVENT_BUS.addListener(HbmArmorEvents::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(HbmArmorEvents::onItemEaten);
        NeoForge.EVENT_BUS.addListener(com.hbm.util.HazardHandler::onLivingTick);
        NeoForge.EVENT_BUS.addListener(com.hbm.radiation.ChunkRadiation::onLevelTick);
        NeoForge.EVENT_BUS.addListener(com.hbm.gun.VolatileItems::onEntityTick);
        NeoForge.EVENT_BUS.addListener(com.hbm.radiation.Instability::onEntityTick);
        NeoForge.EVENT_BUS.addListener(com.hbm.event.HbmAdvancementEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(com.hbm.event.HiddenCatalogEvents::onUseBlock);
        NeoForge.EVENT_BUS.addListener(com.hbm.item.GrenadeItem::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(BlockLock::onUseBlock);
        NeoForge.EVENT_BUS.addListener(MeteorShower::onLevelTick);
        NeoForge.EVENT_BUS.addListener(Visitors::onLevelTick);
        NeoForge.EVENT_BUS.addListener(Boss::onTick);
        NeoForge.EVENT_BUS.addListener(Boss::onStartTracking);
        NeoForge.EVENT_BUS.addListener(Boss::onStopTracking);
        NeoForge.EVENT_BUS.addListener(ToolAbilities::onUse);
        NeoForge.EVENT_BUS.addListener(ToolAbilities::onBreakSpeed);
        NeoForge.EVENT_BUS.addListener(ToolAbilities::onBlockBroken);
        NeoForge.EVENT_BUS.addListener(ToolAbilities::onDrops);
        NeoForge.EVENT_BUS.addListener(com.hbm.gas.Outgassing::onBreak);
        NeoForge.EVENT_BUS.addListener(ToolAbilities::onDamage);
        NeoForge.EVENT_BUS.addListener(GunHandler::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(GunHandler::onPlayerLoggedOut);
        if (FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(HbmClientEvents::registerEntityRenderers);
            modEventBus.addListener(HbmClientEvents::registerLayerDefinitions);
            modEventBus.addListener(HbmClientEvents::registerGuiLayers);
            modEventBus.addListener(HbmClientEvents::registerParticles);
            modEventBus.addListener(HbmClientEvents::registerKeyMappings);
            modEventBus.addListener(HbmClientEvents::addArmorLayers);
            modEventBus.addListener(HbmClientEvents::registerMenuScreens);
            modEventBus.addListener(HbmClientEvents::registerClientExtensions);
            modEventBus.addListener(HbmClientEvents::registerBlockColors);
            modEventBus.addListener(HbmClientEvents::registerItemColors);
            modEventBus.addListener(HbmClientEvents::registerAdditionalModels);
            modEventBus.addListener(HbmClientEvents::registerReloadListeners);
            modEventBus.addListener(GunRenderer::registerClientExtensions);
            modEventBus.addListener(HbmClientEvents::clientSetup);
            NeoForge.EVENT_BUS.addListener(HbmClientInput::onClientTick);
            NeoForge.EVENT_BUS.addListener(GunClient::onClientTick);
            NeoForge.EVENT_BUS.addListener(GunClient::onEntityJoin);
            NeoForge.EVENT_BUS.addListener(EntityLoopSound::onEntityJoin);
            NeoForge.EVENT_BUS.addListener(com.hbm.client.renderer.effect.BeamRenderer::onClientTick);
            NeoForge.EVENT_BUS.addListener(com.hbm.client.renderer.effect.BeamRenderer::onRenderLevel);
            NeoForge.EVENT_BUS.addListener(GunClient::onInteract);
            NeoForge.EVENT_BUS.addListener(GunClient::onRenderLayer);
            NeoForge.EVENT_BUS.addListener(GunClient::addTooltip);
            NeoForge.EVENT_BUS.addListener(ToolAbilities::addTooltip);
            NeoForge.EVENT_BUS.addListener(ArmorSetTooltip::addTooltip);
            NeoForge.EVENT_BUS.addListener(ArmorVision::onRenderLiving);
            NeoForge.EVENT_BUS.addListener(ArmorVision::onRenderLevel);
            NeoForge.EVENT_BUS.addListener(ArmorVision::onRenderLayer);
            NeoForge.EVENT_BUS.addListener(MissileTooltip::addTooltip);
            NeoForge.EVENT_BUS.addListener(SatelliteTooltip::addTooltip);
            NeoForge.EVENT_BUS.addListener(FusionShield::addTooltip);
            NeoForge.EVENT_BUS.addListener(SafeCore::addTooltip);
            NeoForge.EVENT_BUS.addListener(CoilTooltip::addTooltip);
            NeoForge.EVENT_BUS.addListener(SideBlock::addTooltip);
            NeoForge.EVENT_BUS.addListener(DarkFusionTooltip::addTooltip);
            NeoForge.EVENT_BUS.addListener(HbmClientEvents::onClientLogout);
            NeoForge.EVENT_BUS.addListener(HbmClientEvents::onRecipesUpdated);
            NeoForge.EVENT_BUS.addListener(com.hbm.util.HazardHandler::addTooltip);
            NeoForge.EVENT_BUS.addListener(HbmClientEvents::addSmeltingTooltip);
        }

        HbmNuclearTech.LOGGER.info(
            "Initializing {} for NeoForge 1.21.1 with version {}",
            HbmNuclearTech.MODID,
            modContainer.getModInfo().getVersion()
        );
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(com.hbm.item.GrenadeItem::registerDispenserBehavior);
        event.enqueueWork(() -> HbmNuclearTech.LOGGER.info(
            "Lifecycle scaffold online: bootstrap, attachments, and packet registration now run through NeoForge entrypoints"
        ));
    }
}
