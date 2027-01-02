package com.hbm.block;

import com.hbm.entity.mob.TaintedCreeperEntity;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmMobEffects;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/** Something alive that covers everything around it. Each generation is a little weaker than the one before, until it stops. */
public final class TaintBlock extends Block {
    public static final MapCodec<TaintBlock> CODEC = simpleCodec(TaintBlock::new);
    public static final IntegerProperty TAINTAGE = IntegerProperty.create("taintage", 0, 15);
    private static final int LAST_GENERATION = 15;
    private static final int FAR_TRIES = 15;
    private static final int FAR_REACH = 5;
    private static final int NEAR_TRIES = 85;
    private static final int NEAR_REACH = 3;
    private static final int EFFECT_CHANCE = 50;
    private static final int EFFECT_DURATION = 300;

    public TaintBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TAINTAGE, 0));
    }

    @Override
    protected MapCodec<TaintBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TAINTAGE);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(TAINTAGE) < LAST_GENERATION;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState next = state.setValue(TAINTAGE, state.getValue(TAINTAGE) + 1);
        spread(level, pos, next, random, FAR_TRIES, FAR_REACH);
        spread(level, pos, next, random, NEAR_TRIES, NEAR_REACH);
    }

    private void spread(ServerLevel level, BlockPos center, BlockState state, RandomSource random, int tries, int reach) {
        for (int i = 0; i < tries; i++) {
            BlockPos pos = center.offset(random.nextIntBetweenInclusive(-reach, reach), random.nextIntBetweenInclusive(-reach, reach), random.nextIntBetweenInclusive(-reach, reach));
            BlockState replaced = level.isLoaded(pos) ? level.getBlockState(pos) : Blocks.BEDROCK.defaultBlockState();
            if (replaced.canBeReplaced() && replaced.getFluidState().isEmpty() && canSurvive(state, level, pos)) {
                level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            }
        }
    }

    /** It needs something to hold on to, other than itself. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            if (!neighbor.isAir() && !neighbor.is(this)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (entity instanceof Creeper creeper && !(entity instanceof TaintedCreeperEntity) && creeper.isAlive()) {
            creeper.convertTo(HbmEntityTypes.ENTITY_TAINTED_CREEPER.get(), true);
        } else if (entity instanceof LivingEntity living && serverLevel.random.nextInt(EFFECT_CHANCE) == 0) {
            living.addEffect(new MobEffectInstance(HbmMobEffects.TAINT, EFFECT_DURATION, LAST_GENERATION - state.getValue(TAINTAGE)));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.hbm.taint"));
    }
}
