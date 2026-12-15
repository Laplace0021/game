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
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.Locale;

public class RoomSelectionPanel extends JPanel {
    private static final Color GOLD = new Color(244, 211, 125);
    private final MainFrame mainFrame;
    private final Player player;
    private final int floor;
    private final int section;
    private final int clearance;
    private JLabel statusLabel;

    public RoomSelectionPanel(MainFrame mainFrame, Player player, int floor, int section, int clearance) {
        this.mainFrame = mainFrame;
        this.player = player;
        this.floor = floor;
        this.section = section;
        this.clearance = clearance;

        setLayout(new BorderLayout(0, 0));
        setOpaque(true);

        statusLabel = new JLabel();
        updateStatus();
        add(Theme.header("CHOOSE YOUR PATH", statusLabel), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(20, 24, 12, 24));

        JLabel prompt = new JLabel("FLOOR " + floor + "   /   CHAMBER " + section + "     —     SELECT A DESTINATION",
                JLabel.CENTER);
        prompt.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        prompt.setForeground(new Color(219, 205, 170));
        centerPanel.add(prompt, BorderLayout.NORTH);

        JPanel cardsContainer = new JPanel(new GridBagLayout());
        cardsContainer.setOpaque(false);
        Room[] choices = RoomGenerator.generateChoices(floor, section);
        GridBagConstraints cardConstraints = new GridBagConstraints();
        cardConstraints.gridy = 0;
        cardConstraints.insets = new Insets(6, 11, 10, 11);
        for (int i = 0; i < choices.length; i++) {
            cardConstraints.gridx = i;
            cardsContainer.add(createRoomCard(choices[i], i + 1), cardConstraints);
        }
        centerPanel.add(cardsContainer, BorderLayout.CENTER);

        JLabel guide = new JLabel("Choose a card or press its number to enter.", JLabel.CENTER);
        guide.setFont(Theme.bold(14));
        guide.setForeground(Theme.TEXT);
        centerPanel.add(guide, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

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

    private JPanel createRoomCard(Room room, int cardIndex) {
        RoomStyle style = styleFor(room);
        CardSurface card = new CardSurface(style.accent());
        card.setLayout(new BorderLayout(0, 4));
        card.setPreferredSize(new Dimension(248, 324));
        card.setBorder(new EmptyBorder(20, 13, 24, 13));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel cardHeader = new JLabel("ROUTE 0" + cardIndex, JLabel.CENTER);
        cardHeader.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        cardHeader.setForeground(new Color(192, 179, 150));
        card.add(cardHeader, BorderLayout.NORTH);

        RoomIcon icon = new RoomIcon(AssetManager.getImage(style.sprite()), style.accent(), style.symbol());
        card.add(icon, BorderLayout.CENTER);

        JPanel descriptionPanel = new JPanel();
        descriptionPanel.setOpaque(false);
        descriptionPanel.setLayout(new BoxLayout(descriptionPanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(room.getRoomName().toUpperCase(Locale.ROOT), JLabel.CENTER);
        title.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
        title.setForeground(style.accent());
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel description = new JLabel(style.description(), JLabel.CENTER);
        description.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        description.setForeground(new Color(198, 190, 171));
        description.setAlignmentX(Component.CENTER_ALIGNMENT);
        descriptionPanel.add(title);
        descriptionPanel.add(Box.createVerticalStrut(5));
        descriptionPanel.add(description);

        JButton selectButton = Theme.button("ENTER CHAMBER", false);
        selectButton.setFont(Theme.bold(13));
        selectButton.getAccessibleContext().setAccessibleName("Enter " + room.getRoomName() + ", route " + cardIndex);
        registerKeyboardAction(e -> selectButton.doClick(), KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_0 + cardIndex, 0),
                WHEN_IN_FOCUSED_WINDOW);
        selectButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        selectButton.addActionListener(e -> mainFrame.showRoomAction(player, room, floor, section, clearance));
        descriptionPanel.add(Box.createVerticalStrut(12));
        descriptionPanel.add(selectButton);
        card.add(descriptionPanel, BorderLayout.SOUTH);

        MouseAdapter hover = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (!(event.getSource() instanceof JButton) && SwingUtilities.isLeftMouseButton(event)) {
                    selectButton.doClick();
                }
            }

            @Override
            public void mouseEntered(MouseEvent event) {
                card.setHovered(true);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                Point pointer = card.getMousePosition();
                if (pointer == null) card.setHovered(false);
            }
        };
        addHoverListener(card, hover);
        return card;
    }

    private void addHoverListener(Component component, MouseAdapter listener) {
        component.addMouseListener(listener);
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) addHoverListener(child, listener);
        }
    }

    static RoomStyle styleFor(Room room) {
        if (room instanceof BossRoom) return new RoomStyle("boss", new Color(236, 117, 95), "!", "A deadly guardian awaits");
        if (room instanceof EnemyRoom) return new RoomStyle("goblin", new Color(213, 116, 102), "!", "Hostile creature detected");
        if (room instanceof TreasureRoom) return new RoomStyle("chest", new Color(242, 197, 98), "$", "A cache of loot lies within");
        if (room instanceof ShopRoom) return new RoomStyle("shop", new Color(118, 199, 183), "+", "Trade supplies with a merchant");
        if (room instanceof CampfireRoom) return new RoomStyle("campfire", new Color(244, 157, 92), "*", "Rest and recover your strength");
        if (room instanceof TrainingRoom) return new RoomStyle("training", new Color(143, 177, 226), "+", "Sharpen your combat skills");
        return new RoomStyle("monster", new Color(196, 186, 159), "?", "Discover what waits inside");
    }

    private void updateStatus() {
        statusLabel.setText(getStatusText());
    }

    private String getStatusText() {
        return String.format("%s    HP %d/%d    GOLD %d    LV %d",
                player.getName(), player.getHp(), player.getMaxHp(), player.getGold(), player.getLevel());
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        DungeonBackground.paint(g, getWidth(), getHeight());
        g.setComposite(AlphaComposite.SrcOver.derive(0.67f));
        g.setColor(new Color(8, 9, 15));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setComposite(AlphaComposite.SrcOver);
        g.setColor(new Color(5, 5, 10, 105));
        g.fillRect(0, 60, getWidth(), Math.max(0, getHeight() - 130));
        g.dispose();
    }

    record RoomStyle(String sprite, Color accent, String symbol, String description) {}

    private static final class CardSurface extends JPanel {
        private final Color accent;
        private boolean hovered;

        private CardSurface(Color accent) {
            this.accent = accent;
            setOpaque(false);
        }

        private void setHovered(boolean value) {
            if (hovered != value) {
                hovered = value;
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            PixelArt.applyHints(g);
            int lift = hovered ? 2 : 0;
            g.setColor(new Color(0, 0, 0, hovered ? 130 : 100));
            g.fillRoundRect(4, 8, getWidth() - 8, getHeight() - 12, 12, 12);
            g.setColor(hovered ? new Color(38, 46, 67) : Theme.PANEL);
            g.fillRoundRect(3, 2 - lift, getWidth() - 6, getHeight() - 7, 12, 12);
            g.setColor(new Color(110, 101, 88));
            g.setStroke(new BasicStroke(2));
            g.drawRoundRect(4, 3 - lift, getWidth() - 9, getHeight() - 9, 12, 12);
            g.setColor(hovered ? accent : new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 165));
            g.setStroke(new BasicStroke(hovered ? 3 : 1));
            g.drawRoundRect(7, 6 - lift, getWidth() - 15, getHeight() - 15, 8, 8);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), hovered ? 62 : 28));
            g.fillRect(12, 9 - lift, getWidth() - 24, 2);
            g.dispose();
        }
    }

    private static final class RoomIcon extends JComponent {
        private final BufferedImage sprite;
        private final Color accent;
        private final String symbol;

        private RoomIcon(BufferedImage sprite, Color accent, String symbol) {
            this.sprite = sprite;
            this.accent = accent;
            this.symbol = symbol;
            setPreferredSize(new Dimension(190, 138));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            PixelArt.applyHints(g);
            int size = 106;
            int cx = getWidth() / 2;
            int cy = getHeight() / 2 - 2;
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 32));
            g.fillOval(cx - 53, cy - 53, 106, 106);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 155));
            g.setStroke(new BasicStroke(2));
            g.drawOval(cx - 53, cy - 53, 106, 106);
            if (sprite != null) {
                double scale = Math.min(size / (double) sprite.getWidth(), size / (double) sprite.getHeight());
                int width = (int) Math.round(sprite.getWidth() * scale);
                int height = (int) Math.round(sprite.getHeight() * scale);
                g.drawImage(sprite, cx - width / 2, cy - height / 2, width, height, null);
            } else {
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 32));
                g.setColor(accent);
                FontMetrics metrics = g.getFontMetrics();
                g.drawString(symbol, cx - metrics.stringWidth(symbol) / 2, cy + metrics.getAscent() / 2);
            }
            g.dispose();
        }
    }
}
