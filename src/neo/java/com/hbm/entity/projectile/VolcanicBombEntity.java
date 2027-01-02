package com.hbm.entity.projectile;

import com.hbm.block.VolcanoCoreBlock;
import com.hbm.gas.Outgassing;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmEntityTypes;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** A piece of glowing rock from a volcano, which becomes lava where it lands, or of mud from a Watz reactor. */
public class VolcanicBombEntity extends ThrowableItemProjectile {
    private static final float DAMAGE = 15.0F;
    /** It has to leave the volcano first. */
    private static final int ARMING_TIME = 5;
    private static final float CEILING_BLAST = 7.0F;

    public VolcanicBombEntity(EntityType<? extends VolcanicBombEntity> type, Level level) {
        super(type, level);
    }

    public static void launch(ServerLevel level, Vec3 from, Vec3 motion) {
        launch(level, from, motion, ItemStack.EMPTY);
    }

    public static void launchMud(ServerLevel level, Vec3 from, Vec3 motion) {
        launch(level, from, motion, new ItemStack(HbmItems.INGOT_MUD.get()));
    }

    /** Hurts, but does not leave anything behind. */
    public static void launchRock(ServerLevel level, Vec3 from, Vec3 motion) {
        launch(level, from, motion, new ItemStack(Items.NETHERRACK));
    }

    /** A piece of a ceiling that comes down. */
    public static void launchRubble(ServerLevel level, Vec3 from, ItemStack block) {
        launch(level, from, Vec3.ZERO, block);
    }

    private boolean isRubble() {
        return getItem().getItem() instanceof BlockItem && !isRock() && !getItem().is(getDefaultItem());
    }

    private boolean isRock() {
        return getItem().is(Items.NETHERRACK);
    }

    private boolean isMud() {
        return getItem().is(HbmItems.INGOT_MUD.get());
    }

    private static void launch(ServerLevel level, Vec3 from, Vec3 motion, ItemStack load) {
        VolcanicBombEntity bomb = new VolcanicBombEntity(HbmEntityTypes.VOLCANIC_BOMB.get(), level);
        if (!load.isEmpty()) {
            bomb.setItem(load);
        }
        bomb.setPos(from);
        bomb.setDeltaMovement(motion);
        level.addFreshEntity(bomb);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.MAGMA_BLOCK;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && !isRubble()) {
            level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        result.getEntity().hurt(level().damageSources().source(HbmDamageTypes.SHRAPNEL, this), DAMAGE);
        if (tickCount > ARMING_TIME) {
            discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (isRubble()) {
            if (level() instanceof ServerLevel level) {
                level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, getItem()), getX(), getY(), getZ(), 20, 0.3D, 0.1D, 0.3D, 0.1D);
                level.playSound(null, getX(), getY(), getZ(), HbmSoundEvents.BLOCK_DEBRIS, SoundSource.BLOCKS, 1.5F, 1.0F);
                discard();
            }
            return;
        }
        if (tickCount <= ARMING_TIME || !(level() instanceof ServerLevel level)) {
            return;
        }
        discard();
        BlockPos landing = result.getBlockPos().above();
        if (isMud()) {
            if (level.getBlockState(landing).canBeReplaced()) {
                level.setBlockAndUpdate(landing, HbmFluids.MUD_FLUID.block().get().defaultBlockState());
            }
        } else if (isRock()) {
            level.sendParticles(ParticleTypes.LAVA, getX(), getY(), getZ(), 5, 0.0D, 0.0D, 0.0D, 0.0D);
        } else if (getDeltaMovement().y > 0.0D) {
            VolcanoCoreBlock.melt(level, result.getBlockPos().getCenter(), CEILING_BLAST);
        } else if (level.getBlockState(landing).canBeReplaced()) {
            level.setBlockAndUpdate(landing, HbmFluids.VOLCANIC_LAVA_FLUID.source().get().defaultFluidState().createLegacyBlock());
            for (BlockPos target : BlockPos.betweenClosed(landing.offset(-1, -1, -1), landing.offset(1, 1, 1))) {
                Outgassing.fill(level, target, HbmBlocks.GAS_MONOXIDE.get().defaultBlockState());
            }
        }
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 1.0F, 1.0F);
    }
}
