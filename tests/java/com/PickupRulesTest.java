package com;

public final class PickupRulesTest {
    private static void check(boolean condition) { if (!condition) throw new AssertionError(); }
    public static void main(String[] args) {
        check(PickupRules.near(0, 0, 0, 1800, 2200, 0));
        check(!PickupRules.near(0, 0, 0, 1801, 0, 0));
        check(!PickupRules.near(0, 0, 0, 0, 2201, 0));
        check(!PickupRules.near(Integer.MAX_VALUE, 0, Integer.MIN_VALUE, Integer.MIN_VALUE, 0, Integer.MAX_VALUE));
        check(PickupRules.healed(90) == 100 && PickupRules.healed(20) == 55);
        Magazine magazine = new Magazine(12, 10);
        magazine.setAmmo(10);
        magazine.addAmmo(50);
        check(magazine.getAmmo() == 60);
        magazine.addAmmo(100000);
        check(magazine.getAmmo() == Short.MAX_VALUE);
        System.out.println("Pickup and ammunition tests passed");
    }
}
