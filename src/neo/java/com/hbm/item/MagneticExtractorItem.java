package com.hbm.item;

import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.block.DudBlock;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmItems;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Sucks the antimatter out of a balefire bomb, into empty cells. */
public final class MagneticExtractorItem extends LoreItem {
    private static final float EXPLOSION_CHANCE = 0.01F;
    private static final float BALEFIRE_CHANCE = 0.3F;
    private static final float RADIATION = 50.0F;

    public MagneticExtractorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null || !(level.getBlockState(context.getClickedPos()).getBlock() instanceof DudBlock dud) || dud.type() != DudBlock.Type.BALEFIRE) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel && takeCell(player)) {
            float chance = level.random.nextFloat();
            if (chance < EXPLOSION_CHANCE) {
                dud.detonate(serverLevel, context.getClickedPos());
            } else {
                Fluid fluid = chance < BALEFIRE_CHANCE ? HbmFluids.BALEFIRE.source().get() : HbmFluids.AMAT.source().get();
                ItemHandlerHelper.giveItemToPlayer(player, HbmItems.CELL.get().filledWith(fluid));
            }
            HbmAttachmentAccess.living(player).increaseRads(RADIATION);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean takeCell(Player player) {
        return player.hasInfiniteMaterials() || player.getInventory().clearOrCountMatchingItems(
            stack -> stack.is(HbmItems.CELL) && FluidContainerItem.getFluid(stack).is(Fluids.EMPTY), 1, player.inventoryMenu.getCraftSlots()) > 0;
    }
}
