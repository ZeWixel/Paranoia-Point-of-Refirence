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
    public static void main(String[] args) {
        try { run(args); } catch (Throwable error) { error.printStackTrace(); System.exit(1); }
    }
    static void run(String[] args) throws Exception {
        Mobile.setPlatform(new MobilePlatform(240,320), new Runnable(){ public void run() {} });
        Mobile.getPlatform().dataPath = args[1];
        check(Mobile.getPlatform().load(new File(args[0]).toURI().toString()), "Load failed");
        Mobile.getPlatform().runJar(); screen("com.SplashScreen"); Thread.sleep(4000);
        key(56,120); key(53,120); key(56,120); key(53,120); screen("com.Menu");
        key(50,120); key(53,120); screen("com.DebugMenu");
        key(53,120); screen("com.GameScreen");
        Object game = Mobile.getDisplay().getCurrent();
        Object player = field(game, "player");
        Thread.sleep(1000);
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
        key(50, 4000); // walk through the opened door to the exit
        screen("com.LevelSelection");
        System.out.println("PASS: test room loads, floor supports player, closed door blocks, animation and passage work");
        System.exit(0);
    }
}
