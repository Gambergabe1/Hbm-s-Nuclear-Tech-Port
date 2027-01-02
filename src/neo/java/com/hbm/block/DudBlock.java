package com.hbm.block;

import java.util.List;

import com.hbm.HbmNuclearTech;
import com.hbm.api.block.Toolable;
import com.hbm.blockentity.DudBlockEntity;
import com.hbm.bomb.Detonatable;
import com.hbm.entity.effect.BalefireExplosionEntity;
import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.item.ToolingItem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A bomb that did not go off, yet. Jumping on it or mining it might change that. Taking it apart with a defuser gives the
 * loot table {@code duds/<name>}.
 */
public final class DudBlock extends BaseEntityBlock implements Toolable, Detonatable {
    public static final MapCodec<DudBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Type.CODEC.fieldOf("dud").forGetter(DudBlock::type),
        propertiesCodec()
    ).apply(instance, DudBlock::new));
    private static final int FALL_CHANCE = 10;
    private static final int MINING_CHANCE = 5;

    private final Type type;

    public enum Type implements StringRepresentable {
        BALEFIRE("balefire", 43, 0, ChatFormatting.GREEN, "trait.balefirebomb"),
        CONVENTIONAL("conventional", 40, 0, ChatFormatting.RED, "trait.extremebomb"),
        NUKE("nuke", 35, 70, ChatFormatting.GREEN, "trait.nuclearbomb"),
        SALTED("salted", 25, 75, ChatFormatting.GREEN, "trait.nuclearbomb");

        static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        private final String name;
        private final int radius;
        private final int falloutRadius;
        private final ChatFormatting color;
        private final String trait;

        Type(String name, int radius, int falloutRadius, ChatFormatting color, String trait) {
            this.name = name;
            this.radius = radius;
            this.falloutRadius = falloutRadius;
            this.color = color;
            this.trait = trait;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public DudBlock(Type type, Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    protected MapCodec<DudBlock> codec() {
        return CODEC;
    }

    public Type type() {
        return type;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DudBlockEntity(pos, state);
    }

    @Override
    public boolean detonate(ServerLevel level, BlockPos pos) {
        level.removeBlock(pos, false);
        Vec3 center = Vec3.atCenterOf(pos);
        if (type == Type.BALEFIRE) {
            BalefireExplosionEntity.detonate(level, center, type.radius);
        } else {
            NuclearExplosionEntity.detonate(level, center, type.radius, type.falloutRadius);
        }
        return true;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (fallDistance > 1.0F && level instanceof ServerLevel serverLevel && level.random.nextInt(FALL_CHANCE) == 0) {
            detonate(serverLevel, pos);
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, net.minecraft.world.level.material.FluidState fluid) {
        if (level instanceof ServerLevel serverLevel && !player.isCreative() && !isGentle(level, player.getMainHandItem()) && level.random.nextInt(MINING_CHANCE) == 0) {
            detonate(serverLevel, pos);
            return true;
        }
        return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
    }

    private static boolean isGentle(Level level, ItemStack tool) {
        return tool.getEnchantmentLevel(level.holderOrThrow(Enchantments.SILK_TOUCH)) > 0;
    }

    @Override
    public boolean onTool(Level level, BlockState state, BlockPos pos, Direction side, @Nullable Player player, Tool tool) {
        if (tool != Tool.DEFUSER) {
            return false;
        }
        if (level instanceof ServerLevel serverLevel) {
            ItemStack defuser = player == null ? ItemStack.EMPTY
                : player.getMainHandItem().getItem() instanceof ToolingItem ? player.getMainHandItem() : player.getOffhandItem();
            if (!isGentle(level, defuser) && level.random.nextFloat() < ToolingItem.defusingRisk(defuser)) {
                detonate(serverLevel, pos);
                return true;
            }
            level.destroyBlock(pos, false);
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(this);
            ResourceKey<LootTable> parts =
                ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "duds/" + id.getPath()));
            LootParams params = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .create(LootContextParamSets.CHEST);
            serverLevel.getServer().reloadableRegistries().getLootTable(parts).getRandomItems(params, part -> popResource(level, pos, part));
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("[").append(Component.translatable(type.trait)).append("]").withStyle(type.color));
        tooltip.add(Component.literal(" ").append(Component.translatable("desc.radius", type.radius)).withStyle(ChatFormatting.YELLOW));
        if (type.falloutRadius > 0) {
            tooltip.add(Component.translatable("trait.fallout").withStyle(ChatFormatting.DARK_GREEN));
            tooltip.add(Component.literal(" ").append(Component.translatable("desc.radius", type.falloutRadius)).withStyle(ChatFormatting.GREEN));
        }
    }
}
