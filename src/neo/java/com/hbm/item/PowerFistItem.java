package com.hbm.item;

import com.hbm.network.payload.BeamPayload;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.util.LegacyTooltipUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** A glove with ten functions, each of which is an item of its own. Using it while sneaking switches to the next one. */
public class PowerFistItem extends Item {
    private static final int BOLTS = 15;
    private static final int SKY_RANGE = 15;
    private static final int CRATER = 2;
    private static final int THROW_LENGTH = 25;
    private static final int THROW_LANES = 9;
    private static final double LASER_RANGE = 64.0D;
    private static final int LASER_COOLDOWN = 10;

    public enum Mode {
        DIG(4.0D, Map.of(Enchantments.LOOTING, 3, Enchantments.FORTUNE, 3)),
        SILK(4.0D, Map.of(Enchantments.SILK_TOUCH, 1)),
        EXT(7.0D, Map.of(Enchantments.FIRE_ASPECT, 3)),
        MINER(8.0D, Map.of()),
        HIT(16.0D, Map.of(Enchantments.LOOTING, 3, Enchantments.KNOCKBACK, 3)),
        BEAM(8.0D, Map.of()),
        SKY(5.0D, Map.of()),
        MEGA(12.0D, Map.of(Enchantments.KNOCKBACK, 5)),
        JOULE(12.0D, Map.of(Enchantments.KNOCKBACK, 3)),
        DECON(5.0D, Map.of());

        private final double damage;
        private final Map<ResourceKey<Enchantment>, Integer> enchantments;

        Mode(double damage, Map<ResourceKey<Enchantment>, Integer> enchantments) {
            this.damage = damage;
            this.enchantments = enchantments;
        }

        public double damage() {
            return damage;
        }
    }

    private final Mode mode;

    public PowerFistItem(Properties properties, Mode mode) {
        super(properties);
        this.mode = mode;
    }

