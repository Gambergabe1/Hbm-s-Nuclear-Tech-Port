package com.hbm.blockentity;

import com.hbm.api.energy.HbmEnergyHelper;
import com.hbm.api.fluid.HbmFluidTank;
import com.hbm.api.fluid.MachineFluidHandler;
import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.block.SmallTurretBlock;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.gun.Ammunition;
import com.hbm.gun.Gun;
import com.hbm.machine.MachineUpgrades;
import com.hbm.menu.TurretMenu;
import com.hbm.menu.slot.FluidContainerSlot;
import com.hbm.network.payload.BeamPayload;
import com.hbm.network.payload.TurretStatePayload;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmDataMaps;
import com.hbm.registry.HbmTags;
import com.hbm.turret.Turret;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Looks for targets and shoots at them. How it does so is up to its {@link Turret}. */
public final class TurretBlockEntity extends AbstractPoweredMachineBlockEntity {
    public static final int SLOT_AMMO = 1;
    public static final int AMMO_SLOTS = 9;
    public static final int SLOT_CHIP = SLOT_AMMO + AMMO_SLOTS;
    public static final int SLOT_COUNT = SLOT_CHIP + 1;
    /** The last slot for ammunition of a turret that burns a fluid takes the emptied containers. */
    private static final int SLOT_EMPTIED = SLOT_CHIP - 1;

    public static final int ON = 1;
    public static final int PLAYERS = 1 << 1;
    public static final int ANIMALS = 1 << 2;
    public static final int MOBS = 1 << 3;
    public static final int MACHINES = 1 << 4;
    private static final int EVERYTHING = PLAYERS | ANIMALS | MOBS | MACHINES;
    /** The menu gets the number of kills in the bits above the settings. */
    public static final int SETTING_BITS = 5;
    private static final int MAX_SHOWN_KILLS = 2047;

    public static final int MAX_NAME_LENGTH = 25;
    private static final int MAX_NAMES = 64;
    private static final TagKey<EntityType<?>> TURRET_MACHINES = HbmTags.modEntityType("turret_machines");
    private static final TagKey<EntityType<?>> TURRET_IGNORED = HbmTags.modEntityType("turret_ignored");
    private static final int SCAN_INTERVAL = 10;
    /** How much farther than its range a target has to go to be lost. */
    private static final float LEASH = 1.1F;
    private static final float MUZZLE_SPEED = 2.0F;
    /** How long a turret waits after it has set off a nuclear explosion, in ticks. */
    private static final int NUCLEAR_INTERVAL = 60;
    /** How long the turret stays with its controller after the last command, in ticks. */
    private static final int CONTROL_TIME = 5;
    private static final float ANGLE_MARGIN = 0.01F;

    private int settings;
    private int kills;
    private float yaw;
    private float pitch;
    /** What is left of the item that was opened last, and of which kind it was. */
    private int rounds;
    private Item openedAmmo = Items.AIR;
    /** How many shots are left in the magazine. */
    private int loaded;
    private int reloading;
    private int cooldown;
    private int spin;
    private int reloadSoundIn;
    /** Small turrets have no slot for a chip, so they remember what was on it. */
    private List<String> whitelist = List.of();
    private final HbmFluidTank tank = new HbmFluidTank(1, fluid -> fluid.getFluidHolder().getData(HbmDataMaps.FLARE_FUELS) != null).setChangeListener(this::setChanged);
    private final MachineFluidHandler fluidHandler = new MachineFluidHandler(List.of(tank), List.of());

    @Nullable
    private Entity target;
    private boolean firedAtTarget;
    @Nullable
    private Vec3 commandedPoint;
    private long commandedUntil;

    private boolean engaged;
    private float lastYaw;
    private float lastPitch;
    private float clientYaw;
    private float clientPitch;
    private float barrelAngle;
    private float lastBarrelAngle;
    private float barrelSpeed;
    private float recoil;
    private float lastRecoil;

