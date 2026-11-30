import java.io.File;
import java.lang.reflect.Field;
import org.recompile.mobile.Mobile;
import org.recompile.mobile.MobilePlatform;

/** Tests loading, rendering, movement, floor collision and exiting the test room. */
public final class RoomSmoke {
    static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
    static void key(int code, int ms) throws Exception {
        MobilePlatform.keyPressed(code); Thread.sleep(ms); MobilePlatform.keyReleased(code); Thread.sleep(350);
    }
    static void screen(String name) throws Exception {
        long until = System.currentTimeMillis() + 12000;
        while (System.currentTimeMillis() < until) {
            if (Mobile.getDisplay() != null && Mobile.getDisplay().getCurrent() != null &&
                name.equals(Mobile.getDisplay().getCurrent().getClass().getName())) return;
            Thread.sleep(50);
        }
        throw new AssertionError("Expected " + name);
    }
    static Object field(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(o);
    }
    static boolean reachesFloor(Object player) throws Exception {
        // Rendering temporarily raises the shared position by the player's height.
        // Sample until an update-side value is visible, not during camera setup.
        for (int i = 0; i < 40; i++) {
            int y = ((Integer)player.getClass().getMethod("getPosY").invoke(player)).intValue();
            if (Math.abs(y) < 300) return true;
            Thread.sleep(25);
        }
        return false;
    }
    static void teleport(final Object player, final int x, final int y, final int z) throws Exception {
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        final Exception[] error = new Exception[1];
        Mobile.getDisplay().callSerially(new Runnable() {
            public void run() {
                try {
                    Object ch = player.getClass().getMethod("getCharacter").invoke(player);
                    Object p = ch.getClass().getMethod("getPosition").invoke(ch);
                    Object speed = ch.getClass().getMethod("getSpeed").invoke(ch);
                    p.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(p, x, y, z);
                    speed.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(speed, 0, 0, 0);
                } catch (Exception ex) { error[0] = ex; }
                finally { done.countDown(); }
            }
        });
        check(done.await(3, java.util.concurrent.TimeUnit.SECONDS), "Teleport timed out");
        if (error[0] != null) throw error[0];
        Thread.sleep(700);
    }
    static int traceDoor(Object game) throws Exception {
        Object scene = field(game, "scene");
        Object house = scene.getClass().getMethod("getHouse").invoke(scene);
        Class<?> rayClass = field(house, "ray").getClass();
        Object ray = rayClass.newInstance();
        Object start = rayClass.getMethod("getStart").invoke(ray);
        Object direction = rayClass.getMethod("getDir").invoke(ray);
        start.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(start, 0, 1500, -6000);
        direction.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(direction, 0, 0, -6000);
        house.getClass().getMethod("rayCast", Integer.TYPE, rayClass).invoke(house, 0, ray);
        check(((Boolean)rayClass.getMethod("isCollision").invoke(ray)).booleanValue(), "Ray did not hit anything");
        Object point = rayClass.getMethod("getCollisionPoint").invoke(ray);
        return point.getClass().getField("z").getInt(point);
    }
    public static void main(String[] args) {
        try { run(args); } catch (Throwable error) { error.printStackTrace(); System.exit(1); }
    }
    static void run(String[] args) throws Exception {
        Mobile.setPlatform(new MobilePlatform(240,320), new Runnable(){ public void run() {} });
        Mobile.getPlatform().dataPath = args[1];
        check(Mobile.getPlatform().load(new File(args[0]).toURI().toString()), "Load failed");
        Mobile.getPlatform().runJar(); screen("com.SplashScreen"); Thread.sleep(4000);
        key(53,120); key(56,120); key(53,120); screen("com.Menu"); // Russian, sound off
        key(50,120); key(53,120); screen("com.DebugMenu");
        key(53,120); screen("com.GameScreen");
        Object game = Mobile.getDisplay().getCurrent();
        Object app = field(game, "main");
        check(((Boolean)app.getClass().getMethod("isRussian").invoke(app)).booleanValue(), "Russian was not selected");
        Object locale = app.getClass().getMethod("getGameText$6783a6a7").invoke(app);
        String missionText = (String)locale.getClass().getMethod("getString", String.class).invoke(locale, "ELIMINATE_TARGET");
        check("УНИЧТОЖЬ ЗАРАЖЕННЫХ".equals(missionText), "Russian text was corrupted");
        // Frame selection uses complete meshes rather than mutating shared
        // vertex buffers; the loop length comes from the actual model.
        Object sceneForAnimation = field(game, "scene");
        Object bot = ((Object[])field(sceneForAnimation, "bots"))[0];
        Object currentAnimation = field(bot, "anim");
        Class<?> morphType = currentAnimation.getClass();
        Field meshesField = bot.getClass().getDeclaredField("meshes");
        meshesField.setAccessible(true);
        Object meshes = meshesField.get(null);
        Object animation = morphType.getConstructor(meshes.getClass()).newInstance(meshes);
        java.lang.reflect.Method getMesh = morphType.getMethod("getMesh");
        java.lang.reflect.Method setFrame = morphType.getMethod("setFrame", Integer.TYPE);
        Object first = getMesh.invoke(animation);
        setFrame.invoke(animation, 1024);
        check(first != getMesh.invoke(animation), "Second complete frame not selected");
        setFrame.invoke(animation, 1024 * java.lang.reflect.Array.getLength(meshes));
        check(first == getMesh.invoke(animation), "Animation did not loop");
        setFrame.invoke(animation, Integer.MIN_VALUE);
        check(first == getMesh.invoke(animation), "Overflow frame failed");
        Object player = field(game, "player");
        Object scene = field(game, "scene");
        java.lang.reflect.Method isWinner = scene.getClass().getMethod("isWinner", player.getClass());
        check(!((Boolean)isWinner.invoke(scene, player)).booleanValue(), "Objective starts completed");
        Thread.sleep(1000);
        // Enable god mode so the combat test is deterministic despite rendering speed.
        key(-7, 120); key(48, 120); key(-6, 120);
        check(((Integer)player.getClass().getMethod("getFrags").invoke(player)).intValue() == 0, "Unexpected initial frag");
        key(53, 6000); // Shoot the approaching zombie with the pistol.
        int frags = ((Integer)player.getClass().getMethod("getFrags").invoke(player)).intValue();
        check(frags >= 1, "Zombie was not defeated by the pistol: " + frags);
        check(((Boolean)isWinner.invoke(scene, player)).booleanValue(), "Objective did not update after kill");
        check(traceDoor(game) == -7970, "Closed door must stop rays");
        Object arsenal = player.getClass().getMethod("getArsenal").invoke(player);
        Object weapon = arsenal.getClass().getMethod("currentWeapon").invoke(arsenal);
        int ammo = ((Integer)weapon.getClass().getMethod("getAmmo").invoke(weapon)).intValue();
        teleport(player, -2200, 0, 0);
        int ammoAfter = ((Integer)weapon.getClass().getMethod("getAmmo").invoke(weapon)).intValue();
        check(ammoAfter == ammo + 50, "Ammo pickup did not grant 50 rounds");
        player.getClass().getMethod("setHp", Integer.TYPE).invoke(player, 50);
        teleport(player, 2200, 0, -1000);
        check(((Integer)player.getClass().getMethod("getHp").invoke(player)).intValue() == 85, "Health pickup did not heal");
        teleport(player, 0, 0, 5000);
        int z0 = ((Integer)player.getClass().getMethod("getPosZ").invoke(player)).intValue();
        check(reachesFloor(player), "Player is not on the floor");
        int[] pixels = Mobile.getPlatform().getLcdFrontbuffer().getDataBuffer();
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(240,320,java.awt.image.BufferedImage.TYPE_INT_RGB);
        img.setRGB(0,0,240,320,pixels,0,240);
        javax.imageio.ImageIO.write(img, "png", new File(args[1], "test-room.png"));
        key(42, 120); // star far from the door must do nothing
        check("com.GameScreen".equals(Mobile.getDisplay().getCurrent().getClass().getName()), "Remote exit activation");
        key(50, 2000); // forward
        int z1 = ((Integer)player.getClass().getMethod("getPosZ").invoke(player)).intValue();
        check(z1 < z0 - 1000, "Forward movement failed: " + z0 + " -> " + z1);
        check(reachesFloor(player), "Player fell through floor");
        key(50, 6000);
        check("com.GameScreen".equals(Mobile.getDisplay().getCurrent().getClass().getName()), "Exit activated without interaction");
        int closedZ = ((Integer)player.getClass().getMethod("getPosZ").invoke(player)).intValue();
        check(closedZ >= -7200, "Player crossed the closed door: " + closedZ);
        key(-7, 120); // pause near the exit
        key(42, 120); // interaction is ignored while paused
        check(((Boolean)field(game, "paused")).booleanValue(), "Star closed pause");
        key(-6, 120); // resume
        check("com.GameScreen".equals(Mobile.getDisplay().getCurrent().getClass().getName()), "Exit activated while paused");
        key(42, 120); // star starts the door animation
        Thread.sleep(2200);
        check("com.GameScreen".equals(Mobile.getDisplay().getCurrent().getClass().getName()), "Door opening should not complete level");
        check(traceDoor(game) != -7970, "Open door must allow rays through");
        key(50, 4000); // walk through the opened door to the exit
        screen("com.LevelSelection");
        System.out.println("PASS: test room loads, floor supports player, combat, pickups, ray blocking, door and passage work");
        System.exit(0);
    }
}
