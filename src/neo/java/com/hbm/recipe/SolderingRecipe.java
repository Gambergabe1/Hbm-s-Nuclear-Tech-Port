package com.hbm.recipe;

import com.hbm.registry.HbmRecipeSerializers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Soldering station recipe: up to three components, two parts for the board and one kind of solder, each in slots of
 * their own, and maybe a fluid. Loaded from {@code data/<namespace>/recipe/soldering/*.json}.
 *
 * @param duration ticks without upgrades
 * @param power energy per tick without upgrades
 */
public record SolderingRecipe(
    List<SizedIngredient> components,
    List<SizedIngredient> board,
    List<SizedIngredient> solder,
    Optional<SizedFluidIngredient> fluid,
    ItemStack result,
    int duration,
    int power
) implements Recipe<AssemblerRecipe.Input> {
    public static final int COMPONENT_SLOTS = 3;
    public static final int BOARD_SLOTS = 2;
    public static final int SOLDER_SLOTS = 1;
    public static final int SLOTS = COMPONENT_SLOTS + BOARD_SLOTS + SOLDER_SLOTS;
    public static final int DEFAULT_DURATION = 200;
    public static final int DEFAULT_POWER = 100;
    public static final int MAX_POWER = 1_000_000;

    /** The ingredients that belong into the same group of slots as this one. */
    public List<SizedIngredient> groupOf(int slot) {
        return slot < COMPONENT_SLOTS ? components : slot < COMPONENT_SLOTS + BOARD_SLOTS ? board : solder;
    }

    /** Returns how many items to take from each of the {@link #SLOTS} slots, or null if they do not fit the recipe. */
    public int @Nullable [] findConsumption(List<ItemStack> stacks) {
        int[] taken = new int[SLOTS];
        return matchGroup(components, stacks, taken, 0, COMPONENT_SLOTS)
            && matchGroup(board, stacks, taken, COMPONENT_SLOTS, COMPONENT_SLOTS + BOARD_SLOTS)
            && matchGroup(solder, stacks, taken, COMPONENT_SLOTS + BOARD_SLOTS, SLOTS) ? taken : null;
    }

    /** Every ingredient needs a stack of its own, and no stack may be left over. */
    private static boolean matchGroup(List<SizedIngredient> ingredients, List<ItemStack> stacks, int[] taken, int start, int end) {
        List<SizedIngredient> missing = new ArrayList<>(ingredients);
        for (int slot = start; slot < end; slot++) {
            ItemStack stack = stacks.get(slot);
            if (stack.isEmpty()) {
                continue;
            }
            int match = 0;
            while (match < missing.size() && !missing.get(match).test(stack)) {
                match++;
            }
            if (match == missing.size()) {
                return false;
            }
            taken[slot] = missing.remove(match).count();
        }
        return missing.isEmpty();
    }

    /** Looks at the items only; the station checks its tank. */
    @Override
    public boolean matches(AssemblerRecipe.Input input, Level level) {
        return findConsumption(input.stacks()) != null;
    }

    @Override
    public ItemStack assemble(AssemblerRecipe.Input input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    /** Keeps the recipe out of the vanilla recipe book, which has no category for it. */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return HbmRecipeSerializers.SOLDERING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return HbmRecipeSerializers.SOLDERING_TYPE.get();
    }

    public static final class Serializer implements RecipeSerializer<SolderingRecipe> {
        private static final MapCodec<SolderingRecipe> CODEC = RecordCodecBuilder.<SolderingRecipe>mapCodec(instance -> instance.group(
            SizedIngredient.FLAT_CODEC.listOf(0, COMPONENT_SLOTS).optionalFieldOf("components", List.of()).forGetter(SolderingRecipe::components),
            SizedIngredient.FLAT_CODEC.listOf(0, BOARD_SLOTS).optionalFieldOf("board", List.of()).forGetter(SolderingRecipe::board),
            SizedIngredient.FLAT_CODEC.listOf(0, SOLDER_SLOTS).optionalFieldOf("solder", List.of()).forGetter(SolderingRecipe::solder),
            SizedFluidIngredient.FLAT_CODEC.optionalFieldOf("fluid").forGetter(SolderingRecipe::fluid),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(SolderingRecipe::result),
            Codec.intRange(1, Short.MAX_VALUE).optionalFieldOf("duration", DEFAULT_DURATION).forGetter(SolderingRecipe::duration),
            Codec.intRange(1, MAX_POWER).optionalFieldOf("power", DEFAULT_POWER).forGetter(SolderingRecipe::power)
        ).apply(instance, SolderingRecipe::new)).validate(recipe -> recipe.components.isEmpty() && recipe.board.isEmpty() && recipe.solder.isEmpty()
            ? DataResult.error(() -> "A soldering recipe needs an ingredient")
            : DataResult.success(recipe));

        private static final StreamCodec<RegistryFriendlyByteBuf, List<SizedIngredient>> INGREDIENTS = SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(COMPONENT_SLOTS));
        private static final StreamCodec<RegistryFriendlyByteBuf, SolderingRecipe> STREAM_CODEC = StreamCodec.of(
            (buffer, recipe) -> {
                INGREDIENTS.encode(buffer, recipe.components);
                INGREDIENTS.encode(buffer, recipe.board);
                INGREDIENTS.encode(buffer, recipe.solder);
                ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).encode(buffer, recipe.fluid);
                ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
                buffer.writeVarInt(recipe.duration);
                buffer.writeVarInt(recipe.power);
            },
            buffer -> new SolderingRecipe(
                INGREDIENTS.decode(buffer),
                INGREDIENTS.decode(buffer),
                INGREDIENTS.decode(buffer),
                ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).decode(buffer),
                ItemStack.STREAM_CODEC.decode(buffer),
                buffer.readVarInt(),
                buffer.readVarInt()
            )
        );

        @Override
        public MapCodec<SolderingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SolderingRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
