import java.io.File;
import org.recompile.mobile.Mobile;
import org.recompile.mobile.MobilePlatform;

/** Load chapter 2 directly and probe its real 3D collision and darkness. */
public final class MetroSmoke {
 public static void main(String[] args) {
  try { run(args); } catch(Throwable e) {e.printStackTrace();System.exit(1);}
 }
 static void run(String[] args) throws Exception {
  Mobile.setPlatform(new MobilePlatform(240,320),new Runnable(){public void run(){}}); Mobile.maskIndex=0;
  Mobile.getPlatform().dataPath=args[1];
  RoomSmoke.check(Mobile.getPlatform().load(new File(args[0]).toURI().toString()),"Load failed");
  Mobile.getPlatform().runJar(); RoomSmoke.screen("com.SplashScreen");Thread.sleep(4000);
  RoomSmoke.key(56,120);RoomSmoke.key(53,120);RoomSmoke.key(56,120);RoomSmoke.key(53,120);
  RoomSmoke.screen("com.Menu");RoomSmoke.key(53,120);RoomSmoke.screen("com.LevelSelection");
  RoomSmoke.key(53,120);RoomSmoke.screen("com.GameHelp");RoomSmoke.key(53,120);
  RoomSmoke.screen("com.StoryScreen");RoomSmoke.key(53,120);RoomSmoke.key(53,120);RoomSmoke.key(53,120);
  RoomSmoke.screen("com.GameScreen");Object old=Mobile.getDisplay().getCurrent();
  Object app=RoomSmoke.field(old,"main");
  Class<?> gameClass=old.getClass();
  Object game=gameClass.getConstructor(app.getClass(),String.class,Integer.TYPE,Object.class).newInstance(app,"/level2.txt",2,null);
  Mobile.getDisplay().setCurrent((javax.microedition.lcdui.Displayable)game);
  Thread.sleep(1500);
  Object scene=RoomSmoke.field(game,"scene"), player=RoomSmoke.field(game,"player");
  RoomSmoke.check(((Object[])RoomSmoke.field(scene,"bots")).length==4,"Metro enemy count");
  ChapterSmoke.saveFrame(args[1],"metro-station.png");
  Object house=scene.getClass().getMethod("getHouse").invoke(scene);
  java.lang.reflect.Method floor=house.getClass().getMethod("getFloorY",Integer.TYPE,Integer.TYPE,Integer.TYPE,Integer.TYPE);
  for(int z:new int[]{17500,0,-21000,-30000})
   RoomSmoke.check(((Integer)floor.invoke(house,0,0,1500,z)).intValue()==0,"Missing floor at "+z);
  RoomSmoke.key(-7,120); RoomSmoke.key(48,120); RoomSmoke.key(-6,120);
  RoomSmoke.teleport(player,0,0,-19000); RoomSmoke.key(50,2500);
  int z=((Integer)player.getClass().getMethod("getPosZ").invoke(player)).intValue();
  RoomSmoke.check(z < -21000,"Breach blocked: "+z);
  ChapterSmoke.saveFrame(args[1],"metro-breach.png");
  RoomSmoke.teleport(player,0,0,-28000); RoomSmoke.key(-7,120); RoomSmoke.key(48,120); RoomSmoke.key(-6,120);Thread.sleep(500);
  ChapterSmoke.saveFrame(args[1],"metro-door.png");
  System.out.println("PASS: metro loads, renders, has four enemies, floors and a traversable breach (teleported setup)");System.exit(0);
 }
}
