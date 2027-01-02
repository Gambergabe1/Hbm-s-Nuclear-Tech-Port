package com.hbm.factory;

import com.hbm.machine.BlockPattern;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmTags;

import net.minecraft.core.Vec3i;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** The two factories: a core in a hull of three blocks each way, with a hatch in the middle of each side and a port for power at the top and the bottom. */
public enum FactoryTier implements StringRepresentable {
    TITANIUM(
        "titanium", 2, 200, 1_000_000, 100, HbmItems.FACTORY_CORE_TITANIUM, "chat.factory",
        HbmBlocks.FACTORY_TITANIUM_HULL, HbmBlocks.FACTORY_TITANIUM_FURNACE, HbmBlocks.FACTORY_TITANIUM_CONDUCTOR, HbmTags.TITANIUM_FACTORY_PORTS
    ),
    ADVANCED(
        "advanced", 4, 2_000, 10_000_000, 400, HbmItems.FACTORY_CORE_ADVANCED, "chat.factoryadvanced",
        HbmBlocks.FACTORY_ADVANCED_HULL, HbmBlocks.FACTORY_ADVANCED_FURNACE, HbmBlocks.FACTORY_ADVANCED_CONDUCTOR, HbmTags.ADVANCED_FACTORY_PORTS
    );

    public static final StringRepresentable.EnumCodec<FactoryTier> CODEC = StringRepresentable.fromEnum(FactoryTier::values);

    private final String name;
    private final int lanes;
    private final int powerPerStep;
    private final int powerCapacity;
    private final int maxSpeed;
    private final Supplier<? extends Item> cluster;
    private final String messages;
    private final BlockPattern pattern;

    FactoryTier(
        String name, int lanes, int powerPerStep, int powerCapacity, int maxSpeed, Supplier<? extends Item> cluster, String messages,
        Supplier<? extends Block> hull, Supplier<? extends Block> hatch, Supplier<? extends Block> port, TagKey<Block> ports
    ) {
        this.name = name;
        this.lanes = lanes;
        this.powerPerStep = powerPerStep;
        this.powerCapacity = powerCapacity;
        this.maxSpeed = maxSpeed;
        this.cluster = cluster;
        this.messages = messages;
        Map<Vec3i, Supplier<? extends Block>> blocks = new HashMap<>();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    int distance = Math.abs(x) + Math.abs(y) + Math.abs(z);
                    if (distance > 0) {
                        blocks.put(new Vec3i(x, y, z), distance > 1 ? hull : y == 0 ? hatch : new BlockPattern.Choice(port, ports));
                    }
                }
            }
        }
        pattern = new BlockPattern(Map.copyOf(blocks));
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    /** How many stacks it smelts at the same time. */
    public int lanes() {
        return lanes;
    }

    /** What each tick costs, for each unit of speed. */
    public int powerPerStep() {
        return powerPerStep;
    }

    public int powerCapacity() {
        return powerCapacity;
    }

    public int maxSpeed() {
        return maxSpeed;
    }

    /** What lets it become faster. */
    public Item cluster() {
        return cluster.get();
    }

    public String messages() {
        return messages;
    }

    public BlockPattern pattern() {
        return pattern;
    }
}
