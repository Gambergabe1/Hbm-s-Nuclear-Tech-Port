package com.hbm.item;

import java.util.List;
import java.util.function.Supplier;

import com.hbm.registry.HbmDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * A warm pellet for thermoelectric machines. It decays from the moment a player or a machine first holds it, in real time
 * and so also while the world is closed.
 */
public final class RTGPelletItem extends Item {
    private static final int FACTS = 16;
    private static final int MILLIS_PER_TICK = 50;

    private final int heat;
    private final Supplier<? extends Item> decayed;
    private final long halfLife;
    private final int halfLives;

    /** @param halfLives after this many half-lives of {@code halfLife} ticks, it is spent */
    public RTGPelletItem(Properties properties, int heat, Supplier<? extends Item> decayed, long halfLife, int halfLives) {
        super(properties.stacksTo(1));
        this.heat = heat;
        this.decayed = decayed;
        this.halfLife = halfLife;
        this.halfLives = halfLives;
    }

    /** Lets all pellets of a machine decay and adds up their heat. */
    public static int tickAll(List<ItemStack> stacks) {
        int total = 0;
        for (int slot = 0; slot < stacks.size(); slot++) {
            ItemStack stack = stacks.get(slot);
            if (stack.getItem() instanceof RTGPelletItem pellet) {
                startDecay(stack);
                total += pellet.power(stack);
                if (pellet.age(stack) >= pellet.lifespan()) {
                    stacks.set(slot, new ItemStack(pellet.decayed.get()));
                }
            }
        }
        return total;
    }

    private static long now() {
        return System.currentTimeMillis() / MILLIS_PER_TICK;
    }

    private static void startDecay(ItemStack stack) {
        if (!stack.has(HbmDataComponents.DECAY_START.get())) {
            stack.set(HbmDataComponents.DECAY_START.get(), now());
        }
    }

    private long lifespan() {
        return halfLife * halfLives;
    }

    private long age(ItemStack stack) {
        Long start = stack.get(HbmDataComponents.DECAY_START.get());
        return start == null ? 0 : Mth.clamp(now() - start, 0, lifespan());
    }

    private double left(ItemStack stack) {
        return Math.pow(0.5D, age(stack) / (double) halfLife);
    }

    /** What the pellet gives at the moment. */
    public int power(ItemStack stack) {
        return (int) Math.ceil(heat * left(stack));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide) {
            startDecay(stack);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            player.sendSystemMessage(Component.translatable("info.hbm.rtg_fact." + level.random.nextInt(FACTS)).withStyle(ChatFormatting.YELLOW));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return age(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(MAX_BAR_WIDTH * (float) left(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb((float) left(stack) / 3.0F, 1.0F, 1.0F);
    }

    /** The start of the decay syncs to players, which is no reason to swing the item again. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(oldStack.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.item.rtgHeat", power(stack)).withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("desc.item.rtgFuelLeft", String.format("%.4f", left(stack) * 100.0D)).withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("desc.item.rtgDecay", new ItemStack(decayed.get()).getHoverName()));
        tooltip.add(Component.translatable("desc.item.rtgHalfLife", duration(halfLife)).withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("desc.item.rtgTimeLeft", duration(lifespan() - age(stack))).withStyle(ChatFormatting.YELLOW));
    }

    private static String duration(long ticks) {
        long seconds = ticks / 20;
        return String.format("%dy %dd %dh %dm %ds", seconds / 31_536_000, seconds / 86_400 % 365, seconds / 3_600 % 24, seconds / 60 % 60, seconds % 60);
    }
}
