package com.hbm.bomb;

import com.hbm.config.BombConfig;
import com.hbm.entity.effect.BalefireExplosionEntity;
import com.hbm.entity.effect.EnergySphereEntity;
import com.hbm.entity.effect.NuclearExplosionEntity;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmTags;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

/** How much of each payload there is in a modular bomb. */
public final class ModularWarhead {
    public static final ModularWarhead EMPTY = new ModularWarhead(new float[Payload.values().length]);
    /** Each of them makes those after it stronger. */
    private static final List<Payload> STAGES = List.of(
        Payload.CONVENTIONAL, Payload.NUCLEAR, Payload.THERMONUCLEAR, Payload.BALEFIRE, Payload.SCHRABIDIUM, Payload.SOLINIUM
    );
    private static final float TNT_FOR_NUCLEAR = 16.0F;
    private static final float NUCLEAR_FOR_THERMONUCLEAR = 100.0F;
    private static final float NUCLEAR_FOR_BALEFIRE = 50.0F;
    private static final float NUCLEAR_FOR_SOLINIUM = 25.0F;
    private static final float TNT_FOR_CRATER = 75.0F;
    /** Of the salted stage in a thermonuclear bomb. */
    private static final float THERMONUCLEAR_FALLOUT = 0.25F;
    private static final float FALLOUT_RANGE = 2.5F;
    private static final int BOLTS_PER_LEVEL = 100;

    private final float[] amounts;

    private ModularWarhead(float[] amounts) {
        this.amounts = amounts;
    }

    public static ModularWarhead of(Container parts) {
        float[] amounts = new float[Payload.values().length];
        float[] multipliers = new float[amounts.length];
        java.util.Arrays.fill(multipliers, 1.0F);
        for (int slot = 0; slot < parts.getContainerSize(); slot++) {
            ItemStack stack = parts.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            add(amounts, multipliers, stack.getItemHolder().getData(HbmDataMaps.MODULAR_BOMB_ITEMS), 1.0F);
            FluidStack fluid = contents(stack);
            if (!fluid.isEmpty()) {
                add(amounts, multipliers, fluid.getFluidHolder().getData(HbmDataMaps.MODULAR_BOMB_FLUIDS), fluid.getAmount() / (float) FluidType.BUCKET_VOLUME);
            }
        }
        for (int i = 0; i < amounts.length; i++) {
            amounts[i] *= multipliers[i];
        }
        require(amounts, Payload.NUCLEAR, Payload.CONVENTIONAL, TNT_FOR_NUCLEAR);
        require(amounts, Payload.THERMONUCLEAR, Payload.NUCLEAR, NUCLEAR_FOR_THERMONUCLEAR);
        require(amounts, Payload.BALEFIRE, Payload.NUCLEAR, NUCLEAR_FOR_BALEFIRE);
        require(amounts, Payload.SCHRABIDIUM, Payload.NUCLEAR, NUCLEAR_FOR_BALEFIRE);
        require(amounts, Payload.SOLINIUM, Payload.NUCLEAR, NUCLEAR_FOR_SOLINIUM);
        require(amounts, Payload.EUPHEMIUM, Payload.SCHRABIDIUM, 1.0F);
        require(amounts, Payload.EUPHEMIUM, Payload.SOLINIUM, 1.0F);
        for (Payload payload : Payload.values()) {
            amounts[payload.ordinal()] = Math.min(amounts[payload.ordinal()], BombConfig.modularCap(payload));
        }
        return new ModularWarhead(amounts);
    }

    private static FluidStack contents(ItemStack stack) {
        return FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
    }

    private static void add(float[] amounts, float[] multipliers, @Nullable ModularCharge charge, float share) {
        if (charge != null) {
            amounts[charge.payload().ordinal()] += charge.amount() * share;
            multipliers[charge.payload().ordinal()] *= (float) Math.pow(charge.multiplier(), share);
        }
    }

    private static void require(float[] amounts, Payload payload, Payload needed, float amount) {
        if (amounts[needed.ordinal()] < amount) {
            amounts[payload.ordinal()] = 0.0F;
        }
    }

    /** Whether it does anything in a modular bomb. */
    public static boolean accepts(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItemHolder().getData(HbmDataMaps.MODULAR_BOMB_ITEMS) != null || stack.is(HbmTags.DROPS_MODULAR_BOMB)
            || contents(stack).getFluidHolder().getData(HbmDataMaps.MODULAR_BOMB_FLUIDS) != null);
    }

    public float amount(Payload payload) {
        return amounts[payload.ordinal()];
    }

    /** How large the explosion is if the payload is the strongest one: half of each stage adds to the next. */
    public float radius(Payload payload) {
        if (amount(payload) <= 0.0F) {
            return 0.0F;
        }
        int stage = STAGES.indexOf(payload);
        float radius = 0.0F;
        for (int i = 0; i < stage; i++) {
            radius = (radius + amount(STAGES.get(i))) * 0.5F;
        }
        return Math.min(radius + amount(payload), BombConfig.modularCap(payload));
    }

    /** Null if it would not go off. */
    @Nullable
    public Payload strongest() {
        Payload strongest = null;
        for (Payload payload : Payload.values()) {
            if (payload != Payload.SALTED && amount(payload) > 0.0F) {
                strongest = payload;
            }
        }
        return strongest;
    }

    public void detonate(ServerLevel level, Vec3 pos) {
        Payload payload = strongest();
        if (payload == null) {
            return;
        }
        int radius = Math.max(1, (int) radius(payload));
        float salted = amount(Payload.SALTED);
        switch (payload) {
            case EUPHEMIUM -> scatterBolts(level, pos, (int) (BOLTS_PER_LEVEL * amount(payload)));
            case SOLINIUM -> EnergySphereEntity.detonate(level, pos, radius, true);
            case SCHRABIDIUM -> EnergySphereEntity.detonate(level, pos, radius, false);
            case BALEFIRE -> BalefireExplosionEntity.detonate(level, pos, radius);
            case THERMONUCLEAR -> NuclearExplosionEntity.detonate(level, pos, radius, Math.round(radius * FALLOUT_RANGE + salted * THERMONUCLEAR_FALLOUT));
            case NUCLEAR -> NuclearExplosionEntity.detonate(level, pos, radius, Math.round(radius * FALLOUT_RANGE + salted));
            case CONVENTIONAL -> {
                if (amount(payload) >= TNT_FOR_CRATER) {
                    NuclearExplosionEntity.detonate(level, pos, radius, false);
                } else {
                    ExplosionLarge.explode(level, pos.x, pos.y, pos.z, amount(payload), true, true, true);
                }
            }
            case SALTED -> {
            }
        }
    }

    private static void scatterBolts(ServerLevel level, Vec3 pos, int count) {
        RandomSource random = level.random;
        for (int i = 0; i < count; i++) {
            BulletEntity bolt = new BulletEntity(level, null, HbmItems.NUGGET_EUPHEMIUM.get(), Items.AIR, false);
            bolt.launch(pos, new Vec3(random.nextDouble() * 2.0D - 1.0D, random.nextDouble() * 2.0D - 1.0D, random.nextDouble() * 2.0D - 1.0D));
            level.addFreshEntity(bolt);
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        for (Payload payload : Payload.values()) {
            tag.putFloat(payload.getSerializedName(), amount(payload));
        }
        return tag;
    }

    public static ModularWarhead load(CompoundTag tag) {
        float[] amounts = new float[Payload.values().length];
        for (Payload payload : Payload.values()) {
            amounts[payload.ordinal()] = tag.getFloat(payload.getSerializedName());
        }
        return new ModularWarhead(amounts);
    }
}
