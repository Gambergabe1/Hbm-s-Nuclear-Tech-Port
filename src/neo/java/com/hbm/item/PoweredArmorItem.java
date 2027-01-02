package com.hbm.item;

import com.hbm.armor.ArmorModSlot;
import com.hbm.armor.HbmArmorUtil;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/** Armor that runs on energy and uses it up instead of wearing out. */
public class PoweredArmorItem extends ModularArmorItem implements EnergyItem {
    private final Power power;

    /**
     * @param consumption what each point of damage to the armor costs
     * @param drain what a full set uses every tick, for each piece
     */
    public record Power(int capacity, int chargeRate, int consumption, int drain) {
    }

    public PoweredArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties, ResourceLocation texture, float radiationResistance, Power power) {
        super(material, type, properties.durability(1), texture, texture, null, radiationResistance);
        this.power = power;
    }

    @Override
    public int getCapacity() {
        return power.capacity();
    }

    @Override
    public int getCapacity(ItemStack stack) {
        ItemStack battery = HbmArmorUtil.getInstalledArmorMod(stack, ArmorModSlot.BATTERY);
        return battery.getItem() instanceof BatteryArmorModItem mod ? (int) Math.min(power.capacity() * mod.getMultiplier(), Integer.MAX_VALUE) : power.capacity();
    }

    @Override
    public int getChargeRate() {
        return power.chargeRate();
    }

    public int getDrain() {
        return power.drain();
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<Item> onBroken) {
        drain(stack, (int) Math.min((long) amount * power.consumption(), Integer.MAX_VALUE));
        return 0;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getStoredEnergy(stack) < getCapacity(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getStoredEnergy(stack) / getCapacity(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(getStoredEnergy(stack) / (float) getCapacity(stack) / 3.0F, 1.0F, 1.0F);
    }
}
