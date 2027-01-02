package com.hbm.entity.mob;

import com.hbm.util.ElectricArcs;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Carries a Tesla coil. */
public class TeslaCrabEntity extends CyberCrabEntity {
    public TeslaCrabEntity(EntityType<? extends TeslaCrabEntity> type, Level level) {
        super(type, level);
        noCulling = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return CyberCrabEntity.createAttributes().add(Attributes.MAX_HEALTH, 10.0D);
    }

    public double arcRange() {
        return 3.0D;
    }

    /** How high above its feet the arcs start. */
    public double coilHeight() {
        return 1.0D;
    }

    @Override
    public float charge() {
        return 10.0F;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level() instanceof ServerLevel level && isAlive()) {
            ElectricArcs.strike(level, position().add(new Vec3(0.0D, coilHeight(), 0.0D)), arcRange(), this);
        }
    }
}
