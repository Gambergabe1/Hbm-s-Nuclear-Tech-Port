package com.hbm.entity.mob;

import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;

public class DuckEntity extends Chicken {
    public DuckEntity(EntityType<? extends DuckEntity> type, Level level) {
        super(type, level);
    }

    /** From the face of the player, to where they look. */
    public static void launch(ServerPlayer player) {
        DuckEntity duck = HbmEntityTypes.ENTITY_FUCC_A_DUCC.get().create(player.serverLevel());
        if (duck != null) {
            duck.moveTo(player.getX(), player.getEyeY(), player.getZ(), player.getYRot(), 0.0F);
            duck.setDeltaMovement(player.getLookAngle());
            player.serverLevel().addFreshEntity(duck);
            player.serverLevel().playSound(null, player.blockPosition(), HbmSoundEvents.ENTITY_DUCC, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    protected SoundEvent quack() {
        return HbmSoundEvents.ENTITY_DUCC;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return quack();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return quack();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return quack();
    }

    @Override
    public DuckEntity getBreedOffspring(ServerLevel level, AgeableMob other) {
        return HbmEntityTypes.ENTITY_FUCC_A_DUCC.get().create(level);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
