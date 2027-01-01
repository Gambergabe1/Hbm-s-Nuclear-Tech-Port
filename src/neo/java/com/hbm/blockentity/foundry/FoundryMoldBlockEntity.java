package com.hbm.blockentity.foundry;

import com.hbm.api.block.LookInfo;
import com.hbm.block.foundry.FoundryMoldBlock;
import com.hbm.foundry.FoundryMaterial;
import com.hbm.foundry.Metal;
import com.hbm.item.MoldItem;
import com.hbm.recipe.FoundryRecipes;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataMaps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

/** Casts items in a mold: small ones in the shallow basin, large ones in the full size one. */
public final class FoundryMoldBlockEntity extends AbstractMetalBlockEntity implements LookInfo {
    private static final int COOLING_TIME = 200;

    private ItemStack mold = ItemStack.EMPTY;
    private int cooling = COOLING_TIME;
    /** Hoppers may take what was cast, but not put anything in. */
    private final ItemStackHandler result = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            syncToClients();
        }
    };

    public FoundryMoldBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.FOUNDRY_MOLD.get(), pos, state);
    }

    public boolean isLarge() {
        return getBlockState().getBlock() instanceof FoundryMoldBlock block && block.isLarge();
    }

    public boolean fits(ItemStack stack) {
        HbmDataMaps.Mold properties = HbmDataMaps.mold(stack);
        return properties != null && properties.large() == isLarge();
    }

    @Override
    public int capacity() {
        HbmDataMaps.Mold properties = HbmDataMaps.mold(mold);
        return properties == null ? 0 : properties.capacity();
    }

    public boolean isFull() {
        return material() != null && amount() >= capacity();
    }

    /** Metal flows into the shallow basin, but the other one is too high. */
    @Override
    public int accept(Metal metal, Direction side) {
        boolean reachable = side == Direction.UP || !isLarge() && side.getAxis().isHorizontal();
        return reachable && result().isEmpty() && !FoundryRecipes.cast(level, mold, metal.material()).isEmpty() ? fill(metal) : 0;
    }

    public void tick() {
        if (!isFull() || !result().isEmpty()) {
            cooling = COOLING_TIME;
        } else if (--cooling <= 0) {
            ItemStack cast = FoundryRecipes.cast(level, mold, material()).copy();
            cooling = COOLING_TIME;
            // Without a recipe, which a reload can take away, the metal has to be scraped out.
            if (!cast.isEmpty()) {
                setMetal(null, 0);
                result.setStackInSlot(0, cast);
            }
        } else {
            setChanged();
        }
    }

    public ItemStack mold() {
        return mold;
    }

    public void setMold(ItemStack stack) {
        mold = stack;
        syncToClients();
    }

    public ItemStack result() {
        return result.getStackInSlot(0);
    }

    public ItemStack takeResult() {
        return result.extractItem(0, Integer.MAX_VALUE, false);
    }

    public IItemHandler getItemHandler() {
        return result;
    }

    @Override
    public List<Component> getLookInfo() {
        List<Component> lines = new ArrayList<>();
        lines.add(mold.isEmpty() ? Component.translatable("foundry.noCast") : MoldItem.shapeName(mold));
        Holder<FoundryMaterial> material = material();
        if (material != null) {
            lines.add(Component.empty().append(material.value().name()).append(": " + amount() + " / " + capacity()));
        }
        return lines;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mold = ItemStack.parseOptional(registries, tag.getCompound("mold"));
        result.deserializeNBT(registries, tag.getCompound("result"));
        cooling = tag.contains("cooling") ? tag.getInt("cooling") : COOLING_TIME;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("mold", mold.saveOptional(registries));
        tag.put("result", result.serializeNBT(registries));
        tag.putInt("cooling", cooling);
    }
}