    private PowerFistItem next() {
        Mode next = Mode.values()[(mode.ordinal() + 1) % Mode.values().length];
        return (PowerFistItem) BuiltInRegistries.ITEM.stream()
            .filter(item -> item instanceof PowerFistItem fist && fist.mode == next).findFirst().orElse(this);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide() && !stack.isEnchanted() && !mode.enchantments.isEmpty()) {
            enchant(stack, level);
        }
    }

    /** What it comes with replaces weaker enchantments of the same kind. */
    private void enchant(ItemStack stack, Level level) {
        var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        EnchantmentHelper.updateEnchantments(stack, enchantments ->
            mode.enchantments.forEach((key, strength) -> registry.get(key).ifPresent(enchantment -> enchantments.upgrade(enchantment, strength))));
    }

    private ItemStack switchMode(ItemStack stack, Level level) {
        PowerFistItem next = next();
        ItemStack result = stack.transmuteCopy(next);
        ItemEnchantments.Mutable kept = new ItemEnchantments.Mutable(result.getEnchantments());
        kept.removeIf(enchantment -> enchantment.unwrapKey().map(mode.enchantments::containsKey).orElse(false));
        EnchantmentHelper.setEnchantments(result, kept.toImmutable());
        next.enchant(result, level);
        return result;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSecondaryUseActive()) {
            if (level.isClientSide()) {
                return InteractionResultHolder.success(stack);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), HbmSoundEvents.ITEM_TECH_BOOP, SoundSource.PLAYERS, 2.0F, 1.0F);
            return InteractionResultHolder.consume(switchMode(stack, level));
        }
        if (mode != Mode.MINER && mode != Mode.BEAM && mode != Mode.SKY) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel server) {
            if (mode == Mode.SKY) {
                strike(server, player);
            } else {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), HbmSoundEvents.WEAPON_IMMOLATOR_IGNITE, SoundSource.PLAYERS, 1.0F, 1.0F);
                shoot(server, player, hand);
            }
            player.getCooldowns().addCooldown(this, LASER_COOLDOWN);
            wear(stack, player, hand);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (mode != Mode.EXT && mode != Mode.MEGA && mode != Mode.JOULE && mode != Mode.DECON) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level) {
            BlockPos pos = context.getClickedPos();
            boolean done = switch (mode) {
                case EXT -> {
                    ItemStack result = smelted(level, pos, player);
                    if (result != null && !player.getInventory().add(result)) {
                        player.drop(result, false);
                    }
                    yield result != null;
                }
                case MEGA -> flatten(level, player, pos);
                case JOULE -> throwRow(level, player, pos);
                default -> decontaminate(level, player, pos);
            };
            if (!done) {
                return InteractionResult.PASS;
            }
            wear(context.getItemInHand(), player, context.getHand());
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }

    private static void wear(ItemStack stack, Player player, InteractionHand hand) {
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
    }

    /** Takes the block away and returns what it smelts into, or null if it does not. */
    @Nullable
    private static ItemStack smelted(ServerLevel level, BlockPos pos, Player player) {
        BlockState state = level.getBlockState(pos);
        if (!canChange(level, player, pos, state)) {
            return null;
        }
        SingleRecipeInput input = new SingleRecipeInput(new ItemStack(state.getBlock()));
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level).map(recipe -> {
            level.removeBlock(pos, false);
            return recipe.value().assemble(input, level.registryAccess());
        }).orElse(null);
    }

    private static boolean canChange(ServerLevel level, Player player, BlockPos pos, BlockState state) {
        return !state.isAir() && state.getDestroySpeed(level, pos) >= 0.0F && level.mayInteract(player, pos) && player.mayUseItemAt(pos, net.minecraft.core.Direction.UP, player.getMainHandItem());
    }

    private void shoot(ServerLevel level, Player player, InteractionHand hand) {
        Vec3 from = player.getEyePosition();
        Vec3 to = from.add(player.getLookAngle().scale(LASER_RANGE));
        BlockHitResult wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 end = wall.getLocation();
        var target = ProjectileUtil.getEntityHitResult(level, player, from, end, new AABB(from, end).inflate(1.0D), entity -> entity.isPickable() && !entity.isSpectator());
        if (target != null) {
            end = target.getLocation();
            target.getEntity().igniteForSeconds(mode == Mode.BEAM ? 10.0F : 5.0F);
            target.getEntity().hurt(level.damageSources().playerAttack(player), mode == Mode.BEAM ? 15.0F : 5.0F);
        } else if (wall.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = wall.getBlockPos();
            if (mode == Mode.MINER) {
                ItemStack result = smelted(level, pos, player);
                if (result != null) {
                    Block.popResource(level, pos, result);
                }
            } else {
                BlockPos side = pos.relative(wall.getDirection());
                if (level.isEmptyBlock(side) && level.mayInteract(player, side) && BaseFireBlock.canBePlacedAt(level, side, player.getDirection())) {
                    level.setBlockAndUpdate(side, BaseFireBlock.getState(level, side));
                }
            }
        }
        Vec3 muzzle = from.add(player.getLookAngle().scale(0.5D)).subtract(0.0D, 0.2D, 0.0D);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new BeamPayload(
            player.getId(), hand == InteractionHand.OFF_HAND, List.of(List.of(muzzle, end)), mode == Mode.BEAM ? 0xFF0000 : 0x00FF40, 0.08F, 5));
    }

    private static void strike(ServerLevel level, Player player) {
        for (int i = 0; i < BOLTS; i++) {
            int x = player.getBlockX() - SKY_RANGE + level.random.nextInt(SKY_RANGE * 2 + 1);
            int z = player.getBlockZ() - SKY_RANGE + level.random.nextInt(SKY_RANGE * 2 + 1);
            EntityType.LIGHTNING_BOLT.spawn(level, new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z), net.minecraft.world.entity.MobSpawnType.TRIGGERED);
        }
    }

    private static boolean flatten(ServerLevel level, Player player, BlockPos center) {
        boolean any = false;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-CRATER, 0, -CRATER), center.offset(CRATER, 0, CRATER))) {
            any |= launch(level, player, pos.immutable(), 0.4D);
        }
        if (any) {
            level.playSound(null, center, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return any;
    }

    private static boolean throwRow(ServerLevel level, Player player, BlockPos center) {
        Vec3 look = player.getLookAngle();
        Set<BlockPos> seen = new HashSet<>();
        boolean any = false;
        for (int lane = 0; lane < THROW_LANES; lane++) {
            Vec3 direction = look.yRot(0.25F - lane / 16.0F);
            for (int step = 0; step <= THROW_LENGTH; step++) {
                BlockPos pos = BlockPos.containing(Vec3.atCenterOf(center).add(direction.scale(step)));
                if (seen.add(pos)) {
                    any |= launch(level, player, pos, 0.025D * step + 0.15D);
                }
            }
        }
        if (any) {
            level.playSound(null, center, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 0.8F);
        }
        return any;
    }

    private static boolean launch(ServerLevel level, Player player, BlockPos pos, double speed) {
        BlockState state = level.getBlockState(pos);
        if (!canChange(level, player, pos, state) || state.hasBlockEntity() || !state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty()) {
            return false;
        }
        FallingBlockEntity block = FallingBlockEntity.fall(level, pos, state);
        block.setDeltaMovement(0.0D, speed, 0.0D);
        block.hurtMarked = true;
        block.setHurtsEntities(2.0F, 40);
        return true;
    }

    /** Most of the time it takes several attempts. */
    private static boolean decontaminate(ServerLevel level, Player player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        HbmDataMaps.Decontamination clean = state.getBlockHolder().getData(HbmDataMaps.DECONTAMINATION);
        if (clean == null || !canChange(level, player, pos, state)) {
            return false;
        }
        if (level.random.nextFloat() < clean.chance()) {
            level.setBlockAndUpdate(pos, clean.into().value().withPropertiesOf(state));
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5F, 1.5F);
        }
        return true;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return mode == Mode.DIG || mode == Mode.SILK ? 25.0F : super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return mode == Mode.DIG || mode == Mode.SILK;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F) {
            stack.hurtAndBreak(1, miner, EquipmentSlot.MAINHAND);
        }
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        LegacyTooltipUtil.appendLegacyDescription(this, stack, tooltip);
        tooltip.add(Component.translatable("item.hbm.multitool.switch").withStyle(ChatFormatting.YELLOW));
    }
}
