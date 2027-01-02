package com.hbm.gas;

import com.hbm.radiation.ChunkRadiation;
import com.hbm.registry.HbmDataMaps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.level.BlockEvent;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Optional;

/**
 * Gas that is trapped in a block.
 *
 * @param gas what comes out, which only goes where there is air
 * @param seeping how likely some of it comes out at a random tick; only for blocks that have those
 * @param disturbed whether it fills all sides when something next to the block changes; only for {@link com.hbm.block.gas.OutgassingBlock}s
 * @param walking how likely some of it comes out per tick that someone walks on the block; only for the same
 * @param mining where it goes when a player breaks the block
 * @param radiation how contaminated a random tick makes the chunk
 */
public record Outgassing(Holder<Block> gas, float seeping, boolean disturbed, float walking, Optional<Mining> mining, Optional<Radiation> radiation) {
    private static final Codec<Float> CHANCE = Codec.floatRange(0.0F, 1.0F);
    public static final Codec<Outgassing> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        BuiltInRegistries.BLOCK.holderByNameCodec().fieldOf("gas").forGetter(Outgassing::gas),
        CHANCE.optionalFieldOf("seeping", 0.0F).forGetter(Outgassing::seeping),
        Codec.BOOL.optionalFieldOf("disturbed", false).forGetter(Outgassing::disturbed),
        CHANCE.optionalFieldOf("walking", 0.0F).forGetter(Outgassing::walking),
        Mining.CODEC.optionalFieldOf("mining").forGetter(Outgassing::mining),
        Radiation.CODEC.optionalFieldOf("radiation").forGetter(Outgassing::radiation)
    ).apply(instance, Outgassing::new));
    private static final int BURST_REACH = 2;

    public enum Where implements StringRepresentable {
        /** Takes the place of the block; not for players in creative mode. */
        INSIDE,
        /** On each side. */
        AROUND,
        /** Everywhere up to two blocks away. */
        BURST;

        private static final Codec<Where> CODEC = StringRepresentable.fromEnum(Where::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** @param chance how likely each place that the gas can go to gets some */
    public record Mining(Where where, float chance) {
        private static final Codec<Mining> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Where.CODEC.optionalFieldOf("where", Where.INSIDE).forGetter(Mining::where),
            CHANCE.optionalFieldOf("chance", 1.0F).forGetter(Mining::chance)
        ).apply(instance, Mining::new));
    }

    public record Radiation(float amount, float limit) {
        private static final Codec<Radiation> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_FLOAT.fieldOf("amount").forGetter(Radiation::amount),
            ExtraCodecs.POSITIVE_FLOAT.fieldOf("limit").forGetter(Radiation::limit)
        ).apply(instance, Radiation::new));
    }

    @Nullable
    public static Outgassing of(BlockState state) {
        return state.getBlockHolder().getData(HbmDataMaps.OUTGASSING);
    }

    /** Puts a block into the air, and nowhere else. */
    public static boolean fill(ServerLevel level, BlockPos pos, BlockState gas) {
        return level.isLoaded(pos) && level.getBlockState(pos).isAir() && level.setBlockAndUpdate(pos, gas);
    }

    /** What a random tick does. */
    public static void seep(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Outgassing outgassing = of(state);
        if (outgassing == null) {
            return;
        }
        outgassing.radiation.ifPresent(radiation -> ChunkRadiation.increase(level, pos, radiation.amount, radiation.limit));
        if (random.nextFloat() < outgassing.seeping) {
            fill(level, pos.relative(Direction.getRandom(random)), outgassing.state());
        }
    }

    public BlockState state() {
        return gas.value().defaultBlockState();
    }

    /** Lets gas out of a block that is gone. */
    public void release(ServerLevel level, BlockPos pos) {
        mining.ifPresent(mined -> {
            switch (mined.where) {
                case INSIDE -> release(level, pos, mined.chance);
                case AROUND -> {
                    for (Direction side : Direction.values()) {
                        release(level, pos.relative(side), mined.chance);
                    }
                }
                case BURST -> BlockPos.withinManhattanStream(pos, BURST_REACH, BURST_REACH, BURST_REACH).forEach(target -> release(level, target.immutable(), mined.chance));
            }
        });
    }

    private void release(ServerLevel level, BlockPos pos, float chance) {
        if (level.random.nextFloat() < chance) {
            fill(level, pos, state());
        }
    }

    public static void onBreak(BlockEvent.BreakEvent event) {
        Outgassing outgassing = of(event.getState());
        if (outgassing == null || outgassing.mining.isEmpty() || !(event.getLevel() instanceof ServerLevel level)
            || event.getPlayer().isCreative() && outgassing.mining.get().where == Where.INSIDE) {
            return;
        }
        // The block is still there, and might stay.
        BlockPos pos = event.getPos().immutable();
        level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> {
            if (!level.getBlockState(pos).is(event.getState().getBlock())) {
                outgassing.release(level, pos);
            }
        }));
    }
}
