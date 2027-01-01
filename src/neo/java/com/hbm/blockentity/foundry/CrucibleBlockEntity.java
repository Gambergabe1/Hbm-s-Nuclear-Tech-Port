package com.hbm.blockentity.foundry;

import com.hbm.api.block.HeatSource;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.blockentity.AbstractMachineBlockEntity;
import com.hbm.foundry.FoundryMaterial;
import com.hbm.foundry.FoundryUnits;
import com.hbm.foundry.Metal;
import com.hbm.foundry.MetalAcceptor;
import com.hbm.foundry.MetalStorage;
import com.hbm.foundry.MetalStream;
import com.hbm.item.ScrapsItem;
import com.hbm.item.machine.CrucibleTemplateItem;
import com.hbm.menu.CrucibleMenu;
import com.hbm.recipe.CrucibleAlloyingRecipe;
import com.hbm.recipe.FoundryRecipes;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Melts items with the heat from below and alloys them after a template. Alloys pour out of the front, everything that the
 * template has no use for out of the back.
 */
public final class CrucibleBlockEntity extends AbstractMachineBlockEntity implements MetalAcceptor {
    public static final int SLOT_TEMPLATE = 0;
    public static final int SLOT_COUNT = 10;
    public static final int DATA_COUNT = 3;
    public static final int CAPACITY = 16 * FoundryUnits.BLOCK;
    public static final int MAX_HEAT = 100_000;
    /** The heat it takes to melt one item. */
    public static final int MELTING_HEAT = 20_000;
    private static final int MIN_HEAT = MAX_HEAT / 2;
    private static final int POUR_AMOUNT = 3 * FoundryUnits.NUGGET;
    private static final double POUR_RANGE = 6.0D;
    /** From the middle to where the metal falls. */
    private static final double SPOUT_DISTANCE = 1.875D;
    private static final int COLLECT_INTERVAL = 5;
    private static final int SYNC_INTERVAL = 5;

    /** What the alloy is made of, and the alloy itself. */
    private final MetalStorage alloy = new MetalStorage();
    private final MetalStorage waste = new MetalStorage();
    private final MetalStream front = new MetalStream();
    private final MetalStream back = new MetalStream();
    private int heat;
    private int progress;
    private boolean metalsChanged;

