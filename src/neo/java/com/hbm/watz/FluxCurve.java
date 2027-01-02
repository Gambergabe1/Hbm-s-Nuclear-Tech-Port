package com.hbm.watz;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/**
 * How something depends on the flux or on the heat in a Watz reactor.
 *
 * @param factor  what the result is multiplied with
 * @param divisor what the value is divided by before everything else
 * @param offset  what is added to the value afterwards
 * @param base    what is added to the result
 */
public record FluxCurve(Shape shape, double factor, double divisor, double offset, double base) {
    public enum Shape implements StringRepresentable {
        LINEAR(ChatFormatting.RED),
        SQUARE_ROOT(ChatFormatting.YELLOW),
        QUADRATIC(ChatFormatting.GOLD),
        LOGARITHMIC(ChatFormatting.YELLOW),
        CONSTANT(ChatFormatting.DARK_GREEN);

        private static final Codec<Shape> CODEC = StringRepresentable.fromEnum(Shape::values);

        private final ChatFormatting color;

        Shape(ChatFormatting color) {
            this.color = color;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** How quickly a reaction with this curve gets out of hand. */
        public Component description() {
            return Component.translatable("watz.hbm.curve." + getSerializedName()).withStyle(color);
        }
    }

    public static final Codec<FluxCurve> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Shape.CODEC.fieldOf("type").forGetter(FluxCurve::shape),
        Codec.DOUBLE.optionalFieldOf("factor", 1.0D).forGetter(FluxCurve::factor),
        Codec.doubleRange(1.0E-9D, Double.MAX_VALUE).optionalFieldOf("divisor", 1.0D).forGetter(FluxCurve::divisor),
        Codec.DOUBLE.optionalFieldOf("offset", 0.0D).forGetter(FluxCurve::offset),
        Codec.DOUBLE.optionalFieldOf("base", 0.0D).forGetter(FluxCurve::base)
    ).apply(instance, FluxCurve::new));

    public double at(double value) {
        double x = value / divisor + offset;
        return base + factor * switch (shape) {
            case LINEAR -> x;
            case SQUARE_ROOT -> Math.sqrt(Math.max(0.0D, x));
            case QUADRATIC -> x * x;
            case LOGARITHMIC -> Math.log10(Math.max(1.0D, x + 1.0D));
            case CONSTANT -> 1.0D;
        };
    }

    public String formula() {
        String x = "x";
        if (divisor != 1.0D) {
            x += " / " + number(divisor);
        }
        if (offset != 0.0D) {
            x += " + " + number(offset);
        }
        String formula = switch (shape) {
            case LINEAR -> offset != 0.0D && factor != 1.0D ? "(" + x + ")" : x;
            case SQUARE_ROOT -> "sqrt(" + x + ")";
            case QUADRATIC -> "(" + x + ")²";
            case LOGARITHMIC -> "log10(" + x + " + 1)";
            case CONSTANT -> "1";
        };
        if (factor != 1.0D) {
            formula += " * " + number(factor);
        }
        return base == 0.0D ? formula : formula + " + " + number(base);
    }

    private static String number(double value) {
        return new java.text.DecimalFormat("#,##0.###", java.text.DecimalFormatSymbols.getInstance(Locale.ROOT)).format(value);
    }
}
