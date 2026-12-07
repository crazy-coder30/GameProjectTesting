package com.penfight.core;

/** Anything that changes over time (pens, effects). */
public interface Updatable {

    /** Advance by the given time step in seconds. */
    void update(double deltaSeconds);
}
