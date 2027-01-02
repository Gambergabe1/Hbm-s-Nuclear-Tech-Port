package com.hbm.rbmk;

import com.hbm.config.RBMKConfig;

/**
 * The fixed properties of a fuel and the burn simulation, carried over from the 1.12.2 ItemRBMKRod.
 * All methods are pure: they take a {@link RBMKFuelState} and return the next one.
 */
public final class RBMKFuel {
    /** 0.5^(1/9140), a 9.14h half-life per tick. */
    private static final double XENON_DECAY_PER_TICK = 0.9999241662036941D;

    public enum BurnFunction {
        PASSIVE("trait.rbmx.flux.passive", "%2$s"),
        PLATEU("trait.rbmx.flux.euler", "(1 - e^(-%1$s / 25)) * %2$s"),
        SIGMOID("trait.rbmx.flux.sigmoid", "%2$s / (1 + e^(-0.1 * %1$s + 5))"),
        LOG_TEN("trait.rbmx.flux.logten", "log10(%1$s + 1) * %2$s"),
        SQUARE_ROOT("trait.rbmx.flux.squrt", "sqrt(%1$s) * %2$s"),
        ARCH("trait.rbmx.flux.arch", "(%1$s - %1$s² / %3$s) * %2$s"),
        LINEAR("trait.rbmx.flux.linear", "%1$s * %2$s"),
        QUADRATIC("trait.rbmx.flux.quadratic", "%1$s² * %2$s"),
        EXPERIMENTAL("trait.rbmx.flux.experimental", "%1$s * (sin(%1$s) + 1) * %2$s");

        public final String titleKey;
        private final String format;

        BurnFunction(String titleKey, String format) {
            this.titleKey = titleKey;
            this.format = format;
        }
    }

    public enum DepletionFunction {
        LINEAR,
        /** Breeding fuels such as MEU, at most 110% at 28% depletion. */
        RAISING_SLOPE,
        /** Strong breeding fuels such as Th232, at most 132% at 64% depletion. */
        BOOSTED_SLOPE,
        /** Most fuels; barely rises above the start. */
        GENTLE_SLOPE,
        STATIC
    }

    /** @param outFlux flux emitted this tick */
    public record BurnResult(RBMKFuelState state, double outFlux) {
    }

    /** @param heat heat handed to the column this tick */
    public record HeatResult(RBMKFuelState state, double heat) {
    }

    private double yield;
    private double reactivity;
    private double selfRate;
    private double archLength = 1000.0D;
    private BurnFunction function = BurnFunction.LOG_TEN;
    private DepletionFunction depletion = DepletionFunction.GENTLE_SLOPE;
    private double xenonGeneration = 0.5D;
    private double xenonBurn = 50.0D;
    private double heatPerFlux = 1.0D;
    private double meltingPoint = 1000.0D;
    private double diffusion = 0.02D;
    private NeutronType splitsWith = NeutronType.SLOW;
    private NeutronType splitsInto = NeutronType.FAST;

    public RBMKFuel yield(double yield) {
        this.yield = yield;
        return this;
    }

    public RBMKFuel stats(double reactivity) {
        return stats(reactivity, 0.0D);
    }

    public RBMKFuel stats(double reactivity, double selfRate) {
        return stats(reactivity, selfRate, 1000.0D);
    }

    public RBMKFuel stats(double reactivity, double selfRate, double archLength) {
        this.reactivity = reactivity;
        this.selfRate = selfRate;
        this.archLength = archLength;
        return this;
    }

    public RBMKFuel function(BurnFunction function) {
        this.function = function;
        return this;
    }

    public RBMKFuel depletion(DepletionFunction depletion) {
        this.depletion = depletion;
        return this;
    }

    public RBMKFuel xenon(double generation, double burn) {
        this.xenonGeneration = generation;
        this.xenonBurn = burn;
        return this;
    }

    public RBMKFuel heat(double heatPerFlux) {
        this.heatPerFlux = heatPerFlux;
        return this;
    }

    public RBMKFuel diffusion(double diffusion) {
        this.diffusion = diffusion;
        return this;
    }

    public RBMKFuel meltingPoint(double meltingPoint) {
        this.meltingPoint = meltingPoint;
        return this;
    }

    public RBMKFuel neutrons(NeutronType splitsWith, NeutronType splitsInto) {
        this.splitsWith = splitsWith;
        this.splitsInto = splitsInto;
        return this;
    }

    public RBMKFuelState freshState() {
        return RBMKFuelState.fresh(yield);
    }

    public double enrichment(RBMKFuelState state) {
        return yield <= 0.0D ? 0.0D : state.yield() / yield;
    }

    /** Converts the buffered flux of a channel into what this fuel can use. */
    public double usableFlux(double fast, double slow) {
        return switch (splitsWith) {
            case SLOW -> fast * 0.5D + slow;
            case FAST -> fast + slow * 0.3D;
            case ANY -> fast + slow;
        };
    }

