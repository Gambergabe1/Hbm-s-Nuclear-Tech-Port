package com.hbm.tool;

import com.hbm.item.EnergyItem;
import com.hbm.item.PoweredTool;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmTags;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * What a tool can do besides digging and hitting; {@code data/hbm/data_maps/item/tool_abilities.json}. Works for any item.
 *
 * @param onBreak   one of these at a time is active; whoever holds the tool picks it
 * @param onHit     all of these are active
 * @param depthRock whether it breaks rock that nothing else gets through
 */
public record ToolAbilities(List<BreakAbility> onBreak, List<HitAbility> onHit, boolean depthRock) {
    public static final ToolAbilities NONE = new ToolAbilities(List.of(), List.of(), false);
    public static final Codec<ToolAbilities> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        BreakAbility.CODEC.listOf().optionalFieldOf("break", List.of()).forGetter(ToolAbilities::onBreak),
        HitAbility.CODEC.listOf().optionalFieldOf("hit", List.of()).forGetter(ToolAbilities::onHit),
        Codec.BOOL.optionalFieldOf("depth_rock", false).forGetter(ToolAbilities::depthRock)
    ).apply(instance, ToolAbilities::new));

    /** Blocks that are more than this many times as hard to break as the one that was dug stay where they are. */
    private static final float MAX_HARDNESS_RATIO = 10.0F;
    /** How long it takes to get through depth rock, in ticks. */
    private static final float DEPTH_ROCK_TICKS = 100.0F;

    /** Whoever is breaking more than one block at the moment; those blocks do not take others with them. */
    private static final Set<Player> BUSY = new HashSet<>();

    public static ToolAbilities of(ItemStack tool) {
        ToolAbilities abilities = tool.isEmpty() ? null : tool.getItemHolder().getData(HbmDataMaps.TOOL_ABILITIES);
        return abilities == null ? NONE : abilities;
    }

    private static boolean works(ItemStack tool) {
        return !(tool.getItem() instanceof PoweredTool powered) || powered.hasPower(tool);
    }

    /** The ability that the tool is set to, or null if it digs like any other. */
    @Nullable
    private BreakAbility active(ItemStack tool) {
        int mode = tool.getOrDefault(HbmDataComponents.TOOL_MODE, 0);
        return mode > 0 && mode <= onBreak.size() && works(tool) ? onBreak.get(mode - 1) : null;
    }

    public static void onUse(PlayerInteractEvent.RightClickItem event) {
        ItemStack tool = event.getItemStack();
        ToolAbilities abilities = of(tool);
        if (abilities.onBreak.isEmpty() || !works(tool)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        Player player = event.getEntity();
        if (event.getLevel().isClientSide()) {
            return;
        }
        int mode = player.isShiftKeyDown() ? 0 : (tool.getOrDefault(HbmDataComponents.TOOL_MODE, 0) + 1) % (abilities.onBreak.size() + 1);
        tool.set(HbmDataComponents.TOOL_MODE, mode);
        tool.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, mode > 0 ? true : null);
        BreakAbility active = abilities.active(tool);
        MutableComponent message = active == null
            ? Component.literal("[").append(Component.translatable("chat.abildisabled")).append("]").withStyle(ChatFormatting.GOLD)
            : Component.literal("[").append(Component.translatable("chat.abilenabled")).append(" ").append(active.displayName()).append("]").withStyle(ChatFormatting.YELLOW);
        player.displayClientMessage(message, true);
        event.getLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.25F, active == null ? 0.75F : 1.25F);
    }

    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        BlockState state = event.getState();
        if (!state.is(HbmTags.DEPTH_ROCK)) {
            return;
        }
        ItemStack tool = event.getEntity().getMainHandItem();
        if (!of(tool).depthRock || !works(tool) || event.getPosition().isEmpty()) {
            event.setCanceled(true);
            return;
        }
        float hardness = state.getDestroySpeed(event.getEntity().level(), event.getPosition().get());
        float divisor = event.getEntity().hasCorrectToolForDrops(state) ? 30.0F : 100.0F;
        event.setNewSpeed(hardness * divisor / DEPTH_ROCK_TICKS);
    }

    public static void onBlockBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || BUSY.contains(player) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        BreakAbility active = of(tool).active(tool);
        BlockState state = event.getState();
        BlockPos pos = event.getPos();
        if (active == null || !digs(player, tool, state)) {
            return;
        }
        BUSY.add(player);
        try {
            switch (active.type()) {
                case HAMMER -> hammer(player, level, pos, state, (int) active.level());
                case VEIN_MINER -> mineVein(player, level, pos, state, active.level());
                case EXPLOSION -> level.explode(player, null, new NoDamage(), pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    active.level(), false, Level.ExplosionInteraction.BLOCK);
                default -> {
                }
            }
        } finally {
            BUSY.remove(player);
        }
    }

    /** Whether the tool is made for the block. */
    private static boolean digs(Player player, ItemStack tool, BlockState state) {
        return player.hasCorrectToolForDrops(state) && tool.getDestroySpeed(state) > 1.0F;
    }

    private static void hammer(ServerPlayer player, ServerLevel level, BlockPos center, BlockState state, int range) {
        float progress = state.getDestroyProgress(player, level, center);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-range, -range, -range), center.offset(range, range, range))) {
            if (!pos.equals(center) && !breakAlong(player, level, pos.immutable(), progress)) {
                return;
            }
        }
    }

    private static void mineVein(ServerPlayer player, ServerLevel level, BlockPos start, BlockState state, float range) {
        if (state.is(HbmTags.VEIN_MINER_IMMUNE)) {
            return;
        }
        float progress = state.getDestroyProgress(player, level, start);
        Set<BlockPos> seen = new HashSet<>(Set.of(start));
        Queue<BlockPos> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty()) {
            BlockPos pos = queue.remove();
            if (!pos.equals(start) && !breakAlong(player, level, pos, progress)) {
                return;
            }
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (next.distSqr(start) <= range * range && belongsTogether(state, level.getBlockState(next)) && seen.add(next)) {
                    queue.add(next);
                }
            }
        }
    }

    private static boolean belongsTogether(BlockState state, BlockState other) {
        return other == state || state.getBlock() instanceof RedStoneOreBlock && other.is(state.getBlock());
    }

    /** @return whether the tool can go on */
    private static boolean breakAlong(ServerPlayer player, ServerLevel level, BlockPos pos, float progressOfFirst) {
        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty() || !works(tool)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (!state.isAir() && digs(player, tool, state) && (player.isCreative() || progressOfFirst <= state.getDestroyProgress(player, level, pos) * MAX_HARDNESS_RATIO)) {
            player.gameMode.destroyBlock(pos);
        }
        return true;
    }

    public static void onDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof Player player)) {
            return;
        }
        ItemStack tool = event.getTool();
        BreakAbility active = of(tool).active(tool);
        if (active == null || tool.getDestroySpeed(event.getState()) <= 1.0F || !player.hasCorrectToolForDrops(event.getState())) {
            return;
        }
        ServerLevel level = event.getLevel();
        BlockPos pos = event.getPos();
        List<ItemStack> drops = active.changeDrops(level, pos, event.getState(), event.getBlockEntity(), player, tool);
        if (drops == null) {
            return;
        }
        event.getDrops().clear();
        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                ItemEntity item = new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, drop);
                item.setDefaultPickUpDelay();
                event.getDrops().add(item);
            }
        }
        if (active.type() == BreakAbility.Type.SILK_TOUCH) {
            event.setDroppedExperience(0);
        }
    }

    public static void onDamage(LivingDamageEvent.Post event) {
        if (!(event.getSource().getDirectEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level)
            || event.getSource().getWeaponItem() != player.getMainHandItem() || event.getEntity() == player) {
            return;
        }
        ItemStack weapon = player.getMainHandItem();
        ToolAbilities abilities = of(weapon);
        if (!abilities.onHit.isEmpty() && works(weapon)) {
            abilities.onHit.forEach(ability -> ability.onHit(level, player, event.getEntity()));
        }
    }

    public static void addTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        ToolAbilities abilities = of(stack);
        List<Component> tooltip = event.getToolTip();
        if (!abilities.onBreak.isEmpty()) {
            BreakAbility active = abilities.active(stack);
            tooltip.add(Component.translatable("tool.ability.list").withStyle(ChatFormatting.GRAY));
            for (BreakAbility ability : abilities.onBreak) {
                tooltip.add(ability == active
                    ? Component.literal(" >").append(ability.displayName()).withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD)
                    : Component.literal("  ").append(ability.displayName()).withStyle(ChatFormatting.GOLD));
            }
            tooltip.add(Component.translatable("tool.ability.rightclick").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tool.ability.shiftclick").withStyle(ChatFormatting.GRAY));
        }
        if (!abilities.onHit.isEmpty()) {
            tooltip.add(Component.translatable("tool.ability.weaponlist").withStyle(ChatFormatting.GRAY));
            abilities.onHit.forEach(ability -> tooltip.add(Component.literal("  ").append(ability.displayName()).withStyle(ChatFormatting.RED)));
        }
        if (abilities.depthRock) {
            tooltip.add(Component.literal("[").append(Component.translatable("trait.unmineable")).append("] ").withStyle(ChatFormatting.DARK_PURPLE)
                .append(Component.translatable("tool.ability.canmine").withStyle(ChatFormatting.LIGHT_PURPLE)));
        } else if (Block.byItem(stack.getItem()).defaultBlockState().is(HbmTags.DEPTH_ROCK)) {
            tooltip.add(Component.literal("[").append(Component.translatable("trait.unmineable")).append("]").withStyle(ChatFormatting.LIGHT_PURPLE));
            tooltip.add(Component.translatable("trait.destroybyexplosion").withStyle(ChatFormatting.YELLOW));
        }
        if (stack.getItem() instanceof EnergyItem item && !(stack.getItem() instanceof com.hbm.item.BatteryItem)) {
            tooltip.add(Math.min(1, tooltip.size()), item.chargeTooltip(stack));
        }
    }

    /** An explosion that only breaks blocks. */
    private static final class NoDamage extends net.minecraft.world.level.ExplosionDamageCalculator {
        @Override
        public boolean shouldDamageEntity(net.minecraft.world.level.Explosion explosion, net.minecraft.world.entity.Entity entity) {
            return false;
        }

        @Override
        public float getKnockbackMultiplier(net.minecraft.world.entity.Entity entity) {
            return 0.0F;
        }
    }
}
