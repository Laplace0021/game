package com.laplace.roguelike.gui;

import com.laplace.roguelike.room.*;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public final class DungeonBackground {
    private DungeonBackground() {}

    public static void paint(Graphics2D graphics, int width, int height) {
        paint(graphics, width, height, null);
    }

    public static void paint(Graphics2D graphics, int width, int height, Room room) {
        if (width <= 0 || height <= 0) return;
        Graphics2D g = (Graphics2D) graphics.create();
        PixelArt.applyHints(g);
        BufferedImage background = AssetManager.getImage(switch (room) {
            case CampfireRoom camp -> "scene-camp";
            case TrainingRoom training -> "scene-training";
            case ShopRoom shop -> "scene-shop";
            case BossRoom boss -> "scene-boss";
            case TreasureRoom treasure -> "scene-treasure";
            case null, default -> "vault";
        });
        if (background != null) g.drawImage(background, 0, 0, width, height, null);
        g.dispose();
    }
}
