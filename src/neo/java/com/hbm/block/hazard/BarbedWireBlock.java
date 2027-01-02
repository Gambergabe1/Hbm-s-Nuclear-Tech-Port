package com.hbm.block.hazard;

import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmMobEffects;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.Vec3;

/** Holds on to whatever gets into it like a cobweb, and hurts it. */
public final class BarbedWireBlock extends HorizontalDirectionalBlock {
    public enum Coating {
        NONE,
        FIRE {
            @Override
            void touch(LivingEntity victim) {
                super.touch(victim);
                victim.igniteForSeconds(1.0F);
            }
        },
        POISON {
            @Override
            void touch(LivingEntity victim) {
                super.touch(victim);
                victim.addEffect(new MobEffectInstance(MobEffects.POISON, EFFECT_DURATION, 2));
            }
        },
        ACID {
            @Override
            void touch(LivingEntity victim) {
                super.touch(victim);
                if (victim instanceof Player) {
                    for (EquipmentSlot slot : EquipmentSlot.values()) {
                        if (slot.isArmor()) {
                            victim.getItemBySlot(slot).hurtAndBreak(1, victim, slot);
                        }
                    }
                }
            }
        },
        WITHER {
            @Override
            void touch(LivingEntity victim) {
                victim.hurt(victim.damageSources().cactus(), 3.0F);
                victim.addEffect(new MobEffectInstance(MobEffects.WITHER, EFFECT_DURATION, 4));
            }
        },
        PINK_CLOUD {
            @Override
            void touch(LivingEntity victim) {
                victim.hurt(victim.damageSources().source(HbmDamageTypes.PINK_CLOUD), 5.0F);
                victim.addEffect(new MobEffectInstance(HbmMobEffects.RADIATION, EFFECT_DURATION, 9));
            }
        };

        private static final int EFFECT_DURATION = 100;

        void touch(LivingEntity victim) {
            victim.hurt(victim.damageSources().source(DamageTypes.CACTUS), 2.0F);
        }
    }

    private static final Vec3 DRAG = new Vec3(0.25D, 0.05D, 0.25D);

    private final Coating coating;

    public BarbedWireBlock(Coating coating, Properties properties) {
        super(properties);
        this.coating = coating;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<BarbedWireBlock> codec() {
        return simpleCodec(properties -> new BarbedWireBlock(coating, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        entity.makeStuckInBlock(state, DRAG);
        if (!level.isClientSide && entity instanceof LivingEntity victim && victim.isAlive()) {
            coating.touch(victim);
        }
    }
}
