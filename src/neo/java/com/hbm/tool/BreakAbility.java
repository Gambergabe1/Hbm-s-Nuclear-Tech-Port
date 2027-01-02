package com.hbm.tool;

import com.hbm.recipe.CrystallizingRecipe;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * Something that a tool does when it breaks a block.
 *
 * @param level how far it reaches or how strong it is; means nothing to the kinds that do not say so
 */
public record BreakAbility(Type type, float level) {
    public static final Codec<BreakAbility> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Type.CODEC.fieldOf("type").forGetter(BreakAbility::type),
        Codec.floatRange(0.0F, 100.0F).optionalFieldOf("level", 1.0F).forGetter(BreakAbility::level)
    ).apply(instance, BreakAbility::new));

    public enum Type implements StringRepresentable {
        /** Breaks everything in a cube around the block; the level is how far it reaches. */
        HAMMER("hammer", true),
        /** Breaks all connected blocks of the same kind; the level is how far it reaches. */
        VEIN_MINER("recursion", true),
        SILK_TOUCH("silktouch", false),
        /** The level is that of the enchantment. */
        FORTUNE("luck", true),
        SMELTER("smelter", false),
        SHREDDER("shredder", false),
        CENTRIFUGE("centrifuge", false),
        CRYSTALLIZER("crystallizer", false),
        /** Gets mercury out of redstone. */
        MERCURY("mercury", false),
        /** The level is the strength of the explosion. */
        EXPLOSION("explosion", true);

        public static final Codec<Type> CODEC = StringRepresentable.fromEnum(Type::values);

        private final String key;
        private final boolean leveled;

        Type(String key, boolean leveled) {
            this.key = "tool.ability." + key;
            this.leveled = leveled;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public Component displayName() {
        Component name = Component.translatable(type.key);
        return type.leveled ? Component.translatable("tool.hbm.ability.level", name, formatLevel(level)) : name;
    }

    static String formatLevel(float level) {
        return level == (int) level ? Integer.toString((int) level) : Float.toString(level);
    }

    /** What the block drops instead of what it would drop otherwise, or null if the ability has nothing to do with it. */
    @Nullable
    List<ItemStack> changeDrops(ServerLevel world, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, Entity breaker, ItemStack tool) {
        SingleRecipeInput block = new SingleRecipeInput(new ItemStack(state.getBlock()));
        return switch (type) {
            case HAMMER, VEIN_MINER, EXPLOSION -> null;
            case SILK_TOUCH -> dropsWith(world, pos, state, blockEntity, breaker, tool, Enchantments.SILK_TOUCH, 1);
            case FORTUNE -> dropsWith(world, pos, state, blockEntity, breaker, tool, Enchantments.FORTUNE, (int) level);
            case SMELTER -> world.getRecipeManager().getRecipeFor(RecipeType.SMELTING, block, world)
                .map(recipe -> List.of(recipe.value().assemble(block, world.registryAccess()))).orElse(null);
            case SHREDDER -> world.getRecipeManager().getRecipeFor(HbmRecipeSerializers.SHREDDER_TYPE.get(), block, world)
                .map(recipe -> recipe.value().assemble(block, world.registryAccess()))
                .filter(result -> !result.is(HbmItems.SCRAP.get())).map(List::of).orElse(null);
            case CENTRIFUGE -> world.getRecipeManager().getRecipeFor(HbmRecipeSerializers.CENTRIFUGING_TYPE.get(), block, world)
                .map(recipe -> recipe.value().results().stream().map(ItemStack::copy).toList()).orElse(null);
            case CRYSTALLIZER -> crystallize(world, block.item());
            case MERCURY -> {
                int mercury = state.is(Blocks.REDSTONE_ORE) || state.is(Blocks.DEEPSLATE_REDSTONE_ORE) ? 4 + world.random.nextInt(5)
                    : state.is(Blocks.REDSTONE_BLOCK) ? 8 + world.random.nextInt(7) : 0;
                yield mercury > 0 ? List.of(new ItemStack(HbmItems.NUGGET_MERCURY.get(), mercury)) : null;
            }
        };
    }

    /** The tool has no acid to choose, so the first recipe for the block is the one it uses. */
    @Nullable
    private static List<ItemStack> crystallize(ServerLevel world, ItemStack block) {
        for (var recipe : world.getRecipeManager().getAllRecipesFor(HbmRecipeSerializers.CRYSTALLIZING_TYPE.get())) {
            CrystallizingRecipe crystallizing = recipe.value();
            if (crystallizing.ingredient().test(block)) {
                return List.of(crystallizing.result().copy());
            }
        }
        return null;
    }

    private static List<ItemStack> dropsWith(
        ServerLevel world, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, Entity breaker, ItemStack tool,
        net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> enchantment, int level
    ) {
        var holder = world.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(enchantment);
        if (holder.isEmpty() || tool.getEnchantmentLevel(holder.get()) >= level) {
            return null;
        }
        ItemStack enchanted = tool.copy();
        enchanted.enchant(holder.get(), level);
        return Block.getDrops(state, world, pos, blockEntity, breaker, enchanted);
    }
}
