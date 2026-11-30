package com;

public final class DoorMotionTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        DoorMotion door = new DoorMotion();
        int plane = DoorMotion.PLANE_Z;
        check(door.blockedZ(0, plane + 900, plane - 100, 800) == plane + 800);
        check(door.blockedZ(5000, plane + 900, plane - 100, 800) == plane - 100);
        check(door.blockedZ(0, plane - 900, plane + 100, 800) == plane - 800);
        check(door.rayFraction(0, 1500, plane + 2000, 0, 0, -4000) == 32768);
        check(door.rayFraction(2000, 1500, plane + 2000, 0, 0, -4000) == -1);
        check(door.rayFraction(0, 3000, plane + 2000, 0, 0, -4000) == -1);
        check(door.rayFraction(0, 1500, plane + 2000, 0, 0, 4000) == -1);
        for (int i = 0; i < DoorMotion.OPEN_TICKS - 1; i++) door.update(true);
        check(!door.isOpen() && door.offsetX() > 0);
        door.update(true);
        check(door.isOpen() && door.offsetX() == DoorMotion.SLIDE);
        check(door.blockedZ(0, plane + 900, plane - 100, 800) == plane - 100);
        check(door.rayFraction(0, 1500, plane + 2000, 0, 0, -4000) == -1);
        door.reset();
        check(!door.isOpen() && door.offsetX() == 0);
        door.update(false);
        check(door.offsetX() == 0);
        System.out.println("Door animation and barrier tests passed");
    }
}
