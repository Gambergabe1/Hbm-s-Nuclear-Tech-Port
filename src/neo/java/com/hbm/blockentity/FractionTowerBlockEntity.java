package com.hbm.blockentity;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.block.FractionTowerBlock;
import com.hbm.machine.MachinePort;
import com.hbm.recipe.FluidProcessRecipe;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.List;

/** Towers on top of each other work together: the fluid rises and the fractions come down. */
public final class FractionTowerBlockEntity extends AbstractFluidTowerBlockEntity {
    public FractionTowerBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_FRACTION_TOWER.get(), pos, blockState, FluidProcessRecipe.Kind.FRACTIONING);
    }

    @Override
    protected List<MachinePort> ports() {
        return OilDerrickBlockEntity.SIDE_PORTS;
    }

    @Override
    protected void serverTick() {
        if (level.getBlockEntity(worldPosition.above(FractionTowerBlock.HEIGHT)) instanceof FractionTowerBlockEntity above) {
            move(input, above.input);
            for (int i = 0; i < outputs.size(); i++) {
                move(above.outputs.get(i), outputs.get(i));
            }
        }
        super.serverTick();
    }

    private static void move(HbmFluidTank from, HbmFluidTank to) {
        if (!from.isEmpty()) {
            FluidUtil.tryFluidTransfer(to, from, from.getFluidAmount(), true);
        }
    }

    @Override
    protected void process(FluidProcessRecipe recipe) {
        recipe.run(input, outputs);
    }
}
