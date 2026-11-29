package com;
import java.util.Vector;

public final class TextLayoutTest {
    private static final TextLayout.Metrics METRICS = new TextLayout.Metrics() {
        public int width(char c) { return 1; }
    };
    private static void expect(String source, int width, String[] expected) {
        Vector v = TextLayout.wrap(source, width, METRICS);
        if (v.size() != expected.length) throw new AssertionError(source + ": " + v);
        for (int i = 0; i < expected.length; i++)
            if (!expected[i].equals(v.elementAt(i))) throw new AssertionError(source + ": " + v);
    }
    public static void main(String[] args) {
        expect("ONE TWO THREE", 5, new String[]{"ONE", "TWO", "THREE"});
        expect("LONGWORD", 3, new String[]{"LON", "GWO", "RD"});
        expect("A\n\nB", 5, new String[]{"A", "", "B"});
        expect("AB", 0, new String[]{"A", "B"});
        expect("A B", 1, new String[]{"A", "B"});
        expect("", 10, new String[]{});
        System.out.println("Text wrapping tests passed");
    }
}
