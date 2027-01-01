package com.hbm.block;

import com.hbm.bomb.Detonatable;
import com.hbm.config.BombConfig;
import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.explosion.ExplosionLarge;
import com.mojang.serialization.MapCodec;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Goes off when it gets a redstone signal, when a detonator tells it to, and when another explosion hits it. */
public final class ExplosiveBlock extends Block implements Detonatable {
    public enum Charge {
        CORD {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                level.explode(null, pos.x, pos.y, pos.z, 1.5F, Level.ExplosionInteraction.TNT);
            }
        },
        LARGE {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                ExplosionLarge.explode(level, pos.x, pos.y, pos.z, 20.0F, true, false, false);
            }
        },
        N2 {
            @Override
            int radius() {
                return BombConfig.N2_RADIUS.get() / 12 * 5;
            }

            @Override
            void explode(ServerLevel level, Vec3 pos) {
                NuclearExplosionEntity.detonate(level, pos, radius(), false);
            }
        },
        NUCLEAR {
            @Override
            int radius() {
                return BombConfig.CHARGE_RADIUS.get();
            }

            @Override
            void explode(ServerLevel level, Vec3 pos) {
                NuclearExplosionEntity.detonate(level, pos, radius(), true);
            }
        };

        /** Zero if it is not worth mentioning. */
        int radius() {
            return 0;
        }

        abstract void explode(ServerLevel level, Vec3 pos);
    }

    private final Charge charge;

    public ExplosiveBlock(Charge charge, Properties properties) {
        super(properties);
        this.charge = charge;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(properties -> new ExplosiveBlock(charge, properties));
    }

    @Override
    public boolean detonate(ServerLevel level, BlockPos pos) {
        level.removeBlock(pos, false);
        charge.explode(level, Vec3.atCenterOf(pos));
        return true;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        detonateIfPowered(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
        detonateIfPowered(level, pos);
    }

    private void detonateIfPowered(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel && level.hasNeighborSignal(pos)) {
            detonate(serverLevel, pos);
        }
    }

    /** One after the other, because a long cord would otherwise nest too many explosions. */
    @Override
    public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
        if (level instanceof ServerLevel serverLevel) {
            Vec3 center = Vec3.atCenterOf(pos);
            serverLevel.getServer().tell(new TickTask(serverLevel.getServer().getTickCount(), () -> charge.explode(serverLevel, center)));
        }
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (charge.radius() == 0) {
            return;
        }
        boolean nuclear = charge == Charge.NUCLEAR;
        tooltip.add(NuclearBombBlock.trait(nuclear ? "trait.nuclearbomb" : "trait.extremebomb", nuclear ? ChatFormatting.DARK_GREEN : ChatFormatting.RED));
        tooltip.add(NuclearBombBlock.range(charge.radius()));
        if (nuclear && BombConfig.falloutEnabled()) {
            tooltip.add(NuclearBombBlock.trait("trait.fallout", ChatFormatting.DARK_GREEN));
            tooltip.add(NuclearBombBlock.range(Math.round(charge.radius() * 2.5F * BombConfig.falloutRange())));
        }
    }
}
