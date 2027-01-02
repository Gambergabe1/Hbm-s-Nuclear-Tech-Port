package com.hbm.gun;

import com.hbm.entity.projectile.BulletEntity;
import com.hbm.registry.HbmDataComponents;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Fires and reloads the guns players hold. */
public final class GunHandler {
    /** In blocks per tick, before the velocity of the ammunition. */
    private static final float MUZZLE_SPEED = 2.0F;
    private static final double MUZZLE_DROP = 0.1D;
    private static final double MUZZLE_SIDE = 0.16D;

    private static final Map<UUID, Trigger[]> TRIGGERS = new HashMap<>();

    /** A hand with a gun in it. */
    private static final class Trigger {
        private ItemStack gun = ItemStack.EMPTY;
        private boolean primary;
        private boolean secondary;
        private int cooldown;
        private int charge;
        private boolean chargingSecondary;
        /** Ticks until the next rounds go in; -1 if the gun is not being reloaded. */
        private int reload = -1;
    }

    private GunHandler() {
    }

    /** The hand a button fires, or null if it does something else. */
    @Nullable
    public static InteractionHand handFor(Player player, boolean secondary) {
        Gun main = Gun.of(player.getMainHandItem());
        if (!secondary) {
            return main == null ? null : InteractionHand.MAIN_HAND;
        }
        if (main != null && main.secondary().isPresent()) {
            return InteractionHand.MAIN_HAND;
        }
        boolean free = main != null || player.getMainHandItem().isEmpty();
        return free && Gun.of(player.getOffhandItem()) != null ? InteractionHand.OFF_HAND : null;
    }

    public static void onTrigger(ServerPlayer player, boolean secondary, boolean pressed) {
        if (player.isSpectator() || !player.isAlive()) {
            return;
        }
        InteractionHand hand = handFor(player, secondary);
        for (InteractionHand other : InteractionHand.values()) {
            Trigger trigger = trigger(player, other);
            boolean alternative = secondary && other == InteractionHand.MAIN_HAND;
            if (!pressed || other != hand) {
                if (other == InteractionHand.MAIN_HAND || secondary) {
                    release(player, trigger, other, alternative);
                }
                continue;
            }
            press(player, trigger, other, alternative);
        }
    }

    private static void press(ServerPlayer player, Trigger trigger, InteractionHand hand, boolean alternative) {
        ItemStack stack = player.getItemInHand(hand);
        Gun.Mode mode = mode(stack, alternative);
        if (mode == null || (alternative ? trigger.secondary : trigger.primary)) {
            return;
        }
        trigger.gun = stack;
        if (alternative) {
            trigger.secondary = true;
        } else {
            trigger.primary = true;
        }
        if (mode.spinUp() > 0) {
            trigger.cooldown = Math.max(trigger.cooldown, mode.spinUp());
            play(player, mode.sounds().start(), 1.0F);
        } else if (canShoot(player, trigger, stack, mode, alternative)) {
            if (mode.chargeTime() > 0) {
                trigger.charge = mode.chargeTime();
                trigger.chargingSecondary = alternative;
                play(player, mode.sounds().start(), 1.0F);
            } else {
                shoot(player, trigger, hand, stack, mode, alternative);
            }
        }
    }

