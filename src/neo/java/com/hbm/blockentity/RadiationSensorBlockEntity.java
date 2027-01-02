package com.hbm.blockentity;

import com.hbm.radiation.ChunkRadiation;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Locale;

public final class RadiationSensorBlockEntity extends BlockEntity {
    private static final float TRACE = 0.01F;
    private static final int MAX_SIGNAL = 15;

    /** In RAD/s, averaged with the tick before. */
    private float rate;
    private float dose;

    public RadiationSensorBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.RADSENSOR.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, RadiationSensorBlockEntity sensor) {
        int lastRate = sensor.rateSignal();
        int lastDose = sensor.doseSignal();
        sensor.rate = (ChunkRadiation.at(level, pos) + sensor.rate) / 2.0F;
        if (level.hasSignal(pos.below(), Direction.DOWN)) {
            sensor.dose = 0.0F;
        } else {
            sensor.dose += sensor.rate / 20.0F;
        }
        if (sensor.rate > 0.0F || lastDose != sensor.doseSignal()) {
            level.blockEntityChanged(pos);
        }
        if (lastRate != sensor.rateSignal()) {
            level.updateNeighborsAt(pos, state.getBlock());
            for (Direction side : Direction.values()) {
                level.updateNeighborsAt(pos.relative(side), state.getBlock());
            }
        }
        if (lastDose != sensor.doseSignal()) {
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
    }

    /** 1 for a trace, 2 from half a RAD/s, and one more each time that doubles. */
    public int rateSignal() {
        return signal(rate, 0.5F);
    }

    /** 1 for a trace, 2 from 8 RAD, and one more each time that doubles. */
    public int doseSignal() {
        return signal(dose, 8.0F);
    }

    private static int signal(float amount, float second) {
        if (amount < TRACE) {
            return 0;
        }
        return amount < second ? 1 : Math.min(MAX_SIGNAL, 2 + Mth.floor(Math.log(amount / second) / Math.log(2.0D)));
    }

    public void report(Player player) {
        player.sendSystemMessage(Component.literal("===== ☢ ").append(Component.translatable("radsensor.title")).append(" ☢ =====").withStyle(ChatFormatting.GOLD));
        line(player, "rate", String.format(Locale.ROOT, "%.2f RAD/s", rate), ChatFormatting.GREEN);
        line(player, "redstone", Integer.toString(rateSignal()), ChatFormatting.RED);
        line(player, "dose", String.format(Locale.ROOT, "%.2f RAD", dose), ChatFormatting.GREEN);
        line(player, "comparator", Integer.toString(doseSignal()), ChatFormatting.RED);
    }

    private static void line(Player player, String key, String value, ChatFormatting color) {
        player.sendSystemMessage(Component.translatable("radsensor." + key).append(" ").append(Component.literal(value).withStyle(color)).withStyle(ChatFormatting.YELLOW));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("rate", rate);
        tag.putFloat("dose", dose);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        rate = tag.getFloat("rate");
        dose = tag.getFloat("dose");
    }
}
