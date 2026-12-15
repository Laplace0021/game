package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.room.BossRoom;
import com.laplace.roguelike.room.CampfireRoom;
import com.laplace.roguelike.room.EnemyRoom;
import com.laplace.roguelike.room.Room;
import com.laplace.roguelike.core.RoomGenerator;
import com.laplace.roguelike.room.ShopRoom;
import com.laplace.roguelike.room.TrainingRoom;
import com.laplace.roguelike.room.TreasureRoom;

import javax.swing.*;
import java.awt.event.KeyEvent;
import java.awt.*;
import java.awt.image.BufferedImage;

public class RoomSelectionPanel extends JPanel {
    private static final Color GOLD = new Color(244, 211, 125);
    private final Player player;
    private final JLabel statusLabel;

    public RoomSelectionPanel(MainFrame mainFrame, Player player, int floor, int section, int clearance) {
        this.player = player;

        setLayout(new BorderLayout(0, 0));
        setOpaque(true);

        statusLabel = new JLabel();
        updateStatus();
        add(Theme.header("FLOOR " + floor + "   /   CHAMBER " + section, statusLabel), BorderLayout.NORTH);

        Room[] choices = RoomGenerator.generateChoices(floor, section);
        JPanel routes = new JPanel(new GridLayout(1, choices.length));
        routes.setOpaque(false);
        for (int i = 0; i < choices.length; i++) {
            Room room = choices[i];
            int number = i + 1;
            RouteCard card = new RouteCard(room, number, i - choices.length / 2);
            card.addActionListener(e -> mainFrame.showRoomAction(player, room, floor, section, clearance));
            registerKeyboardAction(e -> card.doClick(), KeyStroke.getKeyStroke(KeyEvent.VK_0 + number, 0),
                    WHEN_IN_FOCUSED_WINDOW);
            routes.add(card);
        }
        add(routes, BorderLayout.CENTER);

        JPanel bottomPanel = Theme.actions();
        JButton btnInventory = Theme.button("INVENTORY", false);
        JButton btnStats = Theme.button("HERO STATS", false);
        JButton btnMenu = Theme.button("MAIN MENU", false);
        btnMenu.setForeground(new Color(226, 169, 154));
        btnInventory.addActionListener(e -> {
            InventoryDialog dialog = new InventoryDialog(mainFrame, player);
            dialog.setVisible(true);
            updateStatus();
        });
        btnStats.addActionListener(e -> JOptionPane.showMessageDialog(this,
                String.format("Hero Stats:\nName: %s\nLevel: %d\nHP: %d/%d\nAttack: %d\nDefense: %d\nGold: %d",
                        player.getName(), player.getLevel(), player.getHp(), player.getMaxHp(),
                        player.getAtk(), player.getDef(), player.getGold()),
                "Hero Stats", JOptionPane.INFORMATION_MESSAGE));
        btnMenu.addActionListener(e -> mainFrame.showMenuPanel());
        bottomPanel.add(btnInventory);
        bottomPanel.add(btnStats);
        bottomPanel.add(btnMenu);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    static RoomStyle styleFor(Room room) {
        if (room instanceof BossRoom) return new RoomStyle("boss", new Color(236, 117, 95), "BOSS", "A deadly guardian awaits");
        if (room instanceof EnemyRoom) return new RoomStyle("goblin", new Color(213, 116, 102), "FIGHT", "Hostile creature detected");
        if (room instanceof TreasureRoom) return new RoomStyle("chest", new Color(242, 197, 98), "LOOT", "A cache of loot lies within");
        if (room instanceof ShopRoom) return new RoomStyle("shop", new Color(118, 199, 183), "TRADE", "Trade supplies with a merchant");
        if (room instanceof CampfireRoom) return new RoomStyle("campfire", new Color(244, 157, 92), "REST", "Rest and recover your strength");
        if (room instanceof TrainingRoom) return new RoomStyle("training", new Color(143, 177, 226), "TRAIN", "Sharpen your combat skills");
        return new RoomStyle("monster", new Color(196, 186, 159), "EXPLORE", "Discover what waits inside");
    }

    private void updateStatus() {
        statusLabel.setText(getStatusText());
    }

    private String getStatusText() {
        return String.format("%s    HP %d/%d    GOLD %d    LV %d",
                player.getName(), player.getHp(), player.getMaxHp(), player.getGold(), player.getLevel());
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        graphics.drawImage(AssetManager.getImage("citadel"), 0, 0, getWidth(), getHeight(), null);
        graphics.setColor(new Color(10, 10, 27, 178));
        graphics.fillRect(0, 0, getWidth(), getHeight());
    }

    record RoomStyle(String sprite, Color accent, String category, String description) {}

    private static final class RouteCard extends JButton {
        private final RoomStyle style;
        private final BufferedImage icon;
        private final String title;
        private final int number;
        private final int tilt;

        RouteCard(Room room, int number, int tilt) {
            this.number = number;
            this.tilt = tilt;
            this.title = room.getRoomName();
            this.style = styleFor(room);
            icon = AssetManager.getImage(room instanceof EnemyRoom && !(room instanceof BossRoom)
                    ? "item-sword" : style.sprite());
            setOpaque(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName("Enter " + title + ", route " + number);
            getAccessibleContext().setAccessibleDescription(style.description());
        }

        private double cardScale() {
            return Math.min(getWidth() / 376.0, getHeight() / 684.0);
        }

        @Override public boolean contains(int x, int y) {
            return Math.abs(x - getWidth() / 2) <= 180 * cardScale()
                    && Math.abs(y - getHeight() / 2) <= 338 * cardScale();
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            boolean active = hasFocus() || getModel().isRollover();
            double scale = cardScale();
            g.translate(getWidth() / 2.0, getHeight() / 2.0);
            g.scale(scale, scale);
            g.translate(0, tilt == 0 ? -12 : 12);
            if (active) g.translate(0, -6);
            g.rotate(Math.toRadians(tilt * 2.6));
            g.translate(-180, -320);

            Color accent = style.accent();
            Color halo = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0);
            g.setPaint(new GradientPaint(0, 20, new Color(0x201f26), 0, 518, new Color(0x0e0e16)));
            g.fillRoundRect(21, 22, 318, 506, 36, 36);
            g.setPaint(new RadialGradientPaint(180, 178, 155, new float[]{0, 1},
                    new Color[]{new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), active ? 135 : 85), halo}));
            g.fillRoundRect(23, 24, 314, 310, 34, 34);
            g.setColor(new Color(0x100f18));
            g.fillOval(136, 134, 88, 88);
            g.setColor(active ? GOLD : new Color(0x211d26));
            g.fillRect(104, 585, 152, 42);
            g.drawImage(AssetManager.getImage("route-frame"), 0, 0, null);
            if (hasFocus()) {
                g.setColor(GOLD);
                g.setStroke(new BasicStroke(3));
                g.drawRoundRect(34, 34, 292, 480, 32, 32);
            }
            double fit = 64.0 / Math.max(icon.getWidth(), icon.getHeight());
            int w = (int)(icon.getWidth() * fit), h = (int)(icon.getHeight() * fit);
            PixelArt.applyHints(g);
            g.drawImage(icon, 180 - w / 2, 178 - h / 2, w, h, null);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            centered(g, "I".repeat(number), Theme.bold(16), Theme.TEXT, 47);
            centered(g, style.category(), Theme.bold(18), accent, 265);
            centered(g, title, new Font(Font.SERIF, Font.BOLD, 23), Theme.TEXT, 315);
            Font italic = new Font(Font.SERIF, Font.ITALIC, 20);
            String line = "";
            int y = 398;
            for (String word : style.description().split(" ")) {
                if (g.getFontMetrics(italic).stringWidth(line + word) > 262) {
                    centered(g, line.trim(), italic, Theme.TEXT, y);
                    line = "";
                    y += 27;
                }
                line += word + " ";
            }
            centered(g, line.trim(), italic, Theme.TEXT, y);
            centered(g, "ENTER  [" + number + "]", Theme.bold(18), active ? Theme.INK : Theme.TEXT, 613);
            g.dispose();
        }

        private void centered(Graphics2D g, String text, Font font, Color color, int y) {
            g.setFont(font);
            g.setColor(color);
            g.drawString(text, 180 - g.getFontMetrics().stringWidth(text) / 2, y);
        }
    }
}
