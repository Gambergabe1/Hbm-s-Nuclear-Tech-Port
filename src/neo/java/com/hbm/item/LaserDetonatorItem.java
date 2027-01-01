package com.hbm.item;

import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Sets off the bomb that its holder looks at. */
public class LaserDetonatorItem extends Item {
    private static final int RANGE = 500;
    private static final int STEP = 8;

    public LaserDetonatorItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.detonator_laser.desc").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            if (DetonatorItem.detonate(serverLevel, target(serverLevel, player))) {
                DetonatorItem.tell(player, Component.literal("[").append(Component.translatable("chat.detonated")).append("]").withStyle(ChatFormatting.DARK_GREEN));
            } else {
                DetonatorItem.tell(player, Component.translatable("chat.posbadrror").withStyle(ChatFormatting.RED));
            }
            DetonatorItem.play(player, HbmSoundEvents.ITEM_TECH_BLEEP);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    private static BlockPos target(ServerLevel level, Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle();
        // The laser must not load chunks
        int range = 0;
        while (range < RANGE && level.isLoaded(BlockPos.containing(start.add(direction.scale(range + STEP))))) {
            range += STEP;
        }
        return level.clip(new ClipContext(start, start.add(direction.scale(range)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player)).getBlockPos();
    }
}
