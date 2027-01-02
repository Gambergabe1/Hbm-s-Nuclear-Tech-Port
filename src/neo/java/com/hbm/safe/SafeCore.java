package com.hbm.safe;

import com.hbm.entity.effect.BlackHoleEntity;
import com.hbm.registry.HbmDataMaps;
import com.hbm.util.ShortNumber;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * An item that the S.A.F.E. reactor keeps in its middle.
 *
 * @param power             in HE per tick
 * @param antimatter        what it takes, in mB per tick
 * @param antischrabidium   the same
 * @param coolant           how much coolant heats up, in mB per tick
 * @param coolantRecovery   how much of it cools down again while the reactor pauses, in mB per tick
 * @param kind              how it looks
 * @param size              how large it looks
 * @param pull              how strongly it attracts everything close by
 * @param growsInto         what it becomes some time, while the reactor runs
 */
public record SafeCore(
    long power, int antimatter, int antischrabidium, int coolant, int coolantRecovery,
    BlackHoleEntity.Kind kind, float size, float pull, Optional<Holder<Item>> growsInto
) {
    public static final Codec<SafeCore> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.LONG.validate(SafeCore::positive).fieldOf("power").forGetter(SafeCore::power),
        ExtraCodecs.POSITIVE_INT.fieldOf("antimatter").forGetter(SafeCore::antimatter),
        ExtraCodecs.POSITIVE_INT.fieldOf("antischrabidium").forGetter(SafeCore::antischrabidium),
        ExtraCodecs.POSITIVE_INT.fieldOf("coolant").forGetter(SafeCore::coolant),
        ExtraCodecs.POSITIVE_INT.fieldOf("coolant_recovery").forGetter(SafeCore::coolantRecovery),
        BlackHoleEntity.Kind.CODEC.optionalFieldOf("kind", BlackHoleEntity.Kind.SINGULARITY).forGetter(SafeCore::kind),
        ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("size", 0.5F).forGetter(SafeCore::size),
        ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("pull", 1.0F).forGetter(SafeCore::pull),
        BuiltInRegistries.ITEM.holderByNameCodec().optionalFieldOf("grows_into").forGetter(SafeCore::growsInto)
    ).apply(instance, SafeCore::new));

    private static final String KEY = "desc.hbm.safe.";
    private static final int TICKS_PER_SECOND = 20;
    private static final float BUCKETS_PER_SECOND = TICKS_PER_SECOND / 1_000.0F;

    private static DataResult<Long> positive(long value) {
        return value > 0L ? DataResult.success(value) : DataResult.error(() -> "Value must be positive: " + value);
    }

    /** Null if the item is not a core. */
    @Nullable
    public static SafeCore of(ItemStack stack) {
        return stack.getItemHolder().getData(HbmDataMaps.SAFE_CORES);
    }

    public static void addTooltip(ItemTooltipEvent event) {
        SafeCore core = of(event.getItemStack());
        if (core == null) {
            return;
        }
        List<Component> tooltip = event.getToolTip();
        tooltip.add(Component.translatable(KEY + "core").withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable(KEY + "power", ShortNumber.format((double) core.power * TICKS_PER_SECOND)).withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable(KEY + "antimatter", number(core.antimatter * BUCKETS_PER_SECOND)).withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.translatable(KEY + "antischrabidium", number(core.antischrabidium * BUCKETS_PER_SECOND)).withStyle(ChatFormatting.RED));
        float coolant = (float) SafeReactor.COOLANT_CAPACITY / TICKS_PER_SECOND;
        tooltip.add(Component.translatable(KEY + "times", number(coolant / core.coolant), number(coolant / core.coolantRecovery)).withStyle(ChatFormatting.AQUA));
    }

    private static String number(float value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
