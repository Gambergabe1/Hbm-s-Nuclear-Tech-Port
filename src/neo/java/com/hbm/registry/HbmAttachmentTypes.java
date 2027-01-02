package com.hbm.registry;

import com.hbm.HbmNuclearTech;
import com.hbm.attachment.HbmLivingData;
import com.hbm.attachment.HbmPlayerData;
import com.hbm.lock.BlockLock;

import com.mojang.serialization.Codec;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class HbmAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(
        NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
        HbmNuclearTech.MODID
    );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<HbmPlayerData>> PLAYER_DATA = ATTACHMENT_TYPES.register(
        "player_data",
        () -> AttachmentType.serializable(HbmPlayerData::new)
            .copyHandler((attachment, holder, provider) -> attachment.copyForRespawn(holder))
            .copyOnDeath()
            .build()
    );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<HbmLivingData>> LIVING_DATA = ATTACHMENT_TYPES.register(
        "living_data",
        () -> AttachmentType.serializable(HbmLivingData::new).build()
    );
    /** The padlock on a block. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BlockLock>> LOCK = ATTACHMENT_TYPES.register(
        "lock",
        () -> AttachmentType.builder(() -> BlockLock.NONE).serialize(BlockLock.CODEC).build()
    );
    /** For how many more ticks meteors rain down on a level. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> METEOR_SHOWER = ATTACHMENT_TYPES.register(
        "meteor_shower",
        () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build()
    );

    private HbmAttachmentTypes() {
    }
}
