package com.hbm.client;

import com.hbm.blockentity.FluidDuctBlockEntity;
import com.hbm.item.FluidContainerItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/** The color a fluid has on average, for containers that are painted after their content. */
public final class FluidColors {
    private static final int EMPTY_CONTAINER = 0xFFB4B4B4;
    /** Sprites are replaced when the resources reload, which also drops them from here. */
    private static final Map<TextureAtlasSprite, Integer> AVERAGES = new WeakHashMap<>();

    private FluidColors() {
    }

    /** Colors the first layer of a {@link FluidContainerItem}. */
    public static int containerColor(ItemStack stack, int tintIndex) {
        if (tintIndex != 0) {
            return 0xFFFFFFFF;
        }
        FluidStack fluid = FluidContainerItem.getFluid(stack);
        return fluid.isEmpty() ? EMPTY_CONTAINER : of(fluid);
    }

    /** Colors a pipe after what went through it last. */
    public static int ductColor(BlockState state, @Nullable BlockAndTintGetter level, @Nullable BlockPos pos, int tintIndex) {
        return tintIndex == 0 && level != null && pos != null
            && level.getBlockEntity(pos) instanceof FluidDuctBlockEntity duct && duct.getShownFluid() != Fluids.EMPTY
            ? of(new FluidStack(duct.getShownFluid(), 1))
            : 0xFFFFFFFF;
    }

    public static int of(FluidStack fluid) {
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance()
            .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
            .apply(extensions.getStillTexture(fluid));
        int average = AVERAGES.computeIfAbsent(sprite, FluidColors::average);
        return FastColor.ARGB32.opaque(FastColor.ARGB32.multiply(average, extensions.getTintColor(fluid)));
    }

    private static int average(TextureAtlasSprite sprite) {
        int width = sprite.contents().width();
        int height = sprite.contents().height();
        long red = 0;
        long green = 0;
        long blue = 0;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                // Textures store their colors the other way around.
                int color = sprite.getPixelRGBA(0, x, y);
                red += FastColor.ABGR32.red(color);
                green += FastColor.ABGR32.green(color);
                blue += FastColor.ABGR32.blue(color);
            }
        }
        int pixels = width * height;
        return FastColor.ARGB32.color(255, (int) (red / pixels), (int) (green / pixels), (int) (blue / pixels));
    }
}
