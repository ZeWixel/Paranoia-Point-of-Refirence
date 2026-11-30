package com;

public final class ShotGeometryTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        check(ShotGeometry.beyondWall(true, 0, 0, -2000, 0, 0, -2100));
        check(!ShotGeometry.beyondWall(true, 0, 0, -2000, 0, 0, -1900));
        check(!ShotGeometry.beyondWall(false, 0, 0, -2000, 0, 0, -2100));
        check(ShotGeometry.beyondWall(true, 50000, 50000, 0, 60000, 60000, 0));
        check(ShotGeometry.intersects(0, 0, -32768, 0, 0, -12000, 400));
        check(!ShotGeometry.intersects(0, 0, -32768, 0, -1053, -12000, 400));
        check(ShotGeometry.intersects(0, -2700, -10000, 0, -1053, -3900, 400));
        check(!ShotGeometry.intersects(0, 0, -1000, 0, 0, -2000, 400));
        check(!ShotGeometry.intersects(0, 0, 0, 0, 0, 0, 400));
        check(ShotGeometry.intersects(32768, 32768, 0, 25000, 25000, 0, 10));
        System.out.println("Shot occlusion tests passed");
    }
}
