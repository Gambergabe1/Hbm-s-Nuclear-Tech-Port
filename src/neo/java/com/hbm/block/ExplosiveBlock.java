package com.hbm.block;

import com.hbm.bomb.Detonatable;
import com.hbm.config.BombConfig;
import com.hbm.entity.effect.BalefireExplosionEntity;
import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.entity.effect.HeatWaveEntity;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.FineExplosion;
import com.hbm.explosion.FlameWar;
import com.hbm.explosion.Levitation;
import com.hbm.gun.BulletImpact;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.MapCodec;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Goes off when it gets a redstone signal, when a detonator tells it to, and when another explosion hits it. */
public class ExplosiveBlock extends Block implements Detonatable {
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
        },
        /** Breaks blocks and drops all of them, but hurts nobody. */
        MINING {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                level.explode(null, null, HARMLESS, pos, 4.0F, false, Level.ExplosionInteraction.TNT);
                ExplosionLarge.spawnParticles(level, pos.x, pos.y, pos.z, 30);
            }
        },
        PLASTIC {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                FineExplosion.detonate(level, pos, 50.0F, 64);
                ExplosionLarge.spawnParticles(level, pos.x, pos.y, pos.z, ExplosionLarge.cloudFunction(15));
            }
        },
        BALEFIRE {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                BalefireExplosionEntity.detonate(level, pos, 130);
            }
        },
        ENDOTHERMIC {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                changeTemperature(level, pos, true);
            }
        },
        EXOTHERMIC {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                changeTemperature(level, pos, false);
            }
        },
        EMP {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                playSpark(level, pos);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 500, 8.0D, 4.0D, 8.0D, 1.0D);
                BulletImpact.drainMachines(level, pos, 35);
            }
        },
        LEVITATION {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                playSpark(level, pos);
                Levitation.lift(level, BlockPos.containing(pos), 10, 50);
            }
        },
        FLAME_WAR {
            @Override
            void explode(ServerLevel level, Vec3 pos) {
                FlameWar.start(level, BlockPos.containing(pos));
            }
        };

        private static final ExplosionDamageCalculator HARMLESS = new ExplosionDamageCalculator() {
            @Override
            public boolean shouldDamageEntity(Explosion explosion, Entity entity) {
                return false;
            }
        };

        private static void changeTemperature(ServerLevel level, Vec3 pos, boolean cold) {
            HeatWaveEntity.start(level, pos, 15, cold);
            level.explode(null, pos.x, pos.y, pos.z, 5.0F, true, Level.ExplosionInteraction.TNT);
        }

        private static void playSpark(ServerLevel level, Vec3 pos) {
            level.playSound(null, pos.x, pos.y, pos.z, HbmSoundEvents.WEAPON_SPARK_SHOOT, SoundSource.BLOCKS, 5.0F, level.random.nextFloat() * 0.2F + 0.9F);
        }

        /** Zero if it is not worth mentioning. */
        int radius() {
            return 0;
        }

        abstract void explode(ServerLevel level, Vec3 pos);
    }

    protected final Charge charge;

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
