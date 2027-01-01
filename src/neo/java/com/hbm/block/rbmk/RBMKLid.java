package com.hbm.block.rbmk;

import net.minecraft.util.StringRepresentable;

public enum RBMKLid implements StringRepresentable {
    NONE("none"),
    CONCRETE("concrete"),
    GLASS("glass");

    private final String name;

    RBMKLid(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