    private final IItemHandler itemHandler = new InvWrapper(this) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == SLOT_TEMPLATE ? stack : super.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }
    };
    /** Menu values travel as shorts, so the heat takes two. */
    private final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> heat & 0xFFFF;
                default -> heat >>> 16;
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

    public CrucibleBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.MACHINE_CRUCIBLE.get(), pos, blockState, SLOT_COUNT);
    }

    public MetalStorage alloy() {
        return alloy;
    }

    public MetalStorage waste() {
        return waste;
    }

    public MetalStream frontStream() {
        return front;
    }

    public MetalStream backStream() {
        return back;
    }

    /** How far the metal is above the bottom, in blocks. */
    public float fillLevel() {
        return (alloy.total() + waste.total()) * 0.875F / (2 * CAPACITY);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Nullable
    private CrucibleAlloyingRecipe recipe() {
        return CrucibleTemplateItem.getRecipe(items.get(SLOT_TEMPLATE), level);
    }

    public void tick() {
        CrucibleAlloyingRecipe recipe = recipe();
        pullHeat();
        if (level.getGameTime() % COLLECT_INTERVAL == 0) {
            collectItems();
        }
        burnEntities();
        if (!melt(recipe)) {
            progress = 0;
        }
        if (recipe != null && level.getGameTime() % recipe.interval() == 0) {
            alloy(recipe);
        }
        Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
        pour(waste, facing.getOpposite(), back, material -> true);
        pour(alloy, facing, front, material -> recipe == null || recipe.output(material) > 0);
        setChanged();

        boolean streamsChanged = front.tick() | back.tick();
        if (streamsChanged || metalsChanged && level.getGameTime() % SYNC_INTERVAL == 0) {
            syncToClients();
        }
    }

    private void pullHeat() {
        HeatSource source = HeatSource.below(level, worldPosition);
        int difference = source == null ? 0 : source.getHeatStored() - heat;
        if (difference > 0) {
            int pulled = Math.min((int) Math.ceil(difference * 0.25D), MAX_HEAT - heat);
            source.useUpHeat(pulled);
            heat += pulled;
        } else if (source == null || difference < 0) {
            heat = Math.max(heat - Math.max(heat / 1000, 1), 0);
        }
    }

    private AABB inside(double height) {
        double x = worldPosition.getX();
        double y = worldPosition.getY() + 0.5D;
        double z = worldPosition.getZ();
        return new AABB(x - 0.5D, y, z - 0.5D, x + 1.5D, y + height, z + 1.5D);
    }

    private void collectItems() {
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, inside(0.5D), ItemEntity::isAlive)) {
            ItemStack stack = entity.getItem().copy();
            for (int slot = SLOT_TEMPLATE + 1; slot < SLOT_COUNT && !stack.isEmpty(); slot++) {
                if (items.get(slot).isEmpty() && canMelt(stack)) {
                    items.set(slot, stack.split(1));
                }
            }
            if (stack.isEmpty()) {
                entity.discard();
            } else if (stack.getCount() != entity.getItem().getCount()) {
                entity.setItem(stack);
            }
        }
    }

    private void burnEntities() {
        if (alloy.isEmpty() && waste.isEmpty()) {
            return;
        }
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, inside(fillLevel()))) {
            entity.hurt(level.damageSources().lava(), 5.0F);
            entity.igniteForSeconds(5.0F);
        }
    }

    private boolean melt(@Nullable CrucibleAlloyingRecipe recipe) {
        if (heat < MIN_HEAT) {
            return false;
        }
        int slot = SLOT_TEMPLATE + 1;
        while (slot < SLOT_COUNT && !canMelt(items.get(slot))) {
            slot++;
        }
        if (slot == SLOT_COUNT) {
            return false;
        }
        int used = (heat - MIN_HEAT) / 20;
        progress += used;
        heat -= used;
        if (progress >= MELTING_HEAT) {
            progress = 0;
            for (Metal metal : FoundryRecipes.smelt(level, items.get(slot))) {
                MetalStorage storage = recipe != null && (recipe.input(metal.material()) > 0 || recipe.output(metal.material()) > 0) ? alloy : waste;
                storage.add(metal.material(), metal.amount());
            }
            items.get(slot).shrink(1);
            metalsChanged = true;
        }
        return true;
    }

    /** Whether an item melts and what it gives has room. */
    public boolean canMelt(ItemStack stack) {
        if (stack.isEmpty() || level == null) {
            return false;
        }
        List<Metal> metals = FoundryRecipes.smelt(level, stack);
        CrucibleAlloyingRecipe recipe = recipe();
        int alloyAmount = alloy.total();
        int wasteAmount = waste.total();
        for (Metal metal : metals) {
            if (recipe != null && recipe.output(metal.material()) > 0) {
                alloyAmount += metal.amount();
            } else if (recipe != null && recipe.input(metal.material()) > 0) {
                alloyAmount += metal.amount();
                if (alloy.get(metal.material()) + metal.amount() > limit(recipe, metal.material())) {
                    return false;
                }
            } else {
                wasteAmount += metal.amount();
            }
        }
        return !metals.isEmpty() && alloyAmount <= CAPACITY && wasteAmount <= CAPACITY;
    }

    /** One ingredient must not take the room that the others need. */
    private static int limit(CrucibleAlloyingRecipe recipe, Holder<FoundryMaterial> material) {
        return (int) ((long) recipe.input(material) * CAPACITY / recipe.totalInput());
    }

    private void alloy(CrucibleAlloyingRecipe recipe) {
        if (recipe.ingredients().stream().allMatch(metal -> alloy.get(metal.material()) >= recipe.input(metal.material()))) {
            recipe.ingredients().forEach(metal -> alloy.add(metal.material(), -metal.amount()));
            recipe.results().forEach(metal -> alloy.add(metal.material(), metal.amount()));
            metalsChanged = true;
        }
    }

    private void pour(MetalStorage storage, Direction side, MetalStream stream, Predicate<Holder<FoundryMaterial>> allowed) {
        if (storage.isEmpty()) {
            return;
        }
        Target target = MetalAcceptor.below(level, Vec3.atBottomCenterOf(worldPosition)
            .add(side.getStepX() * SPOUT_DISTANCE, 0.25D, side.getStepZ() * SPOUT_DISTANCE), POUR_RANGE);
        if (target == null) {
            return;
        }
        for (Metal metal : storage.contents()) {
            if (metal.material().value().castable() && allowed.test(metal.material())) {
                int poured = target.acceptor().accept(new Metal(metal.material(), Math.min(metal.amount(), POUR_AMOUNT)), Direction.UP);
                if (poured > 0) {
                    storage.add(metal.material(), -poured);
                    stream.pour(metal.material().value(), target.streamLength(worldPosition.getY()));
                    metalsChanged = true;
                    return;
                }
            }
        }
    }

    /** Takes metal from other crucibles. With a template, only its ingredients. */
    @Override
    public int accept(Metal metal, Direction side) {
        if (side != Direction.UP) {
            return 0;
        }
        CrucibleAlloyingRecipe recipe = recipe();
        MetalStorage storage = recipe == null ? waste : alloy;
        int room = CAPACITY - storage.total();
        if (recipe != null) {
            room = Math.min(room, limit(recipe, metal.material()) - alloy.get(metal.material()));
        }
        int taken = Math.min(room, metal.amount());
        if (taken <= 0) {
            return 0;
        }
        storage.add(metal.material(), taken);
        metalsChanged = true;
        return taken;
    }

    /** Empties the crucible; gives what was inside as scraps. */
    public List<ItemStack> scrape() {
        List<ItemStack> scraps = Stream.of(alloy, waste).flatMap(storage -> storage.contents().stream()).map(ScrapsItem::create).toList();
        alloy.clear();
        waste.clear();
        syncToClients();
        return scraps;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_TEMPLATE ? stack.getItem() instanceof CrucibleTemplateItem : canMelt(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.machineCrucible");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CrucibleMenu(containerId, inventory, this, menuData);
    }

    @Override
    public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(worldPosition);
    }

    private void syncToClients() {
        metalsChanged = false;
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveMetals(tag);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void saveMetals(CompoundTag tag) {
        tag.put("alloy", alloy.save());
        tag.put("waste", waste.save());
        CompoundTag frontTag = new CompoundTag();
        front.save(frontTag);
        tag.put("front", frontTag);
        CompoundTag backTag = new CompoundTag();
        back.save(backTag);
        tag.put("back", backTag);
    }

    @Override
    protected void loadMachineData(CompoundTag tag, HolderLookup.Provider registries) {
        alloy.load(tag, "alloy", registries);
        waste.load(tag, "waste", registries);
        front.load(tag.getCompound("front"));
        back.load(tag.getCompound("back"));
        heat = tag.getInt("heat");
        progress = tag.getInt("progress");
    }

    @Override
    protected void saveMachineData(CompoundTag tag, HolderLookup.Provider registries) {
        saveMetals(tag);
        tag.putInt("heat", heat);
        tag.putInt("progress", progress);
    }
}
