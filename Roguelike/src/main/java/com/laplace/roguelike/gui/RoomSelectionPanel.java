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


public class RoomSelectionPanel extends JPanel {
    private final Player player;
    private final JLabel hero = DialogStyles.label("", 14, Theme.TEXT);
    private final JLabel status = DialogStyles.label("", 14, Theme.TEXT);

    public RoomSelectionPanel(MainFrame mainFrame, Player player, int floor, int section, int clearance) {
        this.player = player;
        // Start on the panel so the first route only lights up on hover or Tab.
        setFocusable(true);

        setLayout(new BorderLayout(0, 0));
        setOpaque(true);

        JPanel header = new JPanel(new GridLayout(1, 3));
        header.setBackground(Theme.INK);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.EDGE),
                BorderFactory.createEmptyBorder(9, 24, 9, 24)));
        JPanel location = new JPanel(new GridLayout(2, 1));
        location.setOpaque(false);
        JLabel floorLabel = DialogStyles.label("FLOOR " + floor, 20, Theme.GOLD);
        JLabel chamberLabel = DialogStyles.label("Chamber " + section, 14, Theme.TEXT);
        floorLabel.setHorizontalAlignment(SwingConstants.CENTER);
        chamberLabel.setHorizontalAlignment(SwingConstants.CENTER);
        location.add(floorLabel);
        location.add(chamberLabel);
        status.setHorizontalAlignment(SwingConstants.RIGHT);
        updateStatus();
        header.add(hero);
        header.add(location);
        header.add(status);
        add(header, BorderLayout.NORTH);

        Room[] choices = RoomGenerator.generateChoices(floor, section);
        JPanel routes = new JPanel(new GridLayout(1, choices.length, 18, 0));
        routes.setOpaque(false);
        for (int i = 0; i < choices.length; i++) {
            Room room = choices[i];
            int number = i + 1;
            RouteCard card = new RouteCard(room, number);
            card.addActionListener(e -> mainFrame.showRoomAction(player, room, floor, section, clearance));
            registerKeyboardAction(e -> {
                if (!mainFrame.getGlassPane().isVisible()) card.doClick();
            }, KeyStroke.getKeyStroke(KeyEvent.VK_0 + number, 0),
                    WHEN_IN_FOCUSED_WINDOW);
            routes.add(card);
        }
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        JLabel heading = new JLabel(choices.length == 1 ? "The final chamber" : "Choose your path");
        heading.setFont(new Font(Font.SERIF, Font.BOLD, 34));
        heading.setForeground(Theme.TEXT);
        c.insets = new Insets(0, 0, 26, 0);
        center.add(heading, c);
        c.insets = new Insets(0, 0, 0, 0);
        center.add(routes, c);
        add(center, BorderLayout.CENTER);

        JPanel bottomPanel = Theme.actions();
        JButton btnCharacter = Theme.button("CHARACTER", false);
        JButton btnMenu = Theme.button("MAIN MENU", false);
        btnMenu.setForeground(new Color(226, 169, 154));
        btnCharacter.addActionListener(e -> new InventoryDialog(mainFrame, player, () -> {
            requestFocusInWindow();
            updateStatus();
        }));
        btnMenu.addActionListener(e -> mainFrame.showMenuPanel());
        bottomPanel.add(btnCharacter);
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
        hero.setText(player.getName() + "    LV " + player.getLevel());
        status.setText("HP %d/%d    GOLD %d".formatted(player.getHp(), player.getMaxHp(), player.getGold()));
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
        private final Room room;
        private final int number;

        RouteCard(Room room, int number) {
            this.room = room;
            this.number = number;
            style = styleFor(room);
            setPreferredSize(new Dimension(274, 326));
            setOpaque(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName("Enter " + room.getRoomName() + ", route " + number);
            getAccessibleContext().setAccessibleDescription(style.description());
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            PixelArt.applyHints(g);
            int w = getWidth(), h = getHeight();
            boolean active = hasFocus() || getModel().isRollover();
            g.setColor(Theme.PANEL);
            g.fillRect(0, 0, w, h);

            // Crop the widescreen room scene around its focal point.
            Graphics2D preview = (Graphics2D) g.create((w - 378) / 2, 0, 378, 160);
            DungeonBackground.paint(preview, 378, 160, room);
            var sprite = AssetManager.getImage(style.sprite());
            preview.drawImage(sprite, (378 - sprite.getWidth()) / 2, 120 - sprite.getHeight(), null);
            preview.dispose();

            g.setColor(style.accent());
            g.fillRect(0, 160, w, 3);
            g.setFont(Theme.bold(13));
            g.drawString(style.category(), 18, 189);
            g.setColor(Theme.TEXT);
            g.setFont(Theme.bold(21));
            g.drawString(room.getRoomName(), 18, 218);
            g.setColor(new Color(0xc7d0e2));
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            g.drawString(style.description(), 18, 243);

            g.setColor(active ? Theme.GOLD : Theme.INK);
            g.fillRect(16, h - 60, w - 32, 44);
            g.setColor(active ? Theme.INK : Theme.TEXT);
            g.setFont(Theme.bold(15));
            g.drawString("ENTER", 30, h - 33);
            g.drawString("[" + number + "]", w - 57, h - 33);
            g.setColor(active ? Theme.GOLD : Theme.EDGE);
            g.drawRect(0, 0, w - 1, h - 1);
            if (hasFocus()) g.drawRect(2, 2, w - 5, h - 5);
            g.dispose();
        }
    }
}
