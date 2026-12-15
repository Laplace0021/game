package com.laplace.roguelike.gui;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class AssetManager {
    private static final Map<String, BufferedImage> cache = new HashMap<>();
    private static final String SPRITE_DIR = "Roguelike/src/main/resources/sprites/";

    public static BufferedImage getImage(String name) {
        if (cache.containsKey(name)) {
            return cache.get(name);
        }

        BufferedImage img = null;
        try {
            File file = new File(SPRITE_DIR + name + ".png");
            if (file.exists()) {
                img = ImageIO.read(file);
            }
        } catch (IOException e) {
            // Fallback if file read fails
        }

        // Fallback to Procedural SpriteRenderer if no PNG is found
        if (img == null) {
            switch (name) {
                case "player" -> img = SpriteRenderer.createPlayerSprite();
                case "monster", "goblin" -> img = SpriteRenderer.createMonsterSprite();
                case "chest" -> img = SpriteRenderer.createChestSprite();
                case "potion" -> img = SpriteRenderer.createPotionSprite();
                default -> img = SpriteRenderer.createMonsterSprite();
            }
        }

        cache.put(name, img);
        return img;
    }
}
