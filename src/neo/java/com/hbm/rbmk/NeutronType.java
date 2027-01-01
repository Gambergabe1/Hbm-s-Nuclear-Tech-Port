package com.hbm.rbmk;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public enum NeutronType {
    FAST("trait.rbmk.neutron.fast"),
    SLOW("trait.rbmk.neutron.slow"),
    /** Only used to describe what a fuel accepts, never for flux travelling through the reactor. */
    ANY("trait.rbmk.neutron.any");

    private final String translationKey;

    NeutronType(String translationKey) {
        this.translationKey = translationKey;
    }

    public MutableComponent displayName() {
        return Component.translatable(translationKey);
    }
}
