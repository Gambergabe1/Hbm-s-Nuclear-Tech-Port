package com.hbm.block.hazard;

import com.hbm.api.block.Toolable;
import com.hbm.block.NuclearBombBlock;
import com.hbm.blockentity.LandmineBlockEntity;
import com.hbm.bomb.Detonatable;
import com.hbm.config.BombConfig;
import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDamageTypes;
import com.mojang.serialization.MapCodec;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Goes off when something alive comes too close, when it gets a redstone signal and when it is broken. A defuser takes it out safely. */
public final class LandmineBlock extends BaseEntityBlock implements Detonatable, Toolable {
    public enum Type {
        ANTI_PERSONNEL(1.5D, 1.0D, box(6.0D, 0.0D, 6.0D, 10.0D, 2.0D, 10.0D)) {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                level.explode(null, pos.x, pos.y, pos.z, 2.5F, Level.ExplosionInteraction.NONE);
            }
        },
        ANTI_TANK(2.0D, 5.0D, box(4.0D, 0.0D, 4.0D, 12.0D, 2.0D, 12.0D)) {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                ExplosionLarge.explode(level, pos.x, pos.y, pos.z, 10.0F, true, false, false);
            }
        },
        SHRAPNEL(1.5D, 1.0D, box(4.0D, 0.0D, 4.0D, 12.0D, 2.0D, 12.0D)) {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                ExplosionLarge.explode(level, pos.x, pos.y, pos.z, 1.0F, true, false, false);
                ExplosionLarge.spawnShrapnelShower(level, pos.x, pos.y, pos.z, 0.0D, 1.0D, 0.0D, 45, 0.2D);
                ExplosionLarge.spawnShrapnels(level, pos.x, pos.y, pos.z, 5);
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(SHRAPNEL_REACH))) {
                    float exposure = Explosion.getSeenPercent(pos, target);
                    if (exposure > 0.0F && target.distanceToSqr(pos) <= SHRAPNEL_REACH * SHRAPNEL_REACH) {
                        target.invulnerableTime = 0;
                        target.hurt(level.damageSources().source(HbmDamageTypes.SHRAPNEL), SHRAPNEL_DAMAGE * exposure);
                    }
                }
            }
        },
        NUCLEAR(2.5D, 1.0D, box(5.0D, 0.0D, 4.0D, 11.0D, 6.0D, 12.0D)) {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                NuclearExplosionEntity.detonate(level, pos, BombConfig.MAN_RADIUS.get(), true);
            }
        };

        private static final double SHRAPNEL_REACH = 6.0D;
        private static final float SHRAPNEL_DAMAGE = 15.0F;

        private final double range;
        private final double height;
        private final VoxelShape shape;

        Type(double range, double height, VoxelShape shape) {
            this.range = range;
            this.height = height;
            this.shape = shape;
        }

        /** Whoever is in here sets it off. */
        public AABB trigger(BlockPos pos) {
            Vec3 center = Vec3.atBottomCenterOf(pos);
            return new AABB(center, center).inflate(range, height, range);
        }

        abstract void explode(ServerLevel level, Vec3 pos);
    }

    private final Type type;

    public LandmineBlock(Type type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public Type type() {
        return type;
    }

    @Override
    protected MapCodec<LandmineBlock> codec() {
        return simpleCodec(properties -> new LandmineBlock(type, properties));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return type.shape;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LandmineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide ? null : createTickerHelper(blockEntityType, HbmBlockEntityTypes.LANDMINE.get(), LandmineBlockEntity::tick);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState ground = level.getBlockState(pos.below());
        return ground.isFaceSturdy(level, pos.below(), Direction.UP) || ground.is(BlockTags.FENCES);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
        if (level instanceof ServerLevel serverLevel && level.hasNeighborSignal(pos)) {
            detonate(serverLevel, pos);
        }
    }

    @Override
    public boolean detonate(ServerLevel level, BlockPos pos) {
        level.removeBlock(pos, false);
        return true;
    }

    /** Whatever takes it away sets it off, unless it was defused. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!newState.is(this) && level instanceof ServerLevel serverLevel
            && !(level.getBlockEntity(pos) instanceof LandmineBlockEntity mine && mine.isDefused())) {
            Vec3 center = Vec3.atCenterOf(pos);
            serverLevel.getServer().tell(new TickTask(serverLevel.getServer().getTickCount(), () -> type.explode(serverLevel, center)));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public boolean onTool(Level level, BlockState state, BlockPos pos, Direction side, @Nullable Player player, Tool tool) {
        if (tool != Tool.DEFUSER) {
            return false;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof LandmineBlockEntity mine) {
            mine.defuse();
            level.removeBlock(pos, false);
            popResource(level, pos, new ItemStack(this));
        }
        return true;
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (type != Type.NUCLEAR) {
            return;
        }
        tooltip.add(NuclearBombBlock.trait("trait.nuclearmine", ChatFormatting.DARK_GREEN));
        tooltip.add(NuclearBombBlock.range(BombConfig.MAN_RADIUS.get()));
        if (BombConfig.falloutEnabled()) {
            tooltip.add(NuclearBombBlock.trait("trait.fallout", ChatFormatting.DARK_GREEN));
            tooltip.add(NuclearBombBlock.range(Math.round(BombConfig.MAN_RADIUS.get() * 2.5F * BombConfig.falloutRange())));
        }
    }
}
