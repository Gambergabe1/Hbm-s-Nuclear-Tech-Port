package com.hbm.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/** Food with consequences. */
public class EffectFoodItem extends LoreItem {
    private final Consumer<LivingEntity> effect;

    public EffectFoodItem(Properties properties, Consumer<LivingEntity> effect) {
        super(properties);
        this.effect = effect;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack left = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            effect.accept(entity);
        }
        return left;
    }
}
