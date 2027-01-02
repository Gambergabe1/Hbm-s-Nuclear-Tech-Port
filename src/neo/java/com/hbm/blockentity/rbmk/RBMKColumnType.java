package com.hbm.blockentity.rbmk;

/** What a column is, and where its icon sits in the console texture. */
public enum RBMKColumnType {
    BLANK(0),
    FUEL(10),
    CONTROL(20),
    BOILER(40),
    MODERATOR(50),
    ABSORBER(60),
    REFLECTOR(70),
    OUTGASSER(80);

    private final int consoleTextureX;

    RBMKColumnType(int consoleTextureX) {
        this.consoleTextureX = consoleTextureX;
    }

    public int consoleTextureX() {
        return consoleTextureX;
    }
}
