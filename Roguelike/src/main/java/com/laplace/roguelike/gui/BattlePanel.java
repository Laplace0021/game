package com.laplace.roguelike.gui;

import com.laplace.roguelike.entity.Player;
import com.laplace.roguelike.entity.Boss;
import com.laplace.roguelike.entity.Mimic;
import com.laplace.roguelike.core.BattleManager;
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
import java.util.Locale;

public class BattlePanel extends JPanel {
    private MainFrame mainFrame;
    private Player player;
    private com.laplace.roguelike.entity.Enemy enemy;
    private JLabel statusLabel;
    private JTextArea logArea;
    private Timer animTimer;
    private Timer renderAnimTimer;
    private Timer enemyTurnTimer;
    private Room room;
    private boolean battleFinished;
    private boolean rewardGranted;

    private int playerAnimOffset = 0;
    private boolean isAnimating = false;
    private boolean isPlayerTurn = true;

    private BufferedImage playerSprite;
    private BufferedImage enemySprite;
    private JPanel arenaPanel;

    // Floating damage numbers list
    private List<DamageText> damageTexts = new ArrayList<>();

    private static class DamageText {
        String text;
        int x, y;
        Color color;
        int alpha = 255;
        int life = 48;

        DamageText(String text, int x, int y, Color color) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
        }

        boolean update() {
            y -= 1;
            life--;
            alpha = Math.max(0, (int)(255 * ((double)life / 48)));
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
        enemySprite = AssetManager.getImage(getEnemySpriteKey());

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

        arenaPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                PixelArt.applyHints(g2);

                int w = getWidth();
                int h = getHeight();

                DungeonBackground.paint(g2, w, h);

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
                int eY = h / 2 - (enemySprite == null ? 56 : enemySprite.getHeight()) / 2;
                if (enemySprite != null && enemy.isAlive()) {
                    g2.drawImage(enemySprite, eX, eY, null);
                    g2.setColor(new Color(255, 100, 100));
                    g2.drawString(getEnemyDisplayName(), eX, eY - 8);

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
                        g2.drawString(dt.text, dt.x - g2.getFontMetrics().stringWidth(dt.text) / 2, dt.y);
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
        renderAnimTimer = new Timer(16, e -> {
            synchronized (damageTexts) {
                damageTexts.removeIf(DamageText::update);
            }
            arenaPanel.repaint();
        });
        renderAnimTimer.start();

        // Log Area
        logArea = new JTextArea("=== COMBAT ARENA ===\n" +
                (enemy instanceof Mimic mimic && mimic.isHidden()
                        ? "A treasure chest sits in the chamber...\n"
                        : "Encountered " + enemy.getName() + "!\n") +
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
                    if (step <= 20) {
                        double progress = step <= 10 ? step / 10.0 : (20 - step) / 10.0;
                        double eased = progress * progress * (3 - 2 * progress);
                        playerAnimOffset = (int) Math.round(40 * eased);
                        arenaPanel.repaint();
                    }
                    else {
                        playerAnimOffset = 0;
                        animTimer.stop();
                        isAnimating = false;

                        // Player attacks enemy
                        int dmg = BattleManager.resolvePlayerAttack(player, enemy);
                        logArea.append("You attacked " + enemy.getName() + " for " + dmg + " damage!\n");
                        addDamageText(dmg, true);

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
                            enemyTurnTimer = new Timer(800, act -> {
                                boolean mimicAmbush = enemy instanceof Mimic mimic && mimic.isHidden();
                                int enemyDmg = BattleManager.resolveEnemyAttack(enemy, player);
                                if (mimicAmbush) {
                                    enemySprite = AssetManager.getImage(getEnemySpriteKey());
                                    logArea.append("The chest reveals itself as a Mimic and ambushes you for "
                                            + enemyDmg + " damage!\n");
                                } else {
                                    logArea.append(enemy.getName() + " counter-attacked you for " + enemyDmg + " damage!\n");
                                }
                                addDamageText(enemyDmg, false);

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
                                ((Timer) act.getSource()).stop();
                            });
                            enemyTurnTimer.setRepeats(false);
                            enemyTurnTimer.start();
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
            if (!battleFinished || enemy.isAlive() || !player.isAlive()) return;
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

    private String getEnemySpriteKey() {
        if (enemy instanceof Mimic mimic) return mimic.isHidden() ? "chest" : "mimic";
        if (enemy instanceof Boss) return "boss";
        return switch (enemy.getName().toLowerCase(Locale.ROOT)) {
            case "slime" -> "slime";
            case "skeleton" -> "skeleton";
            case "spider" -> "spider";
            case "goblin" -> "goblin";
            case "zombie" -> "zombie";
            default -> "monster";
        };
    }

    private String getEnemyDisplayName() {
        if (enemy instanceof Mimic mimic && mimic.isHidden()) return "Suspicious Chest";
        return enemy.getName();
    }

    private void addDamageText(int damage, boolean targetEnemy) {
        if (arenaPanel == null) return;
        int width = arenaPanel.getWidth();
        int height = arenaPanel.getHeight();
        int spriteX = targetEnemy ? width / 2 + 80 : width / 2 - 130 + playerAnimOffset;
        int spriteWidth = targetEnemy && enemySprite != null ? enemySprite.getWidth()
                : playerSprite == null ? 48 : playerSprite.getWidth();
        int spriteHeight = targetEnemy && enemySprite != null ? enemySprite.getHeight()
                : playerSprite == null ? 56 : playerSprite.getHeight();
        int spriteY = targetEnemy ? height / 2 - spriteHeight / 2 : height / 2 - 30;
        Color color = targetEnemy ? new Color(255, 95, 85) : new Color(255, 220, 100);
        synchronized (damageTexts) {
            damageTexts.add(new DamageText("-" + damage, spriteX + spriteWidth / 2,
                    spriteY + spriteHeight / 2, color));
        }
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
        if (enemyTurnTimer != null) enemyTurnTimer.stop();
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
