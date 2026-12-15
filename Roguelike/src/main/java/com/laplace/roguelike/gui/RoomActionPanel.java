package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.entity.Enemy;
import com.laplace.roguelike.entity.Boss;
import com.laplace.roguelike.entity.Mimic;
import com.laplace.roguelike.core.RewardManager;
import com.laplace.roguelike.room.BossRoom;
import com.laplace.roguelike.room.CampfireRoom;
import com.laplace.roguelike.room.EnemyRoom;
import com.laplace.roguelike.room.Room;
import com.laplace.roguelike.room.ShopRoom;
import com.laplace.roguelike.room.TrainingRoom;
import com.laplace.roguelike.room.TreasureRoom;
import com.laplace.roguelike.utils.RandomUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class RoomActionPanel extends JPanel {
    private MainFrame mainFrame;
    private Player player;
    private Room room;
    private int floor;
    private int section;
    private int clearance;
    private boolean roomCompleted;
    private JLabel statusLabel;
    private JTextArea logArea;
    
    private BufferedImage chestSprite;
    private BufferedImage potionSprite;
    private BufferedImage monsterSprite;

    public RoomActionPanel(MainFrame mainFrame, Player player, Room room, int floor, int section, int clearance) {
        this.mainFrame = mainFrame;
        this.player = player;
        this.room = room;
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

        statusLabel = new JLabel(String.format("Hero: %s | HP: %d/%d | Gold: %d | Floor: %d | Section: %d",
                player.getName(), player.getHp(), player.getMaxHp(), player.getGold(), floor, section), JLabel.CENTER);
        statusLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        statusLabel.setForeground(new Color(230, 215, 120));
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Visual Room Rendering & Log
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(15, 15, 22));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel visualRoom = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Tiled Floor
                Color f1 = new Color(50, 50, 60);
                Color f2 = new Color(42, 42, 52);
                int tileSize = 32;
                for (int x = 0; x < w; x += tileSize) {
                    for (int y = 0; y < h; y += tileSize) {
                        g2.setColor(((x / tileSize + y / tileSize) % 2 == 0) ? f1 : f2);
                        g2.fillRect(x, y, tileSize, tileSize);
                        g2.setColor(new Color(30, 30, 38));
                        g2.drawRect(x, y, tileSize, tileSize);
                    }
                }

                // Walls
                g2.setColor(new Color(70, 70, 85));
                g2.setStroke(new BasicStroke(6));
                g2.drawRect(10, 10, w - 20, h - 20);

                String roomName = room.getRoomName();
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                g2.drawString("Current Chamber: " + roomName, 30, 40);

                if (roomName.toLowerCase().contains("enemy") || roomName.toLowerCase().contains("boss")) {
                    if (monsterSprite != null) {
                        g2.drawImage(monsterSprite, w / 2 - 20, h / 2 - 30, null);
                        g2.drawString("HOSTILE ENTITY DETECTED", w / 2 - 75, h / 2 + 40);
                    }
                } else if (roomName.toLowerCase().contains("treasure")) {
                    if (chestSprite != null) {
                        g2.drawImage(chestSprite, w / 2 - 25, h / 2 - 25, null);
                        g2.drawString("MYSTICAL TREASURE CHEST", w / 2 - 80, h / 2 + 40);
                    }
                } else if (roomName.toLowerCase().contains("shop")) {
                    if (potionSprite != null) {
                        g2.drawImage(potionSprite, w / 2 - 15, h / 2 - 25, null);
                        g2.drawString("DUNGEON MERCHANT SHOP", w / 2 - 80, h / 2 + 40);
                    }
                } else {
                    if (potionSprite != null) {
                        g2.drawImage(potionSprite, w / 2 - 15, h / 2 - 25, null);
                        g2.drawString(roomName, w / 2 - 40, h / 2 + 40);
                    }
                }
            }
        };
        visualRoom.setPreferredSize(new Dimension(650, 320));
        visualRoom.setBorder(BorderFactory.createLineBorder(new Color(90, 90, 120), 2));
        centerPanel.add(visualRoom, BorderLayout.CENTER);

        // Action Log
        logArea = new JTextArea("=== ENTERED CHAMBER ===\n" +
                "You entered " + room.getRoomName() + ".\n" +
                "Click 'Interact' to examine or enter this chamber.\n");
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        logArea.setForeground(new Color(210, 210, 220));
        logArea.setBackground(new Color(10, 10, 15));
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setPreferredSize(new Dimension(650, 110));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));
        centerPanel.add(scrollPane, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom Action Panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 12));
        bottomPanel.setBackground(new Color(25, 25, 35));

        JButton btnInteract = createActionButton("Interact with Room");
        JButton btnInventory = createActionButton("Inventory");
        JButton btnShop = createActionButton("Visit Shop");
        JButton btnNext = createActionButton("Next Room / Continue");
        JButton btnMenu = createActionButton("Main Menu");
        btnMenu.setBackground(new Color(110, 45, 45));
        btnNext.setEnabled(false);
        btnShop.setEnabled(room instanceof ShopRoom);

        btnInteract.addActionListener(e -> {
            if (roomCompleted || !player.isAlive()) return;
            if (room instanceof BossRoom bossRoom) {
                mainFrame.showBattle(player, bossRoom.createBoss(player), room, floor, section, clearance);
            } else if (room instanceof EnemyRoom enemyRoom) {
                Enemy enemy = enemyRoom.createEnemy(player, clearance, floor);
                mainFrame.showBattle(player, enemy, room, floor, section, clearance);
            } else if (room instanceof TreasureRoom) {
                if (RandomUtils.chance(10)) {
                    logArea.append("The treasure chest springs to life!\n");
                    Enemy mimic = new Mimic(player.getLevel(), 20000, 2000, 150);
                    mainFrame.showBattle(player, mimic, room, floor, section, clearance);
                } else {
                    RewardManager.giveTreasureRoomReward(player, floor, false);
                    logArea.append("You opened the chest safely and claimed its reward.\n");
                    completeRoom(btnInteract, btnNext);
                }
            } else if (room instanceof ShopRoom) {
                ShopDialog shop = new ShopDialog(mainFrame, player);
                shop.setVisible(true);
                updateStatus();
                completeRoom(btnInteract, btnNext);
            } else if (room instanceof CampfireRoom) {
                player.heal(player.getMaxHp());
                logArea.append("You rested by the campfire and recovered all HP.\n");
                completeRoom(btnInteract, btnNext);
            } else if (room instanceof TrainingRoom) {
                String[] choices = {"Attack", "Defense", "Max HP"};
                int choice = JOptionPane.showOptionDialog(this, "Choose a training focus.", "Training Room",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
                if (choice >= 0) {
                    double multiplier = RandomUtils.randomDouble(0.05, 0.1);
                    int gain;
                    if (choice == 0) {
                        gain = Math.max(1, (int) (player.getAtk() * multiplier));
                        player.addAtk(gain);
                    } else if (choice == 1) {
                        gain = Math.max(1, (int) (player.getDef() * multiplier));
                        player.addDef(gain);
                    } else {
                        gain = Math.max(1, (int) (player.getMaxHp() * multiplier));
                        player.addMaxHp(gain);
                    }
                    int exp = RandomUtils.randomInt(100, 200);
                    player.addExp(exp);
                    logArea.append("Training improved your " + choices[choice] + " by " + gain + " and granted " + exp + " EXP.\n");
                    completeRoom(btnInteract, btnNext);
                }
            } else {
                try {
                    room.enter(player, clearance, floor);
                    logArea.append("Interaction completed in " + room.getRoomName() + ".\n");
                    updateStatus();
                    completeRoom(btnInteract, btnNext);
                } catch (Exception ex) {
                    logArea.append("Could not complete this room: " + ex.getMessage() + "\n");
                }
            }
            if (!player.isAlive()) {
                JOptionPane.showMessageDialog(this, player.getName() + " died in the dungeon...", "Game Over", JOptionPane.ERROR_MESSAGE);
                mainFrame.showMenuPanel();
            }
        });

        btnInventory.addActionListener(e -> {
            InventoryDialog invDialog = new InventoryDialog(mainFrame, player);
            invDialog.setVisible(true);
            updateStatus();
        });

        btnShop.addActionListener(e -> {
            if (!(room instanceof ShopRoom) || roomCompleted) return;
            ShopDialog shopDialog = new ShopDialog(mainFrame, player);
            shopDialog.setVisible(true);
            updateStatus();
            completeRoom(btnInteract, btnNext);
        });

        btnNext.addActionListener(e -> {
            if (!roomCompleted || !player.isAlive()) return;
            int maxSection = switch (floor) {
                case 1 -> 6;
                case 2 -> 7;
                case 3 -> 8;
                default -> 6;
            };

            int nextSection = section + 1;
            int nextFloor = floor;
            if (nextSection > maxSection) {
                nextSection = 1;
                nextFloor++;
                if (nextFloor > 3) {
                    JOptionPane.showMessageDialog(this, "CONGRATULATIONS! You conquered the Dungeon!", "Victory", JOptionPane.INFORMATION_MESSAGE);
                    mainFrame.showMenuPanel();
                    return;
                }
            }

            mainFrame.showRoomSelection(player, nextFloor, nextSection, clearance + 1);
        });

        btnMenu.addActionListener(e -> mainFrame.showMenuPanel());

        bottomPanel.add(btnInteract);
        bottomPanel.add(btnInventory);
        bottomPanel.add(btnShop);
        bottomPanel.add(btnNext);
        bottomPanel.add(btnMenu);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void updateStatus() {
        statusLabel.setText(String.format("Hero: %s | HP: %d/%d | Gold: %d | Floor: %d | Section: %d",
                player.getName(), player.getHp(), player.getMaxHp(), player.getGold(), floor, section));
    }

    private void completeRoom(JButton interactionButton, JButton nextButton) {
        roomCompleted = true;
        interactionButton.setEnabled(false);
        nextButton.setEnabled(true);
        updateStatus();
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
