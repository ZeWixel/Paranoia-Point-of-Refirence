package com;

/** Placement of a compact subtitle panel against the bottom of the 3D viewport. */
final class MessageLayout {
    static int panelHeight(int lines, int lineHeight, int viewportHeight) {
        if (lines <= 0 || lineHeight <= 0 || viewportHeight <= 0) return 0;
        long requested = (long)lines * lineHeight + 4;
        return (int)Math.min((long)viewportHeight, requested);
    }
    static int panelTop(int viewportY, int viewportHeight, int panelHeight) {
        return viewportY + viewportHeight - panelHeight;
    }
}
