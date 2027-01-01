package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.machine.MachinePort;
import com.hbm.recipe.FluidProcessRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Splits fluids without power. It works on whatever it is filled with. */
public abstract class AbstractFluidTowerBlockEntity extends AbstractTankMachineBlockEntity {
    protected static final int TANK_CAPACITY = 4_000;
    private static final int WORK_INTERVAL = 20;
    private static final int PUMP_INTERVAL = 10;

    private final FluidProcessRecipe.Kind kind;
    protected final HbmFluidTank input;

    protected AbstractFluidTowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, FluidProcessRecipe.Kind kind) {
        super(type, pos, blockState);
        this.kind = kind;
        input = new HbmFluidTank(TANK_CAPACITY, fluid -> kind.find(level, fluid) != null).setRemainder(100).setChangeListener(this::onTankChanged);
        inputs.add(input);
        for (int i = 0; i < kind.maxResults; i++) {
            outputs.add(new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::onTankChanged));
        }
    }

    protected abstract List<MachinePort> ports();

    /** Runs the recipe, which has enough fluid and space, as often as the tower does in one second. */
    protected abstract void process(FluidProcessRecipe recipe);

    @Override
    protected void serverTick() {
        if (level.getGameTime() % WORK_INTERVAL == 0) {
            FluidProcessRecipe recipe = kind.find(level, input.getFluid());
            if (recipe != null && canRun(recipe)) {
                process(recipe);
            }
        }
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            outputs.forEach(tank -> MachinePort.pushFluid(level, worldPosition, facing(), ports(), tank));
        }
    }

    protected boolean canRun(FluidProcessRecipe recipe) {
        return recipe.fluid().test(input.getFluid()) && recipe.fits(outputs);
    }
}
