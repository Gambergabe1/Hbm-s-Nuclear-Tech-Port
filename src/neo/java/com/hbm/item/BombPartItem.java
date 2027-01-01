package com.hbm.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.function.Supplier;

/** Names the bombs that it goes into. */
public class BombPartItem extends Item {
    private final List<Supplier<? extends Block>> bombs;

    @SafeVarargs
    public BombPartItem(Properties properties, Supplier<? extends Block>... bombs) {
        super(properties);
        this.bombs = List.of(bombs);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.usedin"));
        for (Supplier<? extends Block> bomb : bombs) {
            tooltip.add(Component.literal(" ").append(bomb.get().getName()));
        }
    }
}
