package com.hbm.block;

import com.hbm.blockentity.TrapBrickBlockEntity;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** A jungle temple brick that does something unpleasant to a player, once. */
public final class TrapBrickBlock extends Block implements EntityBlock {
    public static final MapCodec<TrapBrickBlock> CODEC = simpleCodec(TrapBrickBlock::new);
    public static final EnumProperty<Trap> TRAP = EnumProperty.create("trap", Trap.class);
    private static final int CONVERSION_REACH = 3;
    private static final float SPIKE_DAMAGE = 10.0F;
    private static final float MINE_BLAST = 1.0F;
    private static final int CURSE_DURATION = 300;
    private static final int CURSE_LEVEL = 2;

    public enum Trap implements StringRepresentable {
        FALLING_ROCKS(true),
        FIRE(false),
        ARROW(true),
        SPIKES(false),
        MINE(false),
        WEB(false),
        FLAMING_ARROW(true),
        PILLAR(true),
        RAD_CONVERSION(false),
        MAGIC_CONVERSION(false),
        SLOWNESS(false),
        WEAKNESS(false),
        POISON_DART(true),
        ZOMBIE(true),
        SPIDERS(true);

        private final boolean detector;

        Trap(boolean detector) {
            this.detector = detector;
        }

        /** Whether it watches out for players; the others have to be stepped on. */
        public boolean isDetector() {
            return detector;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public TrapBrickBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TRAP, Trap.FALLING_ROCKS));
    }

    public ItemStack stack(Trap trap) {
        ItemStack stack = new ItemStack(this);
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(TRAP, trap));
        return stack;
    }

    @Override
    protected MapCodec<TrapBrickBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRAP);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(TRAP).isDetector() ? new TrapBrickBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (serverLevel, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof TrapBrickBlockEntity trap) {
                trap.serverTick((ServerLevel) serverLevel);
            }
        };
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel serverLevel && entity instanceof Player player && !player.isSpectator() && !state.getValue(TRAP).isDetector()) {
            spring(serverLevel, pos, state.getValue(TRAP), player);
            disarm(serverLevel, pos);
        }
        super.stepOn(level, pos, state, entity);
    }

    private static void spring(ServerLevel level, BlockPos pos, Trap trap, Player player) {
        BlockPos above = pos.above();
        switch (trap) {
            case FIRE -> place(level, above, BaseFireBlock.getState(level, above));
            case SPIKES -> {
                place(level, above, HbmBlocks.SPIKES.get().defaultBlockState());
                for (Entity target : level.getEntitiesOfClass(Entity.class, new AABB(above))) {
                    target.hurt(level.damageSources().source(HbmDamageTypes.SPIKES), SPIKE_DAMAGE);
                }
                level.playSound(null, above, HbmSoundEvents.ENTITY_SLICER, SoundSource.HOSTILE, 1.0F, 1.0F);
            }
            case MINE -> {
                Vec3 center = Vec3.atCenterOf(above);
                level.explode(null, center.x, center.y, center.z, MINE_BLAST, Level.ExplosionInteraction.NONE);
            }
            case WEB -> place(level, above, Blocks.COBWEB.defaultBlockState());
            case RAD_CONVERSION -> convert(level, pos, HbmBlocks.BRICK_JUNGLE_OOZE.get().defaultBlockState());
            case MAGIC_CONVERSION -> convert(level, pos, HbmBlocks.BRICK_JUNGLE_MYSTIC.get().defaultBlockState());
            case SLOWNESS -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, CURSE_DURATION, CURSE_LEVEL));
            case WEAKNESS -> player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, CURSE_DURATION, CURSE_LEVEL));
            default -> {
            }
        }
    }

    private static void place(ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getBlockState(pos).canBeReplaced()) {
            level.setBlockAndUpdate(pos, state);
        }
    }

    /** Spreads through about half of the bricks around. */
    private static void convert(ServerLevel level, BlockPos center, BlockState into) {
        for (BlockPos pos : BlockPos.withinManhattan(center, CONVERSION_REACH, CONVERSION_REACH, CONVERSION_REACH)) {
            BlockState state = level.getBlockState(pos);
            if (level.random.nextBoolean() && (state.is(HbmBlocks.BRICK_JUNGLE.get()) || state.is(HbmBlocks.BRICK_JUNGLE_CRACKED.get()) || state.is(HbmBlocks.BRICK_JUNGLE_LAVA.get()))) {
                level.setBlockAndUpdate(pos, into);
            }
        }
    }

    /** It only works once. */
    public static void disarm(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.BLOCKS, 0.3F, 0.6F);
        level.setBlockAndUpdate(pos, HbmBlocks.BRICK_JUNGLE.get().defaultBlockState());
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return stack(state.getValue(TRAP));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Trap trap = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).get(TRAP);
        tooltip.add(Component.translatable("tile.brick_jungle_trap." + (trap == null ? Trap.FALLING_ROCKS : trap).getSerializedName()).withStyle(ChatFormatting.GRAY));
    }
}
