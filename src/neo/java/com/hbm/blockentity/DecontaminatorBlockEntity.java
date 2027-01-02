package com.hbm.blockentity;

import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.attachment.HbmLivingData;
import com.hbm.block.DecontaminatorBlock;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Only there because it has to work every tick. */
public final class DecontaminatorBlockEntity extends BlockEntity {
    public DecontaminatorBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.DECONTAMINATOR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, DecontaminatorBlockEntity decontaminator) {
        if (!(state.getBlock() instanceof DecontaminatorBlock block)) {
            return;
        }
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(0.5D, 0.0D, 0.5D).expandTowards(0.0D, 1.0D, 0.0D))) {
            HbmLivingData data = HbmAttachmentAccess.living(living);
            if (block.radiation() > 0.0F) {
                living.removeEffect(HbmMobEffects.RADIATION);
                if (data.getRads() > 0.0F) {
                    data.decreaseRads(block.radiation());
                }
            }
            if (block.digamma() > 0.0F && data.getDigamma() > 0.0F) {
                data.decreaseDigamma(block.digamma());
            }
        }
    }
}
