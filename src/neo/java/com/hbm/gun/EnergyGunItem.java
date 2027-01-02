package com.hbm.gun;

import com.hbm.config.BombConfig;
import com.hbm.entity.effect.BlackHoleEntity;
import com.hbm.entity.effect.EnergySphereEntity;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Makes its own energy: using it while sneaking, or after having fired, puts in another charge. What it shoots is in the
 * {@link com.hbm.registry.HbmDataMaps#AMMUNITION} data map, under the gun itself.
 */
public final class EnergyGunItem extends GunItem {
    public static final int MAX_CHARGE = 10;
    private static final int PUMP_TIME = 30;
    private static final int CHARGE_DELAY = 15;
    private static final int OVERLOAD_RADIUS = 50;
    private static final float MUZZLE_SPEED = 2.0F;
    private static final float DIVERGENCE = 0.2F;

    private final boolean focused;

    /** @param focused whether all charges go into a single shot, which does something else for each of them */
    public EnergyGunItem(Properties properties, boolean focused) {
        super(properties);
        this.focused = focused;
    }

    public static int charge(ItemStack stack) {
        return stack.getOrDefault(HbmDataComponents.GUN_CHARGE, 0);
    }

    public static void setCharge(ItemStack stack, int charge) {
        if (charge > 0) {
            stack.set(HbmDataComponents.GUN_CHARGE, charge);
        } else {
            stack.remove(HbmDataComponents.GUN_CHARGE);
        }
    }

    public Ammunition charged(Ammunition ammunition, int charge) {
        return focused ? ammunition.with(impact(charge)) : ammunition;
    }

    private static Ammunition.Impact impact(int charge) {
        return switch (charge) {
            case 1 -> Ammunition.Impact.explosion(5.0F);
            case 2 -> Ammunition.Impact.explosion(10.0F);
            case 3 -> Ammunition.Impact.energySphere(10);
            case 4 -> Ammunition.Impact.energySphere(20);
            case 5 -> Ammunition.Impact.blackHole(1.0F, BlackHoleEntity.Kind.COUNTER_RESONANT);
            case 6 -> Ammunition.Impact.blackHole(1.75F, BlackHoleEntity.Kind.SINGULARITY);
            case 7 -> Ammunition.Impact.blackHole(2.5F, BlackHoleEntity.Kind.SUPER_HEATED);
            case 8 -> Ammunition.Impact.blackHole(5.0F, BlackHoleEntity.Kind.RAGING);
            case 9 -> Ammunition.Impact.blackHole(2.0F, BlackHoleEntity.Kind.BLACK_HOLE);
            default -> Ammunition.Impact.nuclear(BombConfig.GADGET_RADIUS.get());
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer shooter) {
            int charge = charge(stack);
            if (charge > 0 && !player.isShiftKeyDown()) {
                shoot(shooter, hand, charge);
                setCharge(stack, 0);
            }
            stack.set(HbmDataComponents.GUN_PUMPED_AT, level.getGameTime() + CHARGE_DELAY);
        }
        player.getCooldowns().addCooldown(this, PUMP_TIME);
        return InteractionResultHolder.consume(stack);
    }

    private void shoot(ServerPlayer shooter, InteractionHand hand, int charge) {
        ServerLevel level = shooter.serverLevel();
        Ammunition ammunition = Gun.ammunition(this);
        if (ammunition == null) {
            return;
        }
        for (int i = 0; i < (focused ? 1 : charge); i++) {
            BulletEntity bullet = new BulletEntity(level, shooter, this, Items.AIR, false);
            bullet.setCharge(charge);
            float spread = Math.min(1.0F, i * DIVERGENCE) / 3.0F + ammunition.flight().spread();
            bullet.launch(GunHandler.muzzle(shooter, hand), shooter.getLookAngle(), MUZZLE_SPEED, spread);
            level.addFreshEntity(bullet);
        }
        level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), HbmSoundEvents.WEAPON_SPARK_SHOOT, SoundSource.PLAYERS, 5.0F, 1.0F);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        Long pumpedAt = stack.get(HbmDataComponents.GUN_PUMPED_AT);
        // The time may be far off if the gun has been to another world.
        if (!(level instanceof ServerLevel serverLevel) || pumpedAt == null
            || level.getGameTime() < pumpedAt && pumpedAt - level.getGameTime() <= CHARGE_DELAY) {
            return;
        }
        stack.remove(HbmDataComponents.GUN_PUMPED_AT);
        level.playSound(null, holder.getX(), holder.getY(), holder.getZ(), HbmSoundEvents.WEAPON_B92_RELOAD, SoundSource.PLAYERS, 2.0F, 0.9F);
        int charge = charge(stack) + 1;
        if (charge > MAX_CHARGE) {
            level.playSound(null, holder.getX(), holder.getY(), holder.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 100.0F, 1.0F);
            EnergySphereEntity.detonate(serverLevel, holder.position(), OVERLOAD_RADIUS, false);
            charge = 0;
        }
        setCharge(stack, charge);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hbm.gun.charge", charge(stack), MAX_CHARGE).withStyle(ChatFormatting.GREEN));
    }
}
