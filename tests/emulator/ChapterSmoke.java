import java.io.File;
import org.recompile.mobile.Mobile;
import org.recompile.mobile.MobilePlatform;

/** Walk the authored first chapter with real input; developer mode avoids combat RNG. */
public final class ChapterSmoke {
    public static void main(String[] args) {
        try { run(args); } catch (Throwable error) { error.printStackTrace(); System.exit(1); }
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
        RoomSmoke.key(-7, 120); RoomSmoke.key(48, 120); RoomSmoke.key(-6, 120);
        RoomSmoke.key(53, 6000);
        int frags = ((Integer)player.getClass().getMethod("getFrags").invoke(player)).intValue();
        RoomSmoke.check(frags >= 1, "Initial infected not defeated: " + frags);
        RoomSmoke.key(50, 6500); // walk to door, without teleporting
        int z = ((Integer)player.getClass().getMethod("getPosZ").invoke(player)).intValue();
        RoomSmoke.check(z >= -7200 && z < -5000, "Did not reach closed door: " + z);
        RoomSmoke.key(42, 120); Thread.sleep(2200);
        RoomSmoke.key(50, 9000); // cross the door, passage and second room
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
        System.out.println("PASS: first chapter combat, door, both rooms, exit, level unlock and checkpoint");
        System.exit(0);
    }
}
