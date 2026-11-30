package com;
public final class EnemySpawnTest {
    static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        check(EnemySpawn.parse(null) == null && EnemySpawn.parse("") == null);
        EnemySpawn[] e = EnemySpawn.parse("ZOMBIE,0,0,-3200; CRAWLER,25,0,-29000;");
        check(e.length == 2 && e[0].type.equals("ZOMBIE") && e[1].type.equals("CRAWLER") && e[1].z == -29000);
        boolean bad=false; try { EnemySpawn.parse("GHOST,0,0,1"); } catch (IllegalArgumentException ex) { bad=true; } check(bad);
        bad=false; try { EnemySpawn.parse("ZOMBIE,0,0"); } catch (IllegalArgumentException ex) { bad=true; } check(bad);
        System.out.println("Fixed enemy placement tests passed");
    }
}
