package com.hbm.block;

import com.hbm.HbmNuclearTech;
import com.hbm.registry.HbmSoundEvents;
import com.hbm.registry.HbmTags;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Has to be opened with a crowbar; what is in it is the loot table {@code supply_crates/<name>}. */
public final class SupplyCrateBlock extends FallingBlock {
    public static final MapCodec<SupplyCrateBlock> CODEC = simpleCodec(SupplyCrateBlock::new);
    private static final TagKey<Item> OPENERS = HbmTags.modItem("crate_openers");

    public SupplyCrateBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<SupplyCrateBlock> codec() {
        return CODEC;
    }

    private ResourceKey<LootTable> contents() {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(this);
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "supply_crates/" + id.getPath()));
    }

    @Override
    protected ItemInteractionResult useItemOn(
        ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
    ) {
        if (!stack.is(OPENERS)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel serverLevel) {
            level.removeBlock(pos, false);
            LootParams params = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                .withLuck(player.getLuck())
                .create(LootContextParamSets.CHEST);
            serverLevel.getServer().reloadableRegistries().getLootTable(contents()).getRandomItems(params, item -> popResource(level, pos, item));
            level.playSound(null, pos, HbmSoundEvents.BLOCK_CRATE_BREAK, SoundSource.BLOCKS, 0.5F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("chat.crate.needcrowbar"), false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
