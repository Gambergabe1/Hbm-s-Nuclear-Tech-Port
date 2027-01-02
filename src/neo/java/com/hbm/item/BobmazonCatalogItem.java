package com.hbm.item;

import com.hbm.client.screen.BobmazonScreen;
import com.hbm.recipe.BobmazonOffer;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** For ordering things that a rocket delivers. What there is comes from the {@link BobmazonOffer} recipes. */
public final class BobmazonCatalogItem extends Item {
    private final BobmazonOffer.Catalog catalog;

    public BobmazonCatalogItem(BobmazonOffer.Catalog catalog, Properties properties) {
        super(properties);
        this.catalog = catalog;
    }

    public static boolean isHolding(Player player, BobmazonOffer.Catalog catalog) {
        return player.isHolding(stack -> stack.getItem() instanceof BobmazonCatalogItem item && item.catalog == catalog);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            BobmazonScreen.open(catalog);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
