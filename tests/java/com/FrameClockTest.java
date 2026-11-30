package com;

public final class FrameClockTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        FrameClock clock = new FrameClock(50);
        check(clock.due(1000));
        check(!clock.due(1025));
        check(clock.due(1050));
        check(!clock.due(1050));
        check(clock.due(1500)); // late frame does not cause a catch-up burst
        check(!clock.due(1500));
        check(clock.due(1550));
        check(clock.due(100)); // wall-clock moved backwards
        clock.reset();
        check(clock.due(101));
        System.out.println("Frame clock tests passed");
    }
}
