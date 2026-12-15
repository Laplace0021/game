package com.laplace.roguelike;

import com.laplace.roguelike.entity.Enemy;
import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.gui.*;
import com.laplace.roguelike.room.EnemyRoom;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RenderingTest {
    @Test
    void allSpritesContainVisiblePixels() {
        assertAll(
                () -> assertVisible(SpriteRenderer.createPlayerSprite(), "player"),
                () -> assertVisible(SpriteRenderer.createMonsterSprite(), "monster"),
                () -> assertVisible(SpriteRenderer.createChestSprite(), "chest"),
                () -> assertVisible(SpriteRenderer.createPotionSprite(), "potion"));
    }

    @Test
    void packagedSpritesDecodeWithoutFallbacks() throws IOException {
        try (var files = Files.list(Path.of("src/main/resources/sprites"))) {
            var sprites = files.filter(path -> path.toString().endsWith(".png")).toList();
            assertFalse(sprites.isEmpty());
            for (var sprite : sprites) {
                String resource = "/sprites/" + sprite.getFileName();
                try (var input = getClass().getResourceAsStream(resource)) {
                    assertNotNull(input, resource);
                    assertVisible(ImageIO.read(input), resource);
                }
            }
        }
    }

    @Test
    void panelsPaintWithoutADisplay() throws Exception {
        assertTrue(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            var player = new Player("Test");
            var enemy = new Enemy("Goblin", 1, 100, 10, 5);
            var room = new EnemyRoom();
            assertAll(
                    () -> paint(new MenuPanel(null)),
                    () -> paint(new GamePanel(null)),
                    () -> paint(new RoomSelectionPanel(null, player, 1, 1, 0)),
                    () -> paint(new RoomActionPanel(null, player, room, 1, 1, 0)),
                    () -> paint(new BattlePanel(null, player, enemy, room, 1, 1, 0)));
        });
    }

    private static void paint(JPanel panel) {
        var image = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        try {
            panel.setSize(image.getWidth(), image.getHeight());
            layout(panel);
            panel.paint(graphics);
            assertVisible(image, panel.getClass().getSimpleName());
        } finally {
            graphics.dispose();
            panel.removeNotify();
        }
    }

    private static void layout(Container parent) {
        parent.doLayout();
        for (var child : parent.getComponents()) {
            if (child instanceof Container container) layout(container);
        }
    }

    private static void assertVisible(BufferedImage image, String name) {
        assertNotNull(image, name);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) return;
            }
        }
        fail(name + " rendered a fully transparent image");
    }
}
