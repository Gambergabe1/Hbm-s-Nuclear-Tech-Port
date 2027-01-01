package com.hbm.menu;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.blockentity.AbstractRefineryBlockEntity;
import com.hbm.blockentity.CatalyticReformerBlockEntity;
import com.hbm.blockentity.HydrotreaterBlockEntity;
import com.hbm.blockentity.RefineryBlockEntity;
import com.hbm.blockentity.VacuumDistilleryBlockEntity;
import com.hbm.menu.slot.FilteredSlot;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.menu.slot.OutputSlot;
import com.hbm.recipe.FluidProcessRecipe;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmMenuTypes;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public final class RefineryMenu extends AbstractPoweredMachineMenu {
    public enum Kind {
        REFINERY(FluidProcessRecipe.Kind.REFINING, RefineryBlockEntity.SLOT_COUNT, 1, 8, 35, 80, 140),
        VACUUM_DISTILLERY(FluidProcessRecipe.Kind.VACUUM_DISTILLING, VacuumDistilleryBlockEntity.SLOT_COUNT, 1, 26, 44, 80, 156),
        CATALYTIC_REFORMER(FluidProcessRecipe.Kind.REFORMING, CatalyticReformerBlockEntity.SLOT_COUNT, 1, 17, 35, 107, 156),
        HYDROTREATER(FluidProcessRecipe.Kind.HYDROTREATING, HydrotreaterBlockEntity.SLOT_COUNT, 2, 17, 35, 125, 156);

        private final int slotCount;
        public final int inputs;
        public final int outputs;
        /** Where the columns of the battery, the inputs and the outputs start. */
        public final int batteryX;
        public final int inputX;
        public final int outputX;
        private final int inventoryY;

        Kind(FluidProcessRecipe.Kind recipes, int slotCount, int inputs, int batteryX, int inputX, int outputX, int inventoryY) {
            this.slotCount = slotCount;
            this.inputs = inputs;
            this.outputs = recipes.maxResults;
            this.batteryX = batteryX;
            this.inputX = inputX;
            this.outputX = outputX;
            this.inventoryY = inventoryY;
        }

        private MenuType<?> type() {
            return switch (this) {
                case REFINERY -> HbmMenuTypes.MACHINE_REFINERY.get();
                case VACUUM_DISTILLERY -> HbmMenuTypes.MACHINE_VACUUM_DISTILL.get();
                case CATALYTIC_REFORMER -> HbmMenuTypes.MACHINE_CATALYTIC_REFORMER.get();
                case HYDROTREATER -> HbmMenuTypes.MACHINE_HYDROTREATER.get();
            };
        }

        private Supplier<? extends Block> block() {
            return switch (this) {
                case REFINERY -> HbmBlocks.MACHINE_REFINERY;
                case VACUUM_DISTILLERY -> HbmBlocks.MACHINE_VACUUM_DISTILL;
                case CATALYTIC_REFORMER -> HbmBlocks.MACHINE_CATALYTIC_REFORMER;
                case HYDROTREATER -> HbmBlocks.MACHINE_HYDROTREATER;
            };
        }
    }

    private final Kind kind;

    public RefineryMenu(Kind kind, int containerId, Inventory playerInventory) {
        this(
            kind, containerId, playerInventory, new SimpleContainer(kind.slotCount),
            new SimpleContainerData(AbstractRefineryBlockEntity.dataCount(kind.inputs + kind.outputs))
        );
    }

    public RefineryMenu(Kind kind, int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(kind.type(), containerId, playerInventory, container, kind.slotCount, data, kind.inputs + kind.outputs, kind.block());
        this.kind = kind;
        addSlot(new FilteredSlot(container, AbstractRefineryBlockEntity.SLOT_BATTERY, kind.batteryX, 90, HbmEnergyHelper::canDischargeIntoMachine));
        addSlot(new FluidContainerSlot(container, AbstractRefineryBlockEntity.SLOT_DRAIN, kind.inputX, 90));
        addSlot(new OutputSlot(container, AbstractRefineryBlockEntity.SLOT_DRAINED, kind.inputX, 108));
        for (int i = 0; i < kind.outputs; i++) {
            addSlot(new FluidContainerSlot(container, AbstractRefineryBlockEntity.FILL_START + 2 * i, kind.outputX + 18 * i, 90));
            addSlot(new OutputSlot(container, AbstractRefineryBlockEntity.FILL_START + 2 * i + 1, kind.outputX + 18 * i, 108));
        }
        switch (kind) {
            case REFINERY -> addSlot(new OutputSlot(container, RefineryBlockEntity.SLOT_BYPRODUCT, 152, 36));
            case VACUUM_DISTILLERY -> addSlot(new OutputSlot(container, VacuumDistilleryBlockEntity.SLOT_SPENT_BATTERY, kind.batteryX, 108));
            case CATALYTIC_REFORMER -> {
                addSlot(new OutputSlot(container, CatalyticReformerBlockEntity.SLOT_SPENT_BATTERY, kind.batteryX, 108));
                addSlot(new FilteredSlot(container, CatalyticReformerBlockEntity.SLOT_CATALYST, 71, 36, AbstractRefineryBlockEntity::isCatalyst));
            }
            case HYDROTREATER -> {
                addSlot(new OutputSlot(container, HydrotreaterBlockEntity.SLOT_SPENT_BATTERY, kind.batteryX, 108));
                addSlot(new FilteredSlot(container, HydrotreaterBlockEntity.SLOT_CATALYST, 89, 36, AbstractRefineryBlockEntity::isCatalyst));
                addSlot(new FluidContainerSlot(container, HydrotreaterBlockEntity.SLOT_ADDITIVE_DRAIN, 53, 90));
                addSlot(new OutputSlot(container, HydrotreaterBlockEntity.SLOT_ADDITIVE_DRAINED, 53, 108));
            }
        }
        addPlayerInventorySlots(8, kind.inventoryY);
        addDataSlots(data);
    }

    public Kind getKind() {
        return kind;
    }

    @Override
    protected boolean moveFromPlayerInventory(ItemStack stack, int index) {
        return moveToFittingSlot(stack) || moveWithinPlayerInventory(stack, index);
    }
}
