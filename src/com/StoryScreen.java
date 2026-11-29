package com;

import home.Main;
import javax.microedition.lcdui.Graphics;

/** A short, skippable sequence of text pages before a mission. */
final class StoryScreen extends GUIScreen {
    private final Main main;
    private final Menu menu;
    private final GameHelp previous;
    private final String levelFile;
    private final int levelNumber;
    private final Object hudInfo;
    private final String[] pages;
    private int page;
    private Text text;

    StoryScreen(Main main, Menu menu, GameHelp previous, String levelFile, int levelNumber, Object hudInfo) {
        this.main = main;
        this.menu = menu;
        this.previous = previous;
        this.levelFile = levelFile;
        this.levelNumber = levelNumber;
        this.hudInfo = hudInfo;
        setFont(main.getFont());
        setSoftKeysNames(main.getGameText$6783a6a7().getString("SELECT"), main.getGameText$6783a6a7().getString("BACK"));
        String script = MeshData.getStringFromResource((main.isRussian() ? "/story_ru" : "/story") + levelNumber + ".txt");
        if (script == null || script.length() == 0) script = "FIND THE EXIT.";
        pages = MeshData.cutOnStrings(script, '|');
        showPage();
    }

    private void showPage() {
        int margin = getWidth() / 15;
        int top = getHeight() / 8;
        int bottom = getHeight() / 8;
        text = new Text(pages[page].replace('*', '\n'), margin, top,
                        getWidth() - margin * 2, getHeight() - top - bottom, main.getFont());
        repaint();
    }

    protected void paint(Graphics g) {
        g.setColor(0);
        g.fillRect(0, 0, getWidth(), getHeight());
        getFont().drawString(g, (page + 1) + "/" + pages.length,
                             getWidth() / 2, 3, Graphics.TOP | Graphics.HCENTER);
        text.draw(g);
        drawSoftKeys(g);
    }

    protected void onKey2() { text.move(main.getFont().getHeight()); repaint(); }
    protected void onKey8() { text.move(-main.getFont().getHeight()); repaint(); }
    protected void onLeftSoftKey() { onKey5(); }
    protected void onRightSoftKey() { main.setCurrent(previous); }

    protected void onKey5() {
        if (++page < pages.length) { showPage(); return; }
        try {
            menu.destroy();
            previous.destroy();
            destroy();
            System.gc();
            GameScreen game = new GameScreen(main, levelFile, levelNumber, hudInfo);
            game.start();
            main.setCurrent(game);
            game.repaint();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