    private static void release(ServerPlayer player, Trigger trigger, InteractionHand hand, boolean alternative) {
        boolean wasPressed = alternative ? trigger.secondary : trigger.primary;
        if (!wasPressed) {
            return;
        }
        if (alternative) {
            trigger.secondary = false;
        } else {
            trigger.primary = false;
        }
        Gun.Mode mode = mode(player.getItemInHand(hand), alternative);
        if (mode != null) {
            play(player, mode.sounds().stop(), 1.0F);
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Trigger[] triggers = TRIGGERS.get(player.getUUID());
        if (triggers == null) {
            return;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            tick(player, triggers[hand.ordinal()], hand);
        }
    }

    private static void tick(ServerPlayer player, Trigger trigger, InteractionHand hand) {
        if (trigger.cooldown > 0) {
            trigger.cooldown--;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (trigger.gun.isEmpty()) {
            return;
        }
        // Every change to the stack makes the inventory hold a new one, so only the item can be compared.
        Gun gun = Gun.of(stack);
        if (gun == null || !stack.is(trigger.gun.getItem()) || !player.isAlive()) {
            cancelReload(player, trigger);
            trigger.gun = ItemStack.EMPTY;
            trigger.primary = false;
            trigger.secondary = false;
            trigger.charge = 0;
            return;
        }
        trigger.gun = stack;
        if (trigger.charge > 0 && --trigger.charge == 0) {
            Gun.Mode mode = mode(stack, trigger.chargingSecondary);
            if (mode != null && chamber(player, stack, mode, trigger.chargingSecondary) != null) {
                shoot(player, trigger, hand, stack, mode, trigger.chargingSecondary);
            }
        }
        if (trigger.primary && gun.primary().automatic() && canShoot(player, trigger, stack, gun.primary(), false)) {
            shoot(player, trigger, hand, stack, gun.primary(), false);
        } else if (trigger.secondary && gun.secondary().isPresent() && gun.secondary().get().automatic()
            && canShoot(player, trigger, stack, gun.secondary().get(), true)) {
            shoot(player, trigger, hand, stack, gun.secondary().get(), true);
        }
        if (trigger.reload >= 0) {
            tickReload(player, trigger, stack, gun.primary());
        }
    }

    @Nullable
    private static Gun.Mode mode(ItemStack stack, boolean secondary) {
        Gun gun = Gun.of(stack);
        return gun == null ? null : secondary ? gun.secondary().orElse(null) : gun.primary();
    }

    private static boolean canShoot(ServerPlayer player, Trigger trigger, ItemStack stack, Gun.Mode mode, boolean secondary) {
        return trigger.cooldown == 0 && trigger.charge == 0 && trigger.reload < 0 && !isWornOut(stack) && chamber(player, stack, mode, secondary) != null;
    }

    public static boolean isWornOut(ItemStack stack) {
        return stack.isDamageableItem() && stack.getDamageValue() >= stack.getMaxDamage();
    }

    /** What the next shot is going to be, or null if there is nothing left. */
    @Nullable
    private static Item chamber(Player player, ItemStack stack, Gun.Mode mode, boolean secondary) {
        if (mode.magazine().isPresent() && !secondary) {
            LoadedMagazine magazine = stack.get(HbmDataComponents.LOADED_MAGAZINE);
            return magazine == null || Gun.ammunition(magazine.ammo().value()) == null ? null : magazine.ammo().value();
        }
        return findAmmo(player, mode);
    }

    /** The first kind of ammunition the player has, or null; in creative mode there is always some. */
    @Nullable
    public static Item findAmmo(Player player, Gun.Mode mode) {
        Item fallback = null;
        for (Item item : mode.ammoItems()) {
            if (Gun.ammunition(item) == null) {
                continue;
            }
            if (count(player, item) > 0) {
                return item;
            }
            if (fallback == null) {
                fallback = item;
            }
        }
        return player.hasInfiniteMaterials() ? fallback : null;
    }

    public static int count(Player player, Item item) {
        Inventory inventory = player.getInventory();
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(item)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static boolean take(Player player, Item item) {
        if (player.hasInfiniteMaterials()) {
            return true;
        }
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(item)) {
                stack.shrink(1);
                inventory.setChanged();
                return true;
            }
        }
        return false;
    }

    private static int enchantment(ServerPlayer player, ItemStack stack, ResourceKey<Enchantment> enchantment) {
        return player.registryAccess().lookup(Registries.ENCHANTMENT)
            .flatMap(registry -> registry.get(enchantment))
            .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
            .orElse(0);
    }

    private static void shoot(ServerPlayer player, Trigger trigger, InteractionHand hand, ItemStack stack, Gun.Mode mode, boolean secondary) {
        ServerLevel level = player.serverLevel();
        boolean endless = player.hasInfiniteMaterials() || enchantment(player, stack, Enchantments.INFINITY) > 0;
        boolean magazineFed = mode.magazine().isPresent() && !secondary;
        int unbreaking = enchantment(player, stack, Enchantments.UNBREAKING);
        for (int i = 0; i < mode.roundsPerShot(); i++) {
            Item ammo = chamber(player, stack, mode, secondary);
            if (ammo == null) {
                break;
            }
            Ammunition ammunition = Gun.ammunition(ammo).with(mode.modifiers());
            if (ammunition.flight().lifetime() > 0) {
                int projectiles = ammunition.projectiles().sample(player.getRandom());
                for (int projectile = 0; projectile < projectiles; projectile++) {
                    BulletEntity bullet = new BulletEntity(level, player, ammo, stack.getItem(), secondary);
                    bullet.launch(muzzle(player, hand), player.getLookAngle(), MUZZLE_SPEED, ammunition.flight().spread());
                    level.addFreshEntity(bullet);
                }
            }
            if (!endless) {
                if (magazineFed) {
                    setRounds(stack, ammo, stack.get(HbmDataComponents.LOADED_MAGAZINE).rounds() - 1);
                } else {
                    take(player, ammo);
                }
            }
            if (stack.isDamageableItem() && !player.hasInfiniteMaterials()) {
                int wear = Mth.positiveCeilDiv(ammunition.wear(), 1 + unbreaking);
                stack.setDamageValue(Math.min(stack.getMaxDamage(), stack.getDamageValue() + wear));
            }
        }
        trigger.cooldown = mode.interval();
        play(player, mode.sounds().shot(), mode.sounds().pitch());
    }

    private static Vec3 muzzle(ServerPlayer player, InteractionHand hand) {
        boolean right = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
        float yaw = player.getYRot() * Mth.DEG_TO_RAD;
        double side = right ? -MUZZLE_SIDE : MUZZLE_SIDE;
        return new Vec3(player.getX() + Mth.cos(yaw) * side, player.getEyeY() - MUZZLE_DROP, player.getZ() + Mth.sin(yaw) * side);
    }

    private static void setRounds(ItemStack stack, Item ammo, int rounds) {
        if (rounds <= 0) {
            stack.remove(HbmDataComponents.LOADED_MAGAZINE);
        } else {
            stack.set(HbmDataComponents.LOADED_MAGAZINE, new LoadedMagazine(ammo.builtInRegistryHolder(), rounds));
        }
    }

    /** Starts to reload a gun in either hand, or empties it when sneaking. */
    public static void onReload(ServerPlayer player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            Gun gun = Gun.of(stack);
            if (gun == null || gun.primary().magazine().isEmpty()) {
                continue;
            }
            Trigger trigger = trigger(player, hand);
            if (trigger.reload >= 0) {
                return;
            }
            if (player.isShiftKeyDown() ? unload(player, stack) : startReload(player, trigger, stack, gun.primary())) {
                return;
            }
        }
    }

