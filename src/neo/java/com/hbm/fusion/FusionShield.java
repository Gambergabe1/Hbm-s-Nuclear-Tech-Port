package com.hbm.fusion;

import com.hbm.HbmNuclearTech;
import com.hbm.registry.HbmDataMaps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import org.jetbrains.annotations.Nullable;

/**
 * What an item does as the blanket of a fusion reactor. It loses one point of durability each tick.
 *
 * @param maxTemperature the plasma has to be cooler than this, in °C
 * @param texture        how the reactor's torus looks with it
 */
public record FusionShield(int maxTemperature, ResourceLocation texture) {
    public static final ResourceLocation NO_SHIELD = ResourceLocation.fromNamespaceAndPath(HbmNuclearTech.MODID, "textures/models/iter/torus.png");
    public static final Codec<FusionShield> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        ExtraCodecs.POSITIVE_INT.fieldOf("max_temperature").forGetter(FusionShield::maxTemperature),
        ResourceLocation.CODEC.optionalFieldOf("texture", NO_SHIELD).forGetter(FusionShield::texture)
    ).apply(instance, FusionShield::new));

    /** Null if the item is not a blanket. */
    @Nullable
    public static FusionShield of(ItemStack stack) {
        return stack.getItemHolder().getData(HbmDataMaps.FUSION_SHIELDS);
    }

    public static void addTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        FusionShield shield = of(stack);
        if (shield == null) {
            return;
        }
        if (stack.isDamageableItem()) {
            int percent = (int) ((long) (stack.getMaxDamage() - stack.getDamageValue()) * 100 / stack.getMaxDamage());
            ChatFormatting color = percent < 25 ? ChatFormatting.RED : percent < 50 ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
            event.getToolTip().add(Component.translatable("desc.hbm.fusion_shield.durability", Component.literal(percent + "%").withStyle(color)));
        }
        event.getToolTip().add(Component.translatable(
            "desc.hbm.fusion_shield.heat", Component.literal(String.format("%,d°C", shield.maxTemperature)).withStyle(ChatFormatting.RED)
        ));
    }
}
