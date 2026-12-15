package com.laplace.roguelike.gui;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public final class DungeonBackground {
    private DungeonBackground() {}

    public static void paint(Graphics2D graphics, int width, int height) {
        if (width <= 0 || height <= 0) return;
        Graphics2D g = (Graphics2D) graphics.create();
        PixelArt.applyHints(g);
        BufferedImage background = AssetManager.getImage("dungeon");
        if (background != null) g.drawImage(background, 0, 0, width, height, null);
        g.dispose();
    }
}
