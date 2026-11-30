package com;

import java.util.Vector;

/** FIFO radio dialogue; pages in a trigger are separated by '|'. */
final class DialogueQueue {
    private final Vector pending = new Vector();
    private final int duration;
    private String current;
    private int remaining;

    DialogueQueue(int duration) {
        if (duration <= 0) throw new IllegalArgumentException("duration");
        this.duration = duration;
    }

    void add(String script) {
        if (script == null) return;
        int from = 0;
        for (int i = 0; i <= script.length(); i++) {
            if (i == script.length() || script.charAt(i) == '|') {
                String page = script.substring(from, i).trim();
                if (page.length() != 0) pending.addElement(page);
                from = i + 1;
            }
        }
        if (current == null) next();
    }

    void tick() {
        if (current != null && --remaining <= 0) next();
    }

    private void next() {
        if (pending.size() == 0) { current = null; remaining = 0; }
        else {
            current = (String)pending.elementAt(0);
            pending.removeElementAt(0);
            remaining = duration;
        }
    }

    String current() { return current; }
    void reset() { pending.removeAllElements(); current = null; remaining = 0; }
}
