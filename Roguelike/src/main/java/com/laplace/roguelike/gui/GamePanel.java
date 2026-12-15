package com.laplace.roguelike.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class GamePanel extends JPanel {
    private MainFrame mainFrame;
    private JLabel statusLabel;
    private JTextArea logArea;
    
    private BufferedImage playerSprite;
    private BufferedImage monsterSprite;
    private BufferedImage chestSprite;
    private BufferedImage potionSprite;

    // Turn-based state variables
    private int playerHp = 100;
    private int maxPlayerHp = 100;
    private int playerMana = 50;
    private int maxPlayerMana = 50;
    private int monsterHp = 60;
    private int maxMonsterHp = 60;
    private int gold = 50;
    private int floor = 1;
    private int section = 1;
    private boolean isPlayerTurn = true;

    private JButton btnAttack, btnSkill, btnPotion, btnNextRoom, btnInventory, btnMenu;

    public GamePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(15, 15, 22));

        // Load custom pixel art sprites
        playerSprite = SpriteRenderer.createPlayerSprite();
        monsterSprite = SpriteRenderer.createMonsterSprite();
        chestSprite = SpriteRenderer.createChestSprite();
        potionSprite = SpriteRenderer.createPotionSprite();

        // Top Status Bar (Turn-based stats overview)
        JPanel topPanel = new JPanel(new GridLayout(1, 1));
        topPanel.setBackground(new Color(25, 25, 35));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        statusLabel = new JLabel(getStatusText(), JLabel.CENTER);
        statusLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        statusLabel.setForeground(new Color(230, 215, 120));
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel with Pixel Art Dungeon Visualizer & Combat Arena
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(15, 15, 22));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel visualRoom = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

                int w = getWidth();
                int h = getHeight();

                // Draw Tiled Pixel Dungeon Floor
                Color floorColor1 = new Color(50, 50, 60);
                Color floorColor2 = new Color(42, 42, 52);
                int tileSize = 32;
                for (int x = 0; x < w; x += tileSize) {
                    for (int y = 0; y < h; y += tileSize) {
                        g2.setColor(((x / tileSize + y / tileSize) % 2 == 0) ? floorColor1 : floorColor2);
                        g2.fillRect(x, y, tileSize, tileSize);
                        g2.setColor(new Color(30, 30, 38));
                        g2.drawRect(x, y, tileSize, tileSize);
                    }
                }

                // Dungeon Stone Wall Border
                g2.setColor(new Color(70, 70, 85));
                g2.setStroke(new BasicStroke(6));
                g2.drawRect(10, 10, w - 20, h - 20);

                // Draw Loot Chest
                if (chestSprite != null) {
                    g2.drawImage(chestSprite, 70, h / 2 - 25, null);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                    g2.drawString("Treasure", 68, h / 2 + 35);
                }

                // Draw Health Potion
                if (potionSprite != null) {
                    g2.drawImage(potionSprite, 150, h / 2 - 25, null);
                    g2.setColor(Color.WHITE);
                    g2.drawString("Potion", 148, h / 2 + 35);
                }

                // Draw Player Sprite (Hero)
                int playerX = w / 2 - 130;
                int playerY = h / 2 - 30;
                if (playerSprite != null) {
                    g2.drawImage(playerSprite, playerX, playerY, null);
                    g2.setColor(isPlayerTurn ? new Color(100, 220, 255) : new Color(150, 150, 150));
                    g2.drawString("HERO (YOU)", playerX - 5, playerY - 8);

                    // Player HP Bar above head
                    g2.setColor(Color.DARK_GRAY);
                    g2.fillRect(playerX - 10, playerY - 22, 60, 6);
                    g2.setColor(new Color(60, 200, 60));
                    g2.fillRect(playerX - 10, playerY - 22, (int)(60 * ((double)playerHp / maxPlayerHp)), 6);
                }

                // Draw Monster Sprite (Goblin)
                int monsterX = w / 2 + 80;
                int monsterY = h / 2 - 30;
                if (monsterSprite != null && monsterHp > 0) {
                    g2.drawImage(monsterSprite, monsterX, monsterY, null);
                    g2.setColor(!isPlayerTurn ? new Color(255, 100, 100) : new Color(200, 100, 100));
                    g2.drawString("GOBLIN", monsterX + 5, monsterY - 8);

                    // Monster HP Bar above head
                    g2.setColor(Color.DARK_GRAY);
                    g2.fillRect(monsterX, monsterY - 22, 60, 6);
                    g2.setColor(new Color(220, 50, 50));
                    g2.fillRect(monsterX, monsterY - 22, (int)(60 * ((double)monsterHp / maxMonsterHp)), 6);
                } else if (monsterHp <= 0) {
                    g2.setColor(new Color(180, 180, 180));
                    g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                    g2.drawString("[DEFEATED]", monsterX, h / 2);
                }

                // Turn Indicator Banner at Top Right of Room
                g2.setColor(new Color(0, 0, 0, 150));
                g2.fillRoundRect(w - 180, 25, 160, 32, 10, 10);
                g2.setColor(isPlayerTurn ? new Color(100, 255, 100) : new Color(255, 100, 100));
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.drawString(isPlayerTurn ? ">> YOUR TURN <<" : ">> ENEMY TURN <<", w - 170, 46);
            }
        };
        visualRoom.setPreferredSize(new Dimension(650, 320));
        visualRoom.setBorder(BorderFactory.createLineBorder(new Color(90, 90, 120), 2));
        centerPanel.add(visualRoom, BorderLayout.CENTER);

        // Turn-based Combat & Action Log
        logArea = new JTextArea("=== TURN-BASED COMBAT LOG ===\n" +
                "Floor " + floor + " - Section " + section + "\n" +
                "A wild Goblin appears! Prepare for battle.\n" +
                "Your turn! Choose an action below.\n");
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        logArea.setForeground(new Color(210, 210, 220));
        logArea.setBackground(new Color(10, 10, 15));
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setPreferredSize(new Dimension(650, 110));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 80), 1));
        centerPanel.add(scrollPane, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Turn-Based Action Panel (Bottom)
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        bottomPanel.setBackground(new Color(25, 25, 35));

        btnAttack = createActionButton("1. Attack");
        btnSkill = createActionButton("2. Heavy Strike");
        btnPotion = createActionButton("3. Use Potion");
        btnNextRoom = createActionButton("4. Next Room");
        btnInventory = createActionButton("Inventory");
        btnMenu = createActionButton("Main Menu");
        btnMenu.setBackground(new Color(110, 45, 45));

        // Action Listeners for Turn-Based Mechanics
        btnAttack.addActionListener(e -> {
            if (!isPlayerTurn) {
                logArea.append("Wait for your turn!\n");
                return;
            }
            if (monsterHp <= 0) {
                logArea.append("The monster is already defeated! Proceed to next room.\n");
                return;
            }

            // Player Attack
            int dmg = 15 + (int)(Math.random() * 8);
            monsterHp -= dmg;
            logArea.append("You attacked Goblin for " + dmg + " physical damage.\n");

            checkCombatState();
        });

        btnSkill.addActionListener(e -> {
            if (!isPlayerTurn) {
                logArea.append("Wait for your turn!\n");
                return;
            }
            if (monsterHp <= 0) {
                logArea.append("The monster is already defeated!\n");
                return;
            }
            if (playerMana < 15) {
                logArea.append("Not enough Mana! (Requires 15 Mana)\n");
                return;
            }

            playerMana -= 15;
            int dmg = 28 + (int)(Math.random() * 10);
            monsterHp -= dmg;
            logArea.append("You used Heavy Strike! Dealt " + dmg + " magic damage.\n");

            checkCombatState();
        });

        btnPotion.addActionListener(e -> {
            if (!isPlayerTurn) {
                logArea.append("Wait for your turn!\n");
                return;
            }
            if (playerHp >= maxPlayerHp) {
                logArea.append("HP is already full!\n");
                return;
            }

            int heal = 35;
            playerHp = Math.min(maxPlayerHp, playerHp + heal);
            logArea.append("You drank a Health Potion. Restored " + heal + " HP.\n");
            updateStatus();
            endPlayerTurn();
        });

        btnNextRoom.addActionListener(e -> {
            if (monsterHp > 0) {
                logArea.append("You cannot escape! Defeat the Goblin first.\n");
                return;
            }
            section++;
            if (section > 6) {
                section = 1;
                floor++;
                logArea.append("=== CONGRATULATIONS! ADVANCED TO FLOOR " + floor + " ===\n");
            } else {
                logArea.append("You advanced to Section " + section + " of Floor " + floor + ".\n");
            }
            // Spawn new monster for next room
            monsterHp = 50 + (floor * 15);
            maxMonsterHp = monsterHp;
            isPlayerTurn = true;
            updateStatus();
            repaint();
        });

        btnInventory.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Inventory:\n- Wooden Sword (+5 ATK)\n- Health Potion (x3)\n- Iron Armor (+4 DEF)",
                "Inventory", JOptionPane.INFORMATION_MESSAGE));

        btnMenu.addActionListener(e -> mainFrame.showMenuPanel());

        bottomPanel.add(btnAttack);
        bottomPanel.add(btnSkill);
        bottomPanel.add(btnPotion);
        bottomPanel.add(btnNextRoom);
        bottomPanel.add(btnInventory);
        bottomPanel.add(btnMenu);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void checkCombatState() {
        updateStatus();
        repaint();

        if (monsterHp <= 0) {
            logArea.append("Victory! The Goblin was defeated. You earned 20 Gold and 50 EXP.\n");
            gold += 20;
            updateStatus();
            return;
        }

        // Switch to Enemy Turn
        isPlayerTurn = false;
        setButtonsEnabled(false);
        logArea.append("Goblin's turn...\n");

        // Timer for enemy turn action delay (turn-based simulation)
        Timer enemyTimer = new Timer(800, ev -> {
            if (monsterHp > 0) {
                int monsterDmg = 8 + (int)(Math.random() * 8);
                playerHp = Math.max(0, playerHp - monsterDmg);
                logArea.append("Goblin counter-attacks you for " + monsterDmg + " damage!\n");

                if (playerHp <= 0) {
                    logArea.append("=== YOU DIED ===\nGame Over. Return to menu or restart.\n");
                    JOptionPane.showMessageDialog(this, "You were slain in the dungeon...", "Game Over", JOptionPane.ERROR_MESSAGE);
                }
            }

            // Back to Player Turn
            isPlayerTurn = true;
            setButtonsEnabled(true);
            updateStatus();
            repaint();
            ((Timer)ev.getSource()).stop();
        });
        enemyTimer.setRepeats(false);
        enemyTimer.start();
    }

    private void endPlayerTurn() {
        checkCombatState();
    }

    private void setButtonsEnabled(boolean enabled) {
        btnAttack.setEnabled(enabled);
        btnSkill.setEnabled(enabled);
        btnPotion.setEnabled(enabled);
    }

    private void updateStatus() {
        statusLabel.setText(getStatusText());
    }

    private String getStatusText() {
        return String.format("HP: %d/%d | Mana: %d/%d | Gold: %d | Floor: %d (Sec: %d)",
                playerHp, maxPlayerHp, playerMana, maxPlayerMana, gold, floor, section);
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(55, 55, 80));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 90, 130), 1),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if(button.isEnabled()) button.setBackground(new Color(75, 75, 115));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if(button.isEnabled()) button.setBackground(new Color(55, 55, 80));
            }
        });

        return button;
    }
}
