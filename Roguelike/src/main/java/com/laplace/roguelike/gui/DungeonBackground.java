package com.laplace.roguelike.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public final class DungeonBackground {
    private static final int TILE_SIZE = 32;
    private static final Color FLOOR_LIGHT = new Color(50, 50, 60);
    private static final Color FLOOR_DARK = new Color(42, 42, 52);
    private static final Color TILE_EDGE = new Color(30, 30, 38);
    private static final Color WALL = new Color(70, 70, 85);

    private DungeonBackground() {}

    public static void paint(Graphics2D graphics, int width, int height) {
        Graphics2D g = (Graphics2D) graphics.create();
        PixelArt.applyHints(g);
        for (int x = 0; x < width; x += TILE_SIZE) {
            for (int y = 0; y < height; y += TILE_SIZE) {
                g.setColor(((x / TILE_SIZE + y / TILE_SIZE) & 1) == 0 ? FLOOR_LIGHT : FLOOR_DARK);
                g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
                g.setColor(TILE_EDGE);
                g.drawRect(x, y, TILE_SIZE, TILE_SIZE);
            }
        }
        g.setColor(WALL);
        g.setStroke(new BasicStroke(6));
        g.drawRect(10, 10, Math.max(0, width - 20), Math.max(0, height - 20));
        g.dispose();
    }
}
