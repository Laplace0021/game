package com.laplace.roguelike.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class SpriteRenderer {
    private static final int PIXEL_SIZE = 4;

    public static BufferedImage createPlayerSprite() {
        int w = 12 * PIXEL_SIZE;
        int h = 14 * PIXEL_SIZE;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();

        Color helmet = new Color(140, 160, 200);
        Color visor = new Color(50, 60, 80);
        Color armor = new Color(50, 100, 200);
        Color belt = new Color(120, 80, 40);
        Color skin = new Color(240, 200, 160);
        Color sword = new Color(220, 220, 240);

        int[][] matrix = {
            {0,0,1,1,1,1,1,1,0,0,0,0},
            {0,1,1,1,1,1,1,1,1,0,0,0},
            {0,1,2,2,1,1,2,2,1,0,0,0},
            {0,1,3,3,3,3,3,3,1,0,0,0},
            {0,0,1,1,1,1,1,1,0,0,0,0},
            {0,0,4,4,4,4,4,4,0,0,0,0},
            {0,4,4,4,4,4,4,4,4,0,0,5},
            {0,4,4,4,4,4,4,4,4,0,0,5},
            {0,0,4,4,4,4,4,4,0,0,0,5},
            {0,0,6,6,6,6,6,6,0,0,0,5},
            {0,0,6,0,0,0,0,6,0,0,0,5},
            {0,0,7,0,0,0,0,7,0,0,0,0},
            {0,7,7,0,0,0,0,7,7,0,0,0}
        };
        Color[] palette = {null, helmet, visor, skin, armor, sword, belt, new Color(40,40,40)};

        for (int row = 0; row < matrix.length; row++) {
            for (int col = 0; col < matrix[row].length; col++) {
                int cIndex = matrix[row][col];
                if (cIndex > 0 && cIndex < palette.length) {
                    g2.setColor(palette[cIndex]);
                    g2.fillRect(col * PIXEL_SIZE, row * PIXEL_SIZE, PIXEL_SIZE, PIXEL_SIZE);
                }
            }
        }
        g2.dispose();
        return img;
    }

    public static BufferedImage createMonsterSprite() {
        int w = 12 * PIXEL_SIZE;
        int h = 14 * PIXEL_SIZE;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();

        Color skin = new Color(60, 140, 60);
        Color eyes = new Color(250, 50, 50);
        Color rag = new Color(100, 80, 60);
        Color club = new Color(110, 70, 30);

        int[][] matrix = {
            {0,0,1,1,1,1,1,1,0,0,0,0},
            {0,1,1,1,1,1,1,1,1,0,0,4},
            {0,1,2,1,1,1,1,2,1,0,0,4},
            {0,1,1,1,1,1,1,1,1,0,4,4},
            {0,0,1,1,1,1,1,1,0,0,0,4},
            {0,3,3,3,3,3,3,3,3,0,0,0},
            {3,3,3,3,3,3,3,3,3,3,0,0},
            {3,3,3,3,3,3,3,3,3,3,0,0},
            {0,3,3,3,3,3,3,3,3,0,0,0},
            {0,0,3,3,3,3,3,3,0,0,0,0},
            {0,0,3,0,0,0,0,3,0,0,0,0},
            {0,0,5,0,0,0,0,5,0,0,0,0},
            {0,5,5,0,0,0,0,5,5,0,0,0}
        };
        Color[] palette = {null, skin, eyes, rag, club, new Color(40,40,40)};

        for (int row = 0; row < matrix.length; row++) {
            for (int col = 0; col < matrix[row].length; col++) {
                int cIndex = matrix[row][col];
                if (cIndex > 0 && cIndex < palette.length) {
                    g2.setColor(palette[cIndex]);
                    g2.fillRect(col * PIXEL_SIZE, row * PIXEL_SIZE, PIXEL_SIZE, PIXEL_SIZE);
                }
            }
        }
        g2.dispose();
        return img;
    }

    public static BufferedImage createChestSprite() {
        int w = 10 * PIXEL_SIZE;
        int h = 8 * PIXEL_SIZE;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();

        Color wood = new Color(139, 69, 19);
        Color gold = new Color(255, 215, 0);
        Color darkWood = new Color(90, 40, 10);

        int[][] matrix = {
            {0,1,1,1,1,1,1,1,1,0},
            {1,2,2,2,2,2,2,2,2,1},
            {1,2,3,2,2,2,2,3,2,1},
            {1,1,1,1,1,1,1,1,1,1},
            {1,4,4,4,4,4,4,4,4,1},
            {1,4,4,4,4,4,4,4,4,1},
            {1,4,4,4,4,4,4,4,4,1},
            {0,1,1,1,1,1,1,1,1,0}
        };
        Color[] palette = {null, darkWood, wood, gold, new Color(110, 50, 10)};

        for (int row = 0; row < matrix.length; row++) {
            for (int col = 0; col < matrix[row].length; col++) {
                int cIndex = matrix[row][col];
                if (cIndex > 0 && cIndex < palette.length) {
                    g2.setColor(palette[cIndex]);
                    g2.fillRect(col * PIXEL_SIZE, row * PIXEL_SIZE, PIXEL_SIZE, PIXEL_SIZE);
                }
            }
        }
        g2.dispose();
        return img;
    }

    public static BufferedImage createPotionSprite() {
        int w = 6 * PIXEL_SIZE;
        int h = 8 * PIXEL_SIZE;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();

        Color cork = new Color(180, 140, 100);
        Color glass = new Color(200, 220, 240);
        Color liquid = new Color(230, 40, 40);

        int[][] matrix = {
            {0,0,1,1,0,0},
            {0,0,2,2,0,0},
            {0,2,3,3,2,0},
            {2,3,3,3,3,2},
            {2,3,3,3,3,2},
            {2,3,3,3,3,2},
            {2,2,2,2,2,2},
            {0,2,2,2,2,0}
        };
        Color[] palette = {null, cork, glass, liquid};

        for (int row = 0; row < matrix.length; row++) {
            for (int col = 0; col < matrix[row].length; col++) {
                int cIndex = matrix[row][col];
                if (cIndex > 0 && cIndex < palette.length) {
                    g2.setColor(palette[cIndex]);
                    g2.fillRect(col * PIXEL_SIZE, row * PIXEL_SIZE, PIXEL_SIZE, PIXEL_SIZE);
                }
            }
        }
        g2.dispose();
        return img;
    }
}
