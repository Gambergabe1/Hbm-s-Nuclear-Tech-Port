package com.hbm.safe;

import com.hbm.machine.BlockPattern;
import com.hbm.registry.HbmBlocks;

import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** What the Singularity-Anti-Fusion-Experiment, short S.A.F.E., is made of. */
public final class SafeReactor {
    public static final int COOLANT_CAPACITY = 128_000;
    public static final int FUEL_CAPACITY = 64_000;
    public static final long POWER_CAPACITY = 1_000_000_000_000L;

    /** How far the hatches are from the middle, and how high above the core. */
    public static final int HATCH_DISTANCE = 6;
    public static final int[] HATCH_HEIGHTS = {1, -3};

    private static final int RADIUS = 9;
    private static final int CORE_HEIGHT = 4;

    /** From the bottom to the top: scaffold (X), coolant tank (S), glass (T), magnet (M), hatch (H), computer (C) and core (#). */
    private static final String[][] LAYERS = {
        {
            "SSS             SSS",
            "SSS             SSS",
            "SSS             SSS",
            "        XXX        ",
            "        XXX        ",
            "                   ",
            "                   ",
            "       MMMMM       ",
            "   XX  MMMMM  XX   ",
            "   XX  MMMMM  XX   ",
            "   XX  MMMMM  XX   ",
            "       MMMMM       ",
            "                   ",
            "                   ",
            "        XXX        ",
            "        XXX        ",
            "SSS             SSS",
            "SSS             SSS",
            "SSS             SSS",
        },
        {
            "SSS             SSS",
            "STS             STS",
            "SSS             SSS",
            "        XHX        ",
            "        XXX        ",
            "       MMMMM       ",
            "      MMMMMMM      ",
            "     MMMMMMMMM     ",
            "   XXMMMMMMMMMXX   ",
            "   HXMMMMCMMMMXH   ",
            "   XXMMMMMMMMMXX   ",
            "     MMMMMMMMM     ",
            "      MMMMMMM      ",
            "       MMMMM       ",
            "        XXX        ",
            "        XHX        ",
            "SSS             SSS",
            "STS             STS",
            "SSS             SSS",
        },
        {
            "SSS             SSS",
            "STS             STS",
            "SSS             SSS",
            "        XXX        ",
            "       MMMMM       ",
            "      MMMMMMM      ",
            "     MMMMMMMMM     ",
            "    MMMM   MMMM    ",
            "   XMMM     MMMX   ",
            "   XMMM  C  MMMX   ",
            "   XMMM     MMMX   ",
            "    MMMM   MMMM    ",
            "     MMMMMMMMM     ",
            "      MMMMMMM      ",
            "       MMMMM       ",
            "        XXX        ",
            "SSS             SSS",
            "STS             STS",
            "SSS             SSS",
        },
        {
            "SSSX           XSSS",
            "STSX           XSTS",
            "SSSX    XXX    XSSS",
            "XXXX    XXX    XXXX",
            "      MMMMMMM      ",
            "     MMMMMMMMM     ",
            "    MMMM   MMMM    ",
            "    MMM     MMM    ",
            "  XXMM       MMXX  ",
            "  XXMM   C   MMXX  ",
            "  XXMM       MMXX  ",
            "    MMM     MMM    ",
            "    MMMM   MMMM    ",
            "     MMMMMMMMM     ",
            "      MMMMMMM      ",
            "XXXX    XXX    XXXX",
            "SSSX    XXX    XSSS",
            "STSX           XSTS",
            "SSSX           XSSS",
        },
        {
            "XXXXXXXXXXXXXXXXXXX",
            "XXXXXXXXXXXXXXXXXXX",
            "XXXXXXXXXXXXXXXXXXX",
            "XXXXXXXMMMMMXXXXXXX",
            "XXXXXMMMMMMMMMXXXXX",
            "XXXXMMMM   MMMMXXXX",
            "XXXXMMM     MMMXXXX",
            "XXXMMM       MMMXXX",
            "XXXMM         MMXXX",
            "XXXMM    #    MMXXX",
            "XXXMM         MMXXX",
            "XXXMMM       MMMXXX",
            "XXXXMMM     MMMXXXX",
            "XXXXMMMM   MMMMXXXX",
            "XXXXXMMMMMMMMMXXXXX",
            "XXXXXXXMMMMMXXXXXXX",
            "XXXXXXXXXXXXXXXXXXX",
            "XXXXXXXXXXXXXXXXXXX",
            "XXXXXXXXXXXXXXXXXXX",
        },
        {
            "                   ",
            "                   ",
            "                   ",
            "       MTHTM       ",
            "     MMMTMTMMM     ",
            "    MMM     MMM    ",
            "    MM       MM    ",
            "   MM         MM   ",
            "   TT         TT   ",
            "   HM         MH   ",
            "   TT         TT   ",
            "   MM         MM   ",
            "    MM       MM    ",
            "    MMM     MMM    ",
            "     MMMTMTMMM     ",
            "       MTHTM       ",
            "                   ",
            "                   ",
            "                   ",
        },
        {
            "                   ",
            "                   ",
            "                   ",
            "       MTTTM       ",
            "     MMMTTTMMM     ",
            "    MMM     MMM    ",
            "    MM       MM    ",
            "   MM         MM   ",
            "   TT         TT   ",
            "   TT         TT   ",
            "   TT         TT   ",
            "   MM         MM   ",
            "    MM       MM    ",
            "    MMM     MMM    ",
            "     MMMTTTMMM     ",
            "       MTTTM       ",
            "                   ",
            "                   ",
            "                   ",
        },
        {
            "                   ",
            "                   ",
            "                   ",
            "       MTTTM       ",
            "     MMMTTTMMM     ",
            "    MMM     MMM    ",
            "    MM       MM    ",
            "   MM         MM   ",
            "   TT         TT   ",
            "   TT         TT   ",
            "   TT         TT   ",
            "   MM         MM   ",
            "    MM       MM    ",
            "    MMM     MMM    ",
            "     MMMTTTMMM     ",
            "       MTTTM       ",
            "                   ",
            "                   ",
            "                   ",
        },
        {
            "                   ",
            "                   ",
            "                   ",
            "       MTTTM       ",
            "     MMMTTTMMM     ",
            "    MMMM   MMMM    ",
            "    MMM     MMM    ",
            "   MMM       MMM   ",
            "   TT         TT   ",
            "   TT         TT   ",
            "   TT         TT   ",
            "   MMM       MMM   ",
            "    MMM     MMM    ",
            "    MMMM   MMMM    ",
            "     MMMTTTMMM     ",
            "       MTTTM       ",
            "                   ",
            "                   ",
            "                   ",
        },
        {
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "      MMTTTMM      ",
            "     MMMTTTMMM     ",
            "    MMMM   MMMM    ",
            "    MMM     MMM    ",
            "    TT       TT    ",
            "    TT       TT    ",
            "    TT       TT    ",
            "    MMM     MMM    ",
            "    MMMM   MMMM    ",
            "     MMMTTTMMM     ",
            "      MMTTTMM      ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
        },
        {
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "       MTTTM       ",
            "      MMTTTMM      ",
            "     MMMTTTMMM     ",
            "    MMMM   MMMM    ",
            "    TTT     TTT    ",
            "    TTT     TTT    ",
            "    TTT     TTT    ",
            "    MMMM   MMMM    ",
            "     MMMTTTMMM     ",
            "      MMTTTMM      ",
            "       MTTTM       ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
        },
        {
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "       MTTTM       ",
            "      MMTTTMM      ",
            "     MMMTTTMMM     ",
            "     TTTTTTTTT     ",
            "     TTTTTTTTT     ",
            "     TTTTTTTTT     ",
            "     MMMTTTMMM     ",
            "      MMTTTMM      ",
            "       MTTTM       ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
        },
        {
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "       MTTTM       ",
            "       TTTTT       ",
            "       TTTTT       ",
            "       TTTTT       ",
            "       MTTTM       ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
            "                   ",
        },
    };

    public static final BlockPattern HULL = new BlockPattern(hull());

    private SafeReactor() {
    }

    private static Map<Vec3i, Supplier<? extends Block>> hull() {
        Map<Vec3i, Supplier<? extends Block>> blocks = new HashMap<>();
        for (int y = 0; y < LAYERS.length; y++) {
            for (int z = 0; z < LAYERS[y].length; z++) {
                for (int x = 0; x < LAYERS[y][z].length(); x++) {
                    Supplier<? extends Block> block = switch (LAYERS[y][z].charAt(x)) {
                        case 'X' -> HbmBlocks.FWATZ_SCAFFOLD;
                        case 'S' -> HbmBlocks.FWATZ_COOLER;
                        case 'T' -> HbmBlocks.FWATZ_TANK;
                        case 'M' -> HbmBlocks.FWATZ_CONDUCTOR;
                        case 'H' -> HbmBlocks.FWATZ_HATCH;
                        case 'C' -> HbmBlocks.FWATZ_COMPUTER;
                        default -> null;
                    };
                    if (block != null) {
                        blocks.put(new Vec3i(x - RADIUS, y - CORE_HEIGHT, z - RADIUS), block);
                    }
                }
            }
        }
        return Map.copyOf(blocks);
    }
}
