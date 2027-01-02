package com.hbm.blockentity;

import com.hbm.entity.projectile.FireworkLetterEntity;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class FireworkBatteryBlockEntity extends BlockEntity {
    private static final int DEFAULT_COLOR = 0xFF0000;
    private static final String DEFAULT_MESSAGE = "EAT MY ASS";
    private static final int LETTER_INTERVAL = 30;
    private static final int MESSAGE_INTERVAL = 100;
    /** The tubes on top are in rows of three. */
    private static final int ROW = 3;
    private static final double TUBE_DISTANCE = 0.3125D;

    private int color = DEFAULT_COLOR;
    private String message = DEFAULT_MESSAGE;
    private int charges;
    private int letter;
    private int delay;

    public FireworkBatteryBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.FIREWORKS.get(), pos, state);
    }

    public int getCharges() {
        return charges;
    }

    public void addCharges(int charges) {
        this.charges += charges;
        setChanged();
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
        setChanged();
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
        letter = 0;
        setChanged();
    }

    public void serverTick(ServerLevel level) {
        if (charges <= 0 || message.isEmpty() || !level.hasNeighborSignal(worldPosition)) {
            delay = 0;
            letter = 0;
            return;
        }
        if (--delay > 0) {
            return;
        }
        int tube = letter % (ROW * ROW);
        Vec3 pos = Vec3.atBottomCenterOf(worldPosition).add((tube / ROW - 1) * TUBE_DISTANCE, 1.125D, (tube % ROW - 1) * TUBE_DISTANCE);
        FireworkLetterEntity.launch(level, pos, color, message.charAt(letter));
        level.playSound(null, pos.x, pos.y, pos.z, HbmSoundEvents.WEAPON_ROCKET_FLAME, SoundSource.BLOCKS, 3.0F, 1.0F);
        level.sendParticles(ParticleTypes.FLAME, pos.x, pos.y, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        charges--;
        letter++;
        delay = LETTER_INTERVAL;
        if (letter >= message.length()) {
            letter = 0;
            delay = MESSAGE_INTERVAL;
        }
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("charges", charges);
        tag.putInt("color", color);
        tag.putString("message", message);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        charges = tag.getInt("charges");
        color = tag.contains("color") ? tag.getInt("color") : DEFAULT_COLOR;
        message = tag.contains("message") ? tag.getString("message") : DEFAULT_MESSAGE;
        letter = 0;
    }
}
