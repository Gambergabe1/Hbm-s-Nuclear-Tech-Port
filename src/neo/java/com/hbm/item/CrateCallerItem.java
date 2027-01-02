package com.hbm.item;

import java.util.List;

import com.hbm.HbmNuclearTech;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** Makes a crate fall from the sky; which one is up to the loot table {@code supply_drop}. */
public final class CrateCallerItem extends Item {
    public static final ResourceKey<LootTable> DROPS =
        ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "supply_drop"));
    private static final int SPREAD = 15;
    private static final int HEIGHT = 255;

    public CrateCallerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            LootParams params = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .withLuck(player.getLuck())
                .create(LootContextParamSets.CHEST);
            serverLevel.getServer().reloadableRegistries().getLootTable(DROPS).getRandomItems(params, drop -> drop(serverLevel, player, drop));
            player.displayClientMessage(Component.translatable("chat.callsp"), false);
            level.playSound(null, player.blockPosition(), HbmSoundEvents.ITEM_TECH_BLEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void drop(ServerLevel level, Player player, ItemStack drop) {
        BlockPos pos = new BlockPos(
            player.getBlockX() + level.random.nextInt(2 * SPREAD + 1) - SPREAD,
            Math.min(HEIGHT, level.getMaxBuildHeight() - 1),
            player.getBlockZ() + level.random.nextInt(2 * SPREAD + 1) - SPREAD
        );
        if (drop.getItem() instanceof BlockItem crate && level.isEmptyBlock(pos)) {
            level.setBlockAndUpdate(pos, crate.getBlock().defaultBlockState());
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.callsp").withStyle(ChatFormatting.GRAY));
    }
}
