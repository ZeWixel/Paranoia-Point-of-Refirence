package com;

public final class ScenarioTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    public static void main(String[] args) {
        Scenario empty = new Scenario(null);
        check(empty.update(0, 0, 0) == 0);
        Scenario scenario = new Scenario("100,0,200,1; 100,0,200,2; 5000,0,0,3;");
        check(scenario.update(100, 2300, 200) == 0);
        check(scenario.update(100, 0, 200) == 1);
        check(scenario.update(100, 0, 200) == 2);
        check(scenario.update(100, 0, 200) == 0);
        check(scenario.update(5000, 0, 0) == 3);
        scenario.reset();
        check(scenario.update(100, 0, 200) == 1);
        boolean invalid = false;
        try { new Scenario("0,0,0,0"); } catch (IllegalArgumentException expected) { invalid = true; }
        check(invalid);
        System.out.println("Scenario trigger tests passed");
    }
}
