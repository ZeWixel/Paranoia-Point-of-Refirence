package com;

/** Platform-independent pickup proximity and effect rules. */
final class PickupRules {
    static final int HEALTH = 1, AMMO = 2;
    static final int RADIUS = 1800;
    static final int VERTICAL_RANGE = 2200;
    static boolean near(int x, int y, int z, int px, int py, int pz) {
        long dx = (long)x - px, dy = (long)y - py, dz = (long)z - pz;
        return dy >= -VERTICAL_RANGE && dy <= VERTICAL_RANGE &&
               dx >= -RADIUS && dx <= RADIUS && dz >= -RADIUS && dz <= RADIUS &&
               dx * dx + dz * dz <= (long)RADIUS * RADIUS;
    }
    static int healed(int hp) { return Math.min(100, hp + 35); }
}