    public TurretBlockEntity(BlockPos pos, BlockState blockState) {
        super(HbmBlockEntityTypes.TURRET.get(), pos, blockState, SLOT_COUNT, capacity(blockState));
        settings = isSmall() ? EVERYTHING : MOBS | MACHINES;
        yaw = blockState.getValue(HorizontalDirectionalBlock.FACING).toYRot();
        lastYaw = yaw;
        clientYaw = yaw;
    }

    private static int capacity(BlockState state) {
        Turret turret = Turret.of(state);
        return turret == null ? 0 : turret.energy().capacity();
    }

    /** Null if a data pack has removed the turret's data. */
    @Nullable
    public Turret turret() {
        return Turret.of(getBlockState());
    }

    private boolean isSmall() {
        return getBlockState().getBlock() instanceof SmallTurretBlock;
    }

    // ---- Where it is and where it points

    /** What the gun turns around. */
    private Vec3 pivot(Turret turret) {
        Vec3 center = getBlockState().getBlock() instanceof AbstractMultiblockMachineBlock block
            ? block.boundsInWorld(getBlockState(), worldPosition).getCenter()
            : worldPosition.getCenter();
        return new Vec3(center.x, worldPosition.getY() + turret.fire().height(), center.z);
    }

    private Vec3 direction() {
        return Vec3.directionFromRotation(-pitch, yaw);
    }

    private static float pitchTo(Vec3 path) {
        return (float) (Mth.atan2(path.y, path.horizontalDistance()) * Mth.RAD_TO_DEG);
    }

    /** Returns whether the turret points close enough to the given point. */
    private boolean turnTowards(Turret turret, Vec3 point) {
        Turret.Sight sight = turret.sight();
        Vec3 path = point.subtract(pivot(turret));
        float targetYaw = (float) (-Mth.atan2(path.x, path.z) * Mth.RAD_TO_DEG);
        float targetPitch = Mth.clamp(pitchTo(path), -sight.depression(), sight.elevation());
        yaw = Mth.wrapDegrees(Mth.approachDegrees(yaw, targetYaw, sight.yawSpeed()));
        pitch = Mth.approach(pitch, targetPitch, sight.pitchSpeed());
        return Mth.degreesDifferenceAbs(yaw, targetYaw) <= sight.tolerance() + ANGLE_MARGIN
            && Math.abs(pitch - targetPitch) <= sight.tolerance() + ANGLE_MARGIN;
    }

    // ---- Targets

    private static boolean isAlive(Entity entity) {
        return entity instanceof PartEntity<?> part ? part.getParent().isAlive() : entity.isAlive();
    }

    /** A dragon is hit in its parts, but it is the dragon that matters. */
    private static Entity whole(Entity entity) {
        return entity instanceof PartEntity<?> part ? part.getParent() : entity;
    }

    private boolean isWanted(Turret turret, Entity part) {
        Entity entity = whole(part);
        if (entity == part && entity instanceof EnderDragon || entity != part && !(entity instanceof EnderDragon)) {
            return false;
        }
        if (entity.getType().is(TURRET_IGNORED)) {
            return false;
        }
        // Whatever a turret is made for, it shoots at without being told to.
        if (turret.sight().only().isPresent() && !(entity instanceof Player)) {
            return entity.getType().is(turret.sight().only().get());
        }
        if (entity instanceof Player player) {
            return hasSetting(turret, PLAYERS) && !player.isCreative() && !player.isSpectator() && !isWhitelisted(player);
        }
        if (entity.getType().is(TURRET_MACHINES)) {
            return hasSetting(turret, MACHINES);
        }
        return entity instanceof Mob && hasSetting(turret, entity instanceof Enemy ? MOBS : ANIMALS);
    }

    private boolean isWhitelisted(Player player) {
        List<String> names = whitelist();
        return names.contains(player.getGameProfile().getName()) || names.contains(player.getDisplayName().getString());
    }

    private float range(Turret turret) {
        float range = hasSetting(turret, PLAYERS) ? turret.sight().playerRange().orElse(turret.sight().range()) : turret.sight().range();
        return turret.upgradable() ? range + 3.0F * upgrade(MachineUpgrades.EFFECT) : range;
    }

