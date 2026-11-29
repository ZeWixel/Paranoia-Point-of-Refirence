package com;

public final class MessageLayoutTest {
    private static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        int y = 20, height = 280;
        int single = MessageLayout.panelHeight(1, 16, height);
        int multi = MessageLayout.panelHeight(3, 16, height);
        check(single == 20 && multi == 52);
        check(MessageLayout.panelTop(y, height, single) == 280);
        check(MessageLayout.panelTop(y, height, multi) == 248);
        check(MessageLayout.panelTop(y, height, multi) > y + height / 2);
        check(MessageLayout.panelTop(0, 128, MessageLayout.panelHeight(2, 16, 128)) == 92);
        check(MessageLayout.panelTop(24, 200, MessageLayout.panelHeight(2, 13, 200)) == 194);
        check(MessageLayout.panelHeight(100, 16, height) == height);
        check(MessageLayout.panelHeight(0, 16, height) == 0);
        check(MessageLayout.panelHeight(1, 16, 0) == 0);
        System.out.println("Bottom message placement tests passed");
    }
}
