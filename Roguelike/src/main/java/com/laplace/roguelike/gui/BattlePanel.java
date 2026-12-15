package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.core.RewardManager;
import com.laplace.roguelike.room.BossRoom;
import com.laplace.roguelike.room.EnemyRoom;
import com.laplace.roguelike.room.Room;
import com.laplace.roguelike.room.TreasureRoom;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class BattlePanel extends JPanel {
    private MainFrame mainFrame;
    private Player player;
    private com.laplace.roguelike.entity.Enemy enemy;
    private JLabel statusLabel;
    private JTextArea logArea;
    private Timer animTimer;
    private Timer renderAnimTimer;
    private Room room;
    private boolean battleFinished;
    private boolean rewardGranted;

    private int playerAnimOffset = 0;
    private boolean isAnimating = false;
    private boolean isPlayerTurn = true;

    private BufferedImage playerSprite;
    private BufferedImage enemySprite;

    // Floating damage numbers list
    private List<DamageText> damageTexts = new ArrayList<>();

    private static class DamageText {
        String text;
        int x, y;
        Color color;
        int alpha = 255;
        int life = 40;

        DamageText(String text, int x, int y, Color color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
        }

        boolean update() {
            y -= 2;
            life--;
            alpha = Math.max(0, (int)(255 * ((double)life / 40)));
            return life <= 0;
        }
    }

    public BattlePanel(MainFrame mainFrame, Player player, com.laplace.roguelike.entity.Enemy enemy, Room room, int floor, int section, int clearance) {
        this.mainFrame = mainFrame;
        this.player = player;
        this.enemy = enemy;
        this.room = room;

        setLayout(new BorderLayout());
        setBackground(new Color(15, 15, 22));

        playerSprite = AssetManager.getImage("player");
        enemySprite = AssetManager.getImage(room instanceof BossRoom ? "boss" : "monster");

        // Top Status Bar
        JPanel topPanel = new JPanel(new GridLayout(1, 1));
        topPanel.setBackground(new Color(25, 25, 35));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        statusLabel = new JLabel(getStatusText(), JLabel.CENTER);
        statusLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        statusLabel.setForeground(new Color(230, 215, 120));
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Visual Battle Arena & Log
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(new Color(15, 15, 22));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel arenaPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Tiled Stone Floor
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

                // Walls Border
                g2.setColor(new Color(70, 70, 85));
                g2.setStroke(new BasicStroke(6));
                g2.drawRect(10, 10, w - 20, h - 20);

                // Draw Player
                int pX = w / 2 - 130 + playerAnimOffset;
                int pY = h / 2 - 30;
                if (playerSprite != null) {
                    g2.drawImage(playerSprite, pX, pY, null);
                    g2.setColor(new Color(100, 200, 255));
                    g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                    g2.drawString(player.getName() + " (Hero)", pX - 10, pY - 8);

                    // Smooth HP Bar
                    g2.setColor(Color.DARK_GRAY);
                    g2.fillRect(pX - 10, pY - 22, 70, 6);
                    g2.setColor(new Color(60, 200, 60));
                    int pHpWidth = (int)(70 * Math.max(0, (double)player.getHp() / player.getMaxHp()));
                    g2.fillRect(pX - 10, pY - 22, pHpWidth, 6);
                }

                // Draw Enemy / Boss
                int eX = w / 2 + 80;
                int eY = h / 2 - 30;
                if (enemySprite != null && enemy.isAlive()) {
                    g2.drawImage(enemySprite, eX, eY, null);
                    g2.setColor(new Color(255, 100, 100));
                    g2.drawString(enemy.getName(), eX, eY - 8);

                    // Smooth HP Bar
                    g2.setColor(Color.DARK_GRAY);
                    g2.fillRect(eX, eY - 22, 70, 6);
                    g2.setColor(new Color(220, 50, 50));
                    int eHpWidth = (int)(70 * Math.max(0, (double)enemy.getHp() / enemy.getMaxHp()));
                    g2.fillRect(eX, eY - 22, eHpWidth, 6);
                }

                // Render Floating Damage Numbers
                synchronized (damageTexts) {
                    for (DamageText dt : damageTexts) {
                        g2.setColor(new Color(dt.color.getRed(), dt.color.getGreen(), dt.color.getBlue(), dt.alpha));
                        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                        g2.drawString(dt.text, dt.x, dt.y);
                    }
                }

                // Turn Banner
                g2.setColor(new Color(0, 0, 0, 160));
                g2.fillRoundRect(w - 180, 25, 160, 32, 10, 10);
                g2.setColor(isPlayerTurn ? new Color(100, 255, 100) : new Color(255, 100, 100));
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.drawString(isPlayerTurn ? ">> YOUR TURN <<" : ">> ENEMY TURN <<", w - 170, 46);
            }
        };
        arenaPanel.setPreferredSize(new Dimension(650, 320));
        arenaPanel.setBorder(BorderFactory.createLineBorder(new Color(90, 90, 120), 2));
        centerPanel.add(arenaPanel, BorderLayout.CENTER);

        // Animation Loop for Damage Numbers (~60 FPS)
        renderAnimTimer = new Timer(30, e -> {
            synchronized (damageTexts) {
                damageTexts.removeIf(DamageText::update);
            }
            arenaPanel.repaint();
        });
        renderAnimTimer.start();

        // Log Area
        logArea = new JTextArea("=== COMBAT ARENA ===\n" +
                "Encountered " + enemy.getName() + "!\n" +
                "Prepare for battle. Choose your action.\n");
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

        JButton btnAttack = createActionButton("Attack");
        JButton btnInventory = createActionButton("Inventory");
        JButton btnRun = createActionButton(room instanceof BossRoom ? "Finish Dungeon" : "Continue / Proceed");
        btnRun.setEnabled(false);

        btnAttack.addActionListener(e -> {
            if (!isPlayerTurn || isAnimating || battleFinished || !enemy.isAlive()) return;

            isAnimating = true;
            animTimer = new Timer(25, new java.awt.event.ActionListener() {
                int step = 0;
                @Override
                public void actionPerformed(java.awt.event.ActionEvent ev) {
                    step++;
                    if (step <= 10) playerAnimOffset += 4;
                    else if (step <= 20) playerAnimOffset -= 4;
                    else {
                        playerAnimOffset = 0;
                        animTimer.stop();
                        isAnimating = false;

                        // Player attacks enemy
                        int dmg = player.attack(enemy);
                        logArea.append("You attacked " + enemy.getName() + " for " + dmg + " damage!\n");

                        // Add floating damage number over enemy
                        synchronized (damageTexts) {
                            damageTexts.add(new DamageText("-" + dmg, 450, 150, Color.RED));
                        }

                        if (!enemy.isAlive()) {
                            battleFinished = true;
                            isPlayerTurn = false;
                            logArea.append(enemy.getName() + " was defeated! You won the battle.\n");
                            grantRoomReward(floor);
                            btnRun.setEnabled(true);
                            btnAttack.setEnabled(false);
                        } else {
                            // Enemy Counter Attack
                            isPlayerTurn = false;
                            Timer enemyTimer = new Timer(800, act -> {
                                int enemyDmg = enemy.attack(player);
                                logArea.append(enemy.getName() + " counter-attacked you for " + enemyDmg + " damage!\n");
                                
                                // Add floating damage number over player
                                synchronized (damageTexts) {
                                    damageTexts.add(new DamageText("-" + enemyDmg, 220, 150, Color.YELLOW));
                                }

                                updateStatus();
                                repaint();

                                if (!player.isAlive()) {
                                    battleFinished = true;
                                    btnAttack.setEnabled(false);
                                    btnRun.setEnabled(false);
                                    JOptionPane.showMessageDialog(BattlePanel.this, "You were slain...", "Game Over", JOptionPane.ERROR_MESSAGE);
                                    mainFrame.showMenuPanel();
                                } else {
                                    isPlayerTurn = true;
                                }
                                ((Timer)act.getSource()).stop();
                            });
                            enemyTimer.setRepeats(false);
                            enemyTimer.start();
                        }
                        updateStatus();
                        repaint();
                    }
                }
            });
            animTimer.start();
        });

        btnInventory.addActionListener(e -> {
            InventoryDialog invDialog = new InventoryDialog(mainFrame, player);
            invDialog.setVisible(true);
            updateStatus();
        });

        btnRun.addActionListener(e -> {
            if (!battleFinished || !enemy.isAlive() || !player.isAlive()) return;
            if (room instanceof BossRoom) {
                JOptionPane.showMessageDialog(BattlePanel.this, "Dungeon Cleared!", "Victory", JOptionPane.INFORMATION_MESSAGE);
                mainFrame.showMenuPanel();
                return;
            }
            int nextSection = section + 1;
            int nextFloor = floor;
            int maxSec = (floor == 1) ? 6 : (floor == 2) ? 7 : 8;
            if (nextSection > maxSec) {
                nextSection = 1;
                nextFloor++;
            }
            if (nextFloor > 3) mainFrame.showMenuPanel();
            else mainFrame.showRoomSelection(player, nextFloor, nextSection, clearance + 1);
        });

        bottomPanel.add(btnAttack);
        bottomPanel.add(btnInventory);
        bottomPanel.add(btnRun);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void updateStatus() {
        statusLabel.setText(getStatusText());
    }

    private void grantRoomReward(int floor) {
        if (rewardGranted) return;
        if (room instanceof EnemyRoom) {
            RewardManager.giveEnemyRoomReward(player, floor);
            logArea.append("You received the monster-room reward.\n");
        } else if (room instanceof TreasureRoom) {
            RewardManager.giveTreasureRoomReward(player, floor, true);
            logArea.append("You claimed the mimic's treasure.\n");
        } else if (room instanceof BossRoom) {
            logArea.append("The path out of the dungeon is open.\n");
        }
        rewardGranted = true;
        updateStatus();
    }

    @Override
    public void removeNotify() {
        if (renderAnimTimer != null) renderAnimTimer.stop();
        if (animTimer != null) animTimer.stop();
        super.removeNotify();
    }

    private String getStatusText() {
        return String.format("Hero: %s | HP: %d/%d | ATK: %d | DEF: %d | Gold: %d",
                player.getName(), player.getHp(), player.getMaxHp(), player.getAtk(), player.getDef(), player.getGold());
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
