package com.hbm.item;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;

/** Tells what there is to know about a block. */
public class AnalyzerItem extends Item {
    public AnalyzerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide() || context.getPlayer() == null) {
            return InteractionResult.SUCCESS;
        }
        BlockState state = level.getBlockState(context.getClickedPos());
        say(context, "block", state.getBlock().getName(), BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
        state.getValues().forEach((property, value) -> say(context, "state", property.getName(), value.toString()));
        BlockEntity blockEntity = level.getBlockEntity(context.getClickedPos());
        say(context, "block_entity", blockEntity == null ? "-" : BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType()).toString());
        var items = level.getCapability(Capabilities.ItemHandler.BLOCK, context.getClickedPos(), context.getClickedFace());
        if (items != null) {
            say(context, "slots", items.getSlots());
        } else if (blockEntity instanceof Container container) {
            say(context, "slots", container.getContainerSize());
        }
        var energy = level.getCapability(Capabilities.EnergyStorage.BLOCK, context.getClickedPos(), context.getClickedFace());
        if (energy != null) {
            say(context, "energy", energy.getEnergyStored(), energy.getMaxEnergyStored());
        }
        var fluids = level.getCapability(Capabilities.FluidHandler.BLOCK, context.getClickedPos(), context.getClickedFace());
        for (int tank = 0; fluids != null && tank < fluids.getTanks(); tank++) {
            var fluid = fluids.getFluidInTank(tank);
            say(context, "fluid", fluid.isEmpty() ? "-" : fluid.getHoverName(), fluid.getAmount(), fluids.getTankCapacity(tank));
        }
        context.getPlayer().displayClientMessage(Component.literal("----------------------------"), false);
        return InteractionResult.SUCCESS;
    }

    private static void say(UseOnContext context, String key, Object... values) {
        context.getPlayer().displayClientMessage(Component.translatable("item.hbm.analyzer." + key, values), false);
    }
}
