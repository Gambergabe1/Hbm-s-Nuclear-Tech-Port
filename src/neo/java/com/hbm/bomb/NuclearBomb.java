package com.hbm.bomb;

import com.hbm.config.BombConfig;
import com.hbm.item.FluidContainerItem;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmItems;

import net.minecraft.ChatFormatting;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

/** What each bomb is made of and how strong it is. */
public enum NuclearBomb {
    GADGET("nukeGadget", "nuclearbomb", ChatFormatting.DARK_GREEN, Effect.NUCLEAR, BombConfig.GADGET_RADIUS, implosion(
        HbmItems.GADGET_WIREING, HbmItems.GADGET_EXPLOSIVE8, HbmItems.GADGET_CORE
    )),
    LITTLE_BOY("nukeBoy", "nuclearbomb", ChatFormatting.DARK_GREEN, Effect.NUCLEAR, BombConfig.BOY_RADIUS, List.of(
        new Part(HbmItems.BOY_SHIELDING, 26, 36),
        new Part(HbmItems.BOY_TARGET, 44, 36),
        new Part(HbmItems.BOY_BULLET, 62, 36),
        new Part(HbmItems.BOY_PROPELLANT, 80, 36),
        new Part(HbmItems.BOY_IGNITER, 98, 36)
    )),
    FAT_MAN("nukeMan", "nuclearbomb", ChatFormatting.DARK_GREEN, Effect.NUCLEAR, BombConfig.MAN_RADIUS, implosion(
        HbmItems.MAN_IGNITER, HbmItems.GADGET_EXPLOSIVE8, HbmItems.MAN_CORE
    )),
    IVY_MIKE("nukeMike", "thermobomb", ChatFormatting.GOLD, Effect.NUCLEAR, BombConfig.MIKE_RADIUS, List.of(
        new Part(HbmItems.MAN_EXPLOSIVE8, 26, 83),
        new Part(HbmItems.MAN_EXPLOSIVE8, 26, 101),
        new Part(HbmItems.MAN_EXPLOSIVE8, 44, 83),
        new Part(HbmItems.MAN_EXPLOSIVE8, 44, 101),
        new Part(HbmItems.MAN_CORE, 39, 35),
        new Part(HbmItems.MIKE_CORE, 98, 91),
        new Part(HbmItems.MIKE_DEUT, 116, 91),
        new Part(HbmItems.MIKE_COOLING_UNIT, 134, 91)
    )),
    TSAR_BOMBA("nukeTsar", "thermobomb", ChatFormatting.GOLD, Effect.NUCLEAR, BombConfig.TSAR_RADIUS, List.of(
        new Part(HbmItems.MAN_CORE, 41, 39),
        new Part(HbmItems.MAN_EXPLOSIVE8, 66, 93),
        new Part(HbmItems.MAN_EXPLOSIVE8, 84, 93),
        new Part(HbmItems.MAN_EXPLOSIVE8, 66, 111),
        new Part(HbmItems.MAN_EXPLOSIVE8, 84, 111),
        new Part(HbmItems.MIKE_CORE, 111, 102),
        new Part(HbmItems.MIKE_DEUT, 129, 102),
        new Part(HbmItems.MIKE_CORE, 155, 102),
        new Part(HbmItems.MIKE_DEUT, 173, 102)
    )),
    FLEIJA("nukeFleija", "schrabbomb", ChatFormatting.AQUA, Effect.SCHRABIDIUM, BombConfig.FLEIJA_RADIUS, List.of(
        new Part(HbmItems.FLEIJA_IGNITER, 8, 36),
        new Part(HbmItems.FLEIJA_IGNITER, 152, 36),
        new Part(HbmItems.FLEIJA_PROPELLANT, 44, 18),
        new Part(HbmItems.FLEIJA_PROPELLANT, 44, 36),
        new Part(HbmItems.FLEIJA_PROPELLANT, 44, 54),
        new Part(HbmItems.FLEIJA_CORE, 80, 18),
        new Part(HbmItems.FLEIJA_CORE, 98, 18),
        new Part(HbmItems.FLEIJA_CORE, 80, 36),
        new Part(HbmItems.FLEIJA_CORE, 98, 36),
        new Part(HbmItems.FLEIJA_CORE, 80, 54),
        new Part(HbmItems.FLEIJA_CORE, 98, 54)
    )),
    PROTOTYPE("nukePrototype", "schrabbomb", ChatFormatting.AQUA, Effect.SCHRABIDIUM, BombConfig.PROTOTYPE_RADIUS, List.of(
        trisulfide(8, 35),
        trisulfide(26, 35),
        new Part(HbmItems.ROD_QUAD_URANIUM, 44, 26),
        new Part(HbmItems.ROD_QUAD_URANIUM, 44, 44),
        new Part(HbmItems.ROD_QUAD_LEAD, 62, 26),
        new Part(HbmItems.ROD_QUAD_LEAD, 62, 44),
        new Part(HbmItems.ROD_QUAD_NEPTUNIUM, 80, 26),
        new Part(HbmItems.ROD_QUAD_NEPTUNIUM, 80, 44),
        new Part(HbmItems.ROD_QUAD_LEAD, 98, 26),
        new Part(HbmItems.ROD_QUAD_LEAD, 98, 44),
        new Part(HbmItems.ROD_QUAD_URANIUM, 116, 26),
        new Part(HbmItems.ROD_QUAD_URANIUM, 116, 44),
        trisulfide(134, 35),
        trisulfide(152, 35)
    )),
    BLUE_RINSE("nukeSolinium", "soliniumbomb", ChatFormatting.DARK_AQUA, Effect.SOLINIUM, BombConfig.SOLINIUM_RADIUS, List.of(
        new Part(HbmItems.SOLINIUM_IGNITER, 26, 18),
        new Part(HbmItems.SOLINIUM_PROPELLANT, 53, 18),
        new Part(HbmItems.SOLINIUM_PROPELLANT, 107, 18),
        new Part(HbmItems.SOLINIUM_IGNITER, 134, 18),
        new Part(HbmItems.SOLINIUM_CORE, 80, 36),
        new Part(HbmItems.SOLINIUM_IGNITER, 26, 54),
        new Part(HbmItems.SOLINIUM_PROPELLANT, 53, 54),
        new Part(HbmItems.SOLINIUM_PROPELLANT, 107, 54),
        new Part(HbmItems.SOLINIUM_IGNITER, 134, 54)
    )),
    N2_MINE("nukeN2", "extremebomb", ChatFormatting.RED, Effect.CONVENTIONAL, BombConfig.N2_RADIUS, Stream.of(36, 54, 72, 90)
        .flatMap(y -> Stream.of(98, 116, 134).map(x -> new Part(HbmItems.N2_CHARGE, x, y)))
        .toList());

