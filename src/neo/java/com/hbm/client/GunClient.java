package com.hbm.client;

import com.hbm.HbmNuclearTech;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.gun.Ammunition;
import com.hbm.gun.Grenade;
import com.hbm.gun.Gun;
import com.hbm.gun.GunHandler;
import com.hbm.gun.LoadedMagazine;
import com.hbm.network.payload.GunTriggerPayload;
import com.hbm.registry.HbmDataComponents;
import com.hbm.item.GrenadeItem;
import com.hbm.util.LegacyTooltipUtil;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Locale;

/** Triggers, crosshairs, ammunition counters and tooltips of guns. */
public final class GunClient {
    private static final ResourceLocation OVERLAY = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/misc/overlay_misc.png");
    private static final int MAIN_HAND_X = 98;
    private static final int OFF_HAND_X = -179;
    private static final int BAR_WIDTH = 50;

    private static final boolean[] KEY_DOWN = new boolean[2];
    private static final boolean[] TRIGGER_DOWN = new boolean[2];

    private static final float MAX_SPIN_SPEED = 40.0F;
    private static final float SPIN_UP = 2.0F;
    private static final float KICK_RECOVERY = 0.35F;
    /** Shots that started further away were not fired by the gun in hand, but came out of something it had fired. */
    private static final double MUZZLE_DISTANCE = 4.0D;
    private static final int CONTINUOUS_BEAM = 2;
    private static float kick;
    private static float lastKick;
    private static float spin;
    private static float lastSpin;
    private static float spinSpeed;

    private GunClient() {
    }

    /** How far the gun in hand has been thrown back by its last shot, from 0 to 1. */
    public static float kick(float partialTick) {
        return Mth.lerp(partialTick, lastKick, kick);
    }

