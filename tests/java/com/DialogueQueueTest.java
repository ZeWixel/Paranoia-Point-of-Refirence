package com;

public final class DialogueQueueTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        DialogueQueue q = new DialogueQueue(2);
        q.add(null); q.add(" | FIRST | SECOND | "); q.add("THIRD");
        check("FIRST".equals(q.current()));
        q.tick(); check("FIRST".equals(q.current()));
        q.tick(); check("SECOND".equals(q.current()));
        q.tick(); q.tick(); check("THIRD".equals(q.current()));
        q.tick(); q.tick(); check(q.current() == null);
        q.add("A|B"); q.reset(); check(q.current() == null);
        q.tick(); check(q.current() == null);
        q.add("C"); check("C".equals(q.current()));
        System.out.println("Dialogue queue tests passed");
    }
}
