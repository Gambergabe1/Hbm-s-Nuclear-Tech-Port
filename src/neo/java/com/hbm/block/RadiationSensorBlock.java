package com.hbm.block;

import com.hbm.blockentity.RadiationSensorBlockEntity;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmSoundEvents;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Gives a redstone signal according to the radiation of the chunk; a comparator reads the dose it has received so far. */
public final class RadiationSensorBlock extends BaseEntityBlock {
    public static final MapCodec<RadiationSensorBlock> CODEC = simpleCodec(RadiationSensorBlock::new);

    public RadiationSensorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<RadiationSensorBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RadiationSensorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide ? null : createTickerHelper(blockEntityType, HbmBlockEntityTypes.RADSENSOR.get(), RadiationSensorBlockEntity::tick);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    /** Not downwards, which is where the signal that resets it comes from. */
    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return direction != Direction.UP && level.getBlockEntity(pos) instanceof RadiationSensorBlockEntity sensor ? sensor.rateSignal() : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof RadiationSensorBlockEntity sensor ? sensor.doseSignal() : 0;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof RadiationSensorBlockEntity sensor) {
            level.playSound(null, pos, HbmSoundEvents.ITEM_TECH_BOOP, SoundSource.BLOCKS, 1.0F, 1.0F);
            sensor.report(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("desc.block.radsensor"));
    }
}
