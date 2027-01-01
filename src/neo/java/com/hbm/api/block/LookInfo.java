package com.hbm.api.block;

import net.minecraft.network.chat.Component;

import java.util.List;

/** A machine without a menu, whose state shows next to the crosshair. */
public interface LookInfo {
    List<Component> getLookInfo();
}
