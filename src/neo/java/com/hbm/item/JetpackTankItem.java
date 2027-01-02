package com.hbm.item;

import com.hbm.armor.ArmorModSlot;
import com.hbm.armor.HbmArmorUtil;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Empties itself into the jetpack on the back. */
public class JetpackTankItem extends LoreItem {
    private static final int CONTENT = 1_000;

    public JetpackTankItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean installed = !(chest.getItem() instanceof JetpackItem);
        ItemStack worn = installed ? HbmArmorUtil.getInstalledArmorMod(chest, ArmorModSlot.CHEST_ONLY) : chest;
        if (!(worn.getItem() instanceof JetpackItem jetpack)
            || jetpack.createFluidHandler(worn).fill(new FluidStack(HbmFluids.KEROSENE.source().get(), CONTENT), IFluidHandler.FluidAction.SIMULATE) == 0) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide()) {
            jetpack.createFluidHandler(worn).fill(new FluidStack(HbmFluids.KEROSENE.source().get(), CONTENT), IFluidHandler.FluidAction.EXECUTE);
            if (installed) {
                HbmArmorUtil.setInstalledArmorMod(chest, ArmorModSlot.CHEST_ONLY, worn);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), HbmSoundEvents.ITEM_JETPACK_TANK, SoundSource.PLAYERS, 1.0F, 1.0F);
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
