package com.hbm.blockentity.rbmk;

import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.config.RBMKConfig;
import com.hbm.config.RadiationConfig;
import com.hbm.item.rbmk.RBMKFuelRodItem;
import com.hbm.menu.rbmk.RBMKFuelRodMenu;
import com.hbm.rbmk.NeutronType;
import com.hbm.rbmk.RBMKFuel;
import com.hbm.rbmk.RBMKFuelState;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmRBMKBlocks;
import com.hbm.registry.HbmRBMKItems;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Burns a fuel rod with the flux it received since the last tick and sends the result to the four sides.
 * Ported from the 1.12.2 TileEntityRBMKRod.
 */
public class RBMKFuelRodBlockEntity extends AbstractRBMKBlockEntity implements Container, MenuProvider {
    private static final int LEAK_INTERVAL = 20;

    private ItemStack rod = ItemStack.EMPTY;
    private double fluxFast;
    private double fluxSlow;
    private double fluxOut;
    /** Radiation that escaped the reactor since it was last applied to nearby entities. */
    private double leakedRadiation;

    public RBMKFuelRodBlockEntity(BlockPos pos, BlockState state) {
        super(HbmRBMKBlocks.RBMK_ROD_BE.get(), pos, state);
    }

    public boolean hasFuel() {
        return rod.getItem() instanceof RBMKFuelRodItem;
    }

    boolean holdsDigammaFuel() {
        return rod.is(HbmRBMKItems.RBMK_FUEL_DRX);
    }

    public double getFluxOut() {
        return fluxOut;
    }

    public void receiveFlux(NeutronType type, double flux) {
        if (type == NeutronType.SLOW) {
            fluxSlow += flux;
        } else {
            fluxFast += flux;
        }
    }

    @Override
    public void serverTick() {
        if (!(rod.getItem() instanceof RBMKFuelRodItem item)) {
            fluxFast = 0.0D;
            fluxSlow = 0.0D;
            fluxOut = 0.0D;
            super.serverTick();
            applyLeakedRadiation();
            return;
        }

        RBMKFuel fuel = item.fuel();
        RBMKFuel.BurnResult burned = fuel.burn(item.state(rod), fuel.usableFlux(fluxFast, fluxSlow));
        RBMKFuel.HeatResult heated = fuel.provideHeat(fuel.diffuseHeat(burned.state()), heat);
        RBMKFuelState state = heated.state();
        RBMKFuelRodItem.setState(rod, state);
        fluxOut = burned.outFlux();
        heat += heated.heat();

        double received = fluxFast + fluxSlow;
        leakedRadiation += received * 0.05D * (hasLid() ? state.meltdown() * 0.01D : 1.0D);

        super.serverTick();
        // Cleared before spreading, so that what reflectors send back counts for the next tick.
        fluxFast = 0.0D;
        fluxSlow = 0.0D;

        if (heat > maxHeat()) {
            meltdown();
            return;
        }
        if (fluxOut > 0.0D) {
            spreadFlux(isModerated() ? NeutronType.SLOW : fuel.splitsInto());
        }
        applyLeakedRadiation();
    }

