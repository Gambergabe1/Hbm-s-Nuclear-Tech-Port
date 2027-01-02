package com.hbm.blockentity.collider;

import com.hbm.block.ColliderCoreBlock;
import com.hbm.blockentity.AbstractPoweredMachineBlockEntity;
import com.hbm.collider.AcceleratedParticle;
import com.hbm.collider.ColliderState;
import com.hbm.menu.ColliderMenu;
import com.hbm.menu.LongData;
import com.hbm.recipe.ParticleCollisionRecipe;
import com.hbm.registry.HbmAdvancements;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmParticleTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/** Where a particle accelerator shoots off its particles and, if it is a circular one, catches them again. */
public final class ColliderCoreBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_FIRST_INPUT = 1;
    public static final int SLOT_SECOND_INPUT = 2;
    public static final int SLOT_FIRST_OUTPUT = 3;
    public static final int SLOT_SECOND_OUTPUT = 4;
    public static final int SLOT_COUNT = 5;
    public static final int CAPACITY = 10_000_000;
    public static final int FLAG_ON = 1;
    public static final int FLAG_LINEAR = 2;
    public static final int FLAG_HOPPER = 4;

    private static final int ENERGY_PER_SHOT = CAPACITY / 4 * 3;
    private static final int PLUG_DISTANCE = 2;
    private static final int DELAY_SUCCESS = 20;
    private static final int DELAY_NO_RESULT = 60;
    private static final int DELAY_ERROR = 100;
    private static final float BLAST_STRENGTH = 10.0F;
    private static final float SOUND_VOLUME = 2.0F;
    private static final Vec3 AWARD_RANGE = new Vec3(128.0D, 50.0D, 128.0D);

    private int flags;
    private int delay;
    private ColliderState state = ColliderState.IDLE;
    @Nullable
    private AcceleratedParticle particle;
    /** How the last run ended. */
    private ColliderState lastState = ColliderState.IDLE;
    private long lastMomentum;
    private BlockPos lastPos = BlockPos.ZERO;

    public ColliderCoreBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.HADRON_CORE.get(), pos, blockState, SLOT_COUNT, CAPACITY);
    }

    public void toggle(int flag) {
        flags ^= flag;
        setChanged();
    }

    private boolean is(int flag) {
        return (flags & flag) != 0;
    }

    @Override
    protected int option() {
        return flags;
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot == SLOT_FIRST_INPUT || slot == SLOT_SECOND_INPUT;
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_FIRST_OUTPUT || slot == SLOT_SECOND_OUTPUT;
    }

    @Override
    public void serverTick() {
        chargeFromBatterySlot(SLOT_BATTERY);
        drawPower();
        if (particle != null) {
            moveParticle((ServerLevel) level, particle);
        } else if (delay > 0) {
            delay--;
        } else if (canShoot()) {
            particle = new AcceleratedParticle(
                removeItem(SLOT_FIRST_INPUT, 1), removeItem(SLOT_SECOND_INPUT, 1),
                worldPosition, getBlockState().getValue(ColliderCoreBlock.FACING)
            );
            energyStorage.consumeEnergy(ENERGY_PER_SHOT);
            state = ColliderState.PROGRESS;
        } else {
            state = ColliderState.IDLE;
        }
        setActive(particle != null);
    }

    /** Takes power from the plugs in the plating around it. */
    private void drawPower() {
        for (Direction side : Direction.values()) {
            int missing = energyStorage.getMaxEnergyStored() - energyStorage.getEnergyStored();
            BlockPos pos = worldPosition.relative(side, PLUG_DISTANCE);
            if (missing > 0 && level.isLoaded(pos) && level.getBlockEntity(pos) instanceof ColliderPlugBlockEntity plug) {
                energyStorage.setEnergyStored(energyStorage.getEnergyStored() + plug.take(missing));
            }
        }
    }

    private boolean canShoot() {
        ItemStack first = items.get(SLOT_FIRST_INPUT);
        ItemStack second = items.get(SLOT_SECOND_INPUT);
        int needed = is(FLAG_HOPPER) ? 2 : 1;
        return is(FLAG_ON) && energyStorage.getEnergyStored() >= ENERGY_PER_SHOT && first.getCount() >= needed && second.getCount() >= needed
            && ParticleCollisionRecipe.find(level, first, second).stream().allMatch(this::hasRoomFor);
    }

    private boolean hasRoomFor(ParticleCollisionRecipe recipe) {
        return hasRoomFor(SLOT_FIRST_OUTPUT, recipe.result(0)) && hasRoomFor(SLOT_SECOND_OUTPUT, recipe.result(1));
    }

    private boolean hasRoomFor(int slot, ItemStack result) {
        ItemStack present = items.get(slot);
        return present.isEmpty() || result.isEmpty()
            || ItemStack.isSameItemSameComponents(present, result) && present.getCount() + result.getCount() <= present.getMaxStackSize();
    }

    private void moveParticle(ServerLevel level, AcceleratedParticle particle) {
        if (!particle.canMove(level)) {
            return;
        }
        setChanged();
        ColliderState next = particle.move(level, is(FLAG_LINEAR));
        Vec3 pos = Vec3.atCenterOf(particle.pos());
        // A linear accelerator ends where the particle would be seen.
        if (next == ColliderState.ANALYSIS || next == ColliderState.SUCCESS && is(FLAG_LINEAR)) {
            level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.BLOCKS, SOUND_VOLUME, 2.0F);
            level.sendParticles(HbmParticleTypes.COLLISION.get(), pos.x, pos.y, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (next == ColliderState.ANALYSIS) {
            state = next;
        } else if (next == ColliderState.SUCCESS) {
            ColliderState result = collide(level, particle);
            boolean success = result == ColliderState.SUCCESS;
            level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, SOUND_VOLUME, success ? 1.0F : 0.5F);
            finish(result, success ? DELAY_SUCCESS : DELAY_NO_RESULT);
        } else if (next.isError()) {
            finish(next, DELAY_ERROR);
            level.explode(null, pos.x, pos.y, pos.z, BLAST_STRENGTH, Level.ExplosionInteraction.NONE);
        }
    }

    private void finish(ColliderState result, int delay) {
        state = result;
        lastState = result;
        lastMomentum = particle.momentum();
        lastPos = particle.pos();
        particle = null;
        this.delay = delay;
    }

    /** Puts what the particle has become into the slots, and returns whether it has become anything. */
    private ColliderState collide(ServerLevel level, AcceleratedParticle particle) {
        List<ParticleCollisionRecipe> recipes = ParticleCollisionRecipe.find(level, particle.first(), particle.second());
        if (recipes.isEmpty()) {
            return ColliderState.NORESULT_WRONG_INGREDIENT;
        }
        List<ParticleCollisionRecipe> inThisMode = recipes.stream().filter(recipe -> recipe.linear() == is(FLAG_LINEAR)).toList();
        if (inThisMode.isEmpty()) {
            return ColliderState.NORESULT_WRONG_MODE;
        }
        ParticleCollisionRecipe recipe = inThisMode.stream().filter(candidate -> candidate.momentum() <= particle.momentum())
            .max(Comparator.comparingInt(ParticleCollisionRecipe::momentum)).orElse(null);
        if (recipe == null) {
            return ColliderState.NORESULT_TOO_SLOW;
        }
        store(SLOT_FIRST_OUTPUT, recipe.result(0));
        store(SLOT_SECOND_OUTPUT, recipe.result(1));
        if (recipe.results().stream().anyMatch(result -> result.is(HbmItems.PARTICLE_DIGAMMA))) {
            HbmAdvancements.awardNearby(level, new AABB(worldPosition).inflate(AWARD_RANGE.x, AWARD_RANGE.y, AWARD_RANGE.z), "achomega12");
        }
        return ColliderState.SUCCESS;
    }

    /** What has no room because somebody filled the slot in the meantime falls out. */
    private void store(int slot, ItemStack result) {
        if (!hasRoomFor(slot, result)) {
            Block.popResource(level, worldPosition, result.copy());
        } else if (items.get(slot).isEmpty()) {
            items.set(slot, result.copy());
        } else {
            items.get(slot).grow(result.getCount());
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.hadron");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ColliderMenu(containerId, inventory, this, menuData, LongData.sending(
            () -> state.ordinal(), () -> lastState.ordinal(), () -> lastMomentum, () -> lastPos.asLong()
        ));
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("flags", flags);
        tag.putInt("delay", delay);
        tag.putInt("state", state.ordinal());
        tag.putInt("last_state", lastState.ordinal());
        tag.putLong("last_momentum", lastMomentum);
        tag.putLong("last_pos", lastPos.asLong());
        if (particle != null) {
            tag.put("particle", particle.save(registries));
        }
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadTankData(tag, registries);
        flags = tag.getInt("flags");
        delay = tag.getInt("delay");
        state = ColliderState.byId(tag.getInt("state"));
        lastState = ColliderState.byId(tag.getInt("last_state"));
        lastMomentum = tag.getLong("last_momentum");
        lastPos = BlockPos.of(tag.getLong("last_pos"));
        particle = tag.contains("particle") ? AcceleratedParticle.load(registries, tag.getCompound("particle")) : null;
    }
}