    public enum Effect {
        NUCLEAR,
        /** As large a crater, but without radiation. */
        CONVENTIONAL,
        SCHRABIDIUM,
        SOLINIUM
    }

    /** One slot of the bomb and the only thing that goes there. */
    public record Part(Predicate<ItemStack> filter, int x, int y) {
        private Part(Supplier<? extends ItemLike> item, int x, int y) {
            this(stack -> stack.is(item.get().asItem()), x, y);
        }

        public boolean accepts(ItemStack stack) {
            return filter.test(stack);
        }
    }

    /** A plutonium core along with four sets of lenses around it, which every implosion bomb needs to go off. */
    private static final int PRIMARY_PARTS = 5;

    private final String titleKey;
    private final String traitKey;
    private final ChatFormatting traitColor;
    private final Effect effect;
    private final ModConfigSpec.IntValue radius;
    private final List<Part> parts;

    NuclearBomb(String titleKey, String trait, ChatFormatting traitColor, Effect effect, ModConfigSpec.IntValue radius, List<Part> parts) {
        this.titleKey = "container." + titleKey;
        this.traitKey = "trait." + trait;
        this.traitColor = traitColor;
        this.effect = effect;
        this.radius = radius;
        this.parts = parts;
    }

    /** A cell full of schrabidium trisulfide. */
    private static Part trisulfide(int x, int y) {
        return new Part(stack -> {
            FluidStack fluid = FluidContainerItem.getFluid(stack);
            return stack.is(HbmItems.CELL.get()) && fluid.is(HbmFluids.SAS3.source()) && fluid.getAmount() >= FluidType.BUCKET_VOLUME;
        }, x, y);
    }

    private static List<Part> implosion(Supplier<? extends Item> wiring, Supplier<? extends Item> lenses, Supplier<? extends Item> core) {
        return List.of(
            new Part(wiring, 26, 35),
            new Part(lenses, 8, 17),
            new Part(lenses, 44, 17),
            new Part(lenses, 8, 53),
            new Part(lenses, 44, 53),
            new Part(core, 98, 35)
        );
    }

    public String titleKey() {
        return titleKey;
    }

    public String traitKey() {
        return traitKey;
    }

    public ChatFormatting traitColor() {
        return traitColor;
    }

    public Effect effect() {
        return effect;
    }

    public List<Part> parts() {
        return parts;
    }

    /** The radius if nothing is missing. */
    public int maxRadius() {
        return radius.get();
    }

    private boolean filled(Container container, int from, int to) {
        for (int i = from; i < to; i++) {
            if (!parts.get(i).accepts(container.getItem(i))) {
                return false;
            }
        }
        return true;
    }

    public boolean isFilled(Container container, int slot) {
        return filled(container, slot, slot + 1);
    }

    public boolean isComplete(Container container) {
        return filled(container, 0, parts.size());
    }

    /** How far the explosion would reach right now, or zero if the bomb would not go off. */
    public int radius(Container container) {
        int max = maxRadius();
        return switch (this) {
            case IVY_MIKE -> !filled(container, 0, PRIMARY_PARTS) ? 0 : isComplete(container) ? max : Math.min(max, BombConfig.MAN_RADIUS.get());
            case TSAR_BOMBA -> {
                if (!filled(container, 0, PRIMARY_PARTS)) {
                    yield 0;
                }
                boolean firstStage = isFirstStageFilled(container);
                boolean secondStage = isSecondStageFilled(container);
                yield Math.max(1, firstStage && secondStage ? max : firstStage ? max / 2 : secondStage ? max / 3 : max / 5);
            }
            case N2_MINE -> {
                int charges = charges(container);
                yield charges == 0 ? 0 : Math.max(1, max * charges / parts.size());
            }
            default -> isComplete(container) ? max : 0;
        };
    }

    /** For the Tsar Bomba. */
    public boolean isFirstStageFilled(Container container) {
        return filled(container, PRIMARY_PARTS, PRIMARY_PARTS + 2);
    }

    /** For the Tsar Bomba. */
    public boolean isSecondStageFilled(Container container) {
        return filled(container, PRIMARY_PARTS + 2, PRIMARY_PARTS + 4);
    }

    public int charges(Container container) {
        int charges = 0;
        for (int i = 0; i < parts.size(); i++) {
            if (isFilled(container, i)) {
                charges++;
            }
        }
        return charges;
    }
}
