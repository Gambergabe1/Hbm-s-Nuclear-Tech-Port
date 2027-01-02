package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.block.FusionReactorBlock;
import com.hbm.fusion.FusionPlasma;
import com.hbm.fusion.FusionShield;
import com.hbm.machine.MachinePort;
import com.hbm.machine.ShownFluid;
import com.hbm.menu.FusionReactorMenu;
import com.hbm.radiation.ChunkRadiation;
import com.hbm.recipe.ConversionRecipe;
import com.hbm.registry.HbmAdvancements;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Burns the plasma that plasma heaters fire into it, boils water with it and breeds other materials in its blanket.
 * Without power for the magnets, or with a plasma that is too hot for the blanket, it bursts.
 */
public final class FusionReactorBlockEntity extends AbstractPoweredMachineBlockEntity implements ShownFluid.Holder {
    public static final int SLOT_BREED_INPUT = 1;
    public static final int SLOT_BREED_OUTPUT = 2;
    public static final int SLOT_SHIELD = 3;
    public static final int SLOT_BYPRODUCT = 4;
    public static final int SLOT_COUNT = 5;
    public static final int WATER_CAPACITY = 12_800_000;
    public static final int STEAM_CAPACITY = 1_280_000;
    public static final int PLASMA_CAPACITY = 16_000;
    public static final int MAX_POWER = 1_000_000_000;
    /** What {@link #option} tells the menu. */
    public static final int FLAG_ON = 1;
    public static final int FLAG_SHIELDED = 2;

    /** What the magnets take each tick. */
    private static final int CONSUMPTION = 500_000;
    private static final int PLASMA_PER_TICK = 20;
    private static final int WATER_PER_STEAM = 10;
    private static final int BREEDING_TIME = 100;
    private static final int PUMP_INTERVAL = 10;
    private static final float MELTDOWN_RADIATION = 2_000.0F;
    private static final float MELTDOWN_RADIATION_LIMIT = 10_000.0F;
    private static final List<MachinePort> PORTS = List.of(new MachinePort(0, 3, 0, Direction.UP), new MachinePort(0, -3, 0, Direction.DOWN));

    private final HbmFluidTank water = new HbmFluidTank(WATER_CAPACITY, fluid -> fluid.is(FluidTags.WATER)).setChangeListener(this::setChanged);
    private final HbmFluidTank steam = new HbmFluidTank(STEAM_CAPACITY).setChangeListener(this::setChanged);
    private final HbmFluidTank plasma = new HbmFluidTank(PLASMA_CAPACITY, fluid -> FusionPlasma.of(fluid) != null).setChangeListener(this::setChanged);
    private final List<HbmFluidTank> tanks = List.of(water, steam, plasma);
    private final IFluidHandler fluidHandler = new MachineFluidHandler(List.of(water), List.of(steam));
    private final ShownFluid shownPlasma = new ShownFluid();
    private ResourceLocation torusTexture = FusionShield.NO_SHIELD;
    private boolean on;

