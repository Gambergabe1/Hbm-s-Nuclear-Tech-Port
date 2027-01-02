package com.hbm.satellite;

import com.hbm.HbmNuclearTech;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.registry.HbmAdvancements;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmItems;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** What orbits a dimension. There is room for one satellite on each frequency. */
public final class Satellites extends SavedData {
    private static final int PONY_TRACERS = 25;
    private static final String ID = HbmNuclearTech.MODID + "_satellites";
    private static final SavedData.Factory<Satellites> FACTORY = new SavedData.Factory<>(Satellites::new, Satellites::load);

    private final Map<Integer, Orbiter> orbiters = new HashMap<>();

    /** One satellite, and when it is ready for its next task. */
    public final class Orbiter {
        private final Holder<Item> item;
        private long readyAt;

        private Orbiter(Holder<Item> item, long readyAt) {
            this.item = item;
            this.readyAt = readyAt;
        }

        public Holder<Item> item() {
            return item;
        }

        /** Null if a data pack has taken away what made it one. */
        @Nullable
        public Satellite satellite() {
            return item.getData(HbmDataMaps.SATELLITES);
        }

        /** @return false if it is still busy with the last one */
        public boolean use(ServerLevel level, int cooldown) {
            long now = level.getGameTime();
            if (now < readyAt) {
                return false;
            }
            readyAt = now + cooldown;
            setDirty();
            return true;
        }
    }

    public static Satellites get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, ID);
    }

    /** Null if nobody answers on that frequency. */
    @Nullable
    public Orbiter at(int frequency) {
        return orbiters.get(frequency);
    }

    /** Whether it is worth a rocket. */
    public static boolean isPayload(ItemStack stack) {
        return Satellite.of(stack) != null || stack.is(HbmItems.FLAME_PONY.get());
    }

    /** Brings a satellite into its orbit, in place of one with the same frequency. */
    public static void launch(ServerLevel level, ItemStack stack, Vec3 pos) {
        Satellite satellite = Satellite.of(stack);
        if (satellite != null) {
            Satellites satellites = get(level);
            satellites.orbiters.put(Satellite.frequency(stack), satellites.new Orbiter(stack.getItemHolder(), 0L));
            satellites.setDirty();
            satellite.award().ifPresent(award -> award.give(level, pos));
        } else if (stack.is(HbmItems.FLAME_PONY.get())) {
            ExplosionLarge.spawnTracers(level, pos.x, pos.y, pos.z, PONY_TRACERS);
            level.players().forEach(player -> HbmAdvancements.award(player, "space"));
        }
    }

    public void remove(int frequency) {
        if (orbiters.remove(frequency) != null) {
            setDirty();
        }
    }

    private static Satellites load(CompoundTag tag, HolderLookup.Provider registries) {
        Satellites satellites = new Satellites();
        for (Tag entry : tag.getList("satellites", Tag.TAG_COMPOUND)) {
            CompoundTag orbiter = (CompoundTag) entry;
            ResourceLocation id = ResourceLocation.tryParse(orbiter.getString("item"));
            if (id != null) {
                BuiltInRegistries.ITEM.getHolder(id).ifPresent(item ->
                    satellites.orbiters.put(orbiter.getInt("frequency"), satellites.new Orbiter(item, orbiter.getLong("ready_at"))));
            }
        }
        return satellites;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        orbiters.forEach((frequency, orbiter) -> {
            CompoundTag entry = new CompoundTag();
            entry.putInt("frequency", frequency);
            entry.putString("item", orbiter.item.getRegisteredName());
            entry.putLong("ready_at", orbiter.readyAt);
            list.add(entry);
        });
        tag.put("satellites", list);
        return tag;
    }
}
