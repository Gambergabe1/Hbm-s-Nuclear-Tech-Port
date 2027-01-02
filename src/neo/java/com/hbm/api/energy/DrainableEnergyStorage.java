package com.hbm.api.energy;

import net.neoforged.neoforge.energy.IEnergyStorage;

/** Loses everything to an electromagnetic pulse, even if it does not give energy to anyone. */
public interface DrainableEnergyStorage extends IEnergyStorage {
    void drain();
}
