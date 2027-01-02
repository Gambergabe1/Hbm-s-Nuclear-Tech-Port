package com.hbm.blockentity;

import com.hbm.block.AbstractMultiblockMachineBlock;
import com.hbm.block.door.LargeDoorBlock;
import com.hbm.client.sound.MachineLoopSound;
import com.hbm.door.Keypad;
import com.hbm.door.LargeDoor;
import com.hbm.lock.BlockLock;
import com.hbm.registry.HbmBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/** Moves a {@link LargeDoor}. */
public final class LargeDoorBlockEntity extends BlockEntity {
    /** Where the keypads hang: on the left as one stands before the door, on either side of it. */
    private static final int KEYPAD_X = 3;
    private static final int KEYPAD_Y = 1;
    private static final double KEYPAD_OFFSET_X = -0.03125D;
    private static final double KEYPAD_OFFSET_Y = 0.27812D;
    private static final double KEYPAD_WIDTH = 0.35D;
    private static final double KEYPAD_HEIGHT = 0.4125D;

    private final LargeDoor door;
    private final Keypad keypad = new Keypad();
    private Motion motion = Motion.CLOSED;
    /** How long it took to get here from being closed. */
    private int ticks;
    private int skin;
    private boolean powered;
    /** Whether redstone moved it last, and not a player. */
    private boolean followsPower;
    private boolean powerChanged = true;

    public enum Motion {
        CLOSED, OPENING, OPEN, CLOSING;

        public boolean isMoving() {
            return this == OPENING || this == CLOSING;
        }
    }

