package com.hbm.darkfusion;

import net.minecraft.core.Direction;

/** A block entity that does something with the beam of a dark fusion emitter. The beam ends there. */
public interface LaserReceiver {
    /** @param travel the way the beam goes */
    void receiveLaser(long sparks, Direction travel);
}
