package com.hbm.item;

import com.hbm.armor.ArmorModSlot;
import com.hbm.armor.Flight;
import com.hbm.attachment.HbmPlayerData;
import com.hbm.registry.HbmDataComponents;
import com.hbm.registry.HbmFluids;
import com.hbm.registry.HbmSoundEvents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

import java.util.List;

/** Worn on its own or built into a chestplate. */
public class JetpackItem extends ArmorModItem implements Equipable {
    /** Ticks that 1 mB lasts in flight, and when hovering. */
    public enum Kind {
        FLY(12_000, 5),
        BREAK(12_000, 5),
        VECTOR(16_000, 3),
        BOOST(32_000, 1),
        GLIDER(20_000, 1);

        private final int capacity;
        private final int ticksPerUnit;

        Kind(int capacity, int ticksPerUnit) {
            this.capacity = capacity;
            this.ticksPerUnit = ticksPerUnit;
        }
    }

    private final Kind kind;

    public JetpackItem(Properties properties, Kind kind) {
        super(properties, ArmorModSlot.CHEST_ONLY, false, true, false, false);
        this.kind = kind;
    }

    public Kind getKind() {
        return kind;
    }

    public int getFuelCapacity() {
        return kind.capacity;
    }

    public boolean takes(Fluid fluid) {
        boolean kerosene = fluid.isSame(HbmFluids.KEROSENE.source().get());
        boolean balefire = fluid.isSame(HbmFluids.BALEFIRE.source().get());
        return switch (kind) {
            case FLY, BREAK, VECTOR -> kerosene;
            case BOOST -> balefire;
            case GLIDER -> kerosene || balefire || fluid.isSame(HbmFluids.NITAN.source().get());
        };
    }

    public static FluidStack getFuel(ItemStack stack) {
        return stack.getOrDefault(HbmDataComponents.FLUID, SimpleFluidContent.EMPTY).copy();
    }

    private void use(ItemStack stack, int amount) {
        FluidStack fuel = getFuel(stack);
        fuel.shrink(amount);
        if (fuel.isEmpty()) {
            stack.remove(HbmDataComponents.FLUID);
        } else {
            stack.set(HbmDataComponents.FLUID, SimpleFluidContent.copyOf(fuel));
        }
    }

    public IFluidHandlerItem createFluidHandler(ItemStack stack) {
        return new FluidHandlerItemStack(HbmDataComponents.FLUID, stack, kind.capacity) {
            @Override
            public boolean isFluidValid(int tank, FluidStack fluid) {
                return takes(fluid.getFluid());
            }

            @Override
            public boolean canFillFluidType(FluidStack fluid) {
                return takes(fluid.getFluid());
            }
        };
    }

    /** @return whether fuel was used */
    public boolean fly(Player player, ItemStack stack, HbmPlayerData data) {
        if (getFuel(stack).isEmpty() || player.isInWater()) {
            return false;
        }
        if (kind == Kind.GLIDER) {
            return glide(player, stack, data);
        }
        int ticksPerUnit = kind.ticksPerUnit;
        if (data.isJetpackActive()) {
            switch (kind) {
                case VECTOR -> {
                    Flight.accelerate(player, 0.1, 2.0);
                    Flight.rise(player, 0.1, 0.4);
                }
                case BOOST -> {
                    Flight.accelerate(player, 0.25, 5.0);
                    Flight.rise(player, 0.1, 0.6);
                }
                default -> Flight.rise(player, 0.1, 0.4);
            }
            Flight.exhaust(player, HbmSoundEvents.WEAPON_FLAMETHROWER_SHOOT, kind == Kind.BOOST ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME);
        } else if (kind == Kind.BREAK && data.isBackpackEnabled() && !player.onGround() && !player.isShiftKeyDown()) {
            Flight.hover(player);
            Flight.exhaust(player, HbmSoundEvents.WEAPON_FLAMETHROWER_SHOOT, ParticleTypes.FLAME);
            ticksPerUnit *= 2;
        } else {
            return false;
        }
        return burn(player, stack, ticksPerUnit, 1);
    }

    private boolean burn(Player player, ItemStack stack, int ticks, int amount) {
        if (player.level().isClientSide() || player.hasInfiniteMaterials() || player.tickCount % ticks != 0) {
            return false;
        }
        use(stack, amount);
        return true;
    }

    private boolean glide(Player player, ItemStack stack, HbmPlayerData data) {
        if (player.onGround() && !data.isJetpackActive() || !data.isBackpackEnabled()) {
            return false;
        }
        Fluid fuel = getFuel(stack).getFluid();
        double speed = fuel.isSame(HbmFluids.BALEFIRE.source().get()) ? 1.5 : fuel.isSame(HbmFluids.NITAN.source().get()) ? 0.5 : 0.3;
        if (data.isHovering()) {
            if (player.isLocalPlayer()) {
                Vec3 ahead = Vec3.directionFromRotation(0.0F, player.getYRot());
                Vec3 left = new Vec3(ahead.z, 0.0, -ahead.x);
                double climb = data.isJetpackActive() ? speed : player.isShiftKeyDown() ? -speed : 0.0;
                Vec3 target = ahead.scale(player.zza * speed).add(left.scale(player.xxa * speed)).add(0.0, climb, 0.0);
                player.setDeltaMovement(player.getDeltaMovement().lerp(target, 0.25));
            }
            Flight.keepAloft(player);
        } else if (data.isJetpackActive() && player.isFallFlying()) {
            Flight.accelerate(player, speed * 0.2, 1.0 + speed * 2.0);
            Flight.keepAloft(player);
        } else {
            return false;
        }
        Flight.exhaust(player, HbmSoundEvents.WEAPON_IMMOLATOR_SHOOT, speed > 1.0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME);
        return burn(player, stack, 1, (int) Math.ceil(speed));
    }

    @Override
    public boolean canElytraFly(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        return kind == Kind.GLIDER;
    }

    @Override
    public boolean elytraFlightTick(ItemStack stack, net.minecraft.world.entity.LivingEntity entity, int flightTicks) {
        return true;
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return player.getItemBySlot(EquipmentSlot.CHEST).isEmpty() ? swapWithEquipmentSlot(this, level, player, hand) : super.use(level, player, hand);
    }

    @Override
    protected void appendSpecificTooltipLines(ItemStack stack, List<Component> tooltip) {
        FluidStack fuel = getFuel(stack);
        Component name = fuel.isEmpty() ? (kind == Kind.BOOST ? HbmFluids.BALEFIRE : HbmFluids.KEROSENE).source().get().getFluidType().getDescription() : fuel.getHoverName();
        tooltip.add(Component.empty().append(name).append(": " + fuel.getAmount() + "mB / " + kind.capacity + "mB").withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.has(HbmDataComponents.FLUID);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getFuel(stack).getAmount() / kind.capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xE0B030;
    }
}
