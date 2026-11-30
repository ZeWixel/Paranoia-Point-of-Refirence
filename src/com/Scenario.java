package com;

/** Small one-shot location script. Definitions are x,y,z,event;... in world units. */
final class Scenario {
    private final int[] x, y, z, event;
    private final boolean[] fired;

    Scenario(String definition) {
        String[] records = split(definition, ';');
        x = new int[records.length]; y = new int[records.length]; z = new int[records.length];
        event = new int[records.length]; fired = new boolean[records.length];
        for (int i = 0; i < records.length; i++) {
            String[] parts = split(records[i], ',');
            if (parts.length != 4) throw new IllegalArgumentException("Bad scenario trigger: " + records[i]);
            x[i] = Integer.parseInt(parts[0].trim());
            y[i] = Integer.parseInt(parts[1].trim());
            z[i] = Integer.parseInt(parts[2].trim());
            event[i] = Integer.parseInt(parts[3].trim());
            if (event[i] <= 0) throw new IllegalArgumentException("Bad scenario event");
        }
    }

    private static String[] split(String text, char separator) {
        if (text == null || text.length() == 0) return new String[0];
        java.util.Vector parts = new java.util.Vector();
        int from = 0;
        for (int i = 0; i <= text.length(); i++) {
            if (i == text.length() || text.charAt(i) == separator) {
                String part = text.substring(from, i).trim();
                if (part.length() > 0) parts.addElement(part);
                from = i + 1;
            }
        }
        String[] result = new String[parts.size()];
        parts.copyInto(result);
        return result;
    }

    int update(int px, int py, int pz) {
        for (int i = 0; i < fired.length; i++) {
            if (!fired[i] && PickupRules.near(x[i], y[i], z[i], px, py, pz)) {
                fired[i] = true;
                return event[i];
            }
        }
        return 0;
    }

    void reset() {
        for (int i = 0; i < fired.length; i++) fired[i] = false;
    }
}
