package com.hbm.block.gas;

import com.hbm.armor.HbmHazardClass;
import com.hbm.attachment.HbmAttachmentAccess;
import com.hbm.gas.Outgassing;
import com.hbm.radiation.Contamination;
import com.hbm.radiation.Disease;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmDamageTypes;
import com.hbm.registry.HbmItems;
import com.hbm.registry.HbmMobEffects;
import com.hbm.util.HbmEffectUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.joml.Vector3f;

/** Drifts through the air until it thins out. Nobody can see it, unless they look through ash glasses. */
public final class GasBlock extends Block {
    /** How long a gas has to be breathed in, in ticks, before the lungs notice. */
    private static final int BREATH = 20;
    private static final float EXPLOSION = 3.0F;
    private static final int FUSE = 16;

    private final Kind kind;

    public enum Kind {
        RADON(0.1F, 0.8F, 0.1F, 20),
        RADON_DENSE(0.1F, 0.5F, 0.1F, 20),
        RADON_TOMB(0.1F, 0.3F, 0.1F, 600),
        MONOXIDE(0.1F, 0.1F, 0.1F, 100),
        ASBESTOS(0.6F, 0.6F, 0.5F, 10),
        COAL(0.2F, 0.2F, 0.2F, 4),
        FLAMMABLE(0.8F, 0.8F, 0.2F, 20),
        EXPLOSIVE(0.8F, 0.8F, 0.2F, 20);

        private final Vector3f color;
        /** How many random ticks it lasts on average. */
        private final int life;

        Kind(float red, float green, float blue, int life) {
            this.color = new Vector3f(red, green, blue);
            this.life = life;
        }

        public boolean burns() {
            return this == FLAMMABLE || this == EXPLOSIVE;
        }

        public boolean radioactive() {
            return this == RADON || this == RADON_DENSE || this == RADON_TOMB;
        }

        private Direction firstDirection(RandomSource random) {
            return switch (this) {
                case RADON, RADON_DENSE -> random.nextInt(5) == 0 ? Direction.UP : Direction.DOWN;
                case RADON_TOMB -> random.nextInt(3) == 0 ? Direction.UP : Direction.DOWN;
                case MONOXIDE -> Direction.DOWN;
                case ASBESTOS, COAL -> random.nextInt(5) == 0 ? Direction.DOWN : Direction.getRandom(random);
                case FLAMMABLE, EXPLOSIVE -> random.nextInt(3) == 0 ? (random.nextBoolean() ? Direction.UP : Direction.DOWN) : Direction.Plane.HORIZONTAL.getRandomDirection(random);
            };
        }

        private Direction secondDirection(RandomSource random) {
            return this == ASBESTOS || this == COAL ? firstDirection(random) : Direction.Plane.HORIZONTAL.getRandomDirection(random);
        }
    }

