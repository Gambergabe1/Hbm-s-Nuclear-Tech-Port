package com.hbm.item;

import com.hbm.entity.effect.BlackHoleEntity;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.entity.projectile.FallingStructureEntity;
import com.hbm.gun.FallingStructure;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Something happens. Hardly anyone can tell what it will be. */
public class GlitchItem extends Item {
    private static final int OUTCOMES = 31;
    private static final int FIRE_RANGE = 5;

    public GlitchItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            stack.consume(1, player);
            happen(server, player, level.random.nextInt(OUTCOMES));
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private static void happen(ServerLevel level, Player player, int outcome) {
        RandomSource random = level.random;
        switch (outcome) {
            case 2 -> kill(player, HbmDamageTypes.RADIATION);
            case 3 -> kill(player, HbmDamageTypes.BOXCAR);
            case 4 -> kill(player, HbmDamageTypes.BLACK_HOLE);
            case 5 -> treasure(level, player, 1);
            case 6 -> treasure(level, player, 3);
            case 7 -> treasure(level, player, 10);
            case 8 -> give(player, HbmItems.AMMO_CONTAINER, 10);
            case 9 -> give(player, HbmItems.NUKE_ADVANCED_KIT, 1);
            case 10 -> give(player, HbmItems.NUKE_STARTER_KIT, 1);
            case 11 -> FallingStructureEntity.drop(level, FallingStructure.BOXCAR, player.position());
            case 12 -> {
                for (int i = 0; i < 10; i++) {
                    FallingStructureEntity.drop(level, FallingStructure.BOXCAR, player.position().add(random.nextGaussian() * 25.0D, 0.0D, random.nextGaussian() * 25.0D));
                }
            }
            case 13 -> {
                give(player, HbmItems.GUN_REVOLVER_PIP, 1);
                give(player, HbmItems.BOTTLE_RAD, 1);
                give(player, HbmItems.GEIGER_COUNTER, 1);
                player.displayClientMessage(Component.translatable("chat.glitch.13a"), false);
                player.displayClientMessage(Component.translatable("chat.glitch.13b"), false);
            }
            case 14 -> {
                player.getInventory().dropAll();
                for (BlockPos pos : BlockPos.withinManhattan(player.blockPosition(), FIRE_RANGE, FIRE_RANGE, FIRE_RANGE)) {
                    if (level.isEmptyBlock(pos) && BaseFireBlock.canBePlacedAt(level, pos, player.getDirection())) {
                        level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
                    }
                }
            }
            case 15 -> {
                for (int i = 0; i < 36; i++) {
                    player.getInventory().add(new ItemStack(Items.DIRT, 64));
                }
            }
            case 18 -> {
                give(player, HbmItems.GUN_LEVER_ACTION, 1);
                give(player, HbmItems.AMMO_20GAUGE, 12);
            }
            case 21 -> give(player, HbmItems.MISSILE_NUCLEAR, 1);
            case 24 -> effect(player, MobEffects.DAMAGE_RESISTANCE);
            case 25 -> effect(player, MobEffects.DAMAGE_BOOST);
            case 26 -> effect(player, MobEffects.MOVEMENT_SLOWDOWN);
            case 27 -> BlackHoleEntity.open(level, player.position().subtract(0.0D, 15.0D, 0.0D), 2.5F, BlackHoleEntity.Kind.SINGULARITY);
            case 28 -> {
                BulletEntity nuke = new BulletEntity(level, null, HbmItems.AMMO_MIRV.get(), Items.AIR, false);
                nuke.launch(player.position().add(0.0D, 100.0D, 0.0D), new Vec3(0.0D, -1.0D, 0.0D));
                level.addFreshEntity(nuke);
            }
            case 29 -> level.explode(null, player.getX(), player.getY(), player.getZ(), 3.0F, Level.ExplosionInteraction.NONE);
            case 30 -> give(player, HbmItems.PLATE_SATURNITE, 1);
            default -> {
            }
        }
        if (outcome != 13 && net.minecraft.locale.Language.getInstance().has("chat.glitch." + outcome)) {
            player.displayClientMessage(Component.translatable("chat.glitch." + outcome), false);
        }
    }

    private static void kill(Player player, ResourceKey<DamageType> type) {
        player.hurt(player.damageSources().source(type), 1000.0F);
    }

    private static void effect(Player player, net.minecraft.core.Holder<MobEffect> effect) {
        player.addEffect(new MobEffectInstance(effect, 60 * 20, 9));
    }

    private static void give(Player player, ItemLike item, int count) {
        net.neoforged.neoforge.items.ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(item, count));
    }

    /** What is in a block of meteorite treasure. */
    private static void treasure(ServerLevel level, Player player, int count) {
        for (int i = 0; i < count; i++) {
            Block.getDrops(HbmBlocks.BLOCK_METEOR_TREASURE.get().defaultBlockState(), level, player.blockPosition(), null)
                .forEach(stack -> net.neoforged.neoforge.items.ItemHandlerHelper.giveItemToPlayer(player, stack));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.glitch").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("desc.glitch." + PolaroidItem.PICTURE).withStyle(ChatFormatting.GRAY));
    }
}