    public FusionReactorBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.ITER.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
        maxProgress = BREEDING_TIME;
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidHandler;
    }

    @Override
    public ShownFluid getShownFluid() {
        return shownPlasma;
    }

    /** What the torus looks like with the blanket that is in it. */
    public ResourceLocation getTorusTexture() {
        return torusTexture;
    }

    @Override
    protected int option() {
        return (on ? FLAG_ON : 0) | (!plasma.isEmpty() && isShieldStrongEnough() ? FLAG_SHIELDED : 0);
    }

    public void toggle() {
        on = !on;
        setChanged();
    }

    /** Takes plasma from a heater, unless there is another kind in the torus, and returns how much. */
    public int acceptPlasma(FluidStack offered) {
        return on ? plasma.fill(offered, IFluidHandler.FluidAction.EXECUTE) : 0;
    }

    private boolean isShieldStrongEnough() {
        FusionShield shield = FusionShield.of(items.get(SLOT_SHIELD));
        return shield != null && FusionPlasma.temperature(plasma.getFluid()) < shield.maxTemperature();
    }

    @Override
    public void serverTick() {
        chargeFromBatterySlot(SLOT_BATTERY);
        if (!on) {
            plasma.setFluid(FluidStack.EMPTY);
        }
        boolean magnets = on && energyStorage.getEnergyStored() >= CONSUMPTION;
        if (!plasma.isEmpty() && (!magnets || !isShieldStrongEnough())) {
            burst((ServerLevel) level);
            return;
        }
        if (magnets) {
            energyStorage.consumeEnergy(CONSUMPTION);
            burnPlasma();
        }
        breed();
        setActive(magnets);

        FusionShield shield = FusionShield.of(items.get(SLOT_SHIELD));
        ResourceLocation texture = shield == null ? FusionShield.NO_SHIELD : shield.texture();
        if (shownPlasma.update(plasma.getFluid(), PLASMA_CAPACITY) | !texture.equals(torusTexture)) {
            torusTexture = texture;
            syncToClients();
        }
        if (level.getGameTime() % PUMP_INTERVAL == 0) {
            MachinePort.pushFluid(level, worldPosition, getBlockState().getValue(AbstractMultiblockMachineBlock.FACING), PORTS, steam);
        }
    }

    private void burnPlasma() {
        FusionPlasma kind = FusionPlasma.of(plasma.getFluid());
        if (kind == null) {
            return;
        }
        if (kind.byproduct().isPresent() && level.random.nextInt(kind.byproductTime()) == 0) {
            mergeResultIntoSlot(SLOT_BYPRODUCT, kind.byproduct().get());
        }
        wearShield();
        int burned = Math.min(PLASMA_PER_TICK, plasma.getFluidAmount());
        if (kind.steam() > 0) {
            int boiling = Math.min(burned, water.getFluidAmount() / (kind.steam() * WATER_PER_STEAM));
            if (boiling > 0) {
                water.drain(boiling * kind.steam() * WATER_PER_STEAM, IFluidHandler.FluidAction.EXECUTE);
                steam.fill(new FluidStack(HbmFluids.ULTRAHOTSTEAM.source().get(), boiling * kind.steam()), IFluidHandler.FluidAction.EXECUTE);
            }
        }
        plasma.drain(burned, IFluidHandler.FluidAction.EXECUTE);
    }

    /** The reactor shuts itself down when the blanket is worn out. */
    private void wearShield() {
        ItemStack shield = items.get(SLOT_SHIELD);
        if (!shield.isDamageableItem()) {
            return;
        }
        shield.setDamageValue(shield.getDamageValue() + 1);
        if (shield.getDamageValue() >= shield.getMaxDamage()) {
            items.set(SLOT_SHIELD, ItemStack.EMPTY);
            on = false;
            level.playSound(null, worldPosition, HbmSoundEvents.BLOCK_SHUTDOWN, SoundSource.BLOCKS, 5.0F, 1.0F);
        }
    }

    private void breed() {
        ItemStack input = items.get(SLOT_BREED_INPUT);
        FusionPlasma kind = plasma.isEmpty() ? null : FusionPlasma.of(plasma.getFluid());
        ConversionRecipe recipe = kind == null ? null : findBreeding(level, input);
        if (recipe == null || recipe.cost() > kind.breedingLevel() || !canMergeResultIntoSlot(SLOT_BREED_OUTPUT, recipe.result())) {
            progress = 0;
            return;
        }
        if (++progress >= BREEDING_TIME) {
            progress = 0;
            mergeResultIntoSlot(SLOT_BREED_OUTPUT, recipe.result());
            input.shrink(1);
            setChanged();
        }
    }

    @Nullable
    public static ConversionRecipe findBreeding(@Nullable Level level, ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return null;
        }
        SingleRecipeInput input = new SingleRecipeInput(stack);
        return level.getRecipeManager().getRecipeFor(ConversionRecipe.Kind.FUSION_BREEDING.type(), input, level)
            .or(() -> level.getRecipeManager().getRecipeFor(ConversionRecipe.Kind.BREEDING.type(), input, level))
            .map(holder -> holder.value()).orElse(null);
    }

    /** The plasma breaks out: the reactor falls back into its parts, and an explosion tears a hole into the torus. */
    private void burst(ServerLevel serverLevel) {
        Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
        BlockPos core = worldPosition.subtract(FusionReactorBlock.BLUEPRINT.origin());
        plasma.setFluid(FluidStack.EMPTY);
        FusionReactorBlock.BLUEPRINT.takeApart(serverLevel, worldPosition, facing);
        Vec3 point = Vec3.atCenterOf(worldPosition)
            .add(new Vec3(5.5D, serverLevel.random.nextGaussian() * 1.5D, 0.0D).yRot(serverLevel.random.nextFloat() * Mth.TWO_PI));
        serverLevel.explode(null, point.x, point.y, point.z, 2.5F, true, Level.ExplosionInteraction.TNT);
        // left in its place, the core would put an undamaged reactor back together at once
        Block.popResource(serverLevel, core, new ItemStack(HbmBlocks.STRUCT_ITER_CORE.get()));
        ChunkRadiation.increase(serverLevel, worldPosition, MELTDOWN_RADIATION, MELTDOWN_RADIATION_LIMIT);
        HbmAdvancements.awardNearby(serverLevel, new AABB(worldPosition).inflate(50.0D, 10.0D, 50.0D), "achmeltdown");
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot == SLOT_BREED_INPUT || slot == SLOT_SHIELD;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_BREED_OUTPUT || slot == SLOT_BYPRODUCT;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_BREED_INPUT -> findBreeding(level, stack) != null;
            case SLOT_SHIELD -> FusionShield.of(stack) != null;
            default -> false;
        };
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.fusionMultiblock");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new FusionReactorMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        shownPlasma.save(tag, registries);
        tag.putString("torus", torusTexture.toString());
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("on", on);
        tag.put("water", water.save(registries, new CompoundTag()));
        tag.put("steam", steam.save(registries, new CompoundTag()));
        tag.put("plasma", plasma.save(registries, new CompoundTag()));
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        on = tag.getBoolean("on");
        water.load(registries, tag.getCompound("water"));
        steam.load(registries, tag.getCompound("steam"));
        plasma.load(registries, tag.getCompound("plasma"));
        if (tag.contains("torus")) {
            torusTexture = ResourceLocation.parse(tag.getString("torus"));
            shownPlasma.load(tag, registries);
        }
    }
}
