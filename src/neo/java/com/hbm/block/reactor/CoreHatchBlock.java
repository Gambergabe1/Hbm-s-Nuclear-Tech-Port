package com.hbm.block.reactor;

import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.blockentity.HatchedCore;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

import org.jetbrains.annotations.Nullable;

/** Gives access to the core of a machine, which is some blocks behind it. It faces outwards. */
public final class CoreHatchBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<CoreHatchBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        propertiesCodec(),
        ExtraCodecs.POSITIVE_INT.fieldOf("distance").forGetter(block -> block.distance),
        Codec.STRING.fieldOf("messages").forGetter(block -> block.messages)
    ).apply(instance, CoreHatchBlock::new));

    private final int distance;
    private final String messages;

    /** @param messages start of the translation keys for what is wrong with the machine */
    public CoreHatchBlock(Properties properties, int distance, String messages) {
        super(properties);
        this.distance = distance;
        this.messages = messages;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<CoreHatchBlock> codec() {
        return CODEC;
    }

    /** Null if there is no core behind it. */
    @Nullable
    public AbstractPoweredMachineBlockEntity coreBehind(Level level, BlockPos pos, BlockState state) {
        BlockPos behind = pos.relative(state.getValue(FACING).getOpposite(), distance);
        return level.isLoaded(behind) && level.getBlockEntity(behind) instanceof AbstractPoweredMachineBlockEntity core && core instanceof HatchedCore ? core : null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player.isCrouching()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            AbstractPoweredMachineBlockEntity core = coreBehind(level, pos, state);
            if (core instanceof HatchedCore machine && machine.isComplete()) {
                player.openMenu(core);
            } else {
                player.sendSystemMessage(Component.translatable(messages + (core == null ? ".corebad" : ".structurebad")));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
}
