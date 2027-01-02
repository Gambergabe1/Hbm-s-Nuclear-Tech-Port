package com.hbm.missile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import javax.annotation.Nullable;

import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The parts that a custom missile was made of. Fins are not strictly necessary. */
public record MissileAssembly(Holder<Item> chip, Holder<Item> warhead, Holder<Item> fuselage, Optional<Holder<Item>> fins, Holder<Item> thruster) {
    public static final Codec<MissileAssembly> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("chip").forGetter(MissileAssembly::chip),
        BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("warhead").forGetter(MissileAssembly::warhead),
        BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("fuselage").forGetter(MissileAssembly::fuselage),
        BuiltInRegistries.ITEM.holderByNameCodec().optionalFieldOf("fins").forGetter(MissileAssembly::fins),
        BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("thruster").forGetter(MissileAssembly::thruster)
    ).apply(instance, MissileAssembly::new));
    private static final StreamCodec<RegistryFriendlyByteBuf, Holder<Item>> PART = ByteBufCodecs.holderRegistry(Registries.ITEM);
    public static final StreamCodec<RegistryFriendlyByteBuf, MissileAssembly> STREAM_CODEC = StreamCodec.composite(
        PART, MissileAssembly::chip,
        PART, MissileAssembly::warhead,
        PART, MissileAssembly::fuselage,
        ByteBufCodecs.optional(PART), MissileAssembly::fins,
        PART, MissileAssembly::thruster,
        MissileAssembly::new
    );

    /** What the parts are good for, all of them being the right ones. */
    public record Parts(MissilePart.Chip chip, MissilePart.Tip warhead, MissilePart.Fuselage fuselage, Optional<MissilePart.Fins> fins, MissilePart.Thruster thruster, float health) {
        /** How far it misses, as a fraction of the distance to the target. */
        public float inaccuracy() {
            return chip.inaccuracy() * fins.map(MissilePart.Fins::inaccuracy).orElse(1.0F);
        }

        /** How long the fuel lasts, in ticks. */
        public int burnTime() {
            return Math.round(fuselage.capacity() / thruster.consumption());
        }

        public boolean fits() {
            return warhead.size() == fuselage.top() && thruster.size() == fuselage.bottom() && thruster.fuel() == fuselage.fuel()
                && fins.map(it -> it.size() == fuselage.bottom()).orElse(true) && warhead.weight() <= thruster.lift();
        }
    }

    /** Null if the stack is no custom missile. */
    @Nullable
    public static MissileAssembly of(ItemStack stack) {
        return stack.get(HbmDataComponents.MISSILE_ASSEMBLY);
    }

    public ItemStack toStack() {
        ItemStack stack = new ItemStack(HbmItems.MISSILE_CUSTOM.get());
        stack.set(HbmDataComponents.MISSILE_ASSEMBLY, this);
        return stack;
    }

    /** Empty if one of the parts is none, or none of that kind. */
    public Optional<Parts> parts() {
        MissilePart chip = MissilePart.of(this.chip);
        MissilePart warhead = MissilePart.of(this.warhead);
        MissilePart fuselage = MissilePart.of(this.fuselage);
        MissilePart thruster = MissilePart.of(this.thruster);
        MissilePart fins = this.fins.map(MissilePart::of).orElse(null);
        if (chip != null && chip.kind() instanceof MissilePart.Chip chipKind
            && warhead != null && warhead.kind() instanceof MissilePart.Tip warheadKind
            && fuselage != null && fuselage.kind() instanceof MissilePart.Fuselage fuselageKind
            && thruster != null && thruster.kind() instanceof MissilePart.Thruster thrusterKind) {
            Optional<MissilePart.Fins> finsKind = fins != null && fins.kind() instanceof MissilePart.Fins kind ? Optional.of(kind) : Optional.empty();
            float health = warhead.health() + fuselage.health() + thruster.health() + (finsKind.isPresent() ? fins.health() : 0.0F);
            return Optional.of(new Parts(chipKind, warheadKind, fuselageKind, finsKind, thrusterKind, health));
        }
        return Optional.empty();
    }

    @Nullable
    Missile toMissile() {
        return parts().map(parts -> new Missile(
            Optional.empty(), parts.thruster().consumption(), parts.health(), parts.warhead().effect(), parts.warhead().split(), Optional.empty(), List.of(),
            Optional.of(parts.burnTime()), models(), 1
        )).orElse(null);
    }

    public List<Missile.Model> models() {
        return models(warhead, fuselage, fins.orElse(Items.AIR.builtInRegistryHolder()), thruster);
    }

    /** Puts parts on top of each other, from the bottom to the top. Items that are no parts are left out. */
    public static List<Missile.Model> models(Holder<Item> warhead, Holder<Item> fuselage, Holder<Item> fins, Holder<Item> thruster) {
        List<Missile.Model> models = new ArrayList<>();
        float height = add(models, thruster, 0.0F);
        add(models, fins, height);
        add(models, warhead, add(models, fuselage, height));
        return models;
    }

    /** How tall parts are that stand on top of each other; fins do not count. */
    public static float height(Holder<Item> warhead, Holder<Item> fuselage, Holder<Item> thruster) {
        return Stream.of(warhead, fuselage, thruster)
            .map(MissilePart::of)
            .filter(Objects::nonNull)
            .flatMap(part -> part.shape().stream())
            .map(MissilePart.Shape::height)
            .reduce(0.0F, Float::sum);
    }

    public float height() {
        return height(warhead, fuselage, thruster);
    }

    private static float add(List<Missile.Model> models, Holder<Item> item, float height) {
        MissilePart part = MissilePart.of(item);
        if (part == null || part.shape().isEmpty()) {
            return height;
        }
        MissilePart.Shape shape = part.shape().get();
        models.add(shape.model().at(height));
        return height + shape.height();
    }

    /** Where it really goes; that depends on how good its chip and its fins are. */
    public MissileTarget stray(MissileTarget target, double x, double z, RandomSource random) {
        double distance = Math.sqrt(Math.pow(target.x() - x, 2.0D) + Math.pow(target.z() - z, 2.0D)) * parts().map(Parts::inaccuracy).orElse(0.0F);
        double angle = random.nextDouble() * Math.PI * 2.0D;
        return new MissileTarget(target.x() + (int) (Math.cos(angle) * distance), target.z() + (int) (Math.sin(angle) * distance));
    }
}
