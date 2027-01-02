package com.hbm.registry;

import com.hbm.HbmNuclearTech;
import com.hbm.block.rbmk.RBMKColumnBlock;
import com.hbm.block.rbmk.RBMKConsoleBlock;
import com.hbm.block.rbmk.RBMKDebrisBlock;
import com.hbm.blockentity.rbmk.RBMKBoilerBlockEntity;
import com.hbm.blockentity.rbmk.RBMKColumnType;
import com.hbm.blockentity.rbmk.RBMKConsoleBlockEntity;
import com.hbm.blockentity.rbmk.RBMKControlRodBlockEntity;
import com.hbm.blockentity.rbmk.RBMKFuelRodBlockEntity;
import com.hbm.blockentity.rbmk.RBMKOutgasserBlockEntity;
import com.hbm.blockentity.rbmk.RBMKPassiveBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Registry for all RBMK reactor components.
 */
public class HbmRBMKBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(HbmNuclearTech.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, HbmNuclearTech.MODID);

    public static final DeferredBlock<RBMKColumnBlock> RBMK_BLANK = column("rbmk_blank", RBMKColumnType.BLANK, false);
    public static final DeferredBlock<RBMKColumnBlock> RBMK_ROD = column("rbmk_rod", RBMKColumnType.FUEL, false);
    public static final DeferredBlock<RBMKColumnBlock> RBMK_ROD_MOD = column("rbmk_rod_mod", RBMKColumnType.FUEL, true);
    public static final DeferredBlock<RBMKColumnBlock> RBMK_CONTROL = column("rbmk_control", RBMKColumnType.CONTROL, false);
    public static final DeferredBlock<RBMKColumnBlock> RBMK_CONTROL_MOD = column("rbmk_control_mod", RBMKColumnType.CONTROL, true);
    public static final DeferredBlock<RBMKColumnBlock> RBMK_BOILER = column("rbmk_boiler", RBMKColumnType.BOILER, false);
    public static final DeferredBlock<RBMKColumnBlock> RBMK_REFLECTOR = column("rbmk_reflector", RBMKColumnType.REFLECTOR, false);
    public static final DeferredBlock<RBMKColumnBlock> RBMK_ABSORBER = column("rbmk_absorber", RBMKColumnType.ABSORBER, false);
    public static final DeferredBlock<RBMKColumnBlock> RBMK_MODERATOR = column("rbmk_moderator", RBMKColumnType.MODERATOR, true);
    public static final DeferredBlock<RBMKColumnBlock> RBMK_OUTGASSER = column("rbmk_outgasser", RBMKColumnType.OUTGASSER, false);
    public static final DeferredBlock<RBMKConsoleBlock> RBMK_CONSOLE = block("rbmk_console", () -> new RBMKConsoleBlock(metal(5.0F, 6.0F)));
    public static final DeferredBlock<Block> RBMK_LOADER = block("rbmk_loader", () -> new Block(metal(50.0F, 36.0F)));

    public static final DeferredBlock<RBMKDebrisBlock> PRIBRIS = debris("pribris", 360.0F, RBMKDebrisBlock.Type.COLD);
    public static final DeferredBlock<RBMKDebrisBlock> PRIBRIS_BURNING = debris("pribris_burning", 720.0F, RBMKDebrisBlock.Type.BURNING);
    public static final DeferredBlock<RBMKDebrisBlock> PRIBRIS_RADIATING =
        block("pribris_radiating", () -> new RBMKDebrisBlock.Radiating(metal(50.0F, 1200.0F)));
    public static final DeferredBlock<RBMKDebrisBlock> PRIBRIS_DIGAMMA = debris("pribris_digamma", 3600.0F, RBMKDebrisBlock.Type.DIGAMMA);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKFuelRodBlockEntity>> RBMK_ROD_BE =
        blockEntity("rbmk_rod", RBMKFuelRodBlockEntity::new, RBMK_ROD, RBMK_ROD_MOD);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKControlRodBlockEntity>> RBMK_CONTROL_BE =
        blockEntity("rbmk_control", RBMKControlRodBlockEntity::new, RBMK_CONTROL, RBMK_CONTROL_MOD);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKBoilerBlockEntity>> RBMK_BOILER_BE =
        blockEntity("rbmk_boiler", RBMKBoilerBlockEntity::new, RBMK_BOILER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKOutgasserBlockEntity>> RBMK_OUTGASSER_BE =
        blockEntity("rbmk_outgasser", RBMKOutgasserBlockEntity::new, RBMK_OUTGASSER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKPassiveBlockEntity>> RBMK_COLUMN_BE =
        blockEntity("rbmk_column", RBMKPassiveBlockEntity::new, RBMK_BLANK, RBMK_MODERATOR, RBMK_REFLECTOR, RBMK_ABSORBER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RBMKConsoleBlockEntity>> RBMK_CONSOLE_BE =
        blockEntity("rbmk_console", RBMKConsoleBlockEntity::new, RBMK_CONSOLE);

    static {
        // Ids used by earlier builds of this port.
        alias("rbmk_fuel_rod", "rbmk_rod");
        alias("rbmk_control_rod", "rbmk_control");
        BLOCK_ENTITIES.addAlias(id("rbmk_moderator"), id("rbmk_column"));
    }

    private static DeferredBlock<RBMKColumnBlock> column(String name, RBMKColumnType type, boolean moderated) {
        return block(name, () -> new RBMKColumnBlock(metal(15.0F, 60.0F).pushReaction(PushReaction.BLOCK), type, moderated));
    }

    private static DeferredBlock<RBMKDebrisBlock> debris(String name, float resistance, RBMKDebrisBlock.Type type) {
        return block(name, () -> new RBMKDebrisBlock(metal(50.0F, resistance), type));
    }

    private static BlockBehaviour.Properties metal(float hardness, float resistance) {
        return BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(hardness, resistance)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops();
    }

    private static <T extends Block> DeferredBlock<T> block(String name, Supplier<T> factory) {
        DeferredBlock<T> block = BLOCKS.register(name, factory);
        HbmRBMKItems.ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    @SafeVarargs
    private static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> blockEntity(
        String name,
        BlockEntityType.BlockEntitySupplier<T> factory,
        DeferredBlock<? extends Block>... blocks
    ) {
        return BLOCK_ENTITIES.register(name, () -> {
            Block[] valid = new Block[blocks.length];
            for (int i = 0; i < blocks.length; i++) {
                valid[i] = blocks[i].get();
            }
            return BlockEntityType.Builder.of(factory, valid).build(null);
        });
    }

    private static void alias(String from, String to) {
        BLOCKS.addAlias(id(from), id(to));
        HbmRBMKItems.ITEMS.addAlias(id(from), id(to));
        BLOCK_ENTITIES.addAlias(id(from), id(to));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, path);
    }
}
