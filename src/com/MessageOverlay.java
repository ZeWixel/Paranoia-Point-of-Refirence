package com;

import java.util.Vector;
import javax.microedition.lcdui.Graphics;

/** Wrapped message with a small opaque background at the bottom of the 3D view. */
final class MessageOverlay {
    private final Vector lines;
    private final Font font;
    private final int width;
    private final int panelWidth;

    MessageOverlay(String message, int viewportWidth, final Font font) {
        this.font = font;
        width = Math.max(1, viewportWidth);
        int textWidth = Math.max(1, width - 10);
        lines = TextLayout.wrap(message.replace('*', '\n'), textWidth, new TextLayout.Metrics() {
            public int width(char c) { return font.charWidth(c); }
        });
        int widest = 0;
        for (int i = 0; i < lines.size(); i++)
            widest = Math.max(widest, font.stringWidth((String)lines.elementAt(i)));
        panelWidth = Math.min(width, widest + 10);
    }

    void draw(Graphics g, int viewY, int viewHeight) {
        int step = font.getHeight() + 3;
        int panelHeight = MessageLayout.panelHeight(lines.size(), step, viewHeight);
        if (panelHeight == 0) return;
        int top = MessageLayout.panelTop(viewY, viewHeight, panelHeight);
        int oldX = g.getClipX(), oldY = g.getClipY(), oldW = g.getClipWidth(), oldH = g.getClipHeight();
        g.clipRect(0, viewY, width, viewHeight);
        g.setColor(0);
        g.fillRect((width - panelWidth) / 2, top, panelWidth, panelHeight);
        int y = top + 2;
        for (int i = 0; i < lines.size() && y + step <= viewY + viewHeight; i++, y += step)
            font.drawString(g, (String)lines.elementAt(i), width / 2, y, Graphics.TOP | Graphics.HCENTER);
        g.setClip(oldX, oldY, oldW, oldH);
    }
}
