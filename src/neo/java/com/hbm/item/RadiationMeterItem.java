package com.hbm.item;

import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.radiation.RadiationReadout;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;


/** Clicks according to the radiation that its carrier gets and reads it out on use. */
public class RadiationMeterItem extends Item {
    private final boolean geigerCounter;

    /** @param geigerCounter false for a dosimeter, which cannot measure strong radiation */
    public RadiationMeterItem(Properties properties, boolean geigerCounter) {
        super(properties);
        this.geigerCounter = geigerCounter;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide() && level.getGameTime() % 5 == 0 && entity instanceof Player player) {
            float rads = HbmAttachmentAccess.living(player).getEnvironmentRads() * HbmEffectUtil.getRadiationMultiplier(player);
            SoundEvent sound = geigerCounter ? RadiationReadout.geigerSound(rads, level.random) : RadiationReadout.dosimeterSound(rads, level.random);
            if (sound != null) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
    }

    /** With a block of red copper, a Geiger counter makes a survey scanner. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (!geigerCounter || player == null || !context.getLevel().getBlockState(context.getClickedPos()).is(HbmBlocks.BLOCK_RED_COPPER.get())) {
            return InteractionResult.PASS;
        }
        if (!context.getLevel().isClientSide()) {
            player.setItemInHand(context.getHand(), new ItemStack(HbmItems.SURVEY_SCANNER.get()));
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), HbmSoundEvents.ITEM_TECH_BOOP, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (geigerCounter) {
                RadiationReadout.sendGeigerCounter(player);
            } else {
                RadiationReadout.sendDosimeter(player);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}
