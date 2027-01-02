package com.hbm.item;

import com.hbm.machine.InstantStructure;
import com.hbm.registry.HbmDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/** Puts whole machines into the world, for players in creative mode. */
public final class StructureWandItem extends Item {
    private static final int DESCRIPTION_LINES = 3;

    public StructureWandItem(Properties properties) {
        super(properties);
    }

    private static List<Holder.Reference<InstantStructure>> structures(HolderLookup.Provider registries) {
        return registries.lookupOrThrow(InstantStructure.REGISTRY).listElements().sorted(Comparator.comparing(holder -> holder.key().location())).toList();
    }

    /** The first one unless another has been chosen; null only if there is none at all. */
    @Nullable
    private static Holder<InstantStructure> selected(ItemStack stack, HolderLookup.Provider registries) {
        Holder<InstantStructure> selected = stack.get(HbmDataComponents.WAND_STRUCTURE);
        return selected != null ? selected : structures(registries).stream().findFirst().orElse(null);
    }

    private static void selectNext(ItemStack stack, Player player) {
        List<Holder.Reference<InstantStructure>> structures = structures(player.registryAccess());
        Holder<InstantStructure> selected = selected(stack, player.registryAccess());
        if (selected != null) {
            Holder<InstantStructure> next = structures.get((structures.indexOf(selected) + 1) % structures.size());
            stack.set(HbmDataComponents.WAND_STRUCTURE, next);
            player.displayClientMessage(Component.translatable("gui.hbm.structure_wand.set", next.value().name()), false);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isCreative()) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isSecondaryUseActive()) {
            selectNext(context.getItemInHand(), player);
            return InteractionResult.CONSUME;
        }
        Holder<InstantStructure> selected = selected(context.getItemInHand(), level.registryAccess());
        if (selected != null) {
            InstantStructure structure = selected.value();
            BlockPos pos = context.getClickedPos();
            structure.build(level, player.getXRot() <= 0.0F ? pos.below(structure.depth()) : pos);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isSecondaryUseActive()) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            selectNext(stack, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.creative").withStyle(ChatFormatting.GRAY));
        for (int line = 1; line <= DESCRIPTION_LINES; line++) {
            tooltip.add(Component.translatable("desc.structurewand." + line).withStyle(ChatFormatting.GRAY));
        }
        Holder<InstantStructure> selected = context.registries() == null ? null : selected(stack, context.registries());
        if (selected != null) {
            tooltip.add(Component.translatable("gui.hbm.structure_wand.structure", selected.value().name()).withStyle(ChatFormatting.YELLOW));
        }
    }
}
