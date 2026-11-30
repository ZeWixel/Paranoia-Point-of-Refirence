package com;

public final class ExitGateTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        ExitGate legacy = new ExitGate(false);
        check(!legacy.interact(true,0,0,0,0,0,0));
        ExitGate gate = new ExitGate(true);
        check(!gate.interact(false,0,0,0,0,0,0));
        check(!gate.interact(true,1801,0,0,0,0,0));
        check(!gate.isActivated());
        check(gate.interact(true,1800,0,0,0,0,0));
        check(gate.isActivated() && !gate.interact(true,0,0,0,0,0,0));
        gate.reset();
        check(!gate.isActivated());
        System.out.println("Exit interaction tests passed");
    }
}