    private void spreadFlux(NeutronType emitted) {
        int range = RBMKConfig.fluxRange();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            NeutronType type = emitted;
            double flux = fluxOut;
            for (int distance = 1; distance <= range && flux > 0.0D; distance++) {
                BlockPos pos = worldPosition.relative(direction, distance);
                AbstractRBMKBlockEntity column = columnAt(pos);
                if (column == null) {
                    leakFlux(pos, flux);
                    break;
                }

                if (!column.hasLid()) {
                    leakedRadiation += flux * 0.05D;
                }
                if (column.isModerated()) {
                    type = NeutronType.SLOW;
                }
                flux *= Math.clamp(column.fluxPermeability(), 0.0D, 1.0D);
                if (flux <= 0.0D) {
                    break;
                }

                if (column instanceof RBMKFuelRodBlockEntity other && other.hasFuel()) {
                    other.receiveFlux(type, flux);
                    break;
                }
                if (column instanceof RBMKOutgasserBlockEntity outgasser) {
                    outgasser.receiveFlux(type, flux);
                    break;
                }
                if (column.columnType() == RBMKColumnType.REFLECTOR) {
                    receiveFlux(isModerated() ? NeutronType.SLOW : type, flux);
                    break;
                }
                if (column.columnType() == RBMKColumnType.ABSORBER) {
                    break;
                }
            }
        }
    }

    /** Flux leaving the reactor is harmless only where solid blocks cover the full height of the column. */
    private void leakFlux(BlockPos pos, double flux) {
        if (level == null || !level.isLoaded(pos)) {
            return;
        }
        int open = 0;
        for (int part = 0; part < RBMKColumnBlock.HEIGHT; part++) {
            BlockPos checked = pos.above(part);
            if (!level.getBlockState(checked).isSolidRender(level, checked)) {
                open++;
            }
        }
        leakedRadiation += flux * 0.05D * open / RBMKColumnBlock.HEIGHT;
    }

    private void applyLeakedRadiation() {
        if (!(level instanceof ServerLevel serverLevel) || level.getGameTime() % LEAK_INTERVAL != 0L) {
            return;
        }
        double rads = leakedRadiation * RadiationConfig.rbmkRadiationMultiplier();
        leakedRadiation = 0.0D;
        if (rads > 0.0D && RadiationConfig.rbmkRadiationEnabled()) {
            HbmEffectUtil.radiate(
                serverLevel,
                worldPosition.above(RBMKColumnBlock.HEIGHT).getCenter(),
                RadiationConfig.rbmkRadiationRange(),
                (float) rads,
                0.0F
            );
        }
    }

    @Override
    protected void onMelt(ServerLevel level, int reduce) {
        boolean hadFuel = hasFuel();
        rod = ItemStack.EMPTY;
        if (hadFuel) {
            meltToCorium(level, reduce);
            launchDebris(level, HbmItems.DEBRIS_FUEL, 1 + level.random.nextInt(RBMKColumnBlock.HEIGHT));
        } else {
            meltToDebris(level, reduce);
        }
        launchDebris(level, HbmItems.DEBRIS_METAL, 1);
        launchLid(level);
    }

    @Override
    public void writeConsoleData(CompoundTag tag) {
        tag.putDouble("flux", fluxOut);
        if (rod.getItem() instanceof RBMKFuelRodItem item) {
            RBMKFuelState state = item.state(rod);
            tag.putString("rod_name", rod.getDescriptionId());
            tag.putDouble("enrichment", item.fuel().enrichment(state));
            tag.putDouble("xenon", state.xenon());
            tag.putDouble("c_heat", state.hullHeat());
            tag.putDouble("c_core_heat", state.coreHeat());
            tag.putDouble("c_max_heat", item.fuel().meltingPoint());
            tag.putDouble("meltdown", state.meltdown());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        rod = ItemStack.parseOptional(registries, tag.getCompound("rod"));
        fluxFast = tag.getDouble("flux_fast");
        fluxSlow = tag.getDouble("flux_slow");
        fluxOut = tag.getDouble("flux_out");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("rod", rod.saveOptional(registries));
        tag.putDouble("flux_fast", fluxFast);
        tag.putDouble("flux_slow", fluxSlow);
        tag.putDouble("flux_out", fluxOut);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.rbmkRod");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new RBMKFuelRodMenu(containerId, inventory, this);
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return rod.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot == 0 ? rod : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot != 0 || amount <= 0 || rod.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = rod.split(amount);
        setChanged();
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot != 0) {
            return ItemStack.EMPTY;
        }
        ItemStack removed = rod;
        rod = ItemStack.EMPTY;
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot == 0) {
            rod = stack;
            rod.limitSize(getMaxStackSize(stack));
            setChanged();
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.getItem() instanceof RBMKFuelRodItem;
    }

    /** A rod whose hull has started to fail is stuck for automation. */
    public boolean canExtract() {
        return !(rod.getItem() instanceof RBMKFuelRodItem item) || item.state(rod).meltdown() <= 0.0D;
    }

    @Override
    public boolean canTakeItem(Container target, int slot, ItemStack stack) {
        return canExtract();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player, RBMKColumnBlock.HEIGHT + 4.0F);
    }

    @Override
    public void clearContent() {
        rod = ItemStack.EMPTY;
        setChanged();
    }
}
