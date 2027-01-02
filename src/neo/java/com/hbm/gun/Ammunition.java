package com.hbm.gun;

import com.hbm.HbmNuclearTech;
import com.hbm.entity.effect.BlackHoleEntity;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * What an item does when a gun fires it.
 *
 * @param rounds      how many shots one item is good for in a magazine
 * @param projectiles how many projectiles leave the barrel at once
 * @param wear        how much a shot damages the gun
 */
public record Ammunition(Damage damage, int rounds, IntProvider projectiles, int wear, Flight flight, Look look, Hit hit, Impact impact) {
    /** {@code data/<namespace>/hbm/projectile}: what is fired without being an item, such as what bosses shoot. */
    public static final ResourceKey<Registry<Ammunition>> PROJECTILES =
        ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "projectile"));

    public static final Codec<Ammunition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Damage.CODEC.optionalFieldOf("damage", Damage.NONE).forGetter(Ammunition::damage),
        ExtraCodecs.POSITIVE_INT.optionalFieldOf("rounds", 1).forGetter(Ammunition::rounds),
        IntProvider.codec(1, 256).optionalFieldOf("projectiles", ConstantInt.of(1)).forGetter(Ammunition::projectiles),
        ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("wear", 10).forGetter(Ammunition::wear),
        Flight.CODEC.forGetter(Ammunition::flight),
        Look.CODEC.optionalFieldOf("look", Look.DEFAULT).forGetter(Ammunition::look),
        Hit.CODEC.optionalFieldOf("hit", Hit.NOTHING).forGetter(Ammunition::hit),
        Impact.CODEC.optionalFieldOf("impact", Impact.NOTHING).forGetter(Ammunition::impact)
    ).apply(instance, Ammunition::new));

    public static void registerProjectiles(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(PROJECTILES, CODEC, CODEC);
    }

    public static ResourceKey<Ammunition> projectile(String name) {
        return ResourceKey.create(PROJECTILES, ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, name));
    }

    public record Damage(float min, float max) {
        static final Damage NONE = new Damage(0.0F, 0.0F);
        private static final Codec<Damage> RANGE = RecordCodecBuilder.create(instance -> instance.group(
            GunCodecs.NON_NEGATIVE.fieldOf("min").forGetter(Damage::min),
            GunCodecs.NON_NEGATIVE.fieldOf("max").forGetter(Damage::max)
        ).apply(instance, Damage::new));
        static final Codec<Damage> CODEC = Codec.either(GunCodecs.NON_NEGATIVE, RANGE).xmap(
            either -> either.map(amount -> new Damage(amount, amount), range -> range),
            damage -> damage.min == damage.max ? Either.left(damage.min) : Either.right(damage)
        );

        public float sample(RandomSource random) {
            return Mth.lerp(random.nextFloat(), min, max);
        }
    }

    /**
     * How a projectile moves.
     *
     * @param velocity     a fifth of the speed of sound per unit is a good bullet; 1 makes two blocks per tick
     * @param spread       how far it strays from where the gun points, as a deviation of its direction
     * @param gravity      how much of its velocity it loses to gravity each tick
     * @param drag         what share of its velocity it loses to the air each tick
     * @param lifetime     in ticks; nothing comes out of the barrel at 0
     * @param pierces      whether it passes through creatures
     * @param breaksGlass  whether it shatters glass
     * @param breaksBlocks whether it breaks any block it hits
     * @param guided       whether it goes where its shooter looks
     * @param fuse         how close to a creature it goes off, in blocks, or 0 if it has to hit something
     */
    public record Flight(
        float velocity,
        float spread,
        double gravity,
        float drag,
        int lifetime,
        boolean pierces,
        boolean breaksGlass,
        boolean breaksBlocks,
        boolean guided,
        float fuse,
        Optional<Ricochet> ricochet,
        Optional<Homing> homing,
        Optional<Split> split,
        Optional<Volley> volley,
        Optional<ParticleOptions> particle
    ) {
        static final MapCodec<Flight> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("velocity", 5.0F).forGetter(Flight::velocity),
            GunCodecs.NON_NEGATIVE.optionalFieldOf("spread", 0.005F).forGetter(Flight::spread),
            Codec.DOUBLE.optionalFieldOf("gravity", 0.0D).forGetter(Flight::gravity),
            GunCodecs.CHANCE.optionalFieldOf("drag", 0.0F).forGetter(Flight::drag),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("lifetime", 100).forGetter(Flight::lifetime),
            Codec.BOOL.optionalFieldOf("pierces", false).forGetter(Flight::pierces),
            Codec.BOOL.optionalFieldOf("breaks_glass", false).forGetter(Flight::breaksGlass),
            Codec.BOOL.optionalFieldOf("breaks_blocks", false).forGetter(Flight::breaksBlocks),
            Codec.BOOL.optionalFieldOf("guided", false).forGetter(Flight::guided),
            Codec.floatRange(0.0F, 16.0F).optionalFieldOf("fuse", 0.0F).forGetter(Flight::fuse),
            Ricochet.CODEC.optionalFieldOf("ricochet").forGetter(Flight::ricochet),
            Homing.CODEC.optionalFieldOf("homing").forGetter(Flight::homing),
            Split.CODEC.optionalFieldOf("split").forGetter(Flight::split),
            Volley.CODEC.optionalFieldOf("volley").forGetter(Flight::volley),
            ParticleTypes.CODEC.optionalFieldOf("particle").forGetter(Flight::particle)
        ).apply(instance, Flight::new));
    }

    /**
     * @param angle       up to what angle to the surface, in degrees, it bounces off like a bullet
     * @param chance      how likely it is to do so
     * @param steepChance how likely it is to bounce off at any angle
     * @param speed       how much of its speed is left afterwards
     * @param cuts        whether it goes through wood, plants and glass on the way
     */
    public record Ricochet(float angle, float chance, float steepChance, float speed, boolean cuts, Optional<Holder<SoundEvent>> sound) {
        static final Codec<Ricochet> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.0F, 90.0F).optionalFieldOf("angle", 5.0F).forGetter(Ricochet::angle),
            GunCodecs.CHANCE.optionalFieldOf("chance", 0.95F).forGetter(Ricochet::chance),
            GunCodecs.CHANCE.optionalFieldOf("steep_chance", 0.02F).forGetter(Ricochet::steepChance),
            GunCodecs.CHANCE.optionalFieldOf("speed", 0.8F).forGetter(Ricochet::speed),
            Codec.BOOL.optionalFieldOf("cuts", false).forGetter(Ricochet::cuts),
            BuiltInRegistries.SOUND_EVENT.holderByNameCodec().optionalFieldOf("sound").forGetter(Ricochet::sound)
        ).apply(instance, Ricochet::new));
    }

    /** @param angle how far from its path a target may be, in degrees */
    public record Homing(double range, float angle) {
        static final Codec<Homing> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.doubleRange(1.0D, 256.0D).optionalFieldOf("range", 200.0D).forGetter(Homing::range),
            Codec.floatRange(0.0F, 180.0F).optionalFieldOf("angle", 45.0F).forGetter(Homing::angle)
        ).apply(instance, Homing::new));
    }

    public record Payload(Holder<Item> ammo, int count) {
        static final Codec<Payload> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("ammo").forGetter(Payload::ammo),
            Codec.intRange(1, 256).optionalFieldOf("count", 1).forGetter(Payload::count)
        ).apply(instance, Payload::new));
    }

    /**
     * Breaks up into other projectiles in flight.
     *
     * @param after   in ticks
     * @param falls   whether the pieces drop instead of going on
     */
    public record Split(int after, List<Payload> into, float speed, float spread, boolean falls) {
        static final Codec<Split> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("after").forGetter(Split::after),
            ExtraCodecs.nonEmptyList(Payload.CODEC.listOf()).fieldOf("into").forGetter(Split::into),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("speed", 0.25F).forGetter(Split::speed),
            GunCodecs.NON_NEGATIVE.optionalFieldOf("spread", 0.1F).forGetter(Split::spread),
            Codec.BOOL.optionalFieldOf("falls", false).forGetter(Split::falls)
        ).apply(instance, Split::new));
    }

    /**
     * Shoots at every player around in flight.
     *
     * @param interval in ticks
     */
    public record Volley(ResourceKey<Ammunition> projectile, int interval, double range, float speed, float spread) {
        static final Codec<Volley> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(PROJECTILES).fieldOf("projectile").forGetter(Volley::projectile),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("interval", 10).forGetter(Volley::interval),
            Codec.doubleRange(1.0D, 128.0D).optionalFieldOf("range", 50.0D).forGetter(Volley::range),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("speed", 1.0F).forGetter(Volley::speed),
            GunCodecs.NON_NEGATIVE.optionalFieldOf("spread", 0.0F).forGetter(Volley::spread)
        ).apply(instance, Volley::new));
    }

    public enum Shape implements StringRepresentable {
        NONE, BULLET, PELLET, FLECHETTE, BOLT, DART, ROCKET, SAW_BLADE, GRENADE, NUKE, MIRV, BALEFLARE, ORB, METEOR;

        static final Codec<Shape> CODEC = StringRepresentable.fromEnum(Shape::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * @param texture replaces the usual one of the shape
     * @param color   of bolts and orbs; they have a random one without it
     */
    public record Look(Shape shape, Optional<ResourceLocation> texture, Optional<TextColor> color) {
        static final Look DEFAULT = new Look(Shape.BULLET, Optional.empty(), Optional.empty());
        static final Codec<Look> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Shape.CODEC.optionalFieldOf("shape", Shape.BULLET).forGetter(Look::shape),
            ResourceLocation.CODEC.optionalFieldOf("texture").forGetter(Look::texture),
            TextColor.CODEC.optionalFieldOf("color").forGetter(Look::color)
        ).apply(instance, Look::new));
    }

    public record Effect(Holder<MobEffect> id, int duration, int amplifier, float chance) {
        static final Codec<Effect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf("id").forGetter(Effect::id),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("duration", 200).forGetter(Effect::duration),
            ExtraCodecs.UNSIGNED_BYTE.optionalFieldOf("amplifier", 0).forGetter(Effect::amplifier),
            GunCodecs.CHANCE.optionalFieldOf("chance", 1.0F).forGetter(Effect::chance)
        ).apply(instance, Effect::new));

        public void applyTo(LivingEntity target) {
            if (chance >= 1.0F || target.getRandom().nextFloat() < chance) {
                target.addEffect(new MobEffectInstance(id, duration, amplifier));
            }
        }
    }

    /**
     * What happens to a creature that is hit, besides the damage.
     *
     * @param fire             for how many seconds it burns; a projectile with any also sets fire to what it lands on
     * @param trueDamage       health it loses whatever it wears
     * @param radiation        in RAD
     * @param armorDamage      wears down its armor
     * @param killChance       how likely it is to drop dead
     * @param cures            whether it loses all its effects, good and bad
     * @param emptiesInventory whether players drop everything they carry
     * @param drops            what comes down on it from above
     */
    public record Hit(int fire, List<Effect> effects, float trueDamage, float radiation, int armorDamage, float killChance, boolean cures, boolean emptiesInventory, Optional<FallingStructure> drops) {
        static final Hit NOTHING = new Hit(0, List.of(), 0.0F, 0.0F, 0, 0.0F, false, false, Optional.empty());
        static final Codec<Hit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("fire", 0).forGetter(Hit::fire),
            Effect.CODEC.listOf().optionalFieldOf("effects", List.of()).forGetter(Hit::effects),
            GunCodecs.NON_NEGATIVE.optionalFieldOf("true_damage", 0.0F).forGetter(Hit::trueDamage),
            GunCodecs.NON_NEGATIVE.optionalFieldOf("radiation", 0.0F).forGetter(Hit::radiation),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("armor_damage", 0).forGetter(Hit::armorDamage),
            GunCodecs.CHANCE.optionalFieldOf("kill_chance", 0.0F).forGetter(Hit::killChance),
            Codec.BOOL.optionalFieldOf("cures", false).forGetter(Hit::cures),
            Codec.BOOL.optionalFieldOf("empties_inventory", false).forGetter(Hit::emptiesInventory),
            FallingStructure.CODEC.optionalFieldOf("drops").forGetter(Hit::drops)
        ).apply(instance, Hit::new));
    }

    /**
     * What happens where a projectile ends up.
     *
     * @param nuclear      radius of a nuclear explosion, in blocks
     * @param energySphere a schrabidium or solinium explosion
     * @param lightning    whether lightning strikes
     * @param places       what it leaves behind
     * @param annihilates  radius in which every block is gone, in blocks
     * @param emp          radius in which machines lose their energy, in blocks
     * @param shrapnel     how many splinters fly off
     * @param freezes      radius in which everything turns to ice and snow, in blocks
     * @param jolt         how hard it shakes blocks loose
     */
    public record Impact(
        Optional<Explosion> explosion,
        int nuclear,
        EnergySphere energySphere,
        int annihilates,
        int emp,
        int shrapnel,
        boolean mushroomCloud,
        Optional<Burst> burst,
        Optional<GasCloud> gas,
        Optional<Barrage> barrage,
        Optional<BlackHole> blackHole,
        int freezes,
        float jolt,
        Optional<Spray> particles,
        boolean lightning,
        List<Placement> places
    ) {
        public static final Impact NOTHING = new Impact(
            Optional.empty(), 0, EnergySphere.NONE, 0, 0, 0, false, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), 0, 0.0F,
            Optional.empty(), false, List.of());
        private static final Codec<Integer> RADIUS = Codec.intRange(0, 256);
        public static final MapCodec<Impact> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Explosion.CODEC.optionalFieldOf("explosion").forGetter(Impact::explosion),
            RADIUS.optionalFieldOf("nuclear", 0).forGetter(Impact::nuclear),
            EnergySphere.CODEC.optionalFieldOf("energy_sphere", EnergySphere.NONE).forGetter(Impact::energySphere),
            Codec.intRange(0, 32).optionalFieldOf("annihilates", 0).forGetter(Impact::annihilates),
            Codec.intRange(0, 128).optionalFieldOf("emp", 0).forGetter(Impact::emp),
            RADIUS.optionalFieldOf("shrapnel", 0).forGetter(Impact::shrapnel),
            Codec.BOOL.optionalFieldOf("mushroom_cloud", false).forGetter(Impact::mushroomCloud),
            Burst.CODEC.optionalFieldOf("burst").forGetter(Impact::burst),
            GasCloud.CODEC.optionalFieldOf("gas").forGetter(Impact::gas),
            Barrage.CODEC.optionalFieldOf("barrage").forGetter(Impact::barrage),
            BlackHole.CODEC.optionalFieldOf("black_hole").forGetter(Impact::blackHole),
            Codec.intRange(0, 32).optionalFieldOf("freezes", 0).forGetter(Impact::freezes),
            GunCodecs.NON_NEGATIVE.optionalFieldOf("jolt", 0.0F).forGetter(Impact::jolt),
            Spray.CODEC.optionalFieldOf("particles").forGetter(Impact::particles),
            Codec.BOOL.optionalFieldOf("lightning", false).forGetter(Impact::lightning),
            Placement.CODEC.listOf().optionalFieldOf("places", List.of()).forGetter(Impact::places)
        ).apply(instance, Impact::new));
        public static final Codec<Impact> CODEC = MAP_CODEC.codec();

        private static Impact of(Optional<Explosion> explosion, int nuclear, int energySphere, Optional<BlackHole> blackHole) {
            return new Impact(
                explosion, nuclear, new EnergySphere(energySphere, false), 0, 0, 0, false, Optional.empty(), Optional.empty(), Optional.empty(), blackHole, 0, 0.0F,
                Optional.empty(), false, List.of());
        }

        static Impact explosion(float radius) {
            return of(Optional.of(new Explosion(radius, true, true, false)), 0, 0, Optional.empty());
        }

        static Impact nuclear(int radius) {
            return of(Optional.empty(), radius, 0, Optional.empty());
        }

        static Impact energySphere(int radius) {
            return of(Optional.empty(), 0, radius, Optional.empty());
        }

        static Impact blackHole(float size, BlackHoleEntity.Kind kind) {
            return of(Optional.empty(), 0, 0, Optional.of(new BlackHole(size, kind)));
        }
    }

    /**
     * @param breaksBlocks   whether it damages the world
     * @param hurtsCreatures whether it damages anything else
     * @param balefire       whether it leaves balefire behind
     */
    public record Explosion(float radius, boolean breaksBlocks, boolean hurtsCreatures, boolean balefire) {
        static final Codec<Explosion> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_FLOAT.fieldOf("radius").forGetter(Explosion::radius),
            Codec.BOOL.optionalFieldOf("breaks_blocks", true).forGetter(Explosion::breaksBlocks),
            Codec.BOOL.optionalFieldOf("hurts_creatures", true).forGetter(Explosion::hurtsCreatures),
            Codec.BOOL.optionalFieldOf("balefire", false).forGetter(Explosion::balefire)
        ).apply(instance, Explosion::new));
    }

    /**
     * @param radius    in blocks; none if 0
     * @param cleansing whether it only takes what is radioactive, as solinium does
     */
    public record EnergySphere(int radius, boolean cleansing) {
        static final EnergySphere NONE = new EnergySphere(0, false);
        private static final Codec<Integer> RADIUS = Codec.intRange(0, 256);
        /** Just a number means a schrabidium explosion. */
        static final Codec<EnergySphere> CODEC = Codec.either(
            RADIUS,
            RecordCodecBuilder.<EnergySphere>create(instance -> instance.group(
                RADIUS.fieldOf("radius").forGetter(EnergySphere::radius),
                Codec.BOOL.optionalFieldOf("cleansing", false).forGetter(EnergySphere::cleansing)
            ).apply(instance, EnergySphere::new))
        ).xmap(
            either -> either.map(radius -> new EnergySphere(radius, false), sphere -> sphere),
            sphere -> sphere.cleansing() ? Either.right(sphere) : Either.left(sphere.radius())
        );
    }

    /**
     * Puts blocks where there is nothing in the way.
     *
     * @param onGround whether only on top of other blocks
     */
    public record Placement(BlockState block, int radius, boolean onGround, float chance) {
        private static final Codec<BlockState> BLOCK = Codec.withAlternative(
            BlockState.CODEC, BuiltInRegistries.BLOCK.byNameCodec().xmap(Block::defaultBlockState, BlockState::getBlock));
        static final Codec<Placement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BLOCK.fieldOf("block").forGetter(Placement::block),
            Codec.intRange(0, 32).fieldOf("radius").forGetter(Placement::radius),
            Codec.BOOL.optionalFieldOf("on_ground", false).forGetter(Placement::onGround),
            GunCodecs.CHANCE.optionalFieldOf("chance", 1.0F).forGetter(Placement::chance)
        ).apply(instance, Placement::new));
    }

    /**
     * Affects every creature around that the projectile can see, once.
     *
     * @param heat fire damage at a distance of one block, which gets weaker further away
     */
    public record Burst(double radius, int fire, float heat, List<Effect> effects, Optional<Holder<SoundEvent>> sound) {
        static final Codec<Burst> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.doubleRange(0.0D, 64.0D).fieldOf("radius").forGetter(Burst::radius),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("fire", 0).forGetter(Burst::fire),
            GunCodecs.NON_NEGATIVE.optionalFieldOf("heat", 0.0F).forGetter(Burst::heat),
            Effect.CODEC.listOf().optionalFieldOf("effects", List.of()).forGetter(Burst::effects),
            BuiltInRegistries.SOUND_EVENT.holderByNameCodec().optionalFieldOf("sound").forGetter(Burst::sound)
        ).apply(instance, Burst::new));
    }

    /** Stays for a while and affects whoever is in it. */
    public record GasCloud(float radius, int duration, List<Effect> effects, TextColor color) {
        public static final Codec<GasCloud> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.0F, 32.0F).fieldOf("radius").forGetter(GasCloud::radius),
            ExtraCodecs.POSITIVE_INT.fieldOf("duration").forGetter(GasCloud::duration),
            Effect.CODEC.listOf().optionalFieldOf("effects", List.of()).forGetter(GasCloud::effects),
            TextColor.CODEC.optionalFieldOf("color", TextColor.fromRgb(0xFFFFFF)).forGetter(GasCloud::color)
        ).apply(instance, GasCloud::new));
    }

    /** Calls projectiles down from above. */
    public record Barrage(Holder<Item> ammo, int count, double height, double radius, float speed, float spread) {
        static final Codec<Barrage> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("ammo").forGetter(Barrage::ammo),
            Codec.intRange(1, 256).optionalFieldOf("count", 1).forGetter(Barrage::count),
            Codec.doubleRange(1.0D, 128.0D).optionalFieldOf("height", 30.0D).forGetter(Barrage::height),
            Codec.doubleRange(0.0D, 64.0D).optionalFieldOf("radius", 0.0D).forGetter(Barrage::radius),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("speed", 1.0F).forGetter(Barrage::speed),
            GunCodecs.NON_NEGATIVE.optionalFieldOf("spread", 0.0F).forGetter(Barrage::spread)
        ).apply(instance, Barrage::new));
    }

    /** @param size a radius in blocks; it reaches thirty times as far */
    public record BlackHole(float size, BlackHoleEntity.Kind kind) {
        static final Codec<BlackHole> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.05F, 16.0F).fieldOf("size").forGetter(BlackHole::size),
            BlackHoleEntity.Kind.CODEC.optionalFieldOf("kind", BlackHoleEntity.Kind.BLACK_HOLE).forGetter(BlackHole::kind)
        ).apply(instance, BlackHole::new));
    }

    public record Spray(ParticleOptions type, int count, double speed) {
        static final Codec<Spray> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ParticleTypes.CODEC.fieldOf("type").forGetter(Spray::type),
            Codec.intRange(1, 1000).optionalFieldOf("count", 15).forGetter(Spray::count),
            Codec.doubleRange(0.0D, 10.0D).optionalFieldOf("speed", 0.1D).forGetter(Spray::speed)
        ).apply(instance, Spray::new));
    }

    /** What a gun changes about whatever it fires. */
    public record Modifiers(
        float damage,
        float velocity,
        float spread,
        int fire,
        boolean guided,
        Optional<IntProvider> projectiles,
        Optional<Homing> homing,
        Optional<Look> look,
        Optional<ParticleOptions> particle,
        Optional<Impact> impact
    ) {
        static final Modifiers NONE = new Modifiers(
            1.0F, 1.0F, 1.0F, 0, false, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        static final Codec<Modifiers> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            GunCodecs.NON_NEGATIVE.optionalFieldOf("damage", 1.0F).forGetter(Modifiers::damage),
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("velocity", 1.0F).forGetter(Modifiers::velocity),
            GunCodecs.NON_NEGATIVE.optionalFieldOf("spread", 1.0F).forGetter(Modifiers::spread),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("fire", 0).forGetter(Modifiers::fire),
            Codec.BOOL.optionalFieldOf("guided", false).forGetter(Modifiers::guided),
            IntProvider.codec(1, 256).optionalFieldOf("projectiles").forGetter(Modifiers::projectiles),
            Homing.CODEC.optionalFieldOf("homing").forGetter(Modifiers::homing),
            Look.CODEC.optionalFieldOf("look").forGetter(Modifiers::look),
            ParticleTypes.CODEC.optionalFieldOf("particle").forGetter(Modifiers::particle),
            Impact.CODEC.optionalFieldOf("impact").forGetter(Modifiers::impact)
        ).apply(instance, Modifiers::new));
    }

    Ammunition with(Impact impact) {
        return new Ammunition(damage, rounds, projectiles, wear, flight, look, hit, impact);
    }

    public Ammunition with(Modifiers modifiers) {
        if (modifiers.equals(Modifiers.NONE)) {
            return this;
        }
        return new Ammunition(
            new Damage(damage.min * modifiers.damage, damage.max * modifiers.damage),
            rounds,
            modifiers.projectiles.orElse(projectiles),
            wear,
            new Flight(
                flight.velocity * modifiers.velocity,
                flight.spread * modifiers.spread,
                flight.gravity,
                flight.drag,
                flight.lifetime,
                flight.pierces,
                flight.breaksGlass,
                flight.breaksBlocks,
                flight.guided || modifiers.guided,
                flight.fuse,
                modifiers.guided ? Optional.empty() : flight.ricochet,
                modifiers.homing.or(flight::homing),
                flight.split,
                flight.volley,
                modifiers.particle.or(flight::particle)
            ),
            modifiers.look.orElse(look),
            new Hit(Math.max(hit.fire, modifiers.fire), hit.effects, hit.trueDamage, hit.radiation, hit.armorDamage, hit.killChance, hit.cures, hit.emptiesInventory, hit.drops),
            modifiers.impact.orElse(impact)
        );
    }
}
