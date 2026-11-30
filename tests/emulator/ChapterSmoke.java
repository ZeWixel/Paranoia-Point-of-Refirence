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
        RoomSmoke.check(bots.length == 2 && bots[0].getClass().getName().equals("com.Zombie") && bots[1].getClass().getName().equals("com.Crawler"), "Expected exactly one of each enemy");
        RoomSmoke.key(-7, 120);
        for (int i = 0; i < bots.length; i++) {
            Object anim = RoomSmoke.field(bots[i], "anim");
            java.lang.reflect.Method setFrame = anim.getClass().getMethod("setFrame", Integer.TYPE);
            java.lang.reflect.Method getMesh = anim.getClass().getMethod("getMesh");
            setFrame.invoke(anim, 0); Object first = getMesh.invoke(anim);
            setFrame.invoke(anim, 1024); Object second = getMesh.invoke(anim);
            setFrame.invoke(anim, 8192); Object looped = getMesh.invoke(anim);
            RoomSmoke.check(first != second && first == looped, "Enemy animation did not advance and loop");
        }
        if (args.length >= 3 && "developer".equals(args[2])) RoomSmoke.key(48, 120);
        scene.getClass().getMethod("reset").invoke(scene);
        Object house = scene.getClass().getMethod("getHouse").invoke(scene);
        java.lang.reflect.Method floor = house.getClass().getMethod("getFloorY", Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
        RoomSmoke.check(((Integer)floor.invoke(house, 0, 6500, 1500, -16500)).intValue() == 0, "Side room has no floor");
        Object ray = RoomSmoke.field(house, "ray").getClass().newInstance();
        Object rayStart = ray.getClass().getMethod("getStart").invoke(ray);
        Object rayDir = ray.getClass().getMethod("getDir").invoke(ray);
        rayStart.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(rayStart, 3000, 1500, -16500);
        rayDir.getClass().getMethod("set", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(rayDir, 6500, 0, 0);
        house.getClass().getMethod("rayCast", Integer.TYPE, ray.getClass()).invoke(house, 0, ray);
        Object hit = ray.getClass().getMethod("getCollisionPoint").invoke(ray);
        RoomSmoke.check(((Boolean)ray.getClass().getMethod("isCollision").invoke(ray)).booleanValue() && hit.getClass().getField("x").getInt(hit) >= 8900, "Side room doorway blocked: hit=" + ray.getClass().getMethod("isCollision").invoke(ray) + " x=" + hit.getClass().getField("x").getInt(hit));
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
        RoomSmoke.check(kills == 2, "Both distinct enemies must be defeated: " + kills);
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
