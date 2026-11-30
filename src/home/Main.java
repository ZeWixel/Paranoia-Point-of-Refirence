package home;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDlet;
import javax.microedition.rms.RecordStore;
import javax.microedition.rms.RecordStoreException;

import com.Font;
import com.IniFile;
import com.Asset;
import com.SplashScreen;

public final class Main extends MIDlet {

   private boolean run = false;
   private int lastLevel; // номер поледнего уровня
   private Font font;
   private IniFile gameText;
   private boolean russian;
   private boolean sound = false; // true, ести звук включен
   private int displaySize = 100;
   private boolean vignette = true;
   private boolean crosshair = true;
   private int availableLevel = 1; // номер доступного уровня

   private static boolean isExist(String file) {
      try {
         InputStream var2;
         if((var2 = file.getClass().getResourceAsStream(file)) == null) {
            return false;
         } else {
            var2.close();
            return true;
         }
      } catch (Exception var1) {
         return false;
      }
   }

   protected final void startApp() {
      if(!this.run) {
         this.run = true;

         int var1;
         for(var1 = 0; var1 < 50 && isExist("/level" + (var1 + 1) + ".txt"); ++var1) {
            ;
         }

         this.lastLevel = var1;
         this.setLanguage("/english.txt");
         Main var4 = this;
         this.sound = false;
         this.displaySize = 100;
         this.availableLevel = 1;

         try {
            if(Asset.getNumRecords("POR_PROGRESS") != 0) {
               byte[] var2 = Asset.getRecord("POR_PROGRESS", 1);
               ByteArrayInputStream var5 = new ByteArrayInputStream(var2);
               DataInputStream var6 = new DataInputStream(var5);
               var4.sound = var6.readBoolean();
               var4.displaySize = var6.readInt();
               var4.availableLevel = var6.readInt();
               var4.availableLevel = Math.max(1, Math.min(var4.availableLevel, lastLevel));
               // Older records contain only the original nine bytes.
               if (var6.available() >= 1) var4.vignette = var6.readBoolean();
               if (var6.available() >= 1) var4.crosshair = var6.readBoolean();
            }
         } catch (Exception var3) {
            var3.printStackTrace();
         }

         this.setCurrent(new SplashScreen(this));
      }

   }

   protected final void pauseApp() {}

   protected final void destroyApp(boolean var1) {}

   public final void setCurrent(Canvas canvas) {
      Display.getDisplay(this).setCurrent(canvas);
   }

   public final void setLanguage(String file) {
      this.russian = "/russian.txt".equals(file);
      this.gameText = IniFile.createFromResource(file);
      this.font = new Font(this.gameText.getString("FONT"));
   }

   public final boolean isRussian() { return this.russian; }

   public final Font getFont() {
      return this.font;
   }

   public final IniFile getGameText$6783a6a7() {
      return this.gameText;
   }

   public final void setSound(boolean flag) {
      this.sound = flag;
   }

   public final boolean isSound() {
      return this.sound;
   }

   public final void setDisplaySize(int size) {
      if(size < 50) {
         size = 50;
      }

      if(size > 100) {
         size = 100;
      }

      this.displaySize = size;
   }

   public final int getDisplaySize() {
      return this.displaySize;
   }

   public final boolean isVignette() { return vignette; }
   public final void setVignette(boolean value) { vignette = value; }
   public final boolean isCrosshair() { return crosshair; }
   public final void setCrosshair(boolean value) { crosshair = value; }

   public final int getAvailableLevelCount() {
      return Math.min(this.availableLevel, this.lastLevel);
   }

   public final void addAvailableLevel(int level) {
      if(level + 1 > this.availableLevel && level + 1 <= this.lastLevel) {
         this.availableLevel = level + 1;
         this.saveSettingToStore();
      }

   }

   public final boolean isLastLevel(int level) {
      return level >= this.lastLevel;
   }

   public final void saveSettingToStore() {
      RecordStore store = null;
      try {
         ByteArrayOutputStream bytes = new ByteArrayOutputStream();
         DataOutputStream data = new DataOutputStream(bytes);
         data.writeBoolean(this.sound);
         data.writeInt(this.displaySize);
         data.writeInt(this.availableLevel);
         data.writeBoolean(this.vignette);
         data.writeBoolean(this.crosshair);
         data.close();
         byte[] record = bytes.toByteArray();
         store = RecordStore.openRecordStore("POR_PROGRESS", true);
         if (store.getNumRecords() == 0) store.addRecord(record, 0, record.length);
         else store.setRecord(1, record, 0, record.length);
      } catch (Exception ex) {
         ex.printStackTrace();
      } finally {
         if (store != null) {
            try { store.closeRecordStore(); } catch (RecordStoreException ex) { ex.printStackTrace(); }
         }
      }
   }
}