    public GasBlock(Kind kind, Properties properties) {
        super(properties.replaceable().noCollission().noOcclusion().noLootTable().instabreak().randomTicks().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY));
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return kind.burns();
    }

    // ---- what it does to those inside

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(level instanceof ServerLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        switch (kind) {
            case RADON -> irradiate(living, 0.05F);
            case RADON_DENSE -> irradiate(living, 0.5F);
            case RADON_TOMB -> {
                if (!irradiate(living, 5.0F)) {
                    living.removeEffect(HbmMobEffects.RADAWAY);
                    living.removeEffect(HbmMobEffects.RADX);
                }
            }
            case MONOXIDE -> {
                if (!HbmEffectUtil.isProtectedFrom(living, HbmHazardClass.GAS_MONOXIDE)) {
                    living.hurt(level.damageSources().source(HbmDamageTypes.MONOXIDE), 1.0F);
                }
            }
            case ASBESTOS, COAL -> {
                if (living instanceof Player player && player.hasInfiniteMaterials() || living.tickCount < BREATH) {
                    return;
                }
                Disease.breatheDust(living, kind == Kind.ASBESTOS ? 0.5F : 0.0F, kind == Kind.COAL ? 0.25F : 0.0F);
            }
            default -> {
            }
        }
    }

    /**
     * Without a mask it gets into the lungs, past any armor.
     *
     * @return whether a mask kept it out
     */
    private static boolean irradiate(LivingEntity living, float rads) {
        if (HbmEffectUtil.isProtectedFrom(living, HbmHazardClass.RAD_GAS)) {
            HbmEffectUtil.applyRadiation(living, rads);
            return true;
        }
        boolean spared = living instanceof Player player && (player.isCreative() || player.isSpectator());
        if (!spared && !HbmEffectUtil.isRadiationImmune(living)) {
            HbmAttachmentAccess.living(living).increaseRads(rads);
        }
        return false;
    }

    // ---- what it does by itself

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (kind.burns() && ignite(level, pos)) {
            return;
        }
        if (kind == Kind.RADON_DENSE && random.nextInt(10) == 0 && level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK)) {
            level.setBlockAndUpdate(pos.below(), HbmBlocks.WASTE_EARTH.get().defaultBlockState());
        } else if (kind == Kind.RADON_TOMB && random.nextInt(10) == 0) {
            wither(level, pos.below(), random);
        }
        if (random.nextInt(kind.life) == 0 && (!kind.burns() || level.isEmptyBlock(pos.below()))) {
            level.removeBlock(pos, false);
            BlockState ash = HbmBlocks.FALLOUT.get().defaultBlockState();
            if (kind == Kind.RADON_DENSE && ash.canSurvive(level, pos)) {
                level.setBlockAndUpdate(pos, ash);
            }
        } else if (random.nextBoolean() && !drift(state, level, pos, kind.firstDirection(random))) {
            drift(state, level, pos, kind.secondDirection(random));
        }
    }

    private static boolean drift(BlockState state, ServerLevel level, BlockPos pos, Direction direction) {
        if (!Outgassing.fill(level, pos.relative(direction), state)) {
            return false;
        }
        level.removeBlock(pos, false);
        return true;
    }

    private static void wither(ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState ground = level.getBlockState(pos);
        if (ground.is(Blocks.GRASS_BLOCK)) {
            level.setBlockAndUpdate(pos, (random.nextInt(5) == 0 ? Blocks.COARSE_DIRT : HbmBlocks.WASTE_EARTH.get()).defaultBlockState());
        } else if (ground.is(BlockTags.LEAVES) || Contamination.isPlant(ground)) {
            level.removeBlock(pos, false);
        }
    }

    // ---- fire

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos neighbourPos, boolean movedByPiston) {
        if (!level.isClientSide && kind.burns() && isNextToFire(level, pos)) {
            level.scheduleTick(pos, this, FUSE + level.random.nextInt(5));
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (kind.burns()) {
            ignite(level, pos);
        }
    }

    private boolean ignite(ServerLevel level, BlockPos pos) {
        if (!isNextToFire(level, pos)) {
            return false;
        }
        level.setBlockAndUpdate(pos, Blocks.FIRE.defaultBlockState());
        if (kind == Kind.EXPLOSIVE) {
            level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, EXPLOSION, true, Level.ExplosionInteraction.NONE);
        }
        return true;
    }

    private static boolean isNextToFire(Level level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            BlockPos neighbour = pos.relative(side);
            if (level.isLoaded(neighbour)) {
                BlockState state = level.getBlockState(neighbour);
                if (state.getBlock() instanceof BaseFireBlock || state.getBlock() instanceof TorchBlock || state.getFluidState().is(FluidTags.LAVA)) {
                    return true;
                }
            }
        }
        return false;
    }

    // ---- what can be seen of it

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() + random.nextDouble();
        double z = pos.getZ() + random.nextDouble();
        if (kind == Kind.RADON_DENSE) {
            level.addParticle(ParticleTypes.MYCELIUM, x, y, z, 0.0D, 0.0D, 0.0D);
        } else if (kind == Kind.COAL) {
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
        }
        for (Player player : level.players()) {
            if (player.isLocalPlayer() && player.getItemBySlot(EquipmentSlot.HEAD).is(HbmItems.ASHGLASSES.get())) {
                level.addParticle(new DustParticleOptions(kind.color, 4.0F), pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);
            }
        }
    }
}
