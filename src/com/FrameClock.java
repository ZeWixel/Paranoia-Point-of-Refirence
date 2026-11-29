package com;

/** Caps simulation to one update per period; never replays missed frames. */
final class FrameClock {
    private final int period;
    private long next;
    private boolean started;
    FrameClock(int period) { this.period = period; }
    void reset() { started = false; }
    boolean due(long now) {
        if (!started || now < next - period) {
            started = true;
            next = now + period;
            return true;
        }
        if (now < next) return false;
        next += period;
        if (now >= next) next = now + period;
        return true;
    }
}
