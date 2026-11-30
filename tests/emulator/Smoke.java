import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.recompile.mobile.Mobile;
import org.recompile.mobile.MobilePlatform;

/** Headless integration smoke test against a separately built FreeJ2ME-Plus. */
public final class Smoke {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    private static String screen() {
        return Mobile.getDisplay().getCurrent().getClass().getName();
    }
    private static void waitScreen(String name) throws Exception {
        long end = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < end) {
            if (Mobile.getDisplay() != null && Mobile.getDisplay().getCurrent() != null && screen().equals(name)) return;
            Thread.sleep(50);
        }
        throw new AssertionError("Expected " + name + ", got " + screen());
    }
    private static void key(int code) throws Exception {
        MobilePlatform.keyPressed(code);
        Thread.sleep(120);
        MobilePlatform.keyReleased(code);
        Thread.sleep(350);
    }
    private static Object field(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
    public static void main(String[] args) {
        try { run(args); } catch (Throwable error) { error.printStackTrace(); System.exit(1); }
    }
    private static void run(String[] args) throws Exception {
        Mobile.setPlatform(new MobilePlatform(240, 320), new Runnable() { public void run() {} });
        Mobile.getPlatform().dataPath = args[1];
        check(Mobile.getPlatform().load(new File(args[0]).toURI().toString()), "Cannot load MIDlet");
        Mobile.getPlatform().runJar();
        waitScreen("com.SplashScreen");
        Thread.sleep(4000); // splash timer, then language selection
        key(56); // English is the second language
        key(53);
        key(56); // sound off
        key(53);
        waitScreen("com.Menu");
        key(53); waitScreen("com.LevelSelection");
        key(53); waitScreen("com.GameHelp");
        key(53); waitScreen("com.StoryScreen");
        key(53); key(53); key(53);
        waitScreen("com.GameScreen");
        Object game = Mobile.getDisplay().getCurrent();
        Thread.sleep(1800);
        Object scene = field(game, "scene");
        Method getFrame = scene.getClass().getMethod("getFrame");
        int frame = ((Integer)getFrame.invoke(scene)).intValue();
        check(frame > 0, "Scene did not update");
        int[] pixels = Mobile.getPlatform().getLcdFrontbuffer().getDataBuffer();
        int min = pixels[0], max = pixels[0];
        for (int i = 1; i < pixels.length; i++) { min = Math.min(min, pixels[i]); max = Math.max(max, pixels[i]); }
        check(min != max, "Display remained a uniform colour");
        key(-7); // pause
        check(((Boolean)field(game, "paused")).booleanValue(), "Pause did not open");
        // Options opened from pause must retain the same paused game instance.
        key(53); waitScreen("com.Setting");
        Object main = field(game, "main");
        key(56); key(56); // vignette
        key(53);
        check(!((Boolean)main.getClass().getMethod("isVignette").invoke(main)).booleanValue(), "Vignette did not toggle");
        key(56); key(53); // crosshair
        check(!((Boolean)main.getClass().getMethod("isCrosshair").invoke(main)).booleanValue(), "Crosshair did not toggle");
        key(-7); waitScreen("com.GameScreen");
        check(Mobile.getDisplay().getCurrent() == game && ((Boolean)field(game, "paused")).booleanValue(), "Options did not return to paused game");
        javax.microedition.rms.RecordStore store = javax.microedition.rms.RecordStore.openRecordStore("POR_PROGRESS", false);
        byte[] saved = store.getRecord(1);
        store.closeRecordStore();
        check(saved.length >= 11 && saved[9] == 0 && saved[10] == 0, "Options were not saved in RMS");
        // Restore defaults so other smoke tests share a predictable configuration.
        key(53); waitScreen("com.Setting");
        key(56); key(56); key(53); key(56); key(53);
        key(-7); waitScreen("com.GameScreen");
        key(48); // developer mode
        check(((Boolean)field(game, "developerMode")).booleanValue(), "Developer mode did not enable");
        Object player = field(game, "player");
        Method hp = player.getClass().getMethod("getHp");
        Method damage = player.getClass().getMethod("damage", player.getClass().getSuperclass(), Integer.TYPE);
        int before = ((Integer)hp.invoke(player)).intValue();
        damage.invoke(player, new Object[] { null, Integer.valueOf(5) });
        check(((Integer)hp.invoke(player)).intValue() == before, "God mode did not protect player");
        key(48); // developer mode off
        damage.invoke(player, new Object[] { null, Integer.valueOf(5) });
        check(((Integer)hp.invoke(player)).intValue() == before - 5, "Damage did not resume");
        key(-6); // resume
        check(!((Boolean)field(game, "paused")).booleanValue(), "Pause did not close");
        key(35); key(49); key(51); // weapon and look controls
        Thread.sleep(700);
        check(((Integer)getFrame.invoke(scene)).intValue() > frame, "Scene did not resume");
        // Teleport to a scripted location; verify the actual screen receives its radio event.
        Object character = player.getClass().getMethod("getCharacter").invoke(player);
        Object position = character.getClass().getMethod("getPosition").invoke(character);
        position.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE)
                .invoke(position, Integer.valueOf(-1800), Integer.valueOf(0), Integer.valueOf(1000));
        long deadline = System.currentTimeMillis() + 3000;
        while (field(game, "storyMessage") == null && System.currentTimeMillis() < deadline) Thread.sleep(50);
        check("RADIO: THEY ARE CLOSE.".equals(field(game, "storyMessage")), "Location script did not fire: " + field(game, "storyMessage"));
        check(field(game, "messageOverlay") != null, "Radio subtitle not laid out");
        check("RADIO: THEY ARE CLOSE.".equals(field(game, "overlayMessage")), "Radio overlay was not displayed");
        Object overlay = field(game, "messageOverlay");
        java.util.Vector lines = (java.util.Vector)field(overlay, "lines");
        Object font = field(overlay, "font");
        int lineHeight = ((Integer)font.getClass().getMethod("getHeight").invoke(font)).intValue() + 3;
        Object renderer = scene.getClass().getMethod("getG3D").invoke(scene);
        int viewHeight = ((Integer)renderer.getClass().getMethod("getHeight").invoke(renderer)).intValue();
        check(lines.size() * lineHeight + 4 < viewHeight / 2, "Subtitle covers viewport centre");
        int[] subtitlePixels = Mobile.getPlatform().getLcdFrontbuffer().getDataBuffer();
        java.awt.image.BufferedImage subtitleImage = new java.awt.image.BufferedImage(240, 320, java.awt.image.BufferedImage.TYPE_INT_RGB);
        subtitleImage.setRGB(0, 0, 240, 320, subtitlePixels, 0, 240);
        javax.imageio.ImageIO.write(subtitleImage, "png", new File(args[1], "radio-overlay.png"));
        // Fire the second trigger while the first dialogue is still on screen.
        position.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE)
                .invoke(position, Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(-14500));
        long untilSecond = System.currentTimeMillis() + 18000;
        boolean sawReply = false, sawNextTrigger = false;
        while (System.currentTimeMillis() < untilSecond && !sawNextTrigger) {
            String message = (String)field(game, "storyMessage");
            if ("SOLDIER: I HEAR THEM.".equals(message)) sawReply = true;
            if ("RADIO: KEEP MOVING.".equals(message)) sawNextTrigger = true;
            Thread.sleep(50);
        }
        check(sawReply && sawNextTrigger, "Queued radio pages were lost or out of order");
        System.out.println("PASS: startup, 3D scene, pause options and RMS, developer mode, input and queued location dialogue");
        System.exit(0);
    }
}
