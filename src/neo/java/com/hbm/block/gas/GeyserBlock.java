package com.hbm.block.gas;

import com.hbm.blockentity.GeyserBlockEntity;
import com.hbm.registry.HbmBlockEntityTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** Rests and erupts in turns, as long as there is nothing on top of it. */
public final class GeyserBlock extends BaseEntityBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final MapCodec<GeyserBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Kind.CODEC.fieldOf("geyser").forGetter(GeyserBlock::kind),
        propertiesCodec()
    ).apply(instance, GeyserBlock::new));

    private final Kind kind;

    public enum Kind implements StringRepresentable {
        WATER(30, 30, 100, 40),
        CHLORINE(20, 20, 400, 100),
        /** Heals whoever stands in it. */
        VAPOR(20, 20, 30, 20),
        /** Spits fire and rocks, if someone is there to see it. */
        NETHER(300, 450, 80, 60);

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        private final int shortRest;
        private final int longRest;
        private final int eruption;
        private final int variance;

        Kind(int shortRest, int longRest, int eruption, int variance) {
            this.shortRest = shortRest;
            this.longRest = longRest;
            this.eruption = eruption;
            this.variance = variance;
        }

        /** How long it stays active or not, in ticks. */
        public int duration(boolean active, RandomSource random) {
            return active ? eruption + random.nextInt(variance) : random.nextBoolean() ? shortRest : longRest;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public GeyserBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(ACTIVE, false));
    }

    public Kind kind() {
        return kind;
    }

    @Override
    protected MapCodec<GeyserBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GeyserBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, HbmBlockEntityTypes.GEYSER.get(), level.isClientSide ? GeyserBlockEntity::clientTick : GeyserBlockEntity::serverTick);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (kind == Kind.NETHER) {
            level.addParticle(ParticleTypes.FLAME, pos.getX() + 0.5D, pos.getY() + 1.0625D, pos.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);
        } else if (kind == Kind.VAPOR && state.getValue(ACTIVE)) {
            level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 0.0D, 0.1D, 0.0D);
        }
    }
}
