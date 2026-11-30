import java.io.File;
import org.recompile.mobile.Mobile;
import org.recompile.mobile.MobilePlatform;

/** Check physical entry and exit of the side room from a teleported setup point. */
public final class SideRoomSmoke {
    public static void main(String[] args) {
        try { run(args); } catch (Throwable error) { error.printStackTrace(); System.exit(1); }
    }
    static void run(String[] args) throws Exception {
        Mobile.setPlatform(new MobilePlatform(240,320), new Runnable(){ public void run() {} });
        Mobile.getPlatform().dataPath=args[1];
        RoomSmoke.check(Mobile.getPlatform().load(new File(args[0]).toURI().toString()), "Load failed");
        Mobile.getPlatform().runJar(); RoomSmoke.screen("com.SplashScreen"); Thread.sleep(4000);
        RoomSmoke.key(56,120); RoomSmoke.key(53,120); RoomSmoke.key(56,120); RoomSmoke.key(53,120);
        RoomSmoke.screen("com.Menu"); RoomSmoke.key(53,120); RoomSmoke.screen("com.LevelSelection");
        RoomSmoke.key(53,120); RoomSmoke.screen("com.GameHelp"); RoomSmoke.key(53,120);
        RoomSmoke.screen("com.StoryScreen"); RoomSmoke.key(53,120); RoomSmoke.key(53,120); RoomSmoke.key(53,120);
        RoomSmoke.screen("com.GameScreen");
        Object game=Mobile.getDisplay().getCurrent(); Object player=RoomSmoke.field(game,"player");
        RoomSmoke.key(-7,120); RoomSmoke.key(48,120); RoomSmoke.key(-6,120);
        RoomSmoke.teleport(player,3000,0,-17000);
        player.getClass().getMethod("setHp", Integer.TYPE).invoke(player, 50);
        RoomSmoke.key(57,2200); // strafe right through the doorway
        int x=((Integer)player.getClass().getMethod("getPosX").invoke(player)).intValue();
        RoomSmoke.check(x>5000, "Cannot enter side room: " + x);
        RoomSmoke.check(RoomSmoke.reachesFloor(player), "Side room floor did not support player");
        RoomSmoke.check(((Integer)player.getClass().getMethod("getHp").invoke(player)).intValue()>50, "Side room health pickup not collected");
        RoomSmoke.key(55,2200);
        x=((Integer)player.getClass().getMethod("getPosX").invoke(player)).intValue();
        RoomSmoke.check(x<4000, "Cannot exit side room: " + x);
        System.out.println("PASS: side room door, floor, health pickup and return (teleported setup)");
        System.exit(0);
    }
}