    private static boolean startReload(ServerPlayer player, Trigger trigger, ItemStack stack, Gun.Mode mode) {
        Gun.Magazine magazine = mode.magazine().orElseThrow();
        if (rounds(stack) >= magazine.capacity() || ammoToLoad(player, stack, mode) == null) {
            return false;
        }
        trigger.gun = stack;
        trigger.reload = magazine.reloadTime();
        player.getCooldowns().addCooldown(stack.getItem(), magazine.reloadTime());
        play(player, mode.sounds().reload(), 1.0F);
        return true;
    }

    private static int rounds(ItemStack stack) {
        LoadedMagazine magazine = stack.get(HbmDataComponents.LOADED_MAGAZINE);
        return magazine == null ? 0 : magazine.rounds();
    }

    /** A magazine holds only one kind of ammunition at a time. */
    @Nullable
    private static Item ammoToLoad(Player player, ItemStack stack, Gun.Mode mode) {
        LoadedMagazine magazine = stack.get(HbmDataComponents.LOADED_MAGAZINE);
        if (magazine == null) {
            return findAmmo(player, mode);
        }
        Item item = magazine.ammo().value();
        boolean available = player.hasInfiniteMaterials() || count(player, item) > 0;
        return available && Gun.ammunition(item) != null ? item : null;
    }

    private static void tickReload(ServerPlayer player, Trigger trigger, ItemStack stack, Gun.Mode mode) {
        if (trigger.reload-- > 0) {
            return;
        }
        Gun.Magazine magazine = mode.magazine().orElse(null);
        Item ammo = magazine == null ? null : ammoToLoad(player, stack, mode);
        if (ammo == null) {
            return;
        }
        int perItem = Gun.ammunition(ammo).rounds();
        int rounds = rounds(stack);
        do {
            if (!take(player, ammo)) {
                break;
            }
            rounds = Math.min(magazine.capacity(), rounds + perItem);
        } while (!magazine.single() && rounds < magazine.capacity());
        setRounds(stack, ammo, rounds);
        play(player, mode.sounds().loaded(), 1.0F);
        if (magazine.single() && rounds < magazine.capacity() && ammoToLoad(player, stack, mode) != null) {
            trigger.reload = magazine.reloadTime();
            player.getCooldowns().addCooldown(stack.getItem(), magazine.reloadTime());
        }
    }

    private static void cancelReload(ServerPlayer player, Trigger trigger) {
        if (trigger.reload >= 0) {
            trigger.reload = -1;
            player.getCooldowns().removeCooldown(trigger.gun.getItem());
        }
    }

    /** Gives back whatever makes up whole items; a magazine that has been started is lost. */
    private static boolean unload(ServerPlayer player, ItemStack stack) {
        LoadedMagazine magazine = stack.remove(HbmDataComponents.LOADED_MAGAZINE);
        if (magazine == null) {
            return false;
        }
        Ammunition ammunition = Gun.ammunition(magazine.ammo().value());
        int items = ammunition == null ? 0 : magazine.rounds() / ammunition.rounds();
        if (items > 0 && !player.hasInfiniteMaterials()) {
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(magazine.ammo(), items));
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.5F, 1.0F);
        return true;
    }

    private static void play(ServerPlayer player, Optional<Holder<SoundEvent>> sound, float pitch) {
        sound.ifPresent(holder -> player.level().playSound(
            null, player.getX(), player.getY(), player.getZ(), holder, SoundSource.PLAYERS, 1.0F, pitch));
    }

    private static Trigger trigger(ServerPlayer player, InteractionHand hand) {
        return TRIGGERS.computeIfAbsent(player.getUUID(), id -> new Trigger[] {new Trigger(), new Trigger()})[hand.ordinal()];
    }

    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        TRIGGERS.remove(event.getEntity().getUUID());
    }
}