    public LargeDoorBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.LARGE_DOOR.get(), pos, state);
        door = ((LargeDoorBlock) state.getBlock()).door();
    }

    public LargeDoor door() {
        return door;
    }

    public Keypad keypad() {
        return keypad;
    }

    public int skin() {
        return skin;
    }

    public Motion motion() {
        return motion;
    }

    /** @return 0 if it is closed, 1 if it is open */
    public float progress(float partialTick) {
        float direction = motion == Motion.OPENING ? partialTick : motion == Motion.CLOSING ? -partialTick : 0.0F;
        return Mth.clamp((ticks + direction) / door.duration(), 0.0F, 1.0F);
    }

    public boolean setSkin(int newSkin) {
        if (newSkin >= door.skins() || newSkin == skin) {
            return false;
        }
        skin = newSkin;
        sync();
        return true;
    }

    public void checkPower() {
        powerChanged = true;
    }

    private boolean isLocked() {
        return BlockLock.of(level, worldPosition).isPresent();
    }

    public void use(Player player, Vec3i part, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) {
            setSkin((skin + 1) % door.skins());
            return;
        }
        if (door.hasKeypad()) {
            int button = buttonAt(part, hit);
            if (button >= 0) {
                Keypad.Result result = keypad.press(button);
                if (result == Keypad.Result.OPENS) {
                    toggle();
                }
                sync();
                return;
            }
            if (keypad.locks()) {
                return;
            }
        }
        toggle();
    }

    /** @return the button the player hit, or -1 */
    private int buttonAt(Vec3i part, BlockHitResult hit) {
        Direction facing = getBlockState().getValue(AbstractMultiblockMachineBlock.FACING);
        boolean front = part.getX() == -KEYPAD_X && hit.getDirection() == facing.getOpposite();
        boolean back = part.getX() == KEYPAD_X && hit.getDirection() == facing;
        if (part.getY() != KEYPAD_Y || !front && !back) {
            return -1;
        }
        Vec3 inBlock = hit.getLocation().subtract(Vec3.atBottomCenterOf(hit.getBlockPos()));
        Direction left = front ? facing.getCounterClockWise() : facing.getClockWise();
        double x = inBlock.x * left.getStepX() + inBlock.z * left.getStepZ();
        return Keypad.buttonAt((x - KEYPAD_OFFSET_X) / KEYPAD_WIDTH, (inBlock.y - KEYPAD_OFFSET_Y) / KEYPAD_HEIGHT);
    }

    /** @return false if it moves already */
    public boolean toggle() {
        followsPower = false;
        return start(motion == Motion.CLOSED);
    }

    private boolean start(boolean opening) {
        if (motion != (opening ? Motion.CLOSED : Motion.OPEN)) {
            return false;
        }
        motion = opening ? Motion.OPENING : Motion.CLOSING;
        play(opening ? door.sounds().startOpening() : door.sounds().startClosing());
        playCue(0);
        updateBlocks();
        sync();
        if (door.isLinked()) {
            startNeighbors(opening);
        }
        return true;
    }

    /** Doors side by side move together unless one of them has a lock of its own. */
    private void startNeighbors(boolean opening) {
        Optional<BlockLock> lock = BlockLock.of(level, worldPosition);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof LargeDoorBlockEntity neighbor && neighbor.door == door) {
                Optional<BlockLock> other = BlockLock.of(level, neighbor.worldPosition);
                if (other.isEmpty() || lock.isPresent() && lock.get().pins() == other.get().pins()) {
                    neighbor.followsPower = followsPower;
                    neighbor.start(opening);
                }
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LargeDoorBlockEntity blockEntity) {
        blockEntity.keypad.tick();
        if (blockEntity.powerChanged) {
            blockEntity.powerChanged = false;
            blockEntity.updatePower();
        }
        if (blockEntity.motion.isMoving()) {
            blockEntity.move();
        }
    }

    private void updatePower() {
        LargeDoor.Redstone redstone = door.redstone();
        boolean hasSignal = redstone != LargeDoor.Redstone.IGNORES
            && ((LargeDoorBlock) getBlockState().getBlock()).isPowered(level, worldPosition, getBlockState());
        if (hasSignal == powered) {
            return;
        }
        powered = hasSignal;
        setChanged();
        if (isLocked()) {
            return;
        }
        if (redstone == LargeDoor.Redstone.HOLDS_OPEN) {
            followsPower = true;
            start(powered);
        } else if (powered) {
            toggle();
        }
    }

    private void move() {
        boolean opening = motion == Motion.OPENING;
        ticks += opening ? 1 : -1;
        int moved = opening ? ticks : door.duration() - ticks;
        updateBlocks();
        playCue(moved);
        setChanged();
        if (moved < door.duration()) {
            return;
        }
        ticks = opening ? door.duration() : 0;
        motion = opening ? Motion.OPEN : Motion.CLOSED;
        play(opening ? door.sounds().opened() : door.sounds().closed());
        sync();
        if (followsPower && powered != opening && !isLocked()) {
            start(powered);
        }
    }

    private void updateBlocks() {
        ((LargeDoorBlock) getBlockState().getBlock()).update(level, worldPosition, getBlockState(), progress(0.0F), motion == Motion.CLOSING);
    }

    private void play(@Nullable SoundEvent sound) {
        if (sound != null) {
            level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, door.sounds().volume(), 1.0F);
        }
    }

    private void playCue(int tick) {
        LargeDoor.Cue cue = door.cue(motion == Motion.OPENING, tick);
        if (cue != null) {
            level.playSound(null, worldPosition, cue.sound(), SoundSource.BLOCKS, cue.volume(), cue.pitch());
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, LargeDoorBlockEntity blockEntity) {
        blockEntity.keypad.tick();
        LargeDoor door = blockEntity.door;
        boolean moving = blockEntity.motion.isMoving();
        if (moving) {
            blockEntity.ticks = Mth.clamp(blockEntity.ticks + (blockEntity.motion == Motion.OPENING ? 1 : -1), 0, door.duration());
        }
        if (door.sounds().loop() != null) {
            MachineLoopSound.update(blockEntity, door.sounds().loop(), door.sounds().volume(), moving);
        }
        if (door.sounds().secondLoop() != null) {
            MachineLoopSound.update(blockEntity, door.sounds().secondLoop(), door.sounds().volume(), moving);
        }
    }

    private void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    private void saveVisible(CompoundTag tag) {
        tag.putByte("motion", (byte) motion.ordinal());
        tag.putInt("ticks", ticks);
        tag.putInt("skin", skin);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveVisible(tag);
        tag.putBoolean("powered", powered);
        tag.putBoolean("follows_power", followsPower);
        if (door.hasKeypad()) {
            tag.put("keypad", keypad.save());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        motion = Motion.values()[Mth.clamp(tag.getByte("motion"), 0, Motion.values().length - 1)];
        ticks = tag.getInt("ticks");
        skin = tag.getInt("skin");
        powered = tag.getBoolean("powered");
        followsPower = tag.getBoolean("follows_power");
        if (tag.contains("keypad")) {
            keypad.load(tag.getCompound("keypad"));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveVisible(tag);
        if (door.hasKeypad()) {
            tag.put("keypad", keypad.saveVisible());
        }
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