    private boolean canSee(ServerLevel level, Turret turret, Entity entity, float range) {
        if (!isAlive(entity) || entity.isInvisible() && !turret.sight().thermal() || !isWanted(turret, entity)) {
            return false;
        }
        Vec3 pivot = pivot(turret);
        Vec3 center = entity.getBoundingBox().getCenter();
        Vec3 path = center.subtract(pivot);
        double distance = path.length();
        float angle = pitchTo(path);
        if (distance > range || distance < turret.sight().minRange() || angle > turret.sight().elevation() || angle < -turret.sight().depression()) {
            return false;
        }
        return turret.sight().throughWalls() || hasLineOfSight(level, pivot, center) || hasLineOfSight(level, pivot, entity.getEyePosition());
    }

    /** From a little in front of the turret, so that its own block is not in the way. */
    private static boolean hasLineOfSight(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 start = from.add(to.subtract(from).normalize());
        return level.clip(new ClipContext(start, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    @Nullable
    private Entity findTarget(ServerLevel level, Turret turret) {
        float range = range(turret);
        Vec3 pivot = pivot(turret);
        Entity closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (Entity entity : level.getEntities((Entity) null, AABB.ofSize(pivot, range * 2.0D, range * 2.0D, range * 2.0D), entity -> isWanted(turret, entity))) {
            double distance = entity.getBoundingBox().getCenter().distanceToSqr(pivot);
            if (distance < closestDistance && canSee(level, turret, entity, range)) {
                closest = entity;
                closestDistance = distance;
            }
        }
        return closest;
    }

    /** Makes the turret point somewhere, no matter what it would rather do, and shoot there. */
    public void command(Vec3 point) {
        if (level != null) {
            commandedPoint = point;
            commandedUntil = level.getGameTime() + CONTROL_TIME;
        }
    }

    // ---- Settings

    public boolean hasSetting(Turret turret, int setting) {
        return turret.autonomous() || (settings & setting) != 0;
    }

    public void toggleSetting(int setting) {
        settings ^= setting;
        target = null;
        setChanged();
    }

    @Override
    protected int option() {
        return settings | Math.min(kills, MAX_SHOWN_KILLS) << SETTING_BITS;
    }

    /** Players the turret does not shoot at. */
    private List<String> whitelist() {
        return isSmall() ? whitelist : items.get(SLOT_CHIP).getOrDefault(HbmDataComponents.TURRET_WHITELIST, List.of());
    }

    /** Puts a name on the chip or takes it off. */
    public void changeWhitelist(String name, boolean add) {
        ItemStack chip = items.get(SLOT_CHIP);
        if (chip.isEmpty()) {
            return;
        }
        List<String> names = new ArrayList<>(whitelist());
        if (add ? name.isBlank() || name.length() > MAX_NAME_LENGTH || names.size() >= MAX_NAMES || names.contains(name) || !names.add(name) : !names.remove(name)) {
            return;
        }
        chip.set(HbmDataComponents.TURRET_WHITELIST, List.copyOf(names));
        setChanged();
    }

    /** Lets a small turret work on its own. */
    public void install(List<String> names) {
        whitelist = List.copyOf(names);
        settings |= ON;
        target = null;
        setChanged();
    }

    // ---- Ammunition

    public int getRounds() {
        return rounds;
    }

    /** Puts an item straight into a small turret. Returns whether it takes it. */
    public boolean load(Item item) {
        Turret turret = turret();
        if (turret == null || !turret.ammoItems().contains(item) || rounds > 0 && openedAmmo != item) {
            return false;
        }
        openedAmmo = item;
        rounds += Turret.rounds(item);
        setChanged();
        return true;
    }

    private boolean hasAmmo(Turret turret) {
        if (turret.fluid().isPresent()) {
            return tank.getFluidAmount() >= turret.fluid().get().perShot();
        }
        if (turret.ammo().isEmpty() || rounds > 0) {
            return true;
        }
        List<Item> ammo = turret.ammoItems();
        return items.subList(SLOT_AMMO, SLOT_CHIP).stream().anyMatch(stack -> ammo.contains(stack.getItem()));
    }

    /** Opens the next item if nothing is left of the last one. Returns whether there is a round to fire. */
    private boolean prepareRound(Turret turret) {
        List<Item> ammo = turret.ammoItems();
        if (rounds > 0 && ammo.contains(openedAmmo)) {
            return true;
        }
        for (ItemStack stack : items.subList(SLOT_AMMO, SLOT_CHIP)) {
            if (!stack.isEmpty() && ammo.contains(stack.getItem())) {
                openedAmmo = stack.getItem();
                rounds = Turret.rounds(openedAmmo);
                stack.shrink(1);
                if (rounds > 1) {
                    playSound(turret.fire().reload(), turret.fire().volume(), 1.0F);
                }
                return true;
            }
        }
        rounds = 0;
        return false;
    }

    private void refill(Turret.FluidFuel fuel) {
        tank.setCapacityAndClamp(fuel.capacity());
        for (int slot = SLOT_AMMO; slot < SLOT_EMPTIED; slot++) {
            ItemStack stack = items.get(slot);
            if (stack.isEmpty()) {
                continue;
            }
            Optional<Turret.Refill> refill = fuel.refills().stream().filter(entry -> stack.is(entry.item())).findFirst();
            if (refill.isPresent()) {
                FluidStack fluid = refill.get().fluid();
                if (tank.fill(fluid, IFluidHandler.FluidAction.SIMULATE) == fluid.getAmount()) {
                    tank.fill(fluid.copy(), IFluidHandler.FluidAction.EXECUTE);
                    stack.shrink(1);
                }
            } else if (emptyContainerSlot(slot, SLOT_EMPTIED, tank)) {
                setChanged();
            }
        }
    }

    private int upgrade(MachineUpgrades upgrade) {
        return upgrade.level(items.subList(SLOT_AMMO, SLOT_CHIP), Integer.MAX_VALUE);
    }

    // ---- Work

    @Override
    public void serverTick() {
        Turret turret = turret();
        if (turret == null || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int capacity = turret.energy().capacity();
        energyStorage.setCapacity(capacity);
        energyStorage.setTransferRates(capacity, 0);
        chargeFromBatterySlot(SLOT_BATTERY);
        turret.fluid().ifPresent(this::refill);

        float power = turret.upgradable() ? powerFactor() : 1.0F;
        int perTick = (int) (turret.energy().perTick() * power);
        int perShot = (int) (turret.energy().perShot() * power);
        boolean commanded = commandedPoint != null && level.getGameTime() < commandedUntil;
        float oldYaw = yaw;
        float oldPitch = pitch;
        int oldLoaded = loaded;
        boolean aligned = false;
        if ((commanded || hasSetting(turret, ON)) && energyStorage.getEnergyStored() >= perTick) {
            if (perTick > 0) {
                energyStorage.consumeEnergy(perTick);
            }
            if (commanded) {
                setTarget(null);
                aligned = turnTowards(turret, commandedPoint);
            } else {
                chooseTarget(serverLevel, turret);
                aligned = target != null && turnTowards(turret, target.getBoundingBox().getCenter());
            }
        } else {
            setTarget(null);
            commanded = false;
        }

        boolean fired = operateGun(serverLevel, turret, aligned, perShot);
        boolean nowEngaged = commanded || target != null;
        if (fired || nowEngaged != engaged || loaded != oldLoaded || yaw != oldYaw || pitch != oldPitch) {
            engaged = nowEngaged;
            setChanged();
            PacketDistributor.sendToPlayersTrackingChunk(serverLevel, new ChunkPos(worldPosition), new TurretStatePayload(worldPosition, yaw, pitch, loaded, engaged, fired));
        }
    }

    private void setTarget(@Nullable Entity entity) {
        if (target != entity) {
            target = entity;
            firedAtTarget = false;
        }
    }

    private void chooseTarget(ServerLevel level, Turret turret) {
        if (target != null && !isAlive(target)) {
            if (firedAtTarget) {
                kills++;
                setChanged();
            }
            setTarget(null);
        }
        if (target != null && !canSee(level, turret, target, range(turret) * LEASH)) {
            setTarget(null);
        }
        if (target == null && (level.getGameTime() + worldPosition.hashCode()) % SCAN_INTERVAL == 0) {
            setTarget(findTarget(level, turret));
        }
    }

    /** Returns whether it has fired. */
    private boolean operateGun(ServerLevel level, Turret turret, boolean aligned, int perShot) {
        if (cooldown > 0) {
            cooldown--;
        }
        if (reloadSoundIn > 0 && --reloadSoundIn == 0) {
            playSound(turret.fire().reload(), turret.fire().volume(), 1.0F);
        }
        Turret.Magazine magazine = turret.magazine().orElse(null);
        if (magazine != null && loaded <= 0 && hasAmmo(turret) && ++reloading >= magazine.reloadTime()) {
            loaded = magazine.capacity();
            reloading = 0;
        }
        if (!aligned) {
            if (spin > 0) {
                spin--;
            }
            return false;
        }
        if (spin == 0) {
            playSound(turret.fire().start(), 1.0F, 1.0F);
        }
        // Counts one further, so that a turret without spin-up starts only once as well.
        spin = Math.min(spin + 1, turret.fire().spinUp() + 1);
        if (spin <= turret.fire().spinUp() || cooldown > 0 || magazine != null && loaded <= 0
            || energyStorage.getEnergyStored() < perShot || !fire(level, turret)) {
            return false;
        }
        energyStorage.consumeEnergy(perShot);
        loaded = Math.max(0, loaded - 1);
        firedAtTarget = target != null;
        return true;
    }

    private boolean fire(ServerLevel level, Turret turret) {
        Turret.Fire fire = turret.fire();
        Turret.FluidFuel fuel = turret.fluid().orElse(null);
        Item ammo = Items.AIR;
        float damage = -1.0F;
        if (fuel != null) {
            if (tank.getFluidAmount() < fuel.perShot()) {
                return false;
            }
            Holder<Fluid> fluid = tank.getFluid().getFluidHolder();
            Integer heat = fluid.getData(HbmDataMaps.FLARE_FUELS);
            ammo = fuel.ammunition().value();
            damage = (heat == null ? 0 : heat) * fuel.damage();
        } else if (!turret.ammo().isEmpty()) {
            if (!prepareRound(turret)) {
                return false;
            }
            ammo = openedAmmo;
        }
        Ammunition ammunition = Gun.ammunition(ammo);
        if (turret.hitscan().isEmpty() && ammunition == null) {
            return false;
        }

        Vec3 muzzle = pivot(turret).add(direction().scale(fire.barrel()));
        if (turret.hitscan().isPresent()) {
            strike(level, turret, turret.hitscan().get(), muzzle);
        } else {
            int projectiles = ammunition.projectiles().sample(level.random);
            for (int i = 0; i < projectiles; i++) {
                BulletEntity bullet = new BulletEntity(level, null, ammo, Items.AIR, false);
                bullet.setDamage(damage);
                bullet.launch(muzzle, direction(), MUZZLE_SPEED * fire.velocity(), ammunition.flight().spread());
                level.addFreshEntity(bullet);
            }
            level.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, fire.interval() < 10 ? 1 : 10, 0.1D, 0.1D, 0.1D, 0.02D);
        }
        if (fuel != null) {
            tank.drain(fuel.perShot(), IFluidHandler.FluidAction.EXECUTE);
        } else if (!turret.ammo().isEmpty()) {
            rounds--;
        }
        playSound(fire.sound(), fire.volume(), fire.pitch());
        cooldown = ammunition != null && ammunition.impact().nuclear() > 0 ? Math.max(fire.interval(), NUCLEAR_INTERVAL) : fire.interval();
        if (fire.reload().isPresent() && Turret.rounds(ammo) == 1 && cooldown > 1) {
            reloadSoundIn = cooldown / 2;
        }
        setChanged();
        return true;
    }

    private void strike(ServerLevel level, Turret turret, Turret.Hitscan hitscan, Vec3 muzzle) {
        Entity victim = target;
        Vec3 end;
        if (victim != null) {
            end = victim.getBoundingBox().getCenter();
        } else {
            end = muzzle.add(direction().scale(range(turret)));
            if (!turret.sight().throughWalls()) {
                end = level.clip(new ClipContext(muzzle, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getLocation();
            }
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, null, muzzle, end, new AABB(muzzle, end).inflate(1.0D), entity -> !entity.isSpectator() && entity.isPickable());
            if (hit != null) {
                victim = hit.getEntity();
                end = hit.getLocation();
            }
        }
        if (victim != null && level.random.nextFloat() < hitscan.chance()) {
            float damage = hitscan.damage().sample(level.random);
            int fire = hitscan.fire();
            if (turret.upgradable()) {
                damage *= damageFactor();
                fire += 3 * upgrade(MachineUpgrades.AFTERBURN);
            }
            if (hitscan.relentless()) {
                whole(victim).invulnerableTime = 0;
            }
            victim.hurt(level.damageSources().source(hitscan.damageType()), damage);
            if (fire > 0) {
                victim.igniteForSeconds(fire);
            }
        }
        if (hitscan.beam().isPresent()) {
            Turret.Beam beam = hitscan.beam().get();
            PacketDistributor.sendToPlayersNear(level, null, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), range(turret) + 128.0D,
                new BeamPayload(-1, false, List.of(List.of(muzzle, end)), beam.color().getValue(), beam.width(), beam.duration()));
        }
    }

    private void playSound(Optional<Holder<SoundEvent>> sound, float volume, float pitch) {
        if (level != null && sound.isPresent()) {
            level.playSound(null, worldPosition, sound.get().value(), SoundSource.BLOCKS, volume, pitch);
        }
    }

    private float powerFactor() {
        return Math.max(0.1F, 1.0F - 0.032F * upgrade(MachineUpgrades.POWER) + 0.2F * upgrade(MachineUpgrades.SPEED) + 2.0F * upgrade(MachineUpgrades.OVERDRIVE)
            + 0.24F * upgrade(MachineUpgrades.AFTERBURN) + 0.032F * upgrade(MachineUpgrades.EFFECT));
    }

    private int damageFactor() {
        int surplus = 10 * upgrade(MachineUpgrades.OVERDRIVE) + upgrade(MachineUpgrades.SPEED) - upgrade(MachineUpgrades.POWER);
        return 1 + Math.max(0, surplus >> 1);
    }

    // ---- What the renderer sees

    public void receiveState(TurretStatePayload state) {
        yaw = state.yaw();
        pitch = state.pitch();
        loaded = state.loaded();
        engaged = state.engaged();
        if (state.fired()) {
            recoil = 1.0F;
        }
    }

    @Override
    public void clientTick() {
        lastYaw = clientYaw;
        lastPitch = clientPitch;
        clientYaw = yaw;
        clientPitch = pitch;
        barrelSpeed = Mth.approach(barrelSpeed, engaged ? 45.0F : 0.0F, engaged ? 5.0F : 1.0F);
        lastBarrelAngle = barrelAngle;
        barrelAngle += barrelSpeed;
        if (barrelAngle >= 360.0F) {
            barrelAngle -= 360.0F;
            lastBarrelAngle -= 360.0F;
        }
        lastRecoil = recoil;
        recoil = recoil < 0.01F ? 0.0F : recoil * 0.9F;
    }

    public float yaw(float partialTick) {
        return Mth.rotLerp(partialTick, lastYaw, clientYaw);
    }

    public float pitch(float partialTick) {
        return Mth.lerp(partialTick, lastPitch, clientPitch);
    }

    public float barrelAngle(float partialTick) {
        return Mth.lerp(partialTick, lastBarrelAngle, barrelAngle);
    }

    public float recoil(float partialTick) {
        return Mth.lerp(partialTick, lastRecoil, recoil);
    }

    public int getLoaded() {
        return loaded;
    }

    // ---- Slots, tank and menu

    @Override
    protected List<HbmFluidTank> tanks() {
        return List.of(tank);
    }

    @Nullable
    @Override
    public IFluidHandler getFluidHandler() {
        Turret turret = turret();
        return turret != null && turret.fluid().isPresent() ? fluidHandler : null;
    }

    private boolean burnsFluid() {
        Turret turret = turret();
        return turret != null && turret.fluid().isPresent();
    }

    /** What the slots for ammunition take. */
    public static boolean isAmmo(@Nullable Turret turret, ItemStack stack) {
        if (turret == null) {
            return false;
        }
        if (turret.upgradable()) {
            return MachineUpgrades.isUpgrade(stack) || MachineUpgrades.EFFECT.matches(stack) || MachineUpgrades.AFTERBURN.matches(stack);
        }
        if (turret.fluid().isPresent()) {
            return turret.fluid().get().refills().stream().anyMatch(refill -> stack.is(refill.item())) || FluidContainerSlot.hasFluidHandler(stack);
        }
        return turret.ammoItems().contains(stack.getItem());
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_BATTERY -> HbmEnergyHelper.canDischargeIntoMachine(stack);
            case SLOT_CHIP -> stack.has(HbmDataComponents.TURRET_WHITELIST);
            default -> isAmmo(turret(), stack);
        };
    }

    @Override
    protected boolean canInsert(int slot) {
        return slot >= SLOT_AMMO && slot < (burnsFluid() ? SLOT_EMPTIED : SLOT_CHIP);
    }

    @Override
    protected boolean canExtract(int slot) {
        return slot == SLOT_EMPTIED && burnsFluid();
    }

    @Override
    protected Component getDefaultName() {
        String name = BuiltInRegistries.BLOCK.getKey(getBlockState().getBlock()).getPath().replace("turret_", "");
        return Component.translatable("container.turret" + Character.toUpperCase(name.charAt(0)) + name.substring(1));
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new TurretMenu(containerId, inventory, this, menuData, getBlockState().getBlock());
    }

    @Override
    protected void saveClientData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putFloat("yaw", yaw);
        tag.putFloat("pitch", pitch);
        tag.putInt("loaded", loaded);
        tag.putBoolean("engaged", engaged);
    }

    @Override
    protected void saveTankData(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putFloat("yaw", yaw);
        tag.putFloat("pitch", pitch);
        tag.putInt("loaded", loaded);
        tag.putInt("settings", settings);
        tag.putInt("kills", kills);
        tag.putInt("rounds", rounds);
        tag.putString("opened_ammo", BuiltInRegistries.ITEM.getKey(openedAmmo).toString());
        tag.put("tank", tank.save(registries, new CompoundTag()));
        ListTag names = new ListTag();
        whitelist.forEach(name -> names.add(StringTag.valueOf(name)));
        tag.put("whitelist", names);
    }

    @Override
    protected void loadTankData(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag.contains("yaw")) {
            yaw = tag.getFloat("yaw");
            pitch = tag.getFloat("pitch");
            lastYaw = clientYaw = yaw;
            lastPitch = clientPitch = pitch;
        }
        loaded = tag.getInt("loaded");
        engaged = tag.getBoolean("engaged");
        if (tag.contains("settings")) {
            settings = tag.getInt("settings");
        }
        kills = tag.getInt("kills");
        rounds = tag.getInt("rounds");
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("opened_ammo"));
        openedAmmo = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
        tank.load(registries, tag.getCompound("tank"));
        whitelist = tag.getList("whitelist", Tag.TAG_STRING).stream().map(Tag::getAsString).toList();
    }
}
