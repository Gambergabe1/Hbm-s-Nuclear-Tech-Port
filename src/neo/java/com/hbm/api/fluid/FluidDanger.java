package com.hbm.api.fluid;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;

/**
 * The four fields of the sign on a tank; higher numbers are worse.
 *
 * @param health      how bad it is to touch or breathe
 * @param flammability how easily it catches fire
 * @param reactivity  how easily it blows up
 * @param symbol      what else to know
 */
public record FluidDanger(int health, int flammability, int reactivity, Symbol symbol) {
    /** There are digits up to this one. */
    public static final int MAX = 6;
    public static final FluidDanger NONE = new FluidDanger(0, 0, 0, Symbol.NONE);
    private static final Codec<Integer> LEVEL = ExtraCodecs.intRange(0, MAX);
    public static final Codec<FluidDanger> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        LEVEL.optionalFieldOf("health", 0).forGetter(FluidDanger::health),
        LEVEL.optionalFieldOf("flammability", 0).forGetter(FluidDanger::flammability),
        LEVEL.optionalFieldOf("reactivity", 0).forGetter(FluidDanger::reactivity),
        Symbol.CODEC.optionalFieldOf("symbol", Symbol.NONE).forGetter(FluidDanger::symbol)
    ).apply(instance, FluidDanger::new));

    /** Where the symbol is in the texture of the sign. */
    public enum Symbol implements StringRepresentable {
        NONE("none", 0, 0),
        RADIATION("radiation", 195, 2),
        NO_WATER("no_water", 195, 63),
        ACID("acid", 195, 124),
        ASPHYXIANT("asphyxiant", 195, 185),
        CRYOGENIC("cryogenic", 134, 185),
        ANTIMATTER("antimatter", 73, 185),
        OXIDIZER("oxidizer", 12, 185);

        private static final Codec<Symbol> CODEC = StringRepresentable.fromEnum(Symbol::values);

        private final String name;
        private final int u;
        private final int v;

        Symbol(String name, int u, int v) {
            this.name = name;
            this.u = u;
            this.v = v;
        }

        public int u() {
            return u;
        }

        public int v() {
            return v;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
