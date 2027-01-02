package com.hbm.item;

import com.hbm.registry.HbmDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Random;

/** Points to the one place in the world that is rich in coltan. */
public class ColtassItem extends Item {
    private static final int SPREAD = 1500;
    private static final int SEED_OFFSET = 5;

    public ColtassItem(Properties properties) {
        super(properties);
    }

    /** Where the coltan is in a world with this seed. */
    public static BlockPos deposit(long seed) {
        Random random = new Random(seed + SEED_OFFSET);
        int x = (int) (random.nextGaussian() * SPREAD);
        return new BlockPos(x, 0, (int) (random.nextGaussian() * SPREAD));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (!stack.has(HbmDataComponents.COMPASS_TARGET)) {
            stack.set(HbmDataComponents.COMPASS_TARGET, GlobalPos.of(Level.OVERWORLD, deposit(server.getSeed())));
        }
        if (entity instanceof Player player && (selected || player.getOffhandItem() == stack) && level.dimension() == Level.OVERWORLD && level.getGameTime() % 5 == 0) {
            BlockPos target = stack.get(HbmDataComponents.COMPASS_TARGET).pos();
            player.displayClientMessage(Component.literal((int) Mth.length(player.getX() - target.getX(), player.getZ() - target.getZ()) + "m"), true);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }
}
