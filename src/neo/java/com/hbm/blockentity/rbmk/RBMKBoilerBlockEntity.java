package com.hbm.blockentity.rbmk;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.config.RBMKConfig;
import com.hbm.menu.rbmk.RBMKBoilerMenu;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmRBMKBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Turns column heat and water into steam. Ported from the 1.12.2 TileEntityRBMKBoiler. */
public class RBMKBoilerBlockEntity extends AbstractRBMKBlockEntity implements MenuProvider {
    public static final int FEED_CAPACITY = 100_000;
    public static final int DATA_COUNT = 5;

    public enum SteamType {
        STEAM(100.0D, 1),
        HOT(300.0D, 10),
        SUPERHOT(450.0D, 100),
        ULTRAHOT(600.0D, 1000);

        /** The column has to be hotter than this to boil water. */
        public final double temperature;
        /** How many times denser than plain steam it is. */
        public final int compression;

        SteamType(double temperature, int compression) {
            this.temperature = temperature;
            this.compression = compression;
        }

        public Fluid fluid() {
            return switch (this) {
                case STEAM -> HbmFluids.STEAM.source().get();
                case HOT -> HbmFluids.HOTSTEAM.source().get();
                case SUPERHOT -> HbmFluids.SUPERHOTSTEAM.source().get();
                case ULTRAHOT -> HbmFluids.ULTRAHOTSTEAM.source().get();
            };
        }

        public int capacity() {
            return 100 * FEED_CAPACITY / compression;
        }

        public static SteamType byIndex(int index) {
            return values()[Mth.clamp(index, 0, values().length - 1)];
        }
    }

    private SteamType steamType = SteamType.STEAM;
    private final HbmFluidTank feed = new HbmFluidTank(FEED_CAPACITY, stack -> stack.is(FluidTags.WATER)).setChangeListener(this::setChanged);
    private final HbmFluidTank steam = new HbmFluidTank(steamType.capacity()).setChangeListener(this::setChanged);

    /** Water goes in, steam comes out. */
    private final IFluidHandler fluidHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? feed.getFluid() : steam.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? feed.getCapacity() : steam.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && feed.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return feed.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return steam.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return steam.drain(maxDrain, action);
        }
    };

    /** Menu values travel as shorts, so the two amounts are split in halves. */
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> feed.getFluidAmount() & 0xFFFF;
                case 1 -> feed.getFluidAmount() >>> 16;
                case 2 -> steam.getFluidAmount() & 0xFFFF;
                case 3 -> steam.getFluidAmount() >>> 16;
                default -> steamType.ordinal();
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public RBMKBoilerBlockEntity(BlockPos pos, BlockState state) {
        super(HbmRBMKBlocks.RBMK_BOILER_BE.get(), pos, state);
    }

    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    public void serverTick() {
        boil();
        if (!steam.isEmpty()) {
            exportSteam();
        }
        super.serverTick();
    }

    private void boil() {
        double available = heat - steamType.temperature;
        if (available <= 0.0D || feed.isEmpty()) {
            return;
        }
        double heatPerWater = RBMKConfig.boilerHeatConsumption();
        int water = (int) Math.min(Math.floor(available / heatPerWater), feed.getFluidAmount());
        if (steamType == SteamType.ULTRAHOT) {
            water = water / 10 * 10;
        }
        if (water <= 0) {
            return;
        }

        int produced = (int) Math.round(water * 100.0D / steamType.compression);
        feed.drain(water, IFluidHandler.FluidAction.EXECUTE);
        // As in 1.12.2, steam that does not fit is vented.
        steam.fill(new FluidStack(steamType.fluid(), produced), IFluidHandler.FluidAction.EXECUTE);
        heat -= water * heatPerWater;
    }

    /** Steam leaves through the top, and around a fluid loader placed up to two blocks below the column. */
    private void exportSteam() {
        push(worldPosition.above(RBMKColumnBlock.HEIGHT), Direction.DOWN);
        for (int depth = 1; depth <= 2; depth++) {
            BlockPos loader = worldPosition.below(depth);
            if (level == null || !level.getBlockState(loader).is(HbmRBMKBlocks.RBMK_LOADER.get())) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                if (direction != Direction.UP || depth == 2) {
                    push(loader.relative(direction), direction.getOpposite());
                }
            }
        }
    }

    private void push(BlockPos pos, Direction side) {
        if (level == null || steam.isEmpty() || !level.isLoaded(pos)) {
            return;
        }
        IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side);
        if (target != null && target != fluidHandler) {
            int accepted = target.fill(steam.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
            steam.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    public SteamType getSteamType() {
        return steamType;
    }

    /** Switches to the next denser steam, converting what is stored. */
    public void cycleSteamType() {
        SteamType next = SteamType.byIndex((steamType.ordinal() + 1) % SteamType.values().length);
        int amount = (int) ((long) steam.getFluidAmount() * steamType.compression / next.compression);
        steamType = next;
        steam.setFluid(FluidStack.EMPTY);
        steam.setCapacityAndClamp(next.capacity());
        if (amount > 0) {
            steam.setFluid(new FluidStack(next.fluid(), Math.min(amount, next.capacity())));
        }
        setChanged();
    }

    public static double permeability(double steamFill, double feedFill) {
        return Math.min(1.0D, 2.0D * steamFill + 0.5D * feedFill);
    }

    /** Steam lets four times as much flux through as water. A completely empty boiler lets none through, as in 1.12.2. */
    @Override
    public double fluxPermeability() {
        return permeability(steam.getFluidAmount() / (double) steam.getCapacity(), feed.getFluidAmount() / (double) FEED_CAPACITY);
    }

    @Override
    public boolean isModerated() {
        return feed.getFluidAmount() > FEED_CAPACITY / 2;
    }

    @Override
    protected void onMelt(ServerLevel level, int reduce) {
        launchDebris(level, HbmItems.DEBRIS_METAL, 1 + level.random.nextInt(2));
        super.onMelt(level, reduce);
    }

    @Override
    public void writeConsoleData(CompoundTag tag) {
        tag.putInt("water", feed.getFluidAmount());
        tag.putInt("max_water", feed.getCapacity());
        tag.putInt("steam", steam.getFluidAmount());
        tag.putInt("max_steam", steam.getCapacity());
        tag.putInt("steam_type", steamType.ordinal());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        steamType = SteamType.byIndex(tag.getInt("steam_type"));
        steam.setCapacityAndClamp(steamType.capacity());
        feed.load(registries, tag.getCompound("feed"));
        steam.load(registries, tag.getCompound("steam"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("steam_type", steamType.ordinal());
        tag.put("feed", feed.save(registries, new CompoundTag()));
        tag.put("steam", steam.save(registries, new CompoundTag()));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.rbmkBoiler");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new RBMKBoilerMenu(containerId, inventory, this, data);
    }
}
