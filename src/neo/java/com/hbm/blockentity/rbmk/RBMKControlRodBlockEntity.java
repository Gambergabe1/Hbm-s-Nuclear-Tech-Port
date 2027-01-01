package com.hbm.blockentity.rbmk;

import com.hbm.config.RBMKConfig;
import com.hbm.menu.rbmk.RBMKControlMenu;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmRBMKBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Ported from the 1.12.2 TileEntityRBMKControlManual. Level 0 is fully inserted, 1 fully extracted. */
public class RBMKControlRodBlockEntity extends AbstractRBMKBlockEntity implements MenuProvider {
    public static final int COLORS = 5;
    public static final int DATA_COUNT = 2;
    public static final int LEVEL_SCALE = 10_000;
    /** Full travel takes about 18 seconds. */
    private static final double SPEED = 0.00277D;

    private double extraction;
    private double target;
    private double startingLevel;
    private int color = -1;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return index == 0 ? (int) Math.round(extraction * LEVEL_SCALE) : color;
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public RBMKControlRodBlockEntity(BlockPos pos, BlockState state) {
        super(HbmRBMKBlocks.RBMK_CONTROL_BE.get(), pos, state);
    }

    @Override
    public void serverTick() {
        if (extraction != target) {
            double step = SPEED * RBMKConfig.controlSpeedModifier();
            extraction = extraction < target ? Math.min(extraction + step, target) : Math.max(extraction - step, target);
            if (level != null) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        super.serverTick();
    }

    public double getExtraction() {
        return extraction;
    }

    public void setTarget(double target) {
        this.target = Mth.clamp(target, 0.0D, 1.0D);
        this.startingLevel = extraction;
        setChanged();
    }

    public int getColor() {
        return color;
    }

    /** Selecting the current colour again removes it. */
    public void toggleColor(int color) {
        if (color >= 0 && color < COLORS) {
            this.color = this.color == color ? -1 : color;
            setChanged();
        }
    }

    /** Inserting a rod displaces water first, which briefly lets more flux through. */
    @Override
    public double fluxPermeability() {
        double surge = 0.0D;
        if (target < startingLevel && Math.abs(extraction - target) > 0.01D) {
            surge = Math.sin(Math.pow(1.0D - extraction, 15.0D) * Math.PI) * (startingLevel - target) * RBMKConfig.surgeModifier();
        }
        return extraction + surge;
    }

    @Override
    protected void onMelt(ServerLevel level, int reduce) {
        launchDebris(level, HbmItems.DEBRIS_METAL, 2 + level.random.nextInt(2));
        meltToDebris(level, reduce);
    }

    @Override
    public void writeConsoleData(CompoundTag tag) {
        tag.putDouble("level", extraction);
        tag.putInt("color", color);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        extraction = tag.getDouble("level");
        target = tag.getDouble("target_level");
        startingLevel = tag.getDouble("starting_level");
        color = tag.contains("color") ? tag.getInt("color") : -1;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("level", extraction);
        tag.putDouble("target_level", target);
        tag.putDouble("starting_level", startingLevel);
        tag.putInt("color", color);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.rbmkControl");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new RBMKControlMenu(containerId, inventory, this, data);
    }
}
