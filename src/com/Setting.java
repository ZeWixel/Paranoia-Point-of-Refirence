package com;

import home.Main;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Canvas;

public final class Setting extends Selectable {

   private Main main;
   private Menu menu;
   private Canvas returnScreen;


   public Setting(Main main, Menu menu) {
      this(main, menu, menu);
   }

   public Setting(Main main, Menu menu, Canvas returnScreen) {
      this.main = main;
      this.menu = menu;
      this.returnScreen = returnScreen;
      IniFile var4 = main.getGameText$6783a6a7();
      String[] var3 = new String[4];
      this.set(main.getFont(), var3, (String)null, var4.getString("BACK"));
      this.setItems();
   }

   private void setItems() {
      IniFile var1 = this.main.getGameText$6783a6a7();
      String[] var2;
      (var2 = this.getItems())[0] = this.main.isSound()?var1.getString("SOUND_ON"):var1.getString("SOUND_OFF");
      var2[1] = var1.getString("DISPLAY_SIZE") + " " + this.main.getDisplaySize();
      var2[2] = var1.getString("VIGNETTE") + " " + var1.getString(this.main.isVignette() ? "OPTION_ON" : "OPTION_OFF");
      var2[3] = var1.getString("CROSSHAIR") + " " + var1.getString(this.main.isCrosshair() ? "OPTION_ON" : "OPTION_OFF");
   }

   protected final void paint(Graphics g) {
      this.menu.drawBackground(g);
      super.paint(g);
   }

   protected final void onRightSoftKey() {
      this.main.saveSettingToStore();
      this.main.setCurrent(this.returnScreen);
   }

   protected final void onLeftSoftKey() {
      this.onKey6();
   }

   protected final void onKey5() { this.onKey6(); }

   protected final void onKey4() {
      int var1;
      if((var1 = this.itemIndex()) == 0) {
         this.main.setSound(!this.main.isSound());
      }

      if(var1 == 1) {
         this.main.setDisplaySize(this.main.getDisplaySize() - 5);
      }

      if(var1 == 2) this.main.setVignette(!this.main.isVignette());
      if(var1 == 3) this.main.setCrosshair(!this.main.isCrosshair());
      this.setItems();
      this.repaint();
   }

   protected final void onKey6() {
      int var1;
      if((var1 = this.itemIndex()) == 0) {
         this.main.setSound(!this.main.isSound());
      }

      if(var1 == 1) {
         this.main.setDisplaySize(this.main.getDisplaySize() + 5);
      }

      if(var1 == 2) this.main.setVignette(!this.main.isVignette());
      if(var1 == 3) this.main.setCrosshair(!this.main.isCrosshair());
      this.setItems();
      this.repaint();
   }
}
