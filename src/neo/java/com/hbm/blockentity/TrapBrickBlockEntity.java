package com.hbm.blockentity;

import com.hbm.block.TrapBrickBlock;
import com.hbm.entity.projectile.BulletEntity;
import com.hbm.entity.projectile.VolcanicBombEntity;
import com.hbm.registry.HbmBlockEntityTypes;
import com.hbm.registry.HbmBlocks;
import com.hbm.registry.HbmItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Watches out for players near a trap. */
public final class TrapBrickBlockEntity extends BlockEntity {
    private static final double SHOT_RANGE = 3.0D;
    private static final int PILLAR_LENGTH = 3;
    private static final int SPIDERS = 3;
    private static final float ARROW_FIRE = 60.0F;

    /** Where arrows come out. */
    @Nullable
    private Direction direction;
    @Nullable
    private AABB watched;

    public TrapBrickBlockEntity(BlockPos pos, BlockState state) {
        super(HbmBlockEntityTypes.BRICK_JUNGLE_TRAP.get(), pos, state);
    }

    public void serverTick(ServerLevel level) {
        TrapBrickBlock.Trap trap = getBlockState().getValue(TrapBrickBlock.TRAP);
        if (!trap.isDetector()) {
            return;
        }
        if (watched == null) {
            watched = watchedArea(level, trap);
        }
        if (!level.getEntitiesOfClass(Player.class, watched, player -> !player.isSpectator()).isEmpty()) {
            spring(level, trap);
            TrapBrickBlock.disarm(level, worldPosition);
        }
    }

    private AABB watchedArea(ServerLevel level, TrapBrickBlock.Trap trap) {
        AABB block = new AABB(worldPosition);
        return switch (trap) {
            case FALLING_ROCKS, SPIDERS -> block.inflate(1.0D, 0.0D, 1.0D).move(0.0D, -1.0D, 0.0D).expandTowards(0.0D, -2.0D, 0.0D);
            case PILLAR -> block.inflate(-0.3D, 0.0D, -0.3D).move(0.0D, -1.0D, 0.0D).expandTowards(0.0D, -2.0D, 0.0D);
            case ZOMBIE -> block.inflate(1.0D, 0.0D, 1.0D).move(0.0D, 1.0D, 0.0D);
            default -> {
                for (Direction side : Direction.Plane.HORIZONTAL.shuffledCopy(level.random)) {
                    if (level.isEmptyBlock(worldPosition.relative(side))) {
                        direction = side;
                        yield block.inflate(-0.4D).expandTowards(Vec3.atLowerCornerOf(side.getNormal()).scale(SHOT_RANGE));
                    }
                }
                yield block;
            }
        };
    }

    private void spring(ServerLevel level, TrapBrickBlock.Trap trap) {
        Vec3 center = Vec3.atCenterOf(worldPosition);
        Vec3 shot = direction == null ? Vec3.ZERO : Vec3.atLowerCornerOf(direction.getNormal());
        switch (trap) {
            case FALLING_ROCKS -> {
                for (BlockPos pos : BlockPos.betweenClosed(worldPosition.offset(-1, -1, -1), worldPosition.offset(1, -1, 1))) {
                    VolcanicBombEntity.launchRubble(level, Vec3.atCenterOf(pos), new ItemStack(HbmBlocks.REINFORCED_STONE.get()));
                }
            }
            case ARROW, FLAMING_ARROW -> {
                Arrow arrow = new Arrow(level, center.x + shot.x, center.y, center.z + shot.z, new ItemStack(Items.ARROW), null);
                arrow.setDeltaMovement(shot);
                arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                if (trap == TrapBrickBlock.Trap.FLAMING_ARROW) {
                    arrow.igniteForSeconds(ARROW_FIRE);
                }
                level.addFreshEntity(arrow);
            }
            case POISON_DART -> {
                BulletEntity dart = new BulletEntity(level, null, HbmItems.AMMO_20GAUGE_CAUSTIC.get(), Items.AIR, false);
                dart.launch(center.add(shot), shot);
                level.addFreshEntity(dart);
            }
            case PILLAR -> {
                for (int depth = 1; depth <= PILLAR_LENGTH; depth++) {
                    level.setBlockAndUpdate(worldPosition.below(depth), HbmBlocks.CONCRETE_PILLAR.get().defaultBlockState());
                }
            }
            case ZOMBIE -> spawn(level, EntityType.ZOMBIE, worldPosition.above(), switch (level.random.nextInt(3)) {
                case 0 -> new ItemStack(HbmItems.CHERNOBYLSIGN.get());
                case 1 -> new ItemStack(HbmItems.COBALT_SWORD.get());
                default -> new ItemStack(HbmItems.CMB_HOE.get());
            });
            case SPIDERS -> {
                for (int i = 0; i < SPIDERS; i++) {
                    spawn(level, EntityType.CAVE_SPIDER, worldPosition.below(), ItemStack.EMPTY);
                }
            }
            default -> {
            }
        }
    }

    private static void spawn(ServerLevel level, EntityType<? extends Mob> type, BlockPos pos, ItemStack weapon) {
        Mob mob = type.create(level);
        if (mob == null) {
            return;
        }
        mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        if (!weapon.isEmpty()) {
            mob.setItemSlot(EquipmentSlot.MAINHAND, weapon);
            mob.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
        }
        level.addFreshEntity(mob);
    }
}
