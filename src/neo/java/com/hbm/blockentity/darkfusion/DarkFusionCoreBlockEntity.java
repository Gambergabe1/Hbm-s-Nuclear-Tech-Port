package com.hbm.blockentity.darkfusion;

import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.darkfusion.DarkFusionCatalyst;
import com.hbm.darkfusion.DarkFusionCore;
import com.hbm.darkfusion.DarkFusionFuel;
import com.hbm.entity.effect.EnergySphereEntity;
import com.hbm.menu.LongData;
import com.hbm.menu.darkfusion.DarkFusionCoreMenu;
import com.hbm.registry.HbmAdvancements;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

/**
 * Multiplies the sparks that emitters fire through it. Injectors bring it two fuels, and stabilizers keep a field around it:
 * if the heat is stronger than the field for a second, the core breaks out.
 */
public final class DarkFusionCoreBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_FIRST_CATALYST = 0;
    public static final int SLOT_CORE = 1;
    public static final int SLOT_SECOND_CATALYST = 2;
    public static final int SLOT_COUNT = 3;
    public static final int TANK_CAPACITY = 128_000;

    private static final double SPARKS_PER_HEAT = 10_000.0D;
    private static final int TICKS_TO_BREAKOUT = 20;
    private static final int MIN_BLAST_RADIUS = 50;
    private static final int MAX_BLAST_RADIUS = 1_000;
    /** How many times farther than it kills the core burns those who wear no protection. */
    private static final int BURN_RANGE = 4;
    private static final float BURN_DAMAGE = 100.0F;
    private static final float CORE_DAMAGE = 1_000.0F;
    private static final float FIRE_SECONDS = 3.0F;
    /** Clients hear of a new size of the glow in steps. */
    private static final float SIZE_STEP = 0.05F;
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private final List<HbmFluidTank> tanks = Stream.generate(() -> new HbmFluidTank(TANK_CAPACITY).setChangeListener(this::setChanged)).limit(2).toList();
    /** What has come together since the last tick. */
    private int heat;
    private int field;
    private int shownHeat;
    private int shownField;
    private int overheated;
    private float glowSize;
    private int glowColor;

    public DarkFusionCoreBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.DFC_CORE.get(), pos, blockState, SLOT_COUNT, 0);
    }

    @Override
    protected List<HbmFluidTank> tanks() {
        return tanks;
    }

    /** Zero while nothing is being fused. */
    public float getGlowSize() {
        return glowSize;
    }

    public int getGlowColor() {
        return glowColor;
    }

    @Nullable
    private DarkFusionCatalyst catalysts() {
        DarkFusionCatalyst first = DarkFusionCatalyst.of(items.get(SLOT_FIRST_CATALYST));
        DarkFusionCatalyst second = DarkFusionCatalyst.of(items.get(SLOT_SECOND_CATALYST));
        return first == null || second == null ? null : first.with(second);
    }

    /** Fires sparks through the core and returns how many come out on the other side. */
    public long fuse(long sparks) {
        DarkFusionCatalyst catalysts = catalysts();
        DarkFusionCore core = DarkFusionCore.of(items.get(SLOT_CORE));
        DarkFusionFuel first = DarkFusionFuel.of(tanks.get(0).getFluid());
        DarkFusionFuel second = DarkFusionFuel.of(tanks.get(1).getFluid());
        if (catalysts == null || core == null || first == null || second == null) {
            return sparks;
        }
        int demand = (int) (core.fuel() * (int) Math.sqrt(sparks) * catalysts.fuel());
        if (tanks.stream().anyMatch(tank -> tank.getFluidAmount() < demand)) {
            return sparks;
        }
        tanks.forEach(tank -> tank.drain(demand, IFluidHandler.FluidAction.EXECUTE));
        heat = (int) Math.min(Integer.MAX_VALUE, heat + (long) (core.heat() * catalysts.heat() * Math.ceil(sparks / SPARKS_PER_HEAT)));
        double fused = (double) catalysts.power() * sparks * core.power() * first.efficiency() * second.efficiency();
        long result = Math.max(0L, (long) Math.min(fused, Long.MAX_VALUE / 2) + catalysts.powerBonus());
        if (result > 0L) {
            heat = Math.max(heat, 1);
        }
        return result;
    }

    public void strengthenField(int strength) {
        field = (int) Math.min(Integer.MAX_VALUE, (long) field + strength);
    }

    /** Takes as much of an injector's fluid as fits. The two tanks never hold the same one. */
    public void injectFuel(HbmFluidTank source) {
        FluidStack fuel = source.getFluid();
        if (fuel.isEmpty()) {
            return;
        }
        tanks.stream().filter(tank -> FluidStack.isSameFluidSameComponents(tank.getFluid(), fuel)).findFirst()
            .or(() -> tanks.stream().filter(HbmFluidTank::isEmpty).findFirst())
            .ifPresent(tank -> source.drain(tank.fill(fuel.copy(), IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE));
    }

    private int fill() {
        return tanks.stream().mapToInt(HbmFluidTank::getFluidAmount).sum();
    }

    @Override
    public void serverTick() {
        if (heat > 0 && heat >= field) {
            if (++overheated > TICKS_TO_BREAKOUT) {
                breakOut((ServerLevel) level);
                return;
            }
        } else if (overheated > 0) {
            overheated--;
        }
        if (heat > 0) {
            burnSurroundings((ServerLevel) level);
        }
        updateGlow();
        shownHeat = heat;
        shownField = field;
        heat = 0;
        field = 0;
    }

    private void updateGlow() {
        float size = heat == 0 ? 0.0F : SIZE_STEP * Math.round((Math.log(heat + 1.0D) * fill() / (2.0D * TANK_CAPACITY) + 0.5D) / SIZE_STEP);
        DarkFusionCatalyst catalysts = catalysts();
        int color = catalysts == null ? 0 : catalysts.color();
        if (size != glowSize || color != glowColor) {
            glowSize = size;
            glowColor = color;
            syncToClients();
        }
    }

    private void breakOut(ServerLevel serverLevel) {
        int radius = (int) Mth.clamp((long) fill() * heat * 10L / (2L * TANK_CAPACITY), MIN_BLAST_RADIUS, MAX_BLAST_RADIUS);
        Vec3 center = Vec3.atCenterOf(worldPosition);
        clearContent();
        serverLevel.removeBlock(worldPosition, false);
        serverLevel.playSound(null, worldPosition, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 100_000.0F, 1.0F);
        EnergySphereEntity.detonate(serverLevel, center, radius, false);
    }

    private void burnSurroundings(ServerLevel serverLevel) {
        double reach = (int) Math.log(heat) * 1.25D + 0.5D;
        Vec3 center = Vec3.atCenterOf(worldPosition);
        for (Entity entity : serverLevel.getEntities((Entity) null, new AABB(center, center).inflate(reach * BURN_RANGE), EntitySelector.NO_SPECTATORS)) {
            double distance = entity.getBoundingBox().getCenter().distanceTo(center);
            if (distance <= reach && !isProtected(entity, HbmTags.HEAVY_CORE_PROTECTION)) {
                burn(serverLevel, entity, HbmDamageTypes.SINGULARITY, heat * CORE_DAMAGE);
            } else if (distance <= reach * BURN_RANGE && !isProtected(entity, HbmTags.CORE_PROTECTION) && isInSight(serverLevel, entity, center)) {
                burn(serverLevel, entity, HbmDamageTypes.CORE_RADIATION, heat * BURN_DAMAGE);
            }
        }
    }

    private static void burn(ServerLevel serverLevel, Entity entity, ResourceKey<DamageType> type, float damage) {
        entity.hurt(serverLevel.damageSources().source(type), damage);
        entity.igniteForSeconds(FIRE_SECONDS);
        if (entity instanceof ServerPlayer player) {
            HbmAdvancements.award(player, "progress_dfc");
        }
    }

    /** Only a full suit helps. */
    private static boolean isProtected(Entity entity, TagKey<Item> armor) {
        if (!(entity instanceof LivingEntity living)) {
            return false;
        }
        for (EquipmentSlot slot : ARMOR) {
            if (!living.getItemBySlot(slot).is(armor)) {
                return false;
            }
        }
        return true;
    }

    private boolean isInSight(ServerLevel serverLevel, Entity entity, Vec3 center) {
        BlockHitResult hit = serverLevel.clip(new ClipContext(entity.getEyePosition(), center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(worldPosition);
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
        return slot == SLOT_CORE ? DarkFusionCore.of(stack) != null : DarkFusionCatalyst.of(stack) != null;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.dfcCore");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new DarkFusionCoreMenu(containerId, inventory, this, menuData, LongData.sending(() -> shownHeat, () -> shownField, () -> glowColor));
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putFloat("glow_size", glowSize);
        tag.putInt("glow_color", glowColor);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("overheated", overheated);
        for (int i = 0; i < tanks.size(); i++) {
            tag.put("fuel" + i, tanks.get(i).save(registries, new CompoundTag()));
        }
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        glowSize = tag.getFloat("glow_size");
        glowColor = tag.getInt("glow_color");
        overheated = tag.getInt("overheated");
        for (int i = 0; i < tanks.size(); i++) {
            tanks.get(i).load(registries, tag.getCompound("fuel" + i));
        }
    }
}
