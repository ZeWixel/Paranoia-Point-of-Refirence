import java.io.File;
import org.recompile.mobile.Mobile;
import org.recompile.mobile.MobilePlatform;

/** Smoke test the isolated crawler encounter without modifying campaign maps. */
public final class CrawlerSmoke {
    public static void main(String[] args) {
        try { run(args); } catch (Throwable error) { error.printStackTrace(); System.exit(1); }
    }
    static void run(String[] args) throws Exception {
        Mobile.setPlatform(new MobilePlatform(240, 320), new Runnable(){ public void run() {} });
        Mobile.getPlatform().dataPath = args[1];
        RoomSmoke.check(Mobile.getPlatform().load(new File(args[0]).toURI().toString()), "Load failed");
        Mobile.getPlatform().runJar(); RoomSmoke.screen("com.SplashScreen"); Thread.sleep(4000);
        RoomSmoke.key(53, 120); RoomSmoke.key(56, 120); RoomSmoke.key(53, 120);
        RoomSmoke.screen("com.Menu"); RoomSmoke.key(50, 120); RoomSmoke.key(53, 120);
        RoomSmoke.screen("com.DebugMenu"); RoomSmoke.key(54, 120); RoomSmoke.screen("com.GameScreen");
        Object game = Mobile.getDisplay().getCurrent();
        Object scene = RoomSmoke.field(game, "scene");
        Object bot = ((Object[])RoomSmoke.field(scene, "bots"))[0];
        RoomSmoke.check(bot.getClass().getName().equals("com.Crawler"), "Wrong encounter");
        Object character = bot.getClass().getMethod("getCharacter").invoke(bot);
        int height = ((Integer)character.getClass().getMethod("getHeight").invoke(character)).intValue();
        int radius = ((Integer)character.getClass().getMethod("getRadius").invoke(character)).intValue();
        RoomSmoke.check(height == 450 && radius == 400, "Crawler hit sphere not low");
        Object player = RoomSmoke.field(game, "player");
        RoomSmoke.key(-7, 120); RoomSmoke.key(48, 120); RoomSmoke.key(-6, 120);
        int z1 = ((Integer)bot.getClass().getMethod("getPosZ").invoke(bot)).intValue();
        Thread.sleep(1200);
        int z2 = ((Integer)bot.getClass().getMethod("getPosZ").invoke(bot)).intValue();
        System.out.println("crawler z=" + z1 + " -> " + z2 + " state=" + RoomSmoke.field(bot,"state") + " frame=" + bot.getClass().getMethod("getFrame").invoke(bot) + " part=" + bot.getClass().getMethod("getPart").invoke(bot));
        RoomSmoke.check(z2 > z1, "Crawler did not approach player: " + z1 + " -> " + z2);
        // Exercise the actual keypad directions before freezing the scene.
        Object playerCharacter = player.getClass().getMethod("getCharacter").invoke(player);
        Object rotation = playerCharacter.getClass().getMethod("getRotation").invoke(playerCharacter);
        java.lang.reflect.Field pitch = rotation.getClass().getField("x");
        int initialPitch = pitch.getInt(rotation);
        RoomSmoke.key(49, 250);
        RoomSmoke.check(pitch.getInt(rotation) < initialPitch, "1 must look down");
        int downwardPitch = pitch.getInt(rotation);
        RoomSmoke.key(51, 250);
        RoomSmoke.check(pitch.getInt(rotation) > downwardPitch, "3 must look up");
        RoomSmoke.key(-7, 120); // Pause the update loop for deterministic aim.
        RoomSmoke.teleport(player, 0, 0, 3000);
        RoomSmoke.teleport(bot, 0, 0, 0);
        rotation.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(rotation, 0, 0, 0);
        Object arsenal = player.getClass().getMethod("getArsenal").invoke(player);
        Object weapon = arsenal.getClass().getMethod("currentWeapon").invoke(arsenal);
        Object house = scene.getClass().getMethod("getHouse").invoke(scene);
        java.lang.reflect.Method update = weapon.getClass().getMethod("update", house.getClass(), player.getClass().getSuperclass());
        java.lang.reflect.Method fire = weapon.getClass().getMethod("fire");
        int hp = ((Integer)bot.getClass().getMethod("getHp").invoke(bot)).intValue();
        fire.invoke(weapon); update.invoke(weapon, house, player);
        RoomSmoke.check(((Integer)bot.getClass().getMethod("getHp").invoke(bot)).intValue() == hp,
                        "Horizontal shot should miss low target");
        for (int i = 0; i < 60; i++) update.invoke(weapon, house, player);
        // 19 degrees down: eye at 1503, target centre at 450, 3000 away.
        pitch.setInt(rotation, -19 * 16384 / 360);
        fire.invoke(weapon); update.invoke(weapon, house, player);
        int afterShot = ((Integer)bot.getClass().getMethod("getHp").invoke(bot)).intValue();
        RoomSmoke.check(afterShot < hp, "Aimed shot did not hit crawler: " + hp + " -> " + afterShot);
        bot.getClass().getMethod("damage", player.getClass().getSuperclass(), Integer.TYPE).invoke(bot, player, afterShot + 1);
        RoomSmoke.check(((Boolean)bot.getClass().getMethod("isDead").invoke(bot)).booleanValue(), "Crawler survived lethal damage");
        System.out.println("PASS: crawler pursues, keypad aims correctly, horizontal shot misses and aimed shot hits");
        System.exit(0);
    }
}
