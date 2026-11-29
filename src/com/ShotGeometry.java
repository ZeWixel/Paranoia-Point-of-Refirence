package com;

/** Reject targets whose centre lies beyond the first wall on a finite shot ray. */
final class ShotGeometry {
    /** Squared distance to a finite segment. Use floating intermediates so long
     * shots do not overflow 32-bit products or fixed-point shifts. */
    static boolean intersects(int dx, int dy, int dz, int tx, int ty, int tz, int radius) {
        double length = (double)dx * dx + (double)dy * dy + (double)dz * dz;
        if (length == 0 || radius <= 0) return false;
        double t = ((double)tx * dx + (double)ty * dy + (double)tz * dz) / length;
        if (t < 0) t = 0;
        if (t > 1) t = 1;
        double x = tx - t * dx, y = ty - t * dy, z = tz - t * dz;
        return x*x + y*y + z*z < (double)radius * radius;
    }

    static boolean beyondWall(boolean hitWall, int dx, int dy, int dz, int tx, int ty, int tz) {
        if (!hitWall) return false;
        long lengthSquared = (long)dx*dx + (long)dy*dy + (long)dz*dz;
        long projection = (long)tx*dx + (long)ty*dy + (long)tz*dz;
        return projection > lengthSquared;
    }
}
