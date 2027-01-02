package com.hbm.door;

import com.hbm.block.PartCoordinates;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.core.Vec3i;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Doors of many blocks. All positions are those of a door seen by a player who looks north and has the front of it
 * before them: x goes to the right, y up, and z towards the player.
 */
public enum LargeDoor implements StringRepresentable {
    SMALL_HATCH(box(0, 0, 0), 30, new Sounds(null, null, HbmSoundEvents.BLOCK_DOOR_HATCH_OPEN, null, HbmSoundEvents.BLOCK_DOOR_HATCH_OPEN, null, 2.0F)) {
        @Override
        public float opensAt(int x, int y, int z) {
            return 0.0F;
        }

        @Override
        public float closesAt(int x, int y, int z) {
            return 1.0F;
        }

        @Override
        protected AABB openShape(int x, int y) {
            return new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 0.0625D);
        }

        @Override
        public boolean isLadder() {
            return true;
        }
    },
    SLIDING_SEAL_DOOR(box(0, 0, 1), 15, new Sounds(null, null, HbmSoundEvents.BLOCK_DOOR_SLIDING_SEAL_OPEN, null, HbmSoundEvents.BLOCK_DOOR_SLIDING_SEAL_OPEN, null, 1.0F)) {
        @Override
        public float opensAt(int x, int y, int z) {
            return 0.0F;
        }

        @Override
        protected AABB closedShape(int x, int y) {
            return SMALL_PANEL;
        }

        @Override
        protected AABB openShape(int x, int y) {
            return y == 0 ? SMALL_SILL : null;
        }
    },
    SLIDING_GATE_DOOR(box(0, 0, 1), 28, new Sounds(
        null, null,
        HbmSoundEvents.BLOCK_DOOR_SLIDING_SEAL_OPEN, HbmSoundEvents.BLOCK_DOOR_SLIDING_SEAL_STOP,
        HbmSoundEvents.BLOCK_DOOR_SLIDING_SEAL_OPEN, HbmSoundEvents.BLOCK_DOOR_SLIDING_SEAL_STOP, 3.0F
    )) {
        @Override
        public float opensAt(int x, int y, int z) {
            return 0.0F;
        }

        @Override
        protected AABB closedShape(int x, int y) {
            return SMALL_PANEL;
        }

        @Override
        protected AABB openShape(int x, int y) {
            return y == 0 ? SMALL_SILL : null;
        }
    },
    QE_CONTAINMENT(box(-1, 1, 2), 160, Sounds.moving(HbmSoundEvents.BLOCK_DOOR_WGH_START, HbmSoundEvents.BLOCK_DOOR_WGH_STOP)) {
        @Override
        public float opensAt(int x, int y, int z) {
            return y / 2.0F;
        }

        @Override
        protected AABB closedShape(int x, int y) {
            return new AABB(0.0D, 0.0D, 0.5D, 1.0D, 1.0D, 1.0D);
        }

        @Override
        protected AABB openShape(int x, int y) {
            return switch (y) {
                case 0 -> new AABB(0.0D, 0.0D, 0.5D, 1.0D, 0.1D, 1.0D);
                case 1 -> null;
                default -> new AABB(0.0D, 0.5D, 0.5D, 1.0D, 1.0D, 1.0D);
            };
        }
    },
    QE_SLIDING(box(-1, 0, 1), 10, new Sounds(
        HbmSoundEvents.BLOCK_DOOR_QE_SLIDING_OPENING, null, null, HbmSoundEvents.BLOCK_DOOR_QE_SLIDING_OPENED,
        null, HbmSoundEvents.BLOCK_DOOR_QE_SLIDING_SHUT, 2.0F
    )) {
        @Override
        public float opensAt(int x, int y, int z) {
            return -x;
        }

        @Override
        protected AABB closedShape(int x, int y) {
            return new AABB(0.0D, 0.0D, 0.875D, 1.0D, 1.0D, 1.0D);
        }

        @Override
        protected AABB openShape(int x, int y) {
            return x == 0 ? new AABB(0.875D, 0.0D, 0.875D, 1.0D, 1.0D, 1.0D) : new AABB(0.0D, 0.0D, 0.875D, 0.125D, 1.0D, 1.0D);
        }
    },
    FIRE_DOOR(box(-2, 1, 2), 160, new Sounds(
        HbmSoundEvents.BLOCK_DOOR_WGH_START, HbmSoundEvents.BLOCK_DOOR_ALARM6, null, HbmSoundEvents.BLOCK_DOOR_WGH_STOP,
        null, HbmSoundEvents.BLOCK_DOOR_WGH_STOP, 2.0F
    )) {
        @Override
        public float opensAt(int x, int y, int z) {
            return y / 2.0F;
        }

        @Override
        protected AABB openShape(int x, int y) {
            if (x == 1) {
                return new AABB(0.5D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
            } else if (x == -2) {
                return new AABB(0.0D, 0.0D, 0.0D, 0.5D, 1.0D, 1.0D);
            }
            return switch (y) {
                case 0 -> new AABB(0.0D, 0.0D, 0.0D, 1.0D, 0.1D, 1.0D);
                case 1 -> null;
                default -> new AABB(0.0D, 0.75D, 0.0D, 1.0D, 1.0D, 1.0D);
            };
        }
    },
    WATER_DOOR(box(-1, 1, 2), 60, new Sounds(
        HbmSoundEvents.BLOCK_DOOR_WGH_BIG_START, null, HbmSoundEvents.BLOCK_DOOR_LEVER, HbmSoundEvents.BLOCK_DOOR_WGH_BIG_STOP,
        null, HbmSoundEvents.BLOCK_DOOR_LEVER, 2.0F
    )) {
        /** First the bolts have to go back. */
        @Override
        public float opensAt(int x, int y, int z) {
            return (35.0F + 1.25F * (x + 1)) / 60.0F;
        }

        @Override
        protected AABB closedShape(int x, int y) {
            return SMALL_PANEL;
        }

        @Override
        protected AABB openShape(int x, int y) {
            return switch (y) {
                case 0 -> new AABB(0.0D, 0.0D, 0.75D, 1.0D, 0.15D, 1.0D);
                case 1 -> null;
                default -> new AABB(0.0D, 0.85D, 0.75D, 1.0D, 1.0D, 1.0D);
            };
        }
    },
    SECURE_ACCESS_DOOR(box(-2, 2, 4), 120, Sounds.moving(HbmSoundEvents.BLOCK_DOOR_GARAGE, HbmSoundEvents.BLOCK_DOOR_GARAGESTOP)) {
        @Override
        public float opensAt(int x, int y, int z) {
            return y == 0 ? NEVER : (y - 1) / 3.0F;
        }

        @Override
        protected AABB closedShape(int x, int y) {
            return y == 0 ? FULL : new AABB(0.0D, 0.0D, 0.375D, 1.0D, 1.0D, 0.625D);
        }

        @Override
        protected AABB openShape(int x, int y) {
            return switch (y) {
                case 1 -> new AABB(0.0D, 0.0D, 0.0D, 1.0D, 0.0625D, 1.0D);
                case 4 -> new AABB(0.0D, 0.5D, 0.15D, 1.0D, 1.0D, 0.85D);
                default -> null;
            };
        }
    },
    ROUND_AIRLOCK_DOOR(box(-2, 1, 3), 60, Sounds.moving(HbmSoundEvents.BLOCK_DOOR_GARAGE, HbmSoundEvents.BLOCK_DOOR_GARAGESTOP)) {
        @Override
        public float opensAt(int x, int y, int z) {
            return Math.abs(x + 0.5F) - 0.5F;
        }

        @Override
        protected AABB openShape(int x, int y) {
            if (x == 1) {
                return new AABB(0.4D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
            } else if (x == -2) {
                return new AABB(0.0D, 0.0D, 0.0D, 0.6D, 1.0D, 1.0D);
            }
            return switch (y) {
                case 0 -> new AABB(0.0D, 0.0D, 0.0D, 1.0D, 0.0625D, 1.0D);
                case 3 -> new AABB(0.0D, 0.5D, 0.0D, 1.0D, 1.0D, 1.0D);
                default -> null;
            };
        }
    },
    LARGE_VEHICLE_DOOR(box(-3, 3, 5), 60, Sounds.moving(HbmSoundEvents.BLOCK_DOOR_GARAGE, HbmSoundEvents.BLOCK_DOOR_GARAGESTOP)) {
        @Override
        public float opensAt(int x, int y, int z) {
            return Math.abs(x) / 3.0F;
        }

        @Override
        protected AABB openShape(int x, int y) {
            return switch (x) {
                case 3 -> new AABB(0.4D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
                case -3 -> new AABB(0.0D, 0.0D, 0.0D, 0.6D, 1.0D, 1.0D);
                default -> null;
            };
        }
    },
    TRANSITION_SEAL(box(-13, 12, 23), 480, new Sounds(
        null, null, HbmSoundEvents.BLOCK_DOOR_TRANSITIONSEAL, null, HbmSoundEvents.BLOCK_DOOR_TRANSITIONSEAL, null, 6.0F
    )) {
        @Override
        public float opensAt(int x, int y, int z) {
            return x < -10 || x > 9 || y < 2 || y > 21 ? NEVER : (y - 2) / 19.0F;
        }
    },
    SLIDING_BLAST_DOOR(box(-3, 3, 3), 24, Sounds.SLIDING_BLAST) {
        @Override
        public float opensAt(int x, int y, int z) {
            return slidingOpensAt(x);
        }

        @Override
        public float closesAt(int x, int y, int z) {
            return slidingClosesAt(x);
        }

        @Override
        protected AABB openShape(int x, int y) {
            return y == 3 ? UPPER_HALF : null;
        }

        @Override
        public Redstone redstone() {
            return Redstone.IGNORES;
        }

        @Override
        public int skins() {
            return 3;
        }
    },
    SLIDING_BLAST_DOOR_2(box(-3, 3, 3), 24, Sounds.SLIDING_BLAST) {
        @Override
        public float opensAt(int x, int y, int z) {
            return slidingOpensAt(x);
        }

        @Override
        public float closesAt(int x, int y, int z) {
            return slidingClosesAt(x);
        }

        @Override
        protected AABB openShape(int x, int y) {
            return y == 3 ? UPPER_HALF : null;
        }

        @Override
        public Redstone redstone() {
            return Redstone.IGNORES;
        }

        @Override
        public boolean hasKeypad() {
            return true;
        }
    },
    /** The cog rolls out of its frame, which is why the way is free and blocked again at once. */
    VAULT_DOOR(new BoundingBox(-2, 0, -1, 2, 4, 0), 120, Sounds.NONE) {
        @Override
        public boolean fills(Vec3i offset) {
            return offset.getZ() == 0 || offset.getY() == 0;
        }

        @Override
        public float opensAt(int x, int y, int z) {
            return z == 0 && Math.abs(x) <= 1 && y >= 1 && y <= 3 ? 0.0F : NEVER;
        }

        @Override
        public float closesAt(int x, int y, int z) {
            return 1.0F;
        }

        @Override
        public boolean isDetonatable() {
            return true;
        }

        /** Four cogs, each with eight labels. */
        @Override
        public int skins() {
            return 32;
        }

        @Nullable
        @Override
        public Cue cue(boolean opening, int tick) {
            int scrape = opening ? 0 : 80;
            int firstThud = opening ? 45 : 0;
            if (tick == scrape) {
                return new Cue(HbmSoundEvents.BLOCK_VAULT_SCRAPE_NEW, 1.0F, 1.0F);
            }
            return tick >= firstThud && tick <= firstThud + 70 && (tick - firstThud) % 10 == 0
                ? new Cue(HbmSoundEvents.BLOCK_VAULT_THUD_NEW, 1.0F, 1.0F)
                : null;
        }
    },
    BLAST_DOOR(box(0, 0, 6), 100, Sounds.NONE) {
        @Override
        public float opensAt(int x, int y, int z) {
            return y == 0 || y == 6 ? NEVER : (y - 1) / 5.0F;
        }

        @Override
        public boolean isDetonatable() {
            return true;
        }

        @Override
        public Redstone redstone() {
            return Redstone.TOGGLES;
        }

        @Override
        public boolean isLinked() {
            return true;
        }

        @Nullable
        @Override
        public Cue cue(boolean opening, int tick) {
            return switch (tick) {
                case 0 -> new Cue(HbmSoundEvents.BLOCK_REACTOR_START, 0.5F, 0.75F);
                case 100 -> new Cue(HbmSoundEvents.BLOCK_REACTOR_STOP, 0.5F, 1.0F);
                default -> null;
            };
        }
    },
    SILO_HATCH(new BoundingBox(-3, 0, -6, 3, 0, 0), 100, Sounds.NONE) {
        @Override
        public boolean fills(Vec3i offset) {
            return Math.abs(offset.getX()) + Math.abs(offset.getZ() + 3) < 5;
        }

        @Override
        public float opensAt(int x, int y, int z) {
            return Math.abs(x) <= 1 && Math.abs(z + 3) <= 1 ? 0.7F : NEVER;
        }

        @Override
        public float closesAt(int x, int y, int z) {
            return 0.5F;
        }

        @Override
        public boolean isDetonatable() {
            return true;
        }

        @Nullable
        @Override
        public Cue cue(boolean opening, int tick) {
            if (tick != 1) {
                return null;
            }
            return opening ? new Cue(HbmSoundEvents.BLOCK_DOOR_SILOOPEN, 4.0F, 1.0F) : new Cue(HbmSoundEvents.BLOCK_DOOR_SILOCLOSE, 3.0F, 1.0F);
        }
    };

    public static final StringRepresentable.EnumCodec<LargeDoor> CODEC = StringRepresentable.fromEnum(LargeDoor::values);
    /** For blocks that belong to the frame. */
    public static final float NEVER = Float.POSITIVE_INFINITY;
    public static final AABB FULL = new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
    private static final AABB UPPER_HALF = new AABB(0.0D, 0.5D, 0.0D, 1.0D, 1.0D, 1.0D);
    private static final AABB SMALL_PANEL = new AABB(0.0D, 0.0D, 0.75D, 1.0D, 1.0D, 1.0D);
    private static final AABB SMALL_SILL = new AABB(0.0D, 0.0D, 0.75D, 1.0D, 0.125D, 1.0D);
    /** Larger doors use one property for each axis. */
    private static final int MOST_PARTS = 128;

    /** What a redstone signal does. */
    public enum Redstone {
        IGNORES,
        /** Open as long as there is a signal. */
        HOLDS_OPEN,
        TOGGLES
    }

    /** A single sound at a certain time. */
    public record Cue(SoundEvent sound, float volume, float pitch) {
    }

    /** The loops play for as long as the door moves. */
    public record Sounds(
        @Nullable SoundEvent loop,
        @Nullable SoundEvent secondLoop,
        @Nullable SoundEvent startOpening,
        @Nullable SoundEvent opened,
        @Nullable SoundEvent startClosing,
        @Nullable SoundEvent closed,
        float volume
    ) {
        private static final Sounds NONE = new Sounds(null, null, null, null, null, null, 1.0F);
        private static final Sounds SLIDING_BLAST = new Sounds(
            HbmSoundEvents.BLOCK_DOOR_QE_SLIDING_OPENING, null, null, HbmSoundEvents.BLOCK_DOOR_QE_SLIDING_OPENED,
            null, HbmSoundEvents.BLOCK_DOOR_QE_SLIDING_SHUT, 2.0F
        );

        private static Sounds moving(SoundEvent loop, SoundEvent stop) {
            return new Sounds(loop, null, null, stop, null, stop, 2.0F);
        }
    }

    private final BoundingBox bounds;
    private final int duration;
    private final Sounds sounds;
    @Nullable
    private final PartCoordinates coordinates;
    @Nullable
    private final IntegerProperty part;

    LargeDoor(BoundingBox bounds, int duration, Sounds sounds) {
        this.bounds = bounds;
        this.duration = duration;
        this.sounds = sounds;
        int parts = bounds.getXSpan() * bounds.getYSpan() * bounds.getZSpan();
        coordinates = parts > MOST_PARTS ? PartCoordinates.of(bounds) : null;
        part = parts > MOST_PARTS ? null : IntegerProperty.create("part", 0, Math.max(parts - 1, 1));
    }

    private static BoundingBox box(int left, int right, int top) {
        return new BoundingBox(left, 0, 0, right, top, 0);
    }

    private static float slidingOpensAt(int x) {
        return Math.abs(x) == 3 ? NEVER : (12.0F + 4.0F * Math.abs(x)) / 24.0F;
    }

    private static float slidingClosesAt(int x) {
        return switch (Math.abs(x)) {
            case 0 -> 0.5F;
            case 1 -> 0.75F;
            default -> 11.0F / 12.0F;
        };
    }

    public BoundingBox bounds() {
        return bounds;
    }

    public int duration() {
        return duration;
    }

    public Sounds sounds() {
        return sounds;
    }

    @Nullable
    public PartCoordinates coordinates() {
        return coordinates;
    }

    @Nullable
    public IntegerProperty part() {
        return part;
    }

    public boolean fills(Vec3i offset) {
        return true;
    }

    /** How far the door has to be open for this block to let something through, or {@link #NEVER}. */
    public abstract float opensAt(int x, int y, int z);

    /** The same while it closes. */
    public float closesAt(int x, int y, int z) {
        return opensAt(x, y, z);
    }

    /** @param progress 0 if the door is closed, 1 if it is open */
    public final boolean isPassable(Vec3i offset, float progress, boolean closing) {
        float opensAt = opensAt(offset.getX(), offset.getY(), offset.getZ());
        if (opensAt == NEVER) {
            return false;
        }
        return closing ? progress > closesAt(offset.getX(), offset.getY(), offset.getZ()) : progress >= Mth.clamp(opensAt, 0.0F, 1.0F);
    }

    protected AABB closedShape(int x, int y) {
        return FULL;
    }

    /** What is left of a block that lets something through. */
    @Nullable
    protected AABB openShape(int x, int y) {
        return null;
    }

    /** @return null if there is nothing to touch */
    @Nullable
    public final AABB shape(Vec3i offset, boolean passable) {
        return passable ? openShape(offset.getX(), offset.getY()) : closedShape(offset.getX(), offset.getY());
    }

    public Redstone redstone() {
        return Redstone.HOLDS_OPEN;
    }

    /** Whether one can climb in it once it is open. */
    public boolean isLadder() {
        return false;
    }

    /** Whether a detonator moves it. */
    public boolean isDetonatable() {
        return false;
    }

    /** Whether doors next to each other move and are locked together. */
    public boolean isLinked() {
        return false;
    }

    public boolean hasKeypad() {
        return false;
    }

    /** How many different looks it has. */
    public int skins() {
        return 1;
    }

    /** Sounds other than {@link #sounds()}. */
    @Nullable
    public Cue cue(boolean opening, int tick) {
        return null;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
