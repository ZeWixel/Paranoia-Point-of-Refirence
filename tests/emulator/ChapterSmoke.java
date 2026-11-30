import java.io.File;
import org.recompile.mobile.Mobile;
import org.recompile.mobile.MobilePlatform;

/** Walk the authored first chapter with real input; also works without developer mode. */
public final class ChapterSmoke {
    public static void main(String[] args) {
        try { run(args); } catch (Throwable error) { error.printStackTrace(); System.exit(1); }
    }
    static void saveFrame(String directory, String name) throws Exception {
        int[] pixels = Mobile.getPlatform().getLcdFrontbuffer().getDataBuffer();
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(240,320,java.awt.image.BufferedImage.TYPE_INT_RGB);
        image.setRGB(0,0,240,320,pixels,0,240);
        javax.imageio.ImageIO.write(image, "png", new File(directory, name));
    }
    static void run(String[] args) throws Exception {
        Mobile.setPlatform(new MobilePlatform(240,320), new Runnable(){ public void run() {} });
        Mobile.getPlatform().dataPath = args[1];
        RoomSmoke.check(Mobile.getPlatform().load(new File(args[0]).toURI().toString()), "Load failed");
        Mobile.getPlatform().runJar(); RoomSmoke.screen("com.SplashScreen"); Thread.sleep(4000);
        RoomSmoke.key(56, 120); RoomSmoke.key(53, 120); RoomSmoke.key(56, 120); RoomSmoke.key(53, 120);
        RoomSmoke.screen("com.Menu"); RoomSmoke.key(53, 120); RoomSmoke.screen("com.LevelSelection");
        RoomSmoke.key(53, 120); RoomSmoke.screen("com.GameHelp"); RoomSmoke.key(53, 120);
        RoomSmoke.screen("com.StoryScreen");
        RoomSmoke.check(RoomSmoke.field(Mobile.getDisplay().getCurrent(), "preview") != null, "Chapter preview missing");
        RoomSmoke.key(53, 120); RoomSmoke.key(53, 120); RoomSmoke.key(53, 120);
        RoomSmoke.screen("com.GameScreen");
        Object game = Mobile.getDisplay().getCurrent();
        Object app = RoomSmoke.field(game, "main");
        Object scene = RoomSmoke.field(game, "scene");
        Object player = RoomSmoke.field(game, "player");
        RoomSmoke.check(((Integer)app.getClass().getMethod("getAvailableLevelCount").invoke(app)).intValue() == 1, "Expected fresh campaign");
        RoomSmoke.check(!((Boolean)scene.getClass().getMethod("isWinner", player.getClass()).invoke(scene, player)).booleanValue(), "Objective starts completed");
        Object[] bots = (Object[])RoomSmoke.field(scene, "bots");
        RoomSmoke.check(bots.length == 6 && bots[0].getClass().getName().equals("com.Zombie") && bots[1].getClass().getName().equals("com.Crawler"), "Expected six enemies including one of each type");
        RoomSmoke.key(-7, 120);
        for (int i = 0; i < 2; i++) {
            Object liveAnim = RoomSmoke.field(bots[i], "anim");
            Object meshes = RoomSmoke.field(liveAnim, "frames");
            Class type = liveAnim.getClass();
            Object anim = type.getConstructor(meshes.getClass(), Boolean.TYPE).newInstance(meshes, Boolean.TRUE);
            java.lang.reflect.Method setFrame = type.getMethod("setFrame", Integer.TYPE);
            java.lang.reflect.Method setRange = type.getMethod("setFrame", Integer.TYPE, Integer.TYPE, Integer.TYPE);
            java.lang.reflect.Method getMesh = type.getMethod("getMesh");
            RoomSmoke.check(getMesh.invoke(anim) != getMesh.invoke(liveAnim), "Animations share a mutable mesh");
            setFrame.invoke(anim, 0); short[] first = ((short[])RoomSmoke.field(anim, "scratch")).clone();
            setFrame.invoke(anim, 512); short[] halfway = ((short[])RoomSmoke.field(anim, "scratch")).clone();
            setFrame.invoke(anim, 1024); short[] second = ((short[])RoomSmoke.field(anim, "scratch")).clone();
            boolean moved = false;
            for (int j = 0; j < first.length; j++) {
                if (first[j] != second[j]) moved = true;
                RoomSmoke.check(halfway[j] == ((first[j] + second[j]) >> 1), "Incorrect interpolated position");
            }
            RoomSmoke.check(moved, "Enemy animation did not move");
            setFrame.invoke(anim, 8192);
            RoomSmoke.check(java.util.Arrays.equals(first, (short[])RoomSmoke.field(anim, "scratch")), "Walk animation did not loop");
            setRange.invoke(anim, 2048, 8, 4);
            RoomSmoke.check(!java.util.Arrays.equals(first, (short[])RoomSmoke.field(anim, "scratch")), "Attack pose matches walking pose");
        }
        // Exercise the real attack timing for both bots while the game is paused.
        Object houseForCombat = scene.getClass().getMethod("getHouse").invoke(scene);
        java.lang.reflect.Method recompute = houseForCombat.getClass().getMethod("recomputePart", player.getClass().getSuperclass().getSuperclass());
        RoomSmoke.teleport(player, 0, 0, 5000);
        for (int i = 0; i < 2; i++) {
            Object bot = bots[i];
            RoomSmoke.teleport(bot, 0, 0, 4500);
            recompute.invoke(houseForCombat, bot);
            java.lang.reflect.Field state = bot.getClass().getDeclaredField("state"); state.setAccessible(true); state.setInt(bot, 2);
            java.lang.reflect.Field enemy = bot.getClass().getDeclaredField("enemy"); enemy.setAccessible(true); enemy.set(bot, player);
            java.lang.reflect.Field tick = bot.getClass().getDeclaredField("attackTick"); tick.setAccessible(true); tick.setInt(bot, 0);
            java.lang.reflect.Field frameField = bot.getClass().getSuperclass().getSuperclass().getDeclaredField("frame"); frameField.setAccessible(true); frameField.setInt(bot, 1);
            java.lang.reflect.Method action = bot.getClass().getDeclaredMethod("action", scene.getClass()); action.setAccessible(true);
            player.getClass().getMethod("setHp", Integer.TYPE).invoke(player, 100);
            for (int j=0; j<5; j++) action.invoke(bot, scene);
            RoomSmoke.check(((Integer)player.getClass().getMethod("getHp").invoke(player)).intValue() == 100, "Attack hit before impact");
            action.invoke(bot, scene);
            RoomSmoke.check(((Integer)player.getClass().getMethod("getHp").invoke(player)).intValue() == 97, "Attack missed its impact");
            RoomSmoke.teleport(player, -4000, 0, 5000);
            tick.setInt(bot, 0);
            for (int j=0; j<6; j++) action.invoke(bot, scene);
            RoomSmoke.check(((Integer)player.getClass().getMethod("getHp").invoke(player)).intValue() == 97, "Attack hit outside range");
            RoomSmoke.teleport(player, 0, 0, 5000);
        }
        player.getClass().getMethod("setHp", Integer.TYPE).invoke(player, 100);
        if (args.length >= 3 && "developer".equals(args[2])) RoomSmoke.key(48, 120);
        scene.getClass().getMethod("reset").invoke(scene);
        Object house = scene.getClass().getMethod("getHouse").invoke(scene);
        java.lang.reflect.Method floor = house.getClass().getMethod("getFloorY", Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
        RoomSmoke.check(((Integer)floor.invoke(house, 0, 6500, 1500, -16500)).intValue() == 0, "Side room has no floor");
        Object ray = RoomSmoke.field(house, "ray").getClass().newInstance();
        Object rayStart = ray.getClass().getMethod("getStart").invoke(ray);
        Object rayDir = ray.getClass().getMethod("getDir").invoke(ray);
        rayStart.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(rayStart, 3000, 1500, -16500);
        rayDir.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(rayDir, 26000, 0, 0);
        house.getClass().getMethod("rayCast", Integer.TYPE, ray.getClass()).invoke(house, 0, ray);
        Object hit = ray.getClass().getMethod("getCollisionPoint").invoke(ray);
        RoomSmoke.check(((Boolean)ray.getClass().getMethod("isCollision").invoke(ray)).booleanValue() && hit.getClass().getField("x").getInt(hit) >= 28000, "Side room doorway blocked: hit=" + ray.getClass().getMethod("isCollision").invoke(ray) + " x=" + hit.getClass().getField("x").getInt(hit));
        // Both new wings have floors, open partition passages and a solid outer wall.
        for (int x : new int[]{-25000, 25000})
            RoomSmoke.check(((Integer)floor.invoke(house, 0, x, 1500, -17000)).intValue() == 0, "Wing floor missing: " + x);
        for (int direction : new int[]{-1, 1}) {
            ray.getClass().getMethod("reset").invoke(ray);
            rayStart.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(rayStart, direction < 0 ? -3000 : 8000, 1500, -17000);
            rayDir.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(rayDir, direction * 27000, 0, 0);
            house.getClass().getMethod("rayCast", Integer.TYPE, ray.getClass()).invoke(house, 0, ray);
            Object wingHit = ray.getClass().getMethod("getCollisionPoint").invoke(ray);
            RoomSmoke.check(((Boolean)ray.getClass().getMethod("isCollision").invoke(ray)).booleanValue() && direction * wingHit.getClass().getField("x").getInt(wingHit) >= 28490, "Wing passage blocked: " + direction);
        }
        // The spawn and exit must lead to real recessed bulkheads, not
        // unmarked wall or an invisible completion point in empty space.
        int[] starts = {5000, -30000};
        int[] directions = {3500, -3000};
        int[] expectedDoors = {7000, -32500};
        for (int i=0; i<2; i++) {
            ray.getClass().getMethod("reset").invoke(ray);
            rayStart.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(rayStart, 0, 1500, starts[i]);
            rayDir.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(rayDir, 0, 0, directions[i]);
            house.getClass().getMethod("rayCast", Integer.TYPE, ray.getClass()).invoke(house, 0, ray);
            RoomSmoke.check(((Boolean)ray.getClass().getMethod("isCollision").invoke(ray)).booleanValue() &&
                Math.abs(hit.getClass().getField("z").getInt(hit) - expectedDoors[i]) <= 3, "Missing recessed entry/exit door " + i + " collision=" + ray.getClass().getMethod("isCollision").invoke(ray) + " z=" + hit.getClass().getField("z").getInt(hit));
        }
        java.util.Vector objects = (java.util.Vector)house.getClass().getMethod("getObjects").invoke(house);
        RoomSmoke.check(objects.contains(bots[0]) && objects.contains(bots[1]), "Reset did not restore fixed enemies");
        RoomSmoke.key(-6, 120);
        Thread.sleep(700);
        saveFrame(args[1], "first-view.png");
        RoomSmoke.key(53, 6000);
        int frags = ((Integer)player.getClass().getMethod("getFrags").invoke(player)).intValue();
        RoomSmoke.check(frags >= 1, "Initial infected not defeated: " + frags);
        RoomSmoke.check(!((Boolean)scene.getClass().getMethod("isWinner", player.getClass()).invoke(scene, player)).booleanValue(), "One kill must not complete objective");
        RoomSmoke.key(50, 6500); // walk to door, without teleporting
        int z = ((Integer)player.getClass().getMethod("getPosZ").invoke(player)).intValue();
        RoomSmoke.check(z >= -7200 && z < -5000, "Did not reach closed door: " + z);
        saveFrame(args[1], "closed-door.png");
        RoomSmoke.key(42, 120); Thread.sleep(2200);
        RoomSmoke.key(50, 9000); // cross the first passage into the corridor
        int pos = ((Integer)player.getClass().getMethod("getPosZ").invoke(player)).intValue();
        System.out.println("Corridor position " + pos + " crawler at " + bots[1].getClass().getMethod("getPosZ").invoke(bots[1]));
        saveFrame(args[1], "crawler-view.png");
        RoomSmoke.key(49, 650); // look down toward the crawler
        saveFrame(args[1], "crawler-aim.png");
        RoomSmoke.key(53, 8000);
        int kills = ((Integer)player.getClass().getMethod("getFrags").invoke(player)).intValue();
        System.out.println("health=" + player.getClass().getMethod("getHp").invoke(player) + " crawler hp=" + bots[1].getClass().getMethod("getHp").invoke(bots[1]) + " crawler z=" + bots[1].getClass().getMethod("getPosZ").invoke(bots[1]));
        RoomSmoke.check(kills >= 2, "Both distinct enemies must be defeated: " + kills);
        RoomSmoke.key(51, 650); // restore view
        RoomSmoke.key(50, 12000); // walk to the end of the last chamber
        RoomSmoke.screen("com.LevelSelection");
        int unlocked = ((Integer)app.getClass().getMethod("getAvailableLevelCount").invoke(app)).intValue();
        RoomSmoke.check(unlocked >= 2, "Second level was not unlocked");
        javax.microedition.rms.RecordStore saved = javax.microedition.rms.RecordStore.openRecordStore("POR_CHECKPOINT", false);
        java.io.DataInputStream in = new java.io.DataInputStream(new java.io.ByteArrayInputStream(saved.getRecord(1)));
        RoomSmoke.check(in.readInt() == 1 && in.readInt() == 2, "Next-level checkpoint missing");
        int money = in.readInt();
        int ammo = in.readInt();
        RoomSmoke.check(money >= 10 && ammo > 0, "Checkpoint did not preserve combat rewards and pistol ammo");
        saved.closeRecordStore();
        System.out.println("PASS: first chapter combat, door, all sections, exit, level unlock and checkpoint");
        System.exit(0);
    }
}
