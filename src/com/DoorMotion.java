package com;

/** Small deterministic animation and barrier for the prototype door. */
final class DoorMotion {
    static final int PLANE_Z = -7970;
    static final int HALF_WIDTH = 1100;
    static final int OPEN_TICKS = 30;
    static final int SLIDE = 2400;
    private int ticks;

    void reset() { ticks = 0; }
    void update(boolean activated) { if (activated && ticks < OPEN_TICKS) ticks++; }
    boolean isOpen() { return ticks >= OPEN_TICKS; }
    int offsetX() { return ticks * SLIDE / OPEN_TICKS; }
    int blockedZ(int x, int z, int radius) {
        if (!isOpen() && x >= -HALF_WIDTH - radius && x <= HALF_WIDTH + radius &&
                z < PLANE_Z + radius && z > PLANE_Z - 2000) return PLANE_Z + radius;
        return z;
    }
}
