package com.hbm.machine;

import com.hbm.HbmNuclearTech;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Something that a structure wand builds. Add more in {@code data/<namespace>/hbm/wand_structure}.
 *
 * @param depth  how much lower it starts if the player looks up
 * @param key    what the symbols stand for; spaces leave alone what is there
 * @param layers from the bottom to the top, each with rows from north to south
 */
public record InstantStructure(Component name, int depth, Map<String, BlockState> key, List<List<String>> layers) {
    public static final ResourceKey<Registry<InstantStructure>> REGISTRY =
        ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "wand_structure"));

    private static final char NOTHING = ' ';
    private static final Codec<InstantStructure> DIRECT_CODEC = RecordCodecBuilder.<InstantStructure>create(instance -> instance.group(
        ComponentSerialization.CODEC.fieldOf("name").forGetter(InstantStructure::name),
        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("depth", 0).forGetter(InstantStructure::depth),
        Codec.unboundedMap(Codec.string(1, 1), BlockState.CODEC).fieldOf("key").forGetter(InstantStructure::key),
        ExtraCodecs.nonEmptyList(ExtraCodecs.nonEmptyList(Codec.STRING.listOf()).listOf()).fieldOf("layers").forGetter(InstantStructure::layers)
    ).apply(instance, InstantStructure::new)).validate(InstantStructure::validate);

    public static final Codec<Holder<InstantStructure>> CODEC = RegistryFixedCodec.create(REGISTRY);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<InstantStructure>> STREAM_CODEC = ByteBufCodecs.holderRegistry(REGISTRY);

    public static void register(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(REGISTRY, DIRECT_CODEC, DIRECT_CODEC);
    }

    private static DataResult<InstantStructure> validate(InstantStructure structure) {
        for (List<String> layer : structure.layers) {
            for (String row : layer) {
                for (char symbol : row.toCharArray()) {
                    if (symbol != NOTHING && !structure.key.containsKey(String.valueOf(symbol))) {
                        return DataResult.error(() -> "The key does not say what '" + symbol + "' is");
                    }
                }
            }
        }
        return DataResult.success(structure);
    }

    /** Builds it around a block that is in the middle of its lowest layer. */
    public void build(Level level, BlockPos pos) {
        Map<BlockPos, BlockState> blocks = new HashMap<>();
        for (int y = 0; y < layers.size(); y++) {
            List<String> layer = layers.get(y);
            for (int z = 0; z < layer.size(); z++) {
                String row = layer.get(z);
                for (int x = 0; x < row.length(); x++) {
                    BlockPos target = pos.offset(x - row.length() / 2, y, z - layer.size() / 2);
                    if (row.charAt(x) != NOTHING && !level.isOutsideBuildHeight(target)) {
                        blocks.put(target, key.get(String.valueOf(row.charAt(x))));
                    }
                }
            }
        }
        blocks.forEach((target, state) -> level.setBlock(target, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
        // Pipes and cables only connect once everything is there.
        blocks.keySet().forEach(target -> {
            BlockState state = level.getBlockState(target);
            BlockState connected = Block.updateFromNeighbourShapes(state, level, target);
            if (connected.is(state.getBlock())) {
                level.setBlock(target, connected, Block.UPDATE_CLIENTS);
            }
            level.updateNeighborsAt(target, state.getBlock());
        });
    }
}
