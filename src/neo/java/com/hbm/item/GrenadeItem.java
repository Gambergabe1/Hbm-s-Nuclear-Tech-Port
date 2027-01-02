package com.hbm.item;

import com.hbm.entity.projectile.GrenadeEntity;
import com.hbm.gun.Grenade;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.List;
import java.util.Locale;

public class GrenadeItem extends Item implements ProjectileItem {
    public GrenadeItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    /** Lets players throw grenades that are not one of these items. */
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        Grenade grenade = Grenade.of(stack);
        if (grenade != null && !(stack.getItem() instanceof GrenadeItem) && !event.getEntity().getCooldowns().isOnCooldown(stack.getItem())) {
            launch(event.getLevel(), event.getEntity(), event.getHand(), grenade);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        }
    }

    public static void registerDispenserBehavior() {
        BuiltInRegistries.ITEM.stream().filter(GrenadeItem.class::isInstance).forEach(DispenserBlock::registerProjectileBehavior);
    }

    private static void launch(Level level, Player player, InteractionHand hand, Grenade grenade) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.5F,
            0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (!level.isClientSide) {
            GrenadeEntity entity = new GrenadeEntity(level, player, stack.copyWithCount(1));
            entity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, grenade.speed(), 1.0F);
            level.addFreshEntity(entity);
        }
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        stack.consume(1, player);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Grenade grenade = Grenade.of(stack);
        if (grenade == null) {
            return InteractionResultHolder.pass(stack);
        }
        launch(level, player, hand, grenade);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new GrenadeEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
    }

    public static void describe(Grenade grenade, List<Component> tooltip) {
        Component fuse = grenade.fuse().<Component>map(ticks -> ticks == 0
            ? Component.translatable("tooltip.hbm.grenade.instant")
            : Component.translatable("tooltip.hbm.grenade.seconds", seconds(ticks))
        ).orElseGet(() -> Component.translatable("tooltip.hbm.grenade.impact"));
        tooltip.add(Component.translatable("tooltip.hbm.grenade.fuse", fuse).withStyle(ChatFormatting.GRAY));
        int nuclear = grenade.impact().nuclear();
        if (nuclear > 0) {
            addBlast(tooltip, "trait.nucleargrenade", ChatFormatting.DARK_GREEN, nuclear);
        }
        if (grenade.impact().energySphere().cleansing()) {
            addBlast(tooltip, "trait.soliniumgrenade", ChatFormatting.DARK_AQUA, grenade.impact().energySphere().radius());
        }
    }

    private static void addBlast(List<Component> tooltip, String trait, ChatFormatting color, int radius) {
        tooltip.add(Component.literal("[").append(Component.translatable(trait)).append("]").withStyle(color));
        tooltip.add(Component.literal(" ").append(Component.translatable("tooltip.hbm.grenade.radius", radius)).withStyle(ChatFormatting.YELLOW));
    }

    private static String seconds(int ticks) {
        return ticks % 20 == 0 ? Integer.toString(ticks / 20) : String.format(Locale.ROOT, "%.1f", ticks / 20.0D);
    }
}
