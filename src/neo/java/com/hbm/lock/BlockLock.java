package com.hbm.lock;

import java.util.Optional;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.item.KeyItem;
import com.hbm.item.ToolingItem;
import com.hbm.api.block.Toolable;
import com.hbm.registry.HbmAttachmentTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;

/**
 * A padlock that hangs on a block. Only the server knows about it.
 *
 * @param pins       which key opens it
 * @param pickChance how likely a bobby pin opens it
 */
public record BlockLock(int pins, float pickChance) {
    public static final BlockLock NONE = new BlockLock(0, 0.0F);
    public static final Codec<BlockLock> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.INT.fieldOf("pins").forGetter(BlockLock::pins),
        Codec.FLOAT.optionalFieldOf("pick_chance", 0.1F).forGetter(BlockLock::pickChance)
    ).apply(instance, BlockLock::new));
    private static final TagKey<Block> LOCKABLE = HbmTags.modBlock("lockable");
    private static final TagKey<Item> BURGLAR_CLOTHES = HbmTags.modItem("burglar_clothes");
    private static final float BURGLAR_LUCK = 100.0F;

    /** Large machines have one lock for all of their blocks. */
    @Nullable
    private static BlockEntity holder(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof AbstractMultiblockMachineBlock machine ? machine.machineAt(level, state, pos) : level.getBlockEntity(pos);
    }

    public static Optional<BlockLock> of(Level level, BlockPos pos) {
        BlockEntity blockEntity = holder(level, pos);
        return blockEntity == null ? Optional.empty() : blockEntity.getExistingData(HbmAttachmentTypes.LOCK);
    }

    /** @return false if nothing can hang there, or something does already */
    public static boolean attach(Level level, BlockPos pos, BlockLock lock) {
        BlockEntity blockEntity = holder(level, pos);
        if (blockEntity == null || !level.getBlockState(pos).is(LOCKABLE) || blockEntity.hasData(HbmAttachmentTypes.LOCK)) {
            return false;
        }
        blockEntity.setData(HbmAttachmentTypes.LOCK, lock);
        return true;
    }

    public static void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.isSecondaryUseActive() && !event.getItemStack().isEmpty()) {
            return;
        }
        BlockLock lock = of(player.level(), event.getPos()).orElse(null);
        if (lock == null) {
            return;
        }
        boolean mainHand = event.getHand() == InteractionHand.MAIN_HAND;
        if (!lock.opensWith(player.getMainHandItem())) {
            if (!mainHand || !lock.isPickedBy(player)) {
                event.setUseBlock(TriState.FALSE);
            }
        } else if (mainHand) {
            play(player, HbmSoundEvents.BLOCK_LOCK_OPEN, 1.0F);
        }
    }

    private boolean opensWith(ItemStack stack) {
        return stack.is(HbmItems.KEY_RED) || stack.getItem() instanceof KeyItem && KeyItem.getPins(stack) == pins;
    }

    private boolean isPickedBy(Player player) {
        ItemStack pin = player.getMainHandItem();
        ItemStack screwdriver = player.getOffhandItem();
        if (!pin.is(HbmItems.PIN)) {
            pin = player.getOffhandItem();
            screwdriver = player.getMainHandItem();
        }
        if (!pin.is(HbmItems.PIN) || !(screwdriver.getItem() instanceof ToolingItem tooling) || tooling.tool() != Toolable.Tool.SCREWDRIVER) {
            return false;
        }
        pin.consume(1, player);
        float chance = player.getItemBySlot(EquipmentSlot.CHEST).is(BURGLAR_CLOTHES) ? pickChance * BURGLAR_LUCK : pickChance;
        boolean picked = player.getRandom().nextFloat() < chance;
        play(player, picked ? HbmSoundEvents.ITEM_PIN_UNLOCK : HbmSoundEvents.ITEM_PIN_BREAK, picked ? 1.0F : 0.8F + player.getRandom().nextFloat() * 0.2F);
        return picked;
    }

    private static void play(Player player, SoundEvent sound, float pitch) {
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.BLOCKS, 1.0F, pitch);
    }
}
