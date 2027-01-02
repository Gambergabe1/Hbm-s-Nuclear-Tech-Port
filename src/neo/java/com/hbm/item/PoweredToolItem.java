package com.hbm.item;

import com.hbm.registry.HbmDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;

import java.util.Set;

/** An electric tool or weapon. */
public class PoweredToolItem extends Item implements PoweredTool {
    private final Set<ItemAbility> abilities;
    private final int enchantmentValue;
    private final int capacity;
    private final int chargeRate;
    private final int consumption;
    private final boolean sword;

    /** @param mineable what it digs, or null if it is a sword */
    public PoweredToolItem(Tier tier, TagKey<Block> mineable, Set<ItemAbility> abilities, int capacity, int chargeRate, int consumption, Properties properties) {
        super(properties.stacksTo(1).component(DataComponents.TOOL, mineable == null ? SwordItem.createToolProperties() : tier.createToolProperties(mineable)));
        this.sword = mineable == null;
        this.abilities = abilities;
        this.enchantmentValue = tier.getEnchantmentValue();
        this.capacity = capacity;
        this.chargeRate = chargeRate;
        this.consumption = consumption;
    }

    @Override
    public int getCapacity() {
        return capacity;
    }

    @Override
    public int getChargeRate() {
        return chargeRate;
    }

    @Override
    public int getConsumption() {
        return consumption;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return hasPower(stack) ? super.getDestroySpeed(stack, state) : 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return hasPower(stack) && super.isCorrectToolForDrops(stack, state);
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !sword || !player.isCreative();
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        return abilities.contains(ability) && hasPower(stack);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F) {
            drain(stack, consumption);
        }
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        drain(stack, sword ? consumption : consumption * 2);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return stack.getCount() == 1;
    }

    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.has(HbmDataComponents.ENERGY);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getStoredEnergy(stack) / capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb((float) getStoredEnergy(stack) / capacity / 3.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    /** Losing charge with every block must not start the block over. */
    @Override
    public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        return !oldStack.is(newStack.getItem());
    }
}
