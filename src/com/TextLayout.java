package com;

import java.util.Vector;

/** Word wrapping shared by text screens and radio subtitles. */
final class TextLayout {
    interface Metrics { int width(char c); }

    static Vector wrap(String text, int width, Metrics metrics) {
        Vector lines = new Vector();
        int start = 0;
        while (start < text.length()) {
            if (text.charAt(start) == '\n') {
                lines.addElement("");
                start++;
                continue;
            }
            int end = start, size = 0, lastSpace = -1;
            while (end < text.length() && text.charAt(end) != '\n') {
                char c = text.charAt(end);
                int next = metrics.width(c);
                if (size + next > width) break;
                size += next;
                if (c == ' ') lastSpace = end;
                end++;
            }
            if (end == start) end++; // Always make progress, even on a tiny screen.
            else if (end < text.length() && text.charAt(end) != '\n' && lastSpace >= start) end = lastSpace;
            lines.addElement(text.substring(start, end).trim());
            start = end;
            while (start < text.length() && text.charAt(start) == ' ') start++;
            if (start < text.length() && text.charAt(start) == '\n') start++;
        }
        return lines;
    }
}
