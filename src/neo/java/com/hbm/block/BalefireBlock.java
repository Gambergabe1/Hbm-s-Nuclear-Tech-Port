package com.hbm.block;

import com.hbm.registry.HbmMobEffects;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Green fire that irradiates; it spreads like any other, but rain does not put it out. */
public class BalefireBlock extends BaseFireBlock {
    public static final MapCodec<BalefireBlock> CODEC = simpleCodec(BalefireBlock::new);
    private static final IntegerProperty AGE = BlockStateProperties.AGE_15;
    private static final int MAX_AGE = 15;
    private static final int RADIATION_TIME = 100;
    private static final int RADIATION_LEVEL = 9;

    public BalefireBlock(Properties properties) {
        super(properties, 2.0F);
        registerDefaultState(stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected MapCodec<BalefireBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected boolean canBurn(BlockState state) {
        return state.ignitedByLava();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP) || hasFuel(level, pos);
    }

    private static boolean hasFuel(LevelReader level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).isFlammable(level, pos.relative(direction), direction.getOpposite())) {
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
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        super.onPlace(state, level, pos, oldState, moved);
        level.scheduleTick(pos, this, delay(level.random));
    }

    private static int delay(RandomSource random) {
        return 30 + random.nextInt(10);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, delay(random));
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) {
            return;
        }
        int age = state.getValue(AGE);
        if (!canSurvive(state, level, pos) || !hasFuel(level, pos) && (age > 3 || random.nextInt(4) == 0) || age == MAX_AGE && random.nextInt(4) == 0) {
            level.removeBlock(pos, false);
            return;
        }
        if (age < MAX_AGE) {
            level.setBlock(pos, state.setValue(AGE, Math.min(MAX_AGE, age + random.nextInt(3) / 2)), Block.UPDATE_INVISIBLE);
        }
        for (Direction direction : Direction.values()) {
            BlockPos target = pos.relative(direction);
            BlockState fuel = level.getBlockState(target);
            if (random.nextInt(direction.getAxis().isVertical() ? 250 : 300) < fuel.getFlammability(level, target, direction.getOpposite())) {
                fuel.onCaughtFire(level, target, direction.getOpposite(), null);
                level.setBlockAndUpdate(target, state.setValue(AGE, Math.min(MAX_AGE, age + random.nextInt(5) / 4)));
            }
        }
        for (BlockPos target : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 4, 1))) {
            if (level.isEmptyBlock(target)) {
                int chance = encouragement(level, target);
                int reluctance = 100 * Math.max(1, target.getY() - pos.getY());
                if (chance > 0 && random.nextInt(reluctance) <= (chance + 40 + level.getDifficulty().getId() * 7) / (age + 30)) {
                    level.setBlockAndUpdate(target, state.setValue(AGE, Math.min(MAX_AGE, age + random.nextInt(5) / 4)));
                }
            }
        }
    }

    private static int encouragement(ServerLevel level, BlockPos pos) {
        int most = 0;
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            most = Math.max(most, level.getBlockState(neighbor).getFireSpreadSpeed(level, neighbor, direction.getOpposite()));
        }
        return most;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (!level.isClientSide()) {
            entity.igniteForSeconds(10.0F);
            if (entity instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(HbmMobEffects.RADIATION, RADIATION_TIME, RADIATION_LEVEL));
            }
        }
    }
}
