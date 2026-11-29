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
        int y0 = ((Integer)player.getClass().getMethod("getPosY").invoke(player)).intValue();
        check(Math.abs(y0) < 300, "Player is not on the floor: " + y0);
        int[] pixels = Mobile.getPlatform().getLcdFrontbuffer().getDataBuffer();
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(240,320,java.awt.image.BufferedImage.TYPE_INT_RGB);
        img.setRGB(0,0,240,320,pixels,0,240);
        javax.imageio.ImageIO.write(img, "png", new File(args[1], "test-room.png"));
        key(50, 2000); // forward
        int z1 = ((Integer)player.getClass().getMethod("getPosZ").invoke(player)).intValue();
        int y1 = ((Integer)player.getClass().getMethod("getPosY").invoke(player)).intValue();
        check(z1 < z0 - 1000, "Forward movement failed: " + z0 + " -> " + z1);
        check(Math.abs(y1) < 300, "Player fell through floor: " + y1);
        key(50, 6000);
        screen("com.LevelSelection");
        System.out.println("PASS: test room loads, floor supports player, movement and exit work");
        System.exit(0);
    }
}
