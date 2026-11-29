package com;

/** Optional proximity interaction for a level exit. */
final class ExitGate {
    private final boolean requiresInteraction;
    private boolean activated;

    ExitGate(boolean requiresInteraction) {
        this.requiresInteraction = requiresInteraction;
    }

    boolean requiresInteraction() { return requiresInteraction; }
    boolean isActivated() { return activated; }
    void reset() { activated = false; }

    boolean interact(boolean alive, int x, int y, int z, int exitX, int exitY, int exitZ) {
        if (!requiresInteraction || activated || !alive ||
            !PickupRules.near(exitX, exitY, exitZ, x, y, z)) return false;
        activated = true;
        return true;
    }
}