    /** Where the barrels of a minigun are, in degrees. */
    public static float spin() {
        return Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), lastSpin, spin);
    }

    /** A continuous beam does not kick. */
    public static void kickBack(int beamDuration) {
        kick = Math.max(kick, beamDuration > CONTINUOUS_BEAM ? 1.0F : 0.15F);
    }

    public static void onEntityJoin(EntityJoinLevelEvent event) {
        Player player = Minecraft.getInstance().player;
        if (event.getLevel().isClientSide() && player != null && event.getEntity() instanceof BulletEntity bullet
            && bullet.getOwner() == player && bullet.distanceToSqr(player.getEyePosition()) < MUZZLE_DISTANCE * MUZZLE_DISTANCE) {
            kick = 1.0F;
        }
    }

    private static void animate() {
        lastKick = kick;
        kick = Math.max(0.0F, kick - KICK_RECOVERY);
        spinSpeed = Mth.clamp(spinSpeed + (TRIGGER_DOWN[0] ? SPIN_UP : -SPIN_UP), 0.0F, MAX_SPIN_SPEED);
        spin %= 360.0F;
        lastSpin = spin;
        spin += spinSpeed;
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.isPaused()) {
            animate();
        }
        if (minecraft.player == null || minecraft.getConnection() == null) {
            KEY_DOWN[0] = KEY_DOWN[1] = TRIGGER_DOWN[0] = TRIGGER_DOWN[1] = false;
            return;
        }
        update(minecraft, false, minecraft.options.keyAttack.isDown());
        update(minecraft, true, minecraft.options.keyUse.isDown());
    }

    private static void update(Minecraft minecraft, boolean secondary, boolean down) {
        int index = secondary ? 1 : 0;
        boolean pressed = down && minecraft.screen == null && !minecraft.player.isSpectator();
        if (pressed && !KEY_DOWN[index] && GunHandler.handFor(minecraft.player, secondary) != null) {
            TRIGGER_DOWN[index] = true;
            PacketDistributor.sendToServer(new GunTriggerPayload(secondary, true));
        } else if (!pressed && TRIGGER_DOWN[index]) {
            TRIGGER_DOWN[index] = false;
            PacketDistributor.sendToServer(new GunTriggerPayload(secondary, false));
        }
        KEY_DOWN[index] = pressed;
    }

    /** Guns neither hit nor dig. */
    public static void onInteract(InputEvent.InteractionKeyMappingTriggered event) {
        Player player = Minecraft.getInstance().player;
        if (player != null && !event.isPickBlock() && GunHandler.handFor(player, event.isUseItem()) != null) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    public static void onRenderLayer(RenderGuiLayerEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!event.getName().equals(VanillaGuiLayers.CROSSHAIR) || minecraft.player == null) {
            return;
        }
        Gun gun = Gun.of(minecraft.player.getMainHandItem());
        if (gun == null) {
            gun = Gun.of(minecraft.player.getOffhandItem());
            if (gun == null || !minecraft.player.getMainHandItem().isEmpty()) {
                return;
            }
        }
        event.setCanceled(true);
        Gun.Crosshair crosshair = gun.crosshair();
        if (crosshair == Gun.Crosshair.NONE || !minecraft.options.getCameraType().isFirstPerson()) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
            GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
        int size = crosshair.size();
        graphics.blit(OVERLAY, (graphics.guiWidth() - size) / 2, (graphics.guiHeight() - size) / 2, crosshair.u(), crosshair.v(), size, size);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    public static void renderAmmunition(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.hideGui || player.isSpectator()) {
            return;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            Gun gun = Gun.of(stack);
            if (gun == null) {
                continue;
            }
            int x = graphics.guiWidth() / 2 + (hand == InteractionHand.MAIN_HAND ? MAIN_HAND_X : OFF_HAND_X);
            int y = graphics.guiHeight() - 21;
            renderCounter(graphics, minecraft, player, stack, gun.primary(), x, y);
            if (hand == InteractionHand.MAIN_HAND) {
                gun.secondary().ifPresent(mode -> renderReserve(graphics, minecraft, player, mode, x, y - 18));
            }
            if (stack.isDamageableItem()) {
                int worn = BAR_WIDTH * stack.getDamageValue() / stack.getMaxDamage();
                graphics.blit(OVERLAY, x, y + 16, 94, 0, 52, 3);
                graphics.blit(OVERLAY, x + 1, y + 16, 95, 3, BAR_WIDTH - worn, 3);
            }
        }
    }

    private static void renderCounter(GuiGraphics graphics, Minecraft minecraft, Player player, ItemStack stack, Gun.Mode mode, int x, int y) {
        if (mode.magazine().isEmpty()) {
            renderReserve(graphics, minecraft, player, mode, x, y);
            return;
        }
        LoadedMagazine loaded = stack.get(HbmDataComponents.LOADED_MAGAZINE);
        Item ammo = loaded != null ? loaded.ammo().value() : nextAmmo(player, mode);
        if (ammo != null) {
            graphics.renderItem(new ItemStack(ammo), x, y);
        }
        String text = (loaded == null ? 0 : loaded.rounds()) + " / " + mode.magazine().get().capacity();
        graphics.drawString(minecraft.font, text, x + 16, y + 6, 0xFFFFFF);
    }

    private static void renderReserve(GuiGraphics graphics, Minecraft minecraft, Player player, Gun.Mode mode, int x, int y) {
        Item ammo = nextAmmo(player, mode);
        if (ammo != null) {
            graphics.renderItem(new ItemStack(ammo), x, y);
            graphics.drawString(minecraft.font, player.hasInfiniteMaterials() ? "∞" : Integer.toString(GunHandler.count(player, ammo)), x + 16, y + 6, 0xFFFFFF);
        }
    }

    /** What the gun would take, or what it could take if the player has none. */
    private static Item nextAmmo(Player player, Gun.Mode mode) {
        Item ammo = GunHandler.findAmmo(player, mode);
        if (ammo != null) {
            return ammo;
        }
        List<Item> items = mode.ammoItems();
        return items.isEmpty() ? null : items.getFirst();
    }

    public static void addTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> lines = event.getToolTip();
        Gun gun = Gun.of(stack);
        if (gun != null) {
            describe(gun, stack, lines);
        }
        Grenade grenade = Grenade.of(stack);
        if (grenade != null) {
            GrenadeItem.describe(grenade, lines);
        }
        Ammunition ammunition = Gun.ammunition(stack.getItem());
        // Fragments of a grenade may be made of the grenade itself.
        if (ammunition != null && grenade == null) {
            describe(ammunition, lines);
        }
        if (gun != null || ammunition != null || grenade != null) {
            LegacyTooltipUtil.appendLegacyDescription(stack.getItem(), stack, lines);
        }
    }

    private static void describe(Gun gun, ItemStack stack, List<Component> lines) {
        LoadedMagazine loaded = stack.get(HbmDataComponents.LOADED_MAGAZINE);
        gun.primary().magazine().ifPresentOrElse(
            magazine -> {
                int rounds = loaded == null ? 0 : loaded.rounds();
                lines.add(line("rounds", share(rounds, magazine.capacity())));
                if (loaded != null) {
                    lines.add(line("loaded", loaded.ammo().value().getDescription().copy().withStyle(ChatFormatting.YELLOW)));
                }
            },
            () -> lines.add(line("rounds", Component.translatable("tooltip.hbm.gun.inventory").withStyle(ChatFormatting.GOLD)))
        );
        lines.add(line("ammunition", ammoName(gun.primary())));
        gun.secondary().ifPresent(mode -> lines.add(line("secondary", ammoName(mode))));
        if (stack.isDamageableItem()) {
            lines.add(line("durability", share(stack.getMaxDamage() - stack.getDamageValue(), stack.getMaxDamage())));
        }
    }

    private static Component ammoName(Gun.Mode mode) {
        List<Item> items = mode.ammoItems();
        if (items.isEmpty()) {
            return Component.translatable("tooltip.hbm.gun.none").withStyle(ChatFormatting.RED);
        }
        MutableComponent name = items.getFirst().getDescription().copy();
        if (items.size() > 1) {
            name = Component.translatable("tooltip.hbm.gun.and_more", name, items.size() - 1);
        }
        return name.withStyle(ChatFormatting.YELLOW);
    }

    private static MutableComponent line(String key, Component value) {
        return Component.translatable("tooltip.hbm.gun." + key, value).withStyle(ChatFormatting.GRAY);
    }

    private static Component share(int amount, int total) {
        int green = total <= 0 ? 0 : Mth.clamp(255 * amount / total, 0, 255);
        return Component.literal(Integer.toString(amount)).withColor(Mth.hsvToRgb(green / 255.0F / 3.0F, 0.67F, 1.0F))
            .append(Component.literal(" / " + total).withStyle(ChatFormatting.DARK_GREEN));
    }

    private static void describe(Ammunition ammunition, List<Component> lines) {
        Ammunition.Damage damage = ammunition.damage();
        if (damage.max() > 0.0F) {
            String amount = damage.min() == damage.max() ? format(damage.min()) : format(damage.min()) + "–" + format(damage.max());
            int least = ammunition.projectiles().getMinValue();
            int most = ammunition.projectiles().getMaxValue();
            if (most > 1) {
                amount += " × " + (least == most ? most : least + "–" + most);
            }
            lines.add(Component.translatable("tooltip.hbm.gun.damage", amount).withStyle(ChatFormatting.DARK_GREEN));
        }
        if (ammunition.rounds() > 1) {
            lines.add(Component.translatable("tooltip.hbm.gun.rounds_per_item", ammunition.rounds()).withStyle(ChatFormatting.DARK_GREEN));
        }
    }

    private static String format(float amount) {
        return amount == (int) amount ? Integer.toString((int) amount) : String.format(Locale.ROOT, "%.1f", amount);
    }
}
