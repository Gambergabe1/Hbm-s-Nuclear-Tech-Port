package com.hbm.radar;

import com.hbm.attachment.HbmAttachmentAccess;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Looks for things in the sky. */
public final class Radar {
    private static final double CEILING = 10_000.0D;
    /** Radars do not work near someone with more of it. */
    private static final float JAMMING_DIGAMMA = 0.001F;
    private static final int TICKS_PER_SECOND = 20;

    private Radar() {
    }

    /** @param speed in blocks per second */
    public record Blip(RadarContact contact, BlockPos pos, int speed) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Blip> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(i -> RadarContact.values()[i], RadarContact::ordinal), Blip::contact,
            BlockPos.STREAM_CODEC, Blip::pos,
            ByteBufCodecs.VAR_INT, Blip::speed,
            Blip::new
        );

        public static Blip of(RadarContact contact, Entity entity) {
            return new Blip(contact, entity.blockPosition(), (int) (entity.getDeltaMovement().length() * TICKS_PER_SECOND));
        }
    }

    /** Everything above the given height that is either visible to radars or jams them. */
    public static List<Entity> scan(Level level, Vec3 center, int range, double floor) {
        AABB area = new AABB(center.x - range, floor, center.z - range, center.x + range, Math.max(floor, CEILING), center.z + range);
        return level.getEntities((Entity) null, area, entity -> entity.getY() >= floor && (jams(entity) || RadarContact.of(entity) != null));
    }

    public static boolean jams(Entity entity) {
        return entity instanceof LivingEntity living && HbmAttachmentAccess.living(living).getDigamma() > JAMMING_DIGAMMA;
    }

    /** Whether it is on its way down to somewhere around here. */
    public static boolean isComingDown(Entity entity, Vec3 to) {
        Vec3 motion = entity.getDeltaMovement();
        return motion.y <= 0.0D && (to.x - entity.getX()) * motion.x >= 0.0D && (to.z - entity.getZ()) * motion.z >= 0.0D;
    }

    /** For the detector that one can wear. */
    public static boolean warns(Level level, Vec3 pos, int range) {
        boolean found = false;
        for (Entity entity : scan(level, pos, range, level.getMinBuildHeight())) {
            if (jams(entity)) {
                return false;
            }
            found |= RadarContact.of(entity) != RadarContact.PLAYER && isComingDown(entity, pos);
        }
        return found;
    }
}
