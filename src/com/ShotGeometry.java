package com;

/** Reject targets whose centre lies beyond the first wall on a finite shot ray. */
final class ShotGeometry {
    static boolean beyondWall(boolean hitWall, int dx, int dy, int dz, int tx, int ty, int tz) {
        if (!hitWall) return false;
        long lengthSquared = (long)dx*dx + (long)dy*dy + (long)dz*dz;
        long projection = (long)tx*dx + (long)ty*dy + (long)tz*dz;
        return projection > lengthSquared;
    }
}
