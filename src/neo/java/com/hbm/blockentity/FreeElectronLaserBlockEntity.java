package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.block.SilexBlock;
import com.hbm.item.LaserCrystalItem;
import com.hbm.machine.Wavelength;
import com.hbm.menu.FreeElectronLaserMenu;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

/** Shoots a beam from its front, through any SILEX in the way and at whatever comes behind. The crystal decides what kind. */
public final class FreeElectronLaserBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_CRYSTAL = 1;
    public static final int SLOT_COUNT = 2;
    public static final int MAX_POWER = 2_000_000_000;
    public static final int RANGE = 24;
    /** Menu option bits. */
    public static final int OPTION_ON = 1;
    public static final int OPTION_TARGET = 2;

    private static final int BASE_CONSUMPTION = 1_000;
    /** The first block in front of the machine, counted from its origin. */
    private static final int FIRST_BLOCK = 3;
    /** Any closer, the beam destroys the SILEX. */
    private static final int MIN_SILEX_DISTANCE = 5;

    private boolean on;
    private boolean hasTarget;
    private Wavelength wavelength = Wavelength.NONE;
    private int distance = RANGE;

    public FreeElectronLaserBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_FEL.get(), pos, blockState, SLOT_COUNT, MAX_POWER);
    }

    public void toggle() {
        on = !on;
        setChanged();
    }

    /** What the beam is made of; {@link Wavelength#NONE} while there is none. */
    public Wavelength getBeam() {
        return isActive() ? wavelength : Wavelength.NONE;
    }

    /** How far the beam gets, counted from the origin. */
    public int getDistance() {
        return distance;
    }

    @Override
    protected int option() {
        return (on ? OPTION_ON : 0) | (hasTarget ? OPTION_TARGET : 0);
    }

    public static int consumption(Wavelength wavelength) {
        return BASE_CONSUMPTION << 2 * wavelength.ordinal();
    }

    @Override
    public void serverTick() {
        chargeFromBatterySlot(SLOT_BATTERY);
        Wavelength oldWavelength = wavelength;
        int oldDistance = distance;
        wavelength = on ? LaserCrystalItem.wavelengthOf(items.get(SLOT_CRYSTAL)) : Wavelength.NONE;
        hasTarget = false;
        boolean shining = false;
        if (wavelength != Wavelength.NONE) {
            shining = energyStorage.getEnergyStored() >= consumption(wavelength);
            // A beam that breaks off takes the rest of the charge with it.
            energyStorage.consumeEnergy(shining ? consumption(wavelength) : energyStorage.getEnergyStored());
        }
        if (shining) {
            hitEntities();
            shine();
        }
        boolean changed = wavelength != oldWavelength || distance != oldDistance;
        if (isActive() != shining) {
            setActive(shining);
        } else if (changed) {
            syncToClients();
        }
    }

    private Direction facing() {
        return getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
    }

    private void hitEntities() {
        BlockPos from = worldPosition.above();
        AABB beam = AABB.encapsulatingFullBlocks(from.relative(facing(), FIRST_BLOCK), from.relative(facing(), Math.max(distance - 1, FIRST_BLOCK))).deflate(0.2D);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, beam)) {
            switch (wavelength) {
                case MICRO -> living.igniteForSeconds(2.0F);
                case INFRARED -> living.igniteForSeconds(4.0F);
                case VISIBLE -> living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, MobEffectInstance.INFINITE_DURATION));
                case ULTRAVIOLET -> {
                    living.igniteForSeconds(10.0F);
                    irradiate(living, 0.025F);
                }
                case XRAY -> irradiate(living, 1.0F);
                case GAMMA -> {
                    irradiate(living, 1_000.0F);
                    if (level.random.nextInt(100) == 0) {
                        living.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 1_800, 4, false, false));
                        living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1_800, 6, false, false));
                        living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1_800, 6, false, false));
                        living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1_800, 6, false, false));
                        living.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, 1_800, 4, false, false));
                    }
                }
                case DIGAMMA -> irradiate(living, 21_000.0F);
                default -> {
                }
            }
        }
    }

    /** No protection helps against a beam that is this narrow. */
    private static void irradiate(LivingEntity living, float rads) {
        HbmAttachmentAccess.living(living).increaseRads(rads);
    }

    /** Follows the beam until something stops it. */
    private void shine() {
        distance = RANGE;
        BlockPos lastSilex = null;
        boolean touching = false;
        for (int i = FIRST_BLOCK; i < RANGE; i++) {
            BlockPos pos = worldPosition.above().relative(facing(), i);
            if (!level.isLoaded(pos)) {
                distance = i;
                return;
            }
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof SilexBlock block) {
                BlockPos origin = block.originOf(state, pos);
                if (!origin.equals(lastSilex)) {
                    SilexBlockEntity silex = touching || i < MIN_SILEX_DISTANCE ? null : silexAt(block, state, pos);
                    if (silex == null) {
                        level.destroyBlock(pos, true);
                        continue;
                    }
                    silex.illuminate(wavelength);
                    hasTarget = true;
                    lastSilex = origin;
                }
                touching = true;
                continue;
            }
            touching = false;
            if (!isTransparent(state) && !burnThrough(pos, state)) {
                distance = i;
                return;
            }
        }
    }

    /** Null if it stands crosswise. */
    @Nullable
    private SilexBlockEntity silexAt(SilexBlock block, BlockState state, BlockPos pos) {
        return state.getValue(AbstractMultiblockMachineBlock.FACING).getAxis() == facing().getAxis()
            && block.machineAt(level, state, pos) instanceof SilexBlockEntity silex ? silex : null;
    }

    @SuppressWarnings("deprecation")
    private static boolean isTransparent(BlockState state) {
        return !state.blocksMotion() || state.is(BlockTags.LEAVES) || state.is(BlockTags.IMPERMEABLE) || state.is(Tags.Blocks.GLASS_BLOCKS) || state.is(Tags.Blocks.GLASS_PANES);
    }

    /** Returns whether the block is gone afterwards. */
    private boolean burnThrough(BlockPos pos, BlockState state) {
        float resistance = state.getBlock().getExplosionResistance();
        boolean burns = state.getDestroySpeed(level, pos) >= 0.0F && switch (wavelength) {
            case VISIBLE -> resistance < 10.0F && level.random.nextInt(40) == 0;
            case ULTRAVIOLET -> resistance < 100.0F && level.random.nextInt(20) == 0;
            case XRAY -> resistance < 1_000.0F && level.random.nextInt(10) == 0;
            case GAMMA -> resistance < 3_000.0F && level.random.nextInt(5) == 0;
            case DIGAMMA -> true;
            default -> false;
        };
        if (!burns) {
            return false;
        }
        level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.setBlockAndUpdate(pos, BaseFireBlock.getState(level, pos));
        BlockPos below = pos.below();
        if (wavelength == Wavelength.DIGAMMA && !level.isEmptyBlock(below) && level.getBlockState(below).getDestroySpeed(level, below) >= 0.0F) {
            level.setBlockAndUpdate(below, HbmBlocks.ASH_DIGAMMA.get().defaultBlockState());
        }
        return true;
    }

    @Override
    protected boolean canInsert(int slot) {
        return true;
    }

    @Override
    protected boolean canExtract(int slot) {
        return false;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_BATTERY ? HbmEnergyHelper.canDischargeIntoMachine(stack) : LaserCrystalItem.wavelengthOf(stack) != Wavelength.NONE;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineFEL");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new FreeElectronLaserMenu(containerId, inventory, this, menuData);
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putString("wavelength", wavelength.getSerializedName());
        tag.putInt("distance", distance);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        saveClientData(tag, registries);
        tag.putBoolean("on", on);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        wavelength = Wavelength.CODEC.byName(tag.getString("wavelength"), Wavelength.NONE);
        distance = tag.contains("distance") ? tag.getInt("distance") : RANGE;
        on = tag.getBoolean("on");
    }
}
