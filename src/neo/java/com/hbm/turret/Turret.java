package com.hbm.turret;

import com.hbm.gun.Ammunition;
import com.hbm.gun.Gun;
import com.hbm.registry.HbmDataMaps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.ExtraCodecs.TagOrElementLocation;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * How a turret works; {@code data/hbm/data_maps/block/turrets.json}.
 *
 * @param ammo       items and item tags, each of which has to be in the ammunition data map too unless the turret is a
 *                   hitscan one; the turret needs no ammunition if there are none
 * @param magazine   makes the turret pause after a number of shots
 * @param hitscan    what it does instead of firing projectiles
 * @param fluid      what it burns instead of ammunition
 * @param upgradable whether the slots for ammunition take machine upgrades instead
 * @param autonomous whether it is always on, shoots at everyone and has no menu
 */
public record Turret(
    Sight sight,
    Energy energy,
    Fire fire,
    List<TagOrElementLocation> ammo,
    Optional<Magazine> magazine,
    Optional<Hitscan> hitscan,
    Optional<FluidFuel> fluid,
    boolean upgradable,
    boolean autonomous
) {
    private static final Codec<Float> NON_NEGATIVE = Codec.floatRange(0.0F, Float.MAX_VALUE);
    private static final Codec<Holder<SoundEvent>> SOUND = BuiltInRegistries.SOUND_EVENT.holderByNameCodec();

    public static final Codec<Turret> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Sight.CODEC.optionalFieldOf("sight", Sight.DEFAULT).forGetter(Turret::sight),
        Energy.CODEC.optionalFieldOf("energy", Energy.NONE).forGetter(Turret::energy),
        Fire.CODEC.fieldOf("fire").forGetter(Turret::fire),
        ExtraCodecs.TAG_OR_ELEMENT_ID.listOf().optionalFieldOf("ammo", List.of()).forGetter(Turret::ammo),
        Magazine.CODEC.optionalFieldOf("magazine").forGetter(Turret::magazine),
        Hitscan.CODEC.optionalFieldOf("hitscan").forGetter(Turret::hitscan),
        FluidFuel.CODEC.optionalFieldOf("fluid").forGetter(Turret::fluid),
        Codec.BOOL.optionalFieldOf("upgradable", false).forGetter(Turret::upgradable),
        Codec.BOOL.optionalFieldOf("autonomous", false).forGetter(Turret::autonomous)
    ).apply(instance, Turret::new));

    /**
     * What the turret can see and how it turns. Angles are in degrees.
     *
     * @param minRange     how close is too close
     * @param playerRange  replaces the range while the turret is set to shoot at players
     * @param elevation    how far up it can point
     * @param depression   how far down it can point
     * @param yawSpeed     per tick
     * @param pitchSpeed   per tick
     * @param tolerance    how far off target it may point and still shoot
     * @param thermal      whether it sees the invisible
     * @param throughWalls whether it needs no line of sight
     * @param only         the only creatures and things it shoots at
     */
    public record Sight(
        float range,
        float minRange,
        Optional<Float> playerRange,
        float elevation,
        float depression,
        float yawSpeed,
        float pitchSpeed,
        float tolerance,
        boolean thermal,
        boolean throughWalls,
        Optional<TagKey<EntityType<?>>> only
    ) {
        private static final Codec<Float> RANGE = Codec.floatRange(0.0F, 1024.0F);
        private static final Codec<Float> ANGLE = Codec.floatRange(0.0F, 180.0F);
        private static final Sight DEFAULT =
            new Sight(32.0F, 3.0F, Optional.empty(), 30.0F, 30.0F, 4.5F, 3.0F, 5.0F, true, false, Optional.empty());
        private static final Codec<Sight> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RANGE.optionalFieldOf("range", DEFAULT.range).forGetter(Sight::range),
            RANGE.optionalFieldOf("min_range", DEFAULT.minRange).forGetter(Sight::minRange),
            RANGE.optionalFieldOf("player_range").forGetter(Sight::playerRange),
            ANGLE.optionalFieldOf("elevation", DEFAULT.elevation).forGetter(Sight::elevation),
            ANGLE.optionalFieldOf("depression", DEFAULT.depression).forGetter(Sight::depression),
            ANGLE.optionalFieldOf("yaw_speed", DEFAULT.yawSpeed).forGetter(Sight::yawSpeed),
            ANGLE.optionalFieldOf("pitch_speed", DEFAULT.pitchSpeed).forGetter(Sight::pitchSpeed),
            ANGLE.optionalFieldOf("tolerance", DEFAULT.tolerance).forGetter(Sight::tolerance),
            Codec.BOOL.optionalFieldOf("thermal", true).forGetter(Sight::thermal),
            Codec.BOOL.optionalFieldOf("through_walls", false).forGetter(Sight::throughWalls),
            TagKey.hashedCodec(Registries.ENTITY_TYPE).optionalFieldOf("only").forGetter(Sight::only)
        ).apply(instance, Sight::new));
    }

    /** What it takes in HE: each tick while it is on, and on top of that for each shot. */
    public record Energy(int capacity, int perTick, int perShot) {
        private static final Energy NONE = new Energy(0, 0, 0);
        private static final Codec<Energy> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("capacity").forGetter(Energy::capacity),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("per_tick", 100).forGetter(Energy::perTick),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("per_shot", 0).forGetter(Energy::perShot)
        ).apply(instance, Energy::new));
    }

    /**
     * @param interval ticks from one shot to the next
     * @param spinUp   ticks it has to aim at something before the first shot
     * @param velocity what the speed of the ammunition is multiplied with
     * @param height   of the gun above the ground
     * @param barrel   how far from its pivot the gun ends
     * @param start    sound when it starts to aim
     * @param reload   sound halfway to the next shot, or when it opens a box with several shots
     */
    public record Fire(
        int interval,
        int spinUp,
        float velocity,
        float height,
        float barrel,
        Optional<Holder<SoundEvent>> sound,
        float volume,
        float pitch,
        Optional<Holder<SoundEvent>> start,
        Optional<Holder<SoundEvent>> reload
    ) {
        private static final Codec<Float> DISTANCE = Codec.floatRange(0.0F, 16.0F);
        private static final Codec<Fire> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("interval").forGetter(Fire::interval),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("spin_up", 0).forGetter(Fire::spinUp),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("velocity", 1.0F).forGetter(Fire::velocity),
            DISTANCE.optionalFieldOf("height", 1.5F).forGetter(Fire::height),
            DISTANCE.optionalFieldOf("barrel", 1.0F).forGetter(Fire::barrel),
            SOUND.optionalFieldOf("sound").forGetter(Fire::sound),
            NON_NEGATIVE.optionalFieldOf("volume", 1.0F).forGetter(Fire::volume),
            Codec.floatRange(0.5F, 2.0F).optionalFieldOf("pitch", 1.0F).forGetter(Fire::pitch),
            SOUND.optionalFieldOf("start_sound").forGetter(Fire::start),
            SOUND.optionalFieldOf("reload_sound").forGetter(Fire::reload)
        ).apply(instance, Fire::new));
    }

    /** @param reloadTime ticks from the last shot until it is full again */
    public record Magazine(int capacity, int reloadTime) {
        private static final Codec<Magazine> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 255).fieldOf("capacity").forGetter(Magazine::capacity),
            ExtraCodecs.POSITIVE_INT.fieldOf("reload_time").forGetter(Magazine::reloadTime)
        ).apply(instance, Magazine::new));
    }

    /**
     * Hits its target at once.
     *
     * @param chance     how likely a shot is to hit
     * @param relentless whether it hurts creatures again that have only just been hurt
     * @param fire       for how many seconds it sets the target on fire
     */
    public record Hitscan(FloatProvider damage, float chance, ResourceKey<DamageType> damageType, boolean relentless, int fire, Optional<Beam> beam) {
        private static final Codec<Hitscan> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            FloatProvider.codec(0.0F, Float.MAX_VALUE).fieldOf("damage").forGetter(Hitscan::damage),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("chance", 1.0F).forGetter(Hitscan::chance),
            ResourceKey.codec(Registries.DAMAGE_TYPE).fieldOf("damage_type").forGetter(Hitscan::damageType),
            Codec.BOOL.optionalFieldOf("relentless", false).forGetter(Hitscan::relentless),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("fire", 0).forGetter(Hitscan::fire),
            Beam.CODEC.optionalFieldOf("beam").forGetter(Hitscan::beam)
        ).apply(instance, Hitscan::new));
    }

    /** @param duration in ticks */
    public record Beam(TextColor color, float width, int duration) {
        private static final Codec<Beam> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            TextColor.CODEC.fieldOf("color").forGetter(Beam::color),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("width", 0.1F).forGetter(Beam::width),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", 3).forGetter(Beam::duration)
        ).apply(instance, Beam::new));
    }

    /**
     * Burns any fluid that a gas flare burns.
     *
     * @param capacity   in mB
     * @param perShot    in mB
     * @param ammunition what it fires
     * @param damage     of a projectile for each unit of heat in a mB of the fluid
     * @param refills    items that are fuel themselves
     */
    public record FluidFuel(int capacity, int perShot, Holder<Item> ammunition, float damage, List<Refill> refills) {
        private static final Codec<FluidFuel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("capacity").forGetter(FluidFuel::capacity),
            ExtraCodecs.POSITIVE_INT.fieldOf("per_shot").forGetter(FluidFuel::perShot),
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("ammunition").forGetter(FluidFuel::ammunition),
            NON_NEGATIVE.fieldOf("damage").forGetter(FluidFuel::damage),
            Refill.CODEC.listOf().optionalFieldOf("refills", List.of()).forGetter(FluidFuel::refills)
        ).apply(instance, FluidFuel::new));
    }

    public record Refill(Holder<Item> item, FluidStack fluid) {
        private static final Codec<Refill> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("item").forGetter(Refill::item),
            FluidStack.CODEC.fieldOf("fluid").forGetter(Refill::fluid)
        ).apply(instance, Refill::new));
    }

    /** Null if a data pack has taken the turret's entry away. */
    @Nullable
    public static Turret of(BlockState state) {
        return state.getBlockHolder().getData(HbmDataMaps.TURRETS);
    }

    /** Everything that works as ammunition, in the order in which a menu lists it. */
    public List<Item> ammoItems() {
        return Gun.resolve(ammo);
    }

    /** How many shots one item is good for. */
    public static int rounds(Item item) {
        Ammunition ammunition = Gun.ammunition(item);
        return ammunition == null ? 1 : ammunition.rounds();
    }
}
