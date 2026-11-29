package com;

public final class ShotGeometryTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        check(ShotGeometry.beyondWall(true, 0, 0, -2000, 0, 0, -2100));
        check(!ShotGeometry.beyondWall(true, 0, 0, -2000, 0, 0, -1900));
        check(!ShotGeometry.beyondWall(false, 0, 0, -2000, 0, 0, -2100));
        check(ShotGeometry.beyondWall(true, 50000, 50000, 0, 60000, 60000, 0));
        System.out.println("Shot occlusion tests passed");
    }
}
