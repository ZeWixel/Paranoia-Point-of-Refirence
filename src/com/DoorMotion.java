package com;

/** Deterministic slide, two-sided character barrier and ray occluder. */
final class DoorMotion {
    static final int PLANE_Z = -7970;
    static final int HALF_WIDTH = 1100;
    static final int HEIGHT = 2800;
    static final int OPEN_TICKS = 30;
    static final int SLIDE = 2400;
    private int ticks;

    void reset() { ticks = 0; }
    void update(boolean activated) { if (activated && ticks < OPEN_TICKS) ticks++; }
    boolean isOpen() { return ticks >= OPEN_TICKS; }
    int offsetX() { return ticks * SLIDE / OPEN_TICKS; }

    int blockedZ(int x, int previousZ, int z, int radius) {
        if (isOpen() || x < -HALF_WIDTH - radius || x > HALF_WIDTH + radius) return z;
        int near = PLANE_Z + radius, far = PLANE_Z - radius;
        if (previousZ >= PLANE_Z && z < near) return near;
        if (previousZ < PLANE_Z && z > far) return far;
        return z;
    }

    /** Ray fraction in 16.16 units, or -1 if the closed panel is missed. */
    int rayFraction(int x, int y, int z, int dx, int dy, int dz) {
        if (isOpen() || dz == 0) return -1;
        long numerator = (long)PLANE_Z - z;
        if ((numerator < 0 && dz > 0) || (numerator > 0 && dz < 0)) return -1;
        long fraction = (numerator << 16) / dz;
        if (fraction < 0 || fraction > 65536) return -1;
        long hitX = x + (((long)dx * fraction) >> 16);
        long hitY = y + (((long)dy * fraction) >> 16);
        if (hitX < -HALF_WIDTH || hitX > HALF_WIDTH || hitY < 0 || hitY > HEIGHT) return -1;
        return (int)fraction;
    }
}