    /** Poisons, burns and depletes the fuel for one tick, and heats the core. */
    public BurnResult burn(RBMKFuelState state, double inFlux) {
        inFlux += selfRate;

        double xenon = state.xenon() * XENON_DECAY_PER_TICK;
        xenon -= inFlux * inFlux / xenonBurn;
        inFlux *= 1.0D - state.xenon() / 100.0D;
        xenon += inFlux * xenonGeneration;
        xenon = Math.clamp(xenon, 0.0D, 100.0D);

        double outFlux = react(inFlux, enrichment(state)) * RBMKConfig.reactivityModifier();
        double remaining = Math.max(state.yield() - inFlux, 0.0D);

        return new BurnResult(
            new RBMKFuelState(remaining, xenon, state.coreHeat() + outFlux * heatPerFlux, state.hullHeat(), state.meltdown()),
            outFlux
        );
    }

    /** Moves heat from the core to the hull, and lets an overheated hull fail. */
    public RBMKFuelState diffuseHeat(RBMKFuelState state) {
        return diffuseHeat(state, 1.0D);
    }

    public RBMKFuelState diffuseHeat(RBMKFuelState state, double speed) {
        double core = state.coreHeat();
        double hull = state.hullHeat();
        double meltdown = state.meltdown();

        if (hull > meltingPoint) {
            meltdown += 0.05D * hull / meltingPoint;
        }
        if (core > hull) {
            double transfer = (core - hull) / 2.0D * diffusion * RBMKConfig.fuelDiffusionModifier() * speed;
            core -= transfer * (1.0D - 0.3D * (meltdown / 100.0D));
            hull += transfer;
        }
        return new RBMKFuelState(state.yield(), state.xenon(), core, hull, meltdown);
    }

    /** Hands one tick of hull heat to the column. A failed hull dumps everything, which the column does not survive. */
    public HeatResult provideHeat(RBMKFuelState state, double columnHeat) {
        return provideHeat(state, columnHeat, 1.0D);
    }

    public HeatResult provideHeat(RBMKFuelState state, double columnHeat, double speed) {
        if (state.meltdown() >= 100.0D) {
            double average = (columnHeat + state.hullHeat() + state.coreHeat()) / 3.0D;
            return new HeatResult(new RBMKFuelState(state.yield(), state.xenon(), average, average, 100.0D), average);
        }
        if (state.hullHeat() <= columnHeat) {
            return new HeatResult(state, 0.0D);
        }

        double provided = (state.hullHeat() - columnHeat) / 2.0D * RBMKConfig.fuelHeatProvision() * speed;
        return new HeatResult(
            new RBMKFuelState(state.yield(), state.xenon(), state.coreHeat(), state.hullHeat() - provided, state.meltdown()),
            provided
        );
    }

    private double react(double in, double enrichment) {
        double flux = in * reactivityAt(enrichment);
        return switch (function) {
            case PASSIVE -> selfRate * enrichment;
            case LOG_TEN -> Math.log10(flux + 1.0D) * reactivity;
            case PLATEU -> (1.0D - Math.exp(-flux / 25.0D)) * reactivity;
            case ARCH -> Math.max((flux - flux * flux / archLength) * reactivity, 0.0D);
            case SIGMOID -> reactivity / (1.0D + Math.exp(-0.1D * flux + 5.0D));
            case SQUARE_ROOT -> Math.sqrt(flux) * reactivity;
            case LINEAR -> flux * reactivity;
            case QUADRATIC -> flux * flux * reactivity;
            case EXPERIMENTAL -> flux * (Math.sin(flux) + 1.0D) * reactivity;
        };
    }

    private double reactivityAt(double enrichment) {
        return switch (depletion) {
            case LINEAR -> enrichment;
            case STATIC -> 1.0D;
            case BOOSTED_SLOPE -> enrichment + Math.sin((enrichment - 1.0D) * (enrichment - 1.0D) * Math.PI);
            case RAISING_SLOPE -> enrichment + Math.sin(enrichment * Math.PI) / 2.0D;
            case GENTLE_SLOPE -> enrichment + Math.sin(enrichment * Math.PI) / 3.0D;
        };
    }

    public String describeFunction(RBMKFuelState state) {
        if (function == BurnFunction.PASSIVE) {
            return Double.toString(selfRate);
        }
        double enrichment = enrichment(state);
        double modifier = enrichment < 1.0D ? reactivityAt(enrichment) : 1.0D;
        String input = selfRate > 0.0D ? "(x + " + selfRate + ")" : "x";
        String text = String.format(java.util.Locale.ROOT, function.format, input, (int) (reactivity * modifier * 1000.0D) / 1000.0D, archLength);
        return enrichment < 1.0D ? text + " (" + (int) (modifier * 1000.0D) / 10.0D + "%)" : text;
    }

    public boolean isSelfIgniting() {
        return selfRate > 0.0D || function == BurnFunction.SIGMOID;
    }

    public double maxYield() {
        return yield;
    }

    public BurnFunction function() {
        return function;
    }

    public double xenonGeneration() {
        return xenonGeneration;
    }

    public double xenonBurn() {
        return xenonBurn;
    }

    public double heatPerFlux() {
        return heatPerFlux;
    }

    public double diffusion() {
        return diffusion;
    }

    public double meltingPoint() {
        return meltingPoint;
    }

    public NeutronType splitsWith() {
        return splitsWith;
    }

    public NeutronType splitsInto() {
        return splitsInto;
    }
}
