package com.laplace.roguelike.gui;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AssetManager {
    private static final String SPRITE_RESOURCE_PATH = "/sprites/";
    private static final Path DEVELOPMENT_SPRITE_PATH = Path.of("Roguelike", "src", "main", "resources", "sprites");
    private static final Map<String, BufferedImage> CACHE = new ConcurrentHashMap<>();

    private AssetManager() {}

    public static BufferedImage getImage(String name) {
        String key = normalize(name);
        return CACHE.computeIfAbsent(key, AssetManager::loadImage);
    }

    private static String normalize(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Sprite name must not be blank");
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "enemy" -> "monster";
            default -> name.toLowerCase(Locale.ROOT);
        };
    }

    private static BufferedImage loadImage(String name) {
        try (InputStream stream = AssetManager.class.getResourceAsStream(SPRITE_RESOURCE_PATH + name + ".png")) {
            if (stream != null) {
                BufferedImage image = ImageIO.read(stream);
                if (image != null) return image;
            }
        } catch (IOException ignored) {
            // Use a generated fallback when an optional sprite cannot be read.
        }

        Path developmentPath = DEVELOPMENT_SPRITE_PATH.resolve(name + ".png");
        if (Files.isRegularFile(developmentPath)) {
            try {
                BufferedImage image = ImageIO.read(developmentPath.toFile());
                if (image != null) return image;
            } catch (IOException ignored) {
                // Use a generated fallback when an optional sprite cannot be read.
            }
        }

        return switch (name) {
            case "player" -> SpriteRenderer.createPlayerSprite();
            case "monster", "boss", "slime", "skeleton", "spider", "goblin", "zombie", "mimic" -> SpriteRenderer.createMonsterSprite();
            case "chest" -> SpriteRenderer.createChestSprite();
            case "potion" -> SpriteRenderer.createPotionSprite();
            case "dungeon" -> null;
            default -> SpriteRenderer.createMonsterSprite();
        };
    }
}
