package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.room.Room;
import com.laplace.roguelike.core.RoomGenerator;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class RoomSelectionPanel extends JPanel {
    private MainFrame mainFrame;
    private Player player;
    private int floor;
    private int section;
    private int clearance;
    private JLabel statusLabel;
    private JTextArea logArea;
    private JPanel cardsContainer;

    private BufferedImage chestSprite;
    private BufferedImage potionSprite;
    private BufferedImage monsterSprite;

    public RoomSelectionPanel(MainFrame mainFrame, Player player, int floor, int section, int clearance) {
        this.mainFrame = mainFrame;
        this.player = player;
        this.floor = floor;
        this.section = section;
        this.clearance = clearance;

        setLayout(new BorderLayout());
        setBackground(new Color(15, 15, 22));

        chestSprite = AssetManager.getImage("chest");
        potionSprite = AssetManager.getImage("potion");
        monsterSprite = AssetManager.getImage("monster");

        // Top Status Bar
        JPanel topPanel = new JPanel(new GridLayout(1, 1));
        topPanel.setBackground(new Color(25, 25, 35));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        statusLabel = new JLabel(getStatusText(), JLabel.CENTER);
        statusLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        statusLabel.setForeground(new Color(230, 215, 120));
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Cards Grid & Log
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(15, 15, 22));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        cardsContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 20));
        cardsContainer.setBackground(new Color(20, 20, 28));
        cardsContainer.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(120, 120, 160), 2),
                " FLOOR " + floor + " - SECTION " + section + " : SELECT DESTINY CARD ",
                javax.swing.border.TitledBorder.CENTER,
                javax.swing.border.TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 15),
                new Color(240, 215, 100)
        ));

        Room[] choices = RoomGenerator.generateChoices(floor, section);
        for (int i = 0; i < choices.length; i++) {
            Room room = choices[i];
            JPanel roomCard = createRoomCard(room, i + 1);
            cardsContainer.add(roomCard);
        }

        centerPanel.add(cardsContainer, BorderLayout.CENTER);

        // Log Area
        logArea = new JTextArea("=== DUNGEON EXPLORATION ===\n" +
                "Floor " + floor + ", Section " + section + ".\n" +
                "Hover over cards to inspect, click 'ENTER ROOM' to proceed.\n");
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        logArea.setForeground(new Color(210, 210, 220));
        logArea.setBackground(new Color(10, 10, 15));
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setPreferredSize(new Dimension(650, 110));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));
        centerPanel.add(scrollPane, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom Menu Panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        bottomPanel.setBackground(new Color(25, 25, 35));

        JButton btnInventory = createActionButton("Inventory");
        JButton btnStats = createActionButton("Stats");
        JButton btnMenu = createActionButton("Main Menu");
        btnMenu.setBackground(new Color(110, 45, 45));

        btnInventory.addActionListener(e -> {
            InventoryDialog invDialog = new InventoryDialog(mainFrame, player);
            invDialog.setVisible(true);
            updateStatus();
        });

        btnStats.addActionListener(e -> JOptionPane.showMessageDialog(this,
                String.format("Hero Stats:\nName: %s\nLevel: %d\nHP: %d/%d\nAttack: %d\nDefense: %d\nGold: %d",
                        player.getName(), player.getLevel(), player.getHp(), player.getMaxHp(), player.getAtk(), player.getDef(), player.getGold()),
                "Stats", JOptionPane.INFORMATION_MESSAGE));

        btnMenu.addActionListener(e -> mainFrame.showMenuPanel());

        bottomPanel.add(btnInventory);
        bottomPanel.add(btnStats);
        bottomPanel.add(btnMenu);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createRoomCard(Room room, int cardIndex) {
        JPanel card = new JPanel() {
            private boolean hovered = false;

            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        hovered = true;
                        repaint();
                    }
                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Elevation/Lift effect on hover
                int offsetY = hovered ? -6 : 0;

                GradientPaint gp = new GradientPaint(0, offsetY, new Color(55, 55, 80), 0, h + offsetY, new Color(25, 25, 40));
                g2.setPaint(gp);
                g2.fillRoundRect(0, offsetY, w, h - 4, 16, 16);

                g2.setColor(hovered ? new Color(255, 230, 100) : new Color(130, 130, 180));
                g2.setStroke(new BasicStroke(hovered ? 3 : 2));
                g2.drawRoundRect(0, offsetY, w - 1, h - 5, 16, 16);

                String roomName = room.getRoomName().toLowerCase();
                int iconY = 35 + offsetY;
                if (roomName.contains("enemy") || roomName.contains("boss") || roomName.contains("monster")) {
                    if (monsterSprite != null) g2.drawImage(monsterSprite, w / 2 - 24, iconY, null);
                } else if (roomName.contains("treasure") || roomName.contains("chest")) {
                    if (chestSprite != null) g2.drawImage(chestSprite, w / 2 - 20, iconY + 5, null);
                } else {
                    if (potionSprite != null) g2.drawImage(potionSprite, w / 2 - 15, iconY + 5, null);
                }
            }
        };

        card.setPreferredSize(new Dimension(190, 230));
        card.setLayout(new BorderLayout());
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel cardHeader = new JLabel("CARD #" + cardIndex, JLabel.CENTER);
        cardHeader.setFont(new Font("SansSerif", Font.BOLD, 12));
        cardHeader.setForeground(new Color(180, 180, 200));
        card.add(cardHeader, BorderLayout.NORTH);

        JPanel bottomInfo = new JPanel(new GridLayout(2, 1));
        bottomInfo.setOpaque(false);
        bottomInfo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(room.getRoomName(), JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLabel.setForeground(new Color(240, 220, 100));
        bottomInfo.add(titleLabel);

        JButton selectButton = new JButton("ENTER ROOM");
        selectButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        selectButton.setForeground(Color.WHITE);
        selectButton.setBackground(new Color(60, 100, 150));
        selectButton.setFocusPainted(false);
        selectButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        selectButton.addActionListener(e -> {
            mainFrame.showRoomAction(player, room, floor, section, clearance);
        });

        bottomInfo.add(selectButton);
        card.add(bottomInfo, BorderLayout.SOUTH);

        return card;
    }

    private void updateStatus() {
        statusLabel.setText(getStatusText());
    }

    private String getStatusText() {
        return String.format("Hero: %s | HP: %d/%d | Gold: %d | Floor: %d | Section: %d",
                player.getName(), player.getHp(), player.getMaxHp(), player.getGold(), floor, section);
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(55, 55, 80));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 90, 130), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}
